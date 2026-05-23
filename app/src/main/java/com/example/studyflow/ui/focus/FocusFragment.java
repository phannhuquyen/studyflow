package com.example.studyflow.ui.focus;

import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.studyflow.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class FocusFragment extends Fragment {

    private int tempFocusMin = 25, tempFocusSec = 0;
    private int tempBreakMin = 5, tempBreakSec = 0;
    private boolean isDNDEnabled = true;

    private enum AppState {
        STATE_WAITING,
        STATE_RUNNING,
        STATE_BREAK_WAITING,
        STATE_BREAK_RUNNING,
        STATE_INTERRUPTED
    }
    private AppState currentStatus = AppState.STATE_WAITING;

    private TextView txtSystemStatus, txtSessionState, txtCountdown, txtMotivationQuote;
    private ImageView imgTreeIcon, btnSettings;
    private ProgressBar timerProgressBar;
    private Button btnPrimaryAction, btnSecondaryReset;
    private LinearLayout popupInterrupted;

    private CountDownTimer countDownTimer;
    private long totalTimeMilli = 25 * 60 * 1000;
    private long timeLeftMilli = totalTimeMilli;

    // Khai báo Firebase Firestore để lưu trữ
    private FirebaseFirestore firestore;
    private FirebaseAuth auth;

    public FocusFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_focus, container, false);

        // Khởi tạo các dịch vụ Firebase
        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        initViews(view);
        setupClickListeners();

        resetTimeConfiguration(true);
        changeInterfaceState(AppState.STATE_WAITING);

        return view;
    }

    private void initViews(View view) {
        txtSystemStatus = view.findViewById(R.id.txtSystemStatus);
        txtSessionState = view.findViewById(R.id.txtSessionState);
        txtCountdown = view.findViewById(R.id.txtCountdown);
        txtMotivationQuote = view.findViewById(R.id.txtMotivationQuote);
        imgTreeIcon = view.findViewById(R.id.imgTreeIcon);
        btnSettings = view.findViewById(R.id.btnSettings);
        timerProgressBar = view.findViewById(R.id.timerProgressBar);
        btnPrimaryAction = view.findViewById(R.id.btnPrimaryAction);
        btnSecondaryReset = view.findViewById(R.id.btnSecondaryReset);
        popupInterrupted = view.findViewById(R.id.popupInterrupted);
    }

    private void setupClickListeners() {
        btnPrimaryAction.setOnClickListener(v -> {
            switch (currentStatus) {
                case STATE_WAITING:
                    changeInterfaceState(AppState.STATE_RUNNING);
                    startCountDown();
                    break;
                case STATE_RUNNING:
                    // Người dùng bấm HỦY PHIÊN khi đang chạy: Tính toán thời gian thực tế thu được và lưu lại
                    pauseCountDown();
                    saveSessionToFirestore(calculateMinutesStudied(), false);
                    changeInterfaceState(AppState.STATE_INTERRUPTED);
                    break;
                case STATE_BREAK_WAITING:
                    changeInterfaceState(AppState.STATE_BREAK_RUNNING);
                    startCountDown();
                    break;
                case STATE_BREAK_RUNNING:
                    cancelCountDown();
                    resetTimeConfiguration(true);
                    changeInterfaceState(AppState.STATE_WAITING);
                    break;
                case STATE_INTERRUPTED:
                    changeInterfaceState(AppState.STATE_RUNNING);
                    startCountDown();
                    break;
            }
        });

        btnSecondaryReset.setOnClickListener(v -> {
            cancelCountDown();
            if (currentStatus == AppState.STATE_WAITING) {
                tempFocusMin = 25; tempFocusSec = 0;
                tempBreakMin = 5; tempBreakSec = 0;
                resetTimeConfiguration(true);
                Toast.makeText(getContext(), "Đã đưa thời gian về mặc định (25:00)", Toast.LENGTH_SHORT).show();
            } else {
                resetTimeConfiguration(true);
            }
            changeInterfaceState(AppState.STATE_WAITING);
        });

        btnSettings.setOnClickListener(v -> showSettingsDialog());
    }

    private int calculateMinutesStudied() {
        long timeSpentMilli = totalTimeMilli - timeLeftMilli;
        int minutes = (int) (timeSpentMilli / 1000) / 60;
        // Nếu học được trên 30 giây thì làm tròn lên 1 phút cho người dùng bớt thiệt thòi
        int seconds = (int) (timeSpentMilli / 1000) % 60;
        if (seconds >= 30) minutes++;
        return minutes;
    }

    private void saveSessionToFirestore(int durationInMinutes, boolean isCompleted) {
        if (auth.getCurrentUser() == null || durationInMinutes <= 0) {
            return; // Chưa đăng nhập hoặc thời gian học quá ngắn (< 30s) thì không lưu
        }

        String userId = auth.getCurrentUser().getUid();
        String sessionId = firestore.collection("sessions").document().getId();

        Map<String, Object> sessionData = new HashMap<>();
        sessionData.put("id", sessionId);
        sessionData.put("userId", userId);
        sessionData.put("durationInMinutes", durationInMinutes);
        sessionData.put("startTime", new Date());
        sessionData.put("type", "Focus");
        sessionData.put("completed", isCompleted);

        firestore.collection("sessions").document(sessionId)
                .set(sessionData)
                .addOnSuccessListener(aVoid -> Log.d("StudyFlow", "Đã lưu phiên học thành công: " + durationInMinutes + " phút"))
                .addOnFailureListener(e -> Log.e("StudyFlow", "Lỗi lưu phiên học dữ liệu", e));
    }

    private void resetTimeConfiguration(boolean isFocusSession) {
        if (isFocusSession) {
            totalTimeMilli = (tempFocusMin * 60L + tempFocusSec) * 1000;
        } else {
            totalTimeMilli = (tempBreakMin * 60L + tempBreakSec) * 1000;
        }
        timeLeftMilli = totalTimeMilli;
    }

    private void changeInterfaceState(AppState targetState) {
        this.currentStatus = targetState;
        switch (targetState) {
            case STATE_WAITING:
                txtSystemStatus.setVisibility(View.GONE);
                txtMotivationQuote.setVisibility(View.GONE);
                popupInterrupted.setVisibility(View.GONE);
                txtSessionState.setText("Phiên làm việc sâu");
                txtSessionState.setTextColor(Color.parseColor("#64748B"));
                imgTreeIcon.setImageResource(R.drawable.ic_leaf);
                imgTreeIcon.setColorFilter(Color.parseColor("#2E7D32"));
                btnPrimaryAction.setText("Bắt đầu");
                btnPrimaryAction.setBackgroundColor(Color.parseColor("#0B57D0"));
                btnSecondaryReset.setVisibility(View.VISIBLE);
                btnSecondaryReset.setText("Đặt lại");
                updateTimerText();
                timerProgressBar.setProgress(100);
                break;

            case STATE_RUNNING:
                txtSystemStatus.setVisibility(View.VISIBLE);
                txtSystemStatus.setText("🔒 Đang khóa để tập trung...");
                txtSystemStatus.setTextColor(Color.parseColor("#EF4444"));
                txtMotivationQuote.setVisibility(View.VISIBLE);
                popupInterrupted.setVisibility(View.GONE);
                txtSessionState.setText("Phiên làm việc sâu");
                txtSessionState.setTextColor(Color.parseColor("#64748B"));
                imgTreeIcon.setImageResource(R.drawable.ic_leaf);
                imgTreeIcon.setColorFilter(Color.parseColor("#2E7D32"));
                btnPrimaryAction.setText("Hủy phiên");
                btnPrimaryAction.setBackgroundColor(Color.parseColor("#DC2626"));
                btnSecondaryReset.setVisibility(View.GONE);
                break;

            case STATE_BREAK_WAITING:
                txtSystemStatus.setVisibility(View.VISIBLE);
                txtSystemStatus.setText("🎉 Xuất sắc! Thời gian xả hơi đã đến");
                txtSystemStatus.setTextColor(Color.parseColor("#16A34A"));
                txtMotivationQuote.setVisibility(View.GONE);
                popupInterrupted.setVisibility(View.GONE);
                txtSessionState.setText("Phiên nghỉ ngắn");
                txtSessionState.setTextColor(Color.parseColor("#16A34A"));
                imgTreeIcon.setImageResource(R.drawable.ic_leaf);
                imgTreeIcon.setColorFilter(Color.parseColor("#16A34A"));
                btnPrimaryAction.setText("Bắt đầu phiên nghỉ");
                btnPrimaryAction.setBackgroundColor(Color.parseColor("#16A34A"));
                btnSecondaryReset.setVisibility(View.VISIBLE);
                btnSecondaryReset.setText("Bỏ qua nghỉ");
                updateTimerText();
                timerProgressBar.setProgress(100);
                break;

            case STATE_BREAK_RUNNING:
                txtSystemStatus.setVisibility(View.VISIBLE);
                txtSystemStatus.setText("☕ Thư giãn đầu óc một chút nào...");
                txtSystemStatus.setTextColor(Color.parseColor("#16A34A"));
                txtMotivationQuote.setVisibility(View.GONE);
                popupInterrupted.setVisibility(View.GONE);
                btnPrimaryAction.setText("Kết thúc nghỉ sớm");
                btnPrimaryAction.setBackgroundColor(Color.parseColor("#475569"));
                btnSecondaryReset.setVisibility(View.GONE);
                break;

            case STATE_INTERRUPTED:
                txtSystemStatus.setVisibility(View.GONE);
                txtMotivationQuote.setVisibility(View.GONE);
                popupInterrupted.setVisibility(View.VISIBLE);
                txtSessionState.setText("Phiên làm việc bị gián đoạn");
                txtSessionState.setTextColor(Color.parseColor("#DC2626"));
                imgTreeIcon.setImageResource(android.R.drawable.ic_delete);
                imgTreeIcon.setColorFilter(Color.parseColor("#DC2626"));
                btnPrimaryAction.setText("Tiếp tục phiên làm việc");
                btnPrimaryAction.setBackgroundColor(Color.parseColor("#0B57D0"));
                btnSecondaryReset.setVisibility(View.VISIBLE);
                btnSecondaryReset.setText("Đặt lại");
                break;
        }
    }

    private void startCountDown() {
        countDownTimer = new CountDownTimer(timeLeftMilli, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftMilli = millisUntilFinished;
                updateTimerText();
                int progress = (int) (((double) timeLeftMilli / totalTimeMilli) * 100);
                timerProgressBar.setProgress(progress);
            }

            @Override
            public void onFinish() {
                timerProgressBar.setProgress(0);

                if (getContext() == null) return;
                if (currentStatus == AppState.STATE_RUNNING) {
                    Toast.makeText(getContext(), "Hoàn thành phiên học xuất sắc! Đến lúc nghỉ ngơi.", Toast.LENGTH_LONG).show();

                    // LƯU DỮ LIỆU KHI HOÀN THÀNH 100% PHIÊN HỌC
                    int targetMinutes = (int) (totalTimeMilli / 1000) / 60;
                    saveSessionToFirestore(targetMinutes, true);

                    resetTimeConfiguration(false);
                    changeInterfaceState(AppState.STATE_BREAK_WAITING);
                } else if (currentStatus == AppState.STATE_BREAK_RUNNING) {
                    Toast.makeText(getContext(), "Kết thúc phiên nghỉ! Sẵn sàng tập trung tiếp nào.", Toast.LENGTH_LONG).show();
                    resetTimeConfiguration(true);
                    changeInterfaceState(AppState.STATE_WAITING);
                }
            }
        }.start();
    }

    private void pauseCountDown() { if (countDownTimer != null) countDownTimer.cancel(); }
    private void cancelCountDown() { if (countDownTimer != null) countDownTimer.cancel(); }

    private void updateTimerText() {
        int minutes = (int) (timeLeftMilli / 1000) / 60;
        int seconds = (int) (timeLeftMilli / 1000) % 60;
        txtCountdown.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        cancelCountDown();
    }

    private void showSettingsDialog() {
        if (getActivity() == null) return;
        com.google.android.material.bottomsheet.BottomSheetDialog dialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.layout_settings_pomodoro, null);
        dialog.setContentView(view);

        TextView txtFocusDisplay = view.findViewById(R.id.txtFocusTimeDisplay);
        TextView txtBreakDisplay = view.findViewById(R.id.txtBreakTimeDisplay);
        com.google.android.material.card.MaterialCardView btnSelectFocus = view.findViewById(R.id.btnSelectFocusTime);
        com.google.android.material.card.MaterialCardView btnSelectBreak = view.findViewById(R.id.btnSelectBreakTime);
        com.google.android.material.materialswitch.MaterialSwitch switchDND = view.findViewById(R.id.switchDND);
        com.google.android.material.button.MaterialButton btnSave = view.findViewById(R.id.btnSaveSettings);

        txtFocusDisplay.setText(String.format(Locale.getDefault(), "%02d : %02d", tempFocusMin, tempFocusSec));
        txtBreakDisplay.setText(String.format(Locale.getDefault(), "%02d : %02d", tempBreakMin, tempBreakSec));
        switchDND.setChecked(isDNDEnabled);

        btnSelectFocus.setOnClickListener(v -> showWheelPickerDialog(tempFocusMin, tempFocusSec, (minutes, seconds) -> {
            tempFocusMin = minutes;
            tempFocusSec = seconds;
            txtFocusDisplay.setText(String.format(Locale.getDefault(), "%02d : %02d", tempFocusMin, tempFocusSec));
        }));

        btnSelectBreak.setOnClickListener(v -> showWheelPickerDialog(tempBreakMin, tempBreakSec, (minutes, seconds) -> {
            tempBreakMin = minutes;
            tempBreakSec = seconds;
            txtBreakDisplay.setText(String.format(Locale.getDefault(), "%02d : %02d", tempBreakMin, tempBreakSec));
        }));

        btnSave.setOnClickListener(v -> {
            isDNDEnabled = switchDND.isChecked();
            if (currentStatus == AppState.STATE_WAITING) {
                resetTimeConfiguration(true);
                updateTimerText();
            } else if (currentStatus == AppState.STATE_BREAK_WAITING) {
                resetTimeConfiguration(false);
                updateTimerText();
            }
            dialog.dismiss();
            Toast.makeText(getContext(), "Đã lưu cấu hình thời gian mới!", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void showWheelPickerDialog(int currentMin, int currentSec, OnTimeSetListener listener) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(android.view.Gravity.CENTER);
        layout.setPadding(30, 50, 30, 50);

        android.widget.NumberPicker.Formatter formatter = value -> String.format(Locale.getDefault(), "%02d", value);

        android.widget.NumberPicker pMin = new android.widget.NumberPicker(requireContext());
        pMin.setMinValue(0); pMin.setMaxValue(60); pMin.setValue(currentMin);
        pMin.setFormatter(formatter);
        pMin.setDescendantFocusability(android.view.ViewGroup.FOCUS_BLOCK_DESCENDANTS);

        TextView colon = new TextView(requireContext());
        colon.setText(" : "); colon.setTextSize(20);
        colon.setTypeface(null, android.graphics.Typeface.BOLD);
        colon.setTextColor(Color.parseColor("#0B57D0"));

        android.widget.NumberPicker pSec = new android.widget.NumberPicker(requireContext());
        pSec.setMinValue(0); pSec.setMaxValue(59); pSec.setValue(currentSec);
        pSec.setFormatter(formatter);
        pSec.setDescendantFocusability(android.view.ViewGroup.FOCUS_BLOCK_DESCENDANTS);

        layout.addView(pMin);
        layout.addView(colon);
        layout.addView(pSec);
        builder.setView(layout);

        builder.setPositiveButton("Chọn", (d, w) -> listener.onTimeSet(pMin.getValue(), pSec.getValue()));
        builder.setNegativeButton("Hủy", (d, w) -> d.dismiss());
        builder.create().show();
    }

    interface OnTimeSetListener {
        void onTimeSet(int minutes, int seconds);
    }
}
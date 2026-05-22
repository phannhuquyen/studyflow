package com.example.studyflow.ui.more;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.studyflow.R;
import com.example.studyflow.ui.focus.FocusStatsFragment; // Import màn hình thống kê vừa tạo
import com.example.studyflow.ui.profile.ProfileActivity;
import com.example.studyflow.ui.setting.SettingActivity;

public class MoreFragment extends Fragment {

    LinearLayout layoutProfile, layoutSetting, layoutStats;

    public MoreFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_more,
                container,
                false
        );

        initViews(view);
        setupClickListeners();

        return view;
    }

    private void initViews(View view) {
        layoutProfile = view.findViewById(R.id.layoutProfile);
        layoutSetting = view.findViewById(R.id.layoutSetting);
        layoutStats = view.findViewById(R.id.layoutStats); // Ánh xạ nút thống kê
    }

    private void setupClickListeners() {
        // Xử lý sự kiện nút PROFILE (Mở Activity)
        layoutProfile.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), ProfileActivity.class));
        });

        // Xử lý sự kiện nút SETTING (Mở Activity)
        layoutSetting.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), SettingActivity.class));
        });

        // Xử lý sự kiện nút THỐNG KÊ (Thay thế bằng Fragment)
        layoutStats.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragmentContainer, new FocusStatsFragment()) // Chuyển sang màn hình thống kê
                        .addToBackStack(null) // Cho phép nhấn nút Back trên điện thoại để quay lại màn hình More
                        .commit();
            }
        });
    }
}
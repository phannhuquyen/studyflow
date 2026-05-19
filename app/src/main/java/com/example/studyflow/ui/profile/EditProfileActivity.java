package com.example.studyflow.ui.profile;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.example.studyflow.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private ImageView imgBack, imgAvatar;

    private TextInputEditText edtFullName;
    private TextInputEditText edtDob;
    private TextInputEditText edtAvatarUrl;

    private TextView tvAvatarError;

    private RadioGroup radioGender;

    private RadioButton radioMale, radioFemale, radioOther;

    private MaterialButton btnSave;

    private FirebaseFirestore db;

    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        initViews();

        db = FirebaseFirestore.getInstance();

        userId = FirebaseAuth.getInstance()
                .getCurrentUser()
                .getUid();

        loadUserData();

        imgBack.setOnClickListener(v -> finish());

        edtDob.setOnClickListener(v -> showDatePicker());

        btnSave.setOnClickListener(v -> saveProfile());

        setupAvatarPreview();
    }

    private void initViews() {

        imgBack = findViewById(R.id.imgBack);
        imgAvatar = findViewById(R.id.imgAvatar);

        edtFullName = findViewById(R.id.edtFullName);
        edtDob = findViewById(R.id.edtDob);
        edtAvatarUrl = findViewById(R.id.edtAvatarUrl);

        tvAvatarError = findViewById(R.id.tvAvatarError);

        radioGender = findViewById(R.id.radioGender);

        radioMale = findViewById(R.id.radioMale);
        radioFemale = findViewById(R.id.radioFemale);
        radioOther = findViewById(R.id.radioOther);

        btnSave = findViewById(R.id.btnSave);
    }

    private void loadUserData() {

        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (documentSnapshot.exists()) {

                        String fullName =
                                documentSnapshot.getString("fullName");

                        String dob =
                                documentSnapshot.getString("dob");

                        String gender =
                                documentSnapshot.getString("male");

                        String avatarUrl =
                                documentSnapshot.getString("avatarUrl");

                        edtFullName.setText(fullName);

                        edtDob.setText(dob);

                        edtAvatarUrl.setText(avatarUrl);

                        loadAvatar(avatarUrl);

                        if ("Nam".equals(gender)) {

                            radioMale.setChecked(true);

                        } else if ("Nữ".equals(gender)) {

                            radioFemale.setChecked(true);

                        } else {

                            radioOther.setChecked(true);
                        }
                    }
                });
    }

    private void setupAvatarPreview() {

        edtAvatarUrl.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s,
                                          int start,
                                          int count,
                                          int after) {
            }

            @Override
            public void onTextChanged(CharSequence s,
                                      int start,
                                      int before,
                                      int count) {

                loadAvatar(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadAvatar(String url) {

        if (url.isEmpty()) {

            tvAvatarError.setVisibility(TextView.GONE);

            imgAvatar.setImageResource(R.drawable.ic_profile);

            return;
        }

        Glide.with(this)
                .load(url)
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .listener(new RequestListener() {
                    @Override
                    public boolean onLoadFailed(
                            com.bumptech.glide.load.engine.GlideException e,
                            Object model,
                            Target target,
                            boolean isFirstResource) {

                        tvAvatarError.setVisibility(TextView.VISIBLE);

                        return false;
                    }

                    @Override
                    public boolean onResourceReady(
                            Object resource,
                            Object model,
                            Target target,
                            com.bumptech.glide.load.DataSource dataSource,
                            boolean isFirstResource) {

                        tvAvatarError.setVisibility(TextView.GONE);

                        return false;
                    }
                })
                .into(imgAvatar);
    }

    private void showDatePicker() {

        MaterialDatePicker<Long> picker =
                MaterialDatePicker.Builder.datePicker()
                        .setTitleText("Chọn ngày sinh")
                        .build();

        picker.show(getSupportFragmentManager(), "DATE_PICKER");

        picker.addOnPositiveButtonClickListener(selection -> {

            SimpleDateFormat sdf =
                    new SimpleDateFormat(
                            "dd/MM/yyyy",
                            Locale.getDefault()
                    );

            String date =
                    sdf.format(new Date(selection));

            edtDob.setText(date);
        });
    }

    private void saveProfile() {

        String fullName =
                edtFullName.getText().toString().trim();

        String dob =
                edtDob.getText().toString().trim();

        String avatarUrl =
                edtAvatarUrl.getText().toString().trim();

        String gender = "Khác";

        int checkedId = radioGender.getCheckedRadioButtonId();

        if (checkedId == R.id.radioMale) {

            gender = "Nam";

        } else if (checkedId == R.id.radioFemale) {

            gender = "Nữ";
        }

        Map<String, Object> updates = new HashMap<>();

        updates.put("fullName", fullName);
        updates.put("dob", dob);
        updates.put("male", gender);
        updates.put("avatarUrl", avatarUrl);

        db.collection("users")
                .document(userId)
                .update(updates)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            this,
                            "Cập nhật thành công",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            e.getMessage(),
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }
}
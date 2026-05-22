package com.example.studyflow.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.studyflow.R;
import com.example.studyflow.viewmodel.ProfileViewModel;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import android.content.Intent;
import com.example.studyflow.ui.auth.LoginActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;

public class ProfileActivity extends AppCompatActivity {

    private ImageView imgBack, imgAvatar;

    private TextView tvName, tvEmail;
    private TextView tvDob, tvGender;

    private TextView tvStreak, tvHours, tvFocus;

    private MaterialButton btnEdit;
    private MaterialButton btnLogout;

    private ProfileViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initViews();

        viewModel =
                new ViewModelProvider(this)
                        .get(ProfileViewModel.class);

        observeUser();

        String uid =
                FirebaseAuth.getInstance()
                        .getUid();

        viewModel.loadUser(uid);

        imgBack.setOnClickListener(v -> finish());

        btnEdit.setOnClickListener(v -> {

            Intent intent =
                    new Intent(ProfileActivity.this,
                            EditProfileActivity.class);

            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> logout());
    }

    private void initViews() {

        imgBack = findViewById(R.id.imgBack);

        imgAvatar = findViewById(R.id.imgAvatar);

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);

        tvDob = findViewById(R.id.tvDob);
        tvGender = findViewById(R.id.tvGender);

        tvStreak = findViewById(R.id.tvStreak);
        tvHours = findViewById(R.id.tvHours);
        tvFocus = findViewById(R.id.tvFocus);

        btnEdit = findViewById(R.id.btnEdit);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void logout() {

        new AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc muốn đăng xuất?")
                .setPositiveButton("Đăng xuất", (dialog, which) -> {

                    FirebaseAuth.getInstance().signOut();
                    GoogleSignIn.getClient(
                            this,
                            GoogleSignInOptions.DEFAULT_SIGN_IN
                    ).signOut();
                    Intent intent =
                            new Intent(ProfileActivity.this,
                                    LoginActivity.class);

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK
                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);

                    finish();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
    @Override
    protected void onResume() {
        super.onResume();

    }

    private void setUserData(DocumentSnapshot document) {

        if (!document.exists()) return;

        String fullName =
                document.getString("fullName");

        String dob =
                document.getString("dob");

        String gender =
                document.getString("male");

        String avatarUrl =
                document.getString("avatarUrl");

        // NAME

        if (fullName != null && !fullName.isEmpty()) {

            tvName.setText(fullName);

        } else {

            tvName.setText("Người dùng");
        }

        // EMAIL

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {

            tvEmail.setText(user.getEmail());
        }

        // DOB

        if (dob != null && !dob.isEmpty()) {

            tvDob.setText(dob);

        } else {

            tvDob.setText("Chưa cập nhật");
        }

        // GENDER

        if (gender != null && !gender.isEmpty()) {

            tvGender.setText(gender);

        } else {

            tvGender.setText("Chưa cập nhật");
        }

        // STATS DEFAULT

        tvStreak.setText("0 ngày");

        tvHours.setText("0 giờ");

        tvFocus.setText("0%");

        // AVATAR

        Glide.with(this)
                .load(avatarUrl)
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .into(imgAvatar);
    }

    private void observeUser() {

        viewModel.userLiveData.observe(
                this,
                this::setUserData
        );
    }
}
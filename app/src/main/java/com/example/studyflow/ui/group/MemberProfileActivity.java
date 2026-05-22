package com.example.studyflow.ui.group;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.studyflow.R;
import com.google.firebase.firestore.FirebaseFirestore;

public class MemberProfileActivity
        extends AppCompatActivity {

    private ImageView imgBack;

    private ImageView imgAvatar;

    private TextView tvName;

    private TextView tvEmail;

    private TextView tvDob;

    private TextView tvGender;

    private FirebaseFirestore db;

    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_member_profile
        );

        initViews();

        db = FirebaseFirestore.getInstance();

        userId =
                getIntent().getStringExtra("userId");

        loadUserInfo();

        imgBack.setOnClickListener(v -> finish());
    }

    private void initViews() {

        imgBack =
                findViewById(R.id.imgBack);

        imgAvatar =
                findViewById(R.id.imgAvatar);

        tvName =
                findViewById(R.id.tvName);

        tvEmail =
                findViewById(R.id.tvEmail);

        tvDob =
                findViewById(R.id.tvDob);

        tvGender =
                findViewById(R.id.tvGender);
    }

    private void loadUserInfo() {

        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(doc -> {

                    if (!doc.exists()) return;

                    String avatar =
                            doc.getString("avatarUrl");

                    String name =
                            doc.getString("fullName");

                    String email =
                            doc.getString("email");

                    String dob =
                            doc.getString("dob");

                    String gender =
                            doc.getString("male");

                    tvName.setText(name);

                    tvEmail.setText(email);

                    tvDob.setText(
                            dob == null || dob.isEmpty()
                                    ? "Chưa cập nhật"
                                    : dob
                    );

                    tvGender.setText(
                            gender == null || gender.isEmpty()
                                    ? "Chưa cập nhật"
                                    : gender
                    );

                    Glide.with(this)
                            .load(avatar)
                            .placeholder(R.drawable.ic_profile)
                            .into(imgAvatar);
                });
    }
}
package com.example.studyflow.ui.profile;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.studyflow.R;
import com.google.firebase.firestore.FirebaseFirestore;

public class UserDetailActivity extends AppCompatActivity {

    private ImageView imgBack;
    private ImageView imgAvatar;

    private TextView tvName;
    private TextView tvEmail;
    private TextView tvGender;
    private TextView tvDob;

    private FirebaseFirestore db;

    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_detail);

        initViews();

        db = FirebaseFirestore.getInstance();

        userId = getIntent().getStringExtra("userId");

        loadUser();

        imgBack.setOnClickListener(v -> finish());
    }

    private void initViews() {

        imgBack = findViewById(R.id.imgBack);

        imgAvatar = findViewById(R.id.imgAvatar);

        tvName = findViewById(R.id.tvName);

        tvEmail = findViewById(R.id.tvEmail);

        tvGender = findViewById(R.id.tvGender);

        tvDob = findViewById(R.id.tvDob);
    }

    private void loadUser() {

        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (!documentSnapshot.exists()) return;

                    String name =
                            documentSnapshot.getString("fullName");

                    String email =
                            documentSnapshot.getString("email");

                    String gender =
                            documentSnapshot.getString("gender");

                    String dob =
                            documentSnapshot.getString("dob");

                    String avatar =
                            documentSnapshot.getString("avatarUrl");

                    tvName.setText(name);

                    tvEmail.setText(email);

                    tvGender.setText(gender);

                    tvDob.setText(dob);

                    Glide.with(this)
                            .load(avatar)
                            .placeholder(R.drawable.ic_profile)
                            .into(imgAvatar);
                });
    }
}
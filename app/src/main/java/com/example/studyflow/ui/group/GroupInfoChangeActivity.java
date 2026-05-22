package com.example.studyflow.ui.group;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.studyflow.R;
import com.example.studyflow.utils.ToastUtils;
import com.google.firebase.firestore.FirebaseFirestore;

public class GroupInfoChangeActivity
        extends AppCompatActivity {

    private ImageView imgBack;

    private ImageView imgGroup;

    private EditText edtAvatar;

    private EditText edtName;

    private EditText edtSubject;

    private TextView btnSave;

    private FirebaseFirestore db;

    private String groupId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_group_info_change
        );

        initViews();

        db = FirebaseFirestore.getInstance();

        groupId =
                getIntent().getStringExtra("groupId");

        loadGroup();

        imgBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            updateGroup();
        });
    }

    private void initViews() {

        imgBack =
                findViewById(R.id.imgBack);

        imgGroup =
                findViewById(R.id.imgGroup);

        edtAvatar =
                findViewById(R.id.edtAvatar);

        edtName =
                findViewById(R.id.edtName);

        edtSubject =
                findViewById(R.id.edtSubject);

        btnSave =
                findViewById(R.id.btnSave);
    }

    private void loadGroup() {

        db.collection("groups")
                .document(groupId)
                .get()
                .addOnSuccessListener(doc -> {

                    edtName.setText(
                            doc.getString("name")
                    );

                    edtSubject.setText(
                            doc.getString("subject")
                    );

                    edtAvatar.setText(
                            doc.getString("avatarUrl")
                    );

                    Glide.with(this)
                            .load(
                                    doc.getString(
                                            "avatarUrl"
                                    )
                            )
                            .into(imgGroup);
                });
    }

    private void updateGroup() {

        String avatar =
                edtAvatar.getText()
                        .toString()
                        .trim();

        String name =
                edtName.getText()
                        .toString()
                        .trim();

        String subject =
                edtSubject.getText()
                        .toString()
                        .trim();

        db.collection("groups")
                .document(groupId)
                .update(
                        "avatarUrl", avatar,
                        "name", name,
                        "subject", subject
                )
                .addOnSuccessListener(unused -> {

                    ToastUtils.show(
                            this,
                            "Đã cập nhật"
                    );

                    finish();
                });
    }
}
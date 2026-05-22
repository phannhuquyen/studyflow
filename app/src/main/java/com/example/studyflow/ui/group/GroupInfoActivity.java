package com.example.studyflow.ui.group;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.studyflow.R;
import com.example.studyflow.data.model.GroupNotificationModel;
import com.example.studyflow.utils.ToastUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.example.studyflow.MainActivity;

import java.util.ArrayList;
import java.util.List;

public class GroupInfoActivity extends AppCompatActivity {

    private ImageView imgBack;

    private ImageView imgGroup;

//    private ImageView imgEditAvatar;

    private ImageView imgEditName;

    private TextView tvName;

    private TextView tvSubject;

    private TextView tvJoinCode;

    private Switch switchNotification;

    private LinearLayout layoutMedia;

    private LinearLayout layoutMembers;

    private LinearLayout layoutJoinCode;

    private LinearLayout layoutDeleteGroup;

    private LinearLayout layoutLeaveGroup;

    private FirebaseFirestore db;

    private String groupId;

    private String joinCode;

    private String createdBy;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_group_info);

        initViews();

        db = FirebaseFirestore.getInstance();

        groupId =
                getIntent().getStringExtra("groupId");

        loadGroupInfo();
        loadNotificationSetting();

        imgBack.setOnClickListener(v -> finish());

//        imgEditAvatar.setOnClickListener(v -> {
//            openChangeActivity();
//        });

        imgEditName.setOnClickListener(v -> {
            openChangeActivity();
        });

        layoutMembers.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            this,
                            MembersGroupActivity.class
                    );

            intent.putExtra("groupId", groupId);

            startActivity(intent);
        });

        layoutJoinCode.setOnClickListener(v -> {
            copyJoinCode();
        });

        layoutDeleteGroup.setOnClickListener(v -> {
            confirmDeleteGroup();
        });

        layoutLeaveGroup.setOnClickListener(v -> {
            confirmLeaveGroup();
        });
    }

    private void initViews() {

        imgBack =
                findViewById(R.id.imgBack);

        imgGroup =
                findViewById(R.id.imgGroup);

//        imgEditAvatar =
//                findViewById(R.id.imgEditAvatar);

        imgEditName =
                findViewById(R.id.imgEditName);

        tvName =
                findViewById(R.id.tvName);

        tvSubject =
                findViewById(R.id.tvSubject);

        tvJoinCode =
                findViewById(R.id.tvJoinCode);

        switchNotification =
                findViewById(R.id.switchNotification);

        layoutMedia =
                findViewById(R.id.layoutMedia);

        layoutMembers =
                findViewById(R.id.layoutMembers);

        layoutJoinCode =
                findViewById(R.id.layoutJoinCode);

        layoutDeleteGroup =
                findViewById(R.id.layoutDeleteGroup);

        layoutLeaveGroup =
                findViewById(R.id.layoutLeaveGroup);
    }

    private void loadGroupInfo() {

        db.collection("groups")
                .document(groupId)
                .get()
                .addOnSuccessListener(doc -> {

                    if (!doc.exists()) return;

                    String name =
                            doc.getString("name");

                    String subject =
                            doc.getString("subject");

                    String avatar =
                            doc.getString("avatarUrl");

                    joinCode =
                            doc.getString("joinCode");

                    createdBy =
                            doc.getString("createdBy");

                    tvName.setText(name);

                    tvSubject.setText(subject);

                    tvJoinCode.setText(joinCode);

                    Glide.with(this)
                            .load(avatar)
                            .placeholder(R.drawable.ic_group)
                            .into(imgGroup);

                    String uid =
                            FirebaseAuth.getInstance()
                                    .getUid();

                    // chỉ creator mới thấy xóa nhóm

                    if (uid.equals(createdBy)) {

                        // creator -> ẩn nút rời nhóm
                        layoutLeaveGroup.setVisibility(View.GONE);

                    } else {

                        // member thường -> ẩn nút xóa nhóm
                        layoutDeleteGroup.setVisibility(View.GONE);
                    }
                });
    }

    private void loadNotificationSetting() {

        String uid =
                FirebaseAuth.getInstance().getUid();

        db.collection("group_notifications")
                .document(groupId + "_" + uid)
                .get()
                .addOnSuccessListener(doc -> {

                    if (!doc.exists()) {

                        switchNotification.setChecked(true);

                        return;
                    }

                    Boolean enabled =
                            doc.getBoolean("enabled");

                    switchNotification.setChecked(
                            enabled != null && enabled
                    );
                });

        switchNotification.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    saveNotificationSetting(isChecked);
                });
    }

    private void saveNotificationSetting(
            boolean enabled
    ) {

        String uid =
                FirebaseAuth.getInstance().getUid();

        GroupNotificationModel model =
                new GroupNotificationModel(
                        groupId,
                        uid,
                        enabled
                );

        db.collection("group_notifications")
                .document(groupId + "_" + uid)
                .set(model);
    }
    private void openChangeActivity() {

        Intent intent =
                new Intent(
                        this,
                        GroupInfoChangeActivity.class
                );

        intent.putExtra("groupId", groupId);

        startActivity(intent);
    }

    private void copyJoinCode() {

        ClipboardManager clipboard =
                (ClipboardManager)
                        getSystemService(CLIPBOARD_SERVICE);

        ClipData clip =
                ClipData.newPlainText(
                        "joinCode",
                        joinCode
                );

        clipboard.setPrimaryClip(clip);

        ToastUtils.show(
                this,
                "Đã sao chép mã"
        );
    }

    private void confirmDeleteGroup() {

        new AlertDialog.Builder(this)
                .setTitle("Xóa nhóm")
                .setMessage("Bạn chắc chắn muốn xóa nhóm?")
                .setPositiveButton(
                        "Xóa",
                        (dialog, which) -> {

                            db.collection("groups")
                                    .document(groupId)
                                    .delete()
                                    .addOnSuccessListener(unused -> {

                                        ToastUtils.show(
                                                this,
                                                "Đã xóa nhóm"
                                        );

                                        Intent intent =
                                                new Intent(
                                                        GroupInfoActivity.this,
                                                        MainActivity.class
                                                );

                                        intent.putExtra(
                                                "openFragment",
                                                "groups"
                                        );

                                        intent.addFlags(
                                                Intent.FLAG_ACTIVITY_CLEAR_TOP
                                        );

                                        startActivity(intent);

                                        finish();
                                    });
                        })
                .setNegativeButton(
                        "Hủy",
                        null
                )
                .show();
    }

    private void confirmLeaveGroup() {

        new AlertDialog.Builder(this)
                .setTitle("Rời nhóm")
                .setMessage("Bạn chắc chắn muốn rời?")
                .setPositiveButton(
                        "Rời",
                        (dialog, which) -> {

                            String uid =
                                    FirebaseAuth.getInstance()
                                            .getUid();

                            db.collection("groups")
                                    .document(groupId)
                                    .get()
                                    .addOnSuccessListener(doc -> {

                                        List<String> members =
                                                (List<String>)
                                                        doc.get("members");

                                        if (members == null) {
                                            members = new ArrayList<>();
                                        }

                                        members.remove(uid);

                                        doc.getReference()
                                                .update(
                                                        "members",
                                                        members
                                                )
                                                .addOnSuccessListener(unused -> {

                                                    ToastUtils.show(
                                                            this,
                                                            "Đã rời nhóm"
                                                    );

                                                    Intent intent =
                                                            new Intent(
                                                                    GroupInfoActivity.this,
                                                                    MainActivity.class
                                                            );

                                                    intent.putExtra(
                                                            "openFragment",
                                                            "groups"
                                                    );

                                                    intent.addFlags(
                                                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                                                    );

                                                    startActivity(intent);

                                                    finish();
                                                });
                                    });
                        })
                .setNegativeButton(
                        "Hủy",
                        null
                )
                .show();
    }

    private void leaveGroup() {

        String uid =
                FirebaseAuth.getInstance()
                        .getUid();

        db.collection("groups")
                .document(groupId)
                .get()
                .addOnSuccessListener(doc -> {

                    List<String> members =
                            (List<String>)
                                    doc.get("members");

                    if (members == null) {
                        members = new ArrayList<>();
                    }

                    members.remove(uid);

                    doc.getReference()
                            .update("members", members);

                    finish();
                });
    }
}
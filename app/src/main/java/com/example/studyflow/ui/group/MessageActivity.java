package com.example.studyflow.ui.group;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studyflow.R;
import com.example.studyflow.data.model.GroupFile;
import com.example.studyflow.data.model.Message;
import com.example.studyflow.adapter.MessageAdapter;
import com.example.studyflow.utils.ToastUtils;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MessageActivity extends AppCompatActivity {

    private ImageView imgBack;

    private ImageView imgGroupAvatar;

    private ImageView imgSend;

    private ImageView imgInfo;

    private ImageView imgMore;

    private EditText edtMessage;

    private RecyclerView recyclerMessages;

    private LinearLayout layoutActions;

    private LinearLayout btnImage;

    private LinearLayout btnFile;

    private MessageAdapter adapter;

    private List<Message> messageList;

    private FirebaseFirestore db;

    private FirebaseStorage storage;

    private String groupId;

    // =========================
    // PICK IMAGE
    // =========================

    private final ActivityResultLauncher<String>
            pickImageLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {

                        if (uri != null) {

                            uploadFile(uri, "image");
                        }
                    });

    // =========================
    // PICK FILE
    // =========================

    private final ActivityResultLauncher<String>
            pickFileLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {

                        if (uri != null) {

                            uploadFile(uri, "file");
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_message);

        initViews();

        db = FirebaseFirestore.getInstance();

        storage = FirebaseStorage.getInstance();

        groupId =
                getIntent().getStringExtra("groupId");

        messageList = new ArrayList<>();

        adapter =
                new MessageAdapter(
                        this,
                        messageList
                );

        LinearLayoutManager manager =
                new LinearLayoutManager(this);

        manager.setStackFromEnd(true);

        recyclerMessages.setLayoutManager(manager);

        recyclerMessages.setAdapter(adapter);

        loadGroupInfo();

        listenMessagesRealtime();

        imgBack.setOnClickListener(v -> finish());

        imgSend.setOnClickListener(v -> sendMessage());

        imgInfo.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            this,
                            GroupInfoActivity.class
                    );

            intent.putExtra("groupId", groupId);

            startActivity(intent);
        });

        // mở menu action

        imgMore.setOnClickListener(v -> {

            if (layoutActions.getVisibility()
                    == LinearLayout.VISIBLE) {

                layoutActions.setVisibility(
                        LinearLayout.GONE
                );

            } else {

                layoutActions.setVisibility(
                        LinearLayout.VISIBLE
                );
            }
        });

        // chọn ảnh

        btnImage.setOnClickListener(v -> {

            pickImageLauncher.launch("image/*");
        });

        // chọn file

        btnFile.setOnClickListener(v -> {

            pickFileLauncher.launch("*/*");
        });
    }

    private void initViews() {

        imgBack =
                findViewById(R.id.imgBack);

        imgGroupAvatar =
                findViewById(R.id.imgGroupAvatar);

        imgSend =
                findViewById(R.id.imgSend);

        imgInfo =
                findViewById(R.id.imgInfo);

        imgMore =
                findViewById(R.id.imgMore);

        edtMessage =
                findViewById(R.id.edtMessage);

        recyclerMessages =
                findViewById(R.id.recyclerMessages);

        layoutActions =
                findViewById(R.id.layoutActions);

        btnImage =
                findViewById(R.id.btnImage);

        btnFile =
                findViewById(R.id.btnFile);
    }

    // =========================
    // LOAD GROUP
    // =========================

    private void loadGroupInfo() {

        db.collection("groups")
                .document(groupId)
                .get()
                .addOnSuccessListener(doc -> {

                    if (!doc.exists()) return;

                    String avatar =
                            doc.getString("avatarUrl");

                    Glide.with(this)
                            .load(avatar)
                            .placeholder(R.drawable.ic_group)
                            .into(imgGroupAvatar);
                });
    }

    // =========================
    // LISTEN MESSAGE
    // =========================

    private void listenMessagesRealtime() {

        db.collection("groups")
                .document(groupId)
                .collection("messages")
                .orderBy(
                        "timestamp",
                        Query.Direction.ASCENDING
                )
                .limit(30)
                .addSnapshotListener((value, error) -> {

                    if (error != null) return;

                    if (value == null) return;

                    for (DocumentChange change :
                            value.getDocumentChanges()) {

                        Message message =
                                change.getDocument()
                                        .toObject(Message.class);

                        if (change.getType()
                                == DocumentChange.Type.ADDED) {

                            messageList.add(message);

                            adapter.notifyItemInserted(
                                    messageList.size() - 1
                            );

                            recyclerMessages.scrollToPosition(
                                    messageList.size() - 1
                            );
                        }
                    }
                });
    }

    // =========================
    // SEND TEXT
    // =========================

    private void sendMessage() {

        String text =
                edtMessage.getText()
                        .toString()
                        .trim();

        if (text.isEmpty()) return;

        String uid =
                FirebaseAuth.getInstance()
                        .getUid();

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(userDoc -> {

                    String fullName =
                            userDoc.getString("fullName");

                    String avatar =
                            userDoc.getString("avatarUrl");

                    Message message =
                            new Message();

                    message.setMessageId(
                            UUID.randomUUID().toString()
                    );

                    message.setGroupId(groupId);

                    message.setSenderId(uid);

                    message.setSenderName(fullName);

                    message.setSenderAvatar(avatar);

                    message.setContent(text);

                    message.setType("text");

                    message.setTimestamp(
                            System.currentTimeMillis()
                    );

                    db.collection("groups")
                            .document(groupId)
                            .collection("messages")
                            .document(message.getMessageId())
                            .set(message);

                    db.collection("groups")
                            .document(groupId)
                            .update(
                                    "lastMessage",
                                    text,

                                    "lastMessageTime",
                                    Timestamp.now()
                            );

                    edtMessage.setText("");
                });
    }

    // =========================
    // GET FILE NAME
    // =========================

    private String getFileName(Uri uri) {

        String result = null;

        Cursor cursor =
                getContentResolver()
                        .query(
                                uri,
                                null,
                                null,
                                null,
                                null
                        );

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                int index =
                        cursor.getColumnIndex(
                                OpenableColumns.DISPLAY_NAME
                        );

                result =
                        cursor.getString(index);
            }

            cursor.close();
        }

        return result;
    }

    // =========================
    // UPLOAD FILE
    // =========================

    private void uploadFile(Uri uri,
                            String type) {

        String fileName =
                getFileName(uri);

        String fileId =
                UUID.randomUUID().toString();

        StorageReference ref =
                storage.getReference()
                        .child("group_files")
                        .child(groupId)
                        .child(fileId);

        ref.putFile(uri)
                .addOnSuccessListener(taskSnapshot -> {

                    ref.getDownloadUrl()
                            .addOnSuccessListener(downloadUri -> {

                                saveGroupFile(
                                        fileId,
                                        fileName,
                                        downloadUri.toString(),
                                        type
                                );

                                sendFileMessage(
                                        downloadUri.toString(),
                                        type
                                );
                            });
                })
                .addOnFailureListener(e -> {

                    ToastUtils.show(
                            this,e.getMessage()
//                            "Upload thất bại"
                    );
                });
    }

    // =========================
    // SAVE GROUP FILE
    // =========================

    private void saveGroupFile(String fileId,
                               String fileName,
                               String fileUrl,
                               String type) {

        String uid =
                FirebaseAuth.getInstance()
                        .getUid();

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(userDoc -> {

                    String fullName =
                            userDoc.getString("fullName");

                    GroupFile file =
                            new GroupFile();

                    file.setFileId(fileId);

                    file.setGroupId(groupId);

                    file.setSenderId(uid);

                    file.setSenderName(fullName);

                    file.setFileName(fileName);

                    file.setFileUrl(fileUrl);

                    file.setType(type);

                    file.setTimestamp(
                            System.currentTimeMillis()
                    );

                    db.collection("groups")
                            .document(groupId)
                            .collection("files")
                            .document(fileId)
                            .set(file);
                });
    }

    // =========================
    // SEND FILE MESSAGE
    // =========================

    private void sendFileMessage(String url,
                                 String type) {

        String uid =
                FirebaseAuth.getInstance()
                        .getUid();

        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(userDoc -> {

                    String fullName =
                            userDoc.getString("fullName");

                    String avatar =
                            userDoc.getString("avatarUrl");

                    Message message =
                            new Message();

                    message.setMessageId(
                            UUID.randomUUID().toString()
                    );

                    message.setGroupId(groupId);

                    message.setSenderId(uid);

                    message.setSenderName(fullName);

                    message.setSenderAvatar(avatar);

                    message.setFileUrl(url);

                    message.setType(type);

                    message.setContent(
                            type.equals("image")
                                    ? "Đã gửi ảnh"
                                    : "Đã gửi file"
                    );

                    message.setTimestamp(
                            System.currentTimeMillis()
                    );

                    db.collection("groups")
                            .document(groupId)
                            .collection("messages")
                            .document(message.getMessageId())
                            .set(message);

                    db.collection("groups")
                            .document(groupId)
                            .update(
                                    "lastMessage",
                                    message.getContent(),

                                    "lastMessageTime",
                                    Timestamp.now()
                            );
                });
    }
}
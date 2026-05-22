package com.example.studyflow.ui.group;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studyflow.R;
import com.example.studyflow.data.model.User;
import com.example.studyflow.adapter.MemberAdapter;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class MembersGroupActivity
        extends AppCompatActivity {

    private ImageView imgBack;

    private RecyclerView rcvMembers;

    private MemberAdapter adapter;

    private List<User> list;

    private FirebaseFirestore db;

    private String groupId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_members_group
        );

        initViews();

        db = FirebaseFirestore.getInstance();

        groupId =
                getIntent().getStringExtra("groupId");

        list = new ArrayList<>();

        adapter =
                new MemberAdapter(this, list);

        rcvMembers.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rcvMembers.setAdapter(adapter);

        loadMembers();

        imgBack.setOnClickListener(v -> finish());
    }

    private void initViews() {

        imgBack =
                findViewById(R.id.imgBack);

        rcvMembers =
                findViewById(R.id.rcvMembers);
    }

    private void loadMembers() {

        db.collection("groups")
                .document(groupId)
                .get()
                .addOnSuccessListener(doc -> {

                    List<String> members =
                            (List<String>)
                                    doc.get("members");

                    if (members == null) return;

                    for (String uid : members) {

                        db.collection("users")
                                .document(uid)
                                .get()
                                .addOnSuccessListener(userDoc -> {

                                    User user =
                                            userDoc.toObject(
                                                    User.class
                                            );

                                    if (user != null) {

                                        list.add(user);

                                        adapter.notifyDataSetChanged();
                                    }
                                });
                    }
                });
    }
}
package com.example.studyflow.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.studyflow.data.model.GroupModel;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GroupsViewModel extends ViewModel {

    private final FirebaseFirestore db =
            FirebaseFirestore.getInstance();

    private final MutableLiveData<List<GroupModel>> groupsLiveData =
            new MutableLiveData<>();

    private final List<GroupModel> fullGroupList =
            new ArrayList<>();

    private ListenerRegistration listener;

    public LiveData<List<GroupModel>> getGroupsLiveData() {
        return groupsLiveData;
    }

    public void loadGroups() {

        String uid =
                FirebaseAuth.getInstance().getUid();

        listener =
                db.collection("groups")
                        .whereArrayContains(
                                "members",
                                uid
                        )
                        .addSnapshotListener((value, error) -> {

                            if (value == null) return;

                            fullGroupList.clear();

                            for (DocumentSnapshot doc :
                                    value.getDocuments()) {

                                GroupModel group =
                                        doc.toObject(
                                                GroupModel.class
                                        );

                                if (group != null) {

                                    group.setGroupId(
                                            doc.getId()
                                    );

                                    fullGroupList.add(group);
                                }
                            }

                            groupsLiveData.setValue(
                                    new ArrayList<>(fullGroupList)
                            );
                        });
    }

    public void filterGroups(String keyword) {

        List<GroupModel> filtered =
                new ArrayList<>();

        if (keyword.isEmpty()) {

            filtered.addAll(fullGroupList);

        } else {

            for (GroupModel group : fullGroupList) {

                String name = group.getName();

                if (name != null &&
                        name.toLowerCase()
                                .contains(
                                        keyword.toLowerCase()
                                )) {

                    filtered.add(group);
                }
            }
        }

        groupsLiveData.setValue(filtered);
    }

    public void createGroup(String name,
                            String subject,
                            String avatar) {

        String uid =
                FirebaseAuth.getInstance().getUid();

        List<String> members =
                new ArrayList<>();

        members.add(uid);

        GroupModel group =
                new GroupModel();

        group.setName(name);

        group.setSubject(subject);

        group.setAvatarUrl(avatar);

        group.setCreatedBy(uid);

        group.setMembers(members);

        group.setLastMessage(
                "Nhóm vừa được tạo"
        );

        group.setLastMessageTime(
                Timestamp.now()
        );

        group.setJoinCode(
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase()
        );

        group.setImages(new ArrayList<>());

        group.setFiles(new ArrayList<>());

        db.collection("groups")
                .add(group)
                .addOnSuccessListener(doc -> {

                    doc.update(
                            "groupId",
                            doc.getId()
                    );
                });
    }

    public void joinGroup(String code) {

        String uid =
                FirebaseAuth.getInstance().getUid();

        db.collection("groups")
                .whereEqualTo(
                        "joinCode",
                        code
                )
                .get()
                .addOnSuccessListener(query -> {

                    if (query.isEmpty()) return;

                    DocumentSnapshot doc =
                            query.getDocuments()
                                    .get(0);

                    GroupModel group =
                            doc.toObject(
                                    GroupModel.class
                            );

                    if (group == null) return;

                    List<String> members =
                            group.getMembers();

                    if (members == null) {
                        members = new ArrayList<>();
                    }

                    if (members.contains(uid)) {
                        return;
                    }

                    members.add(uid);

                    doc.getReference()
                            .update(
                                    "members",
                                    members
                            );
                });
    }

    @Override
    protected void onCleared() {
        super.onCleared();

        if (listener != null) {
            listener.remove();
        }
    }
}
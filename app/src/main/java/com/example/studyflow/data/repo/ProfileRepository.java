package com.example.studyflow.data.repo;

import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileRepository {

    private final FirebaseFirestore db =
            FirebaseFirestore.getInstance();

    public FirebaseFirestore getDb() {
        return db;
    }
}
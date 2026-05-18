package com.example.studyflow.data.repo;

import com.google.firebase.auth.FirebaseAuth;

public class AuthRepository {
    private FirebaseAuth auth;
    public AuthRepository() {
        auth = FirebaseAuth.getInstance();
    }
    public FirebaseAuth getAuth() {
        return auth;
    }
}

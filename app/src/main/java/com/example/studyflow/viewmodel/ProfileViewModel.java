package com.example.studyflow.viewmodel;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.firestore.DocumentSnapshot;
import com.example.studyflow.data.repo.ProfileRepository;

import java.util.HashMap;
import java.util.Map;

public class ProfileViewModel extends ViewModel {

    private final ProfileRepository repository =
            new ProfileRepository();

    public MutableLiveData<DocumentSnapshot>
            userLiveData = new MutableLiveData<>();

    // =====================
    // LOAD USER
    // =====================

    public void loadUser(String userId) {

        repository.getDb()
                .collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(userLiveData::setValue);
    }

    // =====================
    // UPDATE PROFILE
    // =====================

    public void updateProfile(
            String userId,
            String fullName,
            String dob,
            String gender,
            String avatarUrl,
            Runnable onSuccess,
            Runnable onFailure
    ) {

        Map<String, Object> updates =
                new HashMap<>();

        updates.put("fullName", fullName);

        updates.put("dob", dob);

        updates.put("male", gender);

        updates.put("avatarUrl", avatarUrl);

        repository.getDb()
                .collection("users")
                .document(userId)
                .update(updates)
                .addOnSuccessListener(unused -> {

                    if (onSuccess != null)
                        onSuccess.run();
                })
                .addOnFailureListener(e -> {

                    if (onFailure != null)
                        onFailure.run();
                });
    }
}
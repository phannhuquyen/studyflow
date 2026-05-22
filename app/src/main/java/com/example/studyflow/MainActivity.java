package com.example.studyflow;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.studyflow.ui.document.DocumentFragment;
import com.example.studyflow.ui.focus.FocusFragment;
import com.example.studyflow.ui.groups.GroupsFragment;
import com.example.studyflow.ui.home.HomeFragment;
import com.example.studyflow.ui.profile.ProfileActivity;
import com.example.studyflow.ui.schedule.ScheduleFragment;
import com.example.studyflow.ui.setting.SettingActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.example.studyflow.ui.more.MoreFragment;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        saveFcmToken();

        initViews();

        replaceFragment(new HomeFragment());

        bottomNav.setOnItemSelectedListener(item -> {

            Fragment fragment = null;

            if (item.getItemId() == R.id.nav_home) {

                fragment = new HomeFragment();

            } else if (item.getItemId() == R.id.nav_schedule) {

                fragment = new ScheduleFragment();

            } else if (item.getItemId() == R.id.nav_focus) {

                fragment = new FocusFragment();

            } else if (item.getItemId() == R.id.nav_document) {

                fragment = new DocumentFragment();
            }
            else if (item.getItemId() == R.id.nav_more) {

                fragment = new MoreFragment();
            }
            else if (item.getItemId() == R.id.nav_groups) {

                fragment = new GroupsFragment();
            }

            if (fragment != null) {

                replaceFragment(fragment);
            }

            return true;
        });
        String openFragment =
                getIntent().getStringExtra("openFragment");

        if (openFragment != null
                && openFragment.equals("groups")) {

            bottomNav.setSelectedItemId(
                    R.id.nav_groups
            );
        }


    }

    private void initViews() {
        bottomNav = findViewById(R.id.bottomNav);
    }

    private void replaceFragment(Fragment fragment) {

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
    private void saveFcmToken() {

        String uid =
                FirebaseAuth.getInstance().getUid();

        if (uid == null) return;

        FirebaseMessaging.getInstance()
                .getToken()
                .addOnSuccessListener(token -> {

                    FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(uid)
                            .update("fcmToken", token);
                });
    }

}
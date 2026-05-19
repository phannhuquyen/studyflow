package com.example.studyflow;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.studyflow.ui.document.DocumentFragment;
import com.example.studyflow.ui.focus.FocusFragment;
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

            if (fragment != null) {

                replaceFragment(fragment);
            }

            return true;
        });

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

}
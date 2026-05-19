package com.example.studyflow.ui.more;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.studyflow.R;
import com.example.studyflow.ui.profile.ProfileActivity;
import com.example.studyflow.ui.setting.SettingActivity;

public class MoreFragment extends Fragment {

    LinearLayout layoutProfile, layoutSetting;

    public MoreFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_more,
                container,
                false
        );

        layoutProfile = view.findViewById(R.id.layoutProfile);

        layoutSetting = view.findViewById(R.id.layoutSetting);

        // PROFILE

        layoutProfile.setOnClickListener(v -> {

            startActivity(
                    new Intent(getActivity(),
                            ProfileActivity.class)
            );
        });

        // SETTING

        layoutSetting.setOnClickListener(v -> {

            startActivity(
                    new Intent(getActivity(),
                            SettingActivity.class)
            );
        });

        return view;
    }
}
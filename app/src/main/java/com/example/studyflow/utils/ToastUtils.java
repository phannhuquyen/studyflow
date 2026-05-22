package com.example.studyflow.utils;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.studyflow.R;

public class ToastUtils {

    public static void show(Context context,
                            String message) {

        LayoutInflater inflater =
                LayoutInflater.from(context);

        View view =
                inflater.inflate(
                        R.layout.toast_custom,
                        null
                );

        TextView tvToast =
                view.findViewById(R.id.tvToast);

        tvToast.setText(message);

        Toast toast =
                new Toast(context);

        toast.setDuration(Toast.LENGTH_SHORT);

        toast.setView(view);

        toast.show();
    }
}
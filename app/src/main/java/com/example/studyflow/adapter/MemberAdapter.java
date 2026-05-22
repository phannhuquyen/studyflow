package com.example.studyflow.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studyflow.R;
import com.example.studyflow.data.model.User;
import com.example.studyflow.ui.group.MemberProfileActivity;

import java.util.List;

public class MemberAdapter
        extends RecyclerView.Adapter<MemberAdapter.ViewHolder> {

    private final Context context;

    private final List<User> list;

    public MemberAdapter(Context context,
                         List<User> list) {

        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view =
                LayoutInflater.from(context)
                        .inflate(
                                R.layout.item_member,
                                parent,
                                false
                        );

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {

        User user = list.get(position);

        holder.tvName.setText(
                user.getFullName()
        );

        Glide.with(context)
                .load(user.getAvatarUrl())
                .placeholder(R.drawable.ic_profile)
                .into(holder.imgAvatar);

        holder.imgAvatar.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            context,
                            MemberProfileActivity.class
                    );

            intent.putExtra(
                    "userId",
                    user.getUserId()
            );

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder
            extends RecyclerView.ViewHolder {

        ImageView imgAvatar;

        TextView tvName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            imgAvatar =
                    itemView.findViewById(R.id.imgAvatar);

            tvName =
                    itemView.findViewById(R.id.tvName);
        }
    }
}
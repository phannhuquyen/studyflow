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
import com.example.studyflow.data.model.GroupModel;
import com.example.studyflow.ui.group.MessageActivity;

import java.util.List;

public class GroupAdapter
        extends RecyclerView.Adapter<GroupAdapter.ViewHolder> {

    Context context;

    List<GroupModel> list;

    public GroupAdapter(Context context,
                        List<GroupModel> list) {

        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view =
                LayoutInflater.from(context)
                        .inflate(R.layout.item_group,
                                parent,
                                false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        GroupModel group = list.get(position);

        holder.tvName.setText(group.getName());

        holder.tvLastMessage
                .setText(group.getLastMessage());

        Glide.with(context)
                .load(group.getAvatarUrl())
                .placeholder(R.drawable.ic_group)
                .into(holder.imgGroup);

        holder.itemView.setOnClickListener(v -> {

            Intent intent =
                    new Intent(context,
                            MessageActivity.class);

            intent.putExtra(
                    "groupId",
                    group.getGroupId());

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder
            extends RecyclerView.ViewHolder {

        ImageView imgGroup;

        TextView tvName, tvLastMessage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            imgGroup =
                    itemView.findViewById(R.id.imgGroup);

            tvName =
                    itemView.findViewById(R.id.tvGroupName);

            tvLastMessage =
                    itemView.findViewById(R.id.tvLastMessage);
        }
    }
}
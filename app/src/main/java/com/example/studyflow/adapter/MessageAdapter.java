package com.example.studyflow.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.studyflow.R;
import com.example.studyflow.data.model.Message;
import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter
        extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_ME = 1;
    private static final int TYPE_OTHER = 0;

    private final Context context;

    private final List<Message> messageList;

    public MessageAdapter(Context context,
                          List<Message> messageList) {

        this.context = context;
        this.messageList = messageList;
    }

    @Override
    public int getItemViewType(int position) {

        String currentUid =
                FirebaseAuth.getInstance().getUid();

        if (messageList.get(position)
                .getSenderId()
                .equals(currentUid)) {

            return TYPE_ME;
        }

        return TYPE_OTHER;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view;

        if (viewType == TYPE_ME) {

            view = LayoutInflater.from(context)
                    .inflate(
                            R.layout.item_message_me,
                            parent,
                            false
                    );

            return new MeViewHolder(view);

        } else {

            view = LayoutInflater.from(context)
                    .inflate(
                            R.layout.item_message_other,
                            parent,
                            false
                    );

            return new OtherViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(
            @NonNull RecyclerView.ViewHolder holder,
            int position
    ) {

        Message message = messageList.get(position);

        SimpleDateFormat sdf =
                new SimpleDateFormat(
                        "HH:mm",
                        Locale.getDefault()
                );

        String time =
                sdf.format(
                        new Date(message.getTimestamp())
                );

        // =========================
        // MESSAGE ME
        // =========================

        if (holder instanceof MeViewHolder) {

            MeViewHolder meHolder =
                    (MeViewHolder) holder;

            meHolder.tvMessage.setText(
                    message.getContent()
            );

            meHolder.tvTime.setText(time);
        }

        // =========================
        // MESSAGE OTHER
        // =========================

        else if (holder instanceof OtherViewHolder) {

            OtherViewHolder otherHolder =
                    (OtherViewHolder) holder;

            otherHolder.tvName.setText(
                    message.getSenderName()
            );

            otherHolder.tvMessage.setText(
                    message.getContent()
            );

            otherHolder.tvTime.setText(time);

            Glide.with(context)
                    .load(message.getSenderAvatar())
                    .placeholder(R.drawable.ic_profile)
                    .into(otherHolder.imgAvatar);
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    // =========================
    // VIEW HOLDER ME
    // =========================

    static class MeViewHolder
            extends RecyclerView.ViewHolder {

        TextView tvMessage;
        TextView tvTime;

        public MeViewHolder(@NonNull View itemView) {
            super(itemView);

            tvMessage =
                    itemView.findViewById(R.id.tvMessage);

            tvTime =
                    itemView.findViewById(R.id.tvTime);
        }
    }

    // =========================
    // VIEW HOLDER OTHER
    // =========================

    static class OtherViewHolder
            extends RecyclerView.ViewHolder {

        ImageView imgAvatar;

        View onlineDot;

        TextView tvName;
        TextView tvMessage;
        TextView tvTime;

        public OtherViewHolder(@NonNull View itemView) {
            super(itemView);

            imgAvatar =
                    itemView.findViewById(R.id.imgAvatar);

            onlineDot =
                    itemView.findViewById(R.id.onlineDot);

            tvName =
                    itemView.findViewById(R.id.tvName);

            tvMessage =
                    itemView.findViewById(R.id.tvMessage);

            tvTime =
                    itemView.findViewById(R.id.tvTime);
        }
    }
}
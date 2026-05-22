package com.example.studyflow.ui.schedule;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studyflow.R;
import com.example.studyflow.data.model.Schedule;

import java.util.ArrayList;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {

    private final List<Schedule> schedules = new ArrayList<>();
    private final Context context;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Schedule schedule);
    }

    public ScheduleAdapter(Context context) {
        this.context = context;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setSchedules(List<Schedule> schedules) {
        this.schedules.clear();
        this.schedules.addAll(schedules);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_schedule, parent, false);
        return new ScheduleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleViewHolder holder, int position) {
        Schedule schedule = schedules.get(position);
        holder.bind(schedule);
    }

    @Override
    public int getItemCount() {
        return schedules.size();
    }

    class ScheduleViewHolder extends RecyclerView.ViewHolder {

        View viewTypeIndicator;
        TextView tvScheduleType;
        TextView tvScheduleTime;
        TextView tvScheduleTitle;
        TextView tvScheduleLocation;

        public ScheduleViewHolder(@NonNull View itemView) {
            super(itemView);
            viewTypeIndicator = itemView.findViewById(R.id.view_type_indicator);
            tvScheduleType = itemView.findViewById(R.id.tv_schedule_type);
            tvScheduleTime = itemView.findViewById(R.id.tv_schedule_time);
            tvScheduleTitle = itemView.findViewById(R.id.tv_schedule_title);
            tvScheduleLocation = itemView.findViewById(R.id.tv_schedule_location);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(schedules.get(position));
                }
            });
        }

        public void bind(Schedule schedule) {
            tvScheduleTitle.setText(schedule.getTitle());
            tvScheduleTime.setText(schedule.getStartTime() + " - " + schedule.getEndTime());
            tvScheduleLocation.setText(schedule.getLocation());

            int colorResId = R.color.schedule_lecture;
            int bgColorId = 0;
            String typeText = "Bài giảng";

            if (schedule.getType() == Schedule.ScheduleType.EXAM) {
                colorResId = R.color.schedule_exam;
                typeText = "Giữa kỳ / Cảnh báo";
                bgColorId = Color.parseColor("#FFEBEE"); // light red
            } else if (schedule.getType() == Schedule.ScheduleType.DEADLINE) {
                colorResId = R.color.schedule_deadline;
                typeText = "Hạn chót";
                bgColorId = Color.parseColor("#FFF3E0"); // light orange
            } else {
                colorResId = R.color.schedule_lecture;
                typeText = "Bài giảng";
                bgColorId = Color.parseColor("#E3F2FD"); // light blue
            }

            int color = context.getResources().getColor(colorResId, null);
            viewTypeIndicator.setBackgroundColor(color);
            tvScheduleType.setTextColor(color);
            tvScheduleType.setText(typeText);
            
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(bgColorId);
            bg.setCornerRadius(8f);
            tvScheduleType.setBackground(bg);
        }
    }
}

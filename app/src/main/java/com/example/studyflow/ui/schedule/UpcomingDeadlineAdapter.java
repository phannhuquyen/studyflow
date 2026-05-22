package com.example.studyflow.ui.schedule;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studyflow.R;
import com.example.studyflow.data.model.Schedule;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class UpcomingDeadlineAdapter extends RecyclerView.Adapter<UpcomingDeadlineAdapter.DeadlineViewHolder> {

    private final List<Schedule> deadlines = new ArrayList<>();

    public void setDeadlines(List<Schedule> list) {
        deadlines.clear();
        deadlines.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DeadlineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_upcoming_deadline, parent, false);
        return new DeadlineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeadlineViewHolder holder, int position) {
        holder.bind(deadlines.get(position));
    }

    @Override
    public int getItemCount() {
        return deadlines.size();
    }

    static class DeadlineViewHolder extends RecyclerView.ViewHolder {

        final TextView tvCountdown;
        final TextView tvDeadlineSubject;
        final TextView tvDeadlineTime;

        DeadlineViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCountdown = itemView.findViewById(R.id.tv_countdown);
            tvDeadlineSubject = itemView.findViewById(R.id.tv_deadline_subject);
            tvDeadlineTime = itemView.findViewById(R.id.tv_deadline_time);
        }

        public void bind(Schedule deadline) {
            long dateMillis = deadline.getDate();
            LocalDate deadlineDate = Instant.ofEpochMilli(dateMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
            LocalDate today = LocalDate.now();

            // Tính khoảng cách ngày
            long daysBetween = ChronoUnit.DAYS.between(today, deadlineDate);

            if (daysBetween <= 0) {
                tvCountdown.setText("Hạn chót: HÔM NAY!");
                tvCountdown.setBackgroundResource(R.drawable.bg_rounded_red); // Báo động đỏ
            } else if (daysBetween == 1) {
                tvCountdown.setText("Ngày mai");
                tvCountdown.setBackgroundResource(R.drawable.bg_rounded_orange); // Cảnh báo
            } else {
                tvCountdown.setText("Còn " + daysBetween + " ngày");
                tvCountdown.setBackgroundResource(R.drawable.bg_rounded_yellow); // Nhắc nhở nhẹ
            }

            // Tên deadline
            tvDeadlineSubject.setText(deadline.getTitle());

            // Hiển thị giờ hạn chót
            String endTime = deadline.getEndTime();
            if (endTime != null && !endTime.isEmpty()) {
                tvDeadlineTime.setText("Hạn chót: " + endTime);
            } else {
                tvDeadlineTime.setText("Hạn chót: " + deadlineDate.toString());
            }
        }
    }
}

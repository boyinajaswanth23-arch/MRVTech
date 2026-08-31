package com.example.loginpage;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.ViewHolder> {

    Context context;
    List<AttendanceModel> list;

    public AttendanceAdapter(Context context, List<AttendanceModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_attendance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        AttendanceModel model = list.get(position);

        // Set basic data
        holder.subjectName.setText(model.getSubjectName());
        holder.subjectCode.setText(model.getSubjectCode());

        int total = model.getTotalClasses();
        int attended = model.getAttendedClasses();

        holder.classes.setText("Conducted: " + total + "  |  Attended: " + attended);

        // 🔥 Calculate percentage
        double percentage = 0;
        if (total != 0) {
            percentage = (attended * 100.0) / total;
        }

        int percentInt = (int) percentage;

        holder.percentage.setText("Attendance: " + percentInt + "%");

        // Progress bar
        holder.progressBar.setProgress(percentInt);

        // 🔥 Status Logic
        if (percentInt < 75) {
            holder.status.setText("LOW");
            holder.status.setBackgroundColor(context.getResources().getColor(android.R.color.holo_red_light));
        } else {
            holder.status.setText("SAFE");
            holder.status.setBackgroundColor(context.getResources().getColor(android.R.color.holo_green_light));
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView subjectName, subjectCode, classes, percentage, status;
        ProgressBar progressBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            subjectName = itemView.findViewById(R.id.subjectName);
            subjectCode = itemView.findViewById(R.id.subjectCode);
            classes = itemView.findViewById(R.id.classes);
            percentage = itemView.findViewById(R.id.percentage);
            status = itemView.findViewById(R.id.status);
            progressBar = itemView.findViewById(R.id.progressBar);
        }
    }
}

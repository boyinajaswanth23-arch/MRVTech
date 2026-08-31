package com.example.loginpage;

import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MarksAdapter extends RecyclerView.Adapter<MarksAdapter.ViewHolder> {

    List<MarksModel> list;

    public MarksAdapter(List<MarksModel> list) {
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView subject, mark, credit, status;

        public ViewHolder(View v) {
            super(v);
            subject = v.findViewById(R.id.subject);
            mark = v.findViewById(R.id.marks);
            credit = v.findViewById(R.id.credit);
            status = v.findViewById(R.id.status);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_marks, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MarksModel m = list.get(position);

        holder.subject.setText(m.subject);

        // ✅ FIX: SHOW MARKS FOR MID, GRADE FOR SEM
        if (m.credits == 0) {
            // MID → show marks
            holder.mark.setText(String.valueOf(m.marks));
        } else {
            // SEM → show grade
            holder.mark.setText(getGrade(m.marks));
        }

        holder.credit.setText(String.valueOf(m.credits));
        holder.status.setText(m.status);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // ✅ GRADE LOGIC
    private String getGrade(int marks) {
        if (marks >= 90) return "O";
        else if (marks >= 80) return "A+";
        else if (marks >= 70) return "A";
        else if (marks >= 60) return "B+";
        else if (marks >= 50) return "B";
        else if (marks >= 40) return "C";
        else return "F";
    }
}
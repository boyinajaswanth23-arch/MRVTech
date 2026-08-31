package com.example.loginpage;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SemesterFragment extends Fragment {

    TextView txtMarks, txtTotal, txtSGPA, txtCGPA;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_marks, container, false);

        txtMarks = view.findViewById(R.id.txtMarks);
        txtTotal = view.findViewById(R.id.txtTotal);
        txtSGPA = view.findViewById(R.id.txtSGPA);
        txtCGPA = view.findViewById(R.id.txtCGPA);
        txtMarks.setText("NEW CODE RUNNING");

        String roll = null;
        if (getArguments() != null) {
            roll = getArguments().getString("roll");
        }

        if (TextUtils.isEmpty(roll)) {
            Toast.makeText(getContext(), "Roll number missing", Toast.LENGTH_SHORT).show();
            txtMarks.setText("Error: Roll not found");
            return view;
        }

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("marks")
                .child(roll)
                .child("Semester");

        txtMarks.setText("Loading...");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (!snapshot.exists()) {
                    txtMarks.setText("No semester data found");
                    txtTotal.setText("Total Marks: -");
                    txtSGPA.setText("SGPA: -");
                    txtCGPA.setText("CGPA: -");
                    return;
                }

                double totalPoints = 0;
                int totalCredits = 0;

                StringBuilder data = new StringBuilder();

                for (DataSnapshot sub : snapshot.getChildren()) {

                    String subject = sub.getKey();

                    Long marksLong = sub.child("marks").getValue(Long.class);
                    Long creditsLong = sub.child("credits").getValue(Long.class);
                    String status = sub.child("status").getValue(String.class);

                    if (marksLong == null || creditsLong == null) {
                        data.append(subject).append(" : Invalid data\n");
                        continue;
                    }

                    int marks = marksLong.intValue();
                    int credits = creditsLong.intValue();

                    int gradePoint;
                    String grade;

                    // ✅ FAIL LOGIC
                    if (status != null && status.equalsIgnoreCase("fail")) {
                        gradePoint = 0;
                        grade = "F";
                    } else {
                        gradePoint = getGradePoint(marks);
                        grade = getGrade(marks);
                    }

                    totalPoints += gradePoint * credits;
                    totalCredits += credits;

                    // ✅ CLEAN DISPLAY (NO MARKS)
                    data.append(subject)
                            .append(" (Grade: ")
                            .append(grade)
                            .append(", Credits: ")
                            .append(credits)
                            .append(", Status: ")
                            .append(status != null ? status : "-")
                            .append(")\n");
                }

                txtMarks.setText(data.toString());

                // You can hide total marks since you're not showing marks
                txtTotal.setText("Total Credits: " + totalCredits);

                double sgpa = totalCredits > 0 ? totalPoints / totalCredits : 0;
                txtSGPA.setText(String.format("SGPA: %.2f", sgpa));

                txtCGPA.setText("CGPA: -");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                txtMarks.setText("Failed to load data");
                txtTotal.setText("Total: -");
                txtSGPA.setText("SGPA: -");
                txtCGPA.setText("CGPA: -");
            }
        });

        return view;
    }

    private int getGradePoint(int marks) {
        if (marks >= 90) return 10;
        else if (marks >= 80) return 9;
        else if (marks >= 70) return 8;
        else if (marks >= 60) return 7;
        else if (marks >= 50) return 6;
        else if (marks >= 40) return 5;
        else return 0;
    }

    // ✅ Grade letters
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


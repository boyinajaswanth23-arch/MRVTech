package com.example.loginpage;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // ✅ ADDED
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;

import java.util.*;

public class MarksActivity extends AppCompatActivity {

    Spinner semSpinner, typeSpinner;
    Button loadBtn;
    RecyclerView recyclerView;

    TextView totalMarksTv, totalCreditsTv, sgpaTv, cgpaTv;

    List<MarksModel> list;
    MarksAdapter adapter;

    String roll;

    String[] sems = {"sem1","sem2","sem3","sem4","sem5","sem6","sem7","sem8"};
    String[] types = {"mid1","mid2","semester"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_marks);

        // ✅ TOOLBAR SETUP
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        roll = getIntent().getStringExtra("roll");

        semSpinner = findViewById(R.id.semSpinner);
        typeSpinner = findViewById(R.id.typeSpinner);
        loadBtn = findViewById(R.id.loadBtn);
        recyclerView = findViewById(R.id.recyclerView);

        totalMarksTv = findViewById(R.id.totalMarksTv);
        totalCreditsTv = findViewById(R.id.totalCreditsTv);
        sgpaTv = findViewById(R.id.sgpaTv);
        cgpaTv = findViewById(R.id.cgpaTv);

        semSpinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, sems));
        typeSpinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, types));

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        list = new ArrayList<>();
        adapter = new MarksAdapter(list);
        recyclerView.setAdapter(adapter);

        loadBtn.setOnClickListener(v -> loadData());
    }

    // ✅ BACK BUTTON FUNCTION
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void loadData() {
        String sem = semSpinner.getSelectedItem().toString();
        String type = typeSpinner.getSelectedItem().toString();

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Marks");

        list.clear();
        totalMarksTv.setText("");
        totalCreditsTv.setText("");
        sgpaTv.setText("");
        cgpaTv.setText("");

        if (type.equals("semester")) {

            ref.child(roll)
                    .child(sem)
                    .child("semester")
                    .addListenerForSingleValueEvent(new ValueEventListener() {

                        @Override
                        public void onDataChange(DataSnapshot snapshot) {

                            double totalPoints = 0;
                            int totalCredits = 0;

                            for (DataSnapshot ds : snapshot.getChildren()) {

                                String subject = ds.getKey();

                                Integer marksObj = ds.child("marks").getValue(Integer.class);
                                Integer creditsObj = ds.child("credits").getValue(Integer.class);
                                String status = ds.child("status").getValue(String.class);

                                int marks = (marksObj != null) ? marksObj : 0;
                                int credits = (creditsObj != null) ? creditsObj : 0;

                                int gradePoint;

                                if (status != null && status.equalsIgnoreCase("fail")) {
                                    gradePoint = 0;
                                } else {
                                    gradePoint = getGradePoint(marks);
                                }

                                totalPoints += gradePoint * credits;
                                totalCredits += credits;

                                status = (status != null) ? status : "-";

                                list.add(new MarksModel(subject, marks, credits, status));
                            }

                            adapter.notifyDataSetChanged();

                            totalCreditsTv.setText("Total Credits: " + totalCredits);

                            double sgpa = totalCredits > 0 ? totalPoints / totalCredits : 0;
                            sgpaTv.setText(String.format("SGPA: %.2f", sgpa));

                            calculateCGPA(ref, sem);
                        }

                        @Override
                        public void onCancelled(DatabaseError error) {}
                    });

        } else {

            ref.child(roll)
                    .child(sem)
                    .child("mids")
                    .child(type)
                    .addListenerForSingleValueEvent(new ValueEventListener() {

                        @Override
                        public void onDataChange(DataSnapshot snapshot) {
                            int totalMarks = 0;

                            list.clear();

                            for (DataSnapshot ds : snapshot.getChildren()) {
                                String subject = ds.getKey();

                                Integer marksObj = ds.getValue(Integer.class);
                                int marks = (marksObj != null) ? marksObj : 0;

                                totalMarks += marks;

                                list.add(new MarksModel(subject, marks, 0, "-"));
                            }

                            adapter.notifyDataSetChanged();

                            totalMarksTv.setText("Total Marks: " + totalMarks);

                            totalCreditsTv.setText("");
                            sgpaTv.setText("");
                            cgpaTv.setText("");
                        }

                        @Override
                        public void onCancelled(DatabaseError error) {}
                    });
        }
    }

    private void calculateCGPA(DatabaseReference ref, String currentSem) {

        ref.child(roll).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                double totalPoints = 0;
                int totalCredits = 0;

                for (String sem : sems) {

                    if (!snapshot.hasChild(sem)) break;

                    DataSnapshot semSnap = snapshot.child(sem).child("semester");

                    for (DataSnapshot ds : semSnap.getChildren()) {

                        Integer marksObj = ds.child("marks").getValue(Integer.class);
                        Integer creditsObj = ds.child("credits").getValue(Integer.class);
                        String status = ds.child("status").getValue(String.class);

                        int marks = (marksObj != null) ? marksObj : 0;
                        int credits = (creditsObj != null) ? creditsObj : 0;

                        int gradePoint;

                        if (status != null && status.equalsIgnoreCase("fail")) {
                            gradePoint = 0;
                        } else {
                            gradePoint = getGradePoint(marks);
                        }

                        totalPoints += gradePoint * credits;
                        totalCredits += credits;
                    }

                    if (sem.equals(currentSem)) break;
                }

                double cgpa = totalCredits > 0 ? totalPoints / totalCredits : 0;
                cgpaTv.setText(String.format("CGPA: %.2f", cgpa));
            }

            @Override
            public void onCancelled(DatabaseError error) {}
        });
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
}
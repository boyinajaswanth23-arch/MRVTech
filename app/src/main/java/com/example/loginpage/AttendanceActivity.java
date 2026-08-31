package com.example.loginpage;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class AttendanceActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    AttendanceAdapter adapter;
    ArrayList<AttendanceModel> list;

    DatabaseReference reference;

    Spinner spinnerSemester;
    TextView textOverall;

    String rollNo;
    String selectedSemester = "Sem1";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendence);

        // 🔝 TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Attendance");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // 🔽 INIT VIEWS
        recyclerView = findViewById(R.id.recyclerViewAttendance);
        spinnerSemester = findViewById(R.id.spinnerSemester);
        textOverall = findViewById(R.id.textOverall);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        list = new ArrayList<>();
        adapter = new AttendanceAdapter(this, list);
        recyclerView.setAdapter(adapter);

        // 🔥 GET ROLL NUMBER
        rollNo = getIntent().getStringExtra("roll");
        if (rollNo == null || rollNo.isEmpty()) {
            Toast.makeText(this, "Roll number missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 🔽 SEMESTER LIST
        String[] semesters = {"Sem1", "Sem2", "Sem3", "Sem4", "Sem5", "Sem6", "Sem7", "Sem8"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                semesters);
        spinnerSemester.setAdapter(spinnerAdapter);

        // 🔥 HANDLE SEMESTER CHANGE
        spinnerSemester.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSemester = semesters[position];

                // 🔥 UPDATE FIREBASE PATH
                reference = FirebaseDatabase.getInstance()
                        .getReference("Attendance")
                        .child(rollNo)
                        .child(selectedSemester);

                fetchData();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void fetchData() {
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear();

                int totalAttended = 0;
                int totalClasses = 0;

                if (!snapshot.exists()) {
                    textOverall.setText("Overall Attendance: 0%");
                    adapter.notifyDataSetChanged();
                    return;
                }

                for (DataSnapshot data : snapshot.getChildren()) {
                    AttendanceModel model = data.getValue(AttendanceModel.class);
                    if (model != null) {
                        list.add(model);
                        totalAttended += model.getAttendedClasses();
                        totalClasses += model.getTotalClasses();
                    }
                }

                // ✅ CALCULATE OVERALL %
                if (totalClasses > 0) {
                    int percentage = (int) ((totalAttended * 100.0f) / totalClasses);
                    textOverall.setText("Overall Attendance: " + percentage + "%");

                    // 🎨 COLOR LOGIC
                    if (percentage < 75) {
                        textOverall.setTextColor(Color.RED);
                    } else {
                        textOverall.setTextColor(Color.parseColor("#4CAF50"));
                    }
                } else {
                    textOverall.setText("Overall Attendance: 0%");
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AttendanceActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 🔙 BACK BUTTON HANDLER
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
package com.example.loginpage;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class UploadAttendanceActivity extends AppCompatActivity {

    EditText rollNumber, subjectName, subjectCode, totalClasses, attendedClasses;
    Spinner semesterSpinner;
    Button uploadBtn;

    DatabaseReference reference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_uploadattendance);

        // 🔝 TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Upload Attendance");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // 🔽 INIT VIEWS
        rollNumber = findViewById(R.id.rollNumber);
        subjectName = findViewById(R.id.subjectName);
        subjectCode = findViewById(R.id.subjectCode);
        totalClasses = findViewById(R.id.totalClasses);
        attendedClasses = findViewById(R.id.attendedClasses);
        semesterSpinner = findViewById(R.id.semesterSpinner);
        uploadBtn = findViewById(R.id.uploadBtn);

        // 🔥 Spinner Data
        String[] semesters = {"Sem1", "Sem2", "Sem3", "Sem4","Sem5","Sem6","Sem7","Sem8"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, semesters);
        semesterSpinner.setAdapter(adapter);

        reference = FirebaseDatabase.getInstance().getReference("Attendance");

        uploadBtn.setOnClickListener(v -> uploadAttendance());
    }

    private void uploadAttendance() {

        String roll = rollNumber.getText().toString().trim();
        String sem = semesterSpinner.getSelectedItem().toString();
        String subName = subjectName.getText().toString().trim();
        String subCode = subjectCode.getText().toString().trim();
        String totalStr = totalClasses.getText().toString().trim();
        String attendedStr = attendedClasses.getText().toString().trim();

        // 🔥 VALIDATION
        if (roll.isEmpty() || subName.isEmpty() || subCode.isEmpty()
                || totalStr.isEmpty() || attendedStr.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int total = Integer.parseInt(totalStr);
        int attended = Integer.parseInt(attendedStr);

        if (attended > total) {
            Toast.makeText(this, "Attended cannot be greater than total", Toast.LENGTH_SHORT).show();
            return;
        }

        // 🔥 DATA MAP
        HashMap<String, Object> map = new HashMap<>();
        map.put("subjectName", subName);
        map.put("subjectCode", subCode);
        map.put("totalClasses", total);
        map.put("attendedClasses", attended);

        // 🔥 STORE USING SUBJECT CODE (IMPORTANT)
        reference.child(roll)
                .child(sem)
                .child(subCode)
                .setValue(map)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Uploaded Successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to Upload", Toast.LENGTH_SHORT).show();
                });
    }

    // 🔙 BACK BUTTON HANDLER
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

package com.example.loginpage;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddStudentActivity extends AppCompatActivity {

    EditText rollNumber, name, email;
    Spinner branchSpinner, yearSpinner, semesterSpinner;
    Button addStudentButton;

    FirebaseAuth mAuth;
    DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        // Connect UI
        rollNumber = findViewById(R.id.rollNumber);
        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        branchSpinner = findViewById(R.id.branchSpinner);
        yearSpinner = findViewById(R.id.yearSpinner);
        semesterSpinner = findViewById(R.id.semesterSpinner);
        addStudentButton = findViewById(R.id.addStudentButton);

        // Spinner Data
        String[] branches = {"CSE", "ECE", "EEE", "MECH", "CIVIL"};
        String[] years = {"1st Year", "2nd Year", "3rd Year", "4th Year"};
        String[] semesters = {"Sem 1", "Sem 2", "Sem 3", "Sem 4", "Sem 5", "Sem 6", "Sem 7", "Sem 8"};

        branchSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, branches));
        yearSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, years));
        semesterSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, semesters));

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("students");

        // Button click
        addStudentButton.setOnClickListener(v -> {

            String roll = rollNumber.getText().toString().trim();
            String studentName = name.getText().toString().trim();
            String studentEmail = email.getText().toString().trim();
            String branch = branchSpinner.getSelectedItem().toString();
            String year = yearSpinner.getSelectedItem().toString();
            String semester = semesterSpinner.getSelectedItem().toString();

            if (roll.isEmpty() || studentName.isEmpty() || studentEmail.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Default password for new student
            String password = "123456";

            // 1️⃣ Create Firebase Auth User
            mAuth.createUserWithEmailAndPassword(studentEmail, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            String userId = mAuth.getCurrentUser().getUid();

                            // 2️⃣ Create Student object with role included
                            Student student = new Student(
                                    roll,
                                    studentName,
                                    studentEmail,
                                    branch,
                                    year,
                                    semester,
                                    "student"  // ✅ role added here
                            );

                            // 3️⃣ Save in Firebase Realtime Database
                            databaseReference.child(userId).setValue(student)
                                    .addOnCompleteListener(task1 -> {
                                        if (task1.isSuccessful()) {
                                            Toast.makeText(this, "Student Added Successfully", Toast.LENGTH_SHORT).show();

                                            // Clear fields after adding
                                            rollNumber.setText("");
                                            name.setText("");
                                            email.setText("");
                                            branchSpinner.setSelection(0);
                                            yearSpinner.setSelection(0);
                                            semesterSpinner.setSelection(0);

                                        } else {
                                            Toast.makeText(this, "Database Error", Toast.LENGTH_SHORT).show();
                                        }
                                    });

                        } else {
                            Toast.makeText(this, "Auth Failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        });

    }
}
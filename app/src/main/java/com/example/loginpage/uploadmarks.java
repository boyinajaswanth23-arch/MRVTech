package com.example.loginpage;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // ✅ ADDED
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class uploadmarks extends AppCompatActivity {

    EditText rollNumber, marks;
    AutoCompleteTextView subjectInput;
    Spinner semSpinner, midSpinner;
    Button uploadMarksButton;

    String[] subjects = {"Maths","Physics","Chemistry","Java","Operating Systems"};
    String[] sems = {"sem1","sem2","sem3","sem4","sem5","sem6","sem7","sem8"};
    String[] mids = {"mid1","mid2","semester"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_uploadmarks);

        // ✅ TOOLBAR SETUP
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        rollNumber = findViewById(R.id.rollNumber);
        marks = findViewById(R.id.marks);
        subjectInput = findViewById(R.id.subjectInput);
        semSpinner = findViewById(R.id.semSpinner);
        midSpinner = findViewById(R.id.midSpinner);
        uploadMarksButton = findViewById(R.id.uploadMarksButton);

        // SUBJECT DROPDOWN
        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                subjects
        );

        subjectInput.setAdapter(subjectAdapter);
        subjectInput.setThreshold(0);

        subjectInput.setOnClickListener(v -> subjectInput.showDropDown());

        subjectInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) subjectInput.showDropDown();
        });

        subjectInput.setOnItemClickListener((parent, view, position, id) -> {
            String selected = parent.getItemAtPosition(position).toString();
            subjectInput.setText(selected);
        });

        // Semester spinner
        semSpinner.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                sems
        ));

        // Mid/Semester spinner
        midSpinner.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                mids
        ));

        uploadMarksButton.setOnClickListener(v -> {

            String roll = rollNumber.getText().toString().trim();
            String subject = subjectInput.getText().toString().trim();
            String selectedSem = semSpinner.getSelectedItem().toString();
            String selectedType = midSpinner.getSelectedItem().toString();
            String markStr = marks.getText().toString().trim();

            if (roll.isEmpty() || subject.isEmpty() || markStr.isEmpty()) {
                Toast.makeText(this, "Enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int mark = Integer.parseInt(markStr);

            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Marks");

            if (selectedType.equals("mid1") || selectedType.equals("mid2")) {

                ref.child(roll)
                        .child(selectedSem)
                        .child("mids")
                        .child(selectedType)
                        .child(subject)
                        .setValue(mark);

            } else {

                int credits = getCredits(subject);
                String status = mark >= 40 ? "Pass" : "Fail";

                ref.child(roll)
                        .child(selectedSem)
                        .child("semester")
                        .child(subject)
                        .child("marks")
                        .setValue(mark);

                ref.child(roll)
                        .child(selectedSem)
                        .child("semester")
                        .child(subject)
                        .child("credits")
                        .setValue(credits);

                ref.child(roll)
                        .child(selectedSem)
                        .child("semester")
                        .child(subject)
                        .child("status")
                        .setValue(status);
            }

            Toast.makeText(this, "Marks Uploaded", Toast.LENGTH_SHORT).show();
        });
    }

    // ✅ BACK BUTTON FUNCTION
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private int getCredits(String subject) {
        switch (subject) {
            case "Maths": return 4;
            case "Physics": return 3;
            case "Chemistry": return 3;
            case "Java": return 4;
            case "Operating Systems": return 4;
            default: return 3;
        }
    }
}
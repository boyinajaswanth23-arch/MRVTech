package com.example.loginpage;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.*;

import java.util.HashMap;
import java.util.UUID;

public class uploadnotes extends AppCompatActivity {

    Spinner courseSpinner, branchSpinner, semesterSpinner, subjectSpinner;
    Button selectFileBtn, uploadBtn;

    Uri fileUri;

    FirebaseStorage storage;
    StorageReference storageRef;
    DatabaseReference dbRef;

    final int PICK_FILE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_uploadnotes);

        courseSpinner = findViewById(R.id.courseSpinner);
        branchSpinner = findViewById(R.id.branchSpinner);
        semesterSpinner = findViewById(R.id.semesterSpinner);
        subjectSpinner = findViewById(R.id.subjectSpinner);
        selectFileBtn = findViewById(R.id.selectFileBtn);
        uploadBtn = findViewById(R.id.uploadBtn);

        storage = FirebaseStorage.getInstance();
        storageRef = storage.getReference();
        dbRef = FirebaseDatabase.getInstance().getReference("Notes");

        setupSpinners();

        selectFileBtn.setOnClickListener(v -> selectFile());
        uploadBtn.setOnClickListener(v -> uploadFile());
    }

    private void setupSpinners() {

        String[] courses = {"BTech", "BBA"};
        String[] branches = {"CSE", "ECE"};
        String[] semesters = {"Sem1", "Sem2", "Sem3", "Sem4", "Sem5", "Sem6"};
        String[] subjects = {"DBMS", "OS", "CN"};

        courseSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, courses));
        branchSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, branches));
        semesterSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, semesters));
        subjectSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, subjects));
    }

    private void selectFile() {
        Intent intent = new Intent();
        intent.setType("*/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select File"), PICK_FILE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK && data != null) {
            fileUri = data.getData();
            Toast.makeText(this, "File Selected", Toast.LENGTH_SHORT).show();
        }
    }

    private void uploadFile() {

        if (fileUri == null) {
            Toast.makeText(this, "Select a file first", Toast.LENGTH_SHORT).show();
            return;
        }

        String course = courseSpinner.getSelectedItem().toString();
        String branch = branchSpinner.getSelectedItem().toString();
        String sem = semesterSpinner.getSelectedItem().toString();
        String subject = subjectSpinner.getSelectedItem().toString();

        String noteId = UUID.randomUUID().toString();

        StorageReference fileRef = storageRef.child("Notes")
                .child(course)
                .child(branch)
                .child(sem)
                .child(subject)
                .child(noteId);

        fileRef.putFile(fileUri)
                .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl()
                        .addOnSuccessListener(uri -> {

                            HashMap<String, Object> map = new HashMap<>();
                            map.put("fileName", noteId);
                            map.put("fileURL", uri.toString());
                            map.put("timestamp", System.currentTimeMillis());
                            map.put("uploadedBy", "admin");

                            dbRef.child(course)
                                    .child(branch)
                                    .child(sem)
                                    .child(subject)
                                    .child(noteId)
                                    .setValue(map)
                                    .addOnSuccessListener(aVoid ->
                                            Toast.makeText(this, "Upload Success", Toast.LENGTH_SHORT).show()
                                    );

                        }))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Upload Failed", Toast.LENGTH_SHORT).show()
                );
    }
}
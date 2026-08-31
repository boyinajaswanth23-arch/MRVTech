package com.example.loginpage;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class uploadupdates extends AppCompatActivity {

    EditText titleEdit, messageEdit;
    Button postBtn;

    DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_uploadupdates);

        // 🔥 TOOLBAR SETUP
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Post Update");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // White back arrow
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        if (toolbar.getNavigationIcon() != null) {
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.white));
        }

        titleEdit = findViewById(R.id.titleEdit);
        messageEdit = findViewById(R.id.messageEdit);
        postBtn = findViewById(R.id.postBtn);

        dbRef = FirebaseDatabase.getInstance().getReference("Announcements");

        postBtn.setOnClickListener(v -> postUpdate());
    }

    private void postUpdate() {

        String title = titleEdit.getText().toString().trim();
        String message = messageEdit.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(message)) {
            Toast.makeText(this, "Enter all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = dbRef.push().getKey();

        HashMap<String, Object> map = new HashMap<>();
        map.put("title", title);
        map.put("message", message);
        map.put("timestamp", System.currentTimeMillis());
        map.put("postedBy", "admin");

        dbRef.child(id).setValue(map)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Update Posted", Toast.LENGTH_SHORT).show();
                    titleEdit.setText("");
                    messageEdit.setText("");
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    // 🔥 BACK BUTTON ACTION
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
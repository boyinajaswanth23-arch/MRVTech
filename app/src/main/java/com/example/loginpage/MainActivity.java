package com.example.loginpage;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    EditText username, password;
    Button loginButton;

    FirebaseAuth mAuth;
    DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("students");

        username = findViewById(R.id.username);
        password = findViewById(R.id.password);
        loginButton = findViewById(R.id.loginbutton);

        loginButton.setOnClickListener(v -> {

            String email = username.getText().toString().trim();
            String pass = password.getText().toString().trim();

            if(email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(MainActivity.this, "Enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            // ADMIN LOGIN
            if(email.equals("admin@example.com") && pass.equals("admin123")) {
                startActivity(new Intent(MainActivity.this, AdminDashboard.class));
                finish();
                return;
            }

            // STUDENT LOGIN
            mAuth.signInWithEmailAndPassword(email, pass)
                    .addOnCompleteListener(task -> {
                        if(task.isSuccessful()) {

                            FirebaseUser user = mAuth.getCurrentUser();

                            if(user != null) {
                                String uid = user.getUid();

                                databaseReference.child(uid)
                                        .addListenerForSingleValueEvent(new ValueEventListener() {
                                            @Override
                                            public void onDataChange(DataSnapshot snapshot) {

                                                if(snapshot.exists()) {

                                                    String role = snapshot.child("role").getValue(String.class);
                                                    String roll = snapshot.child("roll").getValue(String.class);

                                                    Log.d("DEBUG", "Role: " + role);
                                                    Log.d("DEBUG", "Roll: " + roll);

                                                    if(role != null && role.equals("student")) {

                                                        if(roll == null || roll.isEmpty()) {
                                                            Toast.makeText(MainActivity.this, "Roll number missing in DB", Toast.LENGTH_SHORT).show();
                                                            return;
                                                        }

                                                        Intent intent = new Intent(MainActivity.this, StudentDashboard.class);
                                                        intent.putExtra("roll", roll); // 🔥 PASS ROLL
                                                        startActivity(intent);
                                                        finish();

                                                    } else {
                                                        Toast.makeText(MainActivity.this, "Invalid role", Toast.LENGTH_SHORT).show();
                                                    }

                                                } else {
                                                    Toast.makeText(MainActivity.this, "User data not found", Toast.LENGTH_SHORT).show();
                                                }
                                            }

                                            @Override
                                            public void onCancelled(DatabaseError error) {
                                                Toast.makeText(MainActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
                                            }
                                        });
                            }

                        } else {
                            Toast.makeText(MainActivity.this,
                                    "Login Failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}
package com.example.loginpage;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class StudentDashboard extends AppCompatActivity {

    String rollNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        // ✅ GET ROLL NUMBER FROM LOGIN
        rollNumber = getIntent().getStringExtra("roll");

        // 🛑 SAFETY CHECK
        if (rollNumber == null || rollNumber.isEmpty()) {
            Toast.makeText(this, "Roll missing in dashboard", Toast.LENGTH_SHORT).show();
        }

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Student Portal");
        }

        // DrawerLayout
        DrawerLayout drawerLayout = findViewById(R.id.drawerLayout);

        // Drawer Toggle
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.open_drawer,
                R.string.close_drawer
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // CardViews
        CardView attendance = findViewById(R.id.cardAttendance);
        CardView marks = findViewById(R.id.cardMarks);
        CardView notes = findViewById(R.id.cardNotes);
        CardView updates = findViewById(R.id.cardUpdates);
        CardView timetable = findViewById(R.id.cardtimetable);

        // ✅ ATTENDANCE (FIXED)
        attendance.setOnClickListener(v -> {
            Intent intent = new Intent(this, AttendanceActivity.class);
            intent.putExtra("roll", rollNumber);
            startActivity(intent);
        });

        // Timetable
        timetable.setOnClickListener(v ->
                startActivity(new Intent(this, timetableActivity.class)));

        // ✅ MARKS (ALREADY CORRECT)
        marks.setOnClickListener(v -> {
            Intent intent = new Intent(this, MarksActivity.class);
            intent.putExtra("roll", rollNumber);
            startActivity(intent);
        });

        // Notes
        notes.setOnClickListener(v ->
                startActivity(new Intent(this, NotesActivity.class)));

        // Updates
        updates.setOnClickListener(v ->
                startActivity(new Intent(this, UpdatesActivity.class)));

        // Navigation Drawer
        NavigationView navigationView = findViewById(R.id.navigationView);

        navigationView.setNavigationItemSelectedListener(item -> {

            if (item.getItemId() == R.id.nav_attendance) {

                // ✅ FIXED HERE ALSO
                Intent intent = new Intent(this, AttendanceActivity.class);
                intent.putExtra("roll", rollNumber);
                startActivity(intent);

            } else if (item.getItemId() == R.id.nav_marks) {

                Intent intent = new Intent(this, MarksActivity.class);
                intent.putExtra("roll", rollNumber);
                startActivity(intent);

            } else if (item.getItemId() == R.id.nav_notes) {

                startActivity(new Intent(this, NotesActivity.class));

            } else if (item.getItemId() == R.id.nav_updates) {

                startActivity(new Intent(this, UpdatesActivity.class));

            } else if (item.getItemId() == R.id.nav_logout) {

                startActivity(new Intent(this, MainActivity.class));
                finish();
            }

            drawerLayout.closeDrawers();
            return true;
        });
    }
}




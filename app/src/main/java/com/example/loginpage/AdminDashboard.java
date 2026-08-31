package com.example.loginpage;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class AdminDashboard extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
            // Toolbar
            Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);
            getSupportActionBar().setTitle("Admin Portal");

            // DrawerLayout
            DrawerLayout drawerLayout = findViewById(R.id.drawerLayout);

            // Drawer Toggle
            ActionBarDrawerToggle toggle =
                    new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                            R.string.open_drawer, R.string.close_drawer);

            drawerLayout.addDrawerListener(toggle);
            toggle.syncState();

            // CardViews
            CardView attendance = findViewById(R.id.cardAttendance);
            CardView marks = findViewById(R.id.cardMarks);
            CardView notes = findViewById(R.id.cardNotes);
            CardView updates = findViewById(R.id.cardUpdates);
            CardView timetable = findViewById(R.id.cardtimetable);
            CardView addStudent = findViewById(R.id.cardaddstudent);
            attendance.setOnClickListener(a ->
                    startActivity(new Intent(this, UploadAttendanceActivity.class)));

            timetable.setOnClickListener(b->
                    startActivity(new Intent(this, uploadtimetable.class)));

            marks.setOnClickListener(c->
                    startActivity(new Intent(this, uploadmarks.class)));

            notes.setOnClickListener(d ->
                    startActivity(new Intent(this, uploadnotes.class)));

            updates.setOnClickListener(e ->
                    startActivity(new Intent(this, uploadupdates.class)));
            addStudent.setOnClickListener(f->
                    startActivity(new Intent(this,AddStudentActivity.class)));

            // Navigation Drawer
            NavigationView navigationView = findViewById(R.id.navigationView);

            navigationView.setNavigationItemSelectedListener(item -> {

                if(item.getItemId() == R.id.nav_uattendance){
                    startActivity(new Intent(this, UploadAttendanceActivity.class));
                }

                else if(item.getItemId() == R.id.nav_umarks){
                    startActivity(new Intent(this, uploadmarks.class));
                }

                else if(item.getItemId() == R.id.nav_unotes){
                    startActivity(new Intent(this, uploadnotes.class));
                }

                else if(item.getItemId() == R.id.nav_uupdates){
                    startActivity(new Intent(this, uploadupdates.class));
                }

                else if(item.getItemId() == R.id.nav_ulogout){
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                }

                drawerLayout.closeDrawers();
            return true;
        });
    }
}
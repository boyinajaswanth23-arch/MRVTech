package com.example.loginpage; // MUST match your package

public class Student {

    public String roll, name, email, branch, year, semester, role;

    public Student() {
        // Required empty constructor for Firebase
    }

    public Student(String roll, String name, String email,
                   String branch, String year, String semester, String role) {
        this.roll = roll;
        this.name = name;
        this.email = email;
        this.branch = branch;
        this.year = year;
        this.semester = semester;
        this.role = role;
    }
}

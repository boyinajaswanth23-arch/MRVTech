package com.example.loginpage;

public class MarksModel {
    public String subject;
    public int marks;
    public int credits;
    public String status;

    public MarksModel() {}

    public MarksModel(String subject, int marks, int credits, String status) {
        this.subject = subject;
        this.marks = marks;
        this.credits = credits;
        this.status = status;
    }
}

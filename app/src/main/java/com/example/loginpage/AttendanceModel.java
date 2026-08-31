package com.example.loginpage;

public class AttendanceModel {

    private String subjectName;
    private String subjectCode;
    private int totalClasses;
    private int attendedClasses;

    // 🔥 REQUIRED EMPTY CONSTRUCTOR (Firebase)
    public AttendanceModel() {
    }

    // 🔽 GETTERS
    public String getSubjectName() {
        return subjectName != null ? subjectName : "";
    }

    public String getSubjectCode() {
        return subjectCode != null ? subjectCode : "";
    }

    public int getTotalClasses() {
        return totalClasses;
    }

    public int getAttendedClasses() {
        return attendedClasses;
    }

    // 🔽 OPTIONAL SETTERS (GOOD PRACTICE)
    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public void setTotalClasses(int totalClasses) {
        this.totalClasses = totalClasses;
    }

    public void setAttendedClasses(int attendedClasses) {
        this.attendedClasses = attendedClasses;
    }
}

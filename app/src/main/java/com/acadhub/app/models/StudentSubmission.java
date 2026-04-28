package com.acadhub.app.models;

public class StudentSubmission {
    private String studentId;
    private String studentName;
    private String status; // "submitted" or "pending"
    private int progress;

    public StudentSubmission() {}

    public StudentSubmission(String studentId, String studentName, String status, int progress) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.status = status;
        this.progress = progress;
    }

    public String getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getStatus() { return status; }
    public int getProgress() { return progress; }
}

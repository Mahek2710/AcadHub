package com.acadhub.app.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "attendance")
public class Attendance {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String subject;
    private String studentName;
    private String studentId;
    private int totalClasses;
    private int attendedClasses;

    public Attendance(String subject, String studentName, String studentId, int totalClasses, int attendedClasses) {
        this.subject = subject;
        this.studentName = studentName;
        this.studentId = studentId;
        this.totalClasses = totalClasses;
        this.attendedClasses = attendedClasses;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getSubject() { return subject; }
    public String getStudentName() { return studentName; }
    public String getStudentId() { return studentId; }
    public int getTotalClasses() { return totalClasses; }
    public int getAttendedClasses() { return attendedClasses; }
}

package com.acadhub.app.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "assignments")
public class Assignment {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String docId; // Firebase Document ID
    private String teacherId; // Added for tracking who posted it
    private String title;
    private String body;
    private String deadline;
    private String pdfUri;
    private String submissionStatus = "pending"; // "pending" or "submitted"
    private int progress = 0; // 0 to 100
    private boolean reminderSent = false;

    public Assignment() {}

    @Ignore
    public Assignment(String title, String body, String deadline, String pdfUri) {
        this.title = title;
        this.body = body;
        this.deadline = deadline;
        this.pdfUri = pdfUri;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDocId() { return docId; }
    public void setDocId(String docId) { this.docId = docId; }

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public String getPdfUri() { return pdfUri; }
    public void setPdfUri(String pdfUri) { this.pdfUri = pdfUri; }

    public String getSubmissionStatus() { return submissionStatus; }
    public void setSubmissionStatus(String submissionStatus) { this.submissionStatus = submissionStatus; }

    public int getProgress() { return progress; }
    public void setProgress(int progress) { this.progress = progress; }

    public boolean isReminderSent() { return reminderSent; }
    public void setReminderSent(boolean reminderSent) { this.reminderSent = reminderSent; }
}

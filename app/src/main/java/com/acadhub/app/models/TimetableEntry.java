package com.acadhub.app.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "timetable")
public class TimetableEntry {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private String subject;
    private String day;
    private String time;
    private String classroom;
    private String type; // e.g., "Regular", "Switched", "Free"
    private String note;

    public TimetableEntry() {}

    public TimetableEntry(String subject, String day, String time, String classroom, String type) {
        this.subject = subject;
        this.day = day;
        this.time = time;
        this.classroom = classroom;
        this.type = type;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getClassroom() { return classroom; }
    public void setClassroom(String classroom) { this.classroom = classroom; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}

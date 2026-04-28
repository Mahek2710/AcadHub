package com.acadhub.app.models;

import java.io.Serializable;

public class SubjectAttendance implements Serializable {
    private String subjectName;
    private int percentage;
    private int attended;
    private int total;

    public SubjectAttendance(String subjectName, int percentage, int attended, int total) {
        this.subjectName = subjectName;
        this.percentage = percentage;
        this.attended = attended;
        this.total = total;
    }

    public String getSubjectName() { return subjectName; }
    public int getPercentage() { return percentage; }
    public int getAttended() { return attended; }
    public int getTotal() { return total; }
}

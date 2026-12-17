package com.example.studyflow;

import java.io.Serializable;

public class Task implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String name;
    private final String description;
    private final String subject;
    private final String priority;
    private final String date;
    private final long reminderTimeMillis;
    private boolean important;
    private boolean completed;

    public Task(String name, String description, String subject,
                String priority, String date, boolean important, long reminderTimeMillis) {
        this.name = name;
        this.description = description;
        this.subject = subject;
        this.priority = priority;
        this.date = date;
        this.important = important;
        this.reminderTimeMillis = reminderTimeMillis;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getSubject() { return subject; }
    public String getPriority() { return priority; }
    public String getDate() { return date; }
    public long getReminderTimeMillis() { return reminderTimeMillis; }
    public boolean isImportant() { return important; }
    public boolean isCompleted() { return completed; }

    public void setImportant(boolean important) { this.important = important; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}

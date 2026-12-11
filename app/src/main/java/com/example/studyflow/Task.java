
package com.example.studyflow;

import java.io.Serializable;

public class Task implements Serializable {

    private String name;
    private String description;
    private String subject;
    private String priority;
    private String date;
    private boolean important;
    private boolean completed;

    public Task(String name, String description, String subject,
                String priority, String date, boolean important) {
        this.name = name;
        this.description = description;
        this.subject = subject;
        this.priority = priority;
        this.date = date;
        this.important = important;
        this.completed = false;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getSubject() { return subject; }
    public String getPriority() { return priority; }
    public String getDate() { return date; }
    public boolean isImportant() { return important; }
    public boolean isCompleted() { return completed; }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public void setImportant(boolean important) {
        this.important = important;
    }
}

package com.example.studyflow;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;

public class TaskDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        TextView name = findViewById(R.id.detailName);
        TextView description = findViewById(R.id.detailDescription);
        TextView subject = findViewById(R.id.detailSubject);
        TextView priority = findViewById(R.id.detailPriority);
        TextView date = findViewById(R.id.detailDate);

        Task task = IntentCompat.getSerializableExtra(
                getIntent(), "task", Task.class);

        if (task != null) {
            name.setText(task.getName());
            description.setText(task.getDescription());
            subject.setText(getString(R.string.detail_subject_format, task.getSubject()));
            priority.setText(getString(R.string.detail_priority_format, task.getPriority()));
            date.setText(getString(R.string.detail_date_format, task.getDate()));
        }
    }
}

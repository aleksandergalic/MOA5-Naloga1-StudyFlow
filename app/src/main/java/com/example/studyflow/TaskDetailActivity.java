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

        Task task = IntentCompat.getSerializableExtra(getIntent(), "task", Task.class);
        if (task == null) {
            finish();
            return;
        }

        TextView name = findViewById(R.id.detailName);
        TextView description = findViewById(R.id.detailDescription);
        TextView subject = findViewById(R.id.detailSubject);
        TextView priority = findViewById(R.id.detailPriority);
        TextView date = findViewById(R.id.detailDate);
        TextView status = findViewById(R.id.detailStatus);

        String taskDescription = task.getDescription().isEmpty()
                ? getString(R.string.no_description)
                : task.getDescription();

        String statusLabel = task.isCompleted()
                ? getString(R.string.status_completed)
                : (task.isImportant() ? getString(R.string.status_important) : getString(R.string.status_active));

        name.setText(task.getName());
        description.setText(taskDescription);
        subject.setText(getString(R.string.detail_subject_format, task.getSubject()));
        priority.setText(getString(R.string.detail_priority_format, task.getPriority()));
        date.setText(getString(R.string.detail_date_format, task.getDate()));
        status.setText(getString(R.string.detail_status_format, statusLabel));
    }
}

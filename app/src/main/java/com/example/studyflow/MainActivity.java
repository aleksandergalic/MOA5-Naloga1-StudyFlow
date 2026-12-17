package com.example.studyflow;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.IntentCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private final List<Task> allTasks = new ArrayList<>();
    private final List<Task> visibleTasks = new ArrayList<>();

    private EdgeGlowView edgeGlow;
    private TaskAdapter adapter;
    private String allSubjectsLabel;
    private String selectedSubject;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    Toast.makeText(this, R.string.notification_permission_denied, Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Intent> addTaskLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() != RESULT_OK || result.getData() == null) {
                    return;
                }
                Task task = IntentCompat.getSerializableExtra(result.getData(), "newTask", Task.class);
                if (task != null) {
                    onTaskCreated(task);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NotificationHelper.createChannel(this);
        requestNotificationPermissionIfNeeded();

        edgeGlow = findViewById(R.id.edgeGlow);
        setupSubjectSpinner();
        setupTaskList();

        Button btnAddTask = findViewById(R.id.btnAddTask);
        btnAddTask.setOnClickListener(v ->
                addTaskLauncher.launch(new Intent(this, AddTaskActivity.class)));

        edgeGlow.play();
    }

    private void setupSubjectSpinner() {
        allSubjectsLabel = getString(R.string.all_subjects);
        selectedSubject = allSubjectsLabel;

        List<String> subjects = new ArrayList<>();
        subjects.add(allSubjectsLabel);
        Collections.addAll(subjects, getResources().getStringArray(R.array.subjects));

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, subjects);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        Spinner spinnerSubjects = findViewById(R.id.spinnerSubjects);
        spinnerSubjects.setAdapter(spinnerAdapter);
        spinnerSubjects.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSubject = subjects.get(position);
                filterTasks();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedSubject = allSubjectsLabel;
                filterTasks();
            }
        });
    }

    private void setupTaskList() {
        RecyclerView recyclerTasks = findViewById(R.id.recyclerTasks);
        recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this, visibleTasks);
        recyclerTasks.setAdapter(adapter);
    }

    private void onTaskCreated(Task task) {
        allTasks.add(task);
        filterTasks();
        edgeGlow.play();

        NotificationHelper.showTaskAdded(this, task.getName());

        long reminderAt = task.getReminderTimeMillis();
        if (reminderAt > System.currentTimeMillis()) {
            NotificationHelper.scheduleReminder(this, task.getName(), reminderAt);
            Toast.makeText(this, R.string.task_added_with_reminder_toast, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.task_added_toast, Toast.LENGTH_SHORT).show();
        }
    }

    private void filterTasks() {
        int previousSize = visibleTasks.size();
        visibleTasks.clear();
        if (previousSize > 0) {
            adapter.notifyItemRangeRemoved(0, previousSize);
        }
        for (Task task : allTasks) {
            if (allSubjectsLabel.equals(selectedSubject) || selectedSubject.equals(task.getSubject())) {
                visibleTasks.add(task);
            }
        }
        if (!visibleTasks.isEmpty()) {
            adapter.notifyItemRangeInserted(0, visibleTasks.size());
        }
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}

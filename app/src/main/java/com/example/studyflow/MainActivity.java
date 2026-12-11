package com.example.studyflow;

import android.content.Intent;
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
import androidx.core.content.IntentCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String ALL_SUBJECTS = "Vsi predmeti";

    RecyclerView recyclerTasks;
    Spinner spinnerSubjects;
    Button btnAddTask;

    ArrayList<Task> allTasks = new ArrayList<>();
    ArrayList<Task> tasks = new ArrayList<>();
    TaskAdapter adapter;
    String selectedSubject = ALL_SUBJECTS;

    ActivityResultLauncher<Intent> addTaskLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK
                                && result.getData() != null) {

                            Task task = IntentCompat.getSerializableExtra(
                                    result.getData(), "newTask", Task.class);

                            if (task != null) {
                                allTasks.add(task);
                                filterTasks();
                                NotificationHelper.showNotification(this, task.getName());

                                Toast.makeText(this,
                                        R.string.task_added_toast,
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NotificationHelper.createChannel(this);

        recyclerTasks = findViewById(R.id.recyclerTasks);
        spinnerSubjects = findViewById(R.id.spinnerSubjects);
        btnAddTask = findViewById(R.id.btnAddTask);

        String[] subjects = {
                ALL_SUBJECTS,
                "Matematika",
                "Angleščina",
                "Slovenščina",
                "Programiranje",
                "Fizika"
        };

        ArrayAdapter<String> spinnerAdapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_spinner_item, subjects);

        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerSubjects.setAdapter(spinnerAdapter);
        spinnerSubjects.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSubject = subjects[position];
                filterTasks();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedSubject = ALL_SUBJECTS;
                filterTasks();
            }
        });

        recyclerTasks.setLayoutManager(
                new LinearLayoutManager(this));

        adapter = new TaskAdapter(this, tasks);
        recyclerTasks.setAdapter(adapter);

        btnAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this, AddTaskActivity.class);

            addTaskLauncher.launch(intent);
        });
    }

    private void filterTasks() {
        tasks.clear();
        for (Task task : allTasks) {
            if (ALL_SUBJECTS.equals(selectedSubject)
                    || selectedSubject.equals(task.getSubject())) {
                tasks.add(task);
            }
        }
        adapter.notifyDataSetChanged();
    }
}

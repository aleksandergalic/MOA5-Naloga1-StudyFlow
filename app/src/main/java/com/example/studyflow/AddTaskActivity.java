package com.example.studyflow;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AddTaskActivity extends AppCompatActivity {

    EditText editTaskName, editDescription;
    Spinner spinnerSubject;
    RadioGroup radioPriority;
    CheckBox checkImportant;
    Button btnDate, btnSave;

    String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        selectedDate = getString(R.string.date_not_selected);

        editTaskName = findViewById(R.id.editTaskName);
        editDescription = findViewById(R.id.editDescription);
        spinnerSubject = findViewById(R.id.spinnerSubject);
        radioPriority = findViewById(R.id.radioPriority);
        checkImportant = findViewById(R.id.checkImportant);
        btnDate = findViewById(R.id.btnDate);
        btnSave = findViewById(R.id.btnSave);

        String[] subjects = {
                "Matematika", "Angleščina",
                "Slovenščina", "Programiranje", "Fizika"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, subjects);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerSubject.setAdapter(adapter);

        btnDate.setOnClickListener(v -> showDatePicker());

        btnSave.setOnClickListener(v -> saveTask());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    selectedDate = day + "." + (month + 1) + "." + year;
                    btnDate.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private void saveTask() {
        String name = editTaskName.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String subject = spinnerSubject.getSelectedItem().toString();

        if (name.isEmpty()) {
            editTaskName.setError(getString(R.string.enter_task_name_error));
            return;
        }

        String priority = getString(R.string.priority_medium);

        int selectedId = radioPriority.getCheckedRadioButtonId();

        if (selectedId == R.id.priorityLow) {
            priority = getString(R.string.priority_low);
        } else if (selectedId == R.id.priorityHigh) {
            priority = getString(R.string.priority_high);
        }

        boolean important = checkImportant.isChecked();

        Task task = new Task(
                name,
                description,
                subject,
                priority,
                selectedDate,
                important
        );

        Intent result = new Intent();
        result.putExtra("newTask", task);

        setResult(RESULT_OK, result);

        Toast.makeText(this,
                R.string.task_saved_toast,
                Toast.LENGTH_SHORT).show();

        finish();
    }
}

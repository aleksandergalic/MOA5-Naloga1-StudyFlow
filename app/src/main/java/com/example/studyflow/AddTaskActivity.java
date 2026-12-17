package com.example.studyflow;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private EditText editTaskName;
    private EditText editDescription;
    private Spinner spinnerSubject;
    private RadioGroup radioPriority;
    private CheckBox checkImportant;
    private Button btnDate;
    private Button btnTime;

    private final Calendar dueCalendar = Calendar.getInstance();
    private String selectedDate;
    private boolean hasReminderTime;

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
        btnTime = findViewById(R.id.btnTime);
        Button btnSave = findViewById(R.id.btnSave);

        ArrayAdapter<CharSequence> subjectAdapter = ArrayAdapter.createFromResource(
                this, R.array.subjects, android.R.layout.simple_spinner_item);
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSubject.setAdapter(subjectAdapter);

        btnDate.setOnClickListener(v -> showDatePicker());
        btnTime.setOnClickListener(v -> showTimePicker());
        btnSave.setOnClickListener(v -> saveTask());
    }

    private void showDatePicker() {
        new DatePickerDialog(
                this,
                (view, year, month, day) -> {
                    dueCalendar.set(Calendar.YEAR, year);
                    dueCalendar.set(Calendar.MONTH, month);
                    dueCalendar.set(Calendar.DAY_OF_MONTH, day);
                    selectedDate = day + "." + (month + 1) + "." + year;
                    btnDate.setText(selectedDate);
                },
                dueCalendar.get(Calendar.YEAR),
                dueCalendar.get(Calendar.MONTH),
                dueCalendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void showTimePicker() {
        new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    dueCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    dueCalendar.set(Calendar.MINUTE, minute);
                    dueCalendar.set(Calendar.SECOND, 0);
                    dueCalendar.set(Calendar.MILLISECOND, 0);
                    hasReminderTime = true;

                    String formattedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                    btnTime.setText(getString(R.string.reminder_time_format, formattedTime));
                },
                dueCalendar.get(Calendar.HOUR_OF_DAY),
                dueCalendar.get(Calendar.MINUTE),
                true
        ).show();
    }

    private void saveTask() {
        String name = editTaskName.getText().toString().trim();
        if (name.isEmpty()) {
            editTaskName.setError(getString(R.string.enter_task_name_error));
            return;
        }

        long reminderTimeMillis = hasReminderTime ? dueCalendar.getTimeInMillis() : -1L;
        if (hasReminderTime && reminderTimeMillis <= System.currentTimeMillis()) {
            Toast.makeText(this, R.string.reminder_past_toast, Toast.LENGTH_SHORT).show();
            return;
        }

        Task task = new Task(
                name,
                editDescription.getText().toString().trim(),
                spinnerSubject.getSelectedItem().toString(),
                getSelectedPriority(),
                selectedDate,
                checkImportant.isChecked(),
                reminderTimeMillis
        );

        Intent result = new Intent().putExtra("newTask", task);
        setResult(RESULT_OK, result);
        Toast.makeText(this, R.string.task_saved_toast, Toast.LENGTH_SHORT).show();
        finish();
    }

    private String getSelectedPriority() {
        RadioButton selected = findViewById(radioPriority.getCheckedRadioButtonId());
        return selected != null
                ? selected.getText().toString()
                : getString(R.string.priority_medium);
    }
}

package com.firstapp.rusty_java;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.firstapp.rusty_java.R;
import com.google.android.material.switchmaterial.SwitchMaterial;

import data.ReminderViewModel;
import models.Reminder;
import utils.NotificationHelper;

import java.util.Calendar;
import java.util.Date;
public class AddEditReminderActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "com.example.reminderapp.EXTRA_ID";

    private EditText editTextTitle, editTextUrl;
    private Button buttonDate, buttonTime, buttonSave;
//    private CheckBox checkBoxActive;
    private SwitchMaterial switchActive;
    private Calendar calendar;
    private ReminderViewModel reminderViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_reminder);

        editTextTitle = findViewById(R.id.edit_text_title);
        editTextUrl = findViewById(R.id.edit_text_url);
        buttonDate = findViewById(R.id.button_date);
        buttonTime = findViewById(R.id.button_time);
        buttonSave = findViewById(R.id.button_save);
        switchActive = findViewById(R.id.checkbox_active);

        calendar = Calendar.getInstance();
        reminderViewModel = new ViewModelProvider(this).get(ReminderViewModel.class);

        buttonDate.setOnClickListener(v -> showDatePicker());
        buttonTime.setOnClickListener(v -> showTimePicker());
        buttonSave.setOnClickListener(v -> saveReminder());

        if (getIntent().hasExtra(EXTRA_ID)) {
            setTitle("Edit Reminder");
            int id = getIntent().getIntExtra(EXTRA_ID, -1);
            reminderViewModel.getReminderById(id).observe(this, reminder -> {
                if (reminder != null) {
                    editTextTitle.setText(reminder.getTitle());
                    editTextUrl.setText(reminder.getUrl());
                    switchActive.setChecked(reminder.isActive());
                    calendar.setTime(reminder.getTime());
                    updateDateTimeButtons();
                }
            });
        } else {
            setTitle("Add Reminder");
        }
    }

    private void showDatePicker() {
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateTimeButtons();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showTimePicker() {
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
            calendar.set(Calendar.MINUTE, minute);
            updateDateTimeButtons();
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show();
    }

    private void updateDateTimeButtons() {
        buttonDate.setText(NotificationHelper.getDateText(this, calendar));
        buttonTime.setText(NotificationHelper.getTimeText(this, calendar));
    }
    private void saveReminder() {
        String title = editTextTitle.getText().toString().trim();
        String url = editTextUrl.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show();
            return;
        }

        Reminder reminder = new Reminder(
                title,
                calendar.getTime(),
                url.isEmpty() ? null : url,
                switchActive.isChecked() // Updated to switchActive
        );

        if (getIntent().hasExtra(EXTRA_ID)) {
            int id = getIntent().getIntExtra(EXTRA_ID, -1);
            if (id == -1) {
                Toast.makeText(this, "Reminder can't be updated", Toast.LENGTH_SHORT).show();
                return;
            }
            reminder.setId(id);
            reminderViewModel.update(reminder);
            Toast.makeText(this, "Reminder updated", Toast.LENGTH_SHORT).show();
        } else {
            reminderViewModel.insert(reminder);
            Toast.makeText(this, "Reminder saved", Toast.LENGTH_SHORT).show();
        }

        // Schedule or cancel notification
        if (reminder.isActive()) {
            NotificationHelper.scheduleNotification(this, reminder);
        } else {
            NotificationHelper.cancelNotification(this, reminder.getId());
        }

        finish();
    }
}
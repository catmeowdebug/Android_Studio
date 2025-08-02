package com.firstapp.rusty_java;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.firstapp.rusty_java.R;
import data.ReminderViewModel;
import models.Reminder;
import utils.NotificationHelper;

public class ReminderDetailsActivity extends AppCompatActivity {
    public static final String EXTRA_REMINDER_ID = "extra_reminder_id";

    private ReminderViewModel reminderViewModel;
    private Reminder currentReminder;
    private TextView textViewTitle, textViewTime, textViewUrl;
    private Button buttonOpenUrl, buttonEdit, buttonDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder_details);

        // Initialize views
        textViewTitle = findViewById(R.id.text_view_title);
        textViewTime = findViewById(R.id.text_view_time);
        textViewUrl = findViewById(R.id.text_view_url);
        buttonOpenUrl = findViewById(R.id.button_open_url);
        buttonEdit = findViewById(R.id.button_edit);
        buttonDelete = findViewById(R.id.button_delete);

        // Get reminder ID from intent
        int reminderId = getIntent().getIntExtra(EXTRA_REMINDER_ID, -1);
        if (reminderId == -1) {
            finish();
            return;
        }

        // Initialize ViewModel
        reminderViewModel = new ViewModelProvider(this).get(ReminderViewModel.class);

        // Observe the reminder
        reminderViewModel.getReminderById(reminderId).observe(this, reminder -> {
            if (reminder != null) {
                currentReminder = reminder;
                updateUI();
            }
        });

        // Set up button click listeners
        buttonOpenUrl.setOnClickListener(v -> openUrl());
        buttonEdit.setOnClickListener(v -> editReminder());
        buttonDelete.setOnClickListener(v -> deleteReminder());
    }

    private void updateUI() {
        if (currentReminder == null) return;

        textViewTitle.setText(currentReminder.getTitle());
        textViewTime.setText(NotificationHelper.getDateTimeText(this,currentReminder.getTime()));

        if (currentReminder.getUrl() != null && !currentReminder.getUrl().isEmpty()) {
            textViewUrl.setText(currentReminder.getUrl());
            buttonOpenUrl.setVisibility(View.VISIBLE);
        } else {
            textViewUrl.setText(R.string.no_url_provided);
            buttonOpenUrl.setVisibility(View.GONE);
        }
    }

    private void openUrl() {
        if (currentReminder == null || currentReminder.getUrl() == null) return;

        try {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(currentReminder.getUrl()));
            startActivity(browserIntent);
        } catch (Exception e) {
            Toast.makeText(this, "Invalid URL", Toast.LENGTH_SHORT).show();
        }
    }

    private void editReminder() {
        if (currentReminder == null) return;

        Intent intent = new Intent(ReminderDetailsActivity.this, AddEditReminderActivity.class);
        intent.putExtra(AddEditReminderActivity.EXTRA_ID, currentReminder.getId());
        startActivity(intent);
    }

    private void deleteReminder() {
        if (currentReminder == null) return;

        reminderViewModel.delete(currentReminder);
        NotificationHelper.cancelNotification(this, currentReminder.getId());
        finish();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.reminder_details_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_mark_completed) {
            markAsCompleted();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void markAsCompleted() {
        if (currentReminder == null) return;

        reminderViewModel.setCompleted(currentReminder.getId(), true);
        NotificationHelper.cancelNotification(this, currentReminder.getId());
        Toast.makeText(this, "Reminder marked as completed", Toast.LENGTH_SHORT).show();
        finish();
    }
}
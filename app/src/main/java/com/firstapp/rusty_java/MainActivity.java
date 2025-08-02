package com.firstapp.rusty_java;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import adapters.RemindersAdapter;
import data.ReminderViewModel;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {
    private ReminderViewModel reminderViewModel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FloatingActionButton fab = findViewById(R.id.fab_add_reminder);
        fab.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, AddEditReminderActivity.class);
            startActivity(intent);
        });

        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        // Pass 'this' as Context to the adapter
        RemindersAdapter adapter = new RemindersAdapter(this);
        recyclerView.setAdapter(adapter);

        reminderViewModel = new ViewModelProvider(this).get(ReminderViewModel.class);
        reminderViewModel.getActiveReminders().observe(this, reminders -> {
            adapter.submitList(reminders);
        });

        adapter.setOnItemClickListener(reminder -> {
            Intent intent = new Intent(MainActivity.this, AddEditReminderActivity.class);
            intent.putExtra(AddEditReminderActivity.EXTRA_ID, reminder.getId());
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.reminder_details_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_mark_completed) {
            // Show completed reminders
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
package data;


import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import models.Reminder;

import java.util.List;

public class ReminderViewModel extends AndroidViewModel {
    private ReminderRepository repository;
    private LiveData<List<Reminder>> allReminders;

    public ReminderViewModel(Application application) {
        super(application);
        repository = new ReminderRepository(application);
        allReminders = repository.getAllReminders();
    }

    public LiveData<List<Reminder>> getAllReminders() {
        return allReminders;
    }

    public LiveData<List<Reminder>> getActiveReminders() {
        return repository.getActiveReminders();
    }

    public LiveData<List<Reminder>> getCompletedReminders() {
        return repository.getCompletedReminders();
    }

    public LiveData<Reminder> getReminderById(int id) {
        return repository.getReminderById(id);
    }

    public void insert(Reminder reminder) {
        repository.insert(reminder);
    }

    public void update(Reminder reminder) {
        repository.update(reminder);
    }

    public void delete(Reminder reminder) {
        repository.delete(reminder);
    }

    public void deleteById(int id) {
        repository.deleteById(id);
    }

    public void setCompleted(int id, boolean completed) {
        repository.setCompleted(id, completed);
    }
}
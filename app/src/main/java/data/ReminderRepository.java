package data;


import android.app.Application;

import androidx.lifecycle.LiveData;

import models.Reminder;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReminderRepository {
    private ReminderDao reminderDao;
    private LiveData<List<Reminder>> allReminders;
    private ExecutorService executorService;

    public ReminderRepository(Application application) {
        ReminderDatabase database = ReminderDatabase.getDatabase(application);
        reminderDao = database.reminderDao();
        allReminders = reminderDao.getAllReminders();
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Reminder>> getAllReminders() {
        return allReminders;
    }

    public LiveData<List<Reminder>> getActiveReminders() {
        return reminderDao.getActiveReminders();
    }

    public LiveData<List<Reminder>> getCompletedReminders() {
        return reminderDao.getCompletedReminders();
    }

    public LiveData<Reminder> getReminderById(int id) {
        return reminderDao.getReminderById(id);
    }

    public void insert(Reminder reminder) {
        executorService.execute(() -> reminderDao.insert(reminder));
    }

    public void update(Reminder reminder) {
        executorService.execute(() -> reminderDao.update(reminder));
    }

    public void delete(Reminder reminder) {
        executorService.execute(() -> reminderDao.delete(reminder));
    }

    public void deleteById(int id) {
        executorService.execute(() -> reminderDao.deleteById(id));
    }

    public void setCompleted(int id, boolean completed) {
        executorService.execute(() -> reminderDao.setCompleted(id, completed));
    }
}
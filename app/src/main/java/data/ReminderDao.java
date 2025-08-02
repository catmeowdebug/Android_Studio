package data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import models.Reminder;
import java.util.List;

@Dao
public interface ReminderDao {
    @Insert
    void insert(Reminder reminder);

    @Update
    void update(Reminder reminder);

    @Delete
    void delete(Reminder reminder);

    @Query("DELETE FROM reminders WHERE id = :id")
    void deleteById(int id);
    @Query("SELECT * FROM reminders WHERE id = :id")
    Reminder getReminderByIdSync(int id);
    @Query("SELECT * FROM reminders ORDER BY time ASC")
    LiveData<List<Reminder>> getAllReminders();

    @Query("SELECT * FROM reminders WHERE id = :id")
    LiveData<Reminder> getReminderById(int id);

    @Query("SELECT * FROM reminders WHERE isCompleted = 0 ORDER BY time ASC")
    LiveData<List<Reminder>> getActiveReminders();

    @Query("SELECT * FROM reminders WHERE isCompleted = 1 ORDER BY time DESC")
    LiveData<List<Reminder>> getCompletedReminders();

    @Query("UPDATE reminders SET isCompleted = :completed WHERE id = :id")
    void setCompleted(int id, boolean completed);
}
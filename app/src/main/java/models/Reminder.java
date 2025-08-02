package models;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;
import java.util.Date;

import utils.Converters;

@Entity(tableName = "reminders")
@TypeConverters(Converters.class)
public class Reminder {
    private boolean isNotified;

    public boolean isNotified() { return isNotified; }
    public void setNotified(boolean notified) { isNotified = notified; }
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String title;
    private Date time;
    private String url;
    private boolean isActive;
    private boolean isCompleted;

    // Constructors, getters and setters
    public Reminder(String title, Date time, String url, boolean isActive) {
        this.title = title;
        this.time = time;
        this.url = url;
        this.isActive = isActive;
        this.isCompleted = false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Date getTime() { return time; }
    public void setTime(Date time) { this.time = time; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
}
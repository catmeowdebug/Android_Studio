package adapters;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.firstapp.rusty_java.R;
import com.google.android.material.switchmaterial.SwitchMaterial;

import models.Reminder;
import utils.NotificationHelper;

import java.util.Date;

public class RemindersAdapter extends ListAdapter<Reminder, RemindersAdapter.ReminderViewHolder> {
    private OnItemClickListener listener;
    private Context context;

    public RemindersAdapter(Context context) {
        super(DIFF_CALLBACK);
        this.context = context;
    }

    private static final DiffUtil.ItemCallback<Reminder> DIFF_CALLBACK = new DiffUtil.ItemCallback<Reminder>() {
        @Override
        public boolean areItemsTheSame(@NonNull Reminder oldItem, @NonNull Reminder newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Reminder oldItem, @NonNull Reminder newItem) {
            return oldItem.getTitle().equals(newItem.getTitle()) &&
                    oldItem.getTime().equals(newItem.getTime()) &&
                    (oldItem.getUrl() == null ? newItem.getUrl() == null : oldItem.getUrl().equals(newItem.getUrl())) &&
                    oldItem.isActive() == newItem.isActive() &&
                    oldItem.isCompleted() == newItem.isCompleted();
        }
    };

    @NonNull
    @Override
    public ReminderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reminder, parent, false);
        return new ReminderViewHolder(itemView);
    }


    @Override
    public void onBindViewHolder(@NonNull ReminderViewHolder holder, int position) {
        Reminder currentReminder = getItem(position);
        holder.textViewTitle.setText(currentReminder.getTitle());
        holder.textViewTime.setText(NotificationHelper.getDateTimeText(context, currentReminder.getTime()));
        holder.switchActive.setChecked(currentReminder.isActive());
        holder.checkBoxCompleted.setChecked(currentReminder.isCompleted());
    }
    class ReminderViewHolder extends RecyclerView.ViewHolder {
        private TextView textViewTitle;
        private TextView textViewTime;
        private SwitchMaterial switchActive;
        private CheckBox checkBoxCompleted;

        public ReminderViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewTitle = itemView.findViewById(R.id.text_view_title);
            textViewTime = itemView.findViewById(R.id.text_view_time);
            switchActive = itemView.findViewById(R.id.checkbox_active);
            checkBoxCompleted = itemView.findViewById(R.id.checkbox_completed);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(getItem(position));
                }
            });

            switchActive.setOnCheckedChangeListener((buttonView, isChecked) -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    Reminder reminder = getItem(position);
                    reminder.setActive(isChecked);
                    // Update in database
                    // You might want to move this to ViewModel
                }
            });

            checkBoxCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    Reminder reminder = getItem(position);
                    // Update in database
                    // You might want to move this to ViewModel
                }
            });
        }
    }

    public interface OnItemClickListener {
        void onItemClick(Reminder reminder);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }
}
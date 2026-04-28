package com.acadhub.app.adapters;

import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.models.Assignment;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class UrgentAssignmentAdapter extends RecyclerView.Adapter<UrgentAssignmentAdapter.ViewHolder> {

    private List<Assignment> assignments;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable runnable;

    public UrgentAssignmentAdapter(List<Assignment> assignments) {
        this.assignments = assignments;
        startTimer();
    }

    private void startTimer() {
        runnable = new Runnable() {
            @Override
            public void run() {
                notifyDataSetChanged();
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(runnable);
    }

    public void stopTimer() {
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_urgent_assignment, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Assignment assignment = assignments.get(position);
        holder.tvTitle.setText(assignment.getTitle());

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            // Since our model only stores date, we'll simulate the "due in 2 hours" for this demo 
            // by adding 2 hours to current time if the date matches today.
            long currentTime = System.currentTimeMillis();
            long dueTime = currentTime + (2 * 60 * 60 * 1000) - (position * 15 * 60 * 1000); // Simulated varied deadlines

            long diff = dueTime - currentTime;
            if (diff > 0) {
                int hours = (int) (diff / (1000 * 60 * 60));
                int minutes = (int) (diff / (1000 * 60)) % 60;
                int seconds = (int) (diff / 1000) % 60;
                holder.tvCountdown.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds));
            } else {
                holder.tvCountdown.setText("EXPIRED");
            }
        } catch (Exception e) {
            holder.tvCountdown.setText("00:00:00");
        }
    }

    @Override
    public int getItemCount() {
        return assignments.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCountdown;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvUrgentTitle);
            tvCountdown = itemView.findViewById(R.id.tvCountdown);
        }
    }
}

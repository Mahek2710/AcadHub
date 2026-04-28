package com.acadhub.app.adapters;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.models.TimetableEntry;
import java.util.List;

public class TimetableAdapter extends RecyclerView.Adapter<TimetableAdapter.ViewHolder> {

    private List<TimetableEntry> entries;
    private OnEntryClickListener listener;

    public interface OnEntryClickListener {
        void onEntryClick(TimetableEntry entry);
        void onEntryLongClick(TimetableEntry entry);
    }

    public TimetableAdapter(List<TimetableEntry> entries, OnEntryClickListener listener) {
        this.entries = entries;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_timetable, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TimetableEntry entry = entries.get(position);
        holder.tvSubject.setText(entry.getSubject());
        holder.tvTime.setText(entry.getTime());
        holder.tvClassroom.setText(entry.getClassroom());
        holder.tvType.setText(entry.getType());

        int color;
        int bg;
        switch (entry.getType()) {
            case "Switched":
                bg = R.drawable.bg_tag_switched;
                break;
            case "Free":
                bg = R.drawable.bg_tag_free;
                break;
            default:
                bg = R.drawable.bg_tag_regular;
                break;
        }
        holder.tvType.setBackgroundResource(bg);

        holder.itemView.setOnClickListener(v -> listener.onEntryClick(entry));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onEntryLongClick(entry);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    public void setEntries(List<TimetableEntry> entries) {
        this.entries = entries;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubject, tvTime, tvClassroom, tvType;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvClassroom = itemView.findViewById(R.id.tvClassroom);
            tvType = itemView.findViewById(R.id.tvType);
        }
    }
}

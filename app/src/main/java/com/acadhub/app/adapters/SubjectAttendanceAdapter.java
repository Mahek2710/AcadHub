package com.acadhub.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.models.SubjectAttendance;
import java.util.List;

public class SubjectAttendanceAdapter extends RecyclerView.Adapter<SubjectAttendanceAdapter.ViewHolder> {

    private List<SubjectAttendance> subjects;
    private OnSubjectClickListener listener;

    public interface OnSubjectClickListener {
        void onSubjectClick(SubjectAttendance subject);
    }

    public SubjectAttendanceAdapter(List<SubjectAttendance> subjects, OnSubjectClickListener listener) {
        this.subjects = subjects;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subject_attendance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SubjectAttendance subject = subjects.get(position);
        holder.tvSubjectName.setText(subject.getSubjectName());
        holder.tvRatio.setText("Attended: " + subject.getAttended() + "/" + subject.getTotal() + " classes");
        holder.tvPercentage.setText(subject.getPercentage() + "%");
        
        holder.itemView.setOnClickListener(v -> listener.onSubjectClick(subject));
    }

    @Override
    public int getItemCount() {
        return subjects.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubjectName, tvRatio, tvPercentage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubjectName = itemView.findViewById(R.id.tvSubjectName);
            tvRatio = itemView.findViewById(R.id.tvAttendanceRatio);
            tvPercentage = itemView.findViewById(R.id.tvSubjectPercentage);
        }
    }
}

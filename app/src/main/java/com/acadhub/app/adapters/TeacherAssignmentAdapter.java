package com.acadhub.app.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.activities.StudentSubmissionListActivity;
import com.acadhub.app.fragments.PdfViewerFragment;
import com.acadhub.app.models.Assignment;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class TeacherAssignmentAdapter extends RecyclerView.Adapter<TeacherAssignmentAdapter.ViewHolder> {

    private List<Assignment> assignments;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    public TeacherAssignmentAdapter(List<Assignment> assignments) {
        this.assignments = assignments;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_assignment_submissions, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Assignment assignment = assignments.get(position);
        holder.tvTitle.setText(assignment.getTitle());
        holder.tvDeadline.setText("Deadline: " + assignment.getDeadline());

        // Fetch submission count
        db.collection("submissions")
                .whereEqualTo("assignmentId", assignment.getDocId())
                .whereEqualTo("status", "submitted")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int submittedCount = queryDocumentSnapshots.size();
                    db.collection("users").whereEqualTo("role", "Student").get()
                            .addOnSuccessListener(students -> {
                                int totalStudents = students.size();
                                holder.tvStats.setText("Submissions: " + submittedCount + "/" + totalStudents);
                                if (totalStudents > 0) {
                                    int progress = (submittedCount * 100) / totalStudents;
                                    holder.progressBar.setProgress(progress);
                                }
                            });
                });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), StudentSubmissionListActivity.class);
            intent.putExtra("assignmentId", assignment.getDocId());
            intent.putExtra("assignmentTitle", assignment.getTitle());
            v.getContext().startActivity(intent);
        });

        // Add PDF View functionality for Teacher (Master document)
        if (assignment.getPdfUri() != null && !assignment.getPdfUri().isEmpty()) {
            holder.btnViewPdf.setVisibility(View.VISIBLE);
            holder.btnViewPdf.setOnClickListener(v -> {
                if (v.getContext() instanceof AppCompatActivity) {
                    AppCompatActivity activity = (AppCompatActivity) v.getContext();
                    activity.getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, PdfViewerFragment.newInstance(assignment.getPdfUri()))
                            .addToBackStack(null)
                            .commit();
                }
            });
        } else {
            holder.btnViewPdf.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return assignments.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDeadline, tvStats;
        ProgressBar progressBar;
        MaterialButton btnViewPdf;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDeadline = itemView.findViewById(R.id.tvDeadline);
            tvStats = itemView.findViewById(R.id.tvSubmissionStats);
            progressBar = itemView.findViewById(R.id.pbSubmissionProgress);
            
            // Re-using same IDs or finding button if added to layout
            btnViewPdf = itemView.findViewById(R.id.btnViewPdf);
        }
    }
}

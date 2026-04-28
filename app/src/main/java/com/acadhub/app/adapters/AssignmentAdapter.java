package com.acadhub.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.fragments.PdfViewerFragment;
import com.acadhub.app.models.Assignment;
import com.acadhub.app.utils.PreferenceManager;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.ViewHolder> {

    public interface OnAssignmentInteractionListener {
        void onUploadWorkRequested(Assignment assignment);
    }

    private List<Assignment> assignments;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private PreferenceManager prefManager;
    private String currentUid = FirebaseAuth.getInstance().getUid();
    private OnAssignmentInteractionListener listener;

    public AssignmentAdapter(List<Assignment> assignments) {
        this.assignments = assignments;
    }

    public void setOnAssignmentInteractionListener(OnAssignmentInteractionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        prefManager = new PreferenceManager(parent.getContext());
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_assignment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Assignment assignment = assignments.get(position);
        holder.tvTitle.setText(assignment.getTitle());
        holder.tvBody.setText(assignment.getBody());
        
        String deadlinePrefix = "Teacher".equals(prefManager.getUserRole()) ? "Created: " : "Deadline: ";
        holder.tvDeadline.setText(deadlinePrefix + (assignment.getDeadline() != null ? assignment.getDeadline() : "N/A"));
        
        holder.sbProgress.setProgress(assignment.getProgress());
        holder.tvProgressLabel.setText("Completion: " + assignment.getProgress() + "%");

        updateStatusUI(holder, assignment);

        if ("Teacher".equals(prefManager.getUserRole())) {
            holder.btnSubmit.setVisibility(View.GONE);
            holder.sbProgress.setEnabled(false);
        } else {
            holder.btnSubmit.setText("Upload & Submit");
            holder.btnSubmit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onUploadWorkRequested(assignment);
                }
            });

            holder.sbProgress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        holder.tvProgressLabel.setText("Completion: " + progress + "%");
                    }
                }
                @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                    if (assignment.getDocId() != null && currentUid != null) {
                        Map<String, Object> data = new HashMap<>();
                        data.put("progress", seekBar.getProgress());
                        data.put("studentId", currentUid);
                        data.put("assignmentId", assignment.getDocId());

                        db.collection("submissions")
                                .document(currentUid + "_" + assignment.getDocId())
                                .set(data, SetOptions.merge());
                    }
                }
            });
        }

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

    private void updateStatusUI(ViewHolder holder, Assignment assignment) {
        String status = assignment.getSubmissionStatus();
        
        if ("Teacher".equals(prefManager.getUserRole())) {
            holder.tvStatusBadge.setText("Active");
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_tag_green);
            return;
        }

        String deadline = assignment.getDeadline();
        String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        if ("submitted".equalsIgnoreCase(status)) {
            holder.tvStatusBadge.setText("Submitted ✓");
            holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_tag_green);
            holder.btnSubmit.setVisibility(View.GONE);
        } else {
            holder.btnSubmit.setVisibility(View.VISIBLE);
            if (deadline != null && deadline.equals(today)) {
                holder.tvStatusBadge.setText("Due Today");
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_tag_red);
            } else {
                holder.tvStatusBadge.setText("Pending");
                holder.tvStatusBadge.setBackgroundResource(R.drawable.bg_tag_regular);
            }
        }
    }

    @Override
    public int getItemCount() {
        return assignments.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvBody, tvDeadline, tvStatusBadge, tvProgressLabel;
        SeekBar sbProgress;
        MaterialButton btnSubmit, btnViewPdf;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvAssignmentTitle);
            tvBody = itemView.findViewById(R.id.tvAssignmentBody);
            tvDeadline = itemView.findViewById(R.id.tvDeadline);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
            tvProgressLabel = itemView.findViewById(R.id.tvProgressLabel);
            sbProgress = itemView.findViewById(R.id.sbProgress);
            btnSubmit = itemView.findViewById(R.id.btnSubmit);
            btnViewPdf = itemView.findViewById(R.id.btnViewPdf);
        }
    }
}

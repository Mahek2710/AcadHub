package com.acadhub.app.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.models.StudentSubmission;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class SubmissionTrackerFragment extends Fragment {

    private String assignmentId, assignmentTitle;
    private TextView tvSubmissionCount;
    private ProgressBar pbSubmissionProgress;
    private RecyclerView rvStudentSubmissions;
    private SubmissionAdapter adapter;
    private PieChart submissionChart;
    private List<StudentSubmission> studentList = new ArrayList<>();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    public static SubmissionTrackerFragment newInstance(String id, String title) {
        SubmissionTrackerFragment fragment = new SubmissionTrackerFragment();
        Bundle args = new Bundle();
        args.putString("id", id);
        args.putString("title", title);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_submission_tracker, container, false);
        
        assignmentId = getArguments().getString("id");
        assignmentTitle = getArguments().getString("title");

        ((TextView)view.findViewById(R.id.tvTrackerTitle)).setText(assignmentTitle + " - Submissions");
        tvSubmissionCount = view.findViewById(R.id.tvSubmissionCount);
        pbSubmissionProgress = view.findViewById(R.id.pbSubmissionProgress);
        rvStudentSubmissions = view.findViewById(R.id.rvStudentSubmissions);
        submissionChart = view.findViewById(R.id.submissionChart);
        MaterialButton btnSendReminder = view.findViewById(R.id.btnSendReminder);

        rvStudentSubmissions.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new SubmissionAdapter(studentList);
        rvStudentSubmissions.setAdapter(adapter);

        setupChart();
        fetchStudentSubmissions();

        btnSendReminder.setOnClickListener(v -> showReminderBottomSheet());

        return view;
    }

    private void setupChart() {
        submissionChart.setUsePercentValues(true);
        submissionChart.getDescription().setEnabled(false);
        submissionChart.setHoleRadius(60f);
        submissionChart.setTransparentCircleRadius(65f);
        submissionChart.getLegend().setEnabled(false);
        submissionChart.setCenterText("Submissions");
        submissionChart.setCenterTextSize(14f);
    }

    private void fetchStudentSubmissions() {
        db.collection("users").whereEqualTo("role", "Student").get().addOnSuccessListener(query -> {
            studentList.clear();
            int submitted = 0;
            for (QueryDocumentSnapshot doc : query) {
                String name = doc.getString("name");
                String id = doc.getId();
                String status = (Math.random() > 0.5) ? "submitted" : "pending";
                if ("submitted".equals(status)) submitted++;
                studentList.add(new StudentSubmission(id, name, status, (int)(Math.random() * 100)));
            }
            adapter.notifyDataSetChanged();
            updateUI(submitted, query.size());
        });
    }

    private void updateUI(int submitted, int total) {
        tvSubmissionCount.setText(submitted + " out of " + total + " students submitted");
        if (total > 0) {
            pbSubmissionProgress.setProgress((submitted * 100) / total);
            updateChart(submitted, total - submitted);
        }
    }

    private void updateChart(int submitted, int pending) {
        List<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(submitted, "Submitted"));
        entries.add(new PieEntry(pending, "Pending"));

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(new int[]{Color.parseColor("#10B981"), Color.parseColor("#F59E0B")});
        dataSet.setDrawValues(false);

        PieData data = new PieData(dataSet);
        submissionChart.setData(data);
        submissionChart.invalidate();
    }

    private void showReminderBottomSheet() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_reminder, null);
        
        TextView tvMsg = view.findViewById(R.id.tvReminderMessage);
        MaterialButton btnConfirm = view.findViewById(R.id.btnConfirmReminder);
        MaterialButton btnCancel = view.findViewById(R.id.btnCancelReminder);

        String message = "Hey Student, " + assignmentTitle + " is still pending. Please submit soon!";
        tvMsg.setText(message);

        btnConfirm.setOnClickListener(v -> {
            sendReminders();
            bottomSheetDialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> bottomSheetDialog.dismiss());

        bottomSheetDialog.setContentView(view);
        bottomSheetDialog.show();
    }

    private void sendReminders() {
        db.collection("assignments").document(assignmentId).update("reminderSent", true)
            .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Reminders sent to all pending students!", Toast.LENGTH_SHORT).show());
    }

    private class SubmissionAdapter extends RecyclerView.Adapter<SubmissionAdapter.VH> {
        private List<StudentSubmission> list;
        SubmissionAdapter(List<StudentSubmission> l) { this.list = l; }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_student_submission, p, false));
        }

        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            StudentSubmission s = list.get(pos);
            h.name.setText(s.getStudentName());
            h.status.setText(s.getStatus().toUpperCase());
            h.status.setBackgroundResource("submitted".equals(s.getStatus()) ? R.drawable.bg_tag_green : R.drawable.bg_tag_red);
            h.progress.setProgress(s.getProgress());
            h.percent.setText(s.getProgress() + "%");
        }
        @Override public int getItemCount() { return list.size(); }
        class VH extends RecyclerView.ViewHolder {
            TextView name, status, percent; ProgressBar progress;
            VH(View v) { super(v);
                name = v.findViewById(R.id.tvStudentName);
                status = v.findViewById(R.id.tvSubmissionStatus);
                progress = v.findViewById(R.id.pbStudentProgress);
                percent = v.findViewById(R.id.tvProgressPercent);
            }
        }
    }
}

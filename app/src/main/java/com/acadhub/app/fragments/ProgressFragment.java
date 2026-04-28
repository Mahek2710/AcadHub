package com.acadhub.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.activities.StudentProgressActivity;
import com.acadhub.app.models.Submission;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class ProgressFragment extends Fragment {

    private RecyclerView rvStudents;
    private TextView tvAverageProgress;
    private StudentAdapter adapter;
    private List<StudentProgress> studentList;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_progress, container, false);
        
        db = FirebaseFirestore.getInstance();
        rvStudents = view.findViewById(R.id.rvStudentProgress);
        tvAverageProgress = view.findViewById(R.id.tvAverageProgress);
        rvStudents.setLayoutManager(new LinearLayoutManager(getContext()));
        
        studentList = new ArrayList<>();
        adapter = new StudentAdapter(studentList);
        rvStudents.setAdapter(adapter);

        // Hide old card elements from layout
        view.findViewById(R.id.btnUpdateProgress).setVisibility(View.GONE);

        fetchStudents();
        return view;
    }

    private void fetchStudents() {
        db.collection("users").whereEqualTo("role", "Student").get().addOnSuccessListener(queryDocumentSnapshots -> {
            studentList.clear();
            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                String id = doc.getId();
                String name = doc.getString("name");
                calculateAverage(id, name);
            }
        });
    }

    private void calculateAverage(String studentId, String name) {
        db.collection("submissions")
                .whereEqualTo("studentId", studentId)
                .whereEqualTo("status", "submitted")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    double total = 0;
                    int count = queryDocumentSnapshots.size();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        total += doc.getDouble("marks") != null ? doc.getDouble("marks") : 0;
                    }
                    int average = count > 0 ? (int)(total / count) : 0;
                    studentList.add(new StudentProgress(studentId, name, average));
                    adapter.notifyDataSetChanged();
                    updateClassAverage();
                });
    }

    private void updateClassAverage() {
        if (studentList.isEmpty()) {
            tvAverageProgress.setText("0%");
            return;
        }
        int total = 0;
        for (StudentProgress sp : studentList) {
            total += sp.average;
        }
        int classAvg = total / studentList.size();
        tvAverageProgress.setText(classAvg + "%");
    }

    private class StudentProgress {
        String id, name;
        int average;
        StudentProgress(String id, String name, int avg) {
            this.id = id; this.name = name; this.average = avg;
        }
    }

    private class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.VH> {
        private List<StudentProgress> list;
        StudentAdapter(List<StudentProgress> l) { this.list = l; }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_student_progress_row, p, false);
            return new VH(v);
        }

        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            StudentProgress s = list.get(pos);
            h.name.setText(s.name);
            h.progress.setProgress(s.average);
            h.percent.setText(s.average + "%");

            h.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(v.getContext(), StudentProgressActivity.class);
                intent.putExtra("studentId", s.id);
                intent.putExtra("studentName", s.name);
                v.getContext().startActivity(intent);
            });
        }

        @Override public int getItemCount() { return list.size(); }
        class VH extends RecyclerView.ViewHolder {
            TextView name, percent; ProgressBar progress;
            VH(View v) { super(v);
                name = v.findViewById(R.id.tvStudentName);
                percent = v.findViewById(R.id.tvProgressPercent);
                progress = v.findViewById(R.id.pbStudentProgress);
            }
        }
    }
}
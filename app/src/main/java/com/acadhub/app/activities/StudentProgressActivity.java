package com.acadhub.app.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.models.Submission;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class StudentProgressActivity extends AppCompatActivity {

    private RecyclerView rvAssignments;
    private AssignmentProgressAdapter adapter;
    private List<Submission> submissionList;
    private String studentId, studentName;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_progress);

        studentId = getIntent().getStringExtra("studentId");
        studentName = getIntent().getStringExtra("studentName");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Student Progress");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        db = FirebaseFirestore.getInstance();
        ((TextView)findViewById(R.id.tvStudentName)).setText(studentName);

        rvAssignments = findViewById(R.id.rvStudentAssignments);
        rvAssignments.setLayoutManager(new LinearLayoutManager(this));
        submissionList = new ArrayList<>();
        adapter = new AssignmentProgressAdapter(submissionList);
        rvAssignments.setAdapter(adapter);

        fetchStudentProgress();
    }

    private void fetchStudentProgress() {
        db.collection("submissions")
                .whereEqualTo("studentId", studentId)
                .whereEqualTo("status", "submitted")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    submissionList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        submissionList.add(doc.toObject(Submission.class));
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    private class AssignmentProgressAdapter extends RecyclerView.Adapter<AssignmentProgressAdapter.VH> {
        private List<Submission> list;
        AssignmentProgressAdapter(List<Submission> l) { this.list = l; }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_student_assignment_row, p, false);
            return new VH(v);
        }

        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            Submission s = list.get(pos);
            h.title.setText(s.getAssignmentTitle());
            h.marks.setText(String.valueOf(s.getMarks()));
            h.grade.setText(s.getGrade() != null ? s.getGrade() : "-");
        }

        @Override public int getItemCount() { return list.size(); }
        class VH extends RecyclerView.ViewHolder {
            TextView title, marks, grade;
            VH(View v) { super(v);
                title = v.findViewById(R.id.tvAssignmentTitle);
                marks = v.findViewById(R.id.tvMarks);
                grade = v.findViewById(R.id.tvGrade);
            }
        }
    }
}

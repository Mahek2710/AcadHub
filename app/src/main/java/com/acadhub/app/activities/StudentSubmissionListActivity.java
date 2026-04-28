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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import android.content.Intent;

public class StudentSubmissionListActivity extends AppCompatActivity {

    private RecyclerView rvSubmissions;
    private SubmissionAdapter adapter;
    private List<Submission> submissionList;
    private String assignmentId;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_submission_list);

        assignmentId = getIntent().getStringExtra("assignmentId");
        String title = getIntent().getStringExtra("assignmentTitle");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title != null ? title : "Submissions");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        db = FirebaseFirestore.getInstance();
        rvSubmissions = findViewById(R.id.rvStudentSubmissions);
        rvSubmissions.setLayoutManager(new LinearLayoutManager(this));
        
        submissionList = new ArrayList<>();
        adapter = new SubmissionAdapter(submissionList);
        rvSubmissions.setAdapter(adapter);

        fetchSubmissions();
    }

    private void fetchSubmissions() {
        // Fetch all students first to ensure we show everyone
        db.collection("users").whereEqualTo("role", "Student").get().addOnSuccessListener(students -> {
            submissionList.clear();
            for (QueryDocumentSnapshot studentDoc : students) {
                String studentId = studentDoc.getId();
                String studentName = studentDoc.getString("name");
                
                // For each student, find their submission for this assignment
                db.collection("submissions")
                        .whereEqualTo("assignmentId", assignmentId)
                        .whereEqualTo("studentId", studentId)
                        .get()
                        .addOnSuccessListener(subs -> {
                            if (!subs.isEmpty()) {
                                Submission s = subs.getDocuments().get(0).toObject(Submission.class);
                                submissionList.add(s);
                            } else {
                                Submission s = new Submission();
                                s.setStudentId(studentId);
                                s.setStudentName(studentName);
                                s.setStatus("pending");
                                s.setAssignmentId(assignmentId);
                                submissionList.add(s);
                            }
                            adapter.notifyDataSetChanged();
                        });
            }
        });
    }

    private class SubmissionAdapter extends RecyclerView.Adapter<SubmissionAdapter.VH> {
        private List<Submission> list;
        SubmissionAdapter(List<Submission> l) { this.list = l; }

        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int vt) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_student_submission_row, p, false));
        }

        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            Submission s = list.get(pos);
            h.name.setText(s.getStudentName());
            
            if ("submitted".equals(s.getStatus())) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                h.date.setText("Submitted: " + (s.getSubmissionDate() != null ? sdf.format(s.getSubmissionDate().toDate()) : "Unknown"));
                h.badge.setText("Submitted");
                h.badge.setBackgroundResource(R.drawable.bg_tag_green);
                
                h.itemView.setOnClickListener(v -> {
                    Intent intent = new Intent(v.getContext(), SubmissionDetailActivity.class);
                    intent.putExtra("assignmentId", s.getAssignmentId());
                    intent.putExtra("studentId", s.getStudentId());
                    intent.putExtra("studentName", s.getStudentName());
                    v.getContext().startActivity(intent);
                });
            } else {
                h.date.setText("Not submitted");
                h.badge.setText("Pending");
                h.badge.setBackgroundResource(R.drawable.bg_tag_red);
                h.itemView.setOnClickListener(null);
            }
        }

        @Override public int getItemCount() { return list.size(); }
        class VH extends RecyclerView.ViewHolder {
            TextView name, date, badge;
            VH(View v) { super(v);
                name = v.findViewById(R.id.tvStudentName);
                date = v.findViewById(R.id.tvSubmissionDate);
                badge = v.findViewById(R.id.tvStatusBadge);
            }
        }
    }
}

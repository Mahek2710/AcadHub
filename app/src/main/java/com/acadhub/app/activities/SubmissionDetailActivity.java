package com.acadhub.app.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.acadhub.app.R;
import com.acadhub.app.models.Submission;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class SubmissionDetailActivity extends AppCompatActivity {

    private String assignmentId, studentId, studentName;
    private FirebaseFirestore db;
    private Submission currentSubmission;

    private TextInputEditText etMarks, etGrade;
    private android.widget.TextView tvName, tvDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submission_detail);

        assignmentId = getIntent().getStringExtra("assignmentId");
        studentId = getIntent().getStringExtra("studentId");
        studentName = getIntent().getStringExtra("studentName");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Submission Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        db = FirebaseFirestore.getInstance();

        tvName = findViewById(R.id.tvStudentName);
        tvDate = findViewById(R.id.tvSubmissionDate);
        etMarks = findViewById(R.id.etMarks);
        etGrade = findViewById(R.id.etGrade);
        MaterialButton btnViewDoc = findViewById(R.id.btnViewDocument);
        MaterialButton btnSave = findViewById(R.id.btnSaveMarks);

        tvName.setText(studentName);

        fetchSubmissionDetails();

        btnViewDoc.setOnClickListener(v -> {
            if (currentSubmission != null && currentSubmission.getFileUrl() != null) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(Uri.parse(currentSubmission.getFileUrl()), "application/pdf");
                intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                try {
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(this, "No PDF viewer found", Toast.LENGTH_SHORT).show();
                    // Fallback to browser
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(currentSubmission.getFileUrl())));
                }
            } else {
                Toast.makeText(this, "No document attached", Toast.LENGTH_SHORT).show();
            }
        });

        btnSave.setOnClickListener(v -> saveMarks());
    }

    private void fetchSubmissionDetails() {
        db.collection("submissions")
                .whereEqualTo("assignmentId", assignmentId)
                .whereEqualTo("studentId", studentId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        currentSubmission = queryDocumentSnapshots.getDocuments().get(0).toObject(Submission.class);
                        if (currentSubmission != null) {
                            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                            tvDate.setText("Submitted on: " + (currentSubmission.getSubmissionDate() != null ? 
                                    sdf.format(currentSubmission.getSubmissionDate().toDate()) : "Unknown"));
                            
                            etMarks.setText(String.valueOf(currentSubmission.getMarks()));
                            etGrade.setText(currentSubmission.getGrade());
                        }
                    }
                });
    }

    private void saveMarks() {
        String marksStr = etMarks.getText().toString();
        String grade = etGrade.getText().toString();

        if (marksStr.isEmpty()) {
            etMarks.setError("Required");
            return;
        }

        double marks = Double.parseDouble(marksStr);
        Map<String, Object> updates = new HashMap<>();
        updates.put("marks", marks);
        updates.put("grade", grade);

        db.collection("submissions").document(studentId + assignmentId)
                .set(updates, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Marks saved successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error saving marks", Toast.LENGTH_SHORT).show());
    }
}

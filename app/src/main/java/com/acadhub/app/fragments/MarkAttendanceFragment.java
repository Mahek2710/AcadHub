package com.acadhub.app.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MarkAttendanceFragment extends Fragment {

    private AutoCompleteTextView spinnerSubject;
    private EditText etClassName;
    private RecyclerView rvStudentList;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private List<StudentStatus> studentList = new ArrayList<>();
    private StudentAdapter adapter;
    private Calendar selectedDate = Calendar.getInstance();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mark_attendance, container, false);

        etClassName = view.findViewById(R.id.etClassName);
        spinnerSubject = view.findViewById(R.id.spinnerSubject);
        rvStudentList = view.findViewById(R.id.rvStudentList);

        setupSubjectSpinner();
        setupStudentList();
        
        view.findViewById(R.id.btnSelectDate).setOnClickListener(v -> showDatePicker());
        view.findViewById(R.id.btnSubmitAttendance).setOnClickListener(v -> submitAttendance());

        return view;
    }

    private void setupSubjectSpinner() {
        String[] subjects = {"MADL", "NLP", "ADS", "CBD", "SEA"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, subjects);
        spinnerSubject.setAdapter(adapter);
    }

    private void setupStudentList() {
        rvStudentList.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new StudentAdapter(studentList);
        rvStudentList.setAdapter(adapter);

        db.collection("users").whereEqualTo("role", "Student").get().addOnSuccessListener(query -> {
            studentList.clear();
            for (QueryDocumentSnapshot doc : query) {
                studentList.add(new StudentStatus(doc.getId(), doc.getString("name")));
            }
            adapter.notifyDataSetChanged();
        });
    }

    private void showDatePicker() {
        new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
            selectedDate.set(year, month, dayOfMonth);
            Toast.makeText(getContext(), "Selected: " + dateFormat.format(selectedDate.getTime()), Toast.LENGTH_SHORT).show();
        }, selectedDate.get(Calendar.YEAR), selectedDate.get(Calendar.MONTH), selectedDate.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void submitAttendance() {
        String className = etClassName.getText().toString().trim();
        String subject = spinnerSubject.getText().toString();

        if (className.isEmpty()) {
            Toast.makeText(getContext(), "Enter class name", Toast.LENGTH_SHORT).show();
            return;
        }
        if (subject.isEmpty()) {
            Toast.makeText(getContext(), "Select subject", Toast.LENGTH_SHORT).show();
            return;
        }

        String dateStr = new SimpleDateFormat("dd", Locale.getDefault()).format(selectedDate.getTime());
        String fullDate = dateFormat.format(selectedDate.getTime());

        for (StudentStatus student : studentList) {
            Map<String, Object> log = new HashMap<>();
            log.put("studentId", student.id);
            log.put("className", className);
            log.put("subject", subject);
            log.put("date", dateStr);
            log.put("fullDate", fullDate);
            log.put("status", student.isPresent ? "attended" : "absent");
            log.put("time", "10:00 AM"); // Default for demo

            db.collection("attendance_logs").add(log);
            
            // Increment overall counts
            db.collection("attendance")
                .whereEqualTo("studentId", student.id)
                .whereEqualTo("subject", subject)
                .get()
                .addOnSuccessListener(query -> {
                    if (query.isEmpty()) {
                        Map<String, Object> att = new HashMap<>();
                        att.put("studentId", student.id);
                        att.put("subject", subject);
                        att.put("attendedClasses", student.isPresent ? 1 : 0);
                        att.put("totalClasses", 1);
                        db.collection("attendance").add(att);
                    } else {
                        String docId = query.getDocuments().get(0).getId();
                        long att = query.getDocuments().get(0).getLong("attendedClasses");
                        long total = query.getDocuments().get(0).getLong("totalClasses");
                        db.collection("attendance").document(docId)
                            .update("attendedClasses", student.isPresent ? att + 1 : att,
                                    "totalClasses", total + 1);
                    }
                });
        }
        Toast.makeText(getContext(), "Attendance Submitted for " + className, Toast.LENGTH_SHORT).show();
    }

    private static class StudentStatus {
        String id, name;
        boolean isPresent = true;
        StudentStatus(String id, String name) { this.id = id; this.name = name; }
    }

    private class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> {
        List<StudentStatus> students;
        StudentAdapter(List<StudentStatus> students) { this.students = students; }
        @NonNull @Override public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_multiple_choice, parent, false);
            return new ViewHolder(v);
        }
        @Override public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            StudentStatus s = students.get(position);
            ((android.widget.CheckedTextView)holder.itemView).setText(s.name);
            ((android.widget.CheckedTextView)holder.itemView).setChecked(s.isPresent);
            holder.itemView.setOnClickListener(v -> {
                s.isPresent = !s.isPresent;
                ((android.widget.CheckedTextView)holder.itemView).setChecked(s.isPresent);
            });
        }
        @Override public int getItemCount() { return students.size(); }
        class ViewHolder extends RecyclerView.ViewHolder {
            ViewHolder(View v) { super(v); }
        }
    }
}
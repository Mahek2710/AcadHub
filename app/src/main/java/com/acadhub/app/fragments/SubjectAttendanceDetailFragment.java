package com.acadhub.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.acadhub.app.R;
import com.acadhub.app.models.SubjectAttendance;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.HashMap;
import java.util.Map;

public class SubjectAttendanceDetailFragment extends Fragment {

    private static final String ARG_SUBJECT = "subject";
    private SubjectAttendance subject;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private String userId = FirebaseAuth.getInstance().getUid();
    private Map<Integer, AttendanceLog> attendanceLogs = new HashMap<>();
    private GridLayout calendarGrid;

    public static SubjectAttendanceDetailFragment newInstance(SubjectAttendance subject) {
        SubjectAttendanceDetailFragment fragment = new SubjectAttendanceDetailFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_SUBJECT, subject);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            subject = (SubjectAttendance) getArguments().getSerializable(ARG_SUBJECT);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_subject_attendance_detail, container, false);

        TextView tvSubjectName = view.findViewById(R.id.tvDetailSubjectName);
        calendarGrid = view.findViewById(R.id.calendarGrid);

        if (subject != null) {
            tvSubjectName.setText(subject.getSubjectName() + " Attendance");
            fetchAttendanceLogs();
        }

        return view;
    }

    private void fetchAttendanceLogs() {
        if (userId == null || subject == null) return;

        db.collection("attendance_logs")
                .whereEqualTo("studentId", userId)
                .whereEqualTo("subject", subject.getSubjectName())
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) {
                        renderCalendar(); // Render empty calendar if error
                        return;
                    }

                    attendanceLogs.clear();
                    for (QueryDocumentSnapshot doc : value) {
                        String dateStr = doc.getString("date"); // Expected "DD" for simplicity in this demo month
                        String status = doc.getString("status");
                        String time = doc.getString("time");
                        try {
                            int day = Integer.parseInt(dateStr);
                            attendanceLogs.put(day, new AttendanceLog(status, time));
                        } catch (Exception e) {
                            // skip invalid dates
                        }
                    }
                    renderCalendar();
                });
    }

    private void renderCalendar() {
        if (getContext() == null) return;
        calendarGrid.removeAllViews();

        for (int i = 1; i <= 31; i++) {
            final int day = i;
            View dayView = LayoutInflater.from(getContext()).inflate(R.layout.item_calendar_day, calendarGrid, false);
            TextView tvDay = dayView.findViewById(R.id.tvDayNumber);
            View statusDot = dayView.findViewById(R.id.statusDot);

            tvDay.setText(String.valueOf(i));

            AttendanceLog log = attendanceLogs.get(day);
            if (log != null) {
                statusDot.setVisibility(View.VISIBLE);
                boolean attended = "attended".equalsIgnoreCase(log.status);
                statusDot.setBackgroundResource(attended ? R.drawable.dot_green : R.drawable.dot_red);
                dayView.setOnClickListener(v -> showLecturePopup(day, attended, log.time));
            } else {
                statusDot.setVisibility(View.INVISIBLE);
            }

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(8, 8, 8, 8);
            dayView.setLayoutParams(params);

            calendarGrid.addView(dayView);
        }
    }

    private void showLecturePopup(int day, boolean attended, String time) {
        String status = attended ? "Attended" : "Absent";
        
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Lecture Details - Oct " + day)
                .setMessage("Subject: " + subject.getSubjectName() + "\nTime: " + time + "\nStatus: " + status)
                .setPositiveButton("Close", null)
                .show();
    }

    private static class AttendanceLog {
        String status;
        String time;
        AttendanceLog(String status, String time) {
            this.status = status;
            this.time = time;
        }
    }
}

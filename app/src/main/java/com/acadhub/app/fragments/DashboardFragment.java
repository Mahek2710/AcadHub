package com.acadhub.app.fragments;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import com.acadhub.app.R;
import com.acadhub.app.activities.LoginActivity;
import com.acadhub.app.activities.MainActivity;
import com.acadhub.app.utils.PreferenceManager;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import org.json.JSONException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private PreferenceManager prefManager;
    private TextView tvGreeting, tvUserName, tvQuoteText, tvStreakCount, tvNearestSpotDistance;
    private TextView tvAssignmentCount, tvExtraTitle, tvExtraSubtitle, tvExtraValue, tvExtraIcon, tvAttendancePercent;
    private TextView tvTotalAssignments, tvTotalStudents, tvSubmittedToday, tvPendingToday;
    private LinearLayout llTasksContainer;
    private View teacherSummaryGrid, userCardsGrid, cardStreakDashboard;
    private TextView tvNoTasks, tvTasksHeader;
    private FirebaseFirestore db;
    private FusedLocationProviderClient fusedLocationClient;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);
        prefManager = new PreferenceManager(requireContext());
        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvUserName = view.findViewById(R.id.tvUserName);
        tvQuoteText = view.findViewById(R.id.tvQuoteText);
        tvStreakCount = view.findViewById(R.id.tvStreakCount);
        cardStreakDashboard = view.findViewById(R.id.cardStreakDashboard);
        tvNearestSpotDistance = view.findViewById(R.id.tvNearestSpotDistance);
        
        tvAssignmentCount = view.findViewById(R.id.tvAssignmentCount);
        tvExtraIcon = view.findViewById(R.id.tvExtraIcon);
        tvExtraTitle = view.findViewById(R.id.tvExtraTitle);
        tvExtraSubtitle = view.findViewById(R.id.tvExtraSubtitle);
        tvExtraValue = view.findViewById(R.id.tvExtraValue);
        tvAttendancePercent = view.findViewById(R.id.tvAttendancePercent);
        
        teacherSummaryGrid = view.findViewById(R.id.teacherSummaryGrid);
        userCardsGrid = view.findViewById(R.id.gridLayout);
        
        tvTotalAssignments = view.findViewById(R.id.tvTotalAssignments);
        tvTotalStudents = view.findViewById(R.id.tvTotalStudents);
        tvSubmittedToday = view.findViewById(R.id.tvSubmittedToday);
        tvPendingToday = view.findViewById(R.id.tvPendingToday);

        llTasksContainer = view.findViewById(R.id.llTasksContainer);
        tvNoTasks = view.findViewById(R.id.tvNoTasks);
        tvTasksHeader = view.findViewById(R.id.tvTasksHeader);

        setupClickListeners(view);
        setupRoleSpecificUI();
        
        updateGreeting();
        fetchUserData();
        fetchDailyQuote();
        fetchDynamicStats();
        updateNearestLibraryDistance();

        if ("Teacher".equals(prefManager.getUserRole())) {
            fetchTeacherStats();
            fetchSubmissionsForTeacher();
        } else {
            syncAssignments();
        }

        return view;
    }

    private void setupClickListeners(View view) {
        view.findViewById(R.id.cardAssignments).setOnClickListener(v -> navigateTo(new AssignmentsFragment()));
        view.findViewById(R.id.cardAttendance).setOnClickListener(v -> {
            if ("Teacher".equals(prefManager.getUserRole())) {
                navigateTo(new MarkAttendanceFragment());
            } else {
                navigateTo(new AttendanceFragment());
            }
        });
        view.findViewById(R.id.cardNotes).setOnClickListener(v -> {
            if ("Teacher".equals(prefManager.getUserRole())) {
                navigateTo(new ProgressFragment());
            } else {
                navigateTo(new StreaksFragment());
            }
        });
        view.findViewById(R.id.cardStudySpot).setOnClickListener(v -> navigateTo(new StudySpotFragment()));

        view.findViewById(R.id.btnLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            prefManager.setLoggedIn(false);
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void setupRoleSpecificUI() {
        if ("Teacher".equals(prefManager.getUserRole())) {
            teacherSummaryGrid.setVisibility(View.VISIBLE);
            cardStreakDashboard.setVisibility(View.GONE);
            tvExtraIcon.setText("📈");
            tvExtraTitle.setText("Progress");
            tvExtraSubtitle.setText("Class Average");
            tvExtraValue.setText("0%");
            tvAttendancePercent.setText("Mark");
            tvTasksHeader.setText("RECENT SUBMISSIONS");
        } else {
            teacherSummaryGrid.setVisibility(View.GONE);
            cardStreakDashboard.setVisibility(View.VISIBLE);
            tvExtraIcon.setText("🔥");
            tvExtraTitle.setText("Streaks");
            tvExtraSubtitle.setText("Learning Days");
            tvExtraValue.setText("0");
            tvAttendancePercent.setText("0%");
            tvTasksHeader.setText("TODAY'S TASKS");
        }
    }

    private void fetchDynamicStats() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        // Fetch Streak
        db.collection("users").document(uid).addSnapshotListener((doc, e) -> {
            if (doc != null && doc.exists()) {
                long streak = doc.contains("streak") ? doc.getLong("streak") : 0;
                tvStreakCount.setText(streak + " day streak");
                if (!"Teacher".equals(prefManager.getUserRole())) {
                    tvExtraValue.setText(String.valueOf(streak));
                }
            }
        });

        // Fetch Attendance for student
        if (!"Teacher".equals(prefManager.getUserRole())) {
            db.collection("attendance").whereEqualTo("studentId", uid).addSnapshotListener((value, error) -> {
                if (value != null) {
                    int totalAttended = 0;
                    int totalClasses = 0;
                    for (QueryDocumentSnapshot doc : value) {
                        totalAttended += doc.getLong("attendedClasses").intValue();
                        totalClasses += doc.getLong("totalClasses").intValue();
                    }
                    int percent = (totalClasses > 0) ? (totalAttended * 100) / totalClasses : 0;
                    tvAttendancePercent.setText(percent + "%");
                }
            });
        }
    }

    private void updateNearestLibraryDistance() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            tvNearestSpotDistance.setText("GPS Off");
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                // Hardcoded City Library for demo (Lat/Long)
                Location libraryLoc = new Location("");
                libraryLoc.setLatitude(19.0760); 
                libraryLoc.setLongitude(72.8777);
                
                float distanceInMeters = location.distanceTo(libraryLoc);
                if (distanceInMeters < 1000) {
                    tvNearestSpotDistance.setText((int)distanceInMeters + "m");
                } else {
                    tvNearestSpotDistance.setText(String.format(Locale.getDefault(), "%.1fkm", distanceInMeters / 1000));
                }
            } else {
                tvNearestSpotDistance.setText("Locating...");
            }
        });
    }

    private void updateGreeting() {
        Calendar c = Calendar.getInstance();
        int hour = c.get(Calendar.HOUR_OF_DAY);
        if (hour < 12) tvGreeting.setText("Good morning 👋");
        else if (hour < 16) tvGreeting.setText("Good afternoon 👋");
        else tvGreeting.setText("Good evening 👋");
    }

    private void fetchUserData() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            db.collection("users").document(user.getUid()).get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            String name = doc.getString("name");
                            if (name != null) tvUserName.setText("Hey, " + name.split(" ")[0] + "!");
                        }
                    });
        }
    }

    private void fetchTeacherStats() {
        db.collection("assignments").get().addOnSuccessListener(query -> {
            tvTotalAssignments.setText(String.valueOf(query.size()));
            int submittedToday = 0;
            int pendingToday = 0;
            String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
            
            for (QueryDocumentSnapshot doc : query) {
                String deadline = doc.getString("deadline");
                String status = doc.getString("submissionStatus");
                if (today.equals(deadline)) {
                    if ("submitted".equals(status)) submittedToday++;
                    else pendingToday++;
                }
            }
            tvSubmittedToday.setText(String.valueOf(submittedToday));
            tvPendingToday.setText(String.valueOf(pendingToday));
        });

        db.collection("users").whereEqualTo("role", "Student").get().addOnSuccessListener(query -> {
            tvTotalStudents.setText(String.valueOf(query.size()));
        });
    }

    private void syncAssignments() {
        db.collection("assignments")
                .whereEqualTo("submissionStatus", "pending")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(5)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;
                    
                    tvAssignmentCount.setText(String.valueOf(value.size()));
                    llTasksContainer.removeAllViews();
                    
                    if (value.isEmpty()) {
                        tvNoTasks.setVisibility(View.VISIBLE);
                    } else {
                        tvNoTasks.setVisibility(View.GONE);
                        for (QueryDocumentSnapshot doc : value) {
                            addTaskRow(doc.getString("title"), doc.getString("deadline"));
                        }
                    }
                });
    }

    private void fetchSubmissionsForTeacher() {
        db.collection("assignments")
                .whereEqualTo("submissionStatus", "submitted")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(5)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;
                    
                    llTasksContainer.removeAllViews();
                    if (value.isEmpty()) {
                        tvNoTasks.setVisibility(View.VISIBLE);
                        tvNoTasks.setText("No recent submissions");
                    } else {
                        tvNoTasks.setVisibility(View.GONE);
                        for (QueryDocumentSnapshot doc : value) {
                            addSubmissionRow(doc.getString("title"), "By Student");
                        }
                    }
                });
    }

    private void addTaskRow(String title, String deadline) {
        if (getContext() == null) return;
        View row = LayoutInflater.from(getContext()).inflate(R.layout.item_task_row, llTasksContainer, false);
        TextView tvTitle = row.findViewById(R.id.tvTaskTitle);
        TextView tvTag = row.findViewById(R.id.tvTaskTag);
        View dot = row.findViewById(R.id.taskDot);

        tvTitle.setText(title);
        String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        if (deadline != null && deadline.equals(today)) {
            tvTag.setText("Due today");
            tvTag.setBackgroundResource(R.drawable.bg_tag_red);
            dot.setBackgroundResource(R.drawable.dot_red);
        } else {
            tvTag.setText("Upcoming");
            tvTag.setBackgroundResource(R.drawable.bg_tag_yellow);
            dot.setBackgroundResource(R.drawable.dot_yellow);
        }
        llTasksContainer.addView(row);
    }

    private void addSubmissionRow(String title, String studentName) {
        if (getContext() == null) return;
        View row = LayoutInflater.from(getContext()).inflate(R.layout.item_task_row, llTasksContainer, false);
        TextView tvTitle = row.findViewById(R.id.tvTaskTitle);
        TextView tvTag = row.findViewById(R.id.tvTaskTag);
        View dot = row.findViewById(R.id.taskDot);

        tvTitle.setText(title);
        tvTag.setText("Submitted");
        tvTag.setBackgroundResource(R.drawable.bg_tag_green);
        dot.setBackgroundResource(R.drawable.dot_green);

        llTasksContainer.addView(row);
    }

    private void fetchDailyQuote() {
        String url = "https://quoteslate.vercel.app/api/quotes/random";
        RequestQueue queue = Volley.newRequestQueue(requireContext());
        JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET, url, null,
                res -> {
                    try { tvQuoteText.setText("\"" + res.getString("quote") + "\""); }
                    catch (JSONException e) { tvQuoteText.setText("\"Keep pushing forward!\""); }
                }, err -> tvQuoteText.setText("\"Stay focused, stay productive!\""));
        queue.add(req);
    }

    private void navigateTo(Fragment fragment) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).loadFragment(fragment);
        }
    }
}
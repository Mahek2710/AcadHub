package com.acadhub.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.adapters.AssignmentAdapter;
import com.acadhub.app.adapters.TeacherAssignmentAdapter;
import com.acadhub.app.models.Assignment;
import com.acadhub.app.utils.PreferenceManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class UrgentAssignmentsFragment extends Fragment {

    private RecyclerView rvUrgent;
    private RecyclerView.Adapter adapter;
    private List<Assignment> assignmentList;
    private TextView tvNoData, tvTitle, tvSubtitle;
    private FirebaseFirestore firestore;
    private ListenerRegistration listenerRegistration;
    private PreferenceManager prefManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_urgent_assignments, container, false);

        rvUrgent = view.findViewById(R.id.rvUrgent);
        tvNoData = view.findViewById(R.id.tvNoUrgent);
        tvTitle = view.findViewById(R.id.tvUrgentTitle);
        tvSubtitle = view.findViewById(R.id.tvUrgentSubtitle);
        
        firestore = FirebaseFirestore.getInstance();
        prefManager = new PreferenceManager(requireContext());

        rvUrgent.setLayoutManager(new LinearLayoutManager(getContext()));
        assignmentList = new ArrayList<>();
        
        if ("Teacher".equals(prefManager.getUserRole())) {
            adapter = new TeacherAssignmentAdapter(assignmentList);
        } else {
            adapter = new AssignmentAdapter(assignmentList);
        }
        rvUrgent.setAdapter(adapter);

        setupUIByRole();
        startRealtimeUpdates();

        return view;
    }

    private void setupUIByRole() {
        if ("Teacher".equals(prefManager.getUserRole())) {
            tvTitle.setText("Submissions");
            tvSubtitle.setText("Assignments you've posted");
            tvNoData.setText("No assignments found!");
        } else {
            tvTitle.setText("Urgent Deadlines");
            tvSubtitle.setText("Assignments due in next 2 hours");
            tvNoData.setText("No urgent assignments found!");
        }
    }

    private void startRealtimeUpdates() {
        Query query;
        if ("Teacher".equals(prefManager.getUserRole())) {
            // Teacher sees assignments they posted
            query = firestore.collection("assignments")
                    .whereEqualTo("teacherId", FirebaseAuth.getInstance().getUid())
                    .orderBy("timestamp", Query.Direction.DESCENDING);
        } else {
            // Student sees all assignments (urgent filter logic below)
            query = firestore.collection("assignments")
                    .orderBy("timestamp", Query.Direction.DESCENDING);
        }

        listenerRegistration = query.addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null || queryDocumentSnapshots == null) return;
                    
                    assignmentList.clear();
                    if ("Teacher".equals(prefManager.getUserRole())) {
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            Assignment assignment = document.toObject(Assignment.class);
                            assignment.setDocId(document.getId());
                            assignmentList.add(assignment);
                        }
                    } else {
                        long currentTime = System.currentTimeMillis();
                        long urgentWindow = 24 * 60 * 60 * 1000;

                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            Assignment assignment = document.toObject(Assignment.class);
                            assignment.setDocId(document.getId());

                            if ("submitted".equalsIgnoreCase(assignment.getSubmissionStatus())) continue;

                            String deadlineStr = assignment.getDeadline();
                            if (deadlineStr != null) {
                                try {
                                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                                    Date deadlineDate = sdf.parse(deadlineStr);
                                    if (deadlineDate != null) {
                                        long diff = deadlineDate.getTime() - currentTime;
                                        if (diff > -(12 * 60 * 60 * 1000) && diff <= urgentWindow) {
                                            assignmentList.add(assignment);
                                        }
                                    }
                                } catch (Exception ex) { ex.printStackTrace(); }
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                    tvNoData.setVisibility(assignmentList.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (listenerRegistration != null) {
            listenerRegistration.remove();
        }
    }
}

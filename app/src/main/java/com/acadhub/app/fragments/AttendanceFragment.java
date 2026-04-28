package com.acadhub.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.adapters.SubjectAttendanceAdapter;
import com.acadhub.app.models.SubjectAttendance;
import com.acadhub.app.utils.CircularProgressView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceFragment extends Fragment implements SubjectAttendanceAdapter.OnSubjectClickListener {

    private CircularProgressView overallProgressRing;
    private RecyclerView rvSubjectAttendance;
    private SubjectAttendanceAdapter adapter;
    private List<SubjectAttendance> subjectList = new ArrayList<>();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private String userId = FirebaseAuth.getInstance().getUid();
    private final String[] defaultSubjects = {"MADL", "NLP", "ADS", "CBD", "SEA"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_attendance, container, false);

        overallProgressRing = view.findViewById(R.id.overallProgressRing);
        rvSubjectAttendance = view.findViewById(R.id.rvSubjectAttendance);

        setupRecyclerView();
        initializeSubjects();
        fetchRealtimeAttendance();

        return view;
    }

    private void setupRecyclerView() {
        rvSubjectAttendance.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new SubjectAttendanceAdapter(subjectList, this);
        rvSubjectAttendance.setAdapter(adapter);
    }

    private void initializeSubjects() {
        subjectList.clear();
        for (String sub : defaultSubjects) {
            subjectList.add(new SubjectAttendance(sub, 0, 0, 0));
        }
        adapter.notifyDataSetChanged();
    }

    private void fetchRealtimeAttendance() {
        if (userId == null) return;

        db.collection("attendance")
                .whereEqualTo("studentId", userId)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;

                    Map<String, SubjectAttendance> dataMap = new HashMap<>();
                    for (QueryDocumentSnapshot doc : value) {
                        String name = doc.getString("subject");
                        int attended = doc.getLong("attendedClasses").intValue();
                        int total = doc.getLong("totalClasses").intValue();
                        int percent = (total > 0) ? (attended * 100) / total : 0;
                        dataMap.put(name, new SubjectAttendance(name, percent, attended, total));
                    }

                    int totalAttended = 0;
                    int totalClasses = 0;

                    for (int i = 0; i < subjectList.size(); i++) {
                        String subName = subjectList.get(i).getSubjectName();
                        if (dataMap.containsKey(subName)) {
                            SubjectAttendance updated = dataMap.get(subName);
                            subjectList.set(i, updated);
                            totalAttended += updated.getAttended();
                            totalClasses += updated.getTotal();
                        }
                    }

                    adapter.notifyDataSetChanged();
                    
                    int overallPercent = (totalClasses > 0) ? (totalAttended * 100) / totalClasses : 0;
                    overallProgressRing.setProgress(overallPercent);
                });
    }

    @Override
    public void onSubjectClick(SubjectAttendance subject) {
        Fragment detailFragment = SubjectAttendanceDetailFragment.newInstance(subject);
        getParentFragmentManager().beginTransaction()
                .setCustomAnimations(R.anim.fade_in, R.anim.fade_out, R.anim.fade_in, R.anim.fade_out)
                .replace(R.id.fragment_container, detailFragment)
                .addToBackStack(null)
                .commit();
    }
}

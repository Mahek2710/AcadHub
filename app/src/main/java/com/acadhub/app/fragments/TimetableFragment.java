package com.acadhub.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.adapters.TimetableAdapter;
import com.acadhub.app.db.AppDatabase;
import com.acadhub.app.models.TimetableEntry;
import com.acadhub.app.utils.PreferenceManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TimetableFragment extends Fragment implements TimetableAdapter.OnEntryClickListener {

    private TabLayout tabDays;
    private RecyclerView rvTimetable;
    private FloatingActionButton fabAdd;
    private View emptyState;
    private TimetableAdapter adapter;
    private List<TimetableEntry> entries = new ArrayList<>();
    private AppDatabase db;
    private FirebaseFirestore firestore;
    private PreferenceManager prefManager;
    private String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_timetable, container, false);

        db = AppDatabase.getInstance(requireContext());
        firestore = FirebaseFirestore.getInstance();
        prefManager = new PreferenceManager(requireContext());
        
        tabDays = view.findViewById(R.id.tabDays);
        rvTimetable = view.findViewById(R.id.rvTimetable);
        fabAdd = view.findViewById(R.id.fabAddEntry);
        emptyState = view.findViewById(R.id.tvEmptyTimetable);

        setupTabs();
        setupRecyclerView();

        // Role-based visibility
        if ("Student".equals(prefManager.getUserRole())) {
            fabAdd.setVisibility(View.GONE);
        } else {
            fabAdd.setVisibility(View.VISIBLE);
            fabAdd.setOnClickListener(v -> showAddEditDialog(null));
        }

        loadEntries(days[0]);

        return view;
    }

    private void setupTabs() {
        for (String day : days) {
            tabDays.addTab(tabDays.newTab().setText(day));
        }

        tabDays.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                loadEntries(days[tab.getPosition()]);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupRecyclerView() {
        adapter = new TimetableAdapter(entries, this);
        rvTimetable.setLayoutManager(new LinearLayoutManager(getContext()));
        rvTimetable.setAdapter(adapter);
    }

    private void loadEntries(String day) {
        // Removed .orderBy("time") to avoid requiring a composite index in Firestore.
        // We will sort the entries locally instead.
        firestore.collection("timetable")
                .whereEqualTo("day", day)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    entries.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        TimetableEntry entry = document.toObject(TimetableEntry.class);
                        entries.add(entry);
                    }
                    
                    // Sort locally by time
                    Collections.sort(entries, (e1, e2) -> e1.getTime().compareTo(e2.getTime()));
                    
                    adapter.setEntries(entries);
                    emptyState.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showAddEditDialog(@Nullable TimetableEntry existingEntry) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_timetable, null);
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext()).setView(dialogView).create();

        EditText etSubject = dialogView.findViewById(R.id.etSubject);
        EditText etTime = dialogView.findViewById(R.id.etTime);
        EditText etClassroom = dialogView.findViewById(R.id.etClassroom);
        RadioGroup rgType = dialogView.findViewById(R.id.rgType);
        MaterialButton btnSave = dialogView.findViewById(R.id.btnSave);

        if (existingEntry != null) {
            etSubject.setText(existingEntry.getSubject());
            etTime.setText(existingEntry.getTime());
            etClassroom.setText(existingEntry.getClassroom());
            if ("Switched".equals(existingEntry.getType())) rgType.check(R.id.rbSwitched);
            else if ("Free".equals(existingEntry.getType())) rgType.check(R.id.rbFree);
        }

        btnSave.setOnClickListener(v -> {
            String subject = etSubject.getText().toString();
            String time = etTime.getText().toString();
            String classroom = etClassroom.getText().toString();
            int selectedId = rgType.getCheckedRadioButtonId();
            String type = "Regular";
            if (selectedId == R.id.rbSwitched) type = "Switched";
            else if (selectedId == R.id.rbFree) type = "Free";

            if (subject.isEmpty() || time.isEmpty()) {
                Toast.makeText(getContext(), "Subject and Time are required", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> entryMap = new HashMap<>();
            entryMap.put("subject", subject);
            entryMap.put("time", time);
            entryMap.put("classroom", classroom);
            entryMap.put("type", type);
            entryMap.put("day", days[tabDays.getSelectedTabPosition()]);

            firestore.collection("timetable")
                    .add(entryMap)
                    .addOnSuccessListener(documentReference -> {
                        loadEntries(days[tabDays.getSelectedTabPosition()]);
                        dialog.dismiss();
                    })
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to save: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        dialog.show();
    }

    @Override
    public void onEntryClick(TimetableEntry entry) {
        if ("Teacher".equals(prefManager.getUserRole())) {
            showAddEditDialog(entry);
        }
    }

    @Override
    public void onEntryLongClick(TimetableEntry entry) {
        if ("Teacher".equals(prefManager.getUserRole())) {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Delete Entry")
                    .setMessage("Are you sure you want to delete this lecture?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        Toast.makeText(getContext(), "Delete not implemented for Cloud yet", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }
    }
}

package com.acadhub.app.fragments;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.NotificationCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.adapters.AssignmentAdapter;
import com.acadhub.app.db.AppDatabase;
import com.acadhub.app.models.Assignment;
import com.acadhub.app.utils.PreferenceManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.SetOptions;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssignmentsFragment extends Fragment implements SensorEventListener, AssignmentAdapter.OnAssignmentInteractionListener {

    private RecyclerView recyclerView;
    private AssignmentAdapter adapter;
    private List<Assignment> assignmentList;
    private ProgressBar progressBar;
    private FloatingActionButton fabAdd;
    private FirebaseFirestore firestore;
    private PreferenceManager prefManager;
    private ListenerRegistration firestoreListener, submissionListener;

    private Uri selectedPdfUri;
    private TextView tvPdfNamePlaceholder;
    private Assignment pendingUploadAssignment;

    private final ActivityResultLauncher<Intent> pdfPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    selectedPdfUri = result.getData().getData();
                    if (tvPdfNamePlaceholder != null) {
                        tvPdfNamePlaceholder.setText("PDF Selected: " + selectedPdfUri.getLastPathSegment());
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> workPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && pendingUploadAssignment != null) {
                    Uri workUri = result.getData().getData();
                    uploadWork(pendingUploadAssignment, workUri);
                }
            }
    );

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private static final float SHAKE_THRESHOLD = 12.0f;
    private long lastUpdate = 0;
    private float last_x, last_y, last_z;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_assignments, container, false);

        firestore = FirebaseFirestore.getInstance();
        prefManager = new PreferenceManager(requireContext());
        
        recyclerView = view.findViewById(R.id.recyclerView);
        progressBar = view.findViewById(R.id.progressBar);
        fabAdd = view.findViewById(R.id.fabAddAssignment);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        assignmentList = new ArrayList<>();
        adapter = new AssignmentAdapter(assignmentList);
        adapter.setOnAssignmentInteractionListener(this);
        recyclerView.setAdapter(adapter);

        if ("Student".equals(prefManager.getUserRole())) {
            fabAdd.setVisibility(View.GONE);
        } else {
            fabAdd.setVisibility(View.VISIBLE);
            fabAdd.setOnClickListener(v -> showAddAssignmentDialog());
            setupSwipeGestures();
        }

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        startSyncingAssignments();

        return view;
    }

    private void startSyncingAssignments() {
        progressBar.setVisibility(View.VISIBLE);
        firestoreListener = firestore.collection("assignments")
                .orderBy("timestamp")
                .addSnapshotListener((value, error) -> {
                    progressBar.setVisibility(View.GONE);
                    if (error != null) return;
                    if (value != null) {
                        for (DocumentChange dc : value.getDocumentChanges()) {
                            String docId = dc.getDocument().getId();
                            Assignment assignment = dc.getDocument().toObject(Assignment.class);
                            assignment.setDocId(docId);

                            switch (dc.getType()) {
                                case ADDED:
                                    assignmentList.add(assignment);
                                    break;
                                case MODIFIED:
                                    for (int i = 0; i < assignmentList.size(); i++) {
                                        if (assignmentList.get(i).getDocId().equals(docId)) {
                                            assignmentList.set(i, assignment);
                                            break;
                                        }
                                    }
                                    break;
                                case REMOVED:
                                    assignmentList.removeIf(a -> a.getDocId().equals(docId));
                                    break;
                            }
                        }
                        if ("Student".equals(prefManager.getUserRole())) {
                            syncStudentSubmissions();
                        } else {
                            adapter.notifyDataSetChanged();
                        }
                    }
                });
    }

    private void syncStudentSubmissions() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        if (submissionListener != null) submissionListener.remove();

        submissionListener = firestore.collection("submissions")
                .whereEqualTo("studentId", uid)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;

                    for (DocumentChange dc : value.getDocumentChanges()) {
                        String assignmentId = dc.getDocument().getString("assignmentId");
                        String status = dc.getDocument().getString("status");
                        Long progress = dc.getDocument().getLong("progress");

                        for (int i = 0; i < assignmentList.size(); i++) {
                            Assignment a = assignmentList.get(i);
                            if (a.getDocId() != null && a.getDocId().equals(assignmentId)) {
                                if (status != null) a.setSubmissionStatus(status);
                                if (progress != null) a.setProgress(progress.intValue());
                                break;
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    private void showAddAssignmentDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_assignment, null);
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext()).setView(dialogView).create();

        TextInputEditText etTitle = dialogView.findViewById(R.id.etTitle);
        TextInputEditText etDescription = dialogView.findViewById(R.id.etDescription);
        TextInputEditText etDeadline = dialogView.findViewById(R.id.etDeadline);
        MaterialButton btnUploadPdf = dialogView.findViewById(R.id.btnUploadPdf);
        tvPdfNamePlaceholder = dialogView.findViewById(R.id.tvPdfName);
        MaterialButton btnSave = dialogView.findViewById(R.id.btnSave);

        selectedPdfUri = null;

        etDeadline.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            new DatePickerDialog(getContext(), (view, year, month, dayOfMonth) -> {
                etDeadline.setText(dayOfMonth + "/" + (month + 1) + "/" + year);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnUploadPdf.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("application/pdf");
            pdfPickerLauncher.launch(intent);
        });

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString();
            String desc = etDescription.getText().toString();
            String deadline = etDeadline.getText().toString();
            String pdfUri = (selectedPdfUri != null) ? selectedPdfUri.toString() : "";

            if (title.isEmpty()) { etTitle.setError("Required"); return; }

            saveAssignmentToFirestore(title, desc, deadline, pdfUri);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void saveAssignmentToFirestore(String title, String desc, String deadline, String pdfUri) {
        String teacherId = FirebaseAuth.getInstance().getUid();
        Map<String, Object> assignment = new HashMap<>();
        assignment.put("teacherId", teacherId);
        assignment.put("title", title);
        assignment.put("body", desc);
        assignment.put("deadline", deadline);
        assignment.put("pdfUri", pdfUri);
        assignment.put("submissionStatus", "pending");
        assignment.put("progress", 0);
        assignment.put("reminderSent", false);
        assignment.put("timestamp", System.currentTimeMillis());

        firestore.collection("assignments").add(assignment);
    }

    @Override
    public void onUploadWorkRequested(Assignment assignment) {
        pendingUploadAssignment = assignment;
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("application/pdf");
        workPickerLauncher.launch(intent);
    }

    private void uploadWork(Assignment assignment, Uri workUri) {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        Map<String, Object> data = new HashMap<>();
        data.put("status", "submitted");
        data.put("studentId", uid);
        data.put("assignmentId", assignment.getDocId());
        data.put("assignmentTitle", assignment.getTitle());
        data.put("fileUrl", workUri.toString());
        data.put("submissionDate", com.google.firebase.Timestamp.now());

        firestore.collection("submissions")
                .document(uid + "_" + assignment.getDocId())
                .set(data, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Work uploaded and submitted!", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (firestoreListener != null) firestoreListener.remove();
        if (submissionListener != null) submissionListener.remove();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (accelerometer != null) sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    public void onPause() {
        super.onPause();
        if (sensorManager != null) sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0], y = event.values[1], z = event.values[2];
            long curTime = System.currentTimeMillis();
            if ((curTime - lastUpdate) > 100) {
                lastUpdate = curTime;
                float speed = Math.abs(x + y + z - last_x - last_y - last_z) / 100 * 10000;
                if (speed > SHAKE_THRESHOLD) adapter.notifyDataSetChanged();
                last_x = x; last_y = y; last_z = z;
            }
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private void setupSwipeGestures() {
        ItemTouchHelper.SimpleCallback cb = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder t) { return false; }
            @Override public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) { adapter.notifyDataSetChanged(); }
        };
        new ItemTouchHelper(cb).attachToRecyclerView(recyclerView);
    }
}
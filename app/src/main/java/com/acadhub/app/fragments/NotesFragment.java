package com.acadhub.app.fragments;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.adapters.NotesAdapter;
import com.acadhub.app.db.AppDatabase;
import com.acadhub.app.models.Note;
import com.acadhub.app.utils.PreferenceManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotesFragment extends Fragment implements NotesAdapter.OnNoteLongClickListener {

    private EditText etNote, etSearch;
    private MaterialButton btnSave, btnScan;
    private RecyclerView rvNotes;
    private TextView tvEmptyState;
    private ImageView ivPreview;
    private MaterialCardView cardPreview;
    private NotesAdapter adapter;
    private List<Note> noteList = new ArrayList<>();
    private FirebaseFirestore firestore;
    private PreferenceManager prefManager;
    private Bitmap capturedBitmap;

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    capturedBitmap = (Bitmap) result.getData().getExtras().get("data");
                    ivPreview.setImageBitmap(capturedBitmap);
                    cardPreview.setVisibility(View.VISIBLE);
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notes, container, false);

        firestore = FirebaseFirestore.getInstance();
        prefManager = new PreferenceManager(requireContext());

        etNote = view.findViewById(R.id.etNote);
        etSearch = view.findViewById(R.id.etSearch);
        btnSave = view.findViewById(R.id.btnSave);
        btnScan = view.findViewById(R.id.btnScan);
        rvNotes = view.findViewById(R.id.rvNotes);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        ivPreview = view.findViewById(R.id.ivPreview);
        cardPreview = view.findViewById(R.id.cardPreview);

        setupRecyclerView();

        if ("Student".equals(prefManager.getUserRole())) {
            view.findViewById(R.id.tilSearch).setVisibility(View.VISIBLE);
            etNote.setVisibility(View.GONE);
            btnSave.setVisibility(View.GONE);
            btnScan.setVisibility(View.GONE);
            view.findViewById(R.id.tilNote).setVisibility(View.GONE);
            view.findViewById(R.id.llActions).setVisibility(View.GONE);

            etSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    adapter.filter(s.toString());
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        } else {
            btnScan.setOnClickListener(v -> {
                Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                cameraLauncher.launch(takePictureIntent);
            });

            btnSave.setOnClickListener(v -> {
                String content = etNote.getText().toString().trim();
                if (!TextUtils.isEmpty(content) || capturedBitmap != null) {
                    saveNoteToFirestore(content, capturedBitmap != null ? "image_attached" : null);
                    resetInput();
                } else {
                    Toast.makeText(getContext(), "Please enter a note title", Toast.LENGTH_SHORT).show();
                }
            });
            setupSwipeToDelete();
        }

        loadNotesFromFirestore();

        return view;
    }

    private void setupRecyclerView() {
        adapter = new NotesAdapter(noteList, this);
        rvNotes.setAdapter(adapter);
    }

    private void setupSwipeToDelete() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Note deletedNote = adapter.getNoteAt(position);
                
                noteList.remove(position);
                adapter.notifyItemRemoved(position);

                Snackbar.make(rvNotes, "Note deleted", Snackbar.LENGTH_LONG)
                        .setAction("Undo", v -> {
                            noteList.add(position, deletedNote);
                            adapter.notifyItemInserted(position);
                        })
                        .addCallback(new Snackbar.Callback() {
                            @Override
                            public void onDismissed(Snackbar transientBottomBar, int event) {
                                if (event != DISMISS_EVENT_ACTION) {
                                    // Permanent delete from Firestore would happen here if we used IDs
                                }
                            }
                        }).show();
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                new ColorDrawable(Color.RED).draw(c); // Simplified red reveal
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        }).attachToRecyclerView(rvNotes);
    }

    private void saveNoteToFirestore(String content, String mediaInfo) {
        Map<String, Object> note = new HashMap<>();
        note.put("content", content);
        note.put("pdfUri", mediaInfo);
        note.put("timestamp", System.currentTimeMillis());

        firestore.collection("notes")
                .add(note)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(getContext(), "Note Shared with Class", Toast.LENGTH_SHORT).show();
                    loadNotesFromFirestore();
                });
    }

    private void resetInput() {
        etNote.setText("");
        capturedBitmap = null;
        cardPreview.setVisibility(View.GONE);
    }

    private void loadNotesFromFirestore() {
        firestore.collection("notes")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    noteList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String content = document.getString("content");
                        String pdfUri = document.getString("pdfUri");
                        noteList.add(new Note(content, pdfUri));
                    }
                    adapter.setNotes(noteList);
                    tvEmptyState.setVisibility(noteList.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    @Override
    public void onNoteLongClick(Note note) {}
}

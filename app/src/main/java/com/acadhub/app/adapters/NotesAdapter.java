package com.acadhub.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.fragments.PdfViewerFragment;
import com.acadhub.app.models.Note;
import java.util.ArrayList;
import java.util.List;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {

    private List<Note> notes;
    private List<Note> notesFull;
    private OnNoteLongClickListener longClickListener;

    public interface OnNoteLongClickListener {
        void onNoteLongClick(Note note);
    }

    public NotesAdapter(List<Note> notes, OnNoteLongClickListener longClickListener) {
        this.notes = notes;
        this.notesFull = new ArrayList<>(notes);
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notes.get(position);
        
        if (note.getContent() != null && !note.getContent().isEmpty()) {
            holder.tvNoteContent.setVisibility(View.VISIBLE);
            holder.tvNoteContent.setText(note.getContent());
        } else {
            holder.tvNoteContent.setVisibility(View.GONE);
        }

        if (note.getPdfUri() != null && !note.getPdfUri().isEmpty()) {
            holder.llPdfIndicator.setVisibility(View.VISIBLE);
            holder.llPdfIndicator.setOnClickListener(v -> {
                if (v.getContext() instanceof AppCompatActivity) {
                    AppCompatActivity activity = (AppCompatActivity) v.getContext();
                    activity.getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, PdfViewerFragment.newInstance(note.getPdfUri()))
                            .addToBackStack(null)
                            .commit();
                }
            });
        } else {
            holder.llPdfIndicator.setVisibility(View.GONE);
        }

        holder.itemView.setOnLongClickListener(v -> {
            longClickListener.onNoteLongClick(note);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    public void setNotes(List<Note> notes) {
        this.notes = notes;
        this.notesFull = new ArrayList<>(notes);
        notifyDataSetChanged();
    }

    public void filter(String text) {
        notes = new ArrayList<>();
        if (text.isEmpty()) {
            notes.addAll(notesFull);
        } else {
            text = text.toLowerCase();
            for (Note item : notesFull) {
                if (item.getContent().toLowerCase().contains(text)) {
                    notes.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    public Note getNoteAt(int position) {
        return notes.get(position);
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvNoteContent;
        LinearLayout llPdfIndicator;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNoteContent = itemView.findViewById(R.id.tvNoteContent);
            llPdfIndicator = itemView.findViewById(R.id.llPdfIndicator);
        }
    }
}

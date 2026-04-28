package com.acadhub.app.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.acadhub.app.R;

import java.util.ArrayList;
import java.util.HashMap;

public class ProblemListAdapter extends RecyclerView.Adapter<ProblemListAdapter.ProblemViewHolder> {

    private ArrayList<HashMap<String, Object>> problemList;
    private OnProblemUpdateListener listener;

    public interface OnProblemUpdateListener {
        void onProblemUpdated(int position, boolean solved);
    }

    public ProblemListAdapter(ArrayList<HashMap<String, Object>> problemList, OnProblemUpdateListener listener) {
        this.problemList = problemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProblemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_today_problem, parent, false);
        return new ProblemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProblemViewHolder holder, int position) {
        HashMap<String, Object> problem = problemList.get(position);
        String name = (String) problem.get("name");
        boolean isSolved = (boolean) problem.get("solved");

        holder.tvProblemName.setText(name);
        
        // Prevent recursive listener trigger when setting state
        holder.cbSolved.setOnCheckedChangeListener(null);
        holder.cbSolved.setChecked(isSolved);
        updateStrikethrough(holder.tvProblemName, isSolved);

        holder.cbSolved.setOnCheckedChangeListener((buttonView, isChecked) -> {
            problem.put("solved", isChecked);
            updateStrikethrough(holder.tvProblemName, isChecked);
            if (listener != null) {
                listener.onProblemUpdated(position, isChecked);
            }
        });
    }

    private void updateStrikethrough(TextView textView, boolean isSolved) {
        if (isSolved) {
            textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            textView.setPaintFlags(textView.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }
    }

    @Override
    public int getItemCount() {
        return problemList.size();
    }

    public static class ProblemViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbSolved;
        TextView tvProblemName;

        public ProblemViewHolder(@NonNull View itemView) {
            super(itemView);
            cbSolved = itemView.findViewById(R.id.cbSolved);
            tvProblemName = itemView.findViewById(R.id.tvProblemName);
        }
    }
}
package com.acadhub.app.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.acadhub.app.R;
import com.acadhub.app.adapters.ProblemListAdapter;
import com.acadhub.app.views.GitHubGridView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.SetOptions;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StreaksFragment extends Fragment implements ProblemListAdapter.OnProblemUpdateListener {

    private static final String TAG = "StreaksFragment";
    private TextInputEditText etGithubUrl, etLeetcodeUrl, etProblemName;
    private TextView tvGithubStreak;
    private GitHubGridView githubGridView;
    private MaterialButton btnSaveProfile, btnAddProblem;
    private RecyclerView rvTodayProblems;
    private RequestQueue requestQueue;
    private ProblemListAdapter problemAdapter;
    private ArrayList<HashMap<String, Object>> problemList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_streaks, container, false);

        requestQueue = Volley.newRequestQueue(requireContext());

        etGithubUrl = view.findViewById(R.id.etGithubUrl);
        etLeetcodeUrl = view.findViewById(R.id.etLeetcodeUrl);
        tvGithubStreak = view.findViewById(R.id.tvGithubStreak);
        githubGridView = view.findViewById(R.id.githubGridView);
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile);

        etProblemName = view.findViewById(R.id.etProblemName);
        btnAddProblem = view.findViewById(R.id.btnAddProblem);
        rvTodayProblems = view.findViewById(R.id.rvTodayProblems);

        rvTodayProblems.setLayoutManager(new LinearLayoutManager(getContext()));
        problemAdapter = new ProblemListAdapter(problemList, this);
        rvTodayProblems.setAdapter(problemAdapter);

        checkAndResetDailyProblems();
        loadProfileData();

        btnSaveProfile.setOnClickListener(v -> saveProfileData());
        btnAddProblem.setOnClickListener(v -> addProblem());

        return view;
    }

    private void checkAndResetDailyProblems() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        SharedPreferences prefs = requireActivity().getSharedPreferences("AcadHubPrefs", Context.MODE_PRIVATE);
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String lastDate = prefs.getString("lastProblemDate", "");

        if (!today.equals(lastDate)) {
            FirebaseFirestore.getInstance().collection("profiles").document(user.getUid())
                    .update("todayProblems", FieldValue.delete())
                    .addOnSuccessListener(aVoid -> {
                        prefs.edit().putString("lastProblemDate", today).apply();
                        problemList.clear();
                        problemAdapter.notifyDataSetChanged();
                    });
        }
    }

    private void loadProfileData() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore.getInstance().collection("profiles").document(user.getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String github = documentSnapshot.getString("githubUrl");
                        String leetcode = documentSnapshot.getString("leetcodeUrl");

                        if (github != null) {
                            etGithubUrl.setText(github);
                            fetchGithubStreak(github);
                        }
                        if (leetcode != null) etLeetcodeUrl.setText(leetcode);

                        List<HashMap<String, Object>> savedProblems = (List<HashMap<String, Object>>) documentSnapshot.get("todayProblems");
                        if (savedProblems != null) {
                            problemList.clear();
                            problemList.addAll(savedProblems);
                            problemAdapter.notifyDataSetChanged();
                        }
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to load profile", Toast.LENGTH_SHORT).show());
    }

    private void saveProfileData() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(getContext(), "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String github = etGithubUrl.getText().toString().trim();
        String leetcode = etLeetcodeUrl.getText().toString().trim();

        Log.d(TAG, "Save profile clicked. GitHub: " + github + ", LeetCode: " + leetcode);

        Map<String, Object> profile = new HashMap<>();
        profile.put("githubUrl", github);
        profile.put("leetcodeUrl", leetcode);

        FirebaseFirestore.getInstance().collection("profiles").document(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .set(profile, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Profile saved!", Toast.LENGTH_SHORT).show();
                    fetchGithubStreak(github);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error saving profile", e);
                    Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void addProblem() {
        String name = etProblemName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            Toast.makeText(getContext(), "Enter a problem name", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(getContext(), "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, Object> problemMap = new HashMap<>();
        problemMap.put("name", name);
        problemMap.put("solved", false);

        problemList.add(problemMap);
        problemAdapter.notifyDataSetChanged();
        etProblemName.setText("");

        FirebaseFirestore.getInstance().collection("profiles").document(user.getUid())
                .update("todayProblems", FieldValue.arrayUnion(problemMap))
                .addOnFailureListener(e -> Log.e(TAG, "Error adding problem", e));
    }

    @Override
    public void onProblemUpdated(int position, boolean solved) {
        updateProblemsInFirestore();
    }

    private void updateProblemsInFirestore() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        FirebaseFirestore.getInstance().collection("profiles").document(user.getUid())
                .update("todayProblems", problemList);
    }

    private void fetchGithubStreak(String url) {
        if (TextUtils.isEmpty(url)) return;
        String username = "";
        if (url.contains("github.com/")) {
            String[] parts = url.split("github.com/");
            if (parts.length > 1) username = parts[1].split("/")[0];
        }
        if (username.isEmpty()) return;
        String apiUrl = "https://github-contributions-api.jogruber.de/v4/" + username;
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, apiUrl, null,
                response -> {
                    try {
                        JSONArray contributions = response.getJSONArray("contributions");
                        int streak = calculateStreak(contributions);
                        tvGithubStreak.setText("🔥 " + streak + " day streak");
                        githubGridView.setContributions(contributions);
                    } catch (JSONException e) { e.printStackTrace(); }
                },
                error -> Toast.makeText(getContext(), "Error fetching GitHub data", Toast.LENGTH_SHORT).show());
        requestQueue.add(request);
    }

    private int calculateStreak(JSONArray contributions) throws JSONException {
        int streak = 0;
        for (int i = contributions.length() - 1; i >= 0; i--) {
            JSONObject day = contributions.getJSONObject(i);
            if (day.getInt("count") > 0) streak++;
            else if (streak > 0 || i < contributions.length() - 1) break;
        }
        return streak;
    }
}
package com.acadhub.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import com.acadhub.app.R;
import com.acadhub.app.utils.PreferenceManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class SettingsFragment extends Fragment {

    private EditText etName;
    private TextView tvEmail, tvRole;
    private SwitchMaterial switchTheme;
    private MaterialButton btnUpdate;
    private PreferenceManager prefManager;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        prefManager = new PreferenceManager(requireContext());
        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        etName = view.findViewById(R.id.etSettingsName);
        tvEmail = view.findViewById(R.id.tvSettingsEmail);
        tvRole = view.findViewById(R.id.tvSettingsRole);
        switchTheme = view.findViewById(R.id.switchSettingsTheme);
        btnUpdate = view.findViewById(R.id.btnUpdateProfile);

        loadUserData();

        switchTheme.setChecked(prefManager.getThemeMode() == 1);
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                prefManager.setThemeMode(1);
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                prefManager.setThemeMode(0);
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        btnUpdate.setOnClickListener(v -> updateProfile());

        return view;
    }

    private void loadUserData() {
        if (currentUser != null) {
            tvEmail.setText(currentUser.getEmail());
            tvRole.setText("Role: " + prefManager.getUserRole());

            db.collection("users").document(currentUser.getUid()).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            etName.setText(documentSnapshot.getString("name"));
                        }
                    });
        }
    }

    private void updateProfile() {
        String newName = etName.getText().toString().trim();
        if (newName.isEmpty()) {
            etName.setError("Name cannot be empty");
            return;
        }

        if (currentUser != null) {
            btnUpdate.setEnabled(false);
            Map<String, Object> update = new HashMap<>();
            update.put("name", newName);

            db.collection("users").document(currentUser.getUid())
                    .update(update)
                    .addOnSuccessListener(aVoid -> {
                        btnUpdate.setEnabled(true);
                        Toast.makeText(getContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        btnUpdate.setEnabled(true);
                        Toast.makeText(getContext(), "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }
}

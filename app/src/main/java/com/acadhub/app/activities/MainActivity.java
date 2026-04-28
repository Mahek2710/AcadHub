package com.acadhub.app.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.acadhub.app.R;
import com.acadhub.app.fragments.AssignmentsFragment;
import com.acadhub.app.fragments.DashboardFragment;
import com.acadhub.app.fragments.NotesFragment;
import com.acadhub.app.fragments.SettingsFragment;
import com.acadhub.app.fragments.TimetableFragment;
import com.acadhub.app.fragments.UrgentAssignmentsFragment;
import com.acadhub.app.fragments.AttendanceFragment;
import com.acadhub.app.fragments.MarkAttendanceFragment;
import com.acadhub.app.fragments.StreaksFragment;
import com.acadhub.app.fragments.ProgressFragment;
import com.acadhub.app.utils.PreferenceManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    private PreferenceManager prefManager;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        prefManager = new PreferenceManager(this);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        
        // Update Bottom Nav based on role
        MenuItem urgentItem = bottomNavigationView.getMenu().findItem(R.id.nav_urgent);
        MenuItem extraItem = bottomNavigationView.getMenu().findItem(R.id.nav_extra);
        
        if ("Teacher".equals(prefManager.getUserRole())) {
            urgentItem.setTitle("Submissions");
            urgentItem.setIcon(android.R.drawable.ic_dialog_info);
            
            extraItem.setTitle("Progress");
            extraItem.setIcon(android.R.drawable.ic_menu_sort_by_size);
        } else {
            urgentItem.setTitle("Urgent");
            urgentItem.setIcon(android.R.drawable.ic_dialog_alert);
            
            extraItem.setTitle("Streaks");
            extraItem.setIcon(android.R.drawable.ic_menu_my_calendar);
        }

        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new DashboardFragment());
                return true;
            } else if (id == R.id.nav_urgent) {
                loadFragment(new UrgentAssignmentsFragment());
                return true;
            } else if (id == R.id.nav_attendance) {
                if ("Teacher".equals(prefManager.getUserRole())) {
                    loadFragment(new MarkAttendanceFragment());
                } else {
                    loadFragment(new AttendanceFragment());
                }
                return true;
            } else if (id == R.id.nav_extra) {
                if ("Teacher".equals(prefManager.getUserRole())) {
                    loadFragment(new ProgressFragment());
                } else {
                    loadFragment(new StreaksFragment());
                }
                return true;
            }
            return false;
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            var systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            return insets;
        });

        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        }

        checkAndRequestPermissions();
    }

    private void checkAndRequestPermissions() {
        String[] permissions;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions = new String[]{
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.POST_NOTIFICATIONS,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.CAMERA
            };
        } else {
            permissions = new String[]{
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.CAMERA
            };
        }

        boolean allGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }

        if (!allGranted) {
            ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
        }
    }

    public void loadFragment(Fragment fragment) {
        String tag = fragment.getClass().getSimpleName();
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment, tag)
                .addToBackStack(tag.equals("DashboardFragment") ? null : "DashboardFragment")
                .commit();
        
        if (getSupportActionBar() != null) {
            if (fragment instanceof DashboardFragment) {
                getSupportActionBar().setTitle(R.string.app_name);
            } else if (fragment instanceof UrgentAssignmentsFragment && "Teacher".equals(prefManager.getUserRole())) {
                getSupportActionBar().setTitle("Submissions");
            } else {
                String title = tag.replace("Fragment", "");
                getSupportActionBar().setTitle(title);
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
            // Wait for backstack to update then set selection
            getSupportFragmentManager().executePendingTransactions();
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (currentFragment instanceof DashboardFragment) {
                bottomNavigationView.setSelectedItemId(R.id.nav_home);
            }
        } else {
            super.onBackPressed();
        }
    }
}
package com.anu.fitlifeapp;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DashboardActivity extends AppCompatActivity {

    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        username = getIntent().getStringExtra("username");

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnNavigationItemSelectedListener(navListener);

        // As soon as the activity is created, we want to show the home fragment
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }
    }

    private final BottomNavigationView.OnNavigationItemSelectedListener navListener = new BottomNavigationView.OnNavigationItemSelectedListener() {
        @Override
        public boolean onNavigationItemSelected(@NonNull MenuItem item) {
            Fragment selectedFragment = null;

            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.nav_routines) {
                selectedFragment = new RoutinesFragment();
            } else if (itemId == R.id.nav_exercises) {
                selectedFragment = new ExercisesFragment();
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new equipmentFragment(); // Corrected typo
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
            }

            return true;
        }
    };

    private void loadFragment(Fragment fragment) {
        // To pass the username to the HomeFragment
        if (fragment instanceof HomeFragment) {
            Bundle bundle = new Bundle();
            bundle.putString("username", username);
            fragment.setArguments(bundle);
        }

        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container,
                fragment).commit();
    }
}
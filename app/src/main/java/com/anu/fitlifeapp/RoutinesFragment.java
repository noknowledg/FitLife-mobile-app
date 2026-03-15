package com.anu.fitlifeapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class RoutinesFragment extends Fragment {

    private RecyclerView routinesRecyclerView;
    private RoutineAdapter routineAdapter;
    private List<Routine> routineList;
    private TextView emptyView;
    private FitLifeDbHelper dbHelper;

    public RoutinesFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_routines, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new FitLifeDbHelper(getContext());
        routinesRecyclerView = view.findViewById(R.id.routines_recycler_view);
        emptyView = view.findViewById(R.id.empty_routines_view);

        // Set up the RecyclerView
        routinesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        routineList = new ArrayList<>();
        routineAdapter = new RoutineAdapter(getContext(), routineList);
        routinesRecyclerView.setAdapter(routineAdapter);

        // Set up the FAB
        FloatingActionButton fab = view.findViewById(R.id.fab_add_routine);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CreateRoutineActivity.class);
            startActivity(intent);
        });
    }

    private void loadUserRoutines() {
        // Get the current user's ID
        SharedPreferences sharedPref = getActivity().getSharedPreferences("FitLifeAppPrefs", Context.MODE_PRIVATE);
        long userId = sharedPref.getLong("user_id", -1);

        if (userId == -1) {
            emptyView.setVisibility(View.VISIBLE);
            routinesRecyclerView.setVisibility(View.GONE);
            emptyView.setText("Please log in to see your routines.");
            return;
        }

        //  Clear the list and query the database for all of the user's routines
        routineList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] projection = {
                FitLifeContract.RoutineEntry._ID,
                FitLifeContract.RoutineEntry.COLUMN_NAME_ROUTINE_NAME,
                FitLifeContract.RoutineEntry.COLUMN_NAME_DAY,
                FitLifeContract.RoutineEntry.COLUMN_NAME_DESCRIPTION,
                FitLifeContract.RoutineEntry.COLUMN_NAME_IMAGE
        };

        String selection = FitLifeContract.RoutineEntry.COLUMN_NAME_USER_ID + " = ? AND " +
                           FitLifeContract.RoutineEntry.COLUMN_NAME_IS_DELETED + " = 0";

        String[] selectionArgs = { String.valueOf(userId) };

        Cursor cursor = db.query(
                FitLifeContract.RoutineEntry.TABLE_NAME,
                projection,
                selection,
                selectionArgs,
                null, null, "day ASC"); // Order by day for a weekly overview

        //  Loop through the results and add them to the list
        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry._ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry.COLUMN_NAME_ROUTINE_NAME));
            String day = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry.COLUMN_NAME_DAY));
            String description = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry.COLUMN_NAME_DESCRIPTION));
            String imageUri = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry.COLUMN_NAME_IMAGE));
            routineList.add(new Routine(id, name, day, description, imageUri));
        }
        cursor.close();

        if (routineList.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            routinesRecyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            routinesRecyclerView.setVisibility(View.VISIBLE);
            routineAdapter.notifyDataSetChanged(); // Refresh the list
        }
    }

    // This is a lifecycle method that gets called every time the fragment becomes visible to the user.
    @Override
    public void onResume() {
        super.onResume();
        if(dbHelper != null) {
            loadUserRoutines();
        }
    }
}
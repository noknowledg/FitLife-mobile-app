package com.anu.fitlifeapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class ExercisesFragment extends Fragment implements SensorEventListener {

    private RecyclerView exercisesRecyclerView;
    private ExerciseAdapter exerciseAdapter;
    private List<Exercise> exerciseList;
    private TextView emptyView;
    private FitLifeDbHelper dbHelper;
    private FloatingActionButton fabAddExercise;

    // Variables for Shake-to-Restore
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private float acceleration;
    private float currentAcceleration;
    private float lastAcceleration;

    public ExercisesFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_exercises, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new FitLifeDbHelper(getContext());
        exercisesRecyclerView = view.findViewById(R.id.exercises_recycler_view);
        emptyView = view.findViewById(R.id.empty_exercises_view);
        fabAddExercise = view.findViewById(R.id.fab_add_exercise);

        // Setup the RecyclerView and its adapter
        exercisesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        exerciseList = new ArrayList<>();

        // ▼▼▼ FIX 1: Pass the fragment's view to the adapter for the Snackbar ▼▼▼
        exerciseAdapter = new ExerciseAdapter(getContext(), exerciseList, view);
        exercisesRecyclerView.setAdapter(exerciseAdapter);

        // Initialize Shake-to-Restore sensors
        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        acceleration = 10f;
        currentAcceleration = SensorManager.GRAVITY_EARTH;
        lastAcceleration = SensorManager.GRAVITY_EARTH;

        // Setup swipe gestures
        setupItemTouchHelper();

        fabAddExercise.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CreateExerciseActivity.class);
            startActivity(intent);
        });
    }

    private void setupItemTouchHelper() {
        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                if (position == RecyclerView.NO_POSITION) {
                    return; // Avoid errors if item is already removed
                }

                if (direction == ItemTouchHelper.RIGHT) {
                    // Logic to mark as complete
                    exerciseAdapter.markExerciseAsCompleted(position);

                } else if (direction == ItemTouchHelper.LEFT) {
                    // ▼▼▼ FIX 2: The fragment's ONLY job is to tell the adapter to delete. ▼▼▼
                    // The adapter will handle saving the "last deleted" item internally.
                    exerciseAdapter.deleteExercise(position);
                }
            }
        };
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleCallback);
        itemTouchHelper.attachToRecyclerView(exercisesRecyclerView);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (dbHelper != null) {
            loadAllUserExercises();
        }
        // Start listening for sensor data
        if (sensorManager != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // Stop listening to save battery
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            lastAcceleration = currentAcceleration;
            currentAcceleration = (float) Math.sqrt((double) (x * x + y * y + z * z));
            float delta = currentAcceleration - lastAcceleration;
            acceleration = acceleration * 0.9f + delta;

            if (acceleration > 12) { // Shake threshold

                exerciseAdapter.restoreLastDeletedExercise();

            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not needed for this implementation
    }

    private void loadAllUserExercises() {
        SharedPreferences sharedPref = getActivity().getSharedPreferences("FitLifeAppPrefs", Context.MODE_PRIVATE);
        long userId = sharedPref.getLong("user_id", -1);

        if (userId == -1) {
            emptyView.setText("Please log in to see your exercises.");
            emptyView.setVisibility(View.VISIBLE);
            exercisesRecyclerView.setVisibility(View.GONE);
            return;
        }

        exerciseList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        final String MY_EXERCISES_QUERY = "SELECT e.* FROM " +
                FitLifeContract.ExerciseEntry.TABLE_NAME + " e INNER JOIN " +
                FitLifeContract.RoutineEntry.TABLE_NAME + " r ON e." + FitLifeContract.ExerciseEntry.COLUMN_NAME_ROUTINE_ID + " = r." + FitLifeContract.RoutineEntry._ID +
                " WHERE r." + FitLifeContract.RoutineEntry.COLUMN_NAME_USER_ID + " = ? AND e." + FitLifeContract.ExerciseEntry.COLUMN_NAME_IS_DELETED + " = 0";

        Cursor cursor = db.rawQuery(MY_EXERCISES_QUERY, new String[]{String.valueOf(userId)});

        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry._ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_NAME));
            String sets = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_SETS));
            String reps = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_REPS));
            String instructions = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_INSTRUCTIONS));
            long routineId = cursor.getLong(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_ROUTINE_ID));
            int isCompletedInt = cursor.getInt(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_IS_COMPLETED));
            boolean isCompleted = isCompletedInt == 1;

            exerciseList.add(new Exercise(id, name, sets, reps, instructions, routineId, isCompleted));
        }
        cursor.close();

        if (exerciseList.isEmpty()) {
            emptyView.setText("No exercises found. Add some to your routines!");
            emptyView.setVisibility(View.VISIBLE);
            exercisesRecyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            exercisesRecyclerView.setVisibility(View.VISIBLE);
            exerciseAdapter.notifyDataSetChanged();
        }
    }
}

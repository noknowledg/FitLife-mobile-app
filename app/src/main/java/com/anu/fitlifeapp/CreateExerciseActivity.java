package com.anu.fitlifeapp;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class CreateExerciseActivity extends AppCompatActivity {

    private FitLifeDbHelper dbHelper;
    private long exerciseId = -1; // -1 indicates Create Mode, a positive value indicates Edit Mode
//    private TextView titleTextView;

    private Spinner routineSpinner;
    private TextInputEditText exerciseNameEditText;
    private TextInputEditText setsEditText;
    private TextInputEditText repsEditText;
    private TextInputEditText instructionsEditText;
    private Button saveExerciseButton;

    // This list will hold Routine objects to map spinner position back to a routine ID
    private List<Routine> userRoutines;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_exercise);

        dbHelper = new FitLifeDbHelper(this);
        userRoutines = new ArrayList<>();


        routineSpinner = findViewById(R.id.routine_spinner);
        exerciseNameEditText = findViewById(R.id.exercise_name_edit_text);
        setsEditText = findViewById(R.id.sets_edit_text);
        repsEditText = findViewById(R.id.reps_edit_text);
        instructionsEditText = findViewById(R.id.instructions_edit_text);
        saveExerciseButton = findViewById(R.id.save_exercise_button);

        // Load the user's routines from the database into the spinner
        loadUserRoutinesIntoSpinner();

        // Check if we are in Edit Mode
        if (getIntent().hasExtra("EXERCISE_ID")) {
            exerciseId = getIntent().getLongExtra("EXERCISE_ID", -1);
            if (exerciseId != -1) {
                // We are in Edit Mode
//                titleTextView.setText("Edit Exercise");
                saveExerciseButton.setText("Update Exercise");
                loadExerciseData();
            }
        }

        saveExerciseButton.setOnClickListener(v -> saveOrUpdateExercise());
    }

    private void loadUserRoutinesIntoSpinner() {
        // This method is correct and does not need changes
        SharedPreferences sharedPref = getSharedPreferences("FitLifeAppPrefs", Context.MODE_PRIVATE);
        long userId = sharedPref.getLong("user_id", -1);
        if (userId == -1) {
            Toast.makeText(this, "Cannot load routines. Please log in again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        userRoutines.clear();
        List<String> routineNames = new ArrayList<>();

        String[] projection = { FitLifeContract.RoutineEntry._ID, FitLifeContract.RoutineEntry.COLUMN_NAME_ROUTINE_NAME, FitLifeContract.RoutineEntry.COLUMN_NAME_DESCRIPTION };
        String selection = FitLifeContract.RoutineEntry.COLUMN_NAME_USER_ID + " = ? AND " + FitLifeContract.RoutineEntry.COLUMN_NAME_IS_DELETED + " = 0";
        String[] selectionArgs = { String.valueOf(userId) };

        Cursor cursor = db.query(FitLifeContract.RoutineEntry.TABLE_NAME, projection, selection, selectionArgs, null, null, null);

        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry._ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry.COLUMN_NAME_ROUTINE_NAME));
            String description = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry.COLUMN_NAME_DESCRIPTION));

            userRoutines.add(new Routine(id, name, "", description, ""));
            routineNames.add(name);
        }
        cursor.close();

        if (userRoutines.isEmpty()) {
            Toast.makeText(this, "You must create a routine first before adding exercises!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, routineNames);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        routineSpinner.setAdapter(spinnerAdapter);
    }

    private void loadExerciseData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = {
                FitLifeContract.ExerciseEntry.COLUMN_NAME_NAME,
                FitLifeContract.ExerciseEntry.COLUMN_NAME_SETS,
                FitLifeContract.ExerciseEntry.COLUMN_NAME_REPS,
                FitLifeContract.ExerciseEntry.COLUMN_NAME_INSTRUCTIONS,
                FitLifeContract.ExerciseEntry.COLUMN_NAME_ROUTINE_ID
        };
        String selection = FitLifeContract.ExerciseEntry._ID + " = ?";
        String[] selectionArgs = { String.valueOf(exerciseId) };

        Cursor cursor = db.query(FitLifeContract.ExerciseEntry.TABLE_NAME, projection, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_NAME));
            String sets = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_SETS));
            String reps = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_REPS));
            String instructions = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_INSTRUCTIONS));
            long routineId = cursor.getLong(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_ROUTINE_ID));

            // Set the fetched data into the input fields
            exerciseNameEditText.setText(name);
            setsEditText.setText(sets);
            repsEditText.setText(reps);
            instructionsEditText.setText(instructions);

            // Set the spinner to the correct routine
            for (int i = 0; i < userRoutines.size(); i++) {
                if (userRoutines.get(i).getId() == routineId) {
                    routineSpinner.setSelection(i);
                    break;
                }
            }
        }
        cursor.close();
    }

    private void saveOrUpdateExercise() {
        String name = exerciseNameEditText.getText().toString().trim();
        String sets = setsEditText.getText().toString().trim();
        String reps = repsEditText.getText().toString().trim();
        String instructions = instructionsEditText.getText().toString().trim();

        if (name.isEmpty() || sets.isEmpty() || reps.isEmpty()) {
            Toast.makeText(this, "Please fill out Name, Sets, and Reps.", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedPosition = routineSpinner.getSelectedItemPosition();
        if (selectedPosition < 0 || selectedPosition >= userRoutines.size()) {
            Toast.makeText(this, "Please select a valid routine.", Toast.LENGTH_SHORT).show();
            return;
        }
        Routine selectedRoutine = userRoutines.get(selectedPosition);
        long routineId = selectedRoutine.getId();

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(FitLifeContract.ExerciseEntry.COLUMN_NAME_NAME, name);
        values.put(FitLifeContract.ExerciseEntry.COLUMN_NAME_SETS, sets);
        values.put(FitLifeContract.ExerciseEntry.COLUMN_NAME_REPS, reps);
        values.put(FitLifeContract.ExerciseEntry.COLUMN_NAME_INSTRUCTIONS, instructions);
        values.put(FitLifeContract.ExerciseEntry.COLUMN_NAME_ROUTINE_ID, routineId);

        if (exerciseId == -1) { // This is Create Mode
            values.put(FitLifeContract.ExerciseEntry.COLUMN_NAME_IS_DELETED, 0);
            values.put(FitLifeContract.ExerciseEntry.COLUMN_NAME_IS_COMPLETED, 0);

            long newRowId = db.insert(FitLifeContract.ExerciseEntry.TABLE_NAME, null, values);
            if (newRowId != -1) {
                Toast.makeText(this, "Exercise added to '" + selectedRoutine.getName() + "'!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error adding exercise.", Toast.LENGTH_SHORT).show();
            }
        } else { // This is Edit Mode
            String selection = FitLifeContract.ExerciseEntry._ID + " = ?";
            String[] selectionArgs = { String.valueOf(exerciseId) };
            int count = db.update(FitLifeContract.ExerciseEntry.TABLE_NAME, values, selection, selectionArgs);

            if (count > 0) {
                Toast.makeText(this, "Exercise updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error updating exercise.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}

package com.anu.fitlifeapp;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Arrays;

public class CreateRoutineActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    private FitLifeDbHelper dbHelper;
    private TextInputEditText routineNameEditText;
    private Spinner daySpinner;
    private TextInputEditText descriptionEditText;
    private ImageView routineImagePreview;
    private Button saveRoutineButton;

    private Uri imageUri;
    private long routineId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_routine);

        dbHelper = new FitLifeDbHelper(this);

        routineNameEditText = findViewById(R.id.routine_name_edit_text);
        daySpinner = findViewById(R.id.day_spinner);
        descriptionEditText = findViewById(R.id.description_edit_text);
        routineImagePreview = findViewById(R.id.routine_image_preview);
        saveRoutineButton = findViewById(R.id.save_routine_button);

        setupSpinner();

        findViewById(R.id.upload_image_button).setOnClickListener(v -> openFileChooser());
        saveRoutineButton.setOnClickListener(v -> saveOrUpdateRoutine());

        if (getIntent().hasExtra("ROUTINE_ID")) {
            routineId = getIntent().getLongExtra("ROUTINE_ID", -1);
            if (routineId != -1) {
                setTitle("Edit Routine");
                saveRoutineButton.setText("Update Routine");
                loadRoutineData();
            }
        }
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.days_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        daySpinner.setAdapter(adapter);
    }

    private void loadRoutineData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = { FitLifeContract.RoutineEntry.COLUMN_NAME_ROUTINE_NAME, FitLifeContract.RoutineEntry.COLUMN_NAME_DAY, FitLifeContract.RoutineEntry.COLUMN_NAME_DESCRIPTION, FitLifeContract.RoutineEntry.COLUMN_NAME_IMAGE };
        String selection = FitLifeContract.RoutineEntry._ID + " = ?";
        String[] selectionArgs = { String.valueOf(routineId) };

        Cursor cursor = db.query(FitLifeContract.RoutineEntry.TABLE_NAME, projection, selection, selectionArgs, null, null, null);

        if (cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry.COLUMN_NAME_ROUTINE_NAME));
            String day = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry.COLUMN_NAME_DAY));
            String description = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry.COLUMN_NAME_DESCRIPTION));
            String imagePath = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry.COLUMN_NAME_IMAGE));

            routineNameEditText.setText(name);
            descriptionEditText.setText(description);

            String[] daysArray = getResources().getStringArray(R.array.days_array);
            int spinnerPosition = Arrays.asList(daysArray).indexOf(day);
            if(spinnerPosition >= 0) {
              daySpinner.setSelection(spinnerPosition);
            }

            if (imagePath != null && !imagePath.isEmpty()) {
                imageUri = Uri.parse(imagePath);
                Glide.with(this).load(imageUri).into(routineImagePreview);
                routineImagePreview.setVisibility(View.VISIBLE);
            }
        }
        cursor.close();
    }

    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();

            // *** THE CRUCIAL FIX: Take permanent permission for this URI ***
            final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
            getContentResolver().takePersistableUriPermission(imageUri, takeFlags);
            
            Glide.with(this).load(imageUri).into(routineImagePreview);
            routineImagePreview.setVisibility(View.VISIBLE);
        }
    }

    private void saveOrUpdateRoutine() {
        String routineName = routineNameEditText.getText().toString().trim();
        String day = daySpinner.getSelectedItem().toString();
        String description = descriptionEditText.getText().toString().trim();
        String imagePath = (imageUri != null) ? imageUri.toString() : "";

        if (routineName.isEmpty()) {
            Toast.makeText(this, "Please enter a routine name", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(FitLifeContract.RoutineEntry.COLUMN_NAME_ROUTINE_NAME, routineName);
        values.put(FitLifeContract.RoutineEntry.COLUMN_NAME_DAY, day);
        values.put(FitLifeContract.RoutineEntry.COLUMN_NAME_DESCRIPTION, description);
        values.put(FitLifeContract.RoutineEntry.COLUMN_NAME_IMAGE, imagePath);

        if (routineId == -1) { // Create Mode
            SharedPreferences sharedPref = getSharedPreferences("FitLifeAppPrefs", Context.MODE_PRIVATE);
            long userId = sharedPref.getLong("user_id", -1);
            if (userId == -1) {
                Toast.makeText(this, "Error: Not logged in!", Toast.LENGTH_SHORT).show();
                return;
            }
            values.put(FitLifeContract.RoutineEntry.COLUMN_NAME_USER_ID, userId);
            values.put(FitLifeContract.RoutineEntry.COLUMN_NAME_IS_DELETED, 0);

            long newRowId = db.insert(FitLifeContract.RoutineEntry.TABLE_NAME, null, values);
            if (newRowId != -1) {
                Toast.makeText(this, "Routine saved successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error saving routine", Toast.LENGTH_SHORT).show();
            }
        } else { // Edit Mode
            String selection = FitLifeContract.RoutineEntry._ID + " = ?";
            String[] selectionArgs = { String.valueOf(routineId) };
            int count = db.update(FitLifeContract.RoutineEntry.TABLE_NAME, values, selection, selectionArgs);

            if (count > 0) {
                Toast.makeText(this, "Routine updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error updating routine", Toast.LENGTH_SHORT).show();
            }
        }
    }
}

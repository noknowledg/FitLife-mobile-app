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
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;

public class AddEquipmentActivity extends AppCompatActivity {

    private FitLifeDbHelper dbHelper;
    private Spinner exerciseSpinner;
    private TextInputEditText equipmentNameEditText, priceEditText, locationEditText;
//    private SwitchMaterial purchasedSwitch;
    private Button saveEquipmentButton;

    private List<Exercise> userExercises;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_equipment);

        dbHelper = new FitLifeDbHelper(this);
        userExercises = new ArrayList<>();

        exerciseSpinner = findViewById(R.id.exercise_spinner);
        equipmentNameEditText = findViewById(R.id.equipment_name_edit_text);
        priceEditText = findViewById(R.id.price_edit_text);
        locationEditText = findViewById(R.id.location_edit_text);
//        purchasedSwitch = findViewById(R.id.purchased_switch);
        saveEquipmentButton = findViewById(R.id.save_equipment_button);

        loadUserExercisesIntoSpinner();

        saveEquipmentButton.setOnClickListener(v -> saveEquipment());
    }

    private void loadUserExercisesIntoSpinner() {
        SharedPreferences sharedPref = getSharedPreferences("FitLifeAppPrefs", Context.MODE_PRIVATE);
        long userId = sharedPref.getLong("user_id", -1);
        if (userId == -1) {
            finish();
            return;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        userExercises.clear();
        List<String> exerciseNames = new ArrayList<>();

        final String MY_EXERCISES_QUERY = "SELECT e.* FROM " +
                FitLifeContract.ExerciseEntry.TABLE_NAME + " e INNER JOIN " +
                FitLifeContract.RoutineEntry.TABLE_NAME + " r ON e." + FitLifeContract.ExerciseEntry.COLUMN_NAME_ROUTINE_ID + " = r." + FitLifeContract.RoutineEntry._ID +
                " WHERE r." + FitLifeContract.RoutineEntry.COLUMN_NAME_USER_ID + " = ? AND e." + FitLifeContract.ExerciseEntry.COLUMN_NAME_IS_DELETED + " = 0";

        Cursor cursor = db.rawQuery(MY_EXERCISES_QUERY, new String[]{String.valueOf(userId)});

        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry._ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_NAME));
            userExercises.add(new Exercise(id, name, "", "", "", 0, false));
            exerciseNames.add(name);
        }
        cursor.close();

        if (userExercises.isEmpty()) {
            Toast.makeText(this, "You must create an exercise first!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, exerciseNames);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        exerciseSpinner.setAdapter(spinnerAdapter);
    }

    private void saveEquipment() {
        String equipmentName = equipmentNameEditText.getText().toString().trim();
        String price = priceEditText.getText().toString().trim();
        String location = locationEditText.getText().toString().trim();
//        boolean isPurchased = purchasedSwitch.isChecked();

        if (equipmentName.isEmpty()) {
            Toast.makeText(this, "Please enter an equipment name.", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedPosition = exerciseSpinner.getSelectedItemPosition();
        if (selectedPosition < 0 || selectedPosition >= userExercises.size()) {
            Toast.makeText(this, "Please select an exercise.", Toast.LENGTH_SHORT).show();
            return;
        }

        long exerciseId = userExercises.get(selectedPosition).getId();

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(FitLifeContract.EquipmentEntry.COLUMN_NAME_EQUIPMENT_NAME, equipmentName);
        values.put(FitLifeContract.EquipmentEntry.COLUMN_NAME_PRICE, price);
        values.put(FitLifeContract.EquipmentEntry.COLUMN_NAME_LOCATION, location);
//        values.put(FitLifeContract.EquipmentEntry.COLUMN_NAME_IS_PURCHASED, isPurchased ? 1 : 0);
        values.put(FitLifeContract.EquipmentEntry.COLUMN_NAME_EXERCISE_ID, exerciseId);
        values.put(FitLifeContract.EquipmentEntry.COLUMN_NAME_IS_DELETED, 0);

        long newRowId = db.insert(FitLifeContract.EquipmentEntry.TABLE_NAME, null, values);

        if (newRowId != -1) {
            Toast.makeText(this, "Equipment saved!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error saving equipment.", Toast.LENGTH_SHORT).show();
        }
    }
}

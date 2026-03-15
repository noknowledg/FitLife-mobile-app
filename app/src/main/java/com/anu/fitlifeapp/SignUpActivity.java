package com.anu.fitlifeapp;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class SignUpActivity extends AppCompatActivity {

    private static final String TAG = "SignUpActivity";

    private FitLifeDbHelper dbHelper;

    private TextInputEditText fullNameEditText;
    private TextInputEditText emailEditText;
    private TextInputEditText phoneEditText;
    private TextInputEditText passwordEditText;
    private TextInputEditText confirmPasswordEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        Log.d(TAG, "onCreate: Activity started.");

        dbHelper = new FitLifeDbHelper(this);

        fullNameEditText = findViewById(R.id.full_name_edit_text);
        emailEditText = findViewById(R.id.email_edit_text);
        phoneEditText = findViewById(R.id.phone_edit_text);
        passwordEditText = findViewById(R.id.password_edit_text);
        confirmPasswordEditText = findViewById(R.id.confirm_password_edit_text);

        Button signUpButton = findViewById(R.id.sign_up_button);

        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "onClick: Sign Up button clicked.");
                if (validateInput()) {
                    Log.d(TAG, "onClick: Validation successful. Calling addUser().");
                    addUser();
                } else {
                    Log.d(TAG, "onClick: Validation failed.");
                }
            }
        });
    }

    private boolean validateInput() {
        String fullName = fullNameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
            Log.w(TAG, "validateInput: A field was empty.");
            return false;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            Log.w(TAG, "validateInput: Passwords do not match.");
            return false;
        }

        return true;
    }

    private void addUser() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(FitLifeContract.UserEntry.COLUMN_NAME_FULL_NAME, fullNameEditText.getText().toString().trim());
        values.put(FitLifeContract.UserEntry.COLUMN_NAME_EMAIL, emailEditText.getText().toString().trim());
        values.put(FitLifeContract.UserEntry.COLUMN_NAME_PHONE, phoneEditText.getText().toString().trim());
        values.put(FitLifeContract.UserEntry.COLUMN_NAME_PASSWORD, passwordEditText.getText().toString().trim());

        Log.d(TAG, "addUser: Attempting to insert user into database.");
        long newRowId = db.insert(FitLifeContract.UserEntry.TABLE_NAME, null, values);

        if (newRowId != -1) {
            Toast.makeText(this, "Sign up successful!", Toast.LENGTH_SHORT).show();
            Log.i(TAG, "addUser: User inserted successfully with row ID: " + newRowId);
            startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Error with sign up", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "addUser: Error inserting user into database. The email might already exist.");
        }
    }
}
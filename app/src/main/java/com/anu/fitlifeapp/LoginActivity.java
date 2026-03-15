package com.anu.fitlifeapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private FitLifeDbHelper dbHelper;

    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new FitLifeDbHelper(this);

        emailEditText = findViewById(R.id.email_edit_text);
        passwordEditText = findViewById(R.id.password_edit_text);

        Button loginButton = findViewById(R.id.login_button);
        TextView signUpTextView = findViewById(R.id.sign_up_textview);
        TextView forgotPasswordTextView = findViewById(R.id.forgot_password_textview);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateInput()) {
                    loginUser();
                }
            }
        });

        signUpTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
                finish();
            }
        });

        forgotPasswordTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // TODO: Add forgot password logic here
            }
        });
    }

    private boolean validateInput() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void loginUser() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String[] projection = {
                FitLifeContract.UserEntry._ID, // <-- Get the user's ID
                FitLifeContract.UserEntry.COLUMN_NAME_PASSWORD,
                FitLifeContract.UserEntry.COLUMN_NAME_FULL_NAME
        };

        String selection = FitLifeContract.UserEntry.COLUMN_NAME_EMAIL + " = ?";
        String[] selectionArgs = {emailEditText.getText().toString().trim()};

        Cursor cursor = db.query(
                FitLifeContract.UserEntry.TABLE_NAME,
                projection,
                selection,
                selectionArgs,
                null,
                null,
                null
        );

        if (cursor.moveToFirst()) {
            String storedPassword = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.UserEntry.COLUMN_NAME_PASSWORD));
            if (passwordEditText.getText().toString().trim().equals(storedPassword)) {
                
                // Get user details from the cursor
                long userId = cursor.getLong(cursor.getColumnIndexOrThrow(FitLifeContract.UserEntry._ID));
                String username = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.UserEntry.COLUMN_NAME_FULL_NAME));

                // Save the user ID to SharedPreferences
                SharedPreferences sharedPref = getSharedPreferences("FitLifeAppPrefs", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPref.edit();
                editor.putLong("user_id", userId);
                editor.apply();
                System.out.println("User ID: " + userId);


                // Create the intent for the dashboard
                Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                intent.putExtra("username", username);

                Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
        }
        cursor.close();
    }
}
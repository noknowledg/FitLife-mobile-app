package com.anu.fitlifeapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.text.Spannable;

import android.text.style.StyleSpan;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.HashSet;
import java.util.Set;

public class HomeFragment extends Fragment implements View.OnClickListener {

    private FitLifeDbHelper dbHelper;

    // Views for the interactive "Weekly Overview" display card
    private MaterialCardView selectedDayCard;
    private ImageView selectedDayImage;
    private TextView tvSelectedDayName, tvSelectedDayDesc;

    private TextView tvSelectedDayExercises;
    private TextView tvSelectedDayEquipment; // <<< --- 1. ADD THIS


    // Day selection tabs
    private TextView dayMon, dayTue, dayWed, dayThu, dayFri, daySat, daySun;
    private TextView currentlySelectedDayView;
    private TextView completedExercisesCountTextView; // The new TextView for the count

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true); // IMPORTANT: This tells the fragment that it has a menu to show.
    }
@Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.content_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new FitLifeDbHelper(getContext());
//        Toolbar toolbar = view.findViewById(R.id.toolbar);
//        ((AppCompatActivity) requireActivity()).setSupportActionBar(toolbar);

        initializeViews(view);
        setupClickListeners(view);
        fetchAndDisplayCompletedExerciseCount(); // Call the new method
        // Auto-select today's tab to make the dashboard feel alive
        selectToday();
    }
    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.profile, menu);
    }

    // ▼▼▼ NEW METHOD TO HANDLE MENU ITEM CLICKS ▼▼▼
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_profile) {
            showProfileDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    private void showProfileDialog() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("FitLifeAppPrefs", Context.MODE_PRIVATE);
        long userId = prefs.getLong("user_id", -1);

        if (userId == -1) return; // Should not happen if user is on this screen

        // Fetch user details from DB
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = { FitLifeContract.UserEntry.COLUMN_NAME_FULL_NAME, FitLifeContract.UserEntry.COLUMN_NAME_EMAIL,                 FitLifeContract.UserEntry.COLUMN_NAME_PHONE };
        String selection = FitLifeContract.UserEntry._ID + " = ?";
        String[] selectionArgs = { String.valueOf(userId) };
        Cursor cursor = db.query(FitLifeContract.UserEntry.TABLE_NAME, projection, selection, selectionArgs, null, null, null);

        String name = "User";
        String email = "No email found";
        String phone = "No phone number";

        if (cursor.moveToFirst()) {
            name = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.UserEntry.COLUMN_NAME_FULL_NAME));
            email = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.UserEntry.COLUMN_NAME_EMAIL));
            phone = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.UserEntry.COLUMN_NAME_PHONE));
        }
        cursor.close();
        String message = "Name: " + name + "\n" +
                "Email: " + email + "\n" +
                "Phone: " + phone;

        new AlertDialog.Builder(requireContext())
                .setTitle("User Profile")
                .setMessage("Name: " + name + "\nEmail: " + email)
                .setPositiveButton("Close", null) // Just dismisses the dialog
                .setNegativeButtonIcon(ContextCompat.getDrawable(requireContext(), R.drawable.ic_logout))
                .setNegativeButton("Logout", (dialog, which) -> {
                    // Logout logic
                    logoutUser();
                })
                .show();
    }

    // ▼▼▼ NEW METHOD FOR LOGOUT LOGIC ▼▼▼
    private void logoutUser() {
        // Clear SharedPreferences
        SharedPreferences prefs = requireActivity().getSharedPreferences("FitLifeAppPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove("user_id");
        editor.apply();
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clear the back stack
        startActivity(intent);
        requireActivity().finish(); // Finish the current activity
    }


    private void initializeViews(View view) {
        // Welcome message
        TextView welcomeMessage = view.findViewById(R.id.welcome_message);
        String username = "User";
        if (getArguments() != null) {
            username = getArguments().getString("username", "User");
        }
        welcomeMessage.setText("Hi " + username + "! 👋");

        // Profile image
        ImageView profileImage = view.findViewById(R.id.profile_image);
        profileImage.setOnClickListener(v -> showProfileDialog());

        // Weekly Overview card
        selectedDayCard = view.findViewById(R.id.selected_day_card);
        selectedDayImage = view.findViewById(R.id.selected_day_image);
        tvSelectedDayName = view.findViewById(R.id.selected_day_name);
        tvSelectedDayDesc = view.findViewById(R.id.selected_day_desc);
        tvSelectedDayExercises = view.findViewById(R.id.selected_day_exercises);
        tvSelectedDayEquipment = view.findViewById(R.id.selected_day_equipment);

        // Completed exercises TextView
        completedExercisesCountTextView = view.findViewById(R.id.completed_exercises_count);

        // Day selection tabs
        dayMon = view.findViewById(R.id.day_mon);
        dayTue = view.findViewById(R.id.day_tue);
        dayWed = view.findViewById(R.id.day_wed);
        dayThu = view.findViewById(R.id.day_thu);
        dayFri = view.findViewById(R.id.day_fri);
        daySat = view.findViewById(R.id.day_sat);
        daySun = view.findViewById(R.id.day_sun);
    }


    private void setupClickListeners(View view) {
        dayMon.setOnClickListener(this);
        dayTue.setOnClickListener(this);
        dayWed.setOnClickListener(this);
        dayThu.setOnClickListener(this);
        dayFri.setOnClickListener(this);
        daySat.setOnClickListener(this);
        daySun.setOnClickListener(this);

        view.findViewById(R.id.my_routines_card).setOnClickListener(v ->
            getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new RoutinesFragment())
                .addToBackStack(null).commit());

        view.findViewById(R.id.create_routine_card).setOnClickListener(v ->
            startActivity(new Intent(getActivity(), CreateRoutineActivity.class)));
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.day_mon) {
            showWorkoutForSelectedDay("Monday", (TextView) v);
        } else if (id == R.id.day_tue) {
            showWorkoutForSelectedDay("Tuesday", (TextView) v);
        } else if (id == R.id.day_wed) {
            showWorkoutForSelectedDay("Wednesday", (TextView) v);
        } else if (id == R.id.day_thu) {
            showWorkoutForSelectedDay("Thursday", (TextView) v);
        } else if (id == R.id.day_fri) {
            showWorkoutForSelectedDay("Friday", (TextView) v);
        } else if (id == R.id.day_sat) {
            showWorkoutForSelectedDay("Saturday", (TextView) v);
        } else if (id == R.id.day_sun) {
            showWorkoutForSelectedDay("Sunday", (TextView) v);
        }
    }

    private void selectToday() {
        Calendar calendar = Calendar.getInstance();
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);

        switch (dayOfWeek) {
            case Calendar.MONDAY:
                dayMon.performClick();
                break;
            case Calendar.TUESDAY:
                dayTue.performClick();
                break;
            case Calendar.WEDNESDAY:
                dayWed.performClick();
                break;
            case Calendar.THURSDAY:
                dayThu.performClick();
                break;
            case Calendar.FRIDAY:
                dayFri.performClick();
                break;
            case Calendar.SATURDAY:
                daySat.performClick();
                break;
            case Calendar.SUNDAY:
                daySun.performClick();
                break;
            default: // Default to Monday if something goes wrong
                dayMon.performClick();
                break;
        }
    }
    private void fetchAndDisplayCompletedExerciseCount() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("FitLifeAppPrefs", Context.MODE_PRIVATE);
        long userId = prefs.getLong("user_id", -1);
        if (userId == -1) {
            completedExercisesCountTextView.setVisibility(View.GONE);
            return;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        // Query to count all exercises marked as 'is_completed = 1' for the current user.
        final String COUNT_QUERY = "SELECT COUNT(*) FROM " +
                FitLifeContract.ExerciseEntry.TABLE_NAME + " ex " +
                "INNER JOIN " + FitLifeContract.RoutineEntry.TABLE_NAME + " r ON ex." + FitLifeContract.ExerciseEntry.COLUMN_NAME_ROUTINE_ID + " = r." + FitLifeContract.RoutineEntry._ID + " " +
                "WHERE r." + FitLifeContract.RoutineEntry.COLUMN_NAME_USER_ID + " = ? AND ex." + FitLifeContract.ExerciseEntry.COLUMN_NAME_IS_COMPLETED + " = 1";

        Cursor cursor = db.rawQuery(COUNT_QUERY, new String[]{String.valueOf(userId)});
        int completedCount = 0;
        if (cursor.moveToFirst()) {
            completedCount = cursor.getInt(0);
        }
        cursor.close();
        if (completedCount > 0) {
            completedExercisesCountTextView.setText(completedCount + " Exercises Completed !");
            completedExercisesCountTextView.setVisibility(View.VISIBLE);
        } else {
            completedExercisesCountTextView.setText("No exercises completed yet. Let's start!");
            completedExercisesCountTextView.setVisibility(View.VISIBLE);
        }
    }

    private void showWorkoutForSelectedDay(String day, TextView dayView) {
        updateSelectedDayView(dayView);
        Routine routine = getRoutineForDay(day);

        selectedDayCard.setVisibility(View.VISIBLE);

        if (routine != null) {
            tvSelectedDayName.setText(routine.getName());
            tvSelectedDayDesc.setText(routine.getDescription());

            if (routine.getImageUri() != null && !routine.getImageUri().isEmpty()) {
                selectedDayImage.setVisibility(View.VISIBLE);
                Glide.with(this).load(Uri.parse(routine.getImageUri())).into(selectedDayImage);
            } else {
                selectedDayImage.setVisibility(View.GONE);
            }
            displayExercisesForRoutine(routine.getId());
            displayEquipmentForRoutine(routine.getId());
        } else {
            tvSelectedDayName.setText("Rest Day");
            tvSelectedDayDesc.setText("No workout scheduled for " + day + ".");
            selectedDayImage.setVisibility(View.GONE);
            tvSelectedDayExercises.setVisibility(View.GONE);
            tvSelectedDayEquipment.setVisibility(View.GONE); // ✅ important

        }
    }

    private void updateSelectedDayView(TextView newSelectedDay) {
        // Reset the previously selected day to its default style
        if (currentlySelectedDayView != null) {
            currentlySelectedDayView.setTextColor(ContextCompat.getColor(getContext(), R.color.app_secondary_text));
            currentlySelectedDayView.setTypeface(Typeface.DEFAULT_BOLD);
        }
        // Highlight the newly selected day
        newSelectedDay.setTextColor(ContextCompat.getColor(getContext(), R.color.app_gradient_start));
        newSelectedDay.setTypeface(Typeface.DEFAULT_BOLD);
        currentlySelectedDayView = newSelectedDay;
    }

    private Routine getRoutineForDay(String day) {
        SharedPreferences prefs = requireActivity().getSharedPreferences("FitLifeAppPrefs", Context.MODE_PRIVATE);
        long userId = prefs.getLong("user_id", -1);
        if (userId == -1) return null;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = {FitLifeContract.RoutineEntry._ID, FitLifeContract.RoutineEntry.COLUMN_NAME_ROUTINE_NAME, FitLifeContract.RoutineEntry.COLUMN_NAME_DESCRIPTION, FitLifeContract.RoutineEntry.COLUMN_NAME_IMAGE };
        String selection = FitLifeContract.RoutineEntry.COLUMN_NAME_USER_ID + " = ? AND " + FitLifeContract.RoutineEntry.COLUMN_NAME_DAY + " = ? AND " + FitLifeContract.RoutineEntry.COLUMN_NAME_IS_DELETED + " = 0";
        String[] selectionArgs = { String.valueOf(userId), day };

        Cursor cursor = db.query(FitLifeContract.RoutineEntry.TABLE_NAME, projection, selection, selectionArgs, null, null, null);

        Routine routine = null;
        if (cursor.moveToFirst()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry._ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry.COLUMN_NAME_ROUTINE_NAME));
            String desc = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry.COLUMN_NAME_DESCRIPTION));
            String image = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.RoutineEntry.COLUMN_NAME_IMAGE));
            routine = new Routine(id, name, day, desc, image);
        }
        cursor.close();
        return routine;
    }


    private void displayExercisesForRoutine(long routineId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = {
                FitLifeContract.ExerciseEntry.COLUMN_NAME_NAME,
                FitLifeContract.ExerciseEntry.COLUMN_NAME_SETS,
                FitLifeContract.ExerciseEntry.COLUMN_NAME_REPS,
                FitLifeContract.ExerciseEntry.COLUMN_NAME_INSTRUCTIONS
        };
        String selection = FitLifeContract.ExerciseEntry.COLUMN_NAME_ROUTINE_ID + " = ? AND " + FitLifeContract.ExerciseEntry.COLUMN_NAME_IS_DELETED + " = 0";
        String[] selectionArgs = {String.valueOf(routineId)};

        Cursor cursor = db.query(FitLifeContract.ExerciseEntry.TABLE_NAME, projection, selection, selectionArgs, null, null, null);

        SpannableStringBuilder exercisesTextBuilder = new SpannableStringBuilder();
        int exerciseCount = 1;
        while (cursor.moveToNext()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_NAME));
            String sets = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_SETS));
            String reps = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_REPS));
            String instructions = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.ExerciseEntry.COLUMN_NAME_INSTRUCTIONS));
            String exerciseHeader = exerciseCount + ". " + name + " (" + sets + " sets of " + reps + " reps)\n";
            int start = exercisesTextBuilder.length();
            exercisesTextBuilder.append(exerciseHeader);
            exercisesTextBuilder.setSpan(new StyleSpan(Typeface.BOLD), start, exercisesTextBuilder.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (instructions != null && !instructions.isEmpty()) {
                exercisesTextBuilder.append("   - ").append(instructions).append("\n");
            }

            exercisesTextBuilder.append("\n");
            exerciseCount++;
        }
        cursor.close();

        if (exercisesTextBuilder.length() > 0) {


            tvSelectedDayExercises.setText(exercisesTextBuilder);
            tvSelectedDayExercises.setVisibility(View.VISIBLE);
        } else {
            tvSelectedDayExercises.setText("No exercises have been added to this routine yet.");
            tvSelectedDayExercises.setVisibility(View.VISIBLE);
        }
    }
    private void displayEquipmentForRoutine(long routineId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Set<String> equipmentNames = new HashSet<>();

        // This query joins equipment exercises , routines to get all equipment for a given routine.
        final String EQUIPMENT_QUERY = "SELECT DISTINCT eq." + FitLifeContract.EquipmentEntry.COLUMN_NAME_EQUIPMENT_NAME +
                " FROM " + FitLifeContract.EquipmentEntry.TABLE_NAME + " eq" +
                " INNER JOIN " + FitLifeContract.ExerciseEntry.TABLE_NAME + " ex ON eq." + FitLifeContract.EquipmentEntry.COLUMN_NAME_EXERCISE_ID + " = ex." + FitLifeContract.ExerciseEntry._ID +
                " WHERE ex." + FitLifeContract.ExerciseEntry.COLUMN_NAME_ROUTINE_ID + " = ?";

        Cursor cursor = db.rawQuery(EQUIPMENT_QUERY, new String[]{String.valueOf(routineId)});

        while (cursor.moveToNext()) {
            equipmentNames.add(cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.EquipmentEntry.COLUMN_NAME_EQUIPMENT_NAME)));
        }
        cursor.close();

        if (!equipmentNames.isEmpty()) {
            String equipmentText = "Equipment: " + String.join(", ", equipmentNames);
            tvSelectedDayEquipment.setText(equipmentText);
            tvSelectedDayEquipment.setVisibility(View.VISIBLE);
        } else {
            tvSelectedDayEquipment.setVisibility(View.GONE);
        }

    }
    }
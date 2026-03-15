package com.anu.fitlifeapp;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class ExerciseAdapter extends RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder> {

    private final Context context;
    private final List<Exercise> exerciseList;
    private final FitLifeDbHelper dbHelper;
    private final View fragmentView;
    private Exercise lastDeletedItem = null;
    private int lastDeletedItemPosition = -1;


    public ExerciseAdapter(Context context, List<Exercise> exerciseList, View fragmentView) {
        this.context = context;
        this.exerciseList = exerciseList;
        this.dbHelper = new FitLifeDbHelper(context);
        this.fragmentView = fragmentView;
    }

    @NonNull
    @Override
    public ExerciseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_exercise, parent, false);
        return new ExerciseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExerciseViewHolder holder, int position) {
        Exercise exercise = exerciseList.get(position);

        holder.exerciseName.setText(exercise.getName());
        String details = exercise.getSets() + " sets of " + exercise.getReps() + " reps";
        holder.exerciseDetails.setText(details);
        holder.exerciseInstructions.setText(exercise.getInstructions());


        if (exercise.isCompleted()) {
            holder.itemView.setAlpha(0.7f);

            holder.completedTickImage.setVisibility(View.VISIBLE);
            holder.unmarkCheckbox.setVisibility(View.VISIBLE);
            holder.unmarkCheckbox.setChecked(true);
            holder.expandIndicator.setVisibility(View.GONE);

            holder.header.setClickable(false);
            holder.expandableLayout.setVisibility(View.GONE);
        } else {
            holder.itemView.setAlpha(1.0f);

            holder.completedTickImage.setVisibility(View.GONE);
            holder.unmarkCheckbox.setVisibility(View.GONE);
            holder.unmarkCheckbox.setChecked(false);
            holder.expandIndicator.setVisibility(View.VISIBLE);
            holder.header.setClickable(true);

            boolean isExpanded = exercise.isExpanded();
            holder.expandableLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
            holder.expandIndicator.setText(isExpanded ? "[-]" : "[+]");
        }

        // -CLICK LISTENERS
        holder.unmarkCheckbox.setOnClickListener(v -> {
            markExerciseAsNotCompleted(holder.getAdapterPosition());
        });

        holder.header.setOnClickListener(v -> {
            if (!exercise.isCompleted()) {
                exercise.setExpanded(!exercise.isExpanded());
                notifyItemChanged(position);
            }
        });

        holder.editButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, CreateExerciseActivity.class);
            intent.putExtra("EXERCISE_ID", exercise.getId());
            context.startActivity(intent);
        });
    }

    public void markExerciseAsCompleted(int position) {
        if (position < 0 || position >= exerciseList.size()) return;
        Exercise exercise = exerciseList.get(position);
        if (exercise.isCompleted()) {
            notifyItemChanged(position);
            return;
        }
        updateExerciseCompletionStatus(exercise, position, true);
    }

    public void markExerciseAsNotCompleted(int position) {
        if (position < 0 || position >= exerciseList.size()) return;
        Exercise exercise = exerciseList.get(position);
        if (!exercise.isCompleted()) {
            return;
        }
        updateExerciseCompletionStatus(exercise, position, false);
    }

    private void updateExerciseCompletionStatus(Exercise exercise, int position, boolean isCompleted) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(FitLifeContract.ExerciseEntry.COLUMN_NAME_IS_COMPLETED, isCompleted ? 1 : 0);

        String selection = FitLifeContract.ExerciseEntry._ID + " = ?";
        String[] selectionArgs = { String.valueOf(exercise.getId()) };

        int count = db.update(FitLifeContract.ExerciseEntry.TABLE_NAME, values, selection, selectionArgs);

        if (count > 0) {
            exercise.setCompleted(isCompleted);
            notifyItemChanged(position);
            String message = isCompleted ? "Exercise completed." : "Exercise reset.";
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Error updating status.", Toast.LENGTH_SHORT).show();
        }
    }

    public void deleteExercise(int position) {
        if (position >= 0 && position < exerciseList.size()) {
            lastDeletedItem = exerciseList.get(position);
            lastDeletedItemPosition = position;
            Exercise exercise = exerciseList.get(position);

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(FitLifeContract.ExerciseEntry.COLUMN_NAME_IS_DELETED, 1); // Soft delete

            String selection = FitLifeContract.ExerciseEntry._ID + " = ?";
            String[] selectionArgs = {String.valueOf(exercise.getId())};

            int count = db.update(FitLifeContract.ExerciseEntry.TABLE_NAME, values, selection, selectionArgs);

            if (count > 0) {
                exerciseList.remove(position);
                notifyItemRemoved(position);
                Snackbar.make(fragmentView, "Exercise Deleted", Snackbar.LENGTH_LONG)
                        .setAction("UNDO", view -> restoreLastDeletedExercise()).show();
            } else {
                Toast.makeText(context, "Error deleting exercise", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void restoreLastDeletedExercise() {
        if (lastDeletedItem != null) {
            Exercise exerciseToRestore = lastDeletedItem;
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(FitLifeContract.ExerciseEntry.COLUMN_NAME_IS_DELETED, 0); // Un-delete

            String selection = FitLifeContract.ExerciseEntry._ID + " = ?";
            String[] selectionArgs = {String.valueOf(exerciseToRestore.getId())};

            int count = db.update(FitLifeContract.ExerciseEntry.TABLE_NAME, values, selection, selectionArgs);

            if (count > 0) {
                exerciseList.add(lastDeletedItemPosition, exerciseToRestore);
                notifyItemInserted(lastDeletedItemPosition);
                Toast.makeText(context, "Exercise Restored!", Toast.LENGTH_SHORT).show();
                lastDeletedItem = null;
            }
        }
    }


    @Override
    public int getItemCount() {
        return exerciseList.size();
    }

    public static class ExerciseViewHolder extends RecyclerView.ViewHolder {
        TextView exerciseName, exerciseDetails, exerciseInstructions, expandIndicator;
        LinearLayout expandableLayout;
        View header;
        MaterialButton editButton;
        ImageView completedTickImage;
        CheckBox unmarkCheckbox;

        public ExerciseViewHolder(@NonNull View itemView) {
            super(itemView);
            exerciseName = itemView.findViewById(R.id.exercise_name_text);
            exerciseDetails = itemView.findViewById(R.id.exercise_details_text);
            exerciseInstructions = itemView.findViewById(R.id.exercise_instructions_text);
            expandableLayout = itemView.findViewById(R.id.expandable_layout_exercise);
            header = itemView.findViewById(R.id.exercise_header);
            expandIndicator = itemView.findViewById(R.id.expand_indicator);
            editButton = itemView.findViewById(R.id.edit_exercise_button);
            completedTickImage = itemView.findViewById(R.id.completed_tick_image);
            unmarkCheckbox = itemView.findViewById(R.id.unmark_checkbox);
        }
    }
}

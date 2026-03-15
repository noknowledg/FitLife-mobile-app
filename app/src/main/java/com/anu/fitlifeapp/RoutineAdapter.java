package com.anu.fitlifeapp;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class RoutineAdapter extends RecyclerView.Adapter<RoutineAdapter.RoutineViewHolder> {

    private final Context context;
    private final List<Routine> routineList;
    private final FitLifeDbHelper dbHelper;

    public RoutineAdapter(Context context, List<Routine> routineList) {
        this.context = context;
        this.routineList = routineList;
        this.dbHelper = new FitLifeDbHelper(context);
    }

    @NonNull
    @Override
    public RoutineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_routine, parent, false);
        return new RoutineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoutineViewHolder holder, int position) {
        Routine routine = routineList.get(position);

        holder.routineName.setText(routine.getName());
        holder.routineDay.setText(routine.getDay());
        holder.routineDescription.setText(routine.getDescription());

        if (routine.getImageUri() != null && !routine.getImageUri().isEmpty()) {
            Glide.with(context).load(Uri.parse(routine.getImageUri())).into(holder.routineImage);
        } else {
            holder.routineImage.setImageResource(R.drawable.gradient_purple_background);
        }

        boolean isExpanded = routine.isExpanded();
        holder.expandableLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);

        holder.routineHeader.setOnClickListener(v -> {
            routine.setExpanded(!isExpanded);
            notifyItemChanged(position);
        });

        //  Logic for Edit and Delete
        holder.deleteButton.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Routine")
                    .setMessage("Are you sure you want to delete this routine?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        deleteRoutine(routine, position);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        holder.editButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, CreateRoutineActivity.class);
            intent.putExtra("ROUTINE_ID", routine.getId()); // Pass the ID to the edit screen
            context.startActivity(intent);
        });
    }

    private void deleteRoutine(Routine routine, int position) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(FitLifeContract.RoutineEntry.COLUMN_NAME_IS_DELETED, 1);

        String selection = FitLifeContract.RoutineEntry._ID + " = ?";
        String[] selectionArgs = { String.valueOf(routine.getId()) };

        int count = db.update(
                FitLifeContract.RoutineEntry.TABLE_NAME,
                values,
                selection,
                selectionArgs);

        if (count > 0) {
            routineList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, routineList.size());
            Toast.makeText(context, "Routine Deleted", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Error Deleting Routine", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public int getItemCount() {
        return routineList.size();
    }

    public static class RoutineViewHolder extends RecyclerView.ViewHolder {
        ImageView routineImage;
        TextView routineName, routineDay, routineDescription;
        LinearLayout expandableLayout;
        View routineHeader;
        MaterialButton editButton, deleteButton; // The new buttons

        public RoutineViewHolder(@NonNull View itemView) {
            super(itemView);
            routineImage = itemView.findViewById(R.id.routine_image);
            routineName = itemView.findViewById(R.id.routine_name);
            routineDay = itemView.findViewById(R.id.routine_day);
            routineDescription = itemView.findViewById(R.id.routine_description);
            expandableLayout = itemView.findViewById(R.id.expandable_layout);
            routineHeader = itemView.findViewById(R.id.routine_header);
            editButton = itemView.findViewById(R.id.edit_button);
            deleteButton = itemView.findViewById(R.id.delete_button);
        }
    }
}
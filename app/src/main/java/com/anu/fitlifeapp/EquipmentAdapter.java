package com.anu.fitlifeapp;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EquipmentAdapter extends RecyclerView.Adapter<EquipmentAdapter.EquipmentViewHolder> {

    private final Context context;
    private final List<Equipment> equipmentList;
    private final FitLifeDbHelper dbHelper;
    private final SelectionListener selectionListener;

    private boolean isSelectionMode = false;
    private final List<Equipment> selectedItems = new ArrayList<>();

    public interface SelectionListener {
        void onSelectionModeChange(boolean isInSelectionMode);
        void onSelectionCountChange(int count);
    }

    public EquipmentAdapter(Context context, List<Equipment> equipmentList, SelectionListener listener) {
        this.context = context;
        this.equipmentList = equipmentList;
        this.dbHelper = new FitLifeDbHelper(context);
        this.selectionListener = listener;
    }

    @NonNull
    @Override
    public EquipmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_equipment, parent, false);
        return new EquipmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EquipmentViewHolder holder, int position) {
        Equipment equipment = equipmentList.get(position);

        holder.name.setText(equipment.getName());
        String price = equipment.getPrice();
        String location = equipment.getLocation();
        String details = "";
        if (price != null && !price.isEmpty()) {
            details += "Price: " + price;
        }
        if (location != null && !location.isEmpty()) {
            if (!details.isEmpty()) details += " | ";
            details += "Location: " + location;
        }
        holder.details.setText(details);

        // --- UI State Management ---
        holder.purchasedSwitch.setVisibility(View.VISIBLE);
        holder.purchasedSwitch.setOnCheckedChangeListener(null);
        holder.purchasedSwitch.setChecked(equipment.isPurchased());

        if (equipment.isPurchased()) {
            holder.shareButton.setVisibility(View.GONE);
        } else {
            holder.shareButton.setVisibility(View.VISIBLE);
        }

        // --- Selection UI ---
        holder.selectionOverlay.setVisibility(equipment.isSelected() ? View.VISIBLE : View.GONE);

        // --- Click Listeners ---
        holder.itemView.setOnLongClickListener(v -> {
            if (!isSelectionMode) {
                enterSelectionMode(position);
                return true;
            }
            return false;
        });

        holder.itemView.setOnClickListener(v -> {
            if (isSelectionMode) {
                toggleSelection(position);
            }
        });


        holder.purchasedSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                updatePurchaseStatus(equipment, isChecked, holder.getAdapterPosition());
            }
        });

        holder.shareButton.setOnClickListener(v -> shareEquipmentDetails(equipment));

        // Listener for the simple delete icon
        holder.deleteIcon.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Equipment")
                    .setMessage("Are you sure you want to permanently delete '" + equipment.getName() + "'?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        deleteEquipmentPermanently(equipment, holder.getAdapterPosition());
                    })
                    .setNegativeButton("Cancel", null)
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .show();
        });
    }

    private void deleteEquipmentPermanently(Equipment equipment, int position) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String selection = FitLifeContract.EquipmentEntry._ID + " = ?";
        String[] selectionArgs = { String.valueOf(equipment.getId()) };

        int deletedRows = db.delete(FitLifeContract.EquipmentEntry.TABLE_NAME, selection, selectionArgs);

        if (deletedRows > 0) {
            equipmentList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, equipmentList.size());
            Toast.makeText(context, "Equipment deleted.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Error deleting equipment.", Toast.LENGTH_SHORT).show();
        }
    }


    private void enterSelectionMode(int position) {
        isSelectionMode = true;
        selectionListener.onSelectionModeChange(true);
        toggleSelection(position);
    }

    public void clearSelection() {
        isSelectionMode = false;
        for (Equipment item : new ArrayList<>(selectedItems)) {
            int itemPos = equipmentList.indexOf(item);
            if (itemPos != -1) {
                item.setSelected(false);
                notifyItemChanged(itemPos);
            }
        }
        selectedItems.clear();
        selectionListener.onSelectionModeChange(false);
        selectionListener.onSelectionCountChange(0);
    }

    private void toggleSelection(int position) {
        Equipment currentItem = equipmentList.get(position);
        currentItem.setSelected(!currentItem.isSelected());
        notifyItemChanged(position);

        if (currentItem.isSelected()) {
            selectedItems.add(currentItem);
        } else {
            selectedItems.remove(currentItem);
        }

        selectionListener.onSelectionCountChange(selectedItems.size());

        if (selectedItems.isEmpty()) {
            clearSelection();
        }
    }

    public void shareSelectedItems() {
        if (selectedItems.isEmpty()) {
            Toast.makeText(context, "No items selected", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder message = new StringBuilder();
        message.append("Hi! Could you please pick up these items for my workout?\n\n");

        Map<Long, List<Equipment>> equipmentByExercise = new HashMap<>();
        for (Equipment item : selectedItems) {
            equipmentByExercise.computeIfAbsent(item.getExerciseId(), k -> new ArrayList<>()).add(item);
        }

        for (Map.Entry<Long, List<Equipment>> entry : equipmentByExercise.entrySet()) {
            long exerciseId = entry.getKey();
            List<Equipment> itemsForThisExercise = entry.getValue();
            String[] details = getExerciseAndRoutineDetails(exerciseId);
            String exerciseName = details[0];
            String routineName = details[1];

//            message.append("").append("Exercise: ").append(exerciseName).append("\n");
//            message.append("Routine: ").append(routineName).append("\n");

            for (Equipment equipment : itemsForThisExercise)
            { message.append("Item: ").append(equipment.getName()).append("\n"); message.append("- ").append(equipment.getName());
                if (equipment.getPrice() != null && !equipment.getPrice().isEmpty()) {
                    message.append("(Price: ").append(equipment.getPrice()).append(")");
                }
                message.append("\n");
                if (equipment.getLocation() != null && !equipment.getLocation().isEmpty()) {
                    message.append("Store/Location: ").append(equipment.getLocation()).append("\n");
                }
            }
            message.append("\n");


        }

        Intent smsIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"));
        smsIntent.putExtra("sms_body", message.toString());
        context.startActivity(smsIntent);

        clearSelection();
    }

    private void shareEquipmentDetails(Equipment equipment) {
        String[] details = getExerciseAndRoutineDetails(equipment.getExerciseId());
        String exerciseName = details[0];
        String routineName = details[1];

        StringBuilder message = new StringBuilder();
        message.append("Hi! Could you please pick this up for my workout?\n\n");
        message.append("Item: ").append(equipment.getName()).append("\n");
        if (equipment.getPrice() != null && !equipment.getPrice().isEmpty()) {
            message.append("Price: ").append(equipment.getPrice()).append("\n");
        }
        if (equipment.getLocation() != null && !equipment.getLocation().isEmpty()) {
            message.append("Store/Location: ").append(equipment.getLocation()).append("\n");
        }
        message.append("\nIt's for the '").append(exerciseName).append("' exercise in my '").append(routineName).append("' routine.");

        Intent smsIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"));
        smsIntent.putExtra("sms_body", message.toString());
        context.startActivity(smsIntent);
    }

    private String[] getExerciseAndRoutineDetails(long exerciseId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] result = new String[]{"N/A", "N/A"};
        final String query = "SELECT ex.name AS exercise_name, r.routineName AS routine_name FROM " + FitLifeContract.ExerciseEntry.TABLE_NAME + " ex INNER JOIN " + FitLifeContract.RoutineEntry.TABLE_NAME + " r ON ex.routine_id = r._id WHERE ex._id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(exerciseId)});

        if (cursor.moveToFirst()) {
            result[0] = cursor.getString(cursor.getColumnIndexOrThrow("exercise_name"));
            result[1] = cursor.getString(cursor.getColumnIndexOrThrow("routine_name"));
        }
        cursor.close();
        return result;
    }

    private void updatePurchaseStatus(Equipment equipment, boolean isNowPurchased, int position) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(FitLifeContract.EquipmentEntry.COLUMN_NAME_IS_PURCHASED, isNowPurchased ? 1 : 0);

        String selection = FitLifeContract.EquipmentEntry._ID + " = ?";
        String[] selectionArgs = { String.valueOf(equipment.getId()) };
        int count = db.update(FitLifeContract.EquipmentEntry.TABLE_NAME, values, selection, selectionArgs);

        if (count > 0) {
            equipment.setPurchased(isNowPurchased);
            notifyItemChanged(position);
            Toast.makeText(context, equipment.getName() + " is available.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Error updating status.", Toast.LENGTH_SHORT).show();
            notifyItemChanged(position);
        }
    }

    @Override
    public int getItemCount() {
        return equipmentList.size();
    }

    // --- ViewHolder Class ---
    public static class EquipmentViewHolder extends RecyclerView.ViewHolder {
        TextView name, details;
        SwitchMaterial purchasedSwitch;
        MaterialButton shareButton;
        View selectionOverlay;
        ImageView deleteIcon; // The simple delete icon

        public EquipmentViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.equipment_name_text);
            details = itemView.findViewById(R.id.equipment_details_text);
            purchasedSwitch = itemView.findViewById(R.id.purchased_status_switch);
            shareButton = itemView.findViewById(R.id.share_equipment_button);
            selectionOverlay = itemView.findViewById(R.id.selection_overlay);
            deleteIcon = itemView.findViewById(R.id.delete_icon);
        }
    }
}

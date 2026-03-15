package com.anu.fitlifeapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ActionMode;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class equipmentFragment extends Fragment implements EquipmentAdapter.SelectionListener {

    private RecyclerView equipmentRecyclerView;
    private EquipmentAdapter equipmentAdapter;
    private List<Equipment> equipmentList;
    private TextView emptyView;
    private FitLifeDbHelper dbHelper;
    private FloatingActionButton fabAdd;
    private ActionMode actionMode;

    public equipmentFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_equipments, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new FitLifeDbHelper(getContext());
        equipmentRecyclerView = view.findViewById(R.id.equipment_recycler_view);
        emptyView = view.findViewById(R.id.empty_equipment_view);
        fabAdd = view.findViewById(R.id.fab_add_equipment);

        equipmentRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        equipmentList = new ArrayList<>();

        // Pass 'this' as the listener to the adapter's constructor
        equipmentAdapter = new EquipmentAdapter(getContext(), equipmentList, this);
        equipmentRecyclerView.setAdapter(equipmentAdapter);

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddEquipmentActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserEquipment();
    }

    // --- SelectionListener Interface Methods ---
    @Override
    public void onSelectionModeChange(boolean isInSelectionMode) {
        if (isInSelectionMode) {
            if (actionMode == null) {
                // Start the contextual action mode
                actionMode = ((AppCompatActivity) requireActivity()).startSupportActionMode(actionModeCallback);
            }
            fabAdd.hide(); // Hide the regular FAB
        } else {
            if (actionMode != null) {
                actionMode.finish(); // This will trigger onDestroyActionMode
            }
            fabAdd.show(); // Show the regular FAB
        }
    }

    @Override
    public void onSelectionCountChange(int count) {
        if (actionMode != null) {
            actionMode.setTitle(count + " selected");
        }
    }

    // --- Contextual Action Mode Callback ---
    private final ActionMode.Callback actionModeCallback = new ActionMode.Callback() {
        @Override
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            // Inflate the menu for the action mode
            mode.getMenuInflater().inflate(R.menu.equipment_contextual_menu, menu);
            return true;
        }

        @Override
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            return false; // Nothing to prepare
        }

        @Override
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            if (item.getItemId() == R.id.action_share_selected) {
                equipmentAdapter.shareSelectedItems(); // Tell the adapter to share
                return true;
            }
            return false;
        }

        @Override
        public void onDestroyActionMode(ActionMode mode) {
            // Called when the action mode is closed (e.g., by pressing back)
            equipmentAdapter.clearSelection();
            actionMode = null;
        }
    };

    private void loadUserEquipment() {
        SharedPreferences sharedPref = requireActivity().getSharedPreferences("FitLifeAppPrefs", Context.MODE_PRIVATE);
        long userId = sharedPref.getLong("user_id", -1);

        if (userId == -1) {
            emptyView.setText("Please log in to see your equipment.");
            emptyView.setVisibility(View.VISIBLE);
            equipmentRecyclerView.setVisibility(View.GONE);
            return;
        }

        equipmentList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        final String MY_EQUIPMENT_QUERY = "SELECT eq.* FROM " + FitLifeContract.EquipmentEntry.TABLE_NAME + " eq " + "INNER JOIN " + FitLifeContract.ExerciseEntry.TABLE_NAME + " ex ON eq." + FitLifeContract.EquipmentEntry.COLUMN_NAME_EXERCISE_ID + " = ex." + FitLifeContract.ExerciseEntry._ID + " " + "INNER JOIN " + FitLifeContract.RoutineEntry.TABLE_NAME + " r ON ex." + FitLifeContract.ExerciseEntry.COLUMN_NAME_ROUTINE_ID + " = r." + FitLifeContract.RoutineEntry._ID + " " + "WHERE r." + FitLifeContract.RoutineEntry.COLUMN_NAME_USER_ID + " = ? AND eq." + FitLifeContract.EquipmentEntry.COLUMN_NAME_IS_DELETED + " = 0";

        Cursor cursor = db.rawQuery(MY_EQUIPMENT_QUERY, new String[]{String.valueOf(userId)});

        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(FitLifeContract.EquipmentEntry._ID));
            String name = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.EquipmentEntry.COLUMN_NAME_EQUIPMENT_NAME));
            String price = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.EquipmentEntry.COLUMN_NAME_PRICE));
            String location = cursor.getString(cursor.getColumnIndexOrThrow(FitLifeContract.EquipmentEntry.COLUMN_NAME_LOCATION));
            int isPurchasedInt = cursor.getInt(cursor.getColumnIndexOrThrow(FitLifeContract.EquipmentEntry.COLUMN_NAME_IS_PURCHASED));
            long exerciseId = cursor.getLong(cursor.getColumnIndexOrThrow(FitLifeContract.EquipmentEntry.COLUMN_NAME_EXERCISE_ID));

            equipmentList.add(new Equipment(id, name, price, location, isPurchasedInt == 1, exerciseId));
        }
        cursor.close();

        if (equipmentList.isEmpty()) {
            emptyView.setText("No equipment added yet. Tap the + button.");
            emptyView.setVisibility(View.VISIBLE);
            equipmentRecyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            equipmentRecyclerView.setVisibility(View.VISIBLE);
            equipmentAdapter.notifyDataSetChanged();
        }
    }
}

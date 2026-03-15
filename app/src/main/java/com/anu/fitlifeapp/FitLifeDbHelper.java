package com.anu.fitlifeapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class FitLifeDbHelper extends SQLiteOpenHelper {

    public static final int DATABASE_VERSION = 5;
    public static final String DATABASE_NAME = "FitLife.db";

    private static final String SQL_CREATE_USERS = "CREATE TABLE " + FitLifeContract.UserEntry.TABLE_NAME + " (" +
            FitLifeContract.UserEntry._ID + " INTEGER PRIMARY KEY," +
            FitLifeContract.UserEntry.COLUMN_NAME_FULL_NAME + " TEXT," +
            FitLifeContract.UserEntry.COLUMN_NAME_EMAIL + " TEXT UNIQUE," +
            FitLifeContract.UserEntry.COLUMN_NAME_PHONE + " TEXT," +
            FitLifeContract.UserEntry.COLUMN_NAME_PASSWORD + " TEXT)";

    // creating the workout-routines table
    private static final String SQL_CREATE_ROUTINES = "CREATE TABLE " + FitLifeContract.RoutineEntry.TABLE_NAME + " (" +
            FitLifeContract.RoutineEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            FitLifeContract.RoutineEntry.COLUMN_NAME_ROUTINE_NAME + " TEXT NOT NULL," +
            FitLifeContract.RoutineEntry.COLUMN_NAME_DAY + " TEXT," +
            FitLifeContract.RoutineEntry.COLUMN_NAME_DESCRIPTION + " TEXT,"
            + FitLifeContract.RoutineEntry.COLUMN_NAME_USER_ID + " INTEGER," 
            + FitLifeContract.RoutineEntry.COLUMN_NAME_IMAGE + " TEXT,"
            + FitLifeContract.RoutineEntry.COLUMN_NAME_IS_DELETED + " INTEGER DEFAULT 0,"
            + "FOREIGN KEY(" + FitLifeContract.RoutineEntry.COLUMN_NAME_USER_ID + ") REFERENCES "
            + FitLifeContract.UserEntry.TABLE_NAME + "(" + FitLifeContract.UserEntry._ID + "))";

    // creating the exercises table
    private static final String SQL_CREATE_EXERCISES = "CREATE TABLE " + FitLifeContract.ExerciseEntry.TABLE_NAME + " (" +
            FitLifeContract.ExerciseEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            FitLifeContract.ExerciseEntry.COLUMN_NAME_NAME + " TEXT NOT NULL," +
            FitLifeContract.ExerciseEntry.COLUMN_NAME_INSTRUCTIONS + " TEXT," +
            FitLifeContract.ExerciseEntry.COLUMN_NAME_SETS + " TEXT," +
            FitLifeContract.ExerciseEntry.COLUMN_NAME_REPS + " TEXT," +
            FitLifeContract.ExerciseEntry.COLUMN_NAME_IS_DELETED + " INTEGER DEFAULT 0," +
            FitLifeContract.ExerciseEntry.COLUMN_NAME_IS_COMPLETED + " INTEGER DEFAULT 0," +

            FitLifeContract.ExerciseEntry.COLUMN_NAME_ROUTINE_ID + " INTEGER NOT NULL," +
            "FOREIGN KEY(" + FitLifeContract.ExerciseEntry.COLUMN_NAME_ROUTINE_ID + ") REFERENCES " +
            FitLifeContract.RoutineEntry.TABLE_NAME + "(" + FitLifeContract.RoutineEntry._ID + "))";

   // creating equipment table
   private static final String SQL_CREATE_EQUIPMENT = "CREATE TABLE " + FitLifeContract.EquipmentEntry.TABLE_NAME + " (" +
           FitLifeContract.EquipmentEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
           FitLifeContract.EquipmentEntry.COLUMN_NAME_EQUIPMENT_NAME + " TEXT NOT NULL," +
           FitLifeContract.EquipmentEntry.COLUMN_NAME_LOCATION + " TEXT," +
           FitLifeContract.EquipmentEntry.COLUMN_NAME_PRICE + " TEXT," +
           FitLifeContract.EquipmentEntry.COLUMN_NAME_IS_PURCHASED + " INTEGER NOT NULL DEFAULT 0," + // Default to not purchased
           FitLifeContract.EquipmentEntry.COLUMN_NAME_IS_DELETED + " INTEGER NOT NULL DEFAULT 0," +    // Default to not deleted
           FitLifeContract.EquipmentEntry.COLUMN_NAME_EXERCISE_ID + " INTEGER NOT NULL," +
           "FOREIGN KEY(" + FitLifeContract.EquipmentEntry.COLUMN_NAME_EXERCISE_ID + ") REFERENCES " +
           FitLifeContract.ExerciseEntry.TABLE_NAME + "(" + FitLifeContract.ExerciseEntry._ID + "))";




    private static final String SQL_DELETE_USERS = "DROP TABLE IF EXISTS " + FitLifeContract.UserEntry.TABLE_NAME;
    private static final String SQL_DELETE_ROUTINES = "DROP TABLE IF EXISTS " + FitLifeContract.RoutineEntry.TABLE_NAME;

    private static final String SQL_DELETE_EXERCISES = "DROP TABLE IF EXISTS " + FitLifeContract.ExerciseEntry.TABLE_NAME;

    private static final String SQL_DELETE_EQUIPMENT = "DROP TABLE IF EXISTS " + FitLifeContract.EquipmentEntry.TABLE_NAME;
    public FitLifeDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_USERS);
        db.execSQL(SQL_CREATE_ROUTINES);
        db.execSQL(SQL_CREATE_EXERCISES);
        db.execSQL(SQL_CREATE_EQUIPMENT);
    }

    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL(SQL_DELETE_USERS);
        db.execSQL(SQL_DELETE_ROUTINES);
        db.execSQL(SQL_DELETE_EXERCISES);
        db.execSQL(SQL_DELETE_EQUIPMENT);
        onCreate(db);
    }

    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }
}
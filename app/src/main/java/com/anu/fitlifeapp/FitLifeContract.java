package com.anu.fitlifeapp;

import android.provider.BaseColumns;

public final class FitLifeContract {


    private FitLifeContract() {}

    /* Inner class that defines the table contents */
    public static class UserEntry implements BaseColumns {
        public static final String TABLE_NAME = "users";
        public static final String COLUMN_NAME_FULL_NAME = "full_name";
        public static final String COLUMN_NAME_EMAIL = "email";
        public static final String COLUMN_NAME_PHONE = "phone";
        public static final String COLUMN_NAME_PASSWORD = "password";
    }

    /* Inner class that defines the table contents */
    public static class RoutineEntry implements BaseColumns {
        public static final String TABLE_NAME = "routines";
        public static final String COLUMN_NAME_ROUTINE_NAME = "routineName";
        public static final String COLUMN_NAME_DAY = "day";
        public static final String COLUMN_NAME_DESCRIPTION = "description";
        public static final String COLUMN_NAME_USER_ID = "user_id";
        public static final String COLUMN_NAME_IMAGE = "image";
        public static final String COLUMN_NAME_IS_DELETED = "is_deleted";
    }
    //  Each exercise belongs to ONE routine.
    public static class ExerciseEntry implements BaseColumns {
        public static final String TABLE_NAME = "exercises";
        public static final String COLUMN_NAME_NAME = "name";
        public static final String COLUMN_NAME_INSTRUCTIONS = "instructions";
        public static final String COLUMN_NAME_SETS = "sets";
        public static final String COLUMN_NAME_REPS = "reps";
        public static final String COLUMN_NAME_IS_DELETED = "is_deleted";
        public static final String COLUMN_NAME_IS_COMPLETED = "is_completed";

        // Foreign key to link this exercise to a specific routine
        public static final String COLUMN_NAME_ROUTINE_ID = "routine_id";
    }

    public static class EquipmentEntry implements BaseColumns{
        public static final String TABLE_NAME = "equipment";
        public static final String COLUMN_NAME_EQUIPMENT_NAME = "equipment_name";
        public static final String COLUMN_NAME_PRICE = "price";


        public static final String COLUMN_NAME_LOCATION = "location";
        public static final String COLUMN_NAME_IS_PURCHASED = "is_purchased";
        public static final String COLUMN_NAME_IS_DELETED = "is_deleted";
        public static final String COLUMN_NAME_EXERCISE_ID = "exercise_id";





    }

}
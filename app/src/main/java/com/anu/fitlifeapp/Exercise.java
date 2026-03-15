package com.anu.fitlifeapp;

public class Exercise {
    private long id;
    private String name;
    private String sets;
    private String reps;
    private String instructions;
    private long routineId;
    private boolean isExpanded;
    private boolean isCompleted;
    private int listPosition;



    public Exercise(long id, String name, String sets, String reps, String instructions, long routineId, boolean isCompleted) {
        this.id = id;
        this.name = name;
        this.sets = sets;
        this.reps = reps;
        this.instructions = instructions;
        this.routineId = routineId;
        this.isExpanded = false;
        this.isCompleted = isCompleted;
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }

    // --- Getters for all fields ---
    public long getId() { return id; }
    public String getName() { return name; }
    public String getSets() { return sets; }
    public String getReps() { return reps; }
    public String getInstructions() { return instructions; }
    public long getRoutineId() { return routineId; }
    public boolean isCompleted() { return isCompleted; }

    public int getListPosition() {
        return listPosition;
    }


    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
    public void setListPosition(int listPosition) {
        this.listPosition = listPosition;
    }
}

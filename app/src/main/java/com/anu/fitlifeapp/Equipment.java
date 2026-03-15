package com.anu.fitlifeapp;

public class Equipment {
    private long id;
    private String name;
    private String price;
    private String location;
    private boolean isPurchased;
    private long exerciseId;
    private boolean isSelected = false;

    public Equipment(long id, String name, String price, String location, boolean isPurchased, long exerciseId) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.location = location;
        this.isPurchased = isPurchased;
        this.exerciseId = exerciseId;
    }

    // --- Getters ---
    public long getId() { return id; }
    public String getName() { return name; }
    public String getPrice() { return price; }
    public String getLocation() { return location; }
    public boolean isPurchased() { return isPurchased; }
    public long getExerciseId() { return exerciseId; }
    public boolean isSelected() { return isSelected; }

    public void setPurchased(boolean purchased) {
        isPurchased = purchased;
    }
    public void setSelected(boolean selected) { isSelected = selected; }
}

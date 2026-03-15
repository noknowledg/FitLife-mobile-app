package com.anu.fitlifeapp;

public class Routine {
    private long id;
    private String name;
    private String day;
    private String description;
    private String imageUri;
    private boolean isExpanded;

    public Routine(long id, String name, String day, String description, String imageUri) {
        this.id = id;
        this.name = name;
        this.day = day;
        this.description = description;
        this.imageUri = imageUri;
        this.isExpanded = false; // Default to collapsed
    }

    // --- Getters ---
    public long getId() { return id; }
    public String getName() { return name; }
    public String getDay() { return day; }
    public String getDescription() { return description; }
    public String getImageUri() { return imageUri; }

    // --- New getter and setter for the expanded state ---
    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }
}
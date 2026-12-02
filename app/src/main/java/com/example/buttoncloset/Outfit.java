package com.example.buttoncloset;

import java.util.ArrayList;
import java.util.List;

public class Outfit {
    private String id;
    private String userId;
    private String name;
    private String theme;
    private String hair;
    private String color;
    private String shoe;
    private List<String> accessories;
    private int sparkleLevel;
    private long createdAt;
    private long updatedAt;

    // Required empty constructor for Firestore
    public Outfit() {
        this.accessories = new ArrayList<>();
    }

    public Outfit(String id, String userId, String name, String theme, String hair, String color,
                  String shoe, List<String> accessories, int sparkleLevel, long createdAt) {
        this(id, userId, name, theme, hair, color, shoe, accessories, sparkleLevel, createdAt, createdAt);
    }

    public Outfit(String id, String userId, String name, String theme, String hair, String color,
                  String shoe, List<String> accessories, int sparkleLevel, long createdAt, long updatedAt) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.theme = theme;
        this.hair = hair;
        this.color = color;
        this.shoe = shoe;
        this.accessories = accessories != null ? accessories : new ArrayList<>();
        this.sparkleLevel = sparkleLevel;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public String getHair() { return hair; }
    public void setHair(String hair) { this.hair = hair; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getShoe() { return shoe; }
    public void setShoe(String shoe) { this.shoe = shoe; }

    public List<String> getAccessories() { return accessories; }
    public void setAccessories(List<String> accessories) { this.accessories = accessories; }

    public int getSparkleLevel() { return sparkleLevel; }
    public void setSparkleLevel(int sparkleLevel) { this.sparkleLevel = sparkleLevel; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}

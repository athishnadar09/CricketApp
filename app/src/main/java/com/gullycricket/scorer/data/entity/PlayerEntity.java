package com.gullycricket.scorer.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "players")
public class PlayerEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String name;

    public String nickname = "";
    public String photoPath = "";
    public String battingStyle = "";
    public String bowlingStyle = "";
    public boolean isArchived = false;

    public long createdAt;

    public PlayerEntity(@NonNull String name, long createdAt) {
        this.name = name;
        this.createdAt = createdAt;
    }

    public String getDisplayName() {
        if (nickname != null && !nickname.trim().isEmpty()) {
            return name + " (" + nickname.trim() + ")";
        }
        return name;
    }
}

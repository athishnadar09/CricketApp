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

    public long createdAt;

    public PlayerEntity(@NonNull String name, long createdAt) {
        this.name = name;
        this.createdAt = createdAt;
    }
}

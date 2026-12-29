package com.gullycricket.scorer.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.gullycricket.scorer.data.entity.PlayerEntity;

import java.util.List;

@Dao
public interface PlayerDao {
    @Insert
    long insert(PlayerEntity player);

    @Update
    void update(PlayerEntity player);

    @Delete
    void delete(PlayerEntity player);

    @Query("SELECT * FROM players ORDER BY name ASC")
    LiveData<List<PlayerEntity>> getAllPlayersLive();

    @Query("SELECT * FROM players ORDER BY name ASC")
    List<PlayerEntity> getAllPlayersSync();

    @Query("SELECT * FROM players WHERE id = :id")
    PlayerEntity getPlayerByIdSync(long id);

    @Query("SELECT * FROM players WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    PlayerEntity findByNameSync(String name);
}

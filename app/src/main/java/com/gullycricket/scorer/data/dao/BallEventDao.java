package com.gullycricket.scorer.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.gullycricket.scorer.data.entity.BallEventEntity;

import java.util.List;

@Dao
public interface BallEventDao {
    @Insert
    long insert(BallEventEntity event);

    @Update
    void update(BallEventEntity event);

    @Delete
    void delete(BallEventEntity event);

    @Query("SELECT * FROM ball_events WHERE inningsId = :inningsId ORDER BY sequenceNumber ASC, id ASC")
    LiveData<List<BallEventEntity>> getEventsForInningsLive(long inningsId);

    @Query("SELECT * FROM ball_events WHERE inningsId = :inningsId ORDER BY sequenceNumber ASC, id ASC")
    List<BallEventEntity> getEventsForInningsSync(long inningsId);

    @Query("SELECT * FROM ball_events WHERE inningsId = :inningsId ORDER BY sequenceNumber DESC, id DESC LIMIT 1")
    BallEventEntity getLastEventForInningsSync(long inningsId);

    @Query("SELECT COALESCE(MAX(sequenceNumber), 0) FROM ball_events WHERE inningsId = :inningsId")
    int getMaxSequenceNumberSync(long inningsId);

    @Query("SELECT * FROM ball_events ORDER BY inningsId ASC, sequenceNumber ASC, id ASC")
    List<BallEventEntity> getAllEventsSync();
}

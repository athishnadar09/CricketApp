package com.gullycricket.scorer.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.gullycricket.scorer.data.entity.InningsEntity;

import java.util.List;

@Dao
public interface InningsDao {
    @Insert
    long insert(InningsEntity innings);

    @Update
    void update(InningsEntity innings);

    @Query("SELECT * FROM innings WHERE matchId = :matchId ORDER BY inningsNumber ASC")
    LiveData<List<InningsEntity>> getInningsForMatchLive(long matchId);

    @Query("SELECT * FROM innings WHERE matchId = :matchId ORDER BY inningsNumber ASC")
    List<InningsEntity> getInningsForMatchSync(long matchId);

    @Query("SELECT * FROM innings WHERE id = :inningsId")
    InningsEntity getInningsByIdSync(long inningsId);

    @Query("SELECT * FROM innings WHERE matchId = :matchId AND inningsNumber = :inningsNumber LIMIT 1")
    InningsEntity getInningsByNumberSync(long matchId, int inningsNumber);
}

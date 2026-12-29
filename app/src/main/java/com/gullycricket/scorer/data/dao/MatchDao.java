package com.gullycricket.scorer.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.entity.MatchPlayerEntity;
import com.gullycricket.scorer.data.model.MatchPlayerWithDetails;

import java.util.List;

@Dao
public interface MatchDao {
    @Insert
    long insertMatch(MatchEntity match);

    @Update
    void updateMatch(MatchEntity match);

    @Delete
    void deleteMatch(MatchEntity match);

    @Query("SELECT * FROM matches ORDER BY createdAt DESC")
    LiveData<List<MatchEntity>> getAllMatchesLive();

    @Query("SELECT * FROM matches ORDER BY createdAt DESC")
    List<MatchEntity> getAllMatchesSync();

    @Query("SELECT * FROM matches WHERE id = :matchId")
    LiveData<MatchEntity> getMatchByIdLive(long matchId);

    @Query("SELECT * FROM matches WHERE id = :matchId")
    MatchEntity getMatchByIdSync(long matchId);

    @Insert
    long insertMatchPlayer(MatchPlayerEntity matchPlayer);

    @Update
    void updateMatchPlayer(MatchPlayerEntity matchPlayer);

    @Query("DELETE FROM match_players WHERE id = :matchPlayerId")
    void deleteMatchPlayerById(long matchPlayerId);

    @Query("SELECT mp.id AS matchPlayerId, mp.matchId, mp.playerId, p.name AS playerName, " +
           "mp.teamSide, mp.battingOrderA, mp.battingOrderB " +
           "FROM match_players mp INNER JOIN players p ON mp.playerId = p.id " +
           "WHERE mp.matchId = :matchId ORDER BY mp.id ASC")
    LiveData<List<MatchPlayerWithDetails>> getMatchPlayersLive(long matchId);

    @Query("SELECT mp.id AS matchPlayerId, mp.matchId, mp.playerId, p.name AS playerName, " +
           "mp.teamSide, mp.battingOrderA, mp.battingOrderB " +
           "FROM match_players mp INNER JOIN players p ON mp.playerId = p.id " +
           "WHERE mp.matchId = :matchId ORDER BY mp.id ASC")
    List<MatchPlayerWithDetails> getMatchPlayersSync(long matchId);
}

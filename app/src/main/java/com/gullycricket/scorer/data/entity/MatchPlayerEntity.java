package com.gullycricket.scorer.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "match_players",
    foreignKeys = {
        @ForeignKey(
            entity = MatchEntity.class,
            parentColumns = "id",
            childColumns = "matchId",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = PlayerEntity.class,
            parentColumns = "id",
            childColumns = "playerId",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {
        @Index("matchId"),
        @Index("playerId")
    }
)
public class MatchPlayerEntity {
    public static final String SIDE_A = "A";
    public static final String SIDE_B = "B";
    public static final String SIDE_COMMON = "COMMON";

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long matchId;
    public long playerId;

    @NonNull
    public String teamSide = SIDE_A; // A, B, or COMMON

    public int battingOrderA;
    public int battingOrderB;

    public MatchPlayerEntity(long matchId, long playerId, @NonNull String teamSide, int battingOrderA, int battingOrderB) {
        this.matchId = matchId;
        this.playerId = playerId;
        this.teamSide = teamSide;
        this.battingOrderA = battingOrderA;
        this.battingOrderB = battingOrderB;
    }

    public boolean playsForTeam(String team) {
        return SIDE_COMMON.equals(teamSide) || teamSide.equals(team);
    }
}

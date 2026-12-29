package com.gullycricket.scorer.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "innings",
    foreignKeys = @ForeignKey(
        entity = MatchEntity.class,
        parentColumns = "id",
        childColumns = "matchId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = @Index("matchId")
)
public class InningsEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long matchId;
    public int inningsNumber; // 1 or 2

    @NonNull
    public String battingTeam; // "A" or "B"

    @NonNull
    public String bowlingTeam; // "A" or "B"

    public long openingStrikerId;
    public long openingNonStrikerId;
    public long openingBowlerId;
    public int targetRuns; // 0 in 1st innings; 1st innings total + 1 in 2nd innings
    public boolean isCompleted;

    public InningsEntity(long matchId,
                         int inningsNumber,
                         @NonNull String battingTeam,
                         @NonNull String bowlingTeam,
                         long openingStrikerId,
                         long openingNonStrikerId,
                         long openingBowlerId,
                         int targetRuns) {
        this.matchId = matchId;
        this.inningsNumber = inningsNumber;
        this.battingTeam = battingTeam;
        this.bowlingTeam = bowlingTeam;
        this.openingStrikerId = openingStrikerId;
        this.openingNonStrikerId = openingNonStrikerId;
        this.openingBowlerId = openingBowlerId;
        this.targetRuns = targetRuns;
        this.isCompleted = false;
    }
}

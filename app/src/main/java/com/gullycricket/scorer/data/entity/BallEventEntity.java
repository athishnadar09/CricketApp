package com.gullycricket.scorer.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "ball_events",
    foreignKeys = @ForeignKey(
        entity = InningsEntity.class,
        parentColumns = "id",
        childColumns = "inningsId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = @Index("inningsId")
)
public class BallEventEntity {
    public static final String EVENT_DELIVERY = "DELIVERY";
    public static final String EVENT_SWAP_STRIKE = "SWAP_STRIKE";
    public static final String EVENT_RETIRE_BATTER = "RETIRE_BATTER";
    public static final String EVENT_CHANGE_BOWLER = "CHANGE_BOWLER";
    public static final String EVENT_NEW_BATTER = "NEW_BATTER";

    public static final String EXTRA_NONE = "NONE";
    public static final String EXTRA_WIDE = "WIDE";
    public static final String EXTRA_NO_BALL = "NO_BALL";
    public static final String EXTRA_BYE = "BYE";

    public static final String WICKET_BOWLED = "BOWLED";
    public static final String WICKET_CAUGHT = "CAUGHT";
    public static final String WICKET_RUN_OUT = "RUN_OUT";
    public static final String WICKET_STUMPED = "STUMPED";
    public static final String WICKET_HIT_WICKET = "HIT_WICKET";
    public static final String WICKET_ONE_TIP_ONE_HAND = "ONE_TIP_ONE_HAND";
    public static final String WICKET_OUT_OF_BOUNDARY = "OUT_OF_BOUNDARY";

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long inningsId;
    public int sequenceNumber;

    @NonNull
    public String eventType = EVENT_DELIVERY;

    public long strikerId;
    public long nonStrikerId;
    public long bowlerId;

    public int runsScored;
    public boolean isDeclared; // 1D or 2D

    @NonNull
    public String extraType = EXTRA_NONE;

    public int extraRuns;
    public boolean isWicket;
    public String wicketType;
    public long dismissedPlayerId;
    public long fielderId;
    public long newPlayerId;
    public long timestamp;

    public BallEventEntity() {
    }
}

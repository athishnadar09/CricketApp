package com.gullycricket.scorer.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Embedded;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.gullycricket.scorer.data.model.HouseRules;

@Entity(tableName = "matches")
public class MatchEntity {
    public static final String STATUS_SETUP = "SETUP";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_COMPLETED = "COMPLETED";

    public static final String TEAM_A = "A";
    public static final String TEAM_B = "B";
    public static final String DECISION_BAT = "BAT";
    public static final String DECISION_BOWL = "BOWL";

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String teamAName = "Team A";

    @NonNull
    public String teamBName = "Team B";

    public int totalOvers = 6;
    public int ballsPerOver = 6;
    public int maxOversPerBowler = 2; // 0 = unlimited

    public String tossWinnerTeam = TEAM_A;
    public String tossDecision = DECISION_BAT;
    public String tossCallerTeam = "";
    public String tossCall = "";
    public String tossCoinResult = "";

    @NonNull
    public String status = STATUS_SETUP;

    public String winnerSummary = "";
    public long manOfTheMatchOverridePlayerId;
    public long createdAt;
    public long completedAt;

    @Embedded
    public HouseRules houseRules = new HouseRules();
}

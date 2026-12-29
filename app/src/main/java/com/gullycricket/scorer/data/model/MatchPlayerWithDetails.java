package com.gullycricket.scorer.data.model;

import androidx.annotation.NonNull;

public class MatchPlayerWithDetails {
    public long matchPlayerId;
    public long matchId;
    public long playerId;

    @NonNull
    public String playerName = "";

    @NonNull
    public String teamSide = "A";

    public int battingOrderA;
    public int battingOrderB;

    public boolean playsForTeam(String team) {
        return "COMMON".equals(teamSide) || teamSide.equals(team);
    }
}

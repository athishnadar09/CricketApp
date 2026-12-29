package com.gullycricket.scorer.scoring;

public class BatterStats {
    public long playerId;
    public String playerName;
    public int runs;
    public int ballsFaced;
    public int fours;
    public int sixes;
    public boolean hasBatted;
    public boolean isOut;
    public boolean isRetired;
    public String wicketType;
    public String dismissedByBowlerName;

    public BatterStats(long playerId, String playerName) {
        this.playerId = playerId;
        this.playerName = playerName;
    }

    public double getStrikeRate() {
        if (ballsFaced == 0) return 0.0;
        return (runs * 100.0) / ballsFaced;
    }

    public String getStatusText() {
        if (isOut) {
            String typeLabel = wicketType != null ? wicketType.replace('_', ' ').toLowerCase() : "out";
            if (dismissedByBowlerName != null && !dismissedByBowlerName.isEmpty()
                    && !"RUN_OUT".equals(wicketType) && !"OUT_OF_BOUNDARY".equals(wicketType)) {
                return typeLabel + " b " + dismissedByBowlerName;
            }
            return typeLabel;
        }
        if (isRetired) {
            return "retired hurt";
        }
        if (hasBatted) {
            return "not out";
        }
        return "did not bat";
    }
}

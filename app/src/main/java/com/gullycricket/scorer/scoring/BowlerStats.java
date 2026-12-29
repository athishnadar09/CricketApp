package com.gullycricket.scorer.scoring;

public class BowlerStats {
    public long playerId;
    public String playerName;
    public int legalBallsBowled;
    public int maidens;
    public int runsConceded;
    public int wickets;

    public BowlerStats(long playerId, String playerName) {
        this.playerId = playerId;
        this.playerName = playerName;
    }

    public String getOversString(int ballsPerOver) {
        int bpo = ballsPerOver > 0 ? ballsPerOver : 6;
        int overs = legalBallsBowled / bpo;
        int rem = legalBallsBowled % bpo;
        return overs + "." + rem;
    }

    public double getEconomy(int ballsPerOver) {
        if (legalBallsBowled == 0) return 0.0;
        int bpo = ballsPerOver > 0 ? ballsPerOver : 6;
        double overs = legalBallsBowled / (double) bpo;
        return runsConceded / overs;
    }

    public boolean hasReachedMaxOvers(int maxOversPerBowler, int ballsPerOver) {
        if (maxOversPerBowler <= 0) return false;
        int bpo = ballsPerOver > 0 ? ballsPerOver : 6;
        return legalBallsBowled >= maxOversPerBowler * bpo;
    }
}

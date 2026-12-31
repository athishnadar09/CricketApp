package com.gullycricket.scorer.scoring;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InningsState {
    public static final String END_NONE = "NONE";
    public static final String END_ALL_OUT = "ALL_OUT";
    public static final String END_OVERS_COMPLETED = "OVERS_COMPLETED";
    public static final String END_TARGET_CHASED = "TARGET_CHASED";

    public int totalRuns;
    public int wickets;
    public int legalBalls;
    public int ballsPerOver;
    public int totalOvers;
    public int targetRuns;

    public int extrasWide;
    public int extrasNoBall;
    public int extrasBye;

    public long strikerId;
    public long nonStrikerId;
    public long currentBowlerId;

    public boolean isFreeHitNext;
    public boolean needsNewBatter;
    public boolean needsNewBowler;
    public boolean isInningsOver;
    public String inningsEndReason = END_NONE;

    public Map<Long, BatterStats> batterStatsMap = new LinkedHashMap<>();
    public Map<Long, BowlerStats> bowlerStatsMap = new LinkedHashMap<>();
    public List<BatterStats> battingOrder = new ArrayList<>();
    public List<BowlerStats> bowlingOrder = new ArrayList<>();
    public List<BallSummary> allDeliveries = new ArrayList<>();
    public List<BallSummary> currentOverBalls = new ArrayList<>();
    public List<FallOfWicket> fallOfWickets = new ArrayList<>();

    public String getOversString() {
        int bpo = ballsPerOver > 0 ? ballsPerOver : 6;
        return (legalBalls / bpo) + "." + (legalBalls % bpo);
    }

    public double getCurrentRunRate() {
        if (legalBalls == 0) return 0.0;
        int bpo = ballsPerOver > 0 ? ballsPerOver : 6;
        double overs = legalBalls / (double) bpo;
        return totalRuns / overs;
    }

    public int getRunsNeeded() {
        if (targetRuns <= 0) return 0;
        return Math.max(0, targetRuns - totalRuns);
    }

    public int getBallsRemaining() {
        int maxBalls = totalOvers * (ballsPerOver > 0 ? ballsPerOver : 6);
        return Math.max(0, maxBalls - legalBalls);
    }

    public double getRequiredRunRate() {
        if (targetRuns <= 0) return 0.0;
        int runsNeeded = getRunsNeeded();
        if (runsNeeded == 0) return 0.0;
        int ballsRem = getBallsRemaining();
        if (ballsRem == 0) return Double.POSITIVE_INFINITY;
        int bpo = ballsPerOver > 0 ? ballsPerOver : 6;
        double oversRem = ballsRem / (double) bpo;
        return runsNeeded / oversRem;
    }

    public int getTotalExtras() {
        return extrasWide + extrasNoBall + extrasBye;
    }

    public BatterStats getStrikerStats() {
        return batterStatsMap.get(strikerId);
    }

    public BatterStats getNonStrikerStats() {
        return batterStatsMap.get(nonStrikerId);
    }

    public BowlerStats getCurrentBowlerStats() {
        return bowlerStatsMap.get(currentBowlerId);
    }

    public int getProjectedScoreAtCrr() {
        if (legalBalls == 0) return 0;
        int bpo = ballsPerOver > 0 ? ballsPerOver : 6;
        int totalMaxBalls = totalOvers * bpo;
        int ballsRemaining = Math.max(0, totalMaxBalls - legalBalls);
        double crr = getCurrentRunRate();
        double remainingOvers = ballsRemaining / (double) bpo;
        return (int) Math.round(totalRuns + remainingOvers * crr);
    }

    public int getProjectedScoreAtRpo(double rpo) {
        int bpo = ballsPerOver > 0 ? ballsPerOver : 6;
        int totalMaxBalls = totalOvers * bpo;
        int ballsRemaining = Math.max(0, totalMaxBalls - legalBalls);
        double remainingOvers = ballsRemaining / (double) bpo;
        return (int) Math.round(totalRuns + remainingOvers * rpo);
    }

    public int getBattingWinPercentage() {
        if (targetRuns <= 0) return 50;
        int runsNeeded = getRunsNeeded();
        if (runsNeeded <= 0) return 100;
        int ballsRem = getBallsRemaining();
        if (ballsRem <= 0 || isInningsOver) {
            return (totalRuns == targetRuns - 1) ? 50 : 0;
        }

        int wicketsLost = wickets;
        int maxWickets = Math.max(1, battingOrder.size());
        int wicketsRem = Math.max(0, maxWickets - wicketsLost);

        if (wicketsRem <= 0) return 0;

        int bpo = ballsPerOver > 0 ? ballsPerOver : 6;
        int ballsTotal = Math.max(1, totalOvers * bpo);
        double rrr = getRequiredRunRate();
        double crr = getCurrentRunRate();

        // Realistically doable RPO based on remaining wickets
        double rpoCapacity = 2.0 + Math.pow(wicketsRem, 0.75) * 1.35;

        // Momentum / CRR advantage
        double crrAdvantage = 0.0;
        if (legalBalls > 0 && crr > 0) {
            crrAdvantage = Math.max(-1.5, Math.min(1.5, (crr - rrr) * 0.15));
        }

        // Overs progress scaling factor
        double progressFactor = 0.6 + 0.4 * (1.0 - (double) ballsRem / ballsTotal);

        double z = (rpoCapacity - rrr) * 0.40 * progressFactor + crrAdvantage;
        double prob = 1.0 / (1.0 + Math.exp(-z));

        int pct = (int) Math.round(prob * 100.0);
        return Math.max(1, Math.min(99, pct));
    }

    public int getBowlingWinPercentage() {
        return 100 - getBattingWinPercentage();
    }
}

package com.gullycricket.scorer.scoring;

import com.gullycricket.scorer.data.entity.BallEventEntity;

public class BallSummary {
    public BallEventEntity event;
    public int overNumber;      // 1-indexed over number
    public int ballInOver;      // 1-indexed ball in over (for legal balls)
    public String shortLabel;   // e.g. "0", "1", "4", "6", "1D", "Wd", "NB+4", "B2", "W"
    public boolean isLegalBall;
    public boolean isWicket;
    public boolean isBoundary;

    public BallSummary(BallEventEntity event,
                       int overNumber,
                       int ballInOver,
                       String shortLabel,
                       boolean isLegalBall,
                       boolean isWicket,
                       boolean isBoundary) {
        this.event = event;
        this.overNumber = overNumber;
        this.ballInOver = ballInOver;
        this.shortLabel = shortLabel;
        this.isLegalBall = isLegalBall;
        this.isWicket = isWicket;
        this.isBoundary = isBoundary;
    }
}

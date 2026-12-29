package com.gullycricket.scorer.data.model;

public class HouseRules {
    public boolean strikeChangesOn1D = false;
    public int wideRuns = 1;
    public boolean wideRebowl = true;
    public int noBallRuns = 1;
    public boolean noBallRebowl = true;
    public boolean freeHitEnabled = true;
    public boolean lastManBatting = true;
    public boolean sixIsOut = false;

    public HouseRules() {
    }

    public HouseRules(boolean strikeChangesOn1D,
                      int wideRuns,
                      boolean wideRebowl,
                      int noBallRuns,
                      boolean noBallRebowl,
                      boolean freeHitEnabled,
                      boolean lastManBatting,
                      boolean sixIsOut) {
        this.strikeChangesOn1D = strikeChangesOn1D;
        this.wideRuns = wideRuns;
        this.wideRebowl = wideRebowl;
        this.noBallRuns = noBallRuns;
        this.noBallRebowl = noBallRebowl;
        this.freeHitEnabled = freeHitEnabled;
        this.lastManBatting = lastManBatting;
        this.sixIsOut = sixIsOut;
    }
}

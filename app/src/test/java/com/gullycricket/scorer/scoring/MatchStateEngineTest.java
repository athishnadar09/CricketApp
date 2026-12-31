package com.gullycricket.scorer.scoring;

import com.gullycricket.scorer.data.entity.BallEventEntity;
import com.gullycricket.scorer.data.entity.InningsEntity;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.model.HouseRules;
import com.gullycricket.scorer.data.model.MatchPlayerWithDetails;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class MatchStateEngineTest {

    private MatchEntity match;
    private InningsEntity innings;
    private List<MatchPlayerWithDetails> players;

    @Before
    public void setUp() {
        match = new MatchEntity();
        match.id = 1;
        match.teamAName = "Gully Kings";
        match.teamBName = "Street Stars";
        match.totalOvers = 2;
        match.ballsPerOver = 6;
        match.maxOversPerBowler = 1;
        match.houseRules = new HouseRules();

        players = new ArrayList<>();
        players.add(makePlayer(1, "Aarav", "A"));
        players.add(makePlayer(2, "Vikram", "A"));
        players.add(makePlayer(3, "Rohan", "A"));
        players.add(makePlayer(4, "CommonSid", "COMMON"));

        players.add(makePlayer(5, "Kabir", "B"));
        players.add(makePlayer(6, "Dev", "B"));
        players.add(makePlayer(7, "Arjun", "B"));

        innings = new InningsEntity(1, 1, "A", "B", 1, 2, 5, 0);
    }

    private MatchPlayerWithDetails makePlayer(long id, String name, String side) {
        MatchPlayerWithDetails p = new MatchPlayerWithDetails();
        p.playerId = id;
        p.playerName = name;
        p.teamSide = side;
        return p;
    }

    private BallEventEntity delivery(int seq, int runs, boolean declared, String extraType, int extraRuns) {
        BallEventEntity ev = new BallEventEntity();
        ev.sequenceNumber = seq;
        ev.eventType = BallEventEntity.EVENT_DELIVERY;
        ev.runsScored = runs;
        ev.isDeclared = declared;
        ev.extraType = extraType;
        ev.extraRuns = extraRuns;
        return ev;
    }

    @Test
    public void testBasicOverAndMaidenAndStrikeRotation() {
        List<BallEventEntity> events = new ArrayList<>();
        // Over 1: 1, 0, 4, 2, 0, 1 -> total 8 runs, striker rotates on 1, 1, and end of over
        events.add(delivery(1, 1, false, BallEventEntity.EXTRA_NONE, 0)); // Aarav 1 -> Vikram on strike
        events.add(delivery(2, 0, false, BallEventEntity.EXTRA_NONE, 0)); // Vikram 0
        events.add(delivery(3, 4, false, BallEventEntity.EXTRA_NONE, 0)); // Vikram 4
        events.add(delivery(4, 2, false, BallEventEntity.EXTRA_NONE, 0)); // Vikram 2
        events.add(delivery(5, 0, false, BallEventEntity.EXTRA_NONE, 0)); // Vikram 0
        events.add(delivery(6, 1, false, BallEventEntity.EXTRA_NONE, 0)); // Vikram 1 -> swaps to Aarav, then end of over swaps back to Vikram

        InningsState state = MatchStateEngine.replay(match, innings, players, events);

        assertEquals(8, state.totalRuns);
        assertEquals("1.0", state.getOversString());
        assertTrue(state.needsNewBowler);
        assertEquals(2L, state.strikerId); // Vikram on strike after over end swap
        assertEquals(1L, state.nonStrikerId);
        assertEquals(1, state.batterStatsMap.get(1L).runs);
        assertEquals(7, state.batterStatsMap.get(2L).runs);
        assertEquals(1, state.batterStatsMap.get(2L).fours);
        assertEquals(0, state.bowlerStatsMap.get(5L).maidens);

        // Over 2: Bowler 6 bowls a maiden!
        BallEventEntity chg = new BallEventEntity();
        chg.sequenceNumber = 7;
        chg.eventType = BallEventEntity.EVENT_CHANGE_BOWLER;
        chg.newPlayerId = 6L;
        events.add(chg);
        for (int i = 8; i <= 13; i++) {
            events.add(delivery(i, 0, false, BallEventEntity.EXTRA_NONE, 0));
        }

        state = MatchStateEngine.replay(match, innings, players, events);
        assertEquals("2.0", state.getOversString());
        assertTrue(state.isInningsOver);
        assertEquals(InningsState.END_OVERS_COMPLETED, state.inningsEndReason);
        assertEquals(1, state.bowlerStatsMap.get(6L).maidens);
    }

    @Test
    public void test1DRuleOnAndOff() {
        List<BallEventEntity> events = new ArrayList<>();
        events.add(delivery(1, 1, true, BallEventEntity.EXTRA_NONE, 0)); // 1D

        // Default: strikeChangesOn1D = false -> Aarav stays on strike
        match.houseRules.strikeChangesOn1D = false;
        InningsState s1 = MatchStateEngine.replay(match, innings, players, events);
        assertEquals(1L, s1.strikerId);
        assertEquals(1, s1.totalRuns);

        // Toggle on: strikeChangesOn1D = true -> Vikram comes on strike
        match.houseRules.strikeChangesOn1D = true;
        InningsState s2 = MatchStateEngine.replay(match, innings, players, events);
        assertEquals(2L, s2.strikerId);
    }

    @Test
    public void testWideAndNoBallRebowlAndFreeHit() {
        match.houseRules.wideRuns = 1;
        match.houseRules.wideRebowl = true;
        match.houseRules.noBallRuns = 1;
        match.houseRules.noBallRebowl = true;
        match.houseRules.freeHitEnabled = true;

        List<BallEventEntity> events = new ArrayList<>();
        events.add(delivery(1, 0, false, BallEventEntity.EXTRA_NO_BALL, 1)); // NB -> Free Hit next!
        events.add(delivery(2, 0, false, BallEventEntity.EXTRA_WIDE, 1));    // Wide on Free Hit -> Free Hit carries over!

        InningsState state = MatchStateEngine.replay(match, innings, players, events);
        assertEquals(2, state.totalRuns);
        assertEquals(0, state.legalBalls);
        assertTrue(state.isFreeHitNext);

        // Bowled on Free Hit -> should NOT be out!
        BallEventEntity bowledOnFreeHit = delivery(3, 0, false, BallEventEntity.EXTRA_NONE, 0);
        bowledOnFreeHit.isWicket = true;
        bowledOnFreeHit.wicketType = BallEventEntity.WICKET_BOWLED;
        events.add(bowledOnFreeHit);

        state = MatchStateEngine.replay(match, innings, players, events);
        assertEquals(0, state.wickets);
        assertEquals(1, state.legalBalls);
        assertFalse(state.isFreeHitNext);
    }

    @Test
    public void testRunOutAllowedOnFreeHit() {
        match.houseRules.freeHitEnabled = true;
        List<BallEventEntity> events = new ArrayList<>();
        events.add(delivery(1, 0, false, BallEventEntity.EXTRA_NO_BALL, 1));
        BallEventEntity runOut = delivery(2, 1, false, BallEventEntity.EXTRA_NONE, 0);
        runOut.isWicket = true;
        runOut.wicketType = BallEventEntity.WICKET_RUN_OUT;
        runOut.dismissedPlayerId = 1L;
        runOut.newPlayerId = 3L;
        events.add(runOut);

        InningsState state = MatchStateEngine.replay(match, innings, players, events);
        assertEquals(1, state.wickets);
        assertTrue(state.batterStatsMap.get(1L).isOut);
        assertEquals(0, state.bowlerStatsMap.get(5L).wickets); // Run out not credited to bowler
    }

    @Test
    public void testSixIsOutRule() {
        match.houseRules.sixIsOut = true;
        List<BallEventEntity> events = new ArrayList<>();
        events.add(delivery(1, 6, false, BallEventEntity.EXTRA_NONE, 0));

        InningsState state = MatchStateEngine.replay(match, innings, players, events);
        assertEquals(0, state.totalRuns);
        assertEquals(1, state.wickets);
        assertTrue(state.batterStatsMap.get(1L).isOut);
        assertEquals(BallEventEntity.WICKET_OUT_OF_BOUNDARY, state.batterStatsMap.get(1L).wicketType);
        assertTrue(state.needsNewBatter);
    }

    @Test
    public void testLastManBatting() {
        // Team A has 4 players (1, 2, 3, 4-Common). With lastManBatting = true, allOutWickets = 4.
        match.houseRules.lastManBatting = true;
        List<BallEventEntity> events = new ArrayList<>();

        // Wicket 1: Aarav out, Rohan (3) comes in
        BallEventEntity w1 = delivery(1, 0, false, BallEventEntity.EXTRA_NONE, 0);
        w1.isWicket = true;
        w1.wicketType = BallEventEntity.WICKET_BOWLED;
        w1.newPlayerId = 3L;
        events.add(w1);

        // Wicket 2: Rohan out, CommonSid (4) comes in
        BallEventEntity w2 = delivery(2, 0, false, BallEventEntity.EXTRA_NONE, 0);
        w2.isWicket = true;
        w2.wicketType = BallEventEntity.WICKET_CAUGHT;
        w2.newPlayerId = 4L;
        events.add(w2);

        // Wicket 3: CommonSid out -> only Vikram (2) left! Last man batting!
        BallEventEntity w3 = delivery(3, 0, false, BallEventEntity.EXTRA_NONE, 0);
        w3.isWicket = true;
        w3.wicketType = BallEventEntity.WICKET_ONE_TIP_ONE_HAND;
        events.add(w3);

        InningsState state = MatchStateEngine.replay(match, innings, players, events);
        assertEquals(3, state.wickets);
        assertFalse(state.isInningsOver);
        assertFalse(state.needsNewBatter);
        assertEquals(2L, state.strikerId);
        assertEquals(0L, state.nonStrikerId);

        // Wicket 4: Vikram out -> All Out!
        BallEventEntity w4 = delivery(4, 0, false, BallEventEntity.EXTRA_NONE, 0);
        w4.isWicket = true;
        w4.wicketType = BallEventEntity.WICKET_BOWLED;
        events.add(w4);

        state = MatchStateEngine.replay(match, innings, players, events);
        assertEquals(4, state.wickets);
        assertTrue(state.isInningsOver);
        assertEquals(InningsState.END_ALL_OUT, state.inningsEndReason);
    }

    @Test
    public void testUndoAndEditPastBallRecalculatesEverything() {
        List<BallEventEntity> events = new ArrayList<>();
        events.add(delivery(1, 1, false, BallEventEntity.EXTRA_NONE, 0)); // Aarav 1 -> Vikram on strike
        events.add(delivery(2, 4, false, BallEventEntity.EXTRA_NONE, 0)); // Vikram 4
        events.add(delivery(3, 2, false, BallEventEntity.EXTRA_NONE, 0)); // Vikram 2

        InningsState beforeEdit = MatchStateEngine.replay(match, innings, players, events);
        assertEquals(7, beforeEdit.totalRuns);
        assertEquals(1, beforeEdit.batterStatsMap.get(1L).runs);
        assertEquals(6, beforeEdit.batterStatsMap.get(2L).runs);

        // Edit ball #1 from 1 run to 2 runs -> Aarav stays on strike for balls #2 and #3!
        events.get(0).runsScored = 2;
        InningsState afterEdit = MatchStateEngine.replay(match, innings, players, events);
        assertEquals(8, afterEdit.totalRuns);
        assertEquals(8, afterEdit.batterStatsMap.get(1L).runs);
        assertEquals(0, afterEdit.batterStatsMap.get(2L).runs);

        // Undo last ball (ball #3)
        events.remove(events.size() - 1);
        InningsState afterUndo = MatchStateEngine.replay(match, innings, players, events);
        assertEquals(6, afterUndo.totalRuns);
        assertEquals("0.2", afterUndo.getOversString());
    }

    @Test
    public void testTargetAndRequiredRunRate() {
        InningsEntity inn2 = new InningsEntity(1, 2, "B", "A", 5, 6, 1, 25);
        List<BallEventEntity> events = new ArrayList<>();
        events.add(delivery(1, 4, false, BallEventEntity.EXTRA_NONE, 0));
        events.add(delivery(2, 6, false, BallEventEntity.EXTRA_NONE, 0));
        events.add(delivery(3, 3, false, BallEventEntity.EXTRA_NONE, 0));

        InningsState state = MatchStateEngine.replay(match, inn2, players, events);
        assertEquals(13, state.totalRuns);
        assertEquals(12, state.getRunsNeeded());
        assertEquals(9, state.getBallsRemaining()); // 12 - 3 = 9 balls
        assertEquals(8.0, state.getRequiredRunRate(), 0.01); // 12 runs in 1.5 overs = 8.0
    }

    @Test
    public void testProjectedScoreAndWinPercentage() {
        InningsEntity inn2 = new InningsEntity(1, 2, "B", "A", 5, 6, 1, 25);
        List<BallEventEntity> events = new ArrayList<>();
        events.add(delivery(1, 4, false, BallEventEntity.EXTRA_NONE, 0));
        events.add(delivery(2, 6, false, BallEventEntity.EXTRA_NONE, 0));
        events.add(delivery(3, 3, false, BallEventEntity.EXTRA_NONE, 0));

        InningsState state = MatchStateEngine.replay(match, inn2, players, events);

        // Projected score check (13 runs in 3 balls = 26 RPO -> remaining 9 balls at 26 RPO = 39 more runs -> proj 52)
        assertEquals(52, state.getProjectedScoreAtCrr());
        assertEquals(22, state.getProjectedScoreAtRpo(6.0));

        // Win percentage check (Need 12 off 9 balls with 3 wickets remaining)
        int batWin = state.getBattingWinPercentage();
        int bowlWin = state.getBowlingWinPercentage();
        assertEquals(100, batWin + bowlWin);
        assertTrue(batWin >= 1 && batWin <= 99);
    }
}

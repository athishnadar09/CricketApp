package com.gullycricket.scorer.scoring;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.gullycricket.scorer.data.entity.BallEventEntity;
import com.gullycricket.scorer.data.entity.InningsEntity;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.entity.MatchPlayerEntity;
import com.gullycricket.scorer.data.model.MatchPlayerWithDetails;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManOfTheMatchCalculatorTest {

    private MatchPlayerWithDetails makePlayer(long id, String name, String side) {
        MatchPlayerWithDetails p = new MatchPlayerWithDetails();
        p.matchPlayerId = id;
        p.matchId = 1L;
        p.playerId = id;
        p.playerName = name;
        p.teamSide = side;
        return p;
    }

    private BallEventEntity delivery(long innId, int seq, long striker, long nonStriker, long bowler, int runs) {
        BallEventEntity ev = new BallEventEntity();
        ev.inningsId = innId;
        ev.sequenceNumber = seq;
        ev.eventType = BallEventEntity.EVENT_DELIVERY;
        ev.strikerId = striker;
        ev.nonStrikerId = nonStriker;
        ev.bowlerId = bowler;
        ev.runsScored = runs;
        ev.extraType = BallEventEntity.EXTRA_NONE;
        return ev;
    }

    @Test
    public void testBattingBowlingFieldingAndWinningBonus() {
        MatchEntity match = new MatchEntity();
        match.totalOvers = 2;
        match.ballsPerOver = 6;
        match.status = MatchEntity.STATUS_COMPLETED;

        // Team A: p1, p2; Team B: p3, p4
        List<MatchPlayerWithDetails> players = Arrays.asList(
                makePlayer(1, "Aarav", MatchPlayerEntity.SIDE_A),
                makePlayer(2, "Vikram", MatchPlayerEntity.SIDE_A),
                makePlayer(3, "Rohan", MatchPlayerEntity.SIDE_B),
                makePlayer(4, "Kabir", MatchPlayerEntity.SIDE_B)
        );

        InningsEntity inn1 = new InningsEntity(1, 1, MatchEntity.TEAM_A, MatchEntity.TEAM_B, 1, 2, 3, 0);
        inn1.id = 10;
        List<BallEventEntity> ev1 = new ArrayList<>();
        // Aarav hits 4x6 + 1x4 = 28 runs in 5 balls (gets 25-run bonus!), then caught by Kabir off Rohan
        ev1.add(delivery(10, 1, 1, 2, 3, 6));
        ev1.add(delivery(10, 2, 1, 2, 3, 6));
        ev1.add(delivery(10, 3, 1, 2, 3, 6));
        ev1.add(delivery(10, 4, 1, 2, 3, 6));
        ev1.add(delivery(10, 5, 1, 2, 3, 4));
        BallEventEntity wkt = delivery(10, 6, 1, 2, 3, 0);
        wkt.isWicket = true;
        wkt.wicketType = BallEventEntity.WICKET_CAUGHT;
        wkt.dismissedPlayerId = 1;
        wkt.fielderId = 4;
        ev1.add(wkt);

        InningsEntity inn2 = new InningsEntity(1, 2, MatchEntity.TEAM_B, MatchEntity.TEAM_A, 3, 4, 1, 29);
        inn2.id = 20;
        List<BallEventEntity> ev2 = new ArrayList<>();
        // Aarav bowls a maiden over (6 dot balls) -> +10 maiden bonus!
        for (int i = 1; i <= 6; i++) {
            ev2.add(delivery(20, i, 3, 4, 1, 0));
        }

        Map<Long, List<BallEventEntity>> map = new HashMap<>();
        map.put(10L, ev1);
        map.put(20L, ev2);

        List<ManOfTheMatchCalculator.PlayerScore> ranked =
                ManOfTheMatchCalculator.calculate(match, players, Arrays.asList(inn1, inn2), map);

        ManOfTheMatchCalculator.PlayerScore aarav = ranked.stream().filter(p -> p.playerId == 1).findFirst().orElse(null);
        ManOfTheMatchCalculator.PlayerScore rohan = ranked.stream().filter(p -> p.playerId == 3).findFirst().orElse(null);
        ManOfTheMatchCalculator.PlayerScore kabir = ranked.stream().filter(p -> p.playerId == 4).findFirst().orElse(null);

        assertNotNull(aarav);
        // Bat: 28 runs + 1*1 (4) + 4*2 (6s) + 10 (>=25) = 47
        assertEquals(47, aarav.battingPoints);
        // Bowl: 1 maiden = 10
        assertEquals(10, aarav.bowlingPoints);
        // Winning team bonus (Team A won 28 vs 0): +10
        assertEquals(10, aarav.winningBonus);
        assertEquals(67, aarav.totalPoints);

        assertNotNull(rohan);
        // Bowl: 1 wicket = 20, losing team = 0
        assertEquals(20, rohan.bowlingPoints);
        assertEquals(0, rohan.winningBonus);

        assertNotNull(kabir);
        // Field: 1 catch = 10
        assertEquals(10, kabir.fieldingPoints);
    }

    @Test
    public void testCommonPlayerCombinedWithNoWinningBonus() {
        MatchEntity match = new MatchEntity();
        match.totalOvers = 2;
        match.ballsPerOver = 6;
        match.status = MatchEntity.STATUS_COMPLETED;

        List<MatchPlayerWithDetails> players = Arrays.asList(
                makePlayer(1, "CommonStar", MatchPlayerEntity.SIDE_COMMON),
                makePlayer(2, "PlayerA", MatchPlayerEntity.SIDE_A),
                makePlayer(3, "PlayerB", MatchPlayerEntity.SIDE_B)
        );

        // Inn 1: Team A bats (CommonStar bats 15 runs)
        InningsEntity inn1 = new InningsEntity(1, 1, MatchEntity.TEAM_A, MatchEntity.TEAM_B, 1, 2, 3, 0);
        inn1.id = 10;
        List<BallEventEntity> ev1 = Arrays.asList(
                delivery(10, 1, 1, 2, 3, 6),
                delivery(10, 2, 1, 2, 3, 6),
                delivery(10, 3, 1, 2, 3, 3)
        );

        // Inn 2: Team B bats (CommonStar bats 10 runs -> combined 25 runs!)
        InningsEntity inn2 = new InningsEntity(1, 2, MatchEntity.TEAM_B, MatchEntity.TEAM_A, 1, 3, 2, 16);
        inn2.id = 20;
        List<BallEventEntity> ev2 = Arrays.asList(
                delivery(20, 1, 1, 3, 2, 6),
                delivery(20, 2, 1, 3, 2, 4)
        );

        Map<Long, List<BallEventEntity>> map = new HashMap<>();
        map.put(10L, ev1);
        map.put(20L, ev2);

        List<ManOfTheMatchCalculator.PlayerScore> ranked =
                ManOfTheMatchCalculator.calculate(match, players, Arrays.asList(inn1, inn2), map);

        ManOfTheMatchCalculator.PlayerScore common = ranked.stream().filter(p -> p.playerId == 1).findFirst().orElse(null);
        assertNotNull(common);
        assertTrue(common.isCommon);
        // Combined: 25 runs, 1 four (+1), 3 sixes (+6), >=25 bonus (+10) = 42
        assertEquals(25, common.runs);
        assertEquals(42, common.battingPoints);
        // NO winning-team bonus for common player!
        assertEquals(0, common.winningBonus);
        assertEquals(42, common.totalPoints);
    }

    @Test
    public void testOverrideWinner() {
        MatchEntity match = new MatchEntity();
        match.manOfTheMatchOverridePlayerId = 2L;

        ManOfTheMatchCalculator.PlayerScore p1 = new ManOfTheMatchCalculator.PlayerScore(1, "Top", MatchPlayerEntity.SIDE_A);
        p1.totalPoints = 50;
        ManOfTheMatchCalculator.PlayerScore p2 = new ManOfTheMatchCalculator.PlayerScore(2, "Chosen", MatchPlayerEntity.SIDE_B);
        p2.totalPoints = 20;

        List<ManOfTheMatchCalculator.PlayerScore> ranked = Arrays.asList(p1, p2);
        assertTrue(ManOfTheMatchCalculator.isOverridden(match, ranked));
        assertEquals(2L, ManOfTheMatchCalculator.resolveWinner(match, ranked).playerId);

        match.manOfTheMatchOverridePlayerId = 0L;
        assertFalse(ManOfTheMatchCalculator.isOverridden(match, ranked));
        assertEquals(1L, ManOfTheMatchCalculator.resolveWinner(match, ranked).playerId);
    }

    @Test
    public void testThreeWicketBonus() {
        MatchEntity match = new MatchEntity();
        match.totalOvers = 2;
        match.ballsPerOver = 6;
        match.status = MatchEntity.STATUS_COMPLETED;

        List<MatchPlayerWithDetails> players = Arrays.asList(
                makePlayer(1, "B1", MatchPlayerEntity.SIDE_A),
                makePlayer(2, "B2", MatchPlayerEntity.SIDE_A),
                makePlayer(3, "B3", MatchPlayerEntity.SIDE_A),
                makePlayer(4, "B4", MatchPlayerEntity.SIDE_A),
                makePlayer(5, "Bowler", MatchPlayerEntity.SIDE_B)
        );

        InningsEntity inn1 = new InningsEntity(1, 1, MatchEntity.TEAM_A, MatchEntity.TEAM_B, 1, 2, 5, 0);
        inn1.id = 10;
        List<BallEventEntity> ev1 = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            BallEventEntity w = delivery(10, i, i, 4, 5, 0);
            w.isWicket = true;
            w.wicketType = BallEventEntity.WICKET_BOWLED;
            w.dismissedPlayerId = i;
            w.newPlayerId = i + 1;
            ev1.add(w);
        }

        Map<Long, List<BallEventEntity>> map = new HashMap<>();
        map.put(10L, ev1);

        List<ManOfTheMatchCalculator.PlayerScore> ranked =
                ManOfTheMatchCalculator.calculate(match, players, Arrays.asList(inn1), map);

        ManOfTheMatchCalculator.PlayerScore bowler = ranked.stream().filter(p -> p.playerId == 5).findFirst().orElse(null);
        assertNotNull(bowler);
        // 3 wickets * 20 + 10 (3-wicket bonus) = 70
        assertEquals(3, bowler.wickets);
        assertEquals(70, bowler.bowlingPoints);
    }
}

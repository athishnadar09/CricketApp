package com.gullycricket.scorer.scoring;

import com.gullycricket.scorer.data.entity.BallEventEntity;
import com.gullycricket.scorer.data.entity.InningsEntity;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.entity.MatchPlayerEntity;
import com.gullycricket.scorer.data.model.HouseRules;
import com.gullycricket.scorer.data.model.MatchPlayerWithDetails;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ManOfTheMatchCalculator {

    public static class PlayerScore {
        public long playerId;
        public String playerName;
        public String teamSide;
        public boolean isCommon;

        public int runs;
        public int fours;
        public int sixes;
        public int wickets;
        public int maidens;
        public int catches;
        public int stumpings;
        public int runOuts;

        public int battingPoints;
        public int bowlingPoints;
        public int fieldingPoints;
        public int winningBonus;
        public int totalPoints;

        public PlayerScore(long playerId, String playerName, String teamSide) {
            this.playerId = playerId;
            this.playerName = playerName;
            this.teamSide = teamSide != null ? teamSide : MatchPlayerEntity.SIDE_A;
            this.isCommon = MatchPlayerEntity.SIDE_COMMON.equals(this.teamSide);
        }

        public String getBreakdownText() {
            List<String> parts = new ArrayList<>();
            if (battingPoints > 0) parts.add("Bat " + battingPoints);
            if (bowlingPoints > 0) parts.add("Bowl " + bowlingPoints);
            if (fieldingPoints > 0) parts.add("Field " + fieldingPoints);
            if (winningBonus > 0) parts.add("Win +" + winningBonus);
            if (isCommon) parts.add("Common");
            if (parts.isEmpty()) return "0 pts";
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < parts.size(); i++) {
                if (i > 0) sb.append(" • ");
                sb.append(parts.get(i));
            }
            return sb.toString();
        }

        public String getStatsSummary() {
            List<String> parts = new ArrayList<>();
            if (runs > 0 || fours > 0 || sixes > 0) {
                parts.add(String.format(Locale.US, "%dR", runs));
            }
            if (wickets > 0 || maidens > 0) {
                parts.add(String.format(Locale.US, "%dW", wickets));
            }
            int fieldCount = catches + stumpings + runOuts;
            if (fieldCount > 0) {
                parts.add(String.format(Locale.US, "%dF", fieldCount));
            }
            if (parts.isEmpty()) return "";
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < parts.size(); i++) {
                if (i > 0) sb.append(" ");
                sb.append(parts.get(i));
            }
            return sb.toString();
        }
    }

    public static List<PlayerScore> calculate(MatchEntity match,
                                              List<MatchPlayerWithDetails> players,
                                              List<InningsEntity> inningsList,
                                              Map<Long, List<BallEventEntity>> eventsByInningsId) {
        if (match == null || players == null || players.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, PlayerScore> scoreMap = new HashMap<>();
        for (MatchPlayerWithDetails p : players) {
            scoreMap.put(p.playerId, new PlayerScore(p.playerId, p.playerName, p.teamSide));
        }

        InningsState state1 = null;
        InningsState state2 = null;
        String bat1Team = null;
        String bat2Team = null;

        if (inningsList != null) {
            for (InningsEntity inn : inningsList) {
                List<BallEventEntity> events = eventsByInningsId != null
                        ? eventsByInningsId.get(inn.id)
                        : Collections.emptyList();
                InningsState state = MatchStateEngine.replay(match, inn, players, events);

                if (inn.inningsNumber == 1) {
                    state1 = state;
                    bat1Team = inn.battingTeam;
                } else if (inn.inningsNumber == 2) {
                    state2 = state;
                    bat2Team = inn.battingTeam;
                }

                // Combine batting stats across innings (handles COMMON players playing for both teams)
                for (BatterStats bs : state.battingOrder) {
                    if (!bs.hasBatted) continue;
                    PlayerScore ps = scoreMap.computeIfAbsent(
                            bs.playerId, k -> new PlayerScore(bs.playerId, bs.playerName, MatchPlayerEntity.SIDE_A));
                    ps.runs += bs.runs;
                    ps.fours += bs.fours;
                    ps.sixes += bs.sixes;
                }

                // Combine bowling stats across innings
                for (BowlerStats bws : state.bowlingOrder) {
                    if (bws.legalBallsBowled == 0 && bws.runsConceded == 0 && bws.wickets == 0) continue;
                    PlayerScore ps = scoreMap.computeIfAbsent(
                            bws.playerId, k -> new PlayerScore(bws.playerId, bws.playerName, MatchPlayerEntity.SIDE_A));
                    ps.wickets += bws.wickets;
                    ps.maidens += bws.maidens;
                }

                // Tally fielding events directly from ball-by-ball data
                accumulateFieldingEvents(match, events, state, scoreMap);
            }
        }

        // Determine winning team (null if match incomplete or tied)
        String winningTeam = null;
        if (MatchEntity.STATUS_COMPLETED.equals(match.status) && state1 != null && state2 != null) {
            if (state2.totalRuns > state1.totalRuns) {
                winningTeam = bat2Team;
            } else if (state1.totalRuns > state2.totalRuns) {
                winningTeam = bat1Team;
            }
        }

        // Apply scoring formula
        List<PlayerScore> ranked = new ArrayList<>(scoreMap.values());
        for (PlayerScore ps : ranked) {
            // Batting: 1 pt per run, +1 per four, +2 per six, +10 for 25 runs
            ps.battingPoints = ps.runs
                    + ps.fours
                    + (ps.sixes * 2)
                    + (ps.runs >= 25 ? 10 : 0);

            // Bowling: 20 pts per wicket, +10 per maiden, +10 for 3 wickets
            ps.bowlingPoints = (ps.wickets * 20)
                    + (ps.maidens * 10)
                    + (ps.wickets >= 3 ? 10 : 0);

            // Fielding: 10 pts per catch, stumping or run out
            ps.fieldingPoints = (ps.catches + ps.stumpings + ps.runOuts) * 10;

            // +10 for players on the winning team (common players get NO winning-team bonus)
            ps.winningBonus = (!ps.isCommon && winningTeam != null && winningTeam.equals(ps.teamSide)) ? 10 : 0;

            ps.totalPoints = ps.battingPoints + ps.bowlingPoints + ps.fieldingPoints + ps.winningBonus;
        }

        Collections.sort(ranked, (a, b) -> {
            int cmp = Integer.compare(b.totalPoints, a.totalPoints);
            if (cmp != 0) return cmp;
            int impactA = a.wickets * 20 + a.runs;
            int impactB = b.wickets * 20 + b.runs;
            cmp = Integer.compare(impactB, impactA);
            if (cmp != 0) return cmp;
            return a.playerName.compareToIgnoreCase(b.playerName);
        });

        return ranked;
    }

    private static void accumulateFieldingEvents(MatchEntity match,
                                                 List<BallEventEntity> events,
                                                 InningsState state,
                                                 Map<Long, PlayerScore> scoreMap) {
        if (events == null || events.isEmpty()) return;
        HouseRules rules = match.houseRules != null ? match.houseRules : new HouseRules();
        boolean isFreeHit = false;

        for (BallEventEntity ev : events) {
            String type = ev.eventType != null ? ev.eventType : BallEventEntity.EVENT_DELIVERY;
            if (!BallEventEntity.EVENT_DELIVERY.equals(type)) continue;

            String extraType = ev.extraType != null ? ev.extraType : BallEventEntity.EXTRA_NONE;
            boolean nextFreeHit;
            if (BallEventEntity.EXTRA_WIDE.equals(extraType)) {
                nextFreeHit = isFreeHit;
            } else if (BallEventEntity.EXTRA_NO_BALL.equals(extraType)) {
                nextFreeHit = rules.freeHitEnabled;
            } else {
                nextFreeHit = false;
            }

            boolean countsAsWicket = ev.isWicket;
            if (countsAsWicket && isFreeHit && !BallEventEntity.WICKET_RUN_OUT.equals(ev.wicketType)) {
                countsAsWicket = false;
            }

            if (countsAsWicket && ev.fielderId > 0 && ev.wicketType != null) {
                PlayerScore fielder = scoreMap.get(ev.fielderId);
                if (fielder != null) {
                    switch (ev.wicketType) {
                        case BallEventEntity.WICKET_CAUGHT:
                        case BallEventEntity.WICKET_ONE_TIP_ONE_HAND:
                            fielder.catches++;
                            break;
                        case BallEventEntity.WICKET_STUMPED:
                            fielder.stumpings++;
                            break;
                        case BallEventEntity.WICKET_RUN_OUT:
                            fielder.runOuts++;
                            break;
                        default:
                            break;
                    }
                }
            }

            isFreeHit = nextFreeHit;
        }
    }

    public static PlayerScore resolveWinner(MatchEntity match, List<PlayerScore> ranked) {
        if (ranked == null || ranked.isEmpty()) return null;
        if (match != null && match.manOfTheMatchOverridePlayerId > 0) {
            for (PlayerScore ps : ranked) {
                if (ps.playerId == match.manOfTheMatchOverridePlayerId) {
                    return ps;
                }
            }
        }
        return ranked.get(0);
    }

    public static boolean isOverridden(MatchEntity match, List<PlayerScore> ranked) {
        if (match == null || match.manOfTheMatchOverridePlayerId <= 0 || ranked == null) return false;
        for (PlayerScore ps : ranked) {
            if (ps.playerId == match.manOfTheMatchOverridePlayerId) return true;
        }
        return false;
    }
}

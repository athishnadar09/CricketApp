package com.gullycricket.scorer.scoring;

import com.gullycricket.scorer.data.entity.BallEventEntity;
import com.gullycricket.scorer.data.entity.InningsEntity;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.model.HouseRules;
import com.gullycricket.scorer.data.model.MatchPlayerWithDetails;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MatchStateEngine {

    public static InningsState replay(MatchEntity match,
                                      InningsEntity innings,
                                      List<MatchPlayerWithDetails> players,
                                      List<BallEventEntity> events) {
        InningsState state = new InningsState();
        int bpo = match.ballsPerOver > 0 ? match.ballsPerOver : 6;
        state.ballsPerOver = bpo;
        state.totalOvers = match.totalOvers;
        state.targetRuns = innings.targetRuns;

        HouseRules rules = match.houseRules != null ? match.houseRules : new HouseRules();

        Map<Long, String> playerNames = new HashMap<>();
        int battingRosterCount = 0;
        if (players != null) {
            for (MatchPlayerWithDetails p : players) {
                playerNames.put(p.playerId, p.playerName);
                if (p.playsForTeam(innings.battingTeam)) {
                    battingRosterCount++;
                    BatterStats bs = new BatterStats(p.playerId, p.playerName);
                    state.batterStatsMap.put(p.playerId, bs);
                    state.battingOrder.add(bs);
                }
                if (p.playsForTeam(innings.bowlingTeam)) {
                    BowlerStats bws = new BowlerStats(p.playerId, p.playerName);
                    state.bowlerStatsMap.put(p.playerId, bws);
                }
            }
        }

        int allOutWickets = rules.lastManBatting
                ? Math.max(1, battingRosterCount)
                : Math.max(1, battingRosterCount - 1);

        state.strikerId = innings.openingStrikerId;
        state.nonStrikerId = innings.openingNonStrikerId;
        state.currentBowlerId = innings.openingBowlerId;

        markHasBatted(state, playerNames, state.strikerId);
        markHasBatted(state, playerNames, state.nonStrikerId);
        ensureBowler(state, playerNames, state.currentBowlerId);

        int currentOverBowlerRuns = 0;
        int currentOverLegalBalls = 0;

        if (events != null) {
            for (BallEventEntity ev : events) {
                if (state.isInningsOver) {
                    break;
                }

                String type = ev.eventType != null ? ev.eventType : BallEventEntity.EVENT_DELIVERY;

                if (BallEventEntity.EVENT_SWAP_STRIKE.equals(type)) {
                    if (state.nonStrikerId != 0) {
                        long tmp = state.strikerId;
                        state.strikerId = state.nonStrikerId;
                        state.nonStrikerId = tmp;
                    }
                    continue;
                }

                if (BallEventEntity.EVENT_CHANGE_BOWLER.equals(type)) {
                    if (ev.newPlayerId != 0) {
                        state.currentBowlerId = ev.newPlayerId;
                        ensureBowler(state, playerNames, state.currentBowlerId);
                        state.needsNewBowler = false;
                    }
                    continue;
                }

                if (BallEventEntity.EVENT_NEW_BATTER.equals(type)) {
                    if (ev.newPlayerId != 0) {
                        if (state.strikerId == 0) {
                            state.strikerId = ev.newPlayerId;
                        } else if (state.nonStrikerId == 0) {
                            state.nonStrikerId = ev.newPlayerId;
                        } else if (ev.dismissedPlayerId == state.nonStrikerId) {
                            state.nonStrikerId = ev.newPlayerId;
                        } else {
                            state.strikerId = ev.newPlayerId;
                        }
                        markHasBatted(state, playerNames, ev.newPlayerId);
                        state.needsNewBatter = false;
                    }
                    continue;
                }

                if (BallEventEntity.EVENT_RETIRE_BATTER.equals(type)) {
                    long retiringId = ev.dismissedPlayerId != 0 ? ev.dismissedPlayerId : state.strikerId;
                    BatterStats retiring = state.batterStatsMap.get(retiringId);
                    if (retiring != null) {
                        retiring.isRetired = true;
                    }
                    if (retiringId == state.strikerId) {
                        state.strikerId = ev.newPlayerId;
                    } else if (retiringId == state.nonStrikerId) {
                        state.nonStrikerId = ev.newPlayerId;
                    }
                    if (ev.newPlayerId != 0) {
                        markHasBatted(state, playerNames, ev.newPlayerId);
                        state.needsNewBatter = false;
                    } else {
                        state.needsNewBatter = true;
                    }
                    continue;
                }

                // EVENT_DELIVERY
                if (state.strikerId == 0 && state.nonStrikerId != 0) {
                    state.strikerId = state.nonStrikerId;
                    state.nonStrikerId = 0;
                }
                if (state.needsNewBowler && ev.bowlerId != 0 && ev.bowlerId != state.currentBowlerId) {
                    state.currentBowlerId = ev.bowlerId;
                    ensureBowler(state, playerNames, state.currentBowlerId);
                    state.needsNewBowler = false;
                }

                BatterStats striker = ensureBatter(state, playerNames, state.strikerId);
                BowlerStats bowler = ensureBowler(state, playerNames, state.currentBowlerId);

                String extraType = ev.extraType != null ? ev.extraType : BallEventEntity.EXTRA_NONE;
                boolean isFreeHitCurrent = state.isFreeHitNext;
                boolean effectiveSixIsOut = rules.sixIsOut
                        && !ev.isDeclared
                        && BallEventEntity.EXTRA_NONE.equals(extraType)
                        && ev.runsScored == 6;

                int batRuns = 0;
                int teamRuns = 0;
                int bowlerRuns = 0;
                boolean isLegalBall = true;
                boolean countsAsBallFaced = true;
                boolean nextFreeHit = false;

                if (BallEventEntity.EXTRA_WIDE.equals(extraType)) {
                    int penalty = ev.extraRuns > 0 ? ev.extraRuns : rules.wideRuns;
                    teamRuns = penalty + ev.runsScored;
                    bowlerRuns = teamRuns;
                    state.extrasWide += teamRuns;
                    isLegalBall = !rules.wideRebowl;
                    countsAsBallFaced = false;
                    nextFreeHit = isFreeHitCurrent;
                } else if (BallEventEntity.EXTRA_NO_BALL.equals(extraType)) {
                    int penalty = ev.extraRuns > 0 ? ev.extraRuns : rules.noBallRuns;
                    batRuns = ev.runsScored;
                    teamRuns = penalty + batRuns;
                    bowlerRuns = teamRuns;
                    state.extrasNoBall += penalty;
                    isLegalBall = !rules.noBallRebowl;
                    countsAsBallFaced = true;
                    nextFreeHit = rules.freeHitEnabled;
                } else if (BallEventEntity.EXTRA_BYE.equals(extraType)) {
                    teamRuns = ev.runsScored;
                    state.extrasBye += teamRuns;
                    bowlerRuns = 0;
                    isLegalBall = true;
                    countsAsBallFaced = true;
                    nextFreeHit = false;
                } else {
                    // EXTRA_NONE
                    if (effectiveSixIsOut) {
                        batRuns = 0;
                        teamRuns = 0;
                        bowlerRuns = 0;
                    } else {
                        batRuns = ev.runsScored;
                        teamRuns = batRuns;
                        bowlerRuns = batRuns;
                    }
                    isLegalBall = true;
                    countsAsBallFaced = true;
                    nextFreeHit = false;
                }

                state.totalRuns += teamRuns;
                currentOverBowlerRuns += bowlerRuns;

                if (striker != null) {
                    striker.hasBatted = true;
                    striker.runs += batRuns;
                    if (countsAsBallFaced) {
                        striker.ballsFaced++;
                    }
                    if (!ev.isDeclared) {
                        if (batRuns == 4) striker.fours++;
                        if (batRuns == 6) striker.sixes++;
                    }
                }

                if (bowler != null) {
                    bowler.runsConceded += bowlerRuns;
                    if (isLegalBall) {
                        bowler.legalBallsBowled++;
                    }
                }

                if (isLegalBall) {
                    state.legalBalls++;
                    currentOverLegalBalls++;
                }

                // Wicket check
                boolean effectiveIsWicket = ev.isWicket || effectiveSixIsOut;
                String effectiveWicketType = effectiveSixIsOut
                        ? BallEventEntity.WICKET_OUT_OF_BOUNDARY
                        : ev.wicketType;

                if (effectiveIsWicket && isFreeHitCurrent
                        && !BallEventEntity.WICKET_RUN_OUT.equals(effectiveWicketType)) {
                    // On a free hit, only Run Out is allowed
                    effectiveIsWicket = false;
                }

                if (effectiveIsWicket) {
                    state.wickets++;
                    long outId = ev.dismissedPlayerId != 0 ? ev.dismissedPlayerId : state.strikerId;
                    BatterStats outBatter = state.batterStatsMap.get(outId);
                    if (outBatter != null) {
                        outBatter.isOut = true;
                        outBatter.wicketType = effectiveWicketType;
                        outBatter.dismissedByBowlerName = bowler != null ? bowler.playerName : "";
                    }
                    if (bowler != null && isBowlerCreditedWicket(effectiveWicketType)) {
                        bowler.wickets++;
                    }
                    String outName = outBatter != null ? outBatter.playerName : "Batter";
                    state.fallOfWickets.add(new FallOfWicket(state.wickets, state.totalRuns, state.getOversString(), outName));

                    if (state.wickets >= allOutWickets) {
                        state.isInningsOver = true;
                        state.inningsEndReason = InningsState.END_ALL_OUT;
                    } else if (rules.lastManBatting && state.wickets == battingRosterCount - 1) {
                        // Last man batting: keep remaining batter as striker, no non-striker
                        if (outId == state.strikerId) {
                            state.strikerId = state.nonStrikerId;
                        }
                        state.nonStrikerId = 0;
                        state.needsNewBatter = false;
                    } else {
                        if (outId == state.strikerId) {
                            state.strikerId = ev.newPlayerId;
                        } else if (outId == state.nonStrikerId) {
                            state.nonStrikerId = ev.newPlayerId;
                        }
                        if (ev.newPlayerId != 0) {
                            markHasBatted(state, playerNames, ev.newPlayerId);
                            state.needsNewBatter = false;
                        } else {
                            state.needsNewBatter = true;
                        }
                    }
                }

                // Ball summary chip
                int overNum = (state.legalBalls == 0) ? 1 : ((state.legalBalls - (isLegalBall ? 1 : 0)) / bpo) + 1;
                int ballInOver = isLegalBall ? ((state.legalBalls - 1) % bpo) + 1 : 0;
                String chip = buildBallChip(ev, extraType, effectiveIsWicket, effectiveSixIsOut);
                boolean isBoundary = !ev.isDeclared && (batRuns == 4 || batRuns == 6);
                BallSummary summary = new BallSummary(ev, overNum, ballInOver, chip, isLegalBall, effectiveIsWicket, isBoundary);
                state.allDeliveries.add(summary);
                state.currentOverBalls.add(summary);

                // Strike rotation on runs
                if (!state.isInningsOver && state.nonStrikerId != 0) {
                    boolean rotateOnRuns;
                    if (ev.isDeclared && ev.runsScored == 1) {
                        rotateOnRuns = rules.strikeChangesOn1D;
                    } else if (ev.isDeclared && ev.runsScored == 2) {
                        rotateOnRuns = false;
                    } else {
                        rotateOnRuns = (ev.runsScored % 2 == 1);
                    }
                    if (rotateOnRuns) {
                        long tmp = state.strikerId;
                        state.strikerId = state.nonStrikerId;
                        state.nonStrikerId = tmp;
                    }
                }

                state.isFreeHitNext = nextFreeHit;

                // Target chased check
                if (state.targetRuns > 0 && state.totalRuns >= state.targetRuns) {
                    state.isInningsOver = true;
                    state.inningsEndReason = InningsState.END_TARGET_CHASED;
                }

                // End of over check
                if (isLegalBall && currentOverLegalBalls == bpo) {
                    if (bowler != null && currentOverBowlerRuns == 0) {
                        bowler.maidens++;
                    }
                    currentOverBowlerRuns = 0;
                    currentOverLegalBalls = 0;

                    if (!state.isInningsOver) {
                        if (state.nonStrikerId != 0) {
                            long tmp = state.strikerId;
                            state.strikerId = state.nonStrikerId;
                            state.nonStrikerId = tmp;
                        }
                        if (state.legalBalls >= match.totalOvers * bpo) {
                            state.isInningsOver = true;
                            state.inningsEndReason = InningsState.END_OVERS_COMPLETED;
                        } else {
                            state.needsNewBowler = true;
                            state.currentOverBalls.clear();
                        }
                    }
                }
            }
        }

        return state;
    }

    private static boolean isBowlerCreditedWicket(String wicketType) {
        if (wicketType == null) return false;
        switch (wicketType) {
            case BallEventEntity.WICKET_BOWLED:
            case BallEventEntity.WICKET_CAUGHT:
            case BallEventEntity.WICKET_STUMPED:
            case BallEventEntity.WICKET_HIT_WICKET:
            case BallEventEntity.WICKET_ONE_TIP_ONE_HAND:
                return true;
            default:
                return false;
        }
    }

    private static String buildBallChip(BallEventEntity ev,
                                        String extraType,
                                        boolean isWicket,
                                        boolean effectiveSixIsOut) {
        if (effectiveSixIsOut) {
            return "6=W";
        }
        String prefix = "";
        if (BallEventEntity.EXTRA_WIDE.equals(extraType)) {
            prefix = ev.runsScored > 0 ? "Wd+" + ev.runsScored : "Wd";
        } else if (BallEventEntity.EXTRA_NO_BALL.equals(extraType)) {
            prefix = ev.runsScored > 0 ? "NB+" + ev.runsScored : "NB";
        } else if (BallEventEntity.EXTRA_BYE.equals(extraType)) {
            prefix = "B" + ev.runsScored;
        } else if (ev.isDeclared) {
            prefix = ev.runsScored + "D";
        } else {
            prefix = String.valueOf(ev.runsScored);
        }

        if (isWicket) {
            if ("0".equals(prefix)) return "W";
            return prefix + "+W";
        }
        return prefix;
    }

    private static BatterStats ensureBatter(InningsState state, Map<Long, String> names, long playerId) {
        if (playerId <= 0) return null;
        BatterStats bs = state.batterStatsMap.get(playerId);
        if (bs == null) {
            String name = names.containsKey(playerId) ? names.get(playerId) : "Batter " + playerId;
            bs = new BatterStats(playerId, name);
            state.batterStatsMap.put(playerId, bs);
            state.battingOrder.add(bs);
        }
        return bs;
    }

    private static void markHasBatted(InningsState state, Map<Long, String> names, long playerId) {
        BatterStats bs = ensureBatter(state, names, playerId);
        if (bs != null) {
            bs.hasBatted = true;
        }
    }

    private static BowlerStats ensureBowler(InningsState state, Map<Long, String> names, long playerId) {
        if (playerId <= 0) return null;
        BowlerStats bws = state.bowlerStatsMap.get(playerId);
        if (bws == null) {
            String name = names.containsKey(playerId) ? names.get(playerId) : "Bowler " + playerId;
            bws = new BowlerStats(playerId, name);
            state.bowlerStatsMap.put(playerId, bws);
        }
        if (!state.bowlingOrder.contains(bws)) {
            state.bowlingOrder.add(bws);
        }
        return bws;
    }

    public static String computeMatchResult(MatchEntity match,
                                            InningsState inn1,
                                            InningsState inn2,
                                            String battingFirstName,
                                            String battingSecondName,
                                            int battingSecondRosterCount) {
        if (inn1 == null || inn2 == null) return "";
        if (inn2.totalRuns > inn1.totalRuns) {
            int maxWickets = match.houseRules != null && match.houseRules.lastManBatting
                    ? Math.max(1, battingSecondRosterCount)
                    : Math.max(1, battingSecondRosterCount - 1);
            int wicketsLeft = Math.max(1, maxWickets - inn2.wickets);
            return battingSecondName + " won by " + wicketsLeft + (wicketsLeft == 1 ? " wicket" : " wickets");
        } else if (inn1.totalRuns > inn2.totalRuns) {
            int margin = inn1.totalRuns - inn2.totalRuns;
            return battingFirstName + " won by " + margin + (margin == 1 ? " run" : " runs");
        } else {
            return "Match Tied!";
        }
    }
}

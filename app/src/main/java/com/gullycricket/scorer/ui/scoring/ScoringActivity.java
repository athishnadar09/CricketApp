package com.gullycricket.scorer.ui.scoring;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;

import com.gullycricket.scorer.R;
import com.gullycricket.scorer.data.entity.BallEventEntity;
import com.gullycricket.scorer.data.entity.InningsEntity;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.entity.MatchPlayerEntity;
import com.gullycricket.scorer.data.model.HouseRules;
import com.gullycricket.scorer.data.model.MatchPlayerWithDetails;
import com.gullycricket.scorer.data.repo.CricketRepository;
import com.gullycricket.scorer.databinding.ActivityScoringBinding;
import com.gullycricket.scorer.scoring.BallSummary;
import com.gullycricket.scorer.scoring.BatterStats;
import com.gullycricket.scorer.scoring.BowlerStats;
import com.gullycricket.scorer.scoring.InningsState;
import com.gullycricket.scorer.scoring.MatchStateEngine;
import com.gullycricket.scorer.ui.scorecard.ScorecardActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ScoringActivity extends AppCompatActivity {

    public static final String EXTRA_MATCH_ID = "extra_match_id";

    private ActivityScoringBinding binding;
    private CricketRepository repository;

    private long matchId;
    private MatchEntity currentMatch;
    private List<MatchPlayerWithDetails> matchPlayers = new ArrayList<>();
    private List<InningsEntity> inningsList = new ArrayList<>();
    private InningsEntity activeInnings;
    private List<BallEventEntity> currentEvents = new ArrayList<>();
    private InningsState currentState;

    private long observedInningsId = -1;
    private long eventsLoadedForInningsId = -1;
    private LiveData<List<BallEventEntity>> currentEventsLiveData;
    private boolean promptedInningsEnd = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityScoringBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        matchId = getIntent().getLongExtra(EXTRA_MATCH_ID, -1);
        if (matchId <= 0) {
            finish();
            return;
        }

        repository = CricketRepository.getInstance(this);

        bindButtons();
        observeMatchData();
    }

    private void bindButtons() {
        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnRun0.setOnClickListener(v -> recordSimpleDelivery(0, false));
        binding.btnRun1.setOnClickListener(v -> recordSimpleDelivery(1, false));
        binding.btnRun2.setOnClickListener(v -> recordSimpleDelivery(2, false));
        binding.btnRun3.setOnClickListener(v -> recordSimpleDelivery(3, false));
        binding.btnRun4.setOnClickListener(v -> recordSimpleDelivery(4, false));
        binding.btnRun6.setOnClickListener(v -> recordSimpleDelivery(6, false));
        binding.btnRun1D.setOnClickListener(v -> recordSimpleDelivery(1, true));
        binding.btnRun2D.setOnClickListener(v -> recordSimpleDelivery(2, true));

        binding.btnWide.setOnClickListener(v -> showExtraRunsDialog(BallEventEntity.EXTRA_WIDE));
        binding.btnNoBall.setOnClickListener(v -> showExtraRunsDialog(BallEventEntity.EXTRA_NO_BALL));
        binding.btnBye.setOnClickListener(v -> showByeDialog());
        binding.btnWicket.setOnClickListener(v -> showWicketDialog());

        binding.btnSwapStrike.setOnClickListener(v -> performSwapStrike());
        binding.layoutNonStriker.setOnClickListener(v -> performSwapStrike());

        binding.btnRetire.setOnClickListener(v -> showRetireDialog());
        binding.btnChangeBowler.setOnClickListener(v -> showBowlerPickerDialog(false));
        binding.btnAddPlayer.setOnClickListener(v -> showAddPlayerMidMatchDialog());

        binding.btnUndo.setOnClickListener(v -> {
            if (activeInnings == null) return;
            promptedInningsEnd = false;
            repository.undoLastEvent(activeInnings.id, null);
        });

        binding.btnEditBalls.setOnClickListener(v -> showEditBallsListDialog());

        binding.btnScorecard.setOnClickListener(v -> {
            Intent i = new Intent(this, ScorecardActivity.class);
            i.putExtra(ScorecardActivity.EXTRA_MATCH_ID, matchId);
            startActivity(i);
        });
    }

    private void observeMatchData() {
        repository.getMatchLive(matchId).observe(this, match -> {
            currentMatch = match;
            recomputeAndRender();
        });

        repository.getMatchPlayersLive(matchId).observe(this, players -> {
            matchPlayers = players != null ? players : new ArrayList<>();
            recomputeAndRender();
        });

        repository.getInningsForMatchLive(matchId).observe(this, list -> {
            inningsList = list != null ? list : new ArrayList<>();
            if (!inningsList.isEmpty()) {
                InningsEntity latest = inningsList.get(inningsList.size() - 1);
                activeInnings = latest;
                if (latest.id != observedInningsId) {
                    if (currentEventsLiveData != null) {
                        currentEventsLiveData.removeObservers(this);
                    }
                    observedInningsId = latest.id;
                    eventsLoadedForInningsId = -1;
                    currentEvents = new ArrayList<>();
                    currentState = null;
                    promptedInningsEnd = false;

                    final long targetInningsId = latest.id;
                    currentEventsLiveData = repository.getEventsForInningsLive(targetInningsId);
                    currentEventsLiveData.observe(this, events -> {
                        if (activeInnings == null || activeInnings.id != targetInningsId) {
                            return;
                        }
                        currentEvents = events != null ? events : new ArrayList<>();
                        eventsLoadedForInningsId = targetInningsId;
                        recomputeAndRender();
                    });
                }
            }
            recomputeAndRender();
        });
    }

    private void recomputeAndRender() {
        if (currentMatch == null || activeInnings == null) return;

        currentState = MatchStateEngine.replay(currentMatch, activeInnings, matchPlayers, currentEvents);

        String battingTeamName = MatchEntity.TEAM_A.equals(activeInnings.battingTeam)
                ? currentMatch.teamAName : currentMatch.teamBName;
        String bowlingTeamName = MatchEntity.TEAM_A.equals(activeInnings.battingTeam)
                ? currentMatch.teamBName : currentMatch.teamAName;
        String innLabel = activeInnings.inningsNumber == 1 ? "1st Innings" : "2nd Innings";
        binding.tvMatchTitle.setText(battingTeamName + " • " + innLabel);
        binding.tvBattingTeamBadge.setText(getTeamInitials(battingTeamName));

        binding.tvScore.setText(currentState.totalRuns + "/" + currentState.wickets);
        binding.tvOvers.setText(String.format(Locale.US, "(%s ov)", currentState.getOversString()));
        binding.tvCrr.setText(String.format(Locale.US, "CRR %.2f", currentState.getCurrentRunRate()));

        // Opponent score line (1st Innings summary when 2nd Innings is active)
        if (activeInnings.inningsNumber == 2 && activeInnings.targetRuns > 0) {
            int inn1Runs = activeInnings.targetRuns - 1;
            binding.tvOpponentScoreLine.setVisibility(View.VISIBLE);
            binding.tvOpponentScoreLine.setText(String.format(Locale.US,
                    "1st Innings: %s %d (Target: %d)", bowlingTeamName, inn1Runs, activeInnings.targetRuns));
        } else {
            binding.tvOpponentScoreLine.setVisibility(View.GONE);
        }

        if (activeInnings.targetRuns > 0) {
            // 2nd Innings Target Chase Banner
            binding.layoutTargetContainer.setVisibility(View.VISIBLE);
            double rrr = currentState.getRequiredRunRate();
            String rrrStr = Double.isInfinite(rrr) ? "∞" : String.format(Locale.US, "%.2f", rrr);
            binding.tvTargetInfo.setText(String.format(Locale.US,
                    "Target %d • Need %d off %db • RRR %s",
                    activeInnings.targetRuns,
                    currentState.getRunsNeeded(),
                    currentState.getBallsRemaining(),
                    rrrStr));

            // 2nd Innings Win Percentage Meter
            binding.layoutWinPctContainer.setVisibility(View.VISIBLE);
            int batWinPct = currentState.getBattingWinPercentage();
            int bowlWinPct = 100 - batWinPct;
            binding.tvBattingTeamWinPct.setText(String.format(Locale.US, "%s %d%%", battingTeamName.toUpperCase(), batWinPct));
            binding.tvBowlingTeamWinPct.setText(String.format(Locale.US, "%s %d%%", bowlingTeamName.toUpperCase(), bowlWinPct));

            LinearLayout.LayoutParams batLp = (LinearLayout.LayoutParams) binding.viewWinPctBatBar.getLayoutParams();
            batLp.weight = Math.max(1, batWinPct);
            binding.viewWinPctBatBar.setLayoutParams(batLp);

            LinearLayout.LayoutParams bowlLp = (LinearLayout.LayoutParams) binding.viewWinPctBowlBar.getLayoutParams();
            bowlLp.weight = Math.max(1, bowlWinPct);
            binding.viewWinPctBowlBar.setLayoutParams(bowlLp);
        } else {
            // 1st Innings Projected Score Banner
            binding.layoutTargetContainer.setVisibility(View.VISIBLE);
            binding.layoutWinPctContainer.setVisibility(View.GONE);

            if (currentState.legalBalls == 0) {
                binding.tvTargetInfo.setText("PROJECTED: -- (Start batting to calculate)");
            } else {
                int projCrr = currentState.getProjectedScoreAtCrr();
                int proj8 = currentState.getProjectedScoreAtRpo(8.0);
                int proj10 = currentState.getProjectedScoreAtRpo(10.0);
                binding.tvTargetInfo.setText(String.format(Locale.US,
                        "PROJECTED: %d (at CRR %.2f) • @8 rpo: %d • @10 rpo: %d",
                        projCrr, currentState.getCurrentRunRate(), proj8, proj10));
            }
        }

        binding.tvFreeHitBadge.setVisibility(currentState.isFreeHitNext ? View.VISIBLE : View.GONE);

        // Current over chips
        binding.containerOverChips.removeAllViews();
        for (BallSummary bs : currentState.currentOverBalls) {
            TextView chip = new TextView(this);
            chip.setText(bs.shortLabel);
            chip.setTextSize(13f);
            chip.setTypeface(null, android.graphics.Typeface.BOLD);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(24, 6, 24, 6);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT);
            lp.setMarginEnd(8);
            chip.setLayoutParams(lp);

            int bgColor;
            int textColor = Color.WHITE;

            if (bs.isWicket) {
                bgColor = getColor(R.color.accent_wicket);
            } else if (bs.event != null && bs.event.runsScored == 6) {
                bgColor = getColor(R.color.accent_six);
            } else if (bs.event != null && bs.event.runsScored == 4) {
                bgColor = getColor(R.color.accent_four);
            } else if (bs.isBoundary) {
                bgColor = getColor(R.color.accent_four);
            } else if (bs.event != null && bs.event.extraType != null && !"NONE".equals(bs.event.extraType)) {
                bgColor = getColor(R.color.accent_extra);
            } else {
                bgColor = getColor(R.color.bg_card_elevated);
                textColor = getColor(R.color.text_primary);
            }

            android.graphics.drawable.GradientDrawable pill = new android.graphics.drawable.GradientDrawable();
            pill.setCornerRadius(16f * getResources().getDisplayMetrics().density);
            pill.setColor(bgColor);
            chip.setBackground(pill);
            chip.setTextColor(textColor);
            chip.setOnClickListener(v -> showEditSingleBallDialog(bs.event));
            binding.containerOverChips.addView(chip);
        }

        // Batters
        BatterStats striker = currentState.getStrikerStats();
        BatterStats nonStriker = currentState.getNonStrikerStats();
        if (striker != null) {
            binding.tvStrikerName.setText("★ " + striker.playerName);
            binding.tvStrikerScore.setText(striker.runs + " (" + striker.ballsFaced + ")");
        } else {
            binding.tvStrikerName.setText("★ Select Batter");
            binding.tvStrikerScore.setText("-");
        }

        if (nonStriker != null) {
            binding.tvNonStrikerName.setText(nonStriker.playerName);
            binding.tvNonStrikerScore.setText(nonStriker.runs + " (" + nonStriker.ballsFaced + ")");
        } else {
            binding.tvNonStrikerName.setText(currentMatch.houseRules.lastManBatting ? "Last Man Batting" : "-");
            binding.tvNonStrikerScore.setText("");
        }

        // Bowler
        BowlerStats bowler = currentState.getCurrentBowlerStats();
        if (bowler != null) {
            binding.tvBowlerName.setText("Bowler: " + bowler.playerName);
            binding.tvBowlerFigures.setText(String.format(Locale.US, "%s - %d - %d - %d",
                    bowler.getOversString(currentMatch.ballsPerOver),
                    bowler.maidens,
                    bowler.runsConceded,
                    bowler.wickets));
        }

        // Handle prompts only after events for the active innings have actually loaded
        boolean eventsReady = eventsLoadedForInningsId == activeInnings.id;
        boolean matchCompleted = MatchEntity.STATUS_COMPLETED.equals(currentMatch.status);
        binding.btnSwapStrike.setEnabled(!currentState.isInningsOver && !matchCompleted && currentState.nonStrikerId != 0);
        if (eventsReady && !matchCompleted) {
            if (currentState.isInningsOver && !promptedInningsEnd) {
                promptedInningsEnd = true;
                handleInningsOver();
            } else if (!currentState.isInningsOver && currentState.needsNewBatter) {
                showNextBatterDialog(false);
            } else if (!currentState.isInningsOver && currentState.needsNewBowler) {
                showBowlerPickerDialog(true);
            }
        }
    }

    private void performSwapStrike() {
        if (currentMatch == null || activeInnings == null || currentState == null) return;
        if (currentState.isInningsOver || MatchEntity.STATUS_COMPLETED.equals(currentMatch.status)) return;
        if (currentState.nonStrikerId == 0) {
            Toast.makeText(this, "Only one batter at the crease", Toast.LENGTH_SHORT).show();
            return;
        }
        BatterStats newStriker = currentState.getNonStrikerStats();
        String newStrikerName = newStriker != null ? newStriker.playerName : "Batter";

        BallEventEntity ev = new BallEventEntity();
        ev.inningsId = activeInnings.id;
        ev.eventType = BallEventEntity.EVENT_SWAP_STRIKE;
        repository.appendEvent(ev, () -> runOnUiThread(() ->
                Toast.makeText(this, "Strike swapped → ★ " + newStrikerName, Toast.LENGTH_SHORT).show()));
    }

    private boolean canScore() {
        if (currentMatch == null || activeInnings == null || currentState == null) return false;
        if (currentState.isInningsOver) {
            handleInningsOver();
            return false;
        }
        if (currentState.needsNewBatter) {
            showNextBatterDialog(false);
            return false;
        }
        if (currentState.needsNewBowler) {
            showBowlerPickerDialog(true);
            return false;
        }
        return true;
    }

    private void recordSimpleDelivery(int runs, boolean isDeclared) {
        if (!canScore()) return;
        BallEventEntity ev = new BallEventEntity();
        ev.inningsId = activeInnings.id;
        ev.eventType = BallEventEntity.EVENT_DELIVERY;
        ev.strikerId = currentState.strikerId;
        ev.nonStrikerId = currentState.nonStrikerId;
        ev.bowlerId = currentState.currentBowlerId;
        ev.runsScored = runs;
        ev.isDeclared = isDeclared;
        ev.extraType = BallEventEntity.EXTRA_NONE;
        repository.appendEvent(ev, null);
    }

    private void showExtraRunsDialog(String extraType) {
        if (!canScore()) return;
        HouseRules rules = currentMatch.houseRules != null ? currentMatch.houseRules : new HouseRules();
        int basePenalty = BallEventEntity.EXTRA_WIDE.equals(extraType) ? rules.wideRuns : rules.noBallRuns;
        String title = BallEventEntity.EXTRA_WIDE.equals(extraType)
                ? "Wide (+" + basePenalty + ") + Running Runs"
                : "No Ball (+" + basePenalty + ") + Bat Runs";

        String[] options = {"+0", "+1", "+2", "+3", "+4", "+6"};
        int[] values = {0, 1, 2, 3, 4, 6};

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(options, (d, which) -> {
                    BallEventEntity ev = new BallEventEntity();
                    ev.inningsId = activeInnings.id;
                    ev.eventType = BallEventEntity.EVENT_DELIVERY;
                    ev.strikerId = currentState.strikerId;
                    ev.nonStrikerId = currentState.nonStrikerId;
                    ev.bowlerId = currentState.currentBowlerId;
                    ev.extraType = extraType;
                    ev.extraRuns = basePenalty;
                    ev.runsScored = values[which];
                    repository.appendEvent(ev, null);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showByeDialog() {
        if (!canScore()) return;
        String[] options = {"1 Bye", "2 Byes", "3 Byes", "4 Byes"};
        int[] values = {1, 2, 3, 4};

        new AlertDialog.Builder(this)
                .setTitle("Bye Runs")
                .setItems(options, (d, which) -> {
                    BallEventEntity ev = new BallEventEntity();
                    ev.inningsId = activeInnings.id;
                    ev.eventType = BallEventEntity.EVENT_DELIVERY;
                    ev.strikerId = currentState.strikerId;
                    ev.nonStrikerId = currentState.nonStrikerId;
                    ev.bowlerId = currentState.currentBowlerId;
                    ev.extraType = BallEventEntity.EXTRA_BYE;
                    ev.runsScored = values[which];
                    repository.appendEvent(ev, null);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showWicketDialog() {
        if (!canScore()) return;
        final String[] labels = {
                "Bowled", "Caught", "Run Out", "Stumped",
                "Hit Wicket", "One-Tip One-Hand", "Out of Boundary"
        };
        final String[] codes = {
                BallEventEntity.WICKET_BOWLED,
                BallEventEntity.WICKET_CAUGHT,
                BallEventEntity.WICKET_RUN_OUT,
                BallEventEntity.WICKET_STUMPED,
                BallEventEntity.WICKET_HIT_WICKET,
                BallEventEntity.WICKET_ONE_TIP_ONE_HAND,
                BallEventEntity.WICKET_OUT_OF_BOUNDARY
        };

        String title = currentState.isFreeHitNext ? "Wicket (FREE HIT — Only Run Out!)" : "Select Wicket Type";

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(labels, (d, which) -> {
                    String type = codes[which];
                    if (currentState.isFreeHitNext && !BallEventEntity.WICKET_RUN_OUT.equals(type)) {
                        Toast.makeText(this, "Free Hit! Only Run Out is allowed.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (BallEventEntity.WICKET_RUN_OUT.equals(type) && currentState.nonStrikerId != 0) {
                        showRunOutDetailsDialog();
                    } else if (needsFielder(type)) {
                        showFielderPickerDialog(type, currentState.strikerId, 0);
                    } else {
                        commitWicketEvent(type, currentState.strikerId, 0, 0);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private boolean needsFielder(String wicketType) {
        return BallEventEntity.WICKET_CAUGHT.equals(wicketType)
                || BallEventEntity.WICKET_ONE_TIP_ONE_HAND.equals(wicketType)
                || BallEventEntity.WICKET_STUMPED.equals(wicketType)
                || BallEventEntity.WICKET_RUN_OUT.equals(wicketType);
    }

    private void showFielderPickerDialog(String wicketType, long dismissedId, int runsBeforeOut) {
        List<MatchPlayerWithDetails> fielders = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (MatchPlayerWithDetails p : matchPlayers) {
            if (!p.playsForTeam(activeInnings.bowlingTeam)) continue;
            fielders.add(p);
            names.add(p.playerName);
        }
        if (fielders.isEmpty()) {
            commitWicketEvent(wicketType, dismissedId, runsBeforeOut, 0);
            return;
        }
        String title = BallEventEntity.WICKET_STUMPED.equals(wicketType)
                ? "Who stumped the batter?"
                : (BallEventEntity.WICKET_RUN_OUT.equals(wicketType)
                    ? "Fielder (Run Out)"
                    : "Who took the catch?");

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(names.toArray(new String[0]), (d, which) ->
                        commitWicketEvent(wicketType, dismissedId, runsBeforeOut, fielders.get(which).playerId))
                .setNeutralButton("Skip", (d, w) ->
                        commitWicketEvent(wicketType, dismissedId, runsBeforeOut, 0))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showRunOutDetailsDialog() {
        BatterStats s = currentState.getStrikerStats();
        BatterStats ns = currentState.getNonStrikerStats();
        String sName = s != null ? s.playerName + " (Striker)" : "Striker";
        String nsName = ns != null ? ns.playerName + " (Non-Striker)" : "Non-Striker";

        String[] whoLabels = {sName, nsName};
        final int[] whoIdx = {0};

        new AlertDialog.Builder(this)
                .setTitle("Run Out — Who is out?")
                .setSingleChoiceItems(whoLabels, 0, (d, w) -> whoIdx[0] = w)
                .setPositiveButton("Next", (d, w) -> {
                    long outId = whoIdx[0] == 0 ? currentState.strikerId : currentState.nonStrikerId;
                    String[] runOpts = {"0 runs", "1 run", "2 runs", "3 runs"};
                    new AlertDialog.Builder(this)
                            .setTitle("Runs completed before Run Out?")
                            .setItems(runOpts, (d2, r) -> showFielderPickerDialog(BallEventEntity.WICKET_RUN_OUT, outId, r))
                            .show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void commitWicketEvent(String wicketType, long dismissedId, int runsBeforeOut, long fielderId) {
        BallEventEntity ev = new BallEventEntity();
        ev.inningsId = activeInnings.id;
        ev.eventType = BallEventEntity.EVENT_DELIVERY;
        ev.strikerId = currentState.strikerId;
        ev.nonStrikerId = currentState.nonStrikerId;
        ev.bowlerId = currentState.currentBowlerId;
        ev.runsScored = runsBeforeOut;
        ev.extraType = BallEventEntity.EXTRA_NONE;
        ev.isWicket = true;
        ev.wicketType = wicketType;
        ev.dismissedPlayerId = dismissedId;
        ev.fielderId = fielderId;
        repository.appendEvent(ev, null);
    }

    private void showNextBatterDialog(boolean isRetireReplacement) {
        List<MatchPlayerWithDetails> available = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (MatchPlayerWithDetails p : matchPlayers) {
            if (!p.playsForTeam(activeInnings.battingTeam)) continue;
            if (p.playerId == currentState.strikerId || p.playerId == currentState.nonStrikerId) continue;
            BatterStats bs = currentState.batterStatsMap.get(p.playerId);
            if (bs != null && bs.isOut) continue;
            available.add(p);
            names.add(p.playerName + (bs != null && bs.isRetired ? " (Ret.)" : ""));
        }

        if (available.isEmpty()) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Select Next Batter")
                .setCancelable(false)
                .setItems(names.toArray(new String[0]), (d, which) -> {
                    long nextId = available.get(which).playerId;
                    BallEventEntity ev = new BallEventEntity();
                    ev.inningsId = activeInnings.id;
                    ev.eventType = BallEventEntity.EVENT_NEW_BATTER;
                    ev.newPlayerId = nextId;
                    repository.appendEvent(ev, null);
                })
                .show();
    }

    private void showRetireDialog() {
        if (!canScore()) return;
        BatterStats s = currentState.getStrikerStats();
        BatterStats ns = currentState.getNonStrikerStats();
        List<Long> ids = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        if (s != null) {
            ids.add(s.playerId);
            labels.add(s.playerName + " (Striker)");
        }
        if (ns != null) {
            ids.add(ns.playerId);
            labels.add(ns.playerName + " (Non-Striker)");
        }
        if (ids.isEmpty()) return;

        new AlertDialog.Builder(this)
                .setTitle("Retire Batter")
                .setItems(labels.toArray(new String[0]), (d, which) -> {
                    BallEventEntity ev = new BallEventEntity();
                    ev.inningsId = activeInnings.id;
                    ev.eventType = BallEventEntity.EVENT_RETIRE_BATTER;
                    ev.dismissedPlayerId = ids.get(which);
                    repository.appendEvent(ev, null);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showBowlerPickerDialog(boolean endOfOver) {
        if (activeInnings == null || currentMatch == null || currentState == null) return;
        List<MatchPlayerWithDetails> candidates = new ArrayList<>();
        List<String> names = new ArrayList<>();

        for (MatchPlayerWithDetails p : matchPlayers) {
            if (!p.playsForTeam(activeInnings.bowlingTeam)) continue;
            if (p.playerId == currentState.strikerId || p.playerId == currentState.nonStrikerId) continue;
            if (endOfOver && p.playerId == currentState.currentBowlerId) continue;
            BowlerStats bws = currentState.bowlerStatsMap.get(p.playerId);
            if (bws != null && bws.hasReachedMaxOvers(currentMatch.maxOversPerBowler, currentMatch.ballsPerOver)) {
                continue;
            }
            candidates.add(p);
            String ov = bws != null ? bws.getOversString(currentMatch.ballsPerOver) : "0.0";
            names.add(p.playerName + " (" + ov + " ov)");
        }

        if (candidates.isEmpty()) {
            // Fallback: allow any bowler if maxOversPerBowler exhausted all options
            for (MatchPlayerWithDetails p : matchPlayers) {
                if (p.playsForTeam(activeInnings.bowlingTeam)
                        && p.playerId != currentState.strikerId
                        && p.playerId != currentState.nonStrikerId) {
                    candidates.add(p);
                    names.add(p.playerName);
                }
            }
        }

        new AlertDialog.Builder(this)
                .setTitle(endOfOver ? "End of Over — Select Bowler" : "Change Bowler")
                .setCancelable(!endOfOver)
                .setItems(names.toArray(new String[0]), (d, which) -> {
                    BallEventEntity ev = new BallEventEntity();
                    ev.inningsId = activeInnings.id;
                    ev.eventType = BallEventEntity.EVENT_CHANGE_BOWLER;
                    ev.newPlayerId = candidates.get(which).playerId;
                    repository.appendEvent(ev, null);
                })
                .setNegativeButton(endOfOver ? null : "Cancel", null)
                .show();
    }

    private void showAddPlayerMidMatchDialog() {
        if (currentMatch == null) return;
        EditText input = new EditText(this);
        input.setHint("New Player Name");
        String[] sides = {currentMatch.teamAName, currentMatch.teamBName, "Common (Both)"};
        final int[] sel = {0};

        new AlertDialog.Builder(this)
                .setTitle("Add Player Mid-Match")
                .setView(input)
                .setSingleChoiceItems(sides, 0, (d, w) -> sel[0] = w)
                .setPositiveButton("Add", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) return;
                    String side = sel[0] == 0 ? MatchPlayerEntity.SIDE_A
                            : (sel[0] == 1 ? MatchPlayerEntity.SIDE_B : MatchPlayerEntity.SIDE_COMMON);
                    repository.addPlayerToMatchMidMatch(matchId, name, side, () ->
                            runOnUiThread(() -> Toast.makeText(this, name + " added!", Toast.LENGTH_SHORT).show()));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditBallsListDialog() {
        if (currentState == null || currentState.allDeliveries.isEmpty()) {
            Toast.makeText(this, "No balls bowled yet", Toast.LENGTH_SHORT).show();
            return;
        }
        List<BallSummary> list = currentState.allDeliveries;
        String[] items = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            BallSummary bs = list.get(i);
            items[i] = "Over " + bs.overNumber + "." + bs.ballInOver + "  →  " + bs.shortLabel;
        }

        new AlertDialog.Builder(this)
                .setTitle("Tap a Ball to Edit")
                .setItems(items, (d, which) -> showEditSingleBallDialog(list.get(which).event))
                .setNegativeButton("Close", null)
                .show();
    }

    private void showEditSingleBallDialog(BallEventEntity ev) {
        if (ev == null) return;
        String[] options = {
                "0 runs", "1 run", "2 runs", "3 runs", "4 runs", "6 runs",
                "1D (Declared)", "2D (Declared)", "Wide", "No Ball", "Bye 1", "Wicket (Bowled)"
        };

        new AlertDialog.Builder(this)
                .setTitle("Edit Ball")
                .setItems(options, (d, which) -> {
                    ev.isDeclared = false;
                    ev.extraType = BallEventEntity.EXTRA_NONE;
                    ev.extraRuns = 0;
                    ev.isWicket = false;
                    ev.wicketType = null;

                    switch (which) {
                        case 0: ev.runsScored = 0; break;
                        case 1: ev.runsScored = 1; break;
                        case 2: ev.runsScored = 2; break;
                        case 3: ev.runsScored = 3; break;
                        case 4: ev.runsScored = 4; break;
                        case 5: ev.runsScored = 6; break;
                        case 6: ev.runsScored = 1; ev.isDeclared = true; break;
                        case 7: ev.runsScored = 2; ev.isDeclared = true; break;
                        case 8:
                            ev.extraType = BallEventEntity.EXTRA_WIDE;
                            ev.extraRuns = currentMatch.houseRules.wideRuns;
                            ev.runsScored = 0;
                            break;
                        case 9:
                            ev.extraType = BallEventEntity.EXTRA_NO_BALL;
                            ev.extraRuns = currentMatch.houseRules.noBallRuns;
                            ev.runsScored = 0;
                            break;
                        case 10:
                            ev.extraType = BallEventEntity.EXTRA_BYE;
                            ev.runsScored = 1;
                            break;
                        case 11:
                            ev.runsScored = 0;
                            ev.isWicket = true;
                            ev.wicketType = BallEventEntity.WICKET_BOWLED;
                            break;
                    }
                    repository.updateEvent(ev, null);
                })
                .setNeutralButton("Delete Ball", (d, w) -> repository.deleteEvent(ev, null))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void handleInningsOver() {
        if (activeInnings.inningsNumber == 1 && inningsList.size() == 1) {
            int target = currentState.totalRuns + 1;
            new AlertDialog.Builder(this)
                    .setTitle("1st Innings Complete!")
                    .setMessage("Score: " + currentState.totalRuns + "/" + currentState.wickets
                            + "\nTarget for 2nd Innings: " + target)
                    .setCancelable(false)
                    .setPositiveButton("Start 2nd Innings", (d, w) -> showStartSecondInningsDialog(target))
                    .setNegativeButton("Undo Last Ball", (d, w) -> {
                        promptedInningsEnd = false;
                        repository.undoLastEvent(activeInnings.id, null);
                    })
                    .show();
        } else if (activeInnings.inningsNumber == 2) {
            finalizeMatch();
        }
    }

    private void showStartSecondInningsDialog(int target) {
        String bat2 = activeInnings.bowlingTeam;
        String bowl2 = activeInnings.battingTeam;

        List<MatchPlayerWithDetails> batList = new ArrayList<>();
        List<String> batNames = new ArrayList<>();
        List<MatchPlayerWithDetails> bowlList = new ArrayList<>();
        List<String> bowlNames = new ArrayList<>();

        for (MatchPlayerWithDetails p : matchPlayers) {
            if (p.playsForTeam(bat2)) {
                batList.add(p);
                batNames.add(p.playerName);
            }
            if (p.playsForTeam(bowl2)) {
                bowlList.add(p);
                bowlNames.add(p.playerName);
            }
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        Spinner spS = new Spinner(this);
        spS.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, batNames));
        Spinner spNS = new Spinner(this);
        spNS.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, batNames));
        if (batNames.size() >= 2) spNS.setSelection(1);
        Spinner spB = new Spinner(this);
        spB.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, bowlNames));

        layout.addView(makeLabel("Opening Striker"));
        layout.addView(spS);
        layout.addView(makeLabel("Opening Non-Striker"));
        layout.addView(spNS);
        layout.addView(makeLabel("Opening Bowler"));
        layout.addView(spB);

        new AlertDialog.Builder(this)
                .setTitle("2nd Innings Openers (Target " + target + ")")
                .setView(layout)
                .setCancelable(false)
                .setPositiveButton("Begin Chase", (d, w) -> {
                    long sId = batList.get(spS.getSelectedItemPosition()).playerId;
                    long nsId = batList.get(spNS.getSelectedItemPosition()).playerId;
                    long bId = bowlList.get(spB.getSelectedItemPosition()).playerId;
                    repository.getIoExecutor().execute(() -> {
                        activeInnings.isCompleted = true;
                        repository.getInningsDao().update(activeInnings);
                        InningsEntity inn2 = new InningsEntity(matchId, 2, bat2, bowl2, sId, nsId, bId, target);
                        repository.getInningsDao().insert(inn2);
                    });
                })
                .show();
    }

    private TextView makeLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(13f);
        tv.setPadding(0, 12, 0, 4);
        return tv;
    }

    private void finalizeMatch() {
        final InningsEntity inn2Snapshot = activeInnings;
        if (inn2Snapshot == null || inningsList.isEmpty()) return;
        final InningsEntity inn1Snapshot = inningsList.get(0);
        if (inn1Snapshot.id == inn2Snapshot.id) return;

        repository.getIoExecutor().execute(() -> {
            inn2Snapshot.isCompleted = true;
            repository.getInningsDao().update(inn2Snapshot);

            List<BallEventEntity> ev1 = repository.getBallEventDao().getEventsForInningsSync(inn1Snapshot.id);
            List<BallEventEntity> ev2 = repository.getBallEventDao().getEventsForInningsSync(inn2Snapshot.id);
            InningsState state1 = MatchStateEngine.replay(currentMatch, inn1Snapshot, matchPlayers, ev1);
            InningsState state2 = MatchStateEngine.replay(currentMatch, inn2Snapshot, matchPlayers, ev2);

            String bat1Name = MatchEntity.TEAM_A.equals(inn1Snapshot.battingTeam) ? currentMatch.teamAName : currentMatch.teamBName;
            String bat2Name = MatchEntity.TEAM_A.equals(inn2Snapshot.battingTeam) ? currentMatch.teamAName : currentMatch.teamBName;

            int bat2Roster = 0;
            for (MatchPlayerWithDetails p : matchPlayers) {
                if (p.playsForTeam(inn2Snapshot.battingTeam)) bat2Roster++;
            }

            String summary = MatchStateEngine.computeMatchResult(
                    currentMatch, state1, state2, bat1Name, bat2Name, bat2Roster);

            currentMatch.status = MatchEntity.STATUS_COMPLETED;
            currentMatch.winnerSummary = summary;
            currentMatch.completedAt = System.currentTimeMillis();
            repository.getMatchDao().updateMatch(currentMatch);

            runOnUiThread(() -> new AlertDialog.Builder(this)
                    .setTitle("Match Complete!")
                    .setMessage(summary)
                    .setCancelable(false)
                    .setPositiveButton("View Scorecard", (d, w) -> {
                        Intent i = new Intent(this, ScorecardActivity.class);
                        i.putExtra(ScorecardActivity.EXTRA_MATCH_ID, matchId);
                        startActivity(i);
                        finish();
                    })
                    .setNegativeButton("Undo Last Ball", (d, w) -> {
                        promptedInningsEnd = false;
                        repository.getIoExecutor().execute(() -> {
                            currentMatch.status = MatchEntity.STATUS_IN_PROGRESS;
                            currentMatch.winnerSummary = "";
                            currentMatch.completedAt = 0;
                            repository.getMatchDao().updateMatch(currentMatch);
                            inn2Snapshot.isCompleted = false;
                            repository.getInningsDao().update(inn2Snapshot);
                            repository.undoLastEvent(inn2Snapshot.id, null);
                        });
                    })
                    .show());
        });
    }

    private String getTeamInitials(String teamName) {
        if (teamName == null || teamName.trim().isEmpty()) return "T";
        String[] parts = teamName.trim().split("\\s+");
        if (parts.length >= 2) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < Math.min(3, parts.length); i++) {
                if (!parts[i].isEmpty()) {
                    sb.append(Character.toUpperCase(parts[i].charAt(0)));
                }
            }
            return sb.toString();
        } else {
            String s = parts[0].toUpperCase();
            return s.length() <= 3 ? s : s.substring(0, 3);
        }
    }
}

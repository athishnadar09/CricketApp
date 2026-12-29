package com.gullycricket.scorer.ui.setup;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.gullycricket.scorer.R;
import com.gullycricket.scorer.data.entity.InningsEntity;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.entity.MatchPlayerEntity;
import com.gullycricket.scorer.data.model.HouseRules;
import com.gullycricket.scorer.data.repo.CricketRepository;
import com.gullycricket.scorer.databinding.ActivityMatchSetupBinding;
import com.gullycricket.scorer.ui.scoring.ScoringActivity;

import java.util.ArrayList;
import java.util.List;

public class MatchSetupActivity extends AppCompatActivity {

    private static class DraftPlayer {
        String name;
        String side; // "A", "B", "COMMON"

        DraftPlayer(String name, String side) {
            this.name = name;
            this.side = side;
        }
    }

    private ActivityMatchSetupBinding binding;
    private CricketRepository repository;
    private final List<DraftPlayer> roster = new ArrayList<>();
    private final List<DraftPlayer> battingCandidates = new ArrayList<>();
    private final List<DraftPlayer> bowlingCandidates = new ArrayList<>();
    private String tossCallerTeam = "";
    private String tossCall = "";
    private String tossCoinResult = "";
    private boolean applyingTossDialogResult = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMatchSetupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = CricketRepository.getInstance(this);

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnAddToA.setOnClickListener(v -> addDraftPlayer(MatchPlayerEntity.SIDE_A));
        binding.btnAddToB.setOnClickListener(v -> addDraftPlayer(MatchPlayerEntity.SIDE_B));
        binding.btnAddCommon.setOnClickListener(v -> addDraftPlayer(MatchPlayerEntity.SIDE_COMMON));

        binding.btnFlipCoin.setOnClickListener(v -> CoinTossDialog.show(
                this,
                getTeamAName(),
                getTeamBName(),
                new CoinTossDialog.OnTossCompleteListener() {
                    @Override
                    public void onTossComplete(String callerTeam,
                                               String call,
                                               String coinResult,
                                               String winnerTeam,
                                               String decision) {
                        applyingTossDialogResult = true;
                        tossCallerTeam = callerTeam;
                        tossCall = call;
                        tossCoinResult = coinResult;

                        boolean aWon = MatchEntity.TEAM_A.equals(winnerTeam);
                        binding.rbTossA.setChecked(aWon);
                        binding.rbTossB.setChecked(!aWon);

                        boolean batFirst = MatchEntity.DECISION_BAT.equals(decision);
                        binding.rbBatFirst.setChecked(batFirst);
                        binding.rbBowlFirst.setChecked(!batFirst);
                        applyingTossDialogResult = false;

                        String winnerName = aWon ? getTeamAName() : getTeamBName();
                        String callerName = MatchEntity.TEAM_A.equals(callerTeam) ? getTeamAName() : getTeamBName();
                        String prettyCall = "HEADS".equals(call) ? "Heads" : "Tails";
                        String prettyResult = "HEADS".equals(coinResult) ? "Heads" : "Tails";
                        String prettyDecision = batFirst ? "bat" : "bowl";
                        binding.tvTossSummary.setText(callerName + " called " + prettyCall
                                + " • Landed " + prettyResult
                                + " • " + winnerName + " chose to " + prettyDecision);
                        binding.tvTossSummary.setTextColor(getColor(R.color.accent_primary));
                        refreshOpeningSpinners();
                    }

                    @Override
                    public void onSkipManual() {
                        tossCallerTeam = "";
                        tossCall = "";
                        tossCoinResult = "";
                        binding.tvTossSummary.setText("Manual entry: select real coin toss winner & decision below");
                        binding.tvTossSummary.setTextColor(getColor(R.color.text_secondary));
                    }
                }
        ));

        binding.rgTossWinner.setOnCheckedChangeListener((g, id) -> {
            if (!applyingTossDialogResult) {
                tossCallerTeam = "";
                tossCall = "";
                tossCoinResult = "";
            }
            refreshOpeningSpinners();
        });
        binding.rgTossDecision.setOnCheckedChangeListener((g, id) -> {
            if (!applyingTossDialogResult) {
                tossCallerTeam = "";
                tossCall = "";
                tossCoinResult = "";
            }
            refreshOpeningSpinners();
        });

        binding.btnStartMatch.setOnClickListener(v -> startMatch());

        refreshRosterView();
    }

    private String getTeamAName() {
        String s = textOf(binding.etTeamAName);
        return s.isEmpty() ? "Team A" : s;
    }

    private String getTeamBName() {
        String s = textOf(binding.etTeamBName);
        return s.isEmpty() ? "Team B" : s;
    }

    private void addDraftPlayer(String side) {
        String name = textOf(binding.etPlayerName);
        if (name.isEmpty()) {
            Toast.makeText(this, "Enter player name", Toast.LENGTH_SHORT).show();
            return;
        }
        for (DraftPlayer p : roster) {
            if (p.name.equalsIgnoreCase(name)) {
                Toast.makeText(this, "Player already in roster", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        roster.add(new DraftPlayer(name, side));
        binding.etPlayerName.setText("");
        refreshRosterView();
    }

    private void refreshRosterView() {
        binding.containerPlayers.removeAllViews();
        int countA = 0, countB = 0, countC = 0;

        LayoutInflater inflater = LayoutInflater.from(this);
        for (int i = 0; i < roster.size(); i++) {
            final int index = i;
            DraftPlayer p = roster.get(i);
            if (MatchPlayerEntity.SIDE_A.equals(p.side)) countA++;
            else if (MatchPlayerEntity.SIDE_B.equals(p.side)) countB++;
            else countC++;

            View row = inflater.inflate(R.layout.item_setup_player, binding.containerPlayers, false);
            TextView tvName = row.findViewById(R.id.tvPlayerName);
            TextView tvBadge = row.findViewById(R.id.tvTeamBadge);

            tvName.setText(p.name);
            if (MatchPlayerEntity.SIDE_A.equals(p.side)) {
                tvBadge.setText(getTeamAName());
                tvBadge.setBackgroundColor(getColor(R.color.accent_primary));
            } else if (MatchPlayerEntity.SIDE_B.equals(p.side)) {
                tvBadge.setText(getTeamBName());
                tvBadge.setBackgroundColor(getColor(R.color.accent_boundary));
            } else {
                tvBadge.setText("COMMON");
                tvBadge.setBackgroundColor(getColor(R.color.accent_extra));
            }

            row.findViewById(R.id.btnEditPlayer).setOnClickListener(v -> showEditPlayerDialog(index));
            row.findViewById(R.id.btnRemovePlayer).setOnClickListener(v -> {
                roster.remove(index);
                refreshRosterView();
            });
            binding.containerPlayers.addView(row);
        }

        binding.tvRosterSummary.setText(
                getTeamAName() + ": " + countA + "  |  " + getTeamBName() + ": " + countB + "  |  Common: " + countC
        );
        refreshOpeningSpinners();
    }

    private void showEditPlayerDialog(int index) {
        DraftPlayer p = roster.get(index);
        EditText input = new EditText(this);
        input.setText(p.name);

        String[] sides = {getTeamAName(), getTeamBName(), "Common (Both Teams)"};
        int checked = MatchPlayerEntity.SIDE_A.equals(p.side) ? 0
                : (MatchPlayerEntity.SIDE_B.equals(p.side) ? 1 : 2);
        final int[] selectedSide = {checked};

        new AlertDialog.Builder(this)
                .setTitle("Edit Player")
                .setView(input)
                .setSingleChoiceItems(sides, checked, (d, which) -> selectedSide[0] = which)
                .setPositiveButton("Save", (d, w) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        p.name = newName;
                    }
                    p.side = selectedSide[0] == 0 ? MatchPlayerEntity.SIDE_A
                            : (selectedSide[0] == 1 ? MatchPlayerEntity.SIDE_B : MatchPlayerEntity.SIDE_COMMON);
                    refreshRosterView();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String getBattingFirstTeam() {
        boolean tossA = binding.rbTossA.isChecked();
        boolean batFirst = binding.rbBatFirst.isChecked();
        if (tossA) {
            return batFirst ? MatchEntity.TEAM_A : MatchEntity.TEAM_B;
        } else {
            return batFirst ? MatchEntity.TEAM_B : MatchEntity.TEAM_A;
        }
    }

    private void refreshOpeningSpinners() {
        String batTeam = getBattingFirstTeam();
        String bowlTeam = MatchEntity.TEAM_A.equals(batTeam) ? MatchEntity.TEAM_B : MatchEntity.TEAM_A;

        battingCandidates.clear();
        bowlingCandidates.clear();
        List<String> batNames = new ArrayList<>();
        List<String> bowlNames = new ArrayList<>();

        for (DraftPlayer p : roster) {
            if (MatchPlayerEntity.SIDE_COMMON.equals(p.side) || batTeam.equals(p.side)) {
                battingCandidates.add(p);
                batNames.add(p.name + (MatchPlayerEntity.SIDE_COMMON.equals(p.side) ? " (C)" : ""));
            }
            if (MatchPlayerEntity.SIDE_COMMON.equals(p.side) || bowlTeam.equals(p.side)) {
                bowlingCandidates.add(p);
                bowlNames.add(p.name + (MatchPlayerEntity.SIDE_COMMON.equals(p.side) ? " (C)" : ""));
            }
        }

        ArrayAdapter<String> batAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, batNames);
        binding.spStriker.setAdapter(batAdapter);
        binding.spNonStriker.setAdapter(batAdapter);
        if (batNames.size() >= 2) {
            binding.spNonStriker.setSelection(1);
        }

        ArrayAdapter<String> bowlAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, bowlNames);
        binding.spBowler.setAdapter(bowlAdapter);
    }

    private void startMatch() {
        if (battingCandidates.size() < 2) {
            Toast.makeText(this, "Add at least 2 batters for the batting team", Toast.LENGTH_SHORT).show();
            return;
        }
        if (bowlingCandidates.isEmpty()) {
            Toast.makeText(this, "Add at least 1 bowler for the bowling team", Toast.LENGTH_SHORT).show();
            return;
        }

        int strikerPos = binding.spStriker.getSelectedItemPosition();
        int nonStrikerPos = binding.spNonStriker.getSelectedItemPosition();
        int bowlerPos = binding.spBowler.getSelectedItemPosition();

        if (strikerPos == nonStrikerPos) {
            Toast.makeText(this, "Striker and Non-Striker must be different players", Toast.LENGTH_SHORT).show();
            return;
        }

        DraftPlayer strikerDraft = battingCandidates.get(strikerPos);
        DraftPlayer nonStrikerDraft = battingCandidates.get(nonStrikerPos);
        DraftPlayer bowlerDraft = bowlingCandidates.get(bowlerPos);

        if (bowlerDraft == strikerDraft || bowlerDraft == nonStrikerDraft) {
            Toast.makeText(this, "Bowler cannot bowl to themselves", Toast.LENGTH_SHORT).show();
            return;
        }

        MatchEntity match = new MatchEntity();
        match.teamAName = getTeamAName();
        match.teamBName = getTeamBName();
        match.totalOvers = parseIntOrDefault(textOf(binding.etOvers), 6, 1);
        match.ballsPerOver = parseIntOrDefault(textOf(binding.etBallsPerOver), 6, 1);
        match.maxOversPerBowler = parseIntOrDefault(textOf(binding.etMaxOversPerBowler), 2, 0);
        match.tossWinnerTeam = binding.rbTossA.isChecked() ? MatchEntity.TEAM_A : MatchEntity.TEAM_B;
        match.tossDecision = binding.rbBatFirst.isChecked() ? MatchEntity.DECISION_BAT : MatchEntity.DECISION_BOWL;
        match.tossCallerTeam = tossCallerTeam;
        match.tossCall = tossCall;
        match.tossCoinResult = tossCoinResult;
        match.status = MatchEntity.STATUS_IN_PROGRESS;
        match.createdAt = System.currentTimeMillis();

        HouseRules rules = new HouseRules();
        rules.strikeChangesOn1D = binding.swStrikeOn1D.isChecked();
        rules.wideRebowl = binding.swWideRebowl.isChecked();
        rules.wideRuns = parseIntOrDefault(textOf(binding.etWideRuns), 1, 0);
        rules.noBallRebowl = binding.swNoBallRebowl.isChecked();
        rules.noBallRuns = parseIntOrDefault(textOf(binding.etNoBallRuns), 1, 0);
        rules.freeHitEnabled = binding.swFreeHit.isChecked();
        rules.lastManBatting = binding.swLastManBatting.isChecked();
        rules.sixIsOut = binding.swSixIsOut.isChecked();
        match.houseRules = rules;

        String batTeam = getBattingFirstTeam();
        String bowlTeam = MatchEntity.TEAM_A.equals(batTeam) ? MatchEntity.TEAM_B : MatchEntity.TEAM_A;

        binding.btnStartMatch.setEnabled(false);
        repository.getIoExecutor().execute(() -> {
            long matchId = repository.getMatchDao().insertMatch(match);
            long strikerId = 0, nonStrikerId = 0, bowlerId = 0;

            int order = 1;
            for (DraftPlayer dp : roster) {
                long playerId = repository.getOrCreatePlayerSync(dp.name);
                repository.getMatchDao().insertMatchPlayer(
                        new MatchPlayerEntity(matchId, playerId, dp.side, order, order)
                );
                order++;
                if (dp == strikerDraft) strikerId = playerId;
                if (dp == nonStrikerDraft) nonStrikerId = playerId;
                if (dp == bowlerDraft) bowlerId = playerId;
            }

            InningsEntity innings1 = new InningsEntity(
                    matchId, 1, batTeam, bowlTeam, strikerId, nonStrikerId, bowlerId, 0
            );
            repository.getInningsDao().insert(innings1);

            runOnUiThread(() -> {
                Intent i = new Intent(this, ScoringActivity.class);
                i.putExtra(ScoringActivity.EXTRA_MATCH_ID, matchId);
                startActivity(i);
                finish();
            });
        });
    }

    private String textOf(EditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private int parseIntOrDefault(String s, int def, int min) {
        if (TextUtils.isEmpty(s)) return def;
        try {
            int val = Integer.parseInt(s);
            return Math.max(min, val);
        } catch (NumberFormatException e) {
            return def;
        }
    }
}

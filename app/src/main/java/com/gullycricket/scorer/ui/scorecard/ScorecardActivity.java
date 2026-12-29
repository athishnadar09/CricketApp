package com.gullycricket.scorer.ui.scorecard;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;
import com.gullycricket.scorer.R;
import com.gullycricket.scorer.data.entity.BallEventEntity;
import com.gullycricket.scorer.data.entity.InningsEntity;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.model.MatchPlayerWithDetails;
import com.gullycricket.scorer.data.repo.CricketRepository;
import com.gullycricket.scorer.databinding.ActivityScorecardBinding;
import com.gullycricket.scorer.scoring.BatterStats;
import com.gullycricket.scorer.scoring.BowlerStats;
import com.gullycricket.scorer.scoring.FallOfWicket;
import com.gullycricket.scorer.scoring.InningsState;
import com.gullycricket.scorer.scoring.ManOfTheMatchCalculator;
import com.gullycricket.scorer.scoring.MatchStateEngine;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ScorecardActivity extends AppCompatActivity {

    public static final String EXTRA_MATCH_ID = "extra_match_id";

    private ActivityScorecardBinding binding;
    private CricketRepository repository;
    private long matchId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityScorecardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        matchId = getIntent().getLongExtra(EXTRA_MATCH_ID, -1);
        if (matchId <= 0) {
            finish();
            return;
        }

        repository = CricketRepository.getInstance(this);
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnShare.setOnClickListener(v -> shareScorecardImage());

        loadScorecard();
    }

    private void loadScorecard() {
        repository.getIoExecutor().execute(() -> {
            MatchEntity match = repository.getMatchDao().getMatchByIdSync(matchId);
            if (match == null) return;
            List<MatchPlayerWithDetails> players = repository.getMatchDao().getMatchPlayersSync(matchId);
            List<InningsEntity> inningsList = repository.getInningsDao().getInningsForMatchSync(matchId);
            Map<Long, List<BallEventEntity>> eventsByInnings = new HashMap<>();

            for (InningsEntity inn : inningsList) {
                List<BallEventEntity> events = repository.getBallEventDao().getEventsForInningsSync(inn.id);
                eventsByInnings.put(inn.id, events);
            }

            List<ManOfTheMatchCalculator.PlayerScore> motmRanked =
                    ManOfTheMatchCalculator.calculate(match, players, inningsList, eventsByInnings);

            runOnUiThread(() -> {
                binding.tvMatchHeader.setText(match.teamAName + " vs " + match.teamBName);
                String banner = (match.winnerSummary != null && !match.winnerSummary.isEmpty())
                        ? match.winnerSummary : "Match In Progress";
                binding.tvResultBanner.setText(banner);

                binding.tvTossInfo.setText(formatTossText(match));
                binding.containerMotm.removeAllViews();
                if (!motmRanked.isEmpty()) {
                    addMotmSection(match, motmRanked);
                }

                binding.containerInnings.removeAllViews();
            });

            for (InningsEntity inn : inningsList) {
                List<BallEventEntity> events = eventsByInnings.get(inn.id);
                InningsState state = MatchStateEngine.replay(match, inn, players, events);
                String batName = MatchEntity.TEAM_A.equals(inn.battingTeam) ? match.teamAName : match.teamBName;

                runOnUiThread(() -> addInningsSection(batName, inn.inningsNumber, state, match.ballsPerOver));
            }
        });
    }

    private String formatTossText(MatchEntity match) {
        String winnerName = MatchEntity.TEAM_B.equals(match.tossWinnerTeam)
                ? match.teamBName : match.teamAName;
        String decision = MatchEntity.DECISION_BOWL.equals(match.tossDecision) ? "bowl" : "bat";
        if (match.tossCall != null && !match.tossCall.isEmpty()
                && match.tossCoinResult != null && !match.tossCoinResult.isEmpty()) {
            String callerName = MatchEntity.TEAM_B.equals(match.tossCallerTeam)
                    ? match.teamBName : match.teamAName;
            String prettyCall = "HEADS".equals(match.tossCall) ? "Heads" : "Tails";
            String prettyResult = "HEADS".equals(match.tossCoinResult) ? "Heads" : "Tails";
            return String.format(Locale.US,
                    "Toss: %s won (called %s, %s) and chose to %s • Caller: %s",
                    winnerName, prettyCall, prettyResult, decision, callerName);
        }
        return String.format(Locale.US, "Toss: %s won the toss and chose to %s", winnerName, decision);
    }

    private void addMotmSection(MatchEntity match, List<ManOfTheMatchCalculator.PlayerScore> ranked) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(getColor(R.color.bg_card));
        card.setPadding(24, 20, 24, 20);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = 12;
        card.setLayoutParams(lp);

        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        boolean isCompleted = MatchEntity.STATUS_COMPLETED.equals(match.status);
        title.setText(isCompleted ? "MAN OF THE MATCH" : "TOP PERFORMERS (LIVE MOTM)");
        title.setTextColor(getColor(R.color.accent_primary));
        title.setTextSize(13f);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        title.setLayoutParams(titleLp);
        headerRow.addView(title);

        if (isCompleted) {
            MaterialButton btnOverride = new MaterialButton(this, null, com.google.android.material.R.attr.borderlessButtonStyle);
            btnOverride.setText("Override");
            btnOverride.setTextSize(12f);
            btnOverride.setTextColor(getColor(R.color.accent_boundary));
            btnOverride.setMinHeight(0);
            btnOverride.setMinimumHeight(0);
            btnOverride.setPadding(12, 4, 12, 4);
            btnOverride.setOnClickListener(v -> showMotmOverrideDialog(match, ranked));
            headerRow.addView(btnOverride);
        }
        card.addView(headerRow);

        ManOfTheMatchCalculator.PlayerScore winner = ManOfTheMatchCalculator.resolveWinner(match, ranked);
        boolean overridden = ManOfTheMatchCalculator.isOverridden(match, ranked);
        if (winner != null) {
            TextView tvWinner = new TextView(this);
            String label = winner.playerName + " (" + winner.totalPoints + " pts)"
                    + (overridden ? " • Manual Override" : "");
            tvWinner.setText(label);
            tvWinner.setTextColor(getColor(R.color.text_primary));
            tvWinner.setTextSize(18f);
            tvWinner.setTypeface(null, android.graphics.Typeface.BOLD);
            tvWinner.setPadding(0, 4, 0, 8);
            card.addView(tvWinner);
        }

        int topCount = Math.min(3, ranked.size());
        for (int i = 0; i < topCount; i++) {
            ManOfTheMatchCalculator.PlayerScore ps = ranked.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, 6, 0, 6);

            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            TextView tvName = new TextView(this);
            String statsSuffix = ps.getStatsSummary().isEmpty() ? "" : " (" + ps.getStatsSummary() + ")";
            tvName.setText((i + 1) + ". " + ps.playerName + statsSuffix);
            tvName.setTextColor(getColor(R.color.text_primary));
            tvName.setTextSize(14f);
            tvName.setTypeface(null, i == 0 ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
            tvName.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvPts = new TextView(this);
            tvPts.setText(ps.totalPoints + " pts");
            tvPts.setTextColor(getColor(i == 0 ? R.color.accent_primary : R.color.text_secondary));
            tvPts.setTextSize(14f);
            tvPts.setTypeface(null, android.graphics.Typeface.BOLD);

            line.addView(tvName);
            line.addView(tvPts);
            row.addView(line);

            TextView tvBreak = new TextView(this);
            tvBreak.setText("   " + ps.getBreakdownText());
            tvBreak.setTextColor(getColor(R.color.text_secondary));
            tvBreak.setTextSize(12f);
            row.addView(tvBreak);

            card.addView(row);
        }

        binding.containerMotm.addView(card);
    }

    private void showMotmOverrideDialog(MatchEntity match, List<ManOfTheMatchCalculator.PlayerScore> ranked) {
        List<String> labels = new ArrayList<>();
        List<Long> playerIds = new ArrayList<>();

        labels.add("Auto (#1: " + ranked.get(0).playerName + " — " + ranked.get(0).totalPoints + " pts)");
        playerIds.add(0L);

        int selectedIndex = 0;
        for (int i = 0; i < ranked.size(); i++) {
            ManOfTheMatchCalculator.PlayerScore ps = ranked.get(i);
            labels.add(ps.playerName + " (" + ps.totalPoints + " pts)");
            playerIds.add(ps.playerId);
            if (match.manOfTheMatchOverridePlayerId == ps.playerId) {
                selectedIndex = i + 1;
            }
        }

        final int[] chosen = {selectedIndex};
        new AlertDialog.Builder(this)
                .setTitle("Override Man of the Match")
                .setSingleChoiceItems(labels.toArray(new String[0]), selectedIndex, (d, which) -> chosen[0] = which)
                .setPositiveButton("Save", (d, w) -> {
                    long newId = playerIds.get(chosen[0]);
                    repository.getIoExecutor().execute(() -> {
                        match.manOfTheMatchOverridePlayerId = newId;
                        repository.getMatchDao().updateMatch(match);
                        loadScorecard();
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addInningsSection(String teamName, int innNum, InningsState state, int bpo) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(getColor(R.color.bg_card));
        card.setPadding(24, 24, 24, 24);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = 24;
        card.setLayoutParams(lp);

        TextView header = new TextView(this);
        header.setText(String.format(Locale.US, "%s (%d%s Inn): %d/%d (%s ov) • CRR %.2f",
                teamName, innNum, innNum == 1 ? "st" : "nd",
                state.totalRuns, state.wickets, state.getOversString(), state.getCurrentRunRate()));
        header.setTextSize(17f);
        header.setTextColor(getColor(R.color.accent_primary));
        header.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(header);

        // Batting Header
        card.addView(makeTableRow("BATTER", "R", "B", "4s", "6s", "SR", true));
        for (BatterStats bs : state.battingOrder) {
            if (!bs.hasBatted) continue;
            card.addView(makeTableRow(
                    bs.playerName + "\n" + bs.getStatusText(),
                    String.valueOf(bs.runs),
                    String.valueOf(bs.ballsFaced),
                    String.valueOf(bs.fours),
                    String.valueOf(bs.sixes),
                    String.format(Locale.US, "%.0f", bs.getStrikeRate()),
                    false
            ));
        }

        TextView extras = new TextView(this);
        extras.setText(String.format(Locale.US, "Extras: %d (Wd %d, NB %d, B %d)",
                state.getTotalExtras(), state.extrasWide, state.extrasNoBall, state.extrasBye));
        extras.setTextColor(getColor(R.color.text_secondary));
        extras.setTextSize(13f);
        extras.setPadding(0, 12, 0, 12);
        card.addView(extras);

        // Bowling Header
        card.addView(makeTableRow("BOWLER", "O", "M", "R", "W", "ECON", true));
        for (BowlerStats bws : state.bowlingOrder) {
            if (bws.legalBallsBowled == 0 && bws.runsConceded == 0) continue;
            card.addView(makeTableRow(
                    bws.playerName,
                    bws.getOversString(bpo),
                    String.valueOf(bws.maidens),
                    String.valueOf(bws.runsConceded),
                    String.valueOf(bws.wickets),
                    String.format(Locale.US, "%.1f", bws.getEconomy(bpo)),
                    false
            ));
        }

        if (!state.fallOfWickets.isEmpty()) {
            StringBuilder fow = new StringBuilder("Fall of Wickets: ");
            for (int i = 0; i < state.fallOfWickets.size(); i++) {
                FallOfWicket f = state.fallOfWickets.get(i);
                if (i > 0) fow.append(", ");
                fow.append(f.teamRuns).append("-").append(f.wicketNumber)
                        .append(" (").append(f.batterName).append(", ").append(f.overString).append(")");
            }
            TextView tvFow = new TextView(this);
            tvFow.setText(fow.toString());
            tvFow.setTextColor(getColor(R.color.text_secondary));
            tvFow.setTextSize(12f);
            tvFow.setPadding(0, 12, 0, 0);
            card.addView(tvFow);
        }

        binding.containerInnings.addView(card);
    }

    private View makeTableRow(String c1, String c2, String c3, String c4, String c5, String c6, boolean isHeader) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 8, 0, 8);

        row.addView(makeCell(c1, 3.2f, Gravity.START, isHeader));
        row.addView(makeCell(c2, 0.8f, Gravity.END, isHeader));
        row.addView(makeCell(c3, 0.8f, Gravity.END, isHeader));
        row.addView(makeCell(c4, 0.8f, Gravity.END, isHeader));
        row.addView(makeCell(c5, 0.8f, Gravity.END, isHeader));
        row.addView(makeCell(c6, 1.1f, Gravity.END, isHeader));
        return row;
    }

    private TextView makeCell(String text, float weight, int gravity, boolean isHeader) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setGravity(gravity);
        tv.setTextSize(isHeader ? 12f : 13f);
        tv.setTextColor(getColor(isHeader ? R.color.text_secondary : R.color.text_primary));
        if (isHeader) tv.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight);
        tv.setLayoutParams(lp);
        return tv;
    }

    private void shareScorecardImage() {
        View target = binding.scorecardContent;
        int w = target.getWidth();
        int h = target.getHeight();
        if (w <= 0 || h <= 0) {
            Toast.makeText(this, "Scorecard not ready yet", Toast.LENGTH_SHORT).show();
            return;
        }
        Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(getColor(R.color.bg_screen));
        target.draw(canvas);

        try {
            File dir = new File(getCacheDir(), "shared_scorecards");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, "scorecard_" + matchId + ".png");
            try (FileOutputStream fos = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            }
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/png");
            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(shareIntent, "Share Scorecard"));
        } catch (Exception e) {
            Toast.makeText(this, "Could not share scorecard: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}

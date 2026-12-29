package com.gullycricket.scorer.ui.scorecard;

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
import com.gullycricket.scorer.scoring.MatchStateEngine;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Locale;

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

            runOnUiThread(() -> {
                binding.tvMatchHeader.setText(match.teamAName + " vs " + match.teamBName);
                String banner = (match.winnerSummary != null && !match.winnerSummary.isEmpty())
                        ? match.winnerSummary : "Match In Progress";
                binding.tvResultBanner.setText(banner);
                binding.containerInnings.removeAllViews();
            });

            for (InningsEntity inn : inningsList) {
                List<BallEventEntity> events = repository.getBallEventDao().getEventsForInningsSync(inn.id);
                InningsState state = MatchStateEngine.replay(match, inn, players, events);
                String batName = MatchEntity.TEAM_A.equals(inn.battingTeam) ? match.teamAName : match.teamBName;

                runOnUiThread(() -> addInningsSection(batName, inn.inningsNumber, state, match.ballsPerOver));
            }
        });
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

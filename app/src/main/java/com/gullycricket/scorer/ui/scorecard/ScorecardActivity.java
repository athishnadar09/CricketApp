package com.gullycricket.scorer.ui.scorecard;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.tabs.TabLayoutMediator;
import com.gullycricket.scorer.R;
import com.gullycricket.scorer.data.entity.BallEventEntity;
import com.gullycricket.scorer.data.entity.InningsEntity;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.model.MatchPlayerWithDetails;
import com.gullycricket.scorer.data.repo.CricketRepository;
import com.gullycricket.scorer.databinding.ActivityScorecardBinding;
import com.gullycricket.scorer.scoring.InningsState;
import com.gullycricket.scorer.scoring.ManOfTheMatchCalculator;
import com.gullycricket.scorer.scoring.MatchStateEngine;
import com.gullycricket.scorer.ui.scorecard.adapter.ScorecardPagerAdapter;
import com.gullycricket.scorer.ui.scorecard.tabs.ScorecardTabFragment;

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
    private ScorecardPagerAdapter pagerAdapter;
    private long matchId;

    private static final String[] TAB_TITLES = {"LIVE", "SCORECARD", "COMMENTARY", "GRAPHS", "MATCH INFO"};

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

        setupViewPager();
        loadScorecard();
    }

    private void setupViewPager() {
        pagerAdapter = new ScorecardPagerAdapter(this);
        binding.viewPager.setAdapter(pagerAdapter);
        binding.viewPager.setOffscreenPageLimit(4); // Keep all tabs cached for smooth swiping

        new TabLayoutMediator(binding.tabLayout, binding.viewPager,
                (tab, position) -> tab.setText(TAB_TITLES[position])
        ).attach();

        pagerAdapter.getInfoFragment().setOnMotmOverrideListener(this::loadScorecard);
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

            List<ScorecardTabFragment.InningsDisplayData> displayInnings = new ArrayList<>();
            InningsState activeState = null;
            ScorecardTabFragment.InningsDisplayData inn1Data = null;
            ScorecardTabFragment.InningsDisplayData inn2Data = null;

            for (InningsEntity inn : inningsList) {
                List<BallEventEntity> events = eventsByInnings.get(inn.id);
                InningsState state = MatchStateEngine.replay(match, inn, players, events);
                String batName = MatchEntity.TEAM_A.equals(inn.battingTeam) ? match.teamAName : match.teamBName;
                ScorecardTabFragment.InningsDisplayData data = new ScorecardTabFragment.InningsDisplayData(batName, inn.inningsNumber, state);
                displayInnings.add(data);

                if (inn.inningsNumber == 1) inn1Data = data;
                if (inn.inningsNumber == 2) inn2Data = data;

                activeState = state;
            }

            final InningsState finalActiveState = activeState;
            final ScorecardTabFragment.InningsDisplayData finalInn1 = inn1Data;
            final ScorecardTabFragment.InningsDisplayData finalInn2 = inn2Data;

            runOnUiThread(() -> {
                updateTopHeader(match, finalActiveState, displayInnings);

                // Update fragments
                if (finalActiveState != null) {
                    pagerAdapter.getLiveFragment().updateState(finalActiveState);
                    pagerAdapter.getCommentaryFragment().updateState(finalActiveState);
                }
                pagerAdapter.getScorecardFragment().updateInningsData(displayInnings);
                pagerAdapter.getGraphsFragment().updateGraphData(match, finalInn1, finalInn2);
                pagerAdapter.getInfoFragment().updateInfoData(match, motmRanked);
            });
        });
    }

    private void updateTopHeader(MatchEntity match, InningsState activeState, List<ScorecardTabFragment.InningsDisplayData> innings) {
        binding.tvMatchHeader.setText(String.format("%s vs %s", match.teamAName, match.teamBName));
        binding.tvTeamABadge.setText(getTeamInitials(match.teamAName));
        binding.tvTeamBBadge.setText(getTeamInitials(match.teamBName));
        binding.tvTeamAName.setText(match.teamAName);
        binding.tvTeamBName.setText(match.teamBName);

        // Extract scores for Team A and Team B from innings list
        ScorecardTabFragment.InningsDisplayData teamAInn = null;
        ScorecardTabFragment.InningsDisplayData teamBInn = null;

        if (innings != null) {
            for (ScorecardTabFragment.InningsDisplayData inn : innings) {
                if (match.teamAName.equalsIgnoreCase(inn.teamName)) {
                    teamAInn = inn;
                } else if (match.teamBName.equalsIgnoreCase(inn.teamName)) {
                    teamBInn = inn;
                }
            }
        }

        if (teamAInn != null && teamAInn.state != null) {
            binding.tvTeamAScore.setText(String.format(Locale.US, "%d/%d (%s ov)",
                    teamAInn.state.totalRuns, teamAInn.state.wickets, teamAInn.state.getOversString()));
        } else {
            binding.tvTeamAScore.setText("Yet to bat");
        }

        if (teamBInn != null && teamBInn.state != null) {
            binding.tvTeamBScore.setText(String.format(Locale.US, "%d/%d (%s ov)",
                    teamBInn.state.totalRuns, teamBInn.state.wickets, teamBInn.state.getOversString()));
        } else {
            binding.tvTeamBScore.setText("Yet to bat");
        }

        if (activeState == null) {
            binding.tvCrrMain.setText("CRR 0.00");
            binding.tvRrrMain.setVisibility(View.GONE);
            binding.tvTargetMain.setVisibility(View.GONE);
            binding.tvEquationText.setText("Match ready to start");
            return;
        }

        binding.tvCrrMain.setText(String.format(Locale.US, "CRR %.2f", activeState.getCurrentRunRate()));

        // Check if 2nd Innings is target chase
        if (activeState.targetRuns > 0) {
            binding.tvTargetMain.setVisibility(View.VISIBLE);
            binding.tvTargetMain.setText(String.format(Locale.US, "TARGET %d", activeState.targetRuns));

            double rrr = activeState.getRequiredRunRate();
            if (Double.isInfinite(rrr) || Double.isNaN(rrr)) {
                binding.tvRrrMain.setVisibility(View.GONE);
            } else {
                binding.tvRrrMain.setVisibility(View.VISIBLE);
                binding.tvRrrMain.setText(String.format(Locale.US, "RRR %.2f", rrr));
            }

            int runsNeeded = activeState.getRunsNeeded();
            int ballsRem = activeState.getBallsRemaining();

            if (activeState.totalRuns >= activeState.targetRuns) {
                binding.tvEquationText.setText(String.format(Locale.US, "%s won the match!", getBattingTeamName(match, innings)));
            } else if (activeState.isInningsOver) {
                binding.tvEquationText.setText(match.winnerSummary != null && !match.winnerSummary.isEmpty()
                        ? match.winnerSummary : "Innings completed");
            } else {
                binding.tvEquationText.setText(String.format(Locale.US,
                        "Need %d runs from %d balls to win", runsNeeded, ballsRem));
            }
        } else {
            binding.tvRrrMain.setVisibility(View.GONE);
            binding.tvTargetMain.setVisibility(View.GONE);
            String banner = (match.winnerSummary != null && !match.winnerSummary.isEmpty())
                    ? match.winnerSummary : String.format(Locale.US, "1st Innings • %s batting", getBattingTeamName(match, innings));
            binding.tvEquationText.setText(banner);
        }
    }

    private String getBattingTeamName(MatchEntity match, List<ScorecardTabFragment.InningsDisplayData> innings) {
        if (innings == null || innings.isEmpty()) return match.teamAName;
        return innings.get(innings.size() - 1).teamName;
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

    private void shareScorecardImage() {
        View target = binding.getRoot();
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

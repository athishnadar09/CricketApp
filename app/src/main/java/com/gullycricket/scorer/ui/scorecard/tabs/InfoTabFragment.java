package com.gullycricket.scorer.ui.scorecard.tabs;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.gullycricket.scorer.R;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.model.HouseRules;
import com.gullycricket.scorer.data.repo.CricketRepository;
import com.gullycricket.scorer.databinding.FragmentTabInfoBinding;
import com.gullycricket.scorer.scoring.ManOfTheMatchCalculator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InfoTabFragment extends Fragment {

    public interface OnMotmOverrideListener {
        void onMotmOverrideUpdated();
    }

    private FragmentTabInfoBinding binding;
    private MatchEntity match;
    private List<ManOfTheMatchCalculator.PlayerScore> motmRanked;
    private OnMotmOverrideListener overrideListener;

    public static InfoTabFragment newInstance() {
        return new InfoTabFragment();
    }

    public void setOnMotmOverrideListener(OnMotmOverrideListener listener) {
        this.overrideListener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTabInfoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        renderInfo();
    }

    public void updateInfoData(MatchEntity match, List<ManOfTheMatchCalculator.PlayerScore> motmRanked) {
        this.match = match;
        this.motmRanked = motmRanked;
        if (binding != null) {
            renderInfo();
        }
    }

    private void renderInfo() {
        if (binding == null || match == null) return;

        // 1. Result & Toss
        String banner = (match.winnerSummary != null && !match.winnerSummary.isEmpty())
                ? match.winnerSummary : "Match In Progress";
        binding.tvInfoResult.setText(banner);
        binding.tvInfoToss.setText(formatTossText(match));
        binding.tvInfoOversConfig.setText(String.format(Locale.US,
                "Overs: %d overs per innings (%d balls per over)", match.totalOvers, match.ballsPerOver));

        // 2. House Rules
        HouseRules rules = match.houseRules != null ? match.houseRules : new HouseRules();
        StringBuilder hr = new StringBuilder();
        hr.append("• Wide Rebowl: ").append(rules.wideRebowl ? "YES" : "NO").append("\n");
        hr.append("• No Ball Rebowl: ").append(rules.noBallRebowl ? "YES" : "NO").append("\n");
        hr.append("• Free Hit Enabled: ").append(rules.freeHitEnabled ? "YES" : "NO").append("\n");
        hr.append("• 6 Is Out: ").append(rules.sixIsOut ? "YES" : "NO").append("\n");
        hr.append("• Last Man Batting: ").append(rules.lastManBatting ? "YES" : "NO");
        binding.tvInfoHouseRules.setText(hr.toString());

        // 3. Man of the Match Section
        binding.containerInfoMotm.removeAllViews();
        if (motmRanked != null && !motmRanked.isEmpty()) {
            addMotmSection(match, motmRanked);
        }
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
        LinearLayout card = new LinearLayout(requireContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.bg_card));
        card.setPadding(32, 24, 32, 24);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = 24;
        card.setLayoutParams(lp);

        LinearLayout headerRow = new LinearLayout(requireContext());
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(requireContext());
        boolean isCompleted = MatchEntity.STATUS_COMPLETED.equals(match.status);
        title.setText(isCompleted ? "MAN OF THE MATCH" : "TOP PERFORMERS (LIVE MOTM)");
        title.setTextColor(ContextCompat.getColor(requireContext(), R.color.broadcast_gold));
        title.setTextSize(13f);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        title.setLayoutParams(titleLp);
        headerRow.addView(title);

        if (isCompleted) {
            MaterialButton btnOverride = new MaterialButton(requireContext(), null, com.google.android.material.R.attr.borderlessButtonStyle);
            btnOverride.setText("Override");
            btnOverride.setTextSize(12f);
            btnOverride.setTextColor(ContextCompat.getColor(requireContext(), R.color.accent_boundary));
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
            TextView tvWinner = new TextView(requireContext());
            String label = winner.playerName + " (" + winner.totalPoints + " pts)"
                    + (overridden ? " • Manual Override" : "");
            tvWinner.setText(label);
            tvWinner.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
            tvWinner.setTextSize(18f);
            tvWinner.setTypeface(null, android.graphics.Typeface.BOLD);
            tvWinner.setPadding(0, 4, 0, 12);
            card.addView(tvWinner);
        }

        int topCount = Math.min(3, ranked.size());
        for (int i = 0; i < topCount; i++) {
            ManOfTheMatchCalculator.PlayerScore ps = ranked.get(i);
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, 6, 0, 6);

            LinearLayout line = new LinearLayout(requireContext());
            line.setOrientation(LinearLayout.HORIZONTAL);
            TextView tvName = new TextView(requireContext());
            String statsSuffix = ps.getStatsSummary().isEmpty() ? "" : " (" + ps.getStatsSummary() + ")";
            tvName.setText((i + 1) + ". " + ps.playerName + statsSuffix);
            tvName.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
            tvName.setTextSize(14f);
            tvName.setTypeface(null, i == 0 ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
            tvName.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvPts = new TextView(requireContext());
            tvPts.setText(ps.totalPoints + " pts");
            tvPts.setTextColor(ContextCompat.getColor(requireContext(), i == 0 ? R.color.broadcast_gold : R.color.text_secondary));
            tvPts.setTextSize(14f);
            tvPts.setTypeface(null, android.graphics.Typeface.BOLD);

            line.addView(tvName);
            line.addView(tvPts);
            row.addView(line);

            TextView tvBreak = new TextView(requireContext());
            tvBreak.setText("   " + ps.getBreakdownText());
            tvBreak.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            tvBreak.setTextSize(12f);
            row.addView(tvBreak);

            card.addView(row);
        }

        binding.containerInfoMotm.addView(card);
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
        new AlertDialog.Builder(requireContext())
                .setTitle("Override Man of the Match")
                .setSingleChoiceItems(labels.toArray(new String[0]), selectedIndex, (d, which) -> chosen[0] = which)
                .setPositiveButton("Save", (d, w) -> {
                    long newId = playerIds.get(chosen[0]);
                    CricketRepository repo = CricketRepository.getInstance(requireContext());
                    repo.getIoExecutor().execute(() -> {
                        match.manOfTheMatchOverridePlayerId = newId;
                        repo.getMatchDao().updateMatch(match);
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                if (overrideListener != null) {
                                    overrideListener.onMotmOverrideUpdated();
                                }
                            });
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

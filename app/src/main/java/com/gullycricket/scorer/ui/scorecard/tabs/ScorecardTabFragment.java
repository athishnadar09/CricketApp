package com.gullycricket.scorer.ui.scorecard.tabs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.gullycricket.scorer.R;
import com.gullycricket.scorer.databinding.FragmentTabScorecardBinding;
import com.gullycricket.scorer.databinding.ItemBatterRowBinding;
import com.gullycricket.scorer.databinding.ItemBowlerRowBinding;
import com.gullycricket.scorer.databinding.ItemInningsScorecardBinding;
import com.gullycricket.scorer.scoring.BatterStats;
import com.gullycricket.scorer.scoring.BowlerStats;
import com.gullycricket.scorer.scoring.FallOfWicket;
import com.gullycricket.scorer.scoring.InningsState;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ScorecardTabFragment extends Fragment {

    public static class InningsDisplayData {
        public String teamName;
        public int inningsNumber;
        public InningsState state;

        public InningsDisplayData(String teamName, int inningsNumber, InningsState state) {
            this.teamName = teamName;
            this.inningsNumber = inningsNumber;
            this.state = state;
        }
    }

    private FragmentTabScorecardBinding binding;
    private List<InningsDisplayData> inningsDataList = new ArrayList<>();

    public static ScorecardTabFragment newInstance() {
        return new ScorecardTabFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTabScorecardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        renderInningsList();
    }

    public void updateInningsData(List<InningsDisplayData> list) {
        this.inningsDataList = list != null ? list : new ArrayList<>();
        if (binding != null) {
            renderInningsList();
        }
    }

    private void renderInningsList() {
        if (binding == null) return;
        binding.containerScorecardInnings.removeAllViews();

        for (int i = 0; i < inningsDataList.size(); i++) {
            InningsDisplayData data = inningsDataList.get(i);
            addInningsCard(data, i == inningsDataList.size() - 1); // Expand the latest innings by default
        }
    }

    private void addInningsCard(InningsDisplayData data, boolean defaultExpanded) {
        ItemInningsScorecardBinding cardBinding = ItemInningsScorecardBinding.inflate(
                getLayoutInflater(), binding.containerScorecardInnings, false);

        InningsState state = data.state;

        // Title
        String suffix = data.inningsNumber == 1 ? "ST" : "ND";
        cardBinding.tvInningsTitle.setText(String.format(Locale.US, "%d%s INNINGS - %s",
                data.inningsNumber, suffix, data.teamName.toUpperCase()));

        // Score Summary
        cardBinding.tvInningsScoreSummary.setText(String.format(Locale.US, "%d/%d (%s ov)",
                state.totalRuns, state.wickets, state.getOversString()));

        // Expand / Collapse Toggle
        final boolean[] isExpanded = {defaultExpanded};
        cardBinding.layoutInningsContent.setVisibility(isExpanded[0] ? View.VISIBLE : View.GONE);
        cardBinding.ivExpandIcon.setImageResource(isExpanded[0] ? R.drawable.ic_expand_less : R.drawable.ic_expand_more);

        cardBinding.layoutInningsHeader.setOnClickListener(v -> {
            isExpanded[0] = !isExpanded[0];
            cardBinding.layoutInningsContent.setVisibility(isExpanded[0] ? View.VISIBLE : View.GONE);
            cardBinding.ivExpandIcon.setImageResource(isExpanded[0] ? R.drawable.ic_expand_less : R.drawable.ic_expand_more);
        });

        // 1. Batting Table
        cardBinding.containerBattingRows.removeAllViews();
        List<String> yetToBatNames = new ArrayList<>();

        for (BatterStats bs : state.battingOrder) {
            if (bs.hasBatted) {
                ItemBatterRowBinding rowBinding = ItemBatterRowBinding.inflate(getLayoutInflater(), cardBinding.containerBattingRows, false);
                boolean isStriker = (bs.playerId == state.strikerId);
                String name = (isStriker ? "* " : "") + bs.playerName;

                rowBinding.tvBatterName.setText(name);
                rowBinding.tvDismissalSubtext.setText(bs.getStatusText());
                rowBinding.tvBatterRuns.setText(String.valueOf(bs.runs));
                rowBinding.tvBatterBalls.setText(String.valueOf(bs.ballsFaced));
                rowBinding.tvBatterFours.setText(String.valueOf(bs.fours));
                rowBinding.tvBatterSixes.setText(String.valueOf(bs.sixes));
                rowBinding.tvBatterSr.setText(String.format(Locale.US, "%.1f", bs.getStrikeRate()));

                cardBinding.containerBattingRows.addView(rowBinding.getRoot());
            } else {
                yetToBatNames.add(bs.playerName);
            }
        }

        // Extras
        cardBinding.tvExtras.setText(String.format(Locale.US,
                "Extras: %d (Wd %d, NB %d, B %d)",
                state.getTotalExtras(), state.extrasWide, state.extrasNoBall, state.extrasBye));

        // Total
        cardBinding.tvTotalScore.setText(String.format(Locale.US,
                "TOTAL: %d/%d (%s Overs, CRR: %.2f)",
                state.totalRuns, state.wickets, state.getOversString(), state.getCurrentRunRate()));

        // Yet To Bat
        if (!yetToBatNames.isEmpty()) {
            cardBinding.layoutYetToBat.setVisibility(View.VISIBLE);
            StringBuilder sb = new StringBuilder();
            for (int k = 0; k < yetToBatNames.size(); k++) {
                if (k > 0) sb.append(", ");
                sb.append(yetToBatNames.get(k));
            }
            cardBinding.tvYetToBat.setText(sb.toString());
        } else {
            cardBinding.layoutYetToBat.setVisibility(View.GONE);
        }

        // 2. Bowling Table
        cardBinding.containerBowlingRows.removeAllViews();
        for (BowlerStats bws : state.bowlingOrder) {
            if (bws.legalBallsBowled == 0 && bws.runsConceded == 0) continue;
            ItemBowlerRowBinding rowBinding = ItemBowlerRowBinding.inflate(getLayoutInflater(), cardBinding.containerBowlingRows, false);
            rowBinding.tvBowlerName.setText(bws.playerName);
            rowBinding.tvBowlerOvers.setText(bws.getOversString(state.ballsPerOver));
            rowBinding.tvBowlerMaidens.setText(String.valueOf(bws.maidens));
            rowBinding.tvBowlerRuns.setText(String.valueOf(bws.runsConceded));
            rowBinding.tvBowlerWickets.setText(String.valueOf(bws.wickets));
            rowBinding.tvBowlerEcon.setText(String.format(Locale.US, "%.1f", bws.getEconomy(state.ballsPerOver)));

            cardBinding.containerBowlingRows.addView(rowBinding.getRoot());
        }

        // 3. Fall Of Wickets
        if (state.fallOfWickets != null && !state.fallOfWickets.isEmpty()) {
            cardBinding.layoutFow.setVisibility(View.VISIBLE);
            StringBuilder fow = new StringBuilder();
            for (int j = 0; j < state.fallOfWickets.size(); j++) {
                FallOfWicket f = state.fallOfWickets.get(j);
                if (j > 0) fow.append(" • ");
                fow.append(f.wicketNumber).append("-").append(f.teamRuns)
                        .append(" (").append(f.batterName).append(", ").append(f.overString).append(" ov)");
            }
            cardBinding.tvFow.setText(fow.toString());
        } else {
            cardBinding.layoutFow.setVisibility(View.GONE);
        }

        binding.containerScorecardInnings.addView(cardBinding.getRoot());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

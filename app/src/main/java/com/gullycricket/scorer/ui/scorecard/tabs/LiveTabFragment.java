package com.gullycricket.scorer.ui.scorecard.tabs;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.gullycricket.scorer.R;
import com.gullycricket.scorer.databinding.FragmentTabLiveBinding;
import com.gullycricket.scorer.databinding.ItemBatterRowBinding;
import com.gullycricket.scorer.databinding.ItemBowlerRowBinding;
import com.gullycricket.scorer.scoring.BallSummary;
import com.gullycricket.scorer.scoring.BatterStats;
import com.gullycricket.scorer.scoring.BowlerStats;
import com.gullycricket.scorer.scoring.FallOfWicket;
import com.gullycricket.scorer.scoring.InningsState;

import java.util.Locale;

public class LiveTabFragment extends Fragment {

    private FragmentTabLiveBinding binding;
    private InningsState currentState;

    public static LiveTabFragment newInstance() {
        return new LiveTabFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTabLiveBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        renderState();
    }

    public void updateState(InningsState state) {
        this.currentState = state;
        if (binding != null) {
            renderState();
        }
    }

    private void renderState() {
        if (binding == null || currentState == null) return;

        // 1. Current Batters
        binding.containerLiveBatters.removeAllViews();
        BatterStats striker = currentState.getStrikerStats();
        BatterStats nonStriker = currentState.getNonStrikerStats();

        if (striker != null) {
            addLiveBatterRow(striker, true);
        }
        if (nonStriker != null) {
            addLiveBatterRow(nonStriker, false);
        }
        if (striker == null && nonStriker == null) {
            TextView tvEmpty = new TextView(requireContext());
            tvEmpty.setText("No active batters");
            tvEmpty.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            tvEmpty.setPadding(16, 16, 16, 16);
            binding.containerLiveBatters.addView(tvEmpty);
        }

        // 2. Current Bowler
        binding.containerLiveBowler.removeAllViews();
        BowlerStats bowler = currentState.getCurrentBowlerStats();
        if (bowler != null) {
            addLiveBowlerRow(bowler);
        } else {
            TextView tvEmpty = new TextView(requireContext());
            tvEmpty.setText("No active bowler");
            tvEmpty.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            tvEmpty.setPadding(16, 16, 16, 16);
            binding.containerLiveBowler.addView(tvEmpty);
        }

        // 3. This Over Balls
        binding.containerThisOverBalls.removeAllViews();
        if (currentState.currentOverBalls != null && !currentState.currentOverBalls.isEmpty()) {
            for (BallSummary bs : currentState.currentOverBalls) {
                addBallBadge(bs);
            }
        } else {
            TextView tvEmpty = new TextView(requireContext());
            tvEmpty.setText("Over in progress...");
            tvEmpty.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            tvEmpty.setPadding(8, 8, 8, 8);
            binding.containerThisOverBalls.addView(tvEmpty);
        }

        // 4. Partnership & Last Wicket
        computePartnershipAndLastWicket();
    }

    private void addLiveBatterRow(BatterStats bs, boolean isStriker) {
        ItemBatterRowBinding rowBinding = ItemBatterRowBinding.inflate(getLayoutInflater(), binding.containerLiveBatters, false);
        String name = (isStriker ? "* " : "") + bs.playerName;
        rowBinding.tvBatterName.setText(name);
        rowBinding.tvDismissalSubtext.setText(isStriker ? "on strike" : "non-striker");
        rowBinding.tvBatterRuns.setText(String.valueOf(bs.runs));
        rowBinding.tvBatterBalls.setText(String.valueOf(bs.ballsFaced));
        rowBinding.tvBatterFours.setText(String.valueOf(bs.fours));
        rowBinding.tvBatterSixes.setText(String.valueOf(bs.sixes));
        rowBinding.tvBatterSr.setText(String.format(Locale.US, "%.1f", bs.getStrikeRate()));
        binding.containerLiveBatters.addView(rowBinding.getRoot());
    }

    private void addLiveBowlerRow(BowlerStats bws) {
        ItemBowlerRowBinding rowBinding = ItemBowlerRowBinding.inflate(getLayoutInflater(), binding.containerLiveBowler, false);
        rowBinding.tvBowlerName.setText(bws.playerName);
        rowBinding.tvBowlerOvers.setText(bws.getOversString(currentState.ballsPerOver));
        rowBinding.tvBowlerMaidens.setText(String.valueOf(bws.maidens));
        rowBinding.tvBowlerRuns.setText(String.valueOf(bws.runsConceded));
        rowBinding.tvBowlerWickets.setText(String.valueOf(bws.wickets));
        rowBinding.tvBowlerEcon.setText(String.format(Locale.US, "%.1f", bws.getEconomy(currentState.ballsPerOver)));
        binding.containerLiveBowler.addView(rowBinding.getRoot());
    }

    private void addBallBadge(BallSummary bs) {
        TextView tv = new TextView(requireContext());
        tv.setText(bs.shortLabel);
        tv.setTextSize(12f);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        tv.setTextColor(Color.WHITE);
        tv.setGravity(android.view.Gravity.CENTER);

        int bgColor;
        if (bs.isWicket) {
            bgColor = ContextCompat.getColor(requireContext(), R.color.ball_wicket);
        } else if (bs.event != null && bs.event.extraType != null && !"NONE".equals(bs.event.extraType)) {
            bgColor = ContextCompat.getColor(requireContext(), R.color.ball_extra);
        } else if (bs.event != null && bs.event.runsScored == 6) {
            bgColor = ContextCompat.getColor(requireContext(), R.color.ball_six);
        } else if (bs.event != null && bs.event.runsScored == 4) {
            bgColor = ContextCompat.getColor(requireContext(), R.color.ball_four);
        } else if (bs.event != null && bs.event.runsScored == 0) {
            bgColor = ContextCompat.getColor(requireContext(), R.color.ball_dot);
        } else {
            bgColor = ContextCompat.getColor(requireContext(), R.color.ball_run);
        }

        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(bgColor);
        tv.setBackground(shape);

        int sizePx = (int) (34 * getResources().getDisplayMetrics().density);
        ViewGroup.MarginLayoutParams lp = new ViewGroup.MarginLayoutParams(sizePx, sizePx);
        lp.rightMargin = (int) (6 * getResources().getDisplayMetrics().density);
        tv.setLayoutParams(lp);

        binding.containerThisOverBalls.addView(tv);
    }

    private void computePartnershipAndLastWicket() {
        // Calculate partnership from deliveries since last wicket
        int partnerRuns = 0;
        int partnerBalls = 0;
        int lastWicketIndex = -1;

        if (currentState.allDeliveries != null) {
            for (int i = currentState.allDeliveries.size() - 1; i >= 0; i--) {
                BallSummary bs = currentState.allDeliveries.get(i);
                if (bs.isWicket) {
                    lastWicketIndex = i;
                    break;
                }
            }
            int startIndex = lastWicketIndex + 1;
            for (int i = startIndex; i < currentState.allDeliveries.size(); i++) {
                BallSummary bs = currentState.allDeliveries.get(i);
                if (bs.event != null) {
                    partnerRuns += (bs.event.extraRuns + bs.event.runsScored);
                    if (bs.isLegalBall) partnerBalls++;
                }
            }
        }

        binding.tvPartnershipText.setText(String.format(Locale.US, "%d runs off %d balls", partnerRuns, partnerBalls));

        // Last Wicket
        if (currentState.fallOfWickets != null && !currentState.fallOfWickets.isEmpty()) {
            FallOfWicket fow = currentState.fallOfWickets.get(currentState.fallOfWickets.size() - 1);
            binding.tvLastWicketText.setText(String.format(Locale.US, "%s - %d/%d (%s ov)",
                    fow.batterName, fow.teamRuns, fow.wicketNumber, fow.overString));
        } else {
            binding.tvLastWicketText.setText("None");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

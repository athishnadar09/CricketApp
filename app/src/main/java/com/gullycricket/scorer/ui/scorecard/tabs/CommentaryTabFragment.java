package com.gullycricket.scorer.ui.scorecard.tabs;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gullycricket.scorer.R;
import com.gullycricket.scorer.data.entity.BallEventEntity;
import com.gullycricket.scorer.databinding.FragmentTabCommentaryBinding;
import com.gullycricket.scorer.databinding.ItemCommentaryBallBinding;
import com.gullycricket.scorer.scoring.BallSummary;
import com.gullycricket.scorer.scoring.InningsState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class CommentaryTabFragment extends Fragment {

    private FragmentTabCommentaryBinding binding;
    private CommentaryAdapter adapter;
    private InningsState currentState;

    public static CommentaryTabFragment newInstance() {
        return new CommentaryTabFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTabCommentaryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.rvCommentary.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CommentaryAdapter();
        binding.rvCommentary.setAdapter(adapter);
        renderCommentary();
    }

    public void updateState(InningsState state) {
        this.currentState = state;
        if (adapter != null) {
            renderCommentary();
        }
    }

    private void renderCommentary() {
        if (currentState == null || currentState.allDeliveries == null) return;
        List<BallSummary> reversed = new ArrayList<>(currentState.allDeliveries);
        Collections.reverse(reversed); // Latest balls first
        adapter.setItems(reversed, currentState);
    }

    private class CommentaryAdapter extends RecyclerView.Adapter<CommentaryAdapter.ViewHolder> {

        private List<BallSummary> deliveries = new ArrayList<>();
        private InningsState state;

        public void setItems(List<BallSummary> deliveries, InningsState state) {
            this.deliveries = deliveries;
            this.state = state;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemCommentaryBallBinding b = ItemCommentaryBallBinding.inflate(
                    LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(b);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            BallSummary bs = deliveries.get(position);
            holder.bind(bs, position);
        }

        @Override
        public int getItemCount() {
            return deliveries.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            private final ItemCommentaryBallBinding itemBinding;

            ViewHolder(ItemCommentaryBallBinding binding) {
                super(binding.getRoot());
                this.itemBinding = binding;
            }

            void bind(BallSummary bs, int position) {
                // Show Over Header if this ball is the first delivery of an over (last in list order)
                boolean isFirstBallOfOver = (position == deliveries.size() - 1)
                        || (position < deliveries.size() - 1 && deliveries.get(position + 1).overNumber != bs.overNumber);

                if (isFirstBallOfOver && bs.overNumber > 1) {
                    itemBinding.layoutOverHeader.setVisibility(View.VISIBLE);
                    itemBinding.tvOverHeaderSummary.setText(String.format(Locale.US,
                            "END OF OVER %d", bs.overNumber - 1));
                } else {
                    itemBinding.layoutOverHeader.setVisibility(View.GONE);
                }

                // Ball over notation: e.g. 7.2
                itemBinding.tvCommentaryOverNumber.setText(String.format(Locale.US, "%d.%d", bs.overNumber - 1, bs.ballInOver));

                // Outcome chip
                itemBinding.tvCommentaryBadge.setText(bs.shortLabel);
                int bgColor = getBadgeColor(bs);

                GradientDrawable shape = new GradientDrawable();
                shape.setShape(GradientDrawable.OVAL);
                shape.setColor(bgColor);
                itemBinding.tvCommentaryBadge.setBackground(shape);

                // Auto Commentary Text
                itemBinding.tvCommentaryText.setText(generateCommentaryText(bs));
            }

            private int getBadgeColor(BallSummary bs) {
                if (bs.isWicket) {
                    return ContextCompat.getColor(requireContext(), R.color.ball_wicket);
                } else if (bs.event != null && bs.event.extraType != null && !"NONE".equals(bs.event.extraType)) {
                    return ContextCompat.getColor(requireContext(), R.color.ball_extra);
                } else if (bs.event != null && bs.event.runsScored == 6) {
                    return ContextCompat.getColor(requireContext(), R.color.ball_six);
                } else if (bs.event != null && bs.event.runsScored == 4) {
                    return ContextCompat.getColor(requireContext(), R.color.ball_four);
                } else if (bs.event != null && bs.event.runsScored == 0) {
                    return ContextCompat.getColor(requireContext(), R.color.ball_dot);
                } else {
                    return ContextCompat.getColor(requireContext(), R.color.ball_run);
                }
            }

            private String generateCommentaryText(BallSummary bs) {
                if (bs.event == null) return "Delivery bowled.";
                BallEventEntity ev = bs.event;

                if (bs.isWicket) {
                    return String.format(Locale.US, "OUT! Wicket falls! %s dismissed (%s).",
                            ev.wicketType != null ? ev.wicketType.replace('_', ' ').toLowerCase() : "wicket",
                            bs.shortLabel);
                } else if (BallEventEntity.EXTRA_WIDE.equals(ev.extraType)) {
                    return String.format(Locale.US, "Wide ball delivered. %d extra run(s).", ev.extraRuns + ev.runsScored);
                } else if (BallEventEntity.EXTRA_NO_BALL.equals(ev.extraType)) {
                    return String.format(Locale.US, "NO BALL! Free hit next. %d run(s) scored off the bat.", ev.runsScored);
                } else if (BallEventEntity.EXTRA_BYE.equals(ev.extraType)) {
                    return String.format(Locale.US, "%d Bye run(s) taken by batters.", ev.runsScored);
                } else if (ev.runsScored == 6) {
                    return "SIX! Smashed high and long over the boundary ropes!";
                } else if (ev.runsScored == 4) {
                    return "FOUR! Raced away across the turf for a boundary!";
                } else if (ev.runsScored == 0) {
                    return "Dot ball. Defended cleanly to the fielder.";
                } else {
                    return String.format(Locale.US, "%d run(s) taken.", ev.runsScored);
                }
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

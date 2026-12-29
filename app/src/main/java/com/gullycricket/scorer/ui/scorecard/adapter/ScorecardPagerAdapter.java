package com.gullycricket.scorer.ui.scorecard.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.gullycricket.scorer.ui.scorecard.tabs.CommentaryTabFragment;
import com.gullycricket.scorer.ui.scorecard.tabs.GraphsTabFragment;
import com.gullycricket.scorer.ui.scorecard.tabs.InfoTabFragment;
import com.gullycricket.scorer.ui.scorecard.tabs.LiveTabFragment;
import com.gullycricket.scorer.ui.scorecard.tabs.ScorecardTabFragment;

public class ScorecardPagerAdapter extends FragmentStateAdapter {

    private final LiveTabFragment liveFragment;
    private final ScorecardTabFragment scorecardFragment;
    private final CommentaryTabFragment commentaryFragment;
    private final GraphsTabFragment graphsFragment;
    private final InfoTabFragment infoFragment;

    public ScorecardPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
        this.liveFragment = LiveTabFragment.newInstance();
        this.scorecardFragment = ScorecardTabFragment.newInstance();
        this.commentaryFragment = CommentaryTabFragment.newInstance();
        this.graphsFragment = GraphsTabFragment.newInstance();
        this.infoFragment = InfoTabFragment.newInstance();
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: return liveFragment;
            case 1: return scorecardFragment;
            case 2: return commentaryFragment;
            case 3: return graphsFragment;
            case 4: return infoFragment;
            default: return liveFragment;
        }
    }

    @Override
    public int getItemCount() {
        return 5;
    }

    public LiveTabFragment getLiveFragment() {
        return liveFragment;
    }

    public ScorecardTabFragment getScorecardFragment() {
        return scorecardFragment;
    }

    public CommentaryTabFragment getCommentaryFragment() {
        return commentaryFragment;
    }

    public GraphsTabFragment getGraphsFragment() {
        return graphsFragment;
    }

    public InfoTabFragment getInfoFragment() {
        return infoFragment;
    }
}

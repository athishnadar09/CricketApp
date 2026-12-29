package com.gullycricket.scorer.ui.scorecard.tabs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.databinding.FragmentTabGraphsBinding;
import com.gullycricket.scorer.scoring.BallSummary;
import com.gullycricket.scorer.scoring.InningsState;
import com.gullycricket.scorer.ui.scorecard.graphs.OversBarChartView;
import com.gullycricket.scorer.ui.scorecard.graphs.RunWormChartView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GraphsTabFragment extends Fragment {

    private FragmentTabGraphsBinding binding;
    private MatchEntity match;
    private ScorecardTabFragment.InningsDisplayData inn1Data;
    private ScorecardTabFragment.InningsDisplayData inn2Data;

    public static GraphsTabFragment newInstance() {
        return new GraphsTabFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTabGraphsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        renderGraphs();
    }

    public void updateGraphData(MatchEntity match,
                                ScorecardTabFragment.InningsDisplayData inn1,
                                ScorecardTabFragment.InningsDisplayData inn2) {
        this.match = match;
        this.inn1Data = inn1;
        this.inn2Data = inn2;
        if (binding != null) {
            renderGraphs();
        }
    }

    private void renderGraphs() {
        if (binding == null || match == null) return;

        int totalOvers = match.totalOvers > 0 ? match.totalOvers : 20;

        RunWormChartView.OversData data1 = buildRunWormData(inn1Data);
        RunWormChartView.OversData data2 = buildRunWormData(inn2Data);

        if (inn1Data != null) binding.legendTeam1Text.setText(inn1Data.teamName);
        if (inn2Data != null) binding.legendTeam2Text.setText(inn2Data.teamName);

        binding.runWormChartView.setData(data1, data2, totalOvers);

        // Render Bar Chart for latest active innings
        ScorecardTabFragment.InningsDisplayData active = inn2Data != null ? inn2Data : inn1Data;
        if (active != null) {
            List<OversBarChartView.OverBar> bars = buildBarData(active.state);
            binding.oversBarChartView.setData(bars, totalOvers);
        }
    }

    private RunWormChartView.OversData buildRunWormData(ScorecardTabFragment.InningsDisplayData data) {
        if (data == null || data.state == null || data.state.allDeliveries == null) return null;
        InningsState state = data.state;
        RunWormChartView.OversData od = new RunWormChartView.OversData();
        od.teamName = data.teamName;

        Map<Integer, Integer> runsMap = new HashMap<>();
        Map<Integer, List<Integer>> wicketsMap = new HashMap<>();

        for (BallSummary bs : state.allDeliveries) {
            int over = bs.overNumber;
            int runs = runsMap.containsKey(over) ? runsMap.get(over) : 0;
            if (bs.event != null) {
                runs += (bs.event.extraRuns + bs.event.runsScored);
            }
            runsMap.put(over, runs);

            if (bs.isWicket) {
                List<Integer> wList = wicketsMap.get(over);
                if (wList == null) {
                    wList = new ArrayList<>();
                    wicketsMap.put(over, wList);
                }
                wList.add(bs.ballInOver);
            }
        }

        int maxCompletedOver = 0;
        for (int ov : runsMap.keySet()) {
            if (ov > maxCompletedOver) maxCompletedOver = ov;
        }

        int runningTotal = 0;
        for (int ov = 1; ov <= maxCompletedOver; ov++) {
            int r = runsMap.containsKey(ov) ? runsMap.get(ov) : 0;
            runningTotal += r;
            od.runsPerOver.add(r);
            od.cumulativeRuns.add(runningTotal);

            List<Integer> w = wicketsMap.containsKey(ov) ? wicketsMap.get(ov) : new ArrayList<>();
            od.wicketsInOver.add(w);
        }

        return od;
    }

    private List<OversBarChartView.OverBar> buildBarData(InningsState state) {
        List<OversBarChartView.OverBar> list = new ArrayList<>();
        if (state == null || state.allDeliveries == null) return list;

        Map<Integer, Integer> runsMap = new HashMap<>();
        Map<Integer, Integer> wicketsMap = new HashMap<>();

        for (BallSummary bs : state.allDeliveries) {
            int over = bs.overNumber;
            int runs = runsMap.containsKey(over) ? runsMap.get(over) : 0;
            if (bs.event != null) {
                runs += (bs.event.extraRuns + bs.event.runsScored);
            }
            runsMap.put(over, runs);

            if (bs.isWicket) {
                int w = wicketsMap.containsKey(over) ? wicketsMap.get(over) : 0;
                wicketsMap.put(over, w + 1);
            }
        }

        int maxCompletedOver = 0;
        for (int ov : runsMap.keySet()) {
            if (ov > maxCompletedOver) maxCompletedOver = ov;
        }

        for (int ov = 1; ov <= maxCompletedOver; ov++) {
            OversBarChartView.OverBar ob = new OversBarChartView.OverBar();
            ob.overNumber = ov;
            ob.runs = runsMap.containsKey(ov) ? runsMap.get(ov) : 0;
            ob.wickets = wicketsMap.containsKey(ov) ? wicketsMap.get(ov) : 0;
            list.add(ob);
        }

        return list;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

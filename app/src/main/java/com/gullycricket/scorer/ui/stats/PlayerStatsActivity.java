package com.gullycricket.scorer.ui.stats;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gullycricket.scorer.R;
import com.gullycricket.scorer.data.entity.BallEventEntity;
import com.gullycricket.scorer.data.entity.InningsEntity;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.model.MatchPlayerWithDetails;
import com.gullycricket.scorer.data.repo.CricketRepository;
import com.gullycricket.scorer.databinding.ActivityPlayerStatsBinding;
import com.gullycricket.scorer.scoring.BatterStats;
import com.gullycricket.scorer.scoring.BowlerStats;
import com.gullycricket.scorer.scoring.InningsState;
import com.gullycricket.scorer.scoring.ManOfTheMatchCalculator;
import com.gullycricket.scorer.scoring.MatchStateEngine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PlayerStatsActivity extends AppCompatActivity {

    private static class CareerStat {
        long playerId;
        String name;
        int runs;
        int ballsFaced;
        int fours;
        int sixes;
        int wickets;
        int ballsBowled;
        int runsConceded;
        int motmAwards;

        CareerStat(long playerId, String name) {
            this.playerId = playerId;
            this.name = name;
        }
    }

    private ActivityPlayerStatsBinding binding;
    private CricketRepository repository;
    private final List<CareerStat> statsList = new ArrayList<>();
    private StatsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPlayerStatsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = CricketRepository.getInstance(this);
        binding.btnBack.setOnClickListener(v -> finish());

        adapter = new StatsAdapter();
        binding.rvStats.setLayoutManager(new LinearLayoutManager(this));
        binding.rvStats.setAdapter(adapter);

        loadCareerStats();
    }

    private void loadCareerStats() {
        repository.getIoExecutor().execute(() -> {
            List<MatchEntity> matches = repository.getMatchDao().getAllMatchesSync();
            Map<Long, CareerStat> map = new HashMap<>();

            for (MatchEntity m : matches) {
                List<MatchPlayerWithDetails> players = repository.getMatchDao().getMatchPlayersSync(m.id);
                List<InningsEntity> inningsList = repository.getInningsDao().getInningsForMatchSync(m.id);
                Map<Long, List<BallEventEntity>> eventsByInnings = new HashMap<>();

                for (InningsEntity inn : inningsList) {
                    List<BallEventEntity> events = repository.getBallEventDao().getEventsForInningsSync(inn.id);
                    eventsByInnings.put(inn.id, events);
                    InningsState state = MatchStateEngine.replay(m, inn, players, events);

                    for (BatterStats bs : state.battingOrder) {
                        if (!bs.hasBatted) continue;
                        CareerStat cs = map.computeIfAbsent(bs.playerId, k -> new CareerStat(bs.playerId, bs.playerName));
                        cs.runs += bs.runs;
                        cs.ballsFaced += bs.ballsFaced;
                        cs.fours += bs.fours;
                        cs.sixes += bs.sixes;
                    }
                    for (BowlerStats bws : state.bowlingOrder) {
                        if (bws.legalBallsBowled == 0 && bws.runsConceded == 0) continue;
                        CareerStat cs = map.computeIfAbsent(bws.playerId, k -> new CareerStat(bws.playerId, bws.playerName));
                        cs.wickets += bws.wickets;
                        cs.ballsBowled += bws.legalBallsBowled;
                        cs.runsConceded += bws.runsConceded;
                    }
                }

                // Count Man of the Match awards for completed matches
                if (MatchEntity.STATUS_COMPLETED.equals(m.status) && !players.isEmpty()) {
                    List<ManOfTheMatchCalculator.PlayerScore> ranked =
                            ManOfTheMatchCalculator.calculate(m, players, inningsList, eventsByInnings);
                    ManOfTheMatchCalculator.PlayerScore winner = ManOfTheMatchCalculator.resolveWinner(m, ranked);
                    if (winner != null && (winner.totalPoints > 0 || m.manOfTheMatchOverridePlayerId > 0)) {
                        CareerStat cs = map.computeIfAbsent(
                                winner.playerId, k -> new CareerStat(winner.playerId, winner.playerName));
                        cs.motmAwards++;
                    }
                }
            }

            List<CareerStat> sorted = new ArrayList<>(map.values());
            Collections.sort(sorted, (a, b) -> Integer.compare(b.runs, a.runs));

            runOnUiThread(() -> {
                statsList.clear();
                statsList.addAll(sorted);
                binding.tvEmpty.setVisibility(statsList.isEmpty() ? View.VISIBLE : View.GONE);
                adapter.notifyDataSetChanged();
            });
        });
    }

    private class StatsAdapter extends RecyclerView.Adapter<StatsAdapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_player_stat, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            CareerStat s = statsList.get(position);
            h.tvName.setText(s.name);
            if (s.motmAwards > 0) {
                h.tvMotmAwards.setVisibility(View.VISIBLE);
                h.tvMotmAwards.setText("MOM: " + s.motmAwards);
            } else {
                h.tvMotmAwards.setVisibility(View.GONE);
            }
            double sr = s.ballsFaced == 0 ? 0.0 : (s.runs * 100.0) / s.ballsFaced;
            h.tvBat.setText(String.format(Locale.US,
                    "Bat: %d runs (%db) • SR %.1f • 4s: %d • 6s: %d",
                    s.runs, s.ballsFaced, sr, s.fours, s.sixes));

            String ov = (s.ballsBowled / 6) + "." + (s.ballsBowled % 6);
            double econ = s.ballsBowled == 0 ? 0.0 : s.runsConceded / (s.ballsBowled / 6.0);
            h.tvBowl.setText(String.format(Locale.US,
                    "Bowl: %d wkts • %s ov • %d runs • Econ %.2f",
                    s.wickets, ov, s.runsConceded, econ));
        }

        @Override
        public int getItemCount() {
            return statsList.size();
        }

        class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvBat, tvBowl, tvMotmAwards;

            VH(View v) {
                super(v);
                tvName = v.findViewById(R.id.tvPlayerName);
                tvBat = v.findViewById(R.id.tvBattingLine);
                tvBowl = v.findViewById(R.id.tvBowlingLine);
                tvMotmAwards = v.findViewById(R.id.tvMotmAwards);
            }
        }
    }
}

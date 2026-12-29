package com.gullycricket.scorer.ui.history;

import android.app.AlertDialog;
import android.content.Intent;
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
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.repo.CricketRepository;
import com.gullycricket.scorer.databinding.ActivityHistoryBinding;
import com.gullycricket.scorer.ui.scorecard.ScorecardActivity;
import com.gullycricket.scorer.ui.scoring.ScoringActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ActivityHistoryBinding binding;
    private CricketRepository repository;
    private final List<MatchEntity> matches = new ArrayList<>();
    private HistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = CricketRepository.getInstance(this);
        binding.btnBack.setOnClickListener(v -> finish());

        adapter = new HistoryAdapter();
        binding.rvHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvHistory.setAdapter(adapter);

        repository.getAllMatchesLive().observe(this, list -> {
            matches.clear();
            if (list != null) matches.addAll(list);
            binding.tvEmpty.setVisibility(matches.isEmpty() ? View.VISIBLE : View.GONE);
            adapter.notifyDataSetChanged();
        });
    }

    private class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {
        private final SimpleDateFormat df = new SimpleDateFormat("dd MMM, HH:mm", Locale.US);

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_match_history, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            MatchEntity m = matches.get(position);
            h.tvTeams.setText(m.teamAName + " vs " + m.teamBName);
            h.tvDate.setText(df.format(new Date(m.createdAt)));

            boolean inProgress = MatchEntity.STATUS_IN_PROGRESS.equals(m.status);
            if (inProgress) {
                h.tvSummary.setText("IN PROGRESS");
                h.tvSummary.setTextColor(getColor(R.color.accent_extra));
                h.tvMeta.setText(m.totalOvers + " overs • Tap to resume scoring");
            } else {
                h.tvSummary.setText((m.winnerSummary != null && !m.winnerSummary.isEmpty())
                        ? m.winnerSummary : "Completed");
                h.tvSummary.setTextColor(getColor(R.color.accent_primary));
                h.tvMeta.setText(m.totalOvers + " overs • Tap for scorecard");
            }

            h.itemView.setOnClickListener(v -> {
                Intent i = new Intent(HistoryActivity.this,
                        inProgress ? ScoringActivity.class : ScorecardActivity.class);
                i.putExtra(inProgress ? ScoringActivity.EXTRA_MATCH_ID : ScorecardActivity.EXTRA_MATCH_ID, m.id);
                startActivity(i);
            });

            h.itemView.setOnLongClickListener(v -> {
                new AlertDialog.Builder(HistoryActivity.this)
                        .setTitle("Delete Match?")
                        .setMessage("Remove " + m.teamAName + " vs " + m.teamBName + "?")
                        .setPositiveButton("Delete", (d, w) ->
                                repository.getIoExecutor().execute(() -> repository.getMatchDao().deleteMatch(m)))
                        .setNegativeButton("Cancel", null)
                        .show();
                return true;
            });
        }

        @Override
        public int getItemCount() {
            return matches.size();
        }

        class VH extends RecyclerView.ViewHolder {
            TextView tvTeams, tvDate, tvSummary, tvMeta;

            VH(View v) {
                super(v);
                tvTeams = v.findViewById(R.id.tvTeams);
                tvDate = v.findViewById(R.id.tvDate);
                tvSummary = v.findViewById(R.id.tvSummary);
                tvMeta = v.findViewById(R.id.tvMeta);
            }
        }
    }
}

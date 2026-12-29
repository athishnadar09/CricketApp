package com.gullycricket.scorer.ui.home;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.gullycricket.scorer.GullyCricketApp;
import com.gullycricket.scorer.data.entity.MatchEntity;
import com.gullycricket.scorer.data.repo.CricketRepository;
import com.gullycricket.scorer.databinding.ActivityHomeBinding;
import com.gullycricket.scorer.ui.history.HistoryActivity;
import com.gullycricket.scorer.ui.players.PlayersActivity;
import com.gullycricket.scorer.ui.scoring.ScoringActivity;
import com.gullycricket.scorer.ui.setup.MatchSetupActivity;
import com.gullycricket.scorer.ui.stats.PlayerStatsActivity;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private CricketRepository repository;
    private long inProgressMatchId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = CricketRepository.getInstance(this);

        binding.btnNewMatch.setOnClickListener(v ->
                startActivity(new Intent(this, MatchSetupActivity.class)));

        binding.btnMatchHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        binding.btnPlayers.setOnClickListener(v ->
                startActivity(new Intent(this, PlayersActivity.class)));

        binding.btnPlayerStats.setOnClickListener(v ->
                startActivity(new Intent(this, PlayerStatsActivity.class)));

        binding.btnResumeMatch.setOnClickListener(v -> {
            if (inProgressMatchId > 0) {
                Intent i = new Intent(this, ScoringActivity.class);
                i.putExtra(ScoringActivity.EXTRA_MATCH_ID, inProgressMatchId);
                startActivity(i);
            }
        });

        binding.btnToggleTheme.setOnClickListener(v -> toggleTheme());

        repository.getAllMatchesLive().observe(this, matches -> {
            MatchEntity active = null;
            if (matches != null) {
                for (MatchEntity m : matches) {
                    if (MatchEntity.STATUS_IN_PROGRESS.equals(m.status)) {
                        active = m;
                        break;
                    }
                }
            }
            if (active != null) {
                inProgressMatchId = active.id;
                binding.tvResumeTeams.setText(active.teamAName + " vs " + active.teamBName);
                binding.cardResumeMatch.setVisibility(View.VISIBLE);
            } else {
                inProgressMatchId = -1;
                binding.cardResumeMatch.setVisibility(View.GONE);
            }
        });
    }

    private void toggleTheme() {
        SharedPreferences prefs = getSharedPreferences(GullyCricketApp.PREFS_NAME, MODE_PRIVATE);
        int current = AppCompatDelegate.getDefaultNightMode();
        int next = (current == AppCompatDelegate.MODE_NIGHT_YES)
                ? AppCompatDelegate.MODE_NIGHT_NO
                : AppCompatDelegate.MODE_NIGHT_YES;
        prefs.edit().putInt(GullyCricketApp.KEY_DARK_MODE, next).apply();
        AppCompatDelegate.setDefaultNightMode(next);
    }
}

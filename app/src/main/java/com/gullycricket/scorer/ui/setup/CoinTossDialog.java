package com.gullycricket.scorer.ui.setup;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.gullycricket.scorer.R;
import com.gullycricket.scorer.data.entity.MatchEntity;

import java.util.Random;

public class CoinTossDialog {

    public interface OnTossCompleteListener {
        void onTossComplete(String callerTeam,
                            String call,
                            String coinResult,
                            String winnerTeam,
                            String decision);

        void onSkipManual();
    }

    public static void show(Context context,
                            String teamAName,
                            String teamBName,
                            OnTossCompleteListener listener) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_coin_toss, null);

        LinearLayout layoutCallStep = view.findViewById(R.id.layoutCallStep);
        RadioGroup rgCallerTeam = view.findViewById(R.id.rgCallerTeam);
        RadioButton rbCallerA = view.findViewById(R.id.rbCallerA);
        RadioButton rbCallerB = view.findViewById(R.id.rbCallerB);
        RadioGroup rgCall = view.findViewById(R.id.rgCall);
        RadioButton rbCallHeads = view.findViewById(R.id.rbCallHeads);

        FrameLayout coinContainer = view.findViewById(R.id.coinContainer);
        TextView tvCoinLetter = view.findViewById(R.id.tvCoinLetter);
        TextView tvCoinLabel = view.findViewById(R.id.tvCoinLabel);
        TextView tvTossResult = view.findViewById(R.id.tvTossResult);

        LinearLayout layoutDecisionStep = view.findViewById(R.id.layoutDecisionStep);
        TextView tvDecisionPrompt = view.findViewById(R.id.tvDecisionPrompt);
        MaterialButton btnChooseBat = view.findViewById(R.id.btnChooseBat);
        MaterialButton btnChooseBowl = view.findViewById(R.id.btnChooseBowl);
        MaterialButton btnDoFlip = view.findViewById(R.id.btnDoFlip);
        MaterialButton btnSkipToss = view.findViewById(R.id.btnSkipToss);

        rbCallerA.setText(teamAName);
        rbCallerB.setText(teamBName);

        float density = context.getResources().getDisplayMetrics().density;
        coinContainer.setCameraDistance(8000f * density);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(view)
                .setCancelable(true)
                .create();

        final String[] resultState = new String[4]; // callerTeam, call, coinResult, winnerTeam
        final boolean[] isFlipping = {false};

        btnSkipToss.setOnClickListener(v -> {
            if (isFlipping[0]) return;
            dialog.dismiss();
            if (listener != null) listener.onSkipManual();
        });

        btnDoFlip.setOnClickListener(v -> {
            if (isFlipping[0]) return;
            isFlipping[0] = true;
            btnDoFlip.setEnabled(false);
            btnSkipToss.setEnabled(false);
            rgCallerTeam.setEnabled(false);
            rgCall.setEnabled(false);
            rbCallerA.setEnabled(false);
            rbCallerB.setEnabled(false);
            layoutDecisionStep.setVisibility(View.GONE);
            tvTossResult.setText("Flipping...");

            final String callerTeam = rbCallerA.isChecked() ? MatchEntity.TEAM_A : MatchEntity.TEAM_B;
            final String call = rbCallHeads.isChecked() ? "HEADS" : "TAILS";
            final boolean isHeadsResult = new Random().nextBoolean();
            final String coinResult = isHeadsResult ? "HEADS" : "TAILS";
            final boolean callerWon = call.equals(coinResult);
            final String winnerTeam = callerWon
                    ? callerTeam
                    : (MatchEntity.TEAM_A.equals(callerTeam) ? MatchEntity.TEAM_B : MatchEntity.TEAM_A);

            resultState[0] = callerTeam;
            resultState[1] = call;
            resultState[2] = coinResult;
            resultState[3] = winnerTeam;

            CoinSoundPlayer.playFlipSound();

            // 6 full flips (1080 deg) + extra 180 if landing on TAILS
            float endAngle = isHeadsResult ? 1800f : 1980f;
            ValueAnimator flipAnim = ValueAnimator.ofFloat(0f, endAngle);
            flipAnim.setDuration(1400L);
            flipAnim.setInterpolator(new DecelerateInterpolator(1.7f));
            flipAnim.addUpdateListener(anim -> {
                float angle = (float) anim.getAnimatedValue();
                float mod = angle % 360f;
                boolean showHeads = mod < 90f || mod >= 270f;
                // Keep text right-side up when coin is rotated past 90..270
                coinContainer.setRotationX(showHeads ? angle : angle + 180f);
                applyCoinFace(coinContainer, tvCoinLetter, tvCoinLabel, showHeads);
            });

            ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(coinContainer, View.SCALE_X, 1f, 1.32f, 1f);
            ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(coinContainer, View.SCALE_Y, 1f, 1.32f, 1f);
            ObjectAnimator lift = ObjectAnimator.ofFloat(coinContainer, View.TRANSLATION_Y, 0f, -48f * density, 0f);
            scaleUpX.setDuration(1400L);
            scaleUpY.setDuration(1400L);
            lift.setDuration(1400L);
            scaleUpX.setInterpolator(new AccelerateDecelerateInterpolator());
            scaleUpY.setInterpolator(new AccelerateDecelerateInterpolator());
            lift.setInterpolator(new AccelerateDecelerateInterpolator());

            AnimatorSet set = new AnimatorSet();
            set.playTogether(flipAnim, scaleUpX, scaleUpY, lift);
            set.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    isFlipping[0] = false;
                    coinContainer.setRotationX(0f);
                    applyCoinFace(coinContainer, tvCoinLetter, tvCoinLabel, isHeadsResult);
                    CoinSoundPlayer.playLandSound();

                    String winnerName = MatchEntity.TEAM_A.equals(winnerTeam) ? teamAName : teamBName;
                    String callerName = MatchEntity.TEAM_A.equals(callerTeam) ? teamAName : teamBName;
                    String prettyResult = isHeadsResult ? "Heads" : "Tails";
                    String prettyCall = "HEADS".equals(call) ? "Heads" : "Tails";

                    tvTossResult.setText("It's " + prettyResult + "! (" + callerName + " called " + prettyCall + ")\n"
                            + winnerName + " won the toss!");
                    tvDecisionPrompt.setText(winnerName + ", choose to:");
                    layoutCallStep.setVisibility(View.GONE);
                    btnDoFlip.setVisibility(View.GONE);
                    btnSkipToss.setVisibility(View.GONE);
                    layoutDecisionStep.setVisibility(View.VISIBLE);
                }
            });
            set.start();
        });

        btnChooseBat.setOnClickListener(v -> {
            dialog.dismiss();
            if (listener != null) {
                listener.onTossComplete(resultState[0], resultState[1], resultState[2], resultState[3], MatchEntity.DECISION_BAT);
            }
        });

        btnChooseBowl.setOnClickListener(v -> {
            dialog.dismiss();
            if (listener != null) {
                listener.onTossComplete(resultState[0], resultState[1], resultState[2], resultState[3], MatchEntity.DECISION_BOWL);
            }
        });

        dialog.show();
    }

    private static void applyCoinFace(FrameLayout container,
                                      TextView letter,
                                      TextView label,
                                      boolean heads) {
        if (heads) {
            container.setBackgroundResource(R.drawable.bg_coin_heads);
            letter.setText("H");
            label.setText("HEADS");
            letter.setTextColor(Color.parseColor("#451A03"));
            label.setTextColor(Color.parseColor("#451A03"));
        } else {
            container.setBackgroundResource(R.drawable.bg_coin_tails);
            letter.setText("T");
            label.setText("TAILS");
            letter.setTextColor(Color.parseColor("#0F172A"));
            label.setTextColor(Color.parseColor("#0F172A"));
        }
    }
}

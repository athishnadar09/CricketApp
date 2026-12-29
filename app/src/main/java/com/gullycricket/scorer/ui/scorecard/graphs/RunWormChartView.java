package com.gullycricket.scorer.ui.scorecard.graphs;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class RunWormChartView extends View {

    public static class OversData {
        public String teamName;
        public int color;
        public List<Integer> runsPerOver = new ArrayList<>();
        public List<Integer> cumulativeRuns = new ArrayList<>();
        public List<List<Integer>> wicketsInOver = new ArrayList<>();
    }

    private OversData team1Data;
    private OversData team2Data;
    private int totalOvers = 20;

    private Paint gridPaint;
    private Paint textPaint;
    private Paint linePaint1;
    private Paint linePaint2;
    private Paint wicketPaint;

    public RunWormChartView(Context context) {
        super(context);
        init();
    }

    public RunWormChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public RunWormChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint.setColor(Color.parseColor("#334155"));
        gridPaint.setStrokeWidth(1.5f);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.parseColor("#94A3B8"));
        textPaint.setTextSize(26f);

        linePaint1 = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint1.setColor(Color.parseColor("#3B82F6"));
        linePaint1.setStrokeWidth(5f);
        linePaint1.setStyle(Paint.Style.STROKE);

        linePaint2 = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint2.setColor(Color.parseColor("#F59E0B"));
        linePaint2.setStrokeWidth(5f);
        linePaint2.setStyle(Paint.Style.STROKE);

        wicketPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        wicketPaint.setColor(Color.parseColor("#EF4444"));
        wicketPaint.setStyle(Paint.Style.FILL);
    }

    public void setData(@Nullable OversData team1, @Nullable OversData team2, int totalOvers) {
        this.team1Data = team1;
        this.team2Data = team2;
        this.totalOvers = Math.max(1, totalOvers);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        float paddingLeft = 60f;
        float paddingBottom = 50f;
        float paddingTop = 20f;
        float paddingRight = 30f;

        float chartWidth = width - paddingLeft - paddingRight;
        float chartHeight = height - paddingTop - paddingBottom;

        if (chartWidth <= 0 || chartHeight <= 0) return;

        // Max runs calculation
        int maxRuns = 100;
        if (team1Data != null && !team1Data.cumulativeRuns.isEmpty()) {
            for (int r : team1Data.cumulativeRuns) if (r > maxRuns) maxRuns = r;
        }
        if (team2Data != null && !team2Data.cumulativeRuns.isEmpty()) {
            for (int r : team2Data.cumulativeRuns) if (r > maxRuns) maxRuns = r;
        }
        maxRuns = ((maxRuns / 20) + 1) * 20;

        // Draw horizontal grid lines & Y labels
        int yGridCount = 4;
        for (int i = 0; i <= yGridCount; i++) {
            float y = paddingTop + chartHeight - (i * (chartHeight / yGridCount));
            canvas.drawLine(paddingLeft, y, width - paddingRight, y, gridPaint);

            int val = (maxRuns * i) / yGridCount;
            canvas.drawText(String.valueOf(val), 10f, y + 8f, textPaint);
        }

        // Draw vertical grid lines & X labels
        int overSteps = Math.min(totalOvers, 5);
        int step = Math.max(1, totalOvers / overSteps);
        for (int ov = 0; ov <= totalOvers; ov += step) {
            float x = paddingLeft + (ov * (chartWidth / totalOvers));
            canvas.drawLine(x, paddingTop, x, paddingTop + chartHeight, gridPaint);
            canvas.drawText(String.valueOf(ov), x - 10f, height - 10f, textPaint);
        }

        // Draw Line 1 (Team 1)
        if (team1Data != null && !team1Data.cumulativeRuns.isEmpty()) {
            drawLineChart(canvas, team1Data, linePaint1, paddingLeft, paddingTop, chartWidth, chartHeight, maxRuns);
        }

        // Draw Line 2 (Team 2)
        if (team2Data != null && !team2Data.cumulativeRuns.isEmpty()) {
            drawLineChart(canvas, team2Data, linePaint2, paddingLeft, paddingTop, chartWidth, chartHeight, maxRuns);
        }
    }

    private void drawLineChart(Canvas canvas, OversData data, Paint linePaint,
                              float paddingLeft, float paddingTop,
                              float chartWidth, float chartHeight, int maxRuns) {
        Path path = new Path();
        float startX = paddingLeft;
        float startY = paddingTop + chartHeight;
        path.moveTo(startX, startY);

        for (int i = 0; i < data.cumulativeRuns.size(); i++) {
            int over = i + 1;
            int runs = data.cumulativeRuns.get(i);

            float x = paddingLeft + (over * (chartWidth / totalOvers));
            float y = paddingTop + chartHeight - ((runs / (float) maxRuns) * chartHeight);

            path.lineTo(x, y);

            // Check for wickets in over
            if (i < data.wicketsInOver.size() && !data.wicketsInOver.get(i).isEmpty()) {
                canvas.drawCircle(x, y, 7f, wicketPaint);
            }
        }
        canvas.drawPath(path, linePaint);
    }
}

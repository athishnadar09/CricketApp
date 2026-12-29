package com.gullycricket.scorer.ui.scorecard.graphs;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class OversBarChartView extends View {

    public static class OverBar {
        public int overNumber;
        public int runs;
        public int wickets;
    }

    private List<OverBar> overBars = new ArrayList<>();
    private int totalOvers = 20;

    private Paint gridPaint;
    private Paint textPaint;
    private Paint barPaint;
    private Paint wicketPaint;

    public OversBarChartView(Context context) {
        super(context);
        init();
    }

    public OversBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public OversBarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint.setColor(Color.parseColor("#334155"));
        gridPaint.setStrokeWidth(1.5f);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.parseColor("#94A3B8"));
        textPaint.setTextSize(24f);

        barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        barPaint.setColor(Color.parseColor("#F59E0B"));

        wicketPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        wicketPaint.setColor(Color.parseColor("#EF4444"));
        wicketPaint.setStyle(Paint.Style.FILL);
    }

    public void setData(List<OverBar> bars, int totalOvers) {
        this.overBars = bars != null ? bars : new ArrayList<>();
        this.totalOvers = Math.max(1, totalOvers);
        invalidate();
    }

    private final RectF barRect = new RectF();

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        float paddingLeft = 50f;
        float paddingBottom = 45f;
        float paddingTop = 25f;
        float paddingRight = 20f;

        float chartWidth = width - paddingLeft - paddingRight;
        float chartHeight = height - paddingTop - paddingBottom;

        if (chartWidth <= 0 || chartHeight <= 0) return;

        int maxRuns = 15;
        for (OverBar b : overBars) {
            if (b.runs > maxRuns) maxRuns = b.runs;
        }
        maxRuns = ((maxRuns / 5) + 1) * 5;

        // Draw horizontal grid lines
        int yGridCount = 3;
        for (int i = 0; i <= yGridCount; i++) {
            float y = paddingTop + chartHeight - (i * (chartHeight / yGridCount));
            canvas.drawLine(paddingLeft, y, width - paddingRight, y, gridPaint);

            int val = (maxRuns * i) / yGridCount;
            canvas.drawText(String.valueOf(val), 10f, y + 8f, textPaint);
        }

        if (overBars.isEmpty()) return;

        int count = Math.max(totalOvers, overBars.size());
        float barWidth = (chartWidth / count) * 0.7f;
        float gap = (chartWidth / count) * 0.3f;

        for (int i = 0; i < overBars.size(); i++) {
            OverBar ob = overBars.get(i);
            float left = paddingLeft + (i * (barWidth + gap)) + (gap / 2);
            float right = left + barWidth;
            float barHeight = (ob.runs / (float) maxRuns) * chartHeight;
            float top = paddingTop + chartHeight - barHeight;
            float bottom = paddingTop + chartHeight;

            barRect.set(left, top, right, bottom);
            canvas.drawRoundRect(barRect, 4f, 4f, barPaint);

            // Draw runs value above bar
            if (ob.runs > 0) {
                canvas.drawText(String.valueOf(ob.runs), left, top - 6f, textPaint);
            }

            // Draw wicket dot
            if (ob.wickets > 0) {
                canvas.drawCircle(left + (barWidth / 2), top - 18f, 6f, wicketPaint);
            }

            // Draw over label
            canvas.drawText(String.valueOf(ob.overNumber), left, height - 8f, textPaint);
        }
    }
}

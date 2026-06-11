package com.smartbuspass.app.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import com.smartbuspass.app.R;

public class RouteTrackerView extends View {

    private String[] stops = new String[0];
    private int currentStopIndex = 0;
    private float progressBetweenStops = 0.0f; // 0.0 to 1.0

    private Paint linePaint;
    private Paint nodePaint;
    private Paint textPaint;

    private int primaryColor;
    private int textPrimaryColor;
    private int textSecondaryColor;
    private int dividerColor;
    private int activeColor;

    private float pulseRadiusOffset = 0f;
    private boolean pulseGrowing = true;

    public RouteTrackerView(Context context) {
        super(context);
        init(context);
    }

    public RouteTrackerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public RouteTrackerView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        primaryColor = context.getColor(R.color.primary);
        textPrimaryColor = context.getColor(R.color.text_primary);
        textSecondaryColor = context.getColor(R.color.text_secondary);
        dividerColor = context.getColor(R.color.divider);
        activeColor = context.getColor(R.color.status_active);

        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setStrokeWidth(6f);
        linePaint.setStyle(Paint.Style.STROKE);

        nodePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        nodePaint.setStyle(Paint.Style.FILL);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextSize(36f);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
    }

    public void setStops(String[] stops) {
        this.stops = stops;
        invalidate();
    }

    public void setProgress(int currentStopIndex, float progress) {
        this.currentStopIndex = currentStopIndex;
        this.progressBetweenStops = progress;
        
        // Update pulse animation step
        if (pulseGrowing) {
            pulseRadiusOffset += 0.8f;
            if (pulseRadiusOffset > 10f) pulseGrowing = false;
        } else {
            pulseRadiusOffset -= 0.8f;
            if (pulseRadiusOffset < 0f) pulseGrowing = true;
        }
        
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (stops == null || stops.length == 0) return;

        int padLeft = 80;
        int padRight = 40;
        int padTop = 60;
        int padBottom = 60;

        float startX = padLeft + 20;
        float height = getHeight() - padTop - padBottom;
        float spacing = height / (stops.length - 1);

        // 1. Draw connecting line segments
        for (int i = 0; i < stops.length - 1; i++) {
            float y1 = padTop + i * spacing;
            float y2 = padTop + (i + 1) * spacing;

            if (i < currentStopIndex) {
                // Completed line (green)
                linePaint.setColor(activeColor);
            } else {
                // Future line (gray)
                linePaint.setColor(dividerColor);
            }
            canvas.drawLine(startX, y1, startX, y2, linePaint);
        }

        // 2. Draw nodes and text labels
        for (int i = 0; i < stops.length; i++) {
            float y = padTop + i * spacing;

            // Determine status color
            if (i < currentStopIndex) {
                // Passed stop
                nodePaint.setColor(activeColor);
                canvas.drawCircle(startX, y, 14f, nodePaint);
            } else if (i == currentStopIndex) {
                // Current stop (pulsing primary)
                nodePaint.setColor(primaryColor);
                nodePaint.setAlpha(80);
                canvas.drawCircle(startX, y, 22f + pulseRadiusOffset, nodePaint);
                nodePaint.setAlpha(255);
                canvas.drawCircle(startX, y, 16f, nodePaint);
            } else {
                // Upcoming stop
                nodePaint.setColor(dividerColor);
                canvas.drawCircle(startX, y, 12f, nodePaint);
            }

            // Draw stop labels
            if (i == currentStopIndex) {
                textPaint.setColor(primaryColor);
                textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            } else if (i < currentStopIndex) {
                textPaint.setColor(textSecondaryColor);
                textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
            } else {
                textPaint.setColor(textPrimaryColor);
                textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
            }

            String stopLabel = stops[i];
            canvas.drawText(stopLabel, startX + 50, y + 12, textPaint);
        }

        // 3. Draw moving bus icon (emoji)
        if (currentStopIndex < stops.length - 1) {
            float yCurrent = padTop + currentStopIndex * spacing;
            float yBus = yCurrent + (progressBetweenStops * spacing);

            // Draw bus symbol
            textPaint.setTextSize(54f);
            canvas.drawText("🚌", startX - 27, yBus + 18, textPaint);
            textPaint.setTextSize(36f); // Reset size
        }
    }
}

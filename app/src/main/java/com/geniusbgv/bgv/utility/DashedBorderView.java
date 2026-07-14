package com.geniusbgv.bgv.utility;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class DashedBorderView extends View {

    private Paint borderPaint;
    private RectF rect;

    public DashedBorderView(Context context) {
        super(context);
        init();
    }

    public DashedBorderView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public DashedBorderView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {

        borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);

        // Equivalent to iOS lineWidth = 1.5
        borderPaint.setStrokeWidth(dpToPx(1.5f));

        // Equivalent color #E2E8F0
        borderPaint.setColor(Color.parseColor("#E2E8F0"));

        // Dash pattern [6,4]
        borderPaint.setPathEffect(new DashPathEffect(
                new float[]{dpToPx(6), dpToPx(4)}, 0));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float inset = dpToPx(2);
        float radius = dpToPx(16);

        rect = new RectF(
                inset,
                inset,
                getWidth() - inset,
                getHeight() - inset
        );

        canvas.drawRoundRect(rect, radius, radius, borderPaint);
    }

    private float dpToPx(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }
}
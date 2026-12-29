package com.nauelltech.nauellclock;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ElectricClockView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE • dd MMMM yyyy", new Locale("id", "ID"));
    private final RectF rect = new RectF();
    private long frame = 0;

    private static final int ELECTRIC = Color.rgb(67, 220, 255);
    private static final int[] SEGMENTS = {
        0b1111110, 0b0110000, 0b1101101, 0b1111001, 0b0110011,
        0b1011011, 0b1011111, 0b1110000, 0b1111111, 0b1111011
    };

    public ElectricClockView(Context context) { super(context); init(); }
    public ElectricClockView(Context context, AttributeSet attrs) { super(context, attrs); init(); }
    public ElectricClockView(Context context, AttributeSet attrs, int defStyle) { super(context, attrs, defStyle); init(); }

    private void init() {
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        text.setColor(0xFFB8F5FF);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        canvas.drawColor(Color.rgb(3, 8, 13));

        float pad = Math.min(w, h) * 0.045f;
        rect.set(pad, pad, w - pad, h - pad);
        glow.setColor(ELECTRIC);
        glow.setStyle(Paint.Style.STROKE);
        glow.setStrokeWidth(2.2f);
        glow.setShadowLayer(18f, 0, 0, ELECTRIC);
        canvas.drawRoundRect(rect, 30f, 30f, glow);
        glow.clearShadowLayer();
        glow.setStrokeWidth(1f);
        glow.setColor(0xFF16485A);
        canvas.drawRoundRect(rect, 30f, 30f, glow);

        drawSparks(canvas, w, h, pad);
        String now = timeFormat.format(new Date());
        drawDigitalTime(canvas, now, w, h);

        text.setTextSize(Math.max(12f, w * 0.032f));
        text.setColor(0xFF83DFF2);
        text.setLetterSpacingCompat(0);
        canvas.drawText(dateFormat.format(new Date()).toUpperCase(new Locale("id", "ID")), w / 2f, h * 0.79f, text);

        Paint brand = new Paint(Paint.ANTI_ALIAS_FLAG);
        brand.setColor(0xFF54717C);
        brand.setTextAlign(Paint.Align.CENTER);
        brand.setTextSize(Math.max(9f, w * 0.021f));
        brand.setLetterSpacingCompat(0);
        canvas.drawText("N A U E L L   T E C H", w / 2f, h * 0.88f, brand);

        frame++;
        postInvalidateDelayed(70);
    }

    private void drawDigitalTime(Canvas canvas, String value, float w, float h) {
        int count = value.length();
        float digitW = w * 0.105f;
        float digitH = h * 0.30f;
        float gap = w * 0.018f;
        float colonW = w * 0.026f;
        float total = digitW * 6 + gap * 5 + colonW * 2 + gap * 2;
        float x = (w - total) / 2f;
        float top = h * 0.27f;
        float thickness = Math.max(4f, digitW * 0.13f);

        for (int i = 0; i < count; i++) {
            char c = value.charAt(i);
            if (c == ':') {
                drawColon(canvas, x + colonW / 2f, top + digitH * 0.48f, thickness);
                x += colonW + gap;
            } else {
                drawDigit(canvas, c - '0', x, top, digitW, digitH, thickness);
                x += digitW + gap;
            }
        }
    }

    private void drawDigit(Canvas canvas, int digit, float x, float y, float w, float h, float t) {
        float half = h / 2f;
        float inset = t * 0.7f;
        float[][] lines = {
            {x + inset, y + inset, x + w - inset, y + inset},
            {x + w - inset, y + inset, x + w - inset, y + half - inset},
            {x + w - inset, y + half + inset, x + w - inset, y + h - inset},
            {x + inset, y + h - inset, x + w - inset, y + h - inset},
            {x + inset, y + half + inset, x + inset, y + h - inset},
            {x + inset, y + inset, x + inset, y + half - inset},
            {x + inset, y + half, x + w - inset, y + half}
        };
        for (int i = 0; i < 7; i++) {
            boolean on = (SEGMENTS[digit] & (1 << (6 - i))) != 0;
            float[] p = lines[i];
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(t);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(on ? ELECTRIC : 0xFF10232B);
            if (on) paint.setShadowLayer(13f, 0, 0, ELECTRIC);
            else paint.clearShadowLayer();
            canvas.drawLine(p[0], p[1], p[2], p[3], paint);
            paint.clearShadowLayer();
        }
    }

    private void drawColon(Canvas canvas, float x, float y, float size) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(ELECTRIC);
        paint.setShadowLayer(12f, 0, 0, ELECTRIC);
        canvas.drawCircle(x, y - size * 1.5f, size * 0.42f, paint);
        canvas.drawCircle(x, y + size * 1.5f, size * 0.42f, paint);
        paint.clearShadowLayer();
    }

    private void drawSparks(Canvas canvas, float w, float h, float pad) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.5f);
        paint.setColor(0xFF59E5FF);
        paint.setShadowLayer(8f, 0, 0, ELECTRIC);
        for (int i = 0; i < 5; i++) {
            float phase = (frame * 0.11f + i * 1.7f);
            float x = pad + 16f + (float)((Math.sin(phase) + 1) * 0.5f) * (w - 2 * pad - 32f);
            float y = pad + 12f + (float)((Math.cos(phase * 0.73f) + 1) * 0.5f) * (h - 2 * pad - 24f);
            Path bolt = new Path();
            bolt.moveTo(x, y);
            bolt.lineTo(x - 5f, y + 7f);
            bolt.lineTo(x + 2f, y + 6f);
            bolt.lineTo(x - 3f, y + 14f);
            canvas.drawPath(bolt, paint);
        }
        paint.clearShadowLayer();
    }
}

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
    private final Paint digital = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Typeface digitalTypeface;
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
        try { digitalTypeface = Typeface.createFromAsset(getContext().getAssets(), "fonts/digital-7.regular.ttf"); }
        catch (RuntimeException ignored) { digitalTypeface = Typeface.create("monospace", Typeface.NORMAL); }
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
        canvas.drawText(dateFormat.format(new Date()).toUpperCase(new Locale("id", "ID")), w / 2f, h * 0.79f, text);

        Paint brand = new Paint(Paint.ANTI_ALIAS_FLAG);
        brand.setColor(0xFF54717C);
        brand.setTextAlign(Paint.Align.CENTER);
        brand.setTextSize(Math.max(9f, w * 0.021f));
        canvas.drawText("N A U E L L   T E C H", w / 2f, h * 0.88f, brand);

        frame++;
        postInvalidateDelayed(70);
    }

    private void drawDigitalTime(Canvas canvas, String value, float w, float h) {
        digital.setTypeface(digitalTypeface);
        digital.setTextAlign(Paint.Align.CENTER);
        digital.setAntiAlias(true);
        digital.setTextSize(h * 0.255f);
        float maxWidth = w * 0.88f;
        float measured = digital.measureText(value);
        if (measured > maxWidth) digital.setTextSize(digital.getTextSize() * maxWidth / measured);

        float baseline = h * 0.56f;
        digital.setColor(ELECTRIC);
        digital.setShadowLayer(24f, 0f, 0f, ELECTRIC);
        canvas.drawText(value, w / 2f, baseline, digital);
        digital.setShadowLayer(8f, 0f, 0f, 0xFFB9F7FF);
        digital.setColor(0xFFE8FCFF);
        canvas.drawText(value, w / 2f, baseline, digital);
        digital.clearShadowLayer();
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

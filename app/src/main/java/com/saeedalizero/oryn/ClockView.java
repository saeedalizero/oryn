package com.saeedalizero.oryn;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.os.Handler;
import android.text.format.DateFormat;

import java.util.Calendar;
import java.util.Locale;

public final class ClockView extends View {
    private static final int STYLE_COUNT = WatchFaceCatalog.LAYOUT_COUNT;
    private static final int THEME_COUNT = WatchFaceCatalog.PALETTE_COUNT;
    private static final int PAGE_COUNT = WatchFaceCatalog.FACE_COUNT;
    private static final Typeface CLOCK_TYPEFACE =
            Typeface.create("sans-serif", Typeface.NORMAL);

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Handler handler = new Handler();
    private final GestureDetector gestures;
    private final RectF leftPanelBounds = new RectF();
    private final RectF rightPanelBounds = new RectF();
    private final RectF accentBounds = new RectF();
    private int page = 0;
    private String timeText = "";
    private String hourText = "";
    private String minuteText = "";
    private String periodText = "";
    private String dateText = "";
    private int currentHourOfDay;
    private int currentMinute;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            if (!ClockLifecyclePolicy.shouldScheduleMinuteTicker(
                    attached, getWindowVisibility() == View.VISIBLE)) {
                return;
            }
            updateTime();
            invalidate();
            scheduleNextMinute();
        }
    };

    private boolean timeChangeReceiverRegistered;
    private boolean attached;
    private final float minimumSwipeDistance;
    private final int minimumFlingVelocity;

    private final BroadcastReceiver timeChangeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateTime();
            invalidate();
            scheduleNextMinute();
        }
    };

    private static final class Palette {
        final int background;
        final int foreground;
        final int secondary;
        final int accent;
        final int surface;

        Palette(int background, int foreground, int secondary, int accent, int surface) {
            this.background = background;
            this.foreground = foreground;
            this.secondary = secondary;
            this.accent = accent;
            this.surface = surface;
        }
    }

    private static final Palette[] PALETTES = createPalettes();

    private static Palette[] createPalettes() {
        Palette[] palettes = new Palette[THEME_COUNT];
        palettes[0] = new Palette(0xFF101116, 0xFFF4F1EA, 0xFFAAAAB4,
                WatchFaceCatalog.getAccentColor(0), 0xFF20232D);
        palettes[1] = new Palette(0xFFF2EDE4, 0xFF24211E, 0xFF77716A,
                WatchFaceCatalog.getAccentColor(1), 0xFFE5DCCE);
        palettes[2] = new Palette(0xFF171326, 0xFFF4F0FF, 0xFFB9B1CC,
                WatchFaceCatalog.getAccentColor(2), 0xFF2B2440);
        palettes[3] = new Palette(0xFF050607, 0xFFF6F7F8, 0xFF8E969D,
                WatchFaceCatalog.getAccentColor(3), 0xFF151A1D);

        for (int i = 4; i < THEME_COUNT; i++) {
            int accent = WatchFaceCatalog.getAccentColor(i);
            int background = blend(0xFF090D14, accent, 0.10f);
            int surface = blend(0xFF171D27, accent, 0.18f);
            int secondary = blend(0xFF929BA8, accent, 0.22f);
            palettes[i] = new Palette(background, 0xFFF4F6FA, secondary, accent, surface);
        }
        return palettes;
    }

    private static int blend(int base, int overlay, float amount) {
        int red = (int) (((base >> 16) & 0xFF) * (1f - amount)
                + ((overlay >> 16) & 0xFF) * amount);
        int green = (int) (((base >> 8) & 0xFF) * (1f - amount)
                + ((overlay >> 8) & 0xFF) * amount);
        int blue = (int) ((base & 0xFF) * (1f - amount) + (overlay & 0xFF) * amount);
        return 0xFF000000 | (red << 16) | (green << 8) | blue;
    }

    public ClockView(Context context) {
        super(context);
        setFocusable(true);

        // Let Android use the normal hardware-accelerated Canvas path where available.
        // The view contains no effects that require forcing software rendering.

        ViewConfiguration configuration = ViewConfiguration.get(context);
        float density = context.getResources().getDisplayMetrics().density;
        minimumSwipeDistance = Math.max(
                configuration.getScaledTouchSlop() * 4f, 48f * density);
        minimumFlingVelocity = configuration.getScaledMinimumFlingVelocity();

        gestures = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent event) {
                return true;
            }

            @Override
            public boolean onFling(MotionEvent first, MotionEvent second,
                                   float velocityX, float velocityY) {
                if (first == null || second == null) {
                    return false;
                }

                float distanceX = second.getX() - first.getX();
                float distanceY = second.getY() - first.getY();

                if (ClockGestureHelper.isHorizontalFling(
                        distanceX, distanceY, velocityX,
                        minimumSwipeDistance, minimumFlingVelocity)) {
                    if (distanceX < 0f) {
                        showNext();
                    } else {
                        showPrevious();
                    }
                    return true;
                }
                return false;
            }
        });

        updateTime();
    }

    private void showNext() {
        page = (page + 1) % PAGE_COUNT;
        updateTime();
        invalidate();
    }

    private void showPrevious() {
        page = (page - 1 + PAGE_COUNT) % PAGE_COUNT;
        updateTime();
        invalidate();
    }

    private void updateTime() {
        Calendar now = Calendar.getInstance();
        boolean use24Hour = DateFormat.is24HourFormat(getContext());
        currentHourOfDay = now.get(Calendar.HOUR_OF_DAY);
        currentMinute = now.get(Calendar.MINUTE);
        hourText = ClockTextFormatter.formatHour(now, use24Hour);
        minuteText = ClockTextFormatter.formatMinute(now);
        periodText = ClockTextFormatter.formatPeriod(now, use24Hour);
        timeText = ClockTextFormatter.formatTime(now, use24Hour);
        dateText = ClockTextFormatter.formatDate(now, Locale.getDefault());
        setContentDescription(timeText + ", " + dateText + ", "
                + WatchFaceCatalog.getFaceName(page));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;

        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_TIME_CHANGED);
        filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        filter.addAction(Intent.ACTION_DATE_CHANGED);
        if (!timeChangeReceiverRegistered) {
            getContext().registerReceiver(timeChangeReceiver, filter);
            timeChangeReceiverRegistered = true;
        }

        refreshTimeAndSchedule();
    }

    @Override
    protected void onDetachedFromWindow() {
        attached = false;
        handler.removeCallbacks(ticker);
        if (timeChangeReceiverRegistered) {
            getContext().unregisterReceiver(timeChangeReceiver);
            timeChangeReceiverRegistered = false;
        }
        super.onDetachedFromWindow();
    }

    /**
     * Refresh immediately after the activity returns to the foreground.
     * Public so MainActivity can resynchronise after the user changes the app's visibility.
     */
    public void refreshTimeAndSchedule() {
        updateTime();
        invalidate();
        scheduleNextMinute();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (ClockLifecyclePolicy.shouldScheduleMinuteTicker(
                attached, visibility == View.VISIBLE)) {
            refreshTimeAndSchedule();
        } else {
            handler.removeCallbacks(ticker);
        }
    }

    private void scheduleNextMinute() {
        handler.removeCallbacks(ticker);
        if (!ClockLifecyclePolicy.shouldScheduleMinuteTicker(
                attached, getWindowVisibility() == View.VISIBLE)) {
            return;
        }
        long delay = ClockTextFormatter.millisUntilNextMinute(System.currentTimeMillis());
        handler.postDelayed(ticker, delay);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return gestures.onTouchEvent(event) || super.onTouchEvent(event);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        Palette palette = PALETTES[(page / STYLE_COUNT) % THEME_COUNT];
        canvas.drawColor(palette.background);

        int style = page % STYLE_COUNT;
        switch (style) {
            case 1:
                drawStacked(canvas, palette);
                break;
            case 2:
                drawAnalog(canvas, palette);
                break;
            case 3:
                drawSplit(canvas, palette);
                break;
            default:
                drawDigital(canvas, palette);
                break;
        }
    }

    private void configureText(float size, int color, Paint.Align align) {
        paint.reset();
        paint.setAntiAlias(true);
        paint.setColor(color);
        paint.setTextAlign(align);
        paint.setTextSize(size);
        paint.setTypeface(CLOCK_TYPEFACE);
    }

    private void drawDigital(Canvas canvas, Palette palette) {
        float width = getWidth();
        float height = getHeight();
        float timeSize = Math.min(width * 0.205f, height * 0.19f);

        drawCenteredFittedText(canvas, timeText, width / 2f, height * 0.51f,
                timeSize, width * 0.92f, palette.foreground);

        drawDate(canvas, palette, height * 0.51f + timeSize * 0.62f);
        drawAccent(canvas, palette, width / 2f, height * 0.51f + timeSize * 0.95f, width * 0.12f);
    }

    private void drawStacked(Canvas canvas, Palette palette) {
        float width = getWidth();
        float height = getHeight();
        float size = Math.min(width * 0.30f, height * 0.22f);

        float maxTimeWidth = width * 0.82f;
        drawCenteredFittedText(canvas, hourText, width / 2f, height * 0.43f,
                size, maxTimeWidth, palette.foreground);
        drawCenteredFittedText(canvas, minuteText, width / 2f, height * 0.65f,
                size, maxTimeWidth, palette.foreground);

        if (!periodText.isEmpty()) {
            configureText(Math.max(14f, size * 0.16f), palette.accent, Paint.Align.CENTER);
            canvas.drawText(periodText, width / 2f, height * 0.70f, paint);
        }
        drawDate(canvas, palette, height * 0.79f);
    }

    private void drawAnalog(Canvas canvas, Palette palette) {
        float width = getWidth();
        float height = getHeight();
        float cx = width / 2f;
        float cy = height * 0.43f;
        float radius = Math.min(width * 0.34f, height * 0.25f);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f, radius * 0.012f));
        paint.setColor(palette.surface);
        canvas.drawCircle(cx, cy, radius, paint);

        paint.setStrokeWidth(Math.max(2f, radius * 0.018f));
        paint.setColor(palette.accent);
        for (int i = 0; i < 12; i++) {
            double angle = Math.PI * 2.0 * i / 12.0 - Math.PI / 2.0;
            float inner = radius * (i % 3 == 0 ? 0.82f : 0.88f);
            float outer = radius * 0.94f;
            canvas.drawLine(
                    cx + (float) Math.cos(angle) * inner,
                    cy + (float) Math.sin(angle) * inner,
                    cx + (float) Math.cos(angle) * outer,
                    cy + (float) Math.sin(angle) * outer,
                    paint);
        }

        float hour = (currentHourOfDay % 12) + currentMinute / 60f;
        float minuteAngle = (float) (Math.PI * 2.0 * currentMinute / 60.0 - Math.PI / 2.0);
        float hourAngle = (float) (Math.PI * 2.0 * hour / 12.0 - Math.PI / 2.0);

        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(palette.foreground);
        paint.setStrokeWidth(Math.max(5f, radius * 0.035f));
        canvas.drawLine(cx, cy,
                cx + (float) Math.cos(hourAngle) * radius * 0.48f,
                cy + (float) Math.sin(hourAngle) * radius * 0.48f, paint);

        paint.setColor(palette.accent);
        paint.setStrokeWidth(Math.max(3f, radius * 0.018f));
        canvas.drawLine(cx, cy,
                cx + (float) Math.cos(minuteAngle) * radius * 0.72f,
                cy + (float) Math.sin(minuteAngle) * radius * 0.72f, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(palette.accent);
        canvas.drawCircle(cx, cy, Math.max(5f, radius * 0.035f), paint);

        drawDate(canvas, palette, height * 0.80f);
    }

    private void drawSplit(Canvas canvas, Palette palette) {
        float width = getWidth();
        float height = getHeight();
        float centerY = height * 0.49f;
        float size = Math.min(width * 0.22f, height * 0.20f);

        leftPanelBounds.set(width * 0.08f, centerY - size * 0.72f,
                width * 0.47f, centerY + size * 0.72f);
        rightPanelBounds.set(width * 0.53f, centerY - size * 0.72f,
                width * 0.92f, centerY + size * 0.72f);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(palette.surface);
        canvas.drawRoundRect(leftPanelBounds, size * 0.22f, size * 0.22f, paint);
        canvas.drawRoundRect(rightPanelBounds, size * 0.22f, size * 0.22f, paint);

        float panelTextSize = size * 0.78f;
        drawCenteredFittedText(canvas, hourText, leftPanelBounds.centerX(),
                centerY + size * 0.27f, panelTextSize,
                leftPanelBounds.width() * 0.84f, palette.foreground);
        drawCenteredFittedText(canvas, minuteText, rightPanelBounds.centerX(),
                centerY + size * 0.27f, panelTextSize,
                rightPanelBounds.width() * 0.84f, palette.foreground);

        if (!periodText.isEmpty()) {
            float periodSize = Math.min(20f * getResources().getDisplayMetrics().scaledDensity,
                    size * 0.24f);
            drawCenteredFittedText(canvas, periodText, width / 2f, height * 0.70f,
                    periodSize, width * 0.40f, palette.accent);
        }
        drawDate(canvas, palette, height * 0.80f);
    }

    private void drawDate(Canvas canvas, Palette palette, float y) {
        float size = Math.min(18f * getResources().getDisplayMetrics().scaledDensity,
                getWidth() * 0.045f);
        drawCenteredFittedText(canvas, dateText, getWidth() / 2f, y,
                size, getWidth() * 0.90f, palette.secondary);
    }

    /** Draw centered text at its preferred size, shrinking only when the available width requires it. */
    private void drawCenteredFittedText(Canvas canvas, String text, float centerX, float baseline,
                                        float preferredSize, float maxWidth, int color) {
        configureText(preferredSize, color, Paint.Align.CENTER);
        float measuredWidth = paint.measureText(text);
        if (measuredWidth > maxWidth && measuredWidth > 0f) {
            float density = getResources().getDisplayMetrics().scaledDensity;
            paint.setTextSize(ClockTextSizing.fittedTextSize(
                    preferredSize, measuredWidth, maxWidth, 12f * density));
        }
        canvas.drawText(text, centerX, baseline, paint);
    }

    private void drawAccent(Canvas canvas, Palette palette, float cx, float cy, float width) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(palette.accent);
        accentBounds.set(cx - width / 2f, cy, cx + width / 2f, cy + 4f);
        canvas.drawRoundRect(accentBounds, 4f, 4f, paint);
    }
}

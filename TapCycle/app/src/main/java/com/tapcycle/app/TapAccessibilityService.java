package com.tapcycle.app;

import android.accessibilityservice.*;
import android.graphics.Path;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.Color;
import android.content.*;
import android.view.accessibility.AccessibilityEvent;

public class TapAccessibilityService extends AccessibilityService {
    static volatile boolean showOverlay = false;
    private WindowManager wm;
    private View bubble;
    private boolean running = false;
    private boolean gestureActive = false;
    private Handler h = new Handler(Looper.getMainLooper());
    private int cycles = 0;
    private Runnable tapLoop;
    private GestureDescription.StrokeDescription leftStroke;

    public static boolean isEnabled(Context c) {
        String s = android.provider.Settings.Secure.getString(
            c.getContentResolver(),
            android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        );
        return s != null && s.contains(c.getPackageName() + "/.TapAccessibilityService");
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        showBubble();
    }

    private Path point(float x, float y) {
        Path p = new Path();
        p.moveTo(x, y);
        return p;
    }

    private void showBubble() {
        if (bubble != null) return;
        TextView b = new TextView(this);
        bubble = b;
        b.setText("▶ شروع");
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setGravity(Gravity.CENTER);
        b.setPadding(20, 14, 20, 14);
        b.setBackgroundColor(0xff0879c9);
        b.setElevation(12);
        b.setOnClickListener(v -> {
            if (running) stop();
            else start();
        });
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            -3
        );
        p.gravity = Gravity.TOP | Gravity.RIGHT;
        p.x = 18;
        p.y = 220;
        wm.addView(bubble, p);
    }

    private void start() {
        if (running || gestureActive) return;
        running = true;
        cycles = 0;
        leftStroke = null;
        update();
        tapLoop = this::dispatchCycle;
        h.post(tapLoop);
    }

    private void dispatchCycle() {
        if (!running || gestureActive) return;

        int w = getResources().getDisplayMetrics().widthPixels;
        int hg = getResources().getDisplayMetrics().heightPixels;

        Path leftPath = point(w * 0.14f, hg * 0.88f);
        Path rightPath = point(w * 0.86f, hg * 0.88f);

        GestureDescription.StrokeDescription nextLeft;
        if (leftStroke == null) {
            nextLeft = new GestureDescription.StrokeDescription(leftPath, 0, 300, true);
        } else {
            nextLeft = leftStroke.continueStroke(leftPath, 0, 300, true);
        }

        GestureDescription.StrokeDescription rightTap =
            new GestureDescription.StrokeDescription(rightPath, 0, 100);

        GestureDescription gesture = new GestureDescription.Builder()
            .addStroke(nextLeft)
            .addStroke(rightTap)
            .build();

        gestureActive = true;
        dispatchGesture(gesture, new GestureResultCallback() {
            @Override
            public void onCompleted(GestureDescription g) {
                gestureActive = false;
                leftStroke = nextLeft;
                if (running) {
                    cycles++;
                    update();
                    h.post(tapLoop);
                } else {
                    releaseLeft();
                }
            }

            @Override
            public void onCancelled(GestureDescription g) {
                gestureActive = false;
                leftStroke = null;
                if (running) stop();
                update();
            }
        }, h);
    }

    private void releaseLeft() {
        if (leftStroke == null) {
            update();
            return;
        }
        int w = getResources().getDisplayMetrics().widthPixels;
        int hg = getResources().getDisplayMetrics().heightPixels;
        Path leftPath = point(w * 0.14f, hg * 0.88f);
        GestureDescription.StrokeDescription ending =
            leftStroke.continueStroke(leftPath, 0, 1, false);
        leftStroke = null;
        dispatchGesture(new GestureDescription.Builder().addStroke(ending).build(),
            new GestureResultCallback() {
                @Override public void onCompleted(GestureDescription g) { update(); }
                @Override public void onCancelled(GestureDescription g) { update(); }
            }, h);
    }

    private void stop() {
        running = false;
        if (tapLoop != null) h.removeCallbacks(tapLoop);
        update();
        if (!gestureActive) releaseLeft();
    }

    private void update() {
        if (bubble instanceof TextView) {
            ((TextView) bubble).setText(running ? "■ توقف · " + cycles : "▶ شروع");
            bubble.setBackgroundColor(running ? 0xffc0392b : 0xff0879c9);
        }
    }

    @Override
    protected boolean onKeyEvent(KeyEvent e) {
        if (e.getAction() == KeyEvent.ACTION_DOWN &&
            (e.getKeyCode() == KeyEvent.KEYCODE_VOLUME_UP ||
             e.getKeyCode() == KeyEvent.KEYCODE_VOLUME_DOWN)) {
            stop();
            return true;
        }
        return super.onKeyEvent(e);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() { stop(); }

    @Override
    public void onDestroy() {
        stop();
        if (bubble != null && wm != null) {
            wm.removeView(bubble);
            bubble = null;
        }
        super.onDestroy();
    }
}
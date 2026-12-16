package dev.lizardbyte.app.sunshineclient;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import org.libsdl.app.SDLActivity;

/** Holds the launch background over SDL's surface until Sunshine presents its first splash frame. */
public final class SunshineActivity extends SDLActivity {
    private View startupCover;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (mLayout != null) {
            startupCover = new View(this);
            startupCover.setBackgroundColor(getColor(R.color.splash_background));
            mLayout.addView(startupCover, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        boolean handled = super.dispatchKeyEvent(event);
        XrSensorStream.sendKeyInput(event);
        return handled;
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent event) {
        boolean handled = super.dispatchGenericMotionEvent(event);
        sendXrInputMotion(event);
        return handled;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        boolean handled = super.dispatchTouchEvent(event);
        sendXrInputMotion(event);
        return handled;
    }

    private void sendXrInputMotion(MotionEvent event) {
        if (!XrSensorStream.isRunning()) return;
        View decor = getWindow() != null ? getWindow().getDecorView() : null;
        int width = decor != null ? decor.getWidth() : 0;
        int height = decor != null ? decor.getHeight() : 0;
        XrSensorStream.sendMotionInput(event, width, height);
    }

    /** Called from the SDL thread after the splash framebuffer has been presented. */
    public void revealStartupSurface() {
        runOnUiThread(() -> {
            View cover = startupCover;
            startupCover = null;
            if (cover != null) {
                cover.postOnAnimation(() -> {
                    ViewGroup parent = (ViewGroup) cover.getParent();
                    if (parent != null) {
                        parent.removeView(cover);
                    }
                });
            }
        });
    }

    /** Runs a bounded DNS-SD scan on the native discovery worker. */
    public String[] discoverSunshineHosts(int timeoutMilliseconds) {
        return SunshineHostDiscovery.discover(this, timeoutMilliseconds);
    }
}

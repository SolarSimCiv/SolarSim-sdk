package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

/**
 * Platform-neutral 2D drawing surface implemented identically on Android Canvas and Desktop Java2D.
 * Zero {@code android.graphics.*} or {@code java.awt.*} leaks inside mod code.
 */
public interface ModCanvas {
    void save();
    void restore();
    void translate(float dx, float dy);
    void scale(float sx, float sy);
    void clipRect(float left, float top, float right, float bottom);

    void drawRect(float left, float top, float right, float bottom, int argbColor, boolean fill, float strokeWidth);
    void drawRoundRect(float left, float top, float right, float bottom, float radius, int argbColor, boolean fill, float strokeWidth);
    void drawCircle(float cx, float cy, float radius, int argbColor, boolean fill, float strokeWidth);
    void drawLine(float x1, float y1, float x2, float y2, int argbColor, float strokeWidth);
    void drawText(String text, float x, float y, float textSize, int argbColor, boolean bold);
    float measureText(String text, float textSize, boolean bold);
    void drawImage(ModId assetId, float left, float top, float right, float bottom, float alpha);
}

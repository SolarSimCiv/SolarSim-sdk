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

    // Since 0.8.8c8.7-snapshot2; earlier games draw nothing for these.
    default void rotate(float degrees) {}
    /** a filled or outlined shape from x, y pairs */
    default void drawPolygon(float[] points, int argbColor, boolean fill, float strokeWidth) {}
    /** one frame of a sprite sheet, counted from 0 along each row */
    default void drawSprite(ModId sheet, int columns, int rows, int frame, float left, float top, float right, float bottom, float alpha) {}
    /** a ship from {@code data/visuals}, its nose along {@code degrees} (0 is right); scale 1 is its size on the map. False if it has no art. */
    default boolean drawShip(ModId ship, float x, float y, float degrees, float scale) { return false; }
    /** text in one of the mod's fonts, or the game's own where that font can't be used */
    default void drawText(String text, float x, float y, float textSize, int argbColor, ModId font) { drawText(text, x, y, textSize, argbColor, false); }
    default float measureText(String text, float textSize, ModId font) { return measureText(text, textSize, false); }
}

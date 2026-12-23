package net.notaglitch.solarsim.api.event;

import net.notaglitch.solarsim.api.ModId;
import net.notaglitch.solarsim.api.client.ClientHandle;
import net.notaglitch.solarsim.api.client.GameScreen;
import net.notaglitch.solarsim.api.client.ModCanvas;

/** Client-side lifecycle, screen, rendering, input, and audio events. */
public final class ClientEvents {
    private ClientEvents() {}

    public static final class ClientStartedEvent extends Event {
        public final ClientHandle client;
        public ClientStartedEvent(ClientHandle client) { this.client = client; }
    }

    public static final class ScreenChangedEvent extends Event {
        public final int previousScreen;
        public final int newScreen;
        public ScreenChangedEvent(int previousScreen, int newScreen) {
            this.previousScreen = previousScreen;
            this.newScreen = newScreen;
        }
    }

    /**
     * The game is about to show another of its screens. Cancelling keeps the player where they were; the title screen, the
     * game itself, the pause menu and Options always open. Since 0.8.8c8.7-snapshot2
     */
    public static final class ScreenOpeningEvent extends CancellableEvent {
        public final GameScreen from;
        public final GameScreen to;
        public ScreenOpeningEvent(GameScreen from, GameScreen to) {
            this.from = from;
            this.to = to;
        }
    }

    public static final class HudRenderEvent extends Event {
        public final ModCanvas canvas;
        public final float width;
        public final float height;
        public final float density;
        public HudRenderEvent(ModCanvas canvas, float width, float height, float density) {
            this.canvas = canvas;
            this.width = width;
            this.height = height;
            this.density = density;
        }
    }

    public static final class WorldRenderEvent extends Event {
        public final ModCanvas canvas;
        public final float width;
        public final float height;
        public final int currentSystemId;
        public WorldRenderEvent(ModCanvas canvas, float width, float height, int currentSystemId) {
            this.canvas = canvas;
            this.width = width;
            this.height = height;
            this.currentSystemId = currentSystemId;
        }
    }

    public static final class GalaxyMapRenderEvent extends Event {
        public final ModCanvas canvas;
        public final float width;
        public final float height;
        public final float panX;
        public final float panY;
        public final float zoom;
        public GalaxyMapRenderEvent(ModCanvas canvas, float width, float height, float panX, float panY, float zoom) {
            this.canvas = canvas;
            this.width = width;
            this.height = height;
            this.panX = panX;
            this.panY = panY;
            this.zoom = zoom;
        }
    }

    public static final class InputKeyEvent extends CancellableEvent {
        public final int keyCode;
        public final char keyChar;
        public final boolean pressed;
        public InputKeyEvent(int keyCode, char keyChar, boolean pressed) {
            this.keyCode = keyCode;
            this.keyChar = keyChar;
            this.pressed = pressed;
        }
    }

    public static final class InputPointerEvent extends CancellableEvent {
        public static final int ACTION_DOWN = 0;
        public static final int ACTION_MOVE = 1;
        public static final int ACTION_UP = 2;

        public final int action;
        public final float x;
        public final float y;
        public final int pointerId;
        public InputPointerEvent(int action, float x, float y, int pointerId) {
            this.action = action;
            this.x = x;
            this.y = y;
            this.pointerId = pointerId;
        }
    }

    public static final class SoundPlayEvent extends CancellableEvent {
        private ModId soundId;
        private float volume;
        public SoundPlayEvent(ModId soundId, float volume) {
            this.soundId = soundId;
            this.volume = volume;
        }
        public ModId soundId() { return soundId; }
        public void setSoundId(ModId soundId) { this.soundId = soundId; }
        public float volume() { return volume; }
        public void setVolume(float volume) { this.volume = Math.max(0f, Math.min(2f, volume)); }
    }
}

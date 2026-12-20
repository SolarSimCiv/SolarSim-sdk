package net.notaglitch.solarsim.api.client;

import net.notaglitch.solarsim.api.ModId;

public interface ModAudio {
    void playSfx(ModId soundId, float volume);
    void playMusic(ModId trackId, boolean loop, float volume);
    void stopMusic();
    void overrideSound(ModId vanillaSoundId, ModId replacementAssetId);
}

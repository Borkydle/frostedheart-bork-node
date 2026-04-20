package com.teammoeg.frostedheart.mixin.client;

import com.teammoeg.frostedheart.bootstrap.reference.FHSoundEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Random;

@Mixin(Minecraft.class)
public class MenuMusicMixin {

    private static SimpleSoundInstance currentMusic = null;
    private static boolean started = false;

    private static final Random RANDOM = new Random();
    private static SoundEvent lastTrack = null;

    private static List<RegistryObject<SoundEvent>> getMenuTracks() {
        return List.of(
                FHSoundEvents.DAMNED_SOULS,
                FHSoundEvents.ARE_WE_ALONE,
                FHSoundEvents.THE_DARKEST_OF_DAY,
                FHSoundEvents.THE_SHEPHERD,
                FHSoundEvents.INTO_THE_STORM,
                FHSoundEvents.FROSTPUNK_THEME,
                FHSoundEvents.STREETS_OF_NEW_LONDON,
                FHSoundEvents.STILL_COLD_WORLD,
                FHSoundEvents.THE_LAST_FLAME
        );
    }

    private static SoundEvent getRandomTrack() {
        List<RegistryObject<SoundEvent>> tracks = getMenuTracks();
        if (tracks.isEmpty()) return null;

        for (int i = 0; i < 5; i++) {
            RegistryObject<SoundEvent> obj = tracks.get(RANDOM.nextInt(tracks.size()));
            if (!obj.isPresent()) continue;

            SoundEvent next = obj.get();

            if (tracks.size() == 1 || next != lastTrack) {
                lastTrack = next;
                return next;
            }
        }

        RegistryObject<SoundEvent> fallback = tracks.get(0);
        return fallback.isPresent() ? fallback.get() : null;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void onTick(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        SoundManager soundManager = mc.getSoundManager();

        // 🔄 Leaving menu → FULL reset
        if (!(mc.screen instanceof TitleScreen)) {
            if (currentMusic != null) {
                soundManager.stop(currentMusic); // 🔥 STOP OLD SOUND
                currentMusic = null;
            }
            started = false;
            return;
        }

        // 🔥 If sound died (reload etc.), allow restart
        if (currentMusic != null && !soundManager.isActive(currentMusic)) {
            started = false;
            currentMusic = null;
        }

        if (started) return;

        // Stop vanilla music
        MusicManager musicManager = mc.getMusicManager();
        if (musicManager != null) {
            musicManager.stopPlaying();
        }

        SoundEvent chosen = getRandomTrack();
        if (chosen == null) return;

        // 🔥 STOP previous just in case
        if (currentMusic != null) {
            soundManager.stop(currentMusic);
        }

        currentMusic = SimpleSoundInstance.forAmbientAddition(chosen);
        soundManager.play(currentMusic);

        started = true;

        System.out.println("[FH] MENU MUSIC: " + chosen);
    }
}
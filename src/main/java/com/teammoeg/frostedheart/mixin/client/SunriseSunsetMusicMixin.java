package com.teammoeg.frostedheart.mixin.client;

import com.teammoeg.frostedheart.bootstrap.reference.FHSoundEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Random;

@Mixin(Minecraft.class)
public class SunriseSunsetMusicMixin {

    private static SimpleSoundInstance currentMusic = null;
    private static boolean playedThisCycle = false;

    private static final Random RANDOM = new Random();
    private static SoundEvent lastTrack = null;

    // 🔥 Lazy lists (safe for mixins)
    private static List<RegistryObject<SoundEvent>> getSunriseTracks() {
        return List.of(
                FHSoundEvents.BRAVE_NEW_WORLD,
                FHSoundEvents.STILL_COLD_WORLD,
                FHSoundEvents.THE_DARKEST_OF_DAY,
                FHSoundEvents.THE_LAST_FLAME
        );
    }

    private static List<RegistryObject<SoundEvent>> getSunsetTracks() {
        return List.of(
                FHSoundEvents.ARE_WE_ALONE,
                FHSoundEvents.DAMNED_SOULS,
                FHSoundEvents.STREETS_OF_NEW_LONDON,
                FHSoundEvents.THE_SHEPHERD
        );
    }

    // 🔥 Safe random (no recursion)
    private static SoundEvent getRandomTrack(List<RegistryObject<SoundEvent>> tracks) {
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
        Level level = mc.level;

        if (level == null) return;

        long time = level.getDayTime() % 24000;

        // ✅ Wide windows so it never misses
        boolean isSunrise = time >= 0 && time <= 1000;
        boolean isSunset = time >= 12000 && time <= 13000;

        SoundManager soundManager = mc.getSoundManager();
        MusicManager musicManager = mc.getMusicManager();

        // 🔴 CRITICAL: keep killing vanilla music every tick
        if (isSunrise || isSunset) {
            if (musicManager != null) {
                musicManager.stopPlaying();
            }
        }

        // 🔄 Outside window → reset everything cleanly
        if (!isSunrise && !isSunset) {
            if (currentMusic != null) {
                soundManager.stop(currentMusic);
                currentMusic = null;
            }
            playedThisCycle = false;
            return;
        }

        // 🔒 Already played this cycle → don't restart
        if (playedThisCycle) return;

        // 🔥 Stop previous custom track just in case
        if (currentMusic != null) {
            soundManager.stop(currentMusic);
            currentMusic = null;
        }

        SoundEvent chosen = isSunrise
                ? getRandomTrack(getSunriseTracks())
                : getRandomTrack(getSunsetTracks());

        if (chosen == null) {
            System.out.println("[FH] No valid sunrise/sunset track");
            return;
        }

        currentMusic = SimpleSoundInstance.forMusic(chosen);
        soundManager.play(currentMusic);

        playedThisCycle = true;

        System.out.println("[FH] " + (isSunrise ? "SUNRISE" : "SUNSET")
                + " MUSIC: " + chosen + " at time " + time);
    }
}
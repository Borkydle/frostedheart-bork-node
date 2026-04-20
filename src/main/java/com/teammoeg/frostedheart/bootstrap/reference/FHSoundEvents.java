/*
 * Copyright (c) 2026 TeamMoeg
 *
 * This file is part of Frosted Heart.
 *
 * Frosted Heart is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * Frosted Heart is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Frosted Heart. If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.teammoeg.frostedheart.bootstrap.reference;

import com.teammoeg.frostedheart.FHMain;

import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class FHSoundEvents {
    
    public FHSoundEvents() {
    }

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, FHMain.MODID);
    public static final RegistryObject<SoundEvent> ICE_CRACKING = makeReference("ice_cracking");
    public static final RegistryObject<SoundEvent> WIND = makeReference("wind");
    // public static final RegistryObject<SoundEvent> TFOA = makeReference("the_fall_of_arcana");
    // Custom sounds
    public static final RegistryObject<SoundEvent> DAMNED_SOULS = makeReference("damned_souls");
    public static final RegistryObject<SoundEvent> ARE_WE_ALONE = makeReference("are_we_alone");
    public static final RegistryObject<SoundEvent> BRAVE_NEW_WORLD = makeReference("brave_new_world");
    public static final RegistryObject<SoundEvent> FROSTPUNK_THEME = makeReference("frostpunk_theme");
    public static final RegistryObject<SoundEvent> INTO_THE_STORM = makeReference("into_the_storm");
    public static final RegistryObject<SoundEvent> STILL_COLD_WORLD = makeReference("still_cold_world");
    public static final RegistryObject<SoundEvent> STREETS_OF_NEW_LONDON = makeReference("streets_of_new_london");
    public static final RegistryObject<SoundEvent> THE_DARKEST_OF_DAY = makeReference("the_darkest_of_day");
    public static final RegistryObject<SoundEvent> THE_SHEPHERD = makeReference("the_shepherd");
    public static final RegistryObject<SoundEvent> THE_LAST_FLAME = makeReference("the_last_flame");
    
    public static RegistryObject<SoundEvent> makeReference(String name){
    	return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(FHMain.rl(name)));
    }
}

/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.registry;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public final class ModSounds {

	public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MetallurgyReforged.MODID);

	public static final RegistryObject<SoundEvent> ALLOYER_AMBIENCE = sound("alloyer_ambience");
	public static final RegistryObject<SoundEvent> ALLOYER_IMPACT = sound("alloyer_impact");
	public static final RegistryObject<SoundEvent> ALLOYER_WINDUP = sound("alloyer_windup");
	public static final RegistryObject<SoundEvent> CRUSHER_AMBIENCE = sound("crusher_ambience");
	public static final RegistryObject<SoundEvent> CRUSHER_IMPACT = sound("crusher_impact");
	public static final RegistryObject<SoundEvent> CRUSHER_WINDUP = sound("crusher_windup");
	public static final RegistryObject<SoundEvent> SUBLIMATION_CHAMBER_AMBIENCE = sound("sublimation_chamber_ambience");
	public static final RegistryObject<SoundEvent> SUBLIMATION_CHAMBER_WINDUP = sound("sublimation_chamber_windup");

	public static final RegistryObject<SoundEvent> METAL_DETECTOR_PING = sound("metal_detector_ping");
	public static final List<RegistryObject<SoundEvent>> METAL_DETECTOR_BEEPS = List.of(
			sound("metal_detector_beep_1"), sound("metal_detector_beep_2"), sound("metal_detector_beep_3"));

	private ModSounds() {}

	private static RegistryObject<SoundEvent> sound(String name)
	{
		return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(MetallurgyReforged.id(name)));
	}
}

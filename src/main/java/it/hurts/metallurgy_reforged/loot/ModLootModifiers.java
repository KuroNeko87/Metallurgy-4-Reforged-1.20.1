/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.loot;

import com.mojang.serialization.Codec;
import it.hurts.metallurgy_reforged.MetallurgyReforged;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModLootModifiers {

	public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> SERIALIZERS =
			DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MetallurgyReforged.MODID);

	public static final RegistryObject<Codec<ToolEffectsLootModifier>> TOOL_EFFECTS = SERIALIZERS.register("tool_effects", ToolEffectsLootModifier.CODEC);

	private ModLootModifiers() {}
}

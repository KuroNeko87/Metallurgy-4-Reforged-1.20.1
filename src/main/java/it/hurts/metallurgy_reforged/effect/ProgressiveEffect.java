/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect;

import it.hurts.metallurgy_reforged.effect.data.EffectBundle;
import it.hurts.metallurgy_reforged.effect.data.PlayerEffectData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Port of IProgressiveEffect: effects that advance in steps, driven by {@link ProgressiveEffectsHandler} */
public interface ProgressiveEffect {

	void onStep(Level level, Player player, ItemStack effectStack, int maxSteps, int step);

	/** Bundle key, same as the 1.12.2 one ("metal_category") */
	String getKey();

	default EffectBundle getBundle(Player player)
	{
		return PlayerEffectData.get(player).bundle(getKey());
	}
}

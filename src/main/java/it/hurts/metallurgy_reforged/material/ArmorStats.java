/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.material;

/**
 * @param damageReduction protection values in 1.12 slot order: [boots, leggings, chestplate, helmet]
 */
public record ArmorStats(int[] damageReduction, int enchantability, int durability, float toughness,
                         double maxHealth, double knockbackResistance, double movementSpeed,
                         double attackSpeed, double reachDistance) {
}

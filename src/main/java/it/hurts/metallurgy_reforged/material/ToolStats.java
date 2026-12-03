/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.material;

public record ToolStats(float efficiency, int harvestLevel, int enchantability, int durability, float damage,
                        double maxHealth, double movementSpeed, double attackDamage, double attackSpeed,
                        double reachDistance) {
}

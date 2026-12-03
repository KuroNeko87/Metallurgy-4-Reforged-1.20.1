/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

/**
 * Reads an entity's Forge persistent data without creating it. Entity#getPersistentData() creates the tag on first
 * call, so calling it from per-tick handlers gave every living entity an empty "ForgeData" tag in the save
 * (audit PRF-002). Writes still go through getPersistentData().
 */
public final class EntityData {

	@Nullable
	private static final MethodHandle FIELD = find();

	private EntityData() {}

	@Nullable
	private static MethodHandle find()
	{
		try
		{
			// field added to Entity by Forge's patches (not obfuscated, so the name is the same in dev and production)
			return MethodHandles.lookup().unreflectGetter(
					net.minecraftforge.fml.util.ObfuscationReflectionHelper.findField(Entity.class, "persistentData"));
		}
		catch (ReflectiveOperationException | RuntimeException e)
		{
			return null;
		}
	}

	/** @return the entity's persistent data, or null if it has none yet (never creates it) */
	@Nullable
	public static CompoundTag peek(Entity entity)
	{
		if (FIELD == null)
			return entity.getPersistentData();  // fallback: same behaviour as before
		try
		{
			return (CompoundTag) FIELD.invoke(entity);
		}
		catch (Throwable t)
		{
			return entity.getPersistentData();
		}
	}
}

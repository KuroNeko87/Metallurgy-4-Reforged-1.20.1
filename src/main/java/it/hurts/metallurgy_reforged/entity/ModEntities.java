/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.entity;

import it.hurts.metallurgy_reforged.MetallurgyReforged;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = MetallurgyReforged.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntities {

	public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MetallurgyReforged.MODID);

	public static final RegistryObject<EntityType<VulcaniteTnt>> VULCANITE_TNT = ENTITIES.register("vulcanite_tnt",
			() -> EntityType.Builder.<VulcaniteTnt>of(VulcaniteTnt::new, MobCategory.MISC)
					.fireImmune().sized(0.98F, 0.98F).clientTrackingRange(10).updateInterval(10)
					.build("metallurgy:vulcanite_tnt"));

	public static final RegistryObject<EntityType<PierKnight>> PIER_KNIGHT = ENTITIES.register("pier_knight",
			() -> EntityType.Builder.<PierKnight>of(PierKnight::new, MobCategory.MISC)
					.sized(0.6F, 1.8F).clientTrackingRange(8).build("metallurgy:pier_knight"));

	private ModEntities() {}

	@SubscribeEvent
	public static void onAttributes(EntityAttributeCreationEvent event)
	{
		event.put(PIER_KNIGHT.get(), PierKnight.createAttributes().build());
	}
}

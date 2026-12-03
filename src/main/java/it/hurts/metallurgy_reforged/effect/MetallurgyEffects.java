/*==============================================================================
 = This file is part of Metallurgy 4: Reforged (1.20.1 port)
 = Original source: https://github.com/Davoleo/Metallurgy-4-Reforged
 = Original authors: Davoleo, ItHurtsLikeHell, PierKnight100
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package it.hurts.metallurgy_reforged.effect;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import it.hurts.metallurgy_reforged.config.EffectsConfig;
import it.hurts.metallurgy_reforged.item.tool.ToolType;
import it.hurts.metallurgy_reforged.material.Metal;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import it.hurts.metallurgy_reforged.effect.armor.AdamantineArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.AmordrineArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.AngmallenArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.AstralSilverArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.AtlarusArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.BlackSteelArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.CarmotArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.CelenegilArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.CeruclaseArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.DamascusSteelArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.DeepIronArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.DesichalkosArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.ElectrumArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.EtheriumArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.EximiteArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.HaderothArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.HepatizonArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.IgnatiusArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.InolashiteArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.KalendriteArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.KrikArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.OrichalcumArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.OsmiumArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.OureclaseArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.PlatinumArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.PrometheumArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.QuicksilverArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.SanguiniteArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.ShadowIronArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.ShadowSteelArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.VulcaniteArmorEffect;
import it.hurts.metallurgy_reforged.effect.armor.VyroxeresArmorEffect;
import it.hurts.metallurgy_reforged.effect.weapon.AmordrineWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.AngmallenWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.AstralSilverWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.AtlarusWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.BlackSteelWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.CarmotWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.CelenegilWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.CeruclaseWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.DamascusSteelWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.DeepIronWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.DesichalkosWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.ElectrumWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.EtheriumWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.EximiteWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.HaderothWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.HepatizonWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.IgnatiusWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.InolashiteWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.KrikWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.MidasiumWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.MithrilWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.OureclaseWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.PlatinumWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.QuicksilverWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.SanguiniteWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.ShadowIronWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.ShadowSteelWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.VulcaniteWeaponEffect;
import it.hurts.metallurgy_reforged.effect.weapon.VyroxeresWeaponEffect;
import it.hurts.metallurgy_reforged.effect.tool.AstralSilverToolEffect;
import it.hurts.metallurgy_reforged.effect.tool.CarmotToolEffect;
import it.hurts.metallurgy_reforged.effect.tool.CelenegilToolEffect;
import it.hurts.metallurgy_reforged.effect.tool.CeruclaseToolEffect;
import it.hurts.metallurgy_reforged.effect.tool.DeepIronToolEffect;
import it.hurts.metallurgy_reforged.effect.tool.DesichalkosToolEffect;
import it.hurts.metallurgy_reforged.effect.tool.ElectrumToolEffect;
import it.hurts.metallurgy_reforged.effect.tool.IgnatiusToolEffect;
import it.hurts.metallurgy_reforged.effect.tool.InolashiteToolEffect;
import it.hurts.metallurgy_reforged.effect.tool.KalendriteToolEffect;
import it.hurts.metallurgy_reforged.effect.tool.KrikToolEffect;
import it.hurts.metallurgy_reforged.effect.tool.MidasiumToolEffect;
import it.hurts.metallurgy_reforged.effect.tool.QuicksilverToolEffect;
import it.hurts.metallurgy_reforged.effect.tool.SanguiniteToolEffect;
import it.hurts.metallurgy_reforged.effect.tool.VulcaniteToolEffect;
import it.hurts.metallurgy_reforged.effect.pickaxe.AngmallenPickaxeEffect;
import it.hurts.metallurgy_reforged.effect.pickaxe.DamascusSteelPickaxeEffect;
import it.hurts.metallurgy_reforged.effect.pickaxe.MithrilPickaxeEffect;
import it.hurts.metallurgy_reforged.effect.pickaxe.OureclasePickaxeEffect;
import it.hurts.metallurgy_reforged.effect.pickaxe.ShadowIronPickaxeEffect;
import it.hurts.metallurgy_reforged.effect.hoe.AtlarusHoeEffect;
import it.hurts.metallurgy_reforged.effect.hoe.MidasiumHoeEffect;
import it.hurts.metallurgy_reforged.effect.hoe.PrometheumHoeEffect;
import it.hurts.metallurgy_reforged.effect.all.AdamantineEffect;
import it.hurts.metallurgy_reforged.effect.all.AmordrineEffect;
import it.hurts.metallurgy_reforged.effect.all.HaderothEffect;
import it.hurts.metallurgy_reforged.effect.all.MithrilEffect;
import it.hurts.metallurgy_reforged.effect.all.OrichalcumEffect;
import it.hurts.metallurgy_reforged.effect.all.PlatinumEffect;
import it.hurts.metallurgy_reforged.effect.all.PrometheumEffect;
import it.hurts.metallurgy_reforged.effect.all.SanguiniteEffect;
import it.hurts.metallurgy_reforged.effect.all.ShadowSteelEffect;
import it.hurts.metallurgy_reforged.effect.all.TartariteEffect;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * All the armor/tool effects. Effects are always registered on the Forge event bus; disabled ones (config)
 * simply report level 0.
 */
public final class MetallurgyEffects {

	private static final Table<Metal, EffectCategory, MetallurgyEffect> EFFECTS = HashBasedTable.create();

	private MetallurgyEffects() {}

	/** Called during mod construction, after the metals exist */
	public static void init()
	{
		register(new AdamantineArmorEffect());
		register(new AmordrineArmorEffect());
		register(new AngmallenArmorEffect());
		register(new AstralSilverArmorEffect());
		register(new AtlarusArmorEffect());
		register(new BlackSteelArmorEffect());
		register(new CarmotArmorEffect());
		register(new CelenegilArmorEffect());
		register(new CeruclaseArmorEffect());
		register(new DamascusSteelArmorEffect());
		register(new DeepIronArmorEffect());
		register(new DesichalkosArmorEffect());
		register(new ElectrumArmorEffect());
		register(new EtheriumArmorEffect());
		register(new EximiteArmorEffect());
		register(new HaderothArmorEffect());
		register(new HepatizonArmorEffect());
		register(new IgnatiusArmorEffect());
		register(new InolashiteArmorEffect());
		register(new KalendriteArmorEffect());
		register(new KrikArmorEffect());
		register(new OrichalcumArmorEffect());
		register(new OsmiumArmorEffect());
		register(new OureclaseArmorEffect());
		register(new PlatinumArmorEffect());
		register(new PrometheumArmorEffect());
		register(new QuicksilverArmorEffect());
		register(new SanguiniteArmorEffect());
		register(new ShadowIronArmorEffect());
		register(new ShadowSteelArmorEffect());
		register(new VulcaniteArmorEffect());
		register(new VyroxeresArmorEffect());
		register(new AmordrineWeaponEffect());
		register(new AngmallenWeaponEffect());
		register(new AstralSilverWeaponEffect());
		register(new AtlarusWeaponEffect());
		register(new BlackSteelWeaponEffect());
		register(new CarmotWeaponEffect());
		register(new CelenegilWeaponEffect());
		register(new CeruclaseWeaponEffect());
		register(new DamascusSteelWeaponEffect());
		register(new DeepIronWeaponEffect());
		register(new DesichalkosWeaponEffect());
		register(new ElectrumWeaponEffect());
		register(new EtheriumWeaponEffect());
		register(new EximiteWeaponEffect());
		register(new HaderothWeaponEffect());
		register(new HepatizonWeaponEffect());
		register(new IgnatiusWeaponEffect());
		register(new InolashiteWeaponEffect());
		register(new KrikWeaponEffect());
		register(new MidasiumWeaponEffect());
		register(new MithrilWeaponEffect());
		register(new OureclaseWeaponEffect());
		register(new PlatinumWeaponEffect());
		register(new QuicksilverWeaponEffect());
		register(new SanguiniteWeaponEffect());
		register(new ShadowIronWeaponEffect());
		register(new ShadowSteelWeaponEffect());
		register(new VulcaniteWeaponEffect());
		register(new VyroxeresWeaponEffect());
		register(new AstralSilverToolEffect());
		register(new CarmotToolEffect());
		register(new CelenegilToolEffect());
		register(new CeruclaseToolEffect());
		register(new DeepIronToolEffect());
		register(new DesichalkosToolEffect());
		register(new ElectrumToolEffect());
		register(new IgnatiusToolEffect());
		register(new InolashiteToolEffect());
		register(new KalendriteToolEffect());
		register(new KrikToolEffect());
		register(new MidasiumToolEffect());
		register(new QuicksilverToolEffect());
		register(new SanguiniteToolEffect());
		register(new VulcaniteToolEffect());
		register(new AngmallenPickaxeEffect());
		register(new DamascusSteelPickaxeEffect());
		register(new MithrilPickaxeEffect());
		register(new OureclasePickaxeEffect());
		register(new ShadowIronPickaxeEffect());
		register(new AtlarusHoeEffect());
		register(new MidasiumHoeEffect());
		register(new PrometheumHoeEffect());
		register(new AdamantineEffect());
		register(new AmordrineEffect());
		register(new HaderothEffect());
		register(new MithrilEffect());
		register(new OrichalcumEffect());
		register(new PlatinumEffect());
		register(new PrometheumEffect());
		register(new SanguiniteEffect());
		register(new ShadowSteelEffect());
		register(new TartariteEffect());
		EffectsConfig.register(EFFECTS.values());
	}

	private static void register(MetallurgyEffect effect)
	{
		EFFECTS.put(effect.getMetal(), effect.getCategory(), effect);
		MinecraftForge.EVENT_BUS.register(effect);
	}

	public static Collection<MetallurgyEffect> all()
	{
		return Collections.unmodifiableCollection(EFFECTS.values());
	}

	@Nullable
	public static MetallurgyEffect get(Metal metal, EffectCategory category)
	{
		return EFFECTS.get(metal, category);
	}

	/** @return the effects of the item's metal, plus those of its tartarite paragon metal */
	public static List<MetallurgyEffect> forStack(ItemStack stack, Metal metal, @Nullable ToolType toolType)
	{
		List<MetallurgyEffect> list = forItem(metal, toolType);
		Metal paragon = Paragon.get(stack);
		if (paragon != null && paragon != metal && Paragon.isTartarite(stack))
			list.addAll(forItem(paragon, toolType));
		return list;
	}

	/** @return the effects that apply to a tool of the given type (toolType) or to armor (toolType == null) */
	public static List<MetallurgyEffect> forItem(Metal metal, @Nullable ToolType toolType)
	{
		List<MetallurgyEffect> list = new ArrayList<>();
		for (MetallurgyEffect effect : EFFECTS.row(metal).values())
		{
			if (effect.appliesTo(toolType))
				list.add(effect);
		}
		list.sort((a, b) -> a.getCategory().compareTo(b.getCategory()));
		return list;
	}
}

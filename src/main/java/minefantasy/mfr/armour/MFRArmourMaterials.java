/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.armour;

import minefantasy.mfr.MineFantasyReforged;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;

/** The one armour material all MFR armour shares: no vanilla defence; MFR's own protection is in {@link ArmourEvents} */
public final class MFRArmourMaterials {

	public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, MineFantasyReforged.MOD_ID);

	/**
	 * Layer 0 is tinted (metal colour or dye), layer 1 drawn as is; {@link MFRArmourItem#getArmorTexture} picks the
	 * actual textures
	 */
	public static final DeferredHolder<ArmorMaterial, ArmorMaterial> NO_ARMOUR = ARMOR_MATERIALS.register("mfr_armour", () -> {
		EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
		for (ArmorItem.Type type : ArmorItem.Type.values())
			defense.put(type, 0);
		ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MineFantasyReforged.MOD_ID, "mfr_armour");
		return new ArmorMaterial(defense, 0, SoundEvents.ARMOR_EQUIP_GENERIC, () -> Ingredient.EMPTY,
				List.of(new ArmorMaterial.Layer(id, "", true), new ArmorMaterial.Layer(id, "_overlay", false)), 0F, 0F);
	});

	private MFRArmourMaterials() {}
}

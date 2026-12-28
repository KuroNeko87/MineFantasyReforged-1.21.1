/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * MFR's own data files (materials, fuels, drops, knowledge) use the game's codecs for their ingredients, item stacks
 * and conditions ("neoforge:conditions"), the same syntax as recipes
 */
public final class MFRJson {

	private MFRJson() {}

	/** @return false when the object's "neoforge:conditions" don't hold */
	public static boolean conditionsMatch(JsonObject json, ICondition.IContext context)
	{
		return ICondition.conditionsMatched(new ConditionalOps<>(RegistryOps.create(JsonOps.INSTANCE, RegistryAccess.EMPTY), context), json);
	}

	public static Ingredient ingredient(JsonElement json)
	{
		return Ingredient.CODEC_NONEMPTY.parse(JsonOps.INSTANCE, json).getOrThrow(JsonParseException::new);
	}

	/** {"id", "count", "components"} */
	public static ItemStack itemStack(JsonElement json)
	{
		return ItemStack.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(JsonParseException::new);
	}
}

/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import minefantasy.mfr.init.MFRRecipes;
import minefantasy.mfr.material.CustomMaterial;
import minefantasy.mfr.material.CustomMaterialRegistry;
import minefantasy.mfr.material.CustomMaterialType;
import minefantasy.mfr.material.MaterialHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * {@code {"type": "minefantasyreforged:material", "item": "minefantasyreforged:bar", "material_type": "metal_material",
 * "excluded_materials": ["scrap_wood"]}}: the item made of any material of that type (1.12.2 item_material ingredient).
 */
public record MaterialIngredient(Item item, CustomMaterialType type, Set<String> excluded) implements ICustomIngredient {

	public static final MapCodec<MaterialIngredient> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(MaterialIngredient::item),
			Codec.STRING.xmap(CustomMaterialType::byName, CustomMaterialType::getName).fieldOf("material_type").forGetter(MaterialIngredient::type),
			Codec.STRING.listOf().optionalFieldOf("excluded_materials", List.of()).forGetter(ingredient -> List.copyOf(ingredient.excluded()))
	).apply(instance, (item, type, excluded) -> new MaterialIngredient(item, type, Set.copyOf(excluded))));
	public static final StreamCodec<RegistryFriendlyByteBuf, MaterialIngredient> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.registry(net.minecraft.core.registries.Registries.ITEM), MaterialIngredient::item,
			NeoForgeStreamCodecs.enumCodec(CustomMaterialType.class), MaterialIngredient::type,
			ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), ingredient -> List.copyOf(ingredient.excluded()),
			(item, type, excluded) -> new MaterialIngredient(item, type, Set.copyOf(excluded)));

	public MaterialIngredient
	{
		excluded = Set.copyOf(excluded);
	}

	/** The material ingredient inside an ingredient, or null */
	@Nullable
	public static MaterialIngredient of(Ingredient ingredient)
	{
		return ingredient.getCustomIngredient() instanceof MaterialIngredient material ? material : null;
	}

	@Override
	public boolean test(ItemStack stack)
	{
		if (stack == null || !stack.is(item))
			return false;
		CustomMaterial material = MaterialHelper.getMain(stack);
		return material != CustomMaterialRegistry.NONE && material.getType() == type && !excluded.contains(material.getName());
	}

	public Item getItem()
	{
		return item;
	}

	/** Whether a material of this ingredient's type may be used here */
	public boolean allows(String material)
	{
		return !excluded.contains(material);
	}

	/** One stack per allowed material, for recipe viewers */
	@Override
	public Stream<ItemStack> getItems()
	{
		List<ItemStack> stacks = new ArrayList<>();
		for (CustomMaterial material : CustomMaterialRegistry.getList(type))
			if (!excluded.contains(material.getName()))
				stacks.add(MaterialHelper.construct(item, material.getName()));
		return stacks.isEmpty() ? Stream.of(new ItemStack(item)) : stacks.stream();
	}

	@Override
	public boolean isSimple()
	{
		return false;
	}

	@Override
	public IngredientType<?> getType()
	{
		return MFRRecipes.MATERIAL_INGREDIENT.get();
	}
}

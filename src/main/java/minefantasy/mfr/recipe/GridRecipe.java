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
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import minefantasy.mfr.knowledge.ResearchLogic;
import minefantasy.mfr.knowledge.Skill;
import minefantasy.mfr.knowledge.Skills;
import minefantasy.mfr.material.CustomMaterial;
import minefantasy.mfr.material.CustomMaterialRegistry;
import minefantasy.mfr.material.CustomMaterialType;
import minefantasy.mfr.material.MaterialHelper;
import minefantasy.mfr.heating.Heatable;
import minefantasy.mfr.tool.Tool;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Shared part of the bench recipes (1.12.2 AnvilRecipeBase / CarpenterRecipeBase and their shaped variants): a
 * pattern that may sit anywhere in the bench grid (mirrored too), a crafting tool and tiers, the research it needs and
 * the skill it trains.
 * <p>
 * "Custom material" recipes take their output material from the inputs, and their tool/bench tiers, craft time and
 * research ({@code "research": "tier"} becomes {@code smelt_<metal>}) from that material, as in 1.12.2.
 */
public abstract class GridRecipe implements Recipe<CraftingGrid> {

	/** "research": "tier" asks for the smelt research of the main metal */
	public static final String TIER_RESEARCH = "tier";

	protected final Common common;
	protected final int width;
	protected final int height;
	protected final NonNullList<Ingredient> inputs;
	protected final boolean mirror;
	protected final ItemStack result;
	protected final Tool tool;
	protected final int toolTier;
	protected final int benchTier;
	protected final int time;
	protected final String research;
	@Nullable
	protected final Skill skill;
	protected final int skillXp;
	protected final float vanillaXp;
	protected final boolean customMaterial;
	protected final boolean tierModifyOutputCount;

	/** What a matched recipe makes and what it needs, with the material tiers worked in */
	public record Craft(GridRecipe recipe, ItemStack result, int toolTier, int benchTier, int time, String research) {}

	protected GridRecipe(Common common)
	{
		this.common = common;
		this.width = common.pattern().width();
		this.height = common.pattern().height();
		this.inputs = common.pattern().inputs();
		this.mirror = common.mirror();
		this.result = common.result();
		this.tool = common.tool();
		this.toolTier = common.toolTier();
		this.benchTier = common.benchTier();
		this.time = common.time();
		this.research = common.research();
		this.skill = Skill.byName(common.skill());
		this.skillXp = common.skillXp();
		this.vanillaXp = common.vanillaXp();
		this.customMaterial = common.customMaterial();
		this.tierModifyOutputCount = common.tierModifyOutputCount();
	}

	public Common common()
	{
		return common;
	}

	// ------------------------------------------------------------------ matching

	/** The craft this grid makes, or null */
	@Nullable
	public abstract Craft match(CraftingGrid grid);

	@Override
	public boolean matches(CraftingGrid grid, Level level)
	{
		return match(grid) != null;
	}

	@Override
	public ItemStack assemble(CraftingGrid grid, HolderLookup.Provider access)
	{
		Craft craft = match(grid);
		return craft != null ? craft.result().copy() : ItemStack.EMPTY;
	}

	/** Materials found in a matched region; consistency is checked while matching */
	protected static final class Found {
		@Nullable
		String metal;
		@Nullable
		String wood;

		/** @return false when this cell's material clashes with an earlier one */
		boolean add(ItemStack stack)
		{
			CustomMaterial material = MaterialHelper.getMain(Heatable.unwrap(stack));
			if (material == CustomMaterialRegistry.NONE)
				return true;
			if (material.getType() == CustomMaterialType.METAL_MATERIAL)
			{
				if (metal != null && !metal.equals(material.getName()))
					return false;
				metal = material.getName();
			}
			else if (material.getType() == CustomMaterialType.WOOD_MATERIAL)
			{
				if (wood != null && !wood.equals(material.getName()))
					return false;
				wood = material.getName();
			}
			return true;
		}
	}

	/** Tries every position of the pattern in the grid, mirrored first like 1.12.2 */
	@Nullable
	protected Found findMatch(CraftingGrid grid)
	{
		for (int x = 0; x <= grid.getWidth() - width; x++)
			for (int y = 0; y <= grid.getHeight() - height; y++)
			{
				if (mirror)
				{
					Found found = checkMatch(grid, x, y, true);
					if (found != null)
						return found;
				}
				Found found = checkMatch(grid, x, y, false);
				if (found != null)
					return found;
			}
		return null;
	}

	@Nullable
	protected Found checkMatch(CraftingGrid grid, int startX, int startY, boolean mirrored)
	{
		Found found = new Found();
		for (int x = 0; x < grid.getWidth(); x++)
			for (int y = 0; y < grid.getHeight(); y++)
			{
				int recipeX = x - startX;
				int recipeY = y - startY;
				Ingredient ingredient = Ingredient.EMPTY;
				if (recipeX >= 0 && recipeY >= 0 && recipeX < width && recipeY < height)
					ingredient = inputs.get((mirrored ? width - recipeX - 1 : recipeX) + recipeY * width);
				ItemStack input = grid.get(x, y);
				if (input.isEmpty() && ingredient.isEmpty())
					continue;
				if (!cellMatches(ingredient, input, found))
					return null;
			}
		return found;
	}

	/** One grid cell against its ingredient; an empty ingredient only takes an empty cell */
	protected boolean cellMatches(Ingredient ingredient, ItemStack input, Found found)
	{
		if (input.isEmpty() || ingredient.isEmpty())
			return false;
		if (customMaterial && !found.add(input))
			return false;
		return ingredient.test(input);
	}

	/** Builds the craft: output material, count, tiers, time and research */
	protected Craft makeCraft(Found found)
	{
		ItemStack output = result.copy();
		CustomMaterial tierMaterial = CustomMaterialRegistry.NONE;
		if (customMaterial)
		{
			if (tierModifyOutputCount)
			{
				CustomMaterial material = CustomMaterialRegistry.getMaterial(found.metal != null ? found.metal : found.wood != null ? found.wood : "");
				output.setCount(Mth.clamp(material.getTier() * output.getCount(), 1, output.getMaxStackSize()));
			}
			else
				applyOutputMaterials(output, found);
			tierMaterial = CustomMaterialRegistry.getMaterial(found.metal != null ? found.metal : found.wood != null ? found.wood : "");
		}
		int craftTool = Math.max(0, toolTier);
		int craftBench = Math.max(0, benchTier);
		int craftTime = time;
		String craftResearch = TIER_RESEARCH.equals(research) ? "" : research;
		if (customMaterial && tool.hasTiers() && tierMaterial != CustomMaterialRegistry.NONE)
		{
			craftTool = toolTier < 0 ? tierMaterial.getCrafterTier() : toolTier;
			craftBench = benchTier < 0 ? tierMaterial.getCrafterAnvilTier() : benchTier;
			craftTime = Math.max(1, (int) (time * tierMaterial.getCraftTimeModifier()));
		}
		if (TIER_RESEARCH.equals(research) && found.metal != null)
			craftResearch = "smelt_" + found.metal;
		return new Craft(this, output, craftTool, craftBench, craftTime, craftResearch);
	}

	protected abstract void applyOutputMaterials(ItemStack output, Found found);

	// ------------------------------------------------------------------ rewards

	public static boolean knowsResearch(Player player, String research)
	{
		return research.isEmpty() || research.equalsIgnoreCase("none") || player.isCreative()
				|| ResearchLogic.hasUnlocked(player, research);
	}

	/** Skill XP plus vanilla XP orbs (1.12.2 IRecipeMFR giveSkillXp / giveVanillaXp) */
	public void giveXp(ServerPlayer player, float skillBase, float vanillaBase)
	{
		if (skill != null)
			Skills.addXP(player, skill, (int) (skillBase + skillXp));
		float xp = vanillaXp + vanillaBase;
		int count = 1;
		if (xp == 0F)
			count = 0;
		else if (xp < 1F)
		{
			int floor = Mth.floor(count * xp);
			if (floor < Mth.ceil(count * xp) && Math.random() < count * xp - floor)
				floor++;
			count = floor;
		}
		while (count > 0)
		{
			int orb = ExperienceOrb.getExperienceValue(count);
			count -= orb;
			player.level().addFreshEntity(new ExperienceOrb(player.level(), player.getX(), player.getY() + 0.5, player.getZ() + 0.5, orb));
		}
	}

	// ------------------------------------------------------------------ getters

	public Tool getTool()
	{
		return tool;
	}

	/** The tool tier as written in the recipe: -1 for any, custom material recipes use the material's when -1 */
	public int getToolTier()
	{
		return toolTier;
	}

	/** The anvil or carpenter bench tier as written in the recipe (-1 for any) */
	public int getBenchTier()
	{
		return benchTier;
	}

	public int getWidth()
	{
		return width;
	}

	public int getHeight()
	{
		return height;
	}

	@Nullable
	public Skill getSkill()
	{
		return skill;
	}

	public boolean isCustomMaterial()
	{
		return customMaterial;
	}

	/** One material choice for a recipe viewer: grid inputs (by pattern index, null for non-material cells) and the result */
	public record MaterialVariant(String material, ItemStack[] inputs, ItemStack output) {}

	/**
	 * For recipe viewers (JEI): a custom material recipe's result depends on its bars or timber, so a material-less
	 * result would match nothing a player holds. One variant per material the main slots take (metal when there is
	 * any, else wood); the other type stays at its first allowed material. Empty for ordinary recipes.
	 */
	public List<MaterialVariant> materialVariants()
	{
		List<MaterialVariant> variants = new ArrayList<>();
		if (!customMaterial)
			return variants;
		List<Ingredient> cells = getIngredients();
		MaterialIngredient first = null;
		for (Ingredient cell : cells)
			if (MaterialIngredient.of(cell) instanceof MaterialIngredient material && (first == null || material.type() == CustomMaterialType.METAL_MATERIAL
					&& first.type() != CustomMaterialType.METAL_MATERIAL))
				first = material;
		if (first == null)
			return variants;
		CustomMaterialType primary = first.type();
		java.util.Map<CustomMaterialType, String> others = new java.util.HashMap<>();
		for (Ingredient cell : cells)
			if (MaterialIngredient.of(cell) instanceof MaterialIngredient material && material.type() != primary && !others.containsKey(material.type()))
				for (CustomMaterial option : CustomMaterialRegistry.getList(material.type()))
					if (material.allows(option.getName()))
					{
						others.put(material.type(), option.getName());
						break;
					}
		materials:
		for (CustomMaterial option : CustomMaterialRegistry.getList(primary))
		{
			if (!first.allows(option.getName()))
				continue;
			ItemStack[] inputs = new ItemStack[cells.size()];
			Found found = new Found();
			for (int i = 0; i < cells.size(); i++)
				if (MaterialIngredient.of(cells.get(i)) instanceof MaterialIngredient material)
				{
					String name = material.type() == primary ? option.getName() : others.get(material.type());
					if (name == null || !material.allows(name))
						continue materials;
					inputs[i] = MaterialHelper.construct(material.getItem(), name);
					found.add(inputs[i]);
				}
			variants.add(new MaterialVariant(option.getName(), inputs, makeCraft(found).result()));
		}
		return variants;
	}

	/** Strikes (anvil) or work (benches) as written; custom material recipes scale it by the material */
	public int getTime()
	{
		return time;
	}

	/** As written: "" for none, "tier" for the main metal's smelting research */
	public String getResearch()
	{
		return research;
	}

	public int getSkillXp()
	{
		return skillXp;
	}

	public float getVanillaXp()
	{
		return vanillaXp;
	}

	/** The result as written (custom material recipes take the material from the inputs) */
	public ItemStack getResult()
	{
		return result;
	}

	@Override
	public NonNullList<Ingredient> getIngredients()
	{
		return inputs;
	}

	@Override
	public boolean canCraftInDimensions(int gridWidth, int gridHeight)
	{
		return width <= gridWidth && height <= gridHeight;
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider access)
	{
		return result;
	}

	@Override
	public boolean isSpecial()
	{
		return true;
	}

	// ------------------------------------------------------------------ JSON / network

	/** The fields every bench recipe shares; the bench tier key is anvil_tier, carpenter_tier or kitchen_tier */
	public record Common(RecipeCodecs.Pattern pattern, boolean mirror, ItemStack result, Tool tool, int toolTier, int benchTier,
			int time, String research, String skill, int skillXp, float vanillaXp, boolean customMaterial, boolean tierModifyOutputCount) {

		public static MapCodec<Common> mapCodec(String benchKey)
		{
			return RecordCodecBuilder.mapCodec(instance -> instance.group(
					RecipeCodecs.Pattern.MAP_CODEC.forGetter(Common::pattern),
					Codec.BOOL.optionalFieldOf("mirror", true).forGetter(Common::mirror),
					ItemStack.STRICT_CODEC.fieldOf("result").forGetter(Common::result),
					RecipeCodecs.TOOL.optionalFieldOf("tool", Tool.HANDS).forGetter(Common::tool),
					Codec.INT.optionalFieldOf("tool_tier", -1).forGetter(Common::toolTier),
					Codec.INT.optionalFieldOf(benchKey, -1).forGetter(Common::benchTier),
					Codec.INT.optionalFieldOf("time", 10).forGetter(Common::time),
					Codec.STRING.optionalFieldOf("research", "").forGetter(Common::research),
					RecipeCodecs.SKILL_NAME.optionalFieldOf("skill", "none").forGetter(Common::skill),
					Codec.INT.optionalFieldOf("skill_xp", 0).forGetter(Common::skillXp),
					Codec.FLOAT.optionalFieldOf("vanilla_xp", 0F).forGetter(Common::vanillaXp),
					Codec.BOOL.optionalFieldOf("custom_material", false).forGetter(Common::customMaterial),
					Codec.BOOL.optionalFieldOf("tier_modify_output_count", false).forGetter(Common::tierModifyOutputCount)
			).apply(instance, Common::new));
		}

		/** Clients only need the dissolved pattern (no key or rows) */
		public static final StreamCodec<RegistryFriendlyByteBuf, Common> STREAM_CODEC = StreamCodec.of((buffer, common) -> {
			buffer.writeVarInt(common.pattern.width());
			buffer.writeVarInt(common.pattern.height());
			RecipeCodecs.INGREDIENTS.encode(buffer, common.pattern.inputs());
			buffer.writeBoolean(common.mirror);
			ItemStack.STREAM_CODEC.encode(buffer, common.result);
			buffer.writeEnum(common.tool);
			buffer.writeVarInt(common.toolTier);
			buffer.writeVarInt(common.benchTier);
			buffer.writeVarInt(common.time);
			buffer.writeUtf(common.research);
			buffer.writeUtf(common.skill);
			buffer.writeVarInt(common.skillXp);
			buffer.writeFloat(common.vanillaXp);
			buffer.writeBoolean(common.customMaterial);
			buffer.writeBoolean(common.tierModifyOutputCount);
		}, buffer -> {
			int width = buffer.readVarInt();
			int height = buffer.readVarInt();
			NonNullList<Ingredient> inputs = RecipeCodecs.INGREDIENTS.decode(buffer);
			return new Common(new RecipeCodecs.Pattern(Map.of(), List.of(), width, height, inputs), buffer.readBoolean(),
					ItemStack.STREAM_CODEC.decode(buffer), buffer.readEnum(Tool.class), buffer.readVarInt(), buffer.readVarInt(),
					buffer.readVarInt(), buffer.readUtf(), buffer.readUtf(), buffer.readVarInt(), buffer.readFloat(), buffer.readBoolean(),
					buffer.readBoolean());
		});
	}
}

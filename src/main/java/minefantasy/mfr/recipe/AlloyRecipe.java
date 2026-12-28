/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.Map;
import java.util.Optional;

import minefantasy.mfr.init.MFRRecipes;
import minefantasy.mfr.knowledge.Skill;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Crucible recipe (1.12.2 AlloyRatioRecipe / AlloyShapedRecipe). Two forms:
 * <pre>
 * {"type": "minefantasyreforged:alloy", "crucible_tier": 0, "research": "smelt_bronze", "skill": "artisanry",
 *  "skill_xp": 1, "vanilla_xp": 0.3, "result": {...},
 *  "ratio": [{"ingredient": {...}, "count": 2}, {"ingredient": {...}, "count": 1}], "repeat": 3}
 * </pre>
 * A ratio recipe takes any whole multiple of its ratio (each slot counts once, whatever the stack size), and makes
 * that multiple of its result. Or a 3x3 "pattern" with a "key", like a shaped crafting recipe.
 */
public class AlloyRecipe implements Recipe<CraftingGrid> {

	public record Part(Ingredient ingredient, int count) {

		static final Codec<Part> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(Part::ingredient),
				Codec.INT.optionalFieldOf("count", 1).forGetter(Part::count)
		).apply(instance, Part::new));
	}

	/** The recipe as written: a "ratio", or a "pattern" with its "key" (kept for encoding) */
	record Raw(ItemStack result, int crucibleTier, String research, String skill, int skillXp, float vanillaXp,
			Optional<List<Part>> ratio, int repeat, Optional<List<String>> rows, Optional<Map<String, Ingredient>> key) {}

	@Nullable
	private final Raw raw;
	private final ItemStack result;
	private final int crucibleTier;
	private final String research;
	@Nullable
	private final Skill skill;
	private final int skillXp;
	private final float vanillaXp;
	/** Ratio form */
	private final List<Part> ratio;
	private final int repeat;
	/** Shaped form */
	private final int width;
	private final int height;
	private final NonNullList<Ingredient> pattern;

	public AlloyRecipe(@Nullable Raw raw, ItemStack result, int crucibleTier, String research, @Nullable Skill skill,
			int skillXp, float vanillaXp, List<Part> ratio, int repeat, int width, int height, NonNullList<Ingredient> pattern)
	{
		this.raw = raw;
		this.result = result;
		this.crucibleTier = crucibleTier;
		this.research = research;
		this.skill = skill;
		this.skillXp = skillXp;
		this.vanillaXp = vanillaXp;
		this.ratio = ratio;
		this.repeat = repeat;
		this.width = width;
		this.height = height;
		this.pattern = pattern;
	}

	/** How many times the recipe fits the grid, 0 when it doesn't match */
	public int match(CraftingGrid grid)
	{
		return ratio.isEmpty() ? matchShaped(grid) : matchRatio(grid);
	}

	private int matchRatio(CraftingGrid grid)
	{
		int[] counts = new int[ratio.size()];
		for (int slot = 0; slot < grid.getContainerSize(); slot++)
		{
			ItemStack stack = grid.getItem(slot);
			if (stack.isEmpty())
				continue;
			int part = -1;
			for (int i = 0; i < ratio.size() && part < 0; i++)
				if (ratio.get(i).ingredient().test(stack))
					part = i;
			if (part < 0)
				return 0;
			counts[part]++;
		}
		int gcd = 0;
		for (int count : counts)
		{
			if (count == 0)
				return 0;
			gcd = gcd(gcd, count);
		}
		for (int i = 0; i < counts.length; i++)
			if (counts[i] / gcd != ratio.get(i).count() || counts[i] % gcd != 0)
				return 0;
		return gcd;
	}

	private static int gcd(int a, int b)
	{
		return b == 0 ? a : gcd(b, a % b);
	}

	private int matchShaped(CraftingGrid grid)
	{
		for (int x = 0; x <= grid.getWidth() - width; x++)
			for (int y = 0; y <= grid.getHeight() - height; y++)
				if (checkShaped(grid, x, y, true) || checkShaped(grid, x, y, false))
					return 1;
		return 0;
	}

	private boolean checkShaped(CraftingGrid grid, int startX, int startY, boolean mirrored)
	{
		for (int x = 0; x < grid.getWidth(); x++)
			for (int y = 0; y < grid.getHeight(); y++)
			{
				int rx = x - startX;
				int ry = y - startY;
				Ingredient ingredient = Ingredient.EMPTY;
				if (rx >= 0 && ry >= 0 && rx < width && ry < height)
					ingredient = pattern.get((mirrored ? width - rx - 1 : rx) + ry * width);
				ItemStack stack = grid.get(x, y);
				if (stack.isEmpty() != ingredient.isEmpty())
					return false;
				if (!stack.isEmpty() && !ingredient.test(stack))
					return false;
			}
		return true;
	}

	/** The output for the grid: the result times the ratio multiple */
	public ItemStack getResult(CraftingGrid grid)
	{
		int times = match(grid);
		if (times <= 0)
			return ItemStack.EMPTY;
		ItemStack out = result.copy();
		out.setCount(Math.min(out.getMaxStackSize(), out.getCount() * times));
		return out;
	}

	public int getCrucibleTier()
	{
		return crucibleTier;
	}

	public String getResearch()
	{
		return research;
	}

	@Nullable
	public Skill getSkill()
	{
		return skill;
	}

	public int getSkillXp()
	{
		return skillXp;
	}

	public float getVanillaXp()
	{
		return vanillaXp;
	}

	public List<Part> getRatio()
	{
		return ratio;
	}

	public int getRepeat()
	{
		return repeat;
	}

	@Override
	public boolean matches(CraftingGrid grid, Level level)
	{
		return match(grid) > 0;
	}

	@Override
	public ItemStack assemble(CraftingGrid grid, HolderLookup.Provider access)
	{
		return getResult(grid);
	}

	@Override
	public boolean canCraftInDimensions(int gridWidth, int gridHeight)
	{
		return true;
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider access)
	{
		return result;
	}

	@Override
	public NonNullList<Ingredient> getIngredients()
	{
		if (!ratio.isEmpty())
		{
			NonNullList<Ingredient> list = NonNullList.create();
			for (Part part : ratio)
				for (int i = 0; i < part.count(); i++)
					list.add(part.ingredient());
			return list;
		}
		return pattern;
	}

	public boolean isShaped()
	{
		return ratio.isEmpty();
	}

	public int getWidth()
	{
		return width;
	}

	public int getHeight()
	{
		return height;
	}

	@Override
	public boolean isSpecial()
	{
		return true;
	}

	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return MFRRecipes.ALLOY_SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType()
	{
		return MFRRecipes.ALLOY.get();
	}

	public static class Serializer implements RecipeSerializer<AlloyRecipe> {

		private static final MapCodec<Raw> RAW = RecordCodecBuilder.mapCodec(instance -> instance.group(
				ItemStack.STRICT_CODEC.fieldOf("result").forGetter(Raw::result),
				Codec.INT.optionalFieldOf("crucible_tier", 0).forGetter(Raw::crucibleTier),
				Codec.STRING.optionalFieldOf("research", "").forGetter(Raw::research),
				RecipeCodecs.SKILL_NAME.optionalFieldOf("skill", "none").forGetter(Raw::skill),
				Codec.INT.optionalFieldOf("skill_xp", 0).forGetter(Raw::skillXp),
				Codec.FLOAT.optionalFieldOf("vanilla_xp", 0F).forGetter(Raw::vanillaXp),
				Part.CODEC.listOf().optionalFieldOf("ratio").forGetter(Raw::ratio),
				Codec.INT.optionalFieldOf("repeat", 1).forGetter(Raw::repeat),
				Codec.STRING.listOf().optionalFieldOf("pattern").forGetter(Raw::rows),
				Codec.unboundedMap(Codec.STRING, Ingredient.CODEC_NONEMPTY).optionalFieldOf("key").forGetter(Raw::key)
		).apply(instance, Raw::new));

		/** The ratio form, or the pattern form: rows may differ in width, a space is an empty cell (1.20.1 rules) */
		private static final MapCodec<AlloyRecipe> CODEC = RAW.flatXmap(Serializer::build, recipe -> recipe.raw != null
				? DataResult.success(recipe.raw) : DataResult.error(() -> "Alloy recipe received over the network can't be encoded"));
		private static final StreamCodec<RegistryFriendlyByteBuf, AlloyRecipe> STREAM_CODEC = StreamCodec.of(Serializer::write, Serializer::read);

		@Override
		public MapCodec<AlloyRecipe> codec()
		{
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, AlloyRecipe> streamCodec()
		{
			return STREAM_CODEC;
		}

		private static DataResult<AlloyRecipe> build(Raw raw)
		{
			Skill skill = Skill.byName(raw.skill());
			if (raw.ratio().isPresent())
			{
				if (raw.ratio().get().isEmpty())
					return DataResult.error(() -> "Empty ratio in alloy recipe");
				return DataResult.success(new AlloyRecipe(raw, raw.result(), raw.crucibleTier(), raw.research(), skill, raw.skillXp(),
						raw.vanillaXp(), raw.ratio().get(), raw.repeat(), 0, 0, NonNullList.create()));
			}
			if (raw.rows().isEmpty() || raw.key().isEmpty())
				return DataResult.error(() -> "Alloy recipe needs a \"ratio\" or a \"pattern\" with a \"key\"");
			List<String> rows = raw.rows().get();
			Map<String, Ingredient> key = raw.key().get();
			int height = rows.size();
			int width = 0;
			for (String row : rows)
				width = Math.max(width, row.length());
			NonNullList<Ingredient> pattern = NonNullList.withSize(width * height, Ingredient.EMPTY);
			for (int y = 0; y < height; y++)
			{
				String row = rows.get(y);
				for (int x = 0; x < row.length(); x++)
				{
					String symbol = row.substring(x, x + 1);
					if (symbol.equals(" "))
						continue;
					if (!key.containsKey(symbol))
						return DataResult.error(() -> "Pattern symbol '" + symbol + "' isn't in the key");
					pattern.set(x + y * width, key.get(symbol));
				}
			}
			return DataResult.success(new AlloyRecipe(raw, raw.result(), raw.crucibleTier(), raw.research(), skill, raw.skillXp(),
					raw.vanillaXp(), List.of(), 1, width, height, pattern));
		}

		private static AlloyRecipe read(RegistryFriendlyByteBuf buffer)
		{
			ItemStack result = ItemStack.STREAM_CODEC.decode(buffer);
			int tier = buffer.readVarInt();
			String research = buffer.readUtf();
			Skill skill = Skill.byName(buffer.readUtf());
			int skillXp = buffer.readVarInt();
			float vanillaXp = buffer.readFloat();
			int parts = buffer.readVarInt();
			List<Part> ratio = new ArrayList<>();
			for (int i = 0; i < parts; i++)
				ratio.add(new Part(Ingredient.CONTENTS_STREAM_CODEC.decode(buffer), buffer.readVarInt()));
			int repeat = buffer.readVarInt();
			int width = buffer.readVarInt();
			int height = buffer.readVarInt();
			NonNullList<Ingredient> pattern = NonNullList.withSize(width * height, Ingredient.EMPTY);
			pattern.replaceAll(ignored -> Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
			return new AlloyRecipe(null, result, tier, research, skill, skillXp, vanillaXp, ratio, repeat, width, height, pattern);
		}

		private static void write(RegistryFriendlyByteBuf buffer, AlloyRecipe recipe)
		{
			ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
			buffer.writeVarInt(recipe.crucibleTier);
			buffer.writeUtf(recipe.research);
			buffer.writeUtf(recipe.skill != null ? recipe.skill.getName() : "none");
			buffer.writeVarInt(recipe.skillXp);
			buffer.writeFloat(recipe.vanillaXp);
			buffer.writeVarInt(recipe.ratio.size());
			for (Part part : recipe.ratio)
			{
				Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, part.ingredient());
				buffer.writeVarInt(part.count());
			}
			buffer.writeVarInt(recipe.repeat);
			buffer.writeVarInt(recipe.width);
			buffer.writeVarInt(recipe.height);
			for (Ingredient ingredient : recipe.pattern)
				Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, ingredient);
		}
	}
}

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
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.SingleRecipeInput;

import minefantasy.mfr.init.MFRRecipes;
import minefantasy.mfr.knowledge.Skill;
import minefantasy.mfr.tool.Tool;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.registries.BuiltInRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Block transformation (1.12.2 TransformationRecipeStandard/BlockState/Progressive): right-click a block with a
 * crafting tool to turn it into another, taking items from the inventory.
 * <pre>
 * {"type": "minefantasyreforged:transformation", "tool": "saw",
 *  "input": {"item": "minecraft:oak_planks"}                                  (the block's item), or
 *  "input_state": {"block": "minecraft:oak_slab", "properties": {"type": "double"}},
 *  "result": "minecraft:oak_slab"                                             (same-named properties carry over), or
 *  "result_state": {"block": "minecraft:oak_slab", "properties": {"type": "bottom"}},
 *  "progressive": {"property": "bites", "increment": true}                    (each use steps the property; the
 *                                                                              result comes at max_progress),
 *  "consumables": [{"item": "minefantasyreforged:nail", "count": 1}], "offhand": {...}, "drop": {"item": ...},
 *  "drop_on_progress": false, "max_progress": 4, "sound": "minefantasyreforged:block.sawcarpenter",
 *  "research": "", "skill": "construction", "skill_xp": 1, "vanilla_xp": 0.2}
 * </pre>
 */
public class TransformationRecipe implements Recipe<SingleRecipeInput> {

	public record Consumable(Ingredient ingredient, int count) {

		/** An ingredient with an optional "count" next to its fields (1.20.1 schema) */
		public static final Codec<Consumable> CODEC = Codec.PASSTHROUGH.flatXmap(
				dynamic -> Ingredient.CODEC_NONEMPTY.parse(dynamic).map(ingredient -> new Consumable(ingredient, dynamic.get("count").asInt(1))),
				consumable -> Ingredient.CODEC_NONEMPTY.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, consumable.ingredient()).map(json -> {
					if (json.isJsonObject())
						json.getAsJsonObject().addProperty("count", consumable.count());
					return new com.mojang.serialization.Dynamic<>(com.mojang.serialization.JsonOps.INSTANCE, json);
				}));
		public static final StreamCodec<RegistryFriendlyByteBuf, Consumable> STREAM_CODEC = StreamCodec.composite(
				Ingredient.CONTENTS_STREAM_CODEC, Consumable::ingredient,
				net.minecraft.network.codec.ByteBufCodecs.VAR_INT, Consumable::count,
				Consumable::new);
	}

	/** A block with some fixed property values */
	public record StateMatch(Block block, Map<String, String> properties) {

		public boolean test(BlockState state)
		{
			if (!state.is(block))
				return false;
			for (Map.Entry<String, String> entry : properties.entrySet())
			{
				Property<?> property = block.getStateDefinition().getProperty(entry.getKey());
				if (property == null || !getName(state, property).equals(entry.getValue()))
					return false;
			}
			return true;
		}

		public BlockState toState()
		{
			BlockState state = block.defaultBlockState();
			for (Map.Entry<String, String> entry : properties.entrySet())
			{
				Property<?> property = block.getStateDefinition().getProperty(entry.getKey());
				if (property != null)
					state = setValue(state, property, entry.getValue());
			}
			return state;
		}

		private static <T extends Comparable<T>> String getName(BlockState state, Property<T> property)
		{
			return property.getName(state.getValue(property));
		}

		private static <T extends Comparable<T>> BlockState setValue(BlockState state, Property<T> property, String value)
		{
			Optional<T> parsed = property.getValue(value);
			return parsed.isPresent() ? state.setValue(property, parsed.get()) : state;
		}

		private static final Codec<Block> BLOCK = ResourceLocation.CODEC.comapFlatMap(id -> {
			Block block = BuiltInRegistries.BLOCK.get(id);
			if (block == Blocks.AIR && !id.getPath().equals("air"))
				return DataResult.error(() -> "Unknown block " + id);
			return DataResult.success(block);
		}, BuiltInRegistries.BLOCK::getKey);

		/** {"block": id, "properties": {"name": "value"}} */
		static final Codec<StateMatch> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				BLOCK.fieldOf("block").forGetter(StateMatch::block),
				Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("properties", Map.of()).forGetter(StateMatch::properties)
		).apply(instance, (block, properties) -> new StateMatch(block, new LinkedHashMap<>(properties))));

		void toNetwork(RegistryFriendlyByteBuf buffer)
		{
			buffer.writeResourceLocation(BuiltInRegistries.BLOCK.getKey(block));
			buffer.writeMap(properties, (b, key) -> b.writeUtf(key), (b, value) -> b.writeUtf(value));
		}

		static StateMatch fromNetwork(RegistryFriendlyByteBuf buffer)
		{
			Block block = BuiltInRegistries.BLOCK.get(buffer.readResourceLocation());
			return new StateMatch(block, buffer.readMap(LinkedHashMap::new, FriendlyByteBuf::readUtf, FriendlyByteBuf::readUtf));
		}
	}

	private final Tool tool;
	private final Ingredient input;
	@Nullable
	private final StateMatch inputState;
	@Nullable
	private final StateMatch result;
	@Nullable
	private final String progressiveProperty;
	private final boolean increment;
	private final List<Consumable> consumables;
	private final Ingredient offhand;
	private final ItemStack drop;
	private final boolean dropOnProgress;
	private final int maxProgress;
	@Nullable
	private final ResourceLocation sound;
	private final String research;
	@Nullable
	private final Skill skill;
	private final int skillXp;
	private final float vanillaXp;

	public TransformationRecipe(Tool tool, Ingredient input, @Nullable StateMatch inputState, @Nullable StateMatch result,
			@Nullable String progressiveProperty, boolean increment, List<Consumable> consumables, Ingredient offhand, ItemStack drop,
			boolean dropOnProgress, int maxProgress, @Nullable ResourceLocation sound, String research, @Nullable Skill skill, int skillXp,
			float vanillaXp)
	{
		this.tool = tool;
		this.input = input;
		this.inputState = inputState;
		this.result = result;
		this.progressiveProperty = progressiveProperty;
		this.increment = increment;
		this.consumables = consumables;
		this.offhand = offhand;
		this.drop = drop;
		this.dropOnProgress = dropOnProgress;
		this.maxProgress = maxProgress;
		this.sound = sound;
		this.research = research;
		this.skill = skill;
		this.skillXp = skillXp;
		this.vanillaXp = vanillaXp;
	}

	/** The tool fits and the block is the input (and isn't already the result) */
	public boolean matches(Tool heldTool, BlockState state)
	{
		if (heldTool != tool)
			return false;
		if (progressiveProperty != null)
			return inputState != null && state.is(inputState.block());
		boolean matches = inputState != null ? inputState.test(state) : !input.isEmpty() && input.test(new ItemStack(state.getBlock()));
		return matches && (result == null || !result.test(state) || inputState != null);
	}

	/** The state the block becomes, carrying over properties both blocks have (stairs' facing, slab type...) */
	public BlockState getResultState(BlockState old)
	{
		if (result == null)
			return Blocks.AIR.defaultBlockState();
		BlockState state = result.toState();
		if (inputState == null)
			for (Property<?> property : old.getProperties())
				if (!result.properties().containsKey(property.getName()) && state.hasProperty(property))
					state = copy(old, state, property);
		return state;
	}

	private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, Property<T> property)
	{
		return to.setValue(property, from.getValue(property));
	}

	/** Progressive recipes: the next step's state, or the result after the last */
	public BlockState getNextState(BlockState old)
	{
		Property<?> property = old.getBlock().getStateDefinition().getProperty(progressiveProperty);
		if (!(property instanceof IntegerProperty integer))
			return getResultState(old);
		int value = old.getValue(integer) + (increment ? 1 : -1);
		if (value >= maxProgress || !integer.getPossibleValues().contains(value))
			return getResultState(old);
		return old.setValue(integer, value);
	}

	@Nullable
	public String getProgressiveProperty()
	{
		return progressiveProperty;
	}

	public boolean increments()
	{
		return increment;
	}

	public boolean isProgressive()
	{
		return progressiveProperty != null;
	}

	public Tool getTool()
	{
		return tool;
	}

	public Ingredient getInput()
	{
		return input;
	}

	/** The block state it works on when it isn't given as an item */
	@Nullable
	public StateMatch getInputState()
	{
		return inputState;
	}

	/** The block it turns into, or null when it only drops something */
	@Nullable
	public StateMatch getResultMatch()
	{
		return result;
	}

	public List<Consumable> getConsumables()
	{
		return consumables;
	}

	public Ingredient getOffhand()
	{
		return offhand;
	}

	public ItemStack getDrop()
	{
		return drop;
	}

	public boolean dropsOnProgress()
	{
		return dropOnProgress;
	}

	public int getMaxProgress()
	{
		return maxProgress;
	}

	@Nullable
	public ResourceLocation getSound()
	{
		return sound;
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

	public String getSkillName()
	{
		return skill != null ? skill.getName() : "none";
	}

	public int getSkillXp()
	{
		return skillXp;
	}

	public float getVanillaXp()
	{
		return vanillaXp;
	}

	@Override
	public boolean matches(SingleRecipeInput container, Level level)
	{
		return false;
	}

	@Override
	public ItemStack assemble(SingleRecipeInput container, HolderLookup.Provider access)
	{
		return getResultItem(access).copy();
	}

	@Override
	public boolean canCraftInDimensions(int width, int height)
	{
		return true;
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider access)
	{
		return result != null ? new ItemStack(result.block()) : drop;
	}

	@Override
	public NonNullList<Ingredient> getIngredients()
	{
		return NonNullList.of(Ingredient.EMPTY, input);
	}

	@Override
	public boolean isSpecial()
	{
		return true;
	}

	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return MFRRecipes.TRANSFORMATION_SERIALIZER.get();
	}

	@Override
	public RecipeType<?> getType()
	{
		return MFRRecipes.TRANSFORMATION.get();
	}

	public static class Serializer implements RecipeSerializer<TransformationRecipe> {

		/** The block part: tool, what is changed into what, and how */
		private record Change(Tool tool, Ingredient input, Optional<StateMatch> inputState, Optional<StateMatch> resultState,
				Optional<ResourceLocation> result, Optional<Progressive> progressive) {}

		private record Progressive(String property, boolean increment) {
			static final Codec<Progressive> CODEC = RecordCodecBuilder.create(instance -> instance.group(
					Codec.STRING.fieldOf("property").forGetter(Progressive::property),
					Codec.BOOL.optionalFieldOf("increment", true).forGetter(Progressive::increment)
			).apply(instance, Progressive::new));
		}

		/** What it costs, drops and teaches */
		private record Cost(List<Consumable> consumables, Ingredient offhand, ItemStack drop, boolean dropOnProgress, int maxProgress,
				Optional<ResourceLocation> sound, String research, String skill, int skillXp, float vanillaXp) {}

		private static final MapCodec<Change> CHANGE = RecordCodecBuilder.mapCodec(instance -> instance.group(
				RecipeCodecs.TOOL.fieldOf("tool").forGetter(Change::tool),
				Ingredient.CODEC.optionalFieldOf("input", Ingredient.EMPTY).forGetter(Change::input),
				StateMatch.CODEC.optionalFieldOf("input_state").forGetter(Change::inputState),
				StateMatch.CODEC.optionalFieldOf("result_state").forGetter(Change::resultState),
				ResourceLocation.CODEC.optionalFieldOf("result").forGetter(Change::result),
				Progressive.CODEC.optionalFieldOf("progressive").forGetter(Change::progressive)
		).apply(instance, Change::new));

		private static final MapCodec<Cost> COST = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Consumable.CODEC.listOf().optionalFieldOf("consumables", List.of()).forGetter(Cost::consumables),
				Ingredient.CODEC.optionalFieldOf("offhand", Ingredient.EMPTY).forGetter(Cost::offhand),
				ItemStack.STRICT_CODEC.optionalFieldOf("drop", ItemStack.EMPTY).forGetter(Cost::drop),
				Codec.BOOL.optionalFieldOf("drop_on_progress", false).forGetter(Cost::dropOnProgress),
				Codec.INT.optionalFieldOf("max_progress", 1).forGetter(Cost::maxProgress),
				ResourceLocation.CODEC.optionalFieldOf("sound").forGetter(Cost::sound),
				Codec.STRING.optionalFieldOf("research", "").forGetter(Cost::research),
				RecipeCodecs.SKILL_NAME.optionalFieldOf("skill", "none").forGetter(Cost::skill),
				Codec.INT.optionalFieldOf("skill_xp", 0).forGetter(Cost::skillXp),
				Codec.FLOAT.optionalFieldOf("vanilla_xp", 0F).forGetter(Cost::vanillaXp)
		).apply(instance, Cost::new));

		/** "result" (a block id) or "result_state" (a block with properties); result_state wins when both are given */
		private static final MapCodec<TransformationRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				CHANGE.forGetter(recipe -> new Change(recipe.getTool(), recipe.getInput(), Optional.ofNullable(recipe.getInputState()),
						Optional.ofNullable(recipe.getResultMatch()), Optional.empty(),
						Optional.ofNullable(recipe.getProgressiveProperty()).map(property -> new Progressive(property, recipe.increments())))),
				COST.forGetter(recipe -> new Cost(recipe.getConsumables(), recipe.getOffhand(), recipe.getDrop(), recipe.dropsOnProgress(),
						recipe.getMaxProgress(), Optional.ofNullable(recipe.getSound()), recipe.getResearch(), recipe.getSkillName(),
						recipe.getSkillXp(), recipe.getVanillaXp()))
		).apply(instance, (change, cost) -> new TransformationRecipe(change.tool(), change.input(), change.inputState().orElse(null),
				change.resultState().or(() -> change.result().map(id -> new StateMatch(BuiltInRegistries.BLOCK.get(id), new LinkedHashMap<>()))).orElse(null),
				change.progressive().map(Progressive::property).orElse(null), change.progressive().map(Progressive::increment).orElse(true),
				cost.consumables(), cost.offhand(), cost.drop(), cost.dropOnProgress(), cost.maxProgress(), cost.sound().orElse(null),
				cost.research(), Skill.byName(cost.skill()), cost.skillXp(), cost.vanillaXp())));
		private static final StreamCodec<RegistryFriendlyByteBuf, TransformationRecipe> STREAM_CODEC = StreamCodec.of(Serializer::write, Serializer::read);

		@Override
		public MapCodec<TransformationRecipe> codec()
		{
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, TransformationRecipe> streamCodec()
		{
			return STREAM_CODEC;
		}

		private static void write(RegistryFriendlyByteBuf buffer, TransformationRecipe recipe)
		{
			buffer.writeUtf(recipe.tool.getName());
			Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.input);
			buffer.writeBoolean(recipe.inputState != null);
			if (recipe.inputState != null)
				recipe.inputState.toNetwork(buffer);
			buffer.writeBoolean(recipe.result != null);
			if (recipe.result != null)
				recipe.result.toNetwork(buffer);
			buffer.writeBoolean(recipe.progressiveProperty != null);
			if (recipe.progressiveProperty != null)
				buffer.writeUtf(recipe.progressiveProperty);
			buffer.writeBoolean(recipe.increment);
			buffer.writeVarInt(recipe.consumables.size());
			for (Consumable consumable : recipe.consumables)
			{
				Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, consumable.ingredient());
				buffer.writeVarInt(consumable.count());
			}
			Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.offhand);
			ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, recipe.drop);
			buffer.writeBoolean(recipe.dropOnProgress);
			buffer.writeVarInt(recipe.maxProgress);
			buffer.writeBoolean(recipe.sound != null);
			if (recipe.sound != null)
				buffer.writeResourceLocation(recipe.sound);
			buffer.writeUtf(recipe.research);
			buffer.writeUtf(recipe.skill != null ? recipe.skill.getName() : "none");
			buffer.writeVarInt(recipe.skillXp);
			buffer.writeFloat(recipe.vanillaXp);
		}

		private static TransformationRecipe read(RegistryFriendlyByteBuf buffer)
		{
			Tool tool = Tool.byName(buffer.readUtf());
			Ingredient input = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
			StateMatch inputState = buffer.readBoolean() ? StateMatch.fromNetwork(buffer) : null;
			StateMatch result = buffer.readBoolean() ? StateMatch.fromNetwork(buffer) : null;
			String property = buffer.readBoolean() ? buffer.readUtf() : null;
			boolean increment = buffer.readBoolean();
			int count = buffer.readVarInt();
			List<Consumable> consumables = new ArrayList<>();
			for (int i = 0; i < count; i++)
				consumables.add(new Consumable(Ingredient.CONTENTS_STREAM_CODEC.decode(buffer), buffer.readVarInt()));
			Ingredient offhand = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
			ItemStack drop = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
			boolean dropOnProgress = buffer.readBoolean();
			int maxProgress = buffer.readVarInt();
			ResourceLocation sound = buffer.readBoolean() ? buffer.readResourceLocation() : null;
			return new TransformationRecipe(tool, input, inputState, result, property, increment, consumables, offhand, drop,
					dropOnProgress, maxProgress, sound, buffer.readUtf(), Skill.byName(buffer.readUtf()), buffer.readVarInt(), buffer.readFloat());
		}
	}
}

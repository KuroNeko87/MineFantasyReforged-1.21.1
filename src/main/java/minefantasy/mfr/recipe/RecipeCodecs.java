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
import minefantasy.mfr.knowledge.Skill;
import minefantasy.mfr.tool.Tool;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Codecs shared by MineFantasy's recipe types. The JSON fields are those of 1.20.1 (docs/DATAPACKS.md); item stacks and
 * ingredients use Minecraft 1.21's own formats.
 */
public final class RecipeCodecs {

	/** A crafting tool by its name ("hammer", "knife", ...); unknown names are an error */
	public static final Codec<Tool> TOOL = Codec.STRING.comapFlatMap(name -> {
		Tool tool = Tool.byName(name);
		return tool != null ? DataResult.success(tool) : DataResult.error(() -> "Unknown tool '" + name + "'");
	}, Tool::getName);

	/** A skill by name; "none" (and any name that isn't a skill) is no skill, as in 1.20.1 */
	public static final Codec<String> SKILL_NAME = Codec.STRING;

	public static final StreamCodec<RegistryFriendlyByteBuf, NonNullList<Ingredient>> INGREDIENTS =
			Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.collection(NonNullList::createWithCapacity));

	private RecipeCodecs() {}

	/**
	 * A shaped pattern of any size (the benches are larger than 3x3): {@code "pattern"} rows of equal width and a
	 * {@code "key"} of one-character symbols; a space is an empty cell. Every symbol must be defined and used.
	 */
	public record Pattern(Map<Character, Ingredient> key, List<String> rows, int width, int height, NonNullList<Ingredient> inputs) {

		private record Raw(Map<Character, Ingredient> key, List<String> rows) {}

		private static final Codec<Character> SYMBOL = Codec.STRING.comapFlatMap(symbol -> {
			if (symbol.length() != 1)
				return DataResult.error(() -> "Invalid key entry: '" + symbol + "' is an invalid symbol (must be 1 character only).");
			if (" ".equals(symbol))
				return DataResult.error(() -> "Invalid key entry: ' ' is a reserved symbol.");
			return DataResult.success(symbol.charAt(0));
		}, String::valueOf);

		public static final MapCodec<Pattern> MAP_CODEC = RecordCodecBuilder.<Raw>mapCodec(instance -> instance.group(
				ExtraCodecs.strictUnboundedMap(SYMBOL, Ingredient.CODEC_NONEMPTY).fieldOf("key").forGetter(Raw::key),
				Codec.STRING.listOf().fieldOf("pattern").forGetter(Raw::rows)
		).apply(instance, Raw::new)).flatXmap(Pattern::unpack, pattern -> DataResult.success(new Raw(pattern.key, pattern.rows)));

		private static DataResult<Pattern> unpack(Raw raw)
		{
			List<String> rows = raw.rows();
			if (rows.isEmpty())
				return DataResult.error(() -> "Invalid pattern: empty pattern not allowed");
			int width = rows.get(0).length();
			for (String row : rows)
				if (row.length() != width)
					return DataResult.error(() -> "Invalid pattern: each row must be the same width");
			NonNullList<Ingredient> inputs = NonNullList.withSize(width * rows.size(), Ingredient.EMPTY);
			Set<Character> unused = new HashSet<>(raw.key().keySet());
			for (int y = 0; y < rows.size(); y++)
				for (int x = 0; x < width; x++)
				{
					char symbol = rows.get(y).charAt(x);
					if (symbol == ' ')
						continue;
					Ingredient ingredient = raw.key().get(symbol);
					if (ingredient == null)
						return DataResult.error(() -> "Pattern references symbol '" + symbol + "' but it's not defined in the key");
					unused.remove(symbol);
					inputs.set(x + width * y, ingredient);
				}
			if (!unused.isEmpty())
				return DataResult.error(() -> "Key defines symbols that aren't used in pattern: " + unused);
			return DataResult.success(new Pattern(new LinkedHashMap<>(raw.key()), List.copyOf(rows), width, rows.size(), inputs));
		}
	}
}

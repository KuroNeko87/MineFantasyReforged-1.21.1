/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/**
 * Advancement criterion {@code minefantasyreforged:research}: the player finished a research entry. Optional
 * {@code "research": "<entry name>"}; without it any entry counts.
 */
public class ResearchTrigger extends SimpleCriterionTrigger<ResearchTrigger.Instance> {

	@Override
	public Codec<Instance> codec()
	{
		return Instance.CODEC;
	}

	public void fire(ServerPlayer player, String research)
	{
		trigger(player, instance -> instance.research().isEmpty() || instance.research().get().equals(research));
	}

	public record Instance(Optional<ContextAwarePredicate> player, Optional<String> research) implements SimpleCriterionTrigger.SimpleInstance {

		public static final Codec<Instance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
				Codec.STRING.optionalFieldOf("research").forGetter(Instance::research)
		).apply(instance, Instance::new));
	}
}

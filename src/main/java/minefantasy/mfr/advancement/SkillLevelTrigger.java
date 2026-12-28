/*==============================================================================
 = This file is part of MineFantasy Reforged (1.21.1 port)
 = Original source: https://github.com/TeamMFR/MineFantasyReforged
 = Original authors: AnonymousProductions (MineFantasy 2), TeamMFR
 = This code is licensed under GNU GPLv3
 =============================================================================*/

package minefantasy.mfr.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import minefantasy.mfr.knowledge.Skill;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Locale;
import java.util.Optional;

/**
 * Advancement criterion {@code minefantasyreforged:skill_level}: a skill reached a level. {@code "level": n} (the
 * minimum, default 1) and optional {@code "skill": "artisanry"}; without a skill, or with an unknown one, any skill
 * counts (as in 1.20.1).
 */
public class SkillLevelTrigger extends SimpleCriterionTrigger<SkillLevelTrigger.Instance> {

	@Override
	public Codec<Instance> codec()
	{
		return Instance.CODEC;
	}

	public void fire(ServerPlayer player, Skill skill, int level)
	{
		trigger(player, instance -> (instance.skill() == null || instance.skill() == skill) && level >= instance.level());
	}

	public record Instance(Optional<ContextAwarePredicate> player, Optional<String> skillName, int level) implements SimpleCriterionTrigger.SimpleInstance {

		public static final Codec<Instance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
				Codec.STRING.optionalFieldOf("skill").forGetter(Instance::skillName),
				Codec.INT.optionalFieldOf("level", 1).forGetter(Instance::level)
		).apply(instance, Instance::new));

		/** The skill named, or null for any */
		public Skill skill()
		{
			if (skillName.isEmpty())
				return null;
			String name = skillName.get().toLowerCase(Locale.ROOT);
			for (Skill s : Skill.values())
				if (s.name().toLowerCase(Locale.ROOT).equals(name))
					return s;
			return null;
		}
	}
}

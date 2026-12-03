package com.invokerboss.core;

import com.invokerboss.api.DotaRegistries;
import com.invokerboss.api.ability.Ability;
import com.invokerboss.api.hero.Hero;
import com.invokerboss.data.HeroData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/** Skill points, levels and experience (server side). */
public final class Progression {
	private Progression() {}

	/** Spends a skill point on {@code abilityId} if the hero allows it. */
	public static boolean learn(ServerPlayer player, Identifier abilityId) {
		HeroData data = HeroManager.get(player);
		Hero hero = HeroManager.hero(data);
		Ability ability = DotaRegistries.ABILITIES.getValue(abilityId);
		if (hero == null || ability == null || data.skillPoints() <= 0) return false;
		if (!hero.learnableAbilities().contains(ability) || !hero.canLearn(data, ability)) return false;
		HeroData updated = data.withAbilityLevel(abilityId, data.abilityLevel(abilityId) + 1);
		updated = updated.withProgress(updated.level(), updated.xp(), updated.skillPoints() - 1);
		HeroManager.set(player, updated);
		HeroManager.refresh(player);
		return true;
	}
}

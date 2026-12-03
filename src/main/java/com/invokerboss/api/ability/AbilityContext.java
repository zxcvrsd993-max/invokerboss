package com.invokerboss.api.ability;

import com.invokerboss.api.balance.Balance;
import com.invokerboss.api.balance.LevelSource;
import com.invokerboss.api.balance.ParamSet;
import com.invokerboss.data.HeroData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * Everything an ability needs while casting on the server.
 *
 * @param caster  the casting player
 * @param data    hero data snapshot at cast time
 * @param ability the ability being cast
 * @param now     level game time
 */
public record AbilityContext(ServerPlayer caster, HeroData data, Ability ability, long now) {
	public ServerLevel level() {
		return caster.level();
	}

	public ParamSet params() {
		return Balance.SERVER.ability(ability.id());
	}

	public LevelSource levels() {
		return ability.levelSource(data);
	}

	public double param(String key, double fallback) {
		return params().get(key, levels(), fallback);
	}

	public float paramF(String key, double fallback) {
		return (float) param(key, fallback);
	}

	public int paramTicks(String key, double fallbackSeconds) {
		return Math.round(paramF(key, fallbackSeconds) * 20f);
	}
}

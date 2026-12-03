package com.invokerboss.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** Stun/freeze: no movement, no jumping, no attacks (attack blocking is in {@code StatusRules}), no casting. */
public class StunEffect extends SpellEffect {
	public StunEffect(int color) {
		super(MobEffectCategory.HARMFUL, color);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
		return true;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity mob, int amplifier) {
		if (mob instanceof Mob m) m.getNavigation().stop();
		mob.setDeltaMovement(0, Math.min(0, mob.getDeltaMovement().y), 0);
		return true;
	}
}

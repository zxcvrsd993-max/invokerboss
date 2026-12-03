package com.invokerboss.effect;

import com.invokerboss.core.combat.SpellDamage;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Burn damage over time; amplifier = damage per second in tenths of HP minus one. */
public class ChaosBurnEffect extends SpellEffect {
	public ChaosBurnEffect() {
		super(MobEffectCategory.HARMFUL, 0xFF5A1F);
	}

	public static int amplifierFor(double dps) {
		return Math.max(0, Math.min(255, (int) Math.round(dps * 10) - 1));
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
		return tickCount % 10 == 0;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity mob, int amplifier) {
		UUID src = mob.getAttached(EffectAttachments.DOT_SOURCE);
		Entity caster = src == null ? null : level.getEntity(src);
		float perHalfSecond = (amplifier + 1) / 10f / 2f;
		SpellDamage.hurt(level, null, caster, mob, perHalfSecond);
		return true;
	}
}

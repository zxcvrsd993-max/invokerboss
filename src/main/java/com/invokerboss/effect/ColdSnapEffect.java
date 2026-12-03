package com.invokerboss.effect;

import com.invokerboss.core.combat.SpellDamage;
import com.invokerboss.registry.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Cold Snap: whenever the victim takes enough damage (and the proc is off cooldown) it is frozen and takes bonus damage. */
public class ColdSnapEffect extends SpellEffect {
	private static final ThreadLocal<Boolean> PROCCING = ThreadLocal.withInitial(() -> false);

	public ColdSnapEffect() {
		super(MobEffectCategory.HARMFUL, 0x7FD8FF);
	}

	@Override
	public void onMobHurt(ServerLevel level, LivingEntity mob, int amplifier, DamageSource source, float damage) {
		if (PROCCING.get()) return;
		ColdSnapState state = mob.getAttached(EffectAttachments.COLD_SNAP);
		if (state == null || damage < state.threshold()) return;
		proc(level, mob, state);
	}

	/** Freezes and damages now if the proc interval has elapsed. Also used for the initial hit. */
	public static void proc(ServerLevel level, LivingEntity mob, ColdSnapState state) {
		long now = level.getGameTime();
		if (now < state.nextProc()) return;
		mob.setAttached(EffectAttachments.COLD_SNAP, state.withNext(now + state.intervalTicks()));
		mob.addEffect(new MobEffectInstance(ModEffects.STUN, state.freezeTicks(), 0, false, false, true));
		Entity caster = level.getEntity(state.caster());
		PROCCING.set(true);
		try {
			SpellDamage.hurt(level, null, caster, mob, state.damage());
		} finally {
			PROCCING.set(false);
		}
		ModEffects.fx(level, mob, "cold_snap_proc");
	}
}

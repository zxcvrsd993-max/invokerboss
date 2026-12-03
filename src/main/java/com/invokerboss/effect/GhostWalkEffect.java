package com.invokerboss.effect;

import com.invokerboss.api.balance.LevelSource;
import com.invokerboss.api.balance.ParamSet;
import com.invokerboss.core.HeroManager;
import com.invokerboss.core.combat.CombatRules;
import com.invokerboss.hero.invoker.InvokerSpells;
import com.invokerboss.registry.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/**
 * Ghost Walk on the caster: invisibility (paired vanilla effect), self speed shift (amplifier, see
 * {@link SpeedShiftEffect}) and an aura slowing nearby enemies; mobs lose track of the caster.
 */
public class GhostWalkEffect extends SpeedShiftEffect {
	public GhostWalkEffect() {
		super(MobEffectCategory.BENEFICIAL, 0x9FB8FF, "ghost_walk_speed", 100, 1);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
		return tickCount % 5 == 0;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity caster, int amplifier) {
		ParamSet params = InvokerSpells.GHOST_WALK.params(false);
		LevelSource levels = caster instanceof ServerPlayer p
				? InvokerSpells.GHOST_WALK.levelSource(HeroManager.get(p)) : LevelSource.constant(1);
		double radius = params.get("aura_radius", levels, 6);
		double slow = params.get("enemy_slow", levels, 0.2);
		if (!caster.hasEffect(MobEffects.INVISIBILITY)) {
			caster.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, caster.getEffect(ModEffects.GHOST_WALK).getDuration(), 0, false, false, false));
		}
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(radius),
				e -> e != caster && e.distanceToSqr(caster) <= radius * radius && CombatRules.canHarm(caster, e))) {
			e.addEffect(new MobEffectInstance(ModEffects.SLOW, 10, ModEffects.slowAmplifier(slow), false, true, true), caster);
		}
		for (Mob mob : level.getEntitiesOfClass(Mob.class, caster.getBoundingBox().inflate(48), m -> m.getTarget() == caster)) {
			mob.setTarget(null);
		}
		return true;
	}

	/** Ends Ghost Walk (attack or spell cast). */
	public static void breakOn(LivingEntity caster) {
		if (caster.hasEffect(ModEffects.GHOST_WALK)) {
			caster.removeEffect(ModEffects.GHOST_WALK);
			caster.removeEffect(MobEffects.INVISIBILITY);
		}
	}
}

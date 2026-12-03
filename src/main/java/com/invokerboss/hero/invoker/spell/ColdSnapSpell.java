package com.invokerboss.hero.invoker.spell;

import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.ability.CastResult;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.hero.invoker.InvokerSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.invokerboss.core.combat.CombatRules;
import com.invokerboss.core.combat.Targeting;
import com.invokerboss.effect.ColdSnapEffect;
import com.invokerboss.effect.ColdSnapState;
import com.invokerboss.effect.EffectAttachments;
import com.invokerboss.registry.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/** QQQ: freezes a target; every further hit above the threshold re-freezes it and deals bonus damage. */
public class ColdSnapSpell extends InvokerSpell {
	public ColdSnapSpell() {
		super(3, 0, 0, 0xFF7FD8FF);
	}

	@Override
	public CastResult cast(AbilityContext ctx) {
		ServerPlayer caster = ctx.caster();
		LivingEntity target = Targeting.lookEntity(caster, ctx.param("range", 16), e -> CombatRules.canHarm(caster, e));
		if (target == null) return CastResult.fail("msg.invokerboss.no_target");
		int duration = ctx.paramTicks("duration", 3);
		ColdSnapState state = new ColdSnapState(caster.getUUID(), ctx.paramF("proc_damage", 1),
				ctx.paramTicks("freeze_duration", 0.4), ctx.paramTicks("proc_cooldown", 0.8), ctx.paramF("damage_threshold", 0.5), 0);
		target.setAttached(EffectAttachments.COLD_SNAP, state);
		target.addEffect(new MobEffectInstance(ModEffects.COLD_SNAP, duration, 0), caster);
		ServerLevel level = ctx.level();
		ColdSnapEffect.proc(level, target, state);
		SpellFx.play(level, target.position().add(0, target.getBbHeight() / 2, 0), "cold_snap");
		return CastResult.SUCCESS;
	}
}

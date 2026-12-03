package com.invokerboss.hero.invoker.spell;

import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.ability.CastResult;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.hero.invoker.InvokerSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.invokerboss.registry.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** QQW: invisibility; slows nearby enemies (Quas), self speed shift (Wex). Breaks on attacking or casting. */
public class GhostWalkSpell extends InvokerSpell {
	public GhostWalkSpell() {
		super(2, 1, 0, 0xFF9FB8FF);
	}

	@Override
	public CastResult cast(AbilityContext ctx) {
		ServerPlayer caster = ctx.caster();
		int duration = ctx.paramTicks("duration", 30);
		caster.addEffect(new MobEffectInstance(ModEffects.GHOST_WALK, duration,
				ModEffects.ghostWalkAmplifier(ctx.param("self_speed", 0)), false, false, true), caster);
		caster.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, duration, 0, false, false, false), caster);
		SpellFx.play(ctx.level(), caster.position().add(0, 1, 0), "ghost_walk");
		return CastResult.SUCCESS;
	}
}

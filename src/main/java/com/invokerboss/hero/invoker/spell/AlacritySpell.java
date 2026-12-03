package com.invokerboss.hero.invoker.spell;

import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.ability.CastResult;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.hero.invoker.InvokerSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.invokerboss.core.combat.CombatRules;
import com.invokerboss.core.combat.Targeting;
import com.invokerboss.registry.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/** WWE: buffs an ally under the crosshair (or yourself) with attack speed (Wex) and damage (Exort). */
public class AlacritySpell extends InvokerSpell {
	public AlacritySpell() {
		super(0, 2, 1, 0xFFFF9BD5);
	}

	@Override
	public CastResult cast(AbilityContext ctx) {
		ServerPlayer caster = ctx.caster();
		LivingEntity target = Targeting.lookEntity(caster, ctx.param("range", 16), e -> CombatRules.canHelp(caster, e));
		if (target == null) target = caster;
		int duration = ctx.paramTicks("duration", 9);
		int speedAmp = Math.max(0, (int) Math.round(ctx.param("attack_speed", 0.1) * 100) - 1);
		int damageAmp = Math.max(0, (int) Math.round(ctx.param("bonus_damage", 0.5) * 10) - 1);
		target.addEffect(new MobEffectInstance(ModEffects.ALACRITY, duration, speedAmp, false, true, true), caster);
		target.addEffect(new MobEffectInstance(ModEffects.EMPOWER, duration, damageAmp, false, false, false), caster);
		SpellFx.play(ctx.level(), target.position().add(0, target.getBbHeight() / 2, 0), "alacrity");
		return CastResult.SUCCESS;
	}
}

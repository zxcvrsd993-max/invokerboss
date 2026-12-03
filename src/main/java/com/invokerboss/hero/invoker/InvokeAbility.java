package com.invokerboss.hero.invoker;

import com.invokerboss.api.ability.Ability;
import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.ability.AbilityKind;
import com.invokerboss.api.ability.CastResult;
import com.invokerboss.data.HeroData;
import net.minecraft.network.chat.Component;

/**
 * Invoke: turns the current 3 orbs into a spell in slot 1 (Dota rules, see {@link InvokeRules}).
 * Cooldown = {@code cooldown} − {@code cooldown_per_orb_level} × (sum of orb levels), min {@code cooldown_min}.
 */
public class InvokeAbility extends Ability {
	public InvokeAbility() {
		super(AbilityKind.UTILITY, 0, 0xFFE8D27A);
	}

	@Override
	public boolean isUnlocked(HeroData data) {
		return true;
	}

	@Override
	public int cooldownTicks(AbilityContext ctx) {
		int orbLevels = 0;
		for (Orb orb : Orb.values()) orbLevels += ctx.data().abilityLevel(orb.abilityId());
		double cd = ctx.param("cooldown", 7) - ctx.param("cooldown_per_orb_level", 0.25) * orbLevels;
		return (int) Math.round(Math.max(ctx.param("cooldown_min", 1.5), cd) * 20);
	}

	@Override
	public CastResult cast(AbilityContext ctx) {
		InvokerState state = InvokerHero.state(ctx.caster());
		if (state.orbs().size() < InvokerState.MAX_ORBS) return CastResult.fail("msg.invokerboss.need_orbs");
		InvokerSpell spell = InvokerSpells.byOrbs(state.orbs());
		if (spell == null) return CastResult.fail("msg.invokerboss.need_orbs");
		InvokeRules.Result r = InvokeRules.apply(state.slots(), spell.id());
		if (r.outcome() == InvokeRules.Outcome.ALREADY_FIRST) return CastResult.FREE;
		InvokerHero.setState(ctx.caster(), state.withSlots(r.slots()));
		if (r.outcome() == InvokeRules.Outcome.SWAPPED) return CastResult.FREE;
		com.invokerboss.core.fx.SpellFx.play(ctx.level(), ctx.caster().position().add(0, 1.2, 0), "invoke");
		return new CastResult(true, true, Component.translatable("msg.invokerboss.invoked", spell.displayName()));
	}
}

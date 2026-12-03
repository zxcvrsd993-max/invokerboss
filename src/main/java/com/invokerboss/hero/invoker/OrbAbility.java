package com.invokerboss.hero.invoker;

import com.invokerboss.api.ability.Ability;
import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.ability.AbilityKind;
import com.invokerboss.api.ability.CastResult;

/** Quas / Wex / Exort: learnable (7 levels), pressing adds an orb to the queue. */
public class OrbAbility extends Ability {
	private final Orb orb;

	public OrbAbility(Orb orb) {
		super(AbilityKind.BASIC, 7, orb.color());
		this.orb = orb;
	}

	public Orb orb() { return orb; }

	@Override
	public boolean grantsCastXp() { return false; }

	@Override
	public float cost(AbilityContext ctx) { return 0; }

	@Override
	public int cooldownTicks(AbilityContext ctx) { return 0; }

	@Override
	public CastResult cast(AbilityContext ctx) {
		InvokerHero.updateState(ctx.caster(), s -> s.pushOrb(orb));
		com.invokerboss.core.fx.SpellFx.play(ctx.level(), ctx.caster().position().add(0, 2.2, 0), "orb_" + orb.name().toLowerCase(java.util.Locale.ROOT));
		return CastResult.FREE;
	}
}

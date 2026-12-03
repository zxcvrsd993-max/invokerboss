package com.invokerboss.hero.invoker.spell;

import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.ability.CastResult;
import com.invokerboss.hero.invoker.InvokerSpell;
import net.minecraft.network.chat.Component;

/** Temporary spell body until the real mechanics land (phase 3). */
public class PlaceholderSpell extends InvokerSpell {
	public PlaceholderSpell(int q, int w, int e, int color) {
		super(q, w, e, color);
	}

	@Override
	public CastResult cast(AbilityContext ctx) {
		return new CastResult(true, true, Component.translatable("msg.invokerboss.cast", displayName()));
	}
}

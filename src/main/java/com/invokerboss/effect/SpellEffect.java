package com.invokerboss.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Plain mob effect with public constructor; logic lives in subclasses or in event hooks. */
public class SpellEffect extends MobEffect {
	public SpellEffect(MobEffectCategory category, int color) {
		super(category, color);
	}
}

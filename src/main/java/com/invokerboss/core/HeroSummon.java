package com.invokerboss.core;

import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

/** Entities summoned by a hero (Forge Spirit, future illusions/wards). Kills credit the summoner. */
public interface HeroSummon {
	@Nullable Entity summoner();
}

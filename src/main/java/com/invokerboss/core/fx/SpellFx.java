package com.invokerboss.core.fx;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** Server-triggered one-shot effects (particles + sounds), keyed by name. Replaced by custom VFX in phase 4. */
public final class SpellFx {
	private SpellFx() {}

	public static void play(ServerLevel level, Vec3 pos, String key) {
		level.sendParticles(ParticleTypes.SNOWFLAKE, pos.x, pos.y, pos.z, 12, 0.3, 0.4, 0.3, 0.02);
	}
}

package com.invokerboss.registry;

import com.invokerboss.util.Ids;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

/** Spell particles. Sprites live in assets/invokerboss/textures/particle (procedural placeholders). */
public final class ModParticles {
	/** Ice shard / snowflake (Quas). */
	public static final SimpleParticleType FROST = register("frost");
	/** Electric spark (Wex). */
	public static final SimpleParticleType STORM = register("storm");
	/** Fire ember (Exort). */
	public static final SimpleParticleType EMBER = register("ember");
	/** Golden sun mote (Sun Strike). */
	public static final SimpleParticleType SUN = register("sun");
	/** Pale wisp (Ghost Walk, Tornado, Deafening Blast). */
	public static final SimpleParticleType WISP = register("wisp");

	private ModParticles() {}

	private static SimpleParticleType register(String name) {
		return Registry.register(BuiltInRegistries.PARTICLE_TYPE, Ids.of(name), FabricParticleTypes.simple(false));
	}

	public static void init() {}
}

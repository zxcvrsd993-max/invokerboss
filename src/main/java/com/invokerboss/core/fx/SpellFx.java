package com.invokerboss.core.fx;

import com.invokerboss.registry.ModParticles;
import com.invokerboss.registry.ModSounds;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Server-triggered one-shot effects, keyed by name: a particle burst sent to every nearby client plus an optional
 * sound. The persistent visuals (beams, spheres, funnels...) are entity renderers on the client.
 */
public final class SpellFx {
	private record Burst(ParticleOptions particle, int count, double spread, double speed, @Nullable String sound, float volume, float pitch) {}

	private static final Map<String, Burst[]> TABLE = new HashMap<>();

	static {
		add("orb_quas", new Burst(ModParticles.FROST, 4, 0.2, 0.01, "orb_quas", 0.5f, 1f));
		add("orb_wex", new Burst(ModParticles.STORM, 4, 0.2, 0.02, "orb_wex", 0.5f, 1f));
		add("orb_exort", new Burst(ModParticles.EMBER, 4, 0.2, 0.01, "orb_exort", 0.5f, 1f));
		add("invoke", new Burst(ParticleTypes.END_ROD, 10, 0.4, 0.04, "invoke", 0.8f, 1f));
		add("cold_snap", new Burst(ModParticles.FROST, 30, 0.4, 0.05, "cold_snap", 1f, 1f));
		add("cold_snap_proc", new Burst(ModParticles.FROST, 14, 0.35, 0.08, "cold_snap_proc", 0.8f, 1.1f));
		add("ghost_walk", new Burst(ModParticles.WISP, 24, 0.4, 0.02, "ghost_walk", 0.9f, 1f));
		add("ice_wall", new Burst(ModParticles.FROST, 30, 1.5, 0.03, "ice_wall", 1f, 1f));
		add("ice_wall_end", new Burst(ModParticles.FROST, 4, 0.4, 0.04, null, 0, 0));
		add("emp_charge", new Burst(ModParticles.STORM, 10, 1.0, 0.05, "emp_charge", 1.2f, 1f));
		add("emp_blast", new Burst(ModParticles.STORM, 80, 2.5, 0.25, "emp_blast", 1.5f, 1f));
		add("ice_wall_aura", new Burst(ModParticles.FROST, 3, 0.4, 0.02, null, 0, 0));
		add("tornado_trail", new Burst(ModParticles.WISP, 6, 0.6, 0.06, null, 0, 0));
		add("tornado", new Burst(ModParticles.WISP, 10, 0.5, 0.05, "tornado", 1.2f, 1f));
		add("tornado_land", new Burst(ParticleTypes.CLOUD, 8, 0.4, 0.03, "tornado_land", 0.9f, 1f));
		add("alacrity", new Burst(ModParticles.STORM, 12, 0.5, 0.04, "alacrity", 0.9f, 1f),
				new Burst(ModParticles.EMBER, 8, 0.5, 0.03, null, 0, 0));
		add("sun_strike_charge", new Burst(ModParticles.SUN, 12, 0.8, 0.01, "sun_strike_charge", 1f, 1f));
		add("sun_strike_blast", new Burst(ModParticles.SUN, 60, 1.2, 0.2, "sun_strike_blast", 2f, 1f),
				new Burst(ModParticles.EMBER, 40, 1.0, 0.15, null, 0, 0), new Burst(ParticleTypes.END_ROD, 20, 0.6, 0.15, null, 0, 0));
		add("forge_spirit", new Burst(ModParticles.EMBER, 30, 0.4, 0.06, "forge_spirit", 1f, 1f),
				new Burst(ParticleTypes.LARGE_SMOKE, 6, 0.3, 0.02, null, 0, 0));
		add("forge_spirit_attack", new Burst(ModParticles.EMBER, 4, 0.1, 0.03, "forge_spirit_attack", 0.6f, 1f));
		add("forge_spirit_expire", new Burst(ParticleTypes.LARGE_SMOKE, 12, 0.3, 0.03, null, 0, 0),
				new Burst(ModParticles.EMBER, 12, 0.3, 0.05, null, 0, 0));
		add("meteor_incoming", new Burst(ModParticles.EMBER, 1, 0, 0, "meteor_incoming", 2f, 1f));
		add("meteor_impact", new Burst(ModParticles.EMBER, 60, 1.5, 0.25, "meteor_impact", 2f, 1f),
				new Burst(ParticleTypes.LARGE_SMOKE, 20, 1.2, 0.05, null, 0, 0), new Burst(ParticleTypes.EXPLOSION, 2, 0.5, 0, null, 0, 0));
		add("meteor_trail", new Burst(ModParticles.EMBER, 8, 0.8, 0.04, null, 0, 0),
				new Burst(ParticleTypes.SMOKE, 3, 0.5, 0.02, null, 0, 0));
		add("meteor_end", new Burst(ParticleTypes.LARGE_SMOKE, 16, 0.8, 0.04, null, 0, 0));
		add("deafening_blast", new Burst(ModParticles.WISP, 20, 0.6, 0.1, "deafening_blast", 1.5f, 1f));
	}

	private SpellFx() {}

	private static void add(String key, Burst... bursts) {
		TABLE.put(key, bursts);
	}

	public static void play(ServerLevel level, Vec3 pos, String key) {
		Burst[] bursts = TABLE.get(key);
		if (bursts == null) return;
		for (Burst b : bursts) {
			if (b.count > 0) level.sendParticles(b.particle, pos.x, pos.y, pos.z, b.count, b.spread, b.spread, b.spread, b.speed);
			if (b.sound != null) {
				SoundEvent sound = ModSounds.get(b.sound);
				if (sound != null) {
					float pitch = b.pitch * (0.92f + level.getRandom().nextFloat() * 0.16f);
					level.playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.PLAYERS, b.volume, pitch);
				}
			}
		}
	}
}

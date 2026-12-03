package com.invokerboss.hero.invoker.spell;

import com.invokerboss.core.combat.SpellDamage;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.registry.ModEffects;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Units cycloned by Tornado: held spinning in the air (invulnerable, helpless), then dropped with landing damage.
 * The unit is re-positioned every tick instead of toggling NoGravity, so nothing sticks to the saved entity if its
 * chunk unloads or the player logs out mid-air.
 */
public final class TornadoLift {
	private static final double HEIGHT = 2.6;
	private static final Map<UUID, State> ACTIVE = new HashMap<>();

	private record State(ResourceKey<Level> dim, @Nullable UUID caster, long start, long end, float damage, double x, double y, double z) {}

	private TornadoLift() {}

	public static boolean isLifted(Entity e) {
		return ACTIVE.containsKey(e.getUUID());
	}

	public static void lift(ServerLevel level, LivingEntity victim, @Nullable LivingEntity caster, int ticks, float landDamage) {
		if (ACTIVE.containsKey(victim.getUUID())) return;
		long now = level.getGameTime();
		ACTIVE.put(victim.getUUID(), new State(level.dimension(), caster == null ? null : caster.getUUID(), now, now + ticks,
				landDamage, victim.getX(), victim.getY(), victim.getZ()));
		victim.addEffect(new MobEffectInstance(ModEffects.CYCLONE, ticks + 2, 0, false, false, true), caster);
	}

	public static void tick(MinecraftServer server) {
		if (ACTIVE.isEmpty()) return;
		Iterator<Map.Entry<UUID, State>> it = ACTIVE.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, State> entry = it.next();
			State s = entry.getValue();
			ServerLevel level = server.getLevel(s.dim());
			Entity e = level == null ? null : level.getEntity(entry.getKey());
			if (!(e instanceof LivingEntity victim) || !victim.isAlive()) {
				it.remove();
				continue;
			}
			long now = level.getGameTime();
			if (now >= s.end()) {
				it.remove();
				victim.removeEffect(ModEffects.CYCLONE);
				victim.teleportTo(s.x(), s.y() + 0.1, s.z());
				victim.resetFallDistance();
				Entity caster = s.caster() == null ? null : level.getEntity(s.caster());
				SpellDamage.hurt(level, null, caster, victim, s.damage());
				SpellFx.play(level, victim.position(), "tornado_land");
				continue;
			}
			long t = now - s.start();
			double rise = Math.min(1.0, t / 8.0);
			double wobble = 0.25 * Math.sin(t * 0.6);
			victim.teleportTo(s.x() + wobble, s.y() + HEIGHT * rise, s.z() + 0.25 * Math.cos(t * 0.6));
			victim.setYRot(victim.getYRot() + 40);
			victim.setYHeadRot(victim.getYRot());
			victim.setDeltaMovement(0, 0, 0);
			victim.resetFallDistance();
		}
	}

	public static void clear() {
		ACTIVE.clear();
	}
}

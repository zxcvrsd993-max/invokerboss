package com.invokerboss.entity;

import com.invokerboss.core.combat.Targeting;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.hero.invoker.spell.TornadoLift;
import com.invokerboss.registry.ModEntities;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Tornado: travels along the ground, lifting every enemy it touches (see {@link TornadoLift}). */
public class TornadoEntity extends SpellEntity {
	private Vec3 dir = new Vec3(0, 0, 1);
	private double speed;
	private double maxDistance;
	private double travelled;
	private int liftTicks;
	private float landDamage;
	private final Set<UUID> hit = new HashSet<>();

	public TornadoEntity(EntityType<? extends TornadoEntity> type, Level level) {
		super(type, level);
	}

	public static TornadoEntity create(Level level, LivingEntity owner, Vec3 start, Vec3 dir, double speed, double distance,
			int liftTicks, float landDamage) {
		TornadoEntity e = new TornadoEntity(ModEntities.TORNADO, level);
		e.setPos(start);
		e.setOwner(owner);
		e.dir = dir.normalize();
		e.speed = speed;
		e.maxDistance = distance;
		e.liftTicks = liftTicks;
		e.landDamage = landDamage;
		e.setYRot((float) Math.toDegrees(Math.atan2(-dir.x, dir.z)));
		return e;
	}

	@Override
	public void tick() {
		super.tick();
		ServerLevel sl = serverLevel();
		if (sl == null) return;
		Vec3 next = position().add(dir.scale(speed));
		// hug the terrain: look a few blocks up and down
		Vec3 ground = Targeting.dropToGround(this, next.add(0, 2.5, 0), 6);
		setPos(ground.x, ground.y, ground.z);
		travelled += speed;
		for (LivingEntity e : enemies(getBoundingBox().inflate(0.6, 0.5, 0.6), e -> !hit.contains(e.getUUID()))) {
			hit.add(e.getUUID());
			TornadoLift.lift(sl, e, getOwner(), liftTicks, landDamage);
		}
		if (tickCount % 4 == 0) SpellFx.play(sl, position().add(0, 1, 0), "tornado_trail");
		if (travelled >= maxDistance || tickCount > 400) discard();
	}
}

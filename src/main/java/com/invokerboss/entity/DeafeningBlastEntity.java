package com.invokerboss.entity;

import com.invokerboss.core.combat.SpellDamage;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.registry.ModEffects;
import com.invokerboss.registry.ModEntities;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Deafening Blast: a widening sonic wave; each enemy is hit once (damage, knockback, disarm). */
public class DeafeningBlastEntity extends SpellEntity {
	private static final EntityDataAccessor<Float> WIDTH = SynchedEntityData.defineId(DeafeningBlastEntity.class, EntityDataSerializers.FLOAT);
	private Vec3 dir = new Vec3(0, 0, 1);
	private double speed;
	private double distance;
	private double travelled;
	private float startWidth;
	private float endWidth;
	private float damage;
	private float knockback;
	private int disarmTicks;
	private final Set<UUID> hit = new HashSet<>();

	public DeafeningBlastEntity(EntityType<? extends DeafeningBlastEntity> type, Level level) {
		super(type, level);
	}

	public static DeafeningBlastEntity create(Level level, LivingEntity owner, Vec3 start, Vec3 dir, double speed, double distance,
			float startWidth, float endWidth, float damage, float knockback, int disarmTicks) {
		DeafeningBlastEntity e = new DeafeningBlastEntity(ModEntities.DEAFENING_BLAST, level);
		e.setPos(start);
		e.setOwner(owner);
		e.dir = dir.normalize();
		e.speed = speed;
		e.distance = distance;
		e.startWidth = startWidth;
		e.endWidth = endWidth;
		e.damage = damage;
		e.knockback = knockback;
		e.disarmTicks = disarmTicks;
		e.entityData.set(WIDTH, startWidth);
		e.setYRot((float) Math.toDegrees(Math.atan2(-dir.x, dir.z)));
		e.setXRot((float) Math.toDegrees(-Math.asin(Math.max(-1, Math.min(1, e.dir.y)))));
		return e;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(WIDTH, 1.5f);
	}

	/** Half-width of the wave front. */
	public float width() { return entityData.get(WIDTH); }

	@Override
	public void tick() {
		super.tick();
		ServerLevel sl = serverLevel();
		if (sl == null) return;
		setPos(position().add(dir.scale(speed)));
		travelled += speed;
		float w = (float) (startWidth + (endWidth - startWidth) * Math.min(1, travelled / distance));
		entityData.set(WIDTH, w);
		Vec3 c = position();
		for (LivingEntity e : enemies(getBoundingBox().inflate(w, w, w), e -> !hit.contains(e.getUUID())
				&& e.getBoundingBox().getCenter().distanceToSqr(c) <= (w + 0.8) * (w + 0.8))) {
			hit.add(e.getUUID());
			SpellDamage.hurt(sl, this, getOwner(), e, damage);
			Vec3 push = new Vec3(dir.x, 0, dir.z).normalize().scale(knockback);
			e.push(push.x, 0.25 + knockback * 0.15, push.z);
			e.needsSync = true;
			e.addEffect(new MobEffectInstance(ModEffects.DISARM, disarmTicks, 0), getOwner());
		}
		if (tickCount == 1) SpellFx.play(sl, c, "deafening_blast");
		if (travelled >= distance) discard();
	}
}

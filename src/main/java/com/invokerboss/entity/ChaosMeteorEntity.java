package com.invokerboss.entity;

import com.invokerboss.core.combat.SpellDamage;
import com.invokerboss.core.combat.Targeting;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.effect.ChaosBurnEffect;
import com.invokerboss.effect.EffectAttachments;
import com.invokerboss.registry.ModEffects;
import com.invokerboss.registry.ModEntities;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Chaos Meteor: falls from the sky onto the target point over {@code fallTicks}, then rolls forward
 * {@code distance} blocks, damaging enemies around it every half second and leaving a burn.
 */
public class ChaosMeteorEntity extends SpellEntity {
	private static final EntityDataAccessor<Integer> FALL_TICKS = SynchedEntityData.defineId(ChaosMeteorEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(ChaosMeteorEntity.class, EntityDataSerializers.FLOAT);
	private Vec3 from = Vec3.ZERO;
	private Vec3 land = Vec3.ZERO;
	private Vec3 dir = new Vec3(0, 0, 1);
	private double speed;
	private double distance;
	private double rolled;
	private float damage;
	private float burnDps;
	private int burnTicks;

	public ChaosMeteorEntity(EntityType<? extends ChaosMeteorEntity> type, Level level) {
		super(type, level);
	}

	public static ChaosMeteorEntity create(Level level, LivingEntity owner, Vec3 land, Vec3 dir, int fallTicks, double speed,
			double distance, float radius, float damage, float burnDps, int burnTicks) {
		ChaosMeteorEntity e = new ChaosMeteorEntity(ModEntities.CHAOS_METEOR, level);
		e.dir = dir.normalize();
		e.land = land;
		e.from = land.subtract(e.dir.scale(6)).add(0, 14, 0);
		e.setPos(e.from);
		e.setOwner(owner);
		e.entityData.set(FALL_TICKS, fallTicks);
		e.entityData.set(RADIUS, radius);
		e.speed = speed;
		e.distance = distance;
		e.damage = damage;
		e.burnDps = burnDps;
		e.burnTicks = burnTicks;
		e.setYRot((float) Math.toDegrees(Math.atan2(-dir.x, dir.z)));
		return e;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(FALL_TICKS, 26).define(RADIUS, 2.5f);
	}

	public int fallTicks() { return entityData.get(FALL_TICKS); }
	public float radius() { return entityData.get(RADIUS); }
	public boolean landed() { return tickCount >= fallTicks(); }

	@Override
	public void tick() {
		super.tick();
		ServerLevel sl = serverLevel();
		if (sl == null) return;
		int fall = fallTicks();
		if (tickCount < fall) {
			double t = tickCount / (double) fall;
			setPos(from.lerp(land, t * t));
			if (tickCount == 1) SpellFx.play(sl, land, "meteor_incoming");
			return;
		}
		if (tickCount == fall) {
			setPos(land);
			SpellFx.play(sl, land, "meteor_impact");
		}
		Vec3 next = position().add(dir.scale(speed));
		Vec3 ground = Targeting.dropToGround(this, next.add(0, 1.5, 0), 4);
		setPos(ground);
		rolled += speed;
		if ((tickCount - fall) % 10 == 0) {
			for (LivingEntity e : enemiesInCylinder(position(), radius(), 1, 3)) {
				SpellDamage.hurt(sl, this, getOwner(), e, damage);
				if (getOwner() != null) e.setAttached(EffectAttachments.DOT_SOURCE, getOwner().getUUID());
				e.addEffect(new MobEffectInstance(ModEffects.CHAOS_BURN, burnTicks, ChaosBurnEffect.amplifierFor(burnDps)), getOwner());
			}
		}
		if (tickCount % 3 == 0) SpellFx.play(sl, position().add(0, 0.5, 0), "meteor_trail");
		if (rolled >= distance) {
			SpellFx.play(sl, position(), "meteor_end");
			discard();
		}
	}
}

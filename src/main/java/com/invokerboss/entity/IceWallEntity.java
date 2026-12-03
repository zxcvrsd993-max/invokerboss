package com.invokerboss.entity;

import com.invokerboss.block.TempBlocks;
import com.invokerboss.config.InvokerConfig;
import com.invokerboss.core.combat.SpellDamage;
import com.invokerboss.core.combat.Targeting;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.registry.ModBlocks;
import com.invokerboss.registry.ModEffects;
import com.invokerboss.registry.ModEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Ice Wall controller: a line of temporary ice blocks perpendicular to the caster's facing (when the config allows
 * world edits) plus an aura that slows and damages enemies near the wall. Blocks are tracked by {@link TempBlocks}.
 */
public class IceWallEntity extends SpellEntity {
	private static final EntityDataAccessor<Float> LENGTH = SynchedEntityData.defineId(IceWallEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(IceWallEntity.class, EntityDataSerializers.INT);
	private Vec3 axis = new Vec3(1, 0, 0);
	private float slow;
	private float dps;
	private int slowTicks;
	private final List<BlockPos> placed = new ArrayList<>();

	public IceWallEntity(EntityType<? extends IceWallEntity> type, Level level) {
		super(type, level);
	}

	public static IceWallEntity create(Level level, LivingEntity owner, Vec3 center, Vec3 axis, float length, int duration,
			float slow, int slowTicks, float dps) {
		IceWallEntity e = new IceWallEntity(ModEntities.ICE_WALL, level);
		e.setPos(center);
		e.setOwner(owner);
		e.axis = axis.normalize();
		e.slow = slow;
		e.slowTicks = slowTicks;
		e.dps = dps;
		e.entityData.set(LENGTH, length);
		e.entityData.set(DURATION, duration);
		e.setYRot((float) Math.toDegrees(Math.atan2(-axis.x, axis.z)));
		return e;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(LENGTH, 12f).define(DURATION, 100);
	}

	public float length() { return entityData.get(LENGTH); }
	public int duration() { return entityData.get(DURATION); }

	/** Wall axis direction derived from the synced yaw (client side). */
	public Vec3 axis() {
		double yaw = Math.toRadians(getYRot());
		return new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
	}

	@Override
	public void tick() {
		super.tick();
		ServerLevel sl = serverLevel();
		if (sl == null) return;
		if (tickCount == 1) build(sl);
		if (tickCount % 10 == 0) aura(sl);
		if (tickCount >= duration()) {
			TempBlocks.restore(sl, placed);
			placed.clear();
			SpellFx.play(sl, position(), "ice_wall_end");
			discard();
		}
	}

	private void build(ServerLevel sl) {
		SpellFx.play(sl, position(), "ice_wall");
		if (!InvokerConfig.get().iceWallPlacesBlocks) return;
		long expire = sl.getGameTime() + duration();
		float half = length() / 2f;
		for (float t = -half; t <= half; t += 0.5f) {
			Vec3 p = position().add(axis.scale(t));
			Vec3 ground = Targeting.dropToGround(this, p.add(0, 2, 0), 5);
			BlockPos base = BlockPos.containing(ground.x, ground.y + 0.01, ground.z);
			for (int h = 0; h < 2; h++) {
				BlockPos bp = base.above(h);
				if (placed.contains(bp)) continue;
				if (sl.getEntities((Entity) null, new AABB(bp), e -> e instanceof LivingEntity).isEmpty()
						&& TempBlocks.place(sl, bp, ModBlocks.ICE_WALL.defaultBlockState(), expire)) {
					placed.add(bp);
				}
			}
		}
	}

	private void aura(ServerLevel sl) {
		Vec3 a = position().subtract(axis.scale(length() / 2));
		Vec3 b = position().add(axis.scale(length() / 2));
		AABB box = new AABB(a, b).inflate(2.5, 3, 2.5);
		for (LivingEntity e : enemies(box, e -> distToSegment(e.position(), a, b) <= 2.0)) {
			e.addEffect(new MobEffectInstance(ModEffects.SLOW, slowTicks, ModEffects.slowAmplifier(slow)), getOwner());
			SpellDamage.hurt(sl, this, getOwner(), e, dps / 2f);
		}
	}

	private static double distToSegment(Vec3 p, Vec3 a, Vec3 b) {
		Vec3 ab = new Vec3(b.x - a.x, 0, b.z - a.z);
		Vec3 ap = new Vec3(p.x - a.x, 0, p.z - a.z);
		double t = Math.max(0, Math.min(1, ap.dot(ab) / Math.max(1e-6, ab.lengthSqr())));
		Vec3 closest = new Vec3(a.x + ab.x * t, 0, a.z + ab.z * t);
		return Math.sqrt(new Vec3(p.x, 0, p.z).distanceToSqr(closest)) - 0.3;
	}

	@Override
	public void remove(RemovalReason reason) {
		// unloaded/killed early: put the world back right away (chunk-unload handling covers unloaded chunks)
		if (level() instanceof ServerLevel sl && !placed.isEmpty()) {
			TempBlocks.restore(sl, placed);
			placed.clear();
		}
		super.remove(reason);
	}
}

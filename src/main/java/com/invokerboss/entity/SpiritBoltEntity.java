package com.invokerboss.entity;

import com.invokerboss.core.combat.CombatRules;
import com.invokerboss.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Forge Spirit fire bolt: straight flight, damages one enemy, never ignites blocks. */
public class SpiritBoltEntity extends ThrowableProjectile {
	private float damage = 3;

	public SpiritBoltEntity(EntityType<? extends SpiritBoltEntity> type, Level level) {
		super(type, level);
	}

	public static SpiritBoltEntity create(Level level, LivingEntity shooter, float damage) {
		SpiritBoltEntity e = new SpiritBoltEntity(ModEntities.SPIRIT_BOLT, level);
		e.setOwner(shooter);
		e.damage = damage;
		return e;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {}

	@Override
	protected double getDefaultGravity() {
		return 0;
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0, 0);
		} else if (tickCount > 60) {
			discard();
		}
	}

	@Override
	protected boolean canHitEntity(Entity target) {
		return super.canHitEntity(target) && CombatRules.canHarm(getOwner(), target);
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		super.onHitEntity(hit);
		if (level() instanceof ServerLevel sl && hit.getEntity() instanceof LivingEntity target) {
			Entity shooter = getOwner();
			target.hurtServer(sl, damageSources().mobProjectile(this, shooter instanceof LivingEntity l ? l : null), damage);
		}
	}

	@Override
	protected void onHit(HitResult hit) {
		super.onHit(hit);
		if (!level().isClientSide()) {
			if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 8, 0.15, 0.15, 0.15, 0.03);
			discard();
		}
	}
}

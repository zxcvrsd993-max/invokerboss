package com.invokerboss.entity;

import com.invokerboss.core.combat.SpellDamage;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.registry.ModEntities;
import java.util.List;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** Sun Strike: warning circle for {@code delay} ticks, then a beam that splits its damage among enemies in the radius. */
public class SunStrikeEntity extends SpellEntity {
	public static final int BEAM_TICKS = 14;
	private static final EntityDataAccessor<Integer> DELAY = SynchedEntityData.defineId(SunStrikeEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(SunStrikeEntity.class, EntityDataSerializers.FLOAT);
	private float damage;

	public SunStrikeEntity(EntityType<? extends SunStrikeEntity> type, Level level) {
		super(type, level);
	}

	public static SunStrikeEntity create(Level level, LivingEntity owner, double x, double y, double z, int delay, float radius, float damage) {
		SunStrikeEntity e = new SunStrikeEntity(ModEntities.SUN_STRIKE, level);
		e.setPos(x, y, z);
		e.setOwner(owner);
		e.entityData.set(DELAY, delay);
		e.entityData.set(RADIUS, radius);
		e.damage = damage;
		return e;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(DELAY, 34).define(RADIUS, 2.5f);
	}

	public int delay() { return entityData.get(DELAY); }
	public float radius() { return entityData.get(RADIUS); }

	@Override
	public void tick() {
		super.tick();
		ServerLevel sl = serverLevel();
		if (sl == null) return;
		if (tickCount == 1) SpellFx.play(sl, position(), "sun_strike_charge");
		if (tickCount == delay()) {
			List<LivingEntity> hit = enemiesInCylinder(position(), radius(), 1.5, 6);
			if (!hit.isEmpty()) {
				float each = damage / hit.size();
				for (LivingEntity e : hit) {
					SpellDamage.hurt(sl, this, getOwner(), e, each);
					e.igniteForSeconds(2);
				}
			}
			SpellFx.play(sl, position(), "sun_strike_blast");
		}
		if (tickCount > delay() + BEAM_TICKS) discard();
	}
}

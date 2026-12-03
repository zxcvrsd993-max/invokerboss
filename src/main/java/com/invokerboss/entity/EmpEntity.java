package com.invokerboss.entity;

import com.invokerboss.api.resource.ResourcePool;
import com.invokerboss.api.resource.ResourceTypes;
import com.invokerboss.core.HeroManager;
import com.invokerboss.core.combat.SpellDamage;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.data.HeroData;
import com.invokerboss.registry.ModEntities;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * E.M.P.: charges for {@code delay} ticks, then burns hero mana in a sphere; burned mana deals damage and part of it
 * returns to the caster. Mana-less mobs take {@code mobDamage} flat instead.
 */
public class EmpEntity extends SpellEntity {
	public static final int PULSE_TICKS = 12;
	private static final EntityDataAccessor<Integer> DELAY = SynchedEntityData.defineId(EmpEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(EmpEntity.class, EntityDataSerializers.FLOAT);
	private float manaBurn;
	private float damagePerMana;
	private float mobDamage;
	private float restoreRatio;

	public EmpEntity(EntityType<? extends EmpEntity> type, Level level) {
		super(type, level);
	}

	public static EmpEntity create(Level level, LivingEntity owner, double x, double y, double z, int delay, float radius,
			float manaBurn, float damagePerMana, float mobDamage, float restoreRatio) {
		EmpEntity e = new EmpEntity(ModEntities.EMP, level);
		e.setPos(x, y, z);
		e.setOwner(owner);
		e.entityData.set(DELAY, delay);
		e.entityData.set(RADIUS, radius);
		e.manaBurn = manaBurn;
		e.damagePerMana = damagePerMana;
		e.mobDamage = mobDamage;
		e.restoreRatio = restoreRatio;
		return e;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(DELAY, 58).define(RADIUS, 5f);
	}

	public int delay() { return entityData.get(DELAY); }
	public float radius() { return entityData.get(RADIUS); }

	@Override
	public void tick() {
		super.tick();
		ServerLevel sl = serverLevel();
		if (sl == null) return;
		if (tickCount == 1) SpellFx.play(sl, position(), "emp_charge");
		if (tickCount == delay()) detonate(sl);
		if (tickCount > delay() + PULSE_TICKS) discard();
	}

	private void detonate(ServerLevel sl) {
		float r = radius();
		LivingEntity owner = getOwner();
		long now = sl.getGameTime();
		float restored = 0;
		for (LivingEntity e : enemies(new AABB(position(), position()).inflate(r), e -> e.distanceToSqr(this) <= r * r)) {
			if (e instanceof ServerPlayer p && HeroManager.getSynced(p) != null) {
				HeroData d = HeroManager.get(p);
				ResourcePool mana = d.resource(ResourceTypes.MANA);
				float burned = Math.min(mana.current(now), manaBurn);
				if (burned > 0) HeroManager.set(p, d.withResource(ResourceTypes.MANA, mana.spend(now, burned)));
				SpellDamage.hurt(sl, this, owner, e, burned * damagePerMana);
				restored += burned * restoreRatio;
			} else {
				SpellDamage.hurt(sl, this, owner, e, mobDamage);
			}
		}
		if (restored > 0 && owner instanceof ServerPlayer caster) {
			final float add = restored;
			HeroManager.update(caster, d -> d.withResource(ResourceTypes.MANA, d.resource(ResourceTypes.MANA).add(now, add)));
		}
		SpellFx.play(sl, position(), "emp_blast");
	}
}

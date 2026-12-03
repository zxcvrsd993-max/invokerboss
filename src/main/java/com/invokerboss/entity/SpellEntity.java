package com.invokerboss.entity;

import com.invokerboss.core.combat.CombatRules;
import java.util.List;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Base for non-living spell entities: no physics, not hittable, not saved (spell entities are short-lived;
 * their world side effects are tracked separately). Logic runs on the server; clients only render.
 */
public abstract class SpellEntity extends Entity {
	private @Nullable EntityReference<LivingEntity> owner;

	protected SpellEntity(EntityType<?> type, Level level) {
		super(type, level);
		this.noPhysics = true;
		this.setNoGravity(true);
	}

	public void setOwner(@Nullable LivingEntity owner) {
		this.owner = EntityReference.of(owner);
	}

	public @Nullable LivingEntity getOwner() {
		return EntityReference.getLivingEntity(owner, level());
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		return false;
	}

	@Override
	public boolean isPickable() {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double distance) {
		return distance < 128 * 128;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {}

	/** Enemies of the owner inside {@code box} that also pass {@code inside}. */
	protected List<LivingEntity> enemies(AABB box, java.util.function.Predicate<LivingEntity> inside) {
		LivingEntity o = getOwner();
		return level().getEntitiesOfClass(LivingEntity.class, box, e -> CombatRules.canHarm(o, e) && inside.test(e));
	}

	protected List<LivingEntity> enemiesInCylinder(Vec3 center, double radius, double below, double above) {
		AABB box = new AABB(center.x - radius, center.y - below, center.z - radius, center.x + radius, center.y + above, center.z + radius);
		return enemies(box, e -> {
			double dx = e.getX() - center.x, dz = e.getZ() - center.z;
			double r = radius + e.getBbWidth() / 2;
			return dx * dx + dz * dz <= r * r;
		});
	}

	protected @Nullable ServerLevel serverLevel() {
		return level() instanceof ServerLevel sl ? sl : null;
	}

	protected static Entity nullSafe(@Nullable Entity e, Entity fallback) {
		return e == null ? fallback : e;
	}
}

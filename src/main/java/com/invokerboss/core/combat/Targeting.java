package com.invokerboss.core.combat;

import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Server-side aim resolution from the caster's eyes (the client never sends targets). */
public final class Targeting {
	private Targeting() {}

	/** Living entity under the crosshair within {@code range}, not behind blocks. Slightly forgiving hitbox. */
	public static @Nullable LivingEntity lookEntity(LivingEntity caster, double range, Predicate<LivingEntity> filter) {
		Vec3 eye = caster.getEyePosition();
		Vec3 dir = caster.getViewVector(1f);
		Vec3 end = eye.add(dir.scale(range));
		BlockHitResult block = caster.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
		if (block.getType() != HitResult.Type.MISS) end = block.getLocation();
		AABB box = caster.getBoundingBox().expandTowards(dir.scale(range)).inflate(1.5);
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(caster, eye, end, box.inflate(0.6),
				e -> e instanceof LivingEntity l && e != caster && !e.isSpectator() && e.isPickable() && filter.test(l),
				eye.distanceToSqr(end));
		if (hit == null) {
			// forgiving pass with an inflated cone
			hit = ProjectileUtil.getEntityHitResult(caster, eye, end, box,
					e -> e instanceof LivingEntity l && e != caster && !e.isSpectator() && filter.test(l)
							&& e.getBoundingBox().inflate(0.6).clip(eye, eye.add(dir.scale(range))).isPresent(),
					eye.distanceToSqr(end));
		}
		return hit == null ? null : (LivingEntity) hit.getEntity();
	}

	/** Ground point under the crosshair within {@code range}; if aiming at the sky, the point at max range dropped to the ground. */
	public static Vec3 lookGround(Entity caster, double range) {
		Vec3 eye = caster.getEyePosition();
		Vec3 end = eye.add(caster.getViewVector(1f).scale(range));
		BlockHitResult hit = caster.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, caster));
		Vec3 p = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation();
		return dropToGround(caster, p, 24);
	}

	public static Vec3 dropToGround(Entity ctx, Vec3 p, double maxDrop) {
		BlockHitResult down = ctx.level().clip(new ClipContext(p.add(0, 0.5, 0), p.subtract(0, maxDrop, 0),
				ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, ctx));
		return down.getType() == HitResult.Type.MISS ? p : down.getLocation();
	}

	/** Horizontal facing of the caster. */
	public static Vec3 flatLook(Entity caster) {
		Vec3 v = caster.getViewVector(1f);
		Vec3 flat = new Vec3(v.x, 0, v.z);
		return flat.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : flat.normalize();
	}
}

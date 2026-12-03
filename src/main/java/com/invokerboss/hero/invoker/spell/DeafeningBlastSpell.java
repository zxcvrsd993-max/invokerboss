package com.invokerboss.hero.invoker.spell;

import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.ability.CastResult;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.hero.invoker.InvokerSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.invokerboss.entity.DeafeningBlastEntity;
import net.minecraft.world.phys.Vec3;

/** QWE: a sonic wave: damage (Exort), knockback (Quas), disarm (Wex). */
public class DeafeningBlastSpell extends InvokerSpell {
	public DeafeningBlastSpell() {
		super(1, 1, 1, 0xFFE8E8FF);
	}

	@Override
	public CastResult cast(AbilityContext ctx) {
		ServerPlayer caster = ctx.caster();
		Vec3 dir = caster.getViewVector(1f);
		dir = new Vec3(dir.x, Math.max(-0.3, Math.min(0.3, dir.y)), dir.z).normalize();
		Vec3 start = caster.getEyePosition().add(dir.scale(1.0)).subtract(0, 0.4, 0);
		ctx.level().addFreshEntity(DeafeningBlastEntity.create(ctx.level(), caster, start, dir, ctx.param("speed", 0.9),
				ctx.param("distance", 14), ctx.paramF("start_width", 1.5), ctx.paramF("end_width", 3.5), ctx.paramF("damage", 2),
				ctx.paramF("knockback", 0.8), ctx.paramTicks("disarm_duration", 1)));
		return CastResult.SUCCESS;
	}
}

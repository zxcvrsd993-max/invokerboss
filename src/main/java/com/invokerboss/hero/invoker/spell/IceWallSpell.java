package com.invokerboss.hero.invoker.spell;

import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.ability.CastResult;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.hero.invoker.InvokerSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.invokerboss.core.combat.Targeting;
import com.invokerboss.entity.IceWallEntity;
import net.minecraft.world.phys.Vec3;

/** QQE: a wall of ice in front of the caster, perpendicular to facing. Slows (Quas) and burns with cold (Exort). */
public class IceWallSpell extends InvokerSpell {
	public IceWallSpell() {
		super(2, 0, 1, 0xFFA8F0FF);
	}

	@Override
	public CastResult cast(AbilityContext ctx) {
		ServerPlayer caster = ctx.caster();
		Vec3 forward = Targeting.flatLook(caster);
		Vec3 center = caster.position().add(forward.scale(ctx.param("distance", 4)));
		center = Targeting.dropToGround(caster, center.add(0, 1.5, 0), 4);
		Vec3 axis = new Vec3(-forward.z, 0, forward.x);
		IceWallEntity wall = IceWallEntity.create(ctx.level(), caster, center, axis, ctx.paramF("length", 14),
				ctx.paramTicks("duration", 3), ctx.paramF("slow", 0.3), ctx.paramTicks("slow_duration", 2), ctx.paramF("damage_per_second", 0.5));
		ctx.level().addFreshEntity(wall);
		return CastResult.SUCCESS;
	}
}

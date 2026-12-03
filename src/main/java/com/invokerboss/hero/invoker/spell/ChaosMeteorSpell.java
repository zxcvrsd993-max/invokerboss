package com.invokerboss.hero.invoker.spell;

import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.ability.CastResult;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.hero.invoker.InvokerSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.invokerboss.core.combat.Targeting;
import com.invokerboss.entity.ChaosMeteorEntity;
import net.minecraft.world.phys.Vec3;

/** EEW: a meteor falls on the target point and rolls forward (distance by Wex), burning enemies (Exort). */
public class ChaosMeteorSpell extends InvokerSpell {
	public ChaosMeteorSpell() {
		super(0, 1, 2, 0xFFFF4D1F);
	}

	@Override
	public CastResult cast(AbilityContext ctx) {
		ServerPlayer caster = ctx.caster();
		Vec3 land = Targeting.lookGround(caster, ctx.param("range", 20));
		Vec3 dir = Targeting.flatLook(caster);
		ctx.level().addFreshEntity(ChaosMeteorEntity.create(ctx.level(), caster, land, dir, ctx.paramTicks("land_time", 1.3),
				ctx.param("speed", 0.35), ctx.param("distance", 8), ctx.paramF("radius", 2.5), ctx.paramF("damage", 1),
				ctx.paramF("burn_dps", 0.5), ctx.paramTicks("burn_duration", 3)));
		return CastResult.SUCCESS;
	}
}

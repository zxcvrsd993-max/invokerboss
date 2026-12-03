package com.invokerboss.hero.invoker.spell;

import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.ability.CastResult;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.hero.invoker.InvokerSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.invokerboss.core.combat.Targeting;
import com.invokerboss.entity.TornadoEntity;
import net.minecraft.world.phys.Vec3;

/** WWQ: a traveling tornado (distance by Wex) that lifts enemies (duration by Quas) and damages them on landing (Wex). */
public class TornadoSpell extends InvokerSpell {
	public TornadoSpell() {
		super(1, 2, 0, 0xFFB5E6C8);
	}

	@Override
	public CastResult cast(AbilityContext ctx) {
		ServerPlayer caster = ctx.caster();
		Vec3 dir = Targeting.flatLook(caster);
		Vec3 start = caster.position().add(dir.scale(1.2));
		ctx.level().addFreshEntity(TornadoEntity.create(ctx.level(), caster, start, dir, ctx.param("speed", 0.7),
				ctx.param("distance", 12), ctx.paramTicks("lift_duration", 1), ctx.paramF("landing_damage", 2)));
		return CastResult.SUCCESS;
	}
}

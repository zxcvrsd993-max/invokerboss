package com.invokerboss.hero.invoker.spell;

import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.ability.CastResult;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.hero.invoker.InvokerSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.invokerboss.core.combat.Targeting;
import com.invokerboss.entity.SunStrikeEntity;
import net.minecraft.world.phys.Vec3;

/** EEE: after a delay, a beam of fire hits the target point; damage (Exort) is split among enemies hit. */
public class SunStrikeSpell extends InvokerSpell {
	public SunStrikeSpell() {
		super(0, 0, 3, 0xFFFFD34D);
	}

	@Override
	public CastResult cast(AbilityContext ctx) {
		ServerPlayer caster = ctx.caster();
		Vec3 p = Targeting.lookGround(caster, ctx.param("range", 64));
		ctx.level().addFreshEntity(SunStrikeEntity.create(ctx.level(), caster, p.x, p.y, p.z, ctx.paramTicks("delay", 1.7),
				ctx.paramF("radius", 2.5), ctx.paramF("damage", 4)));
		return CastResult.SUCCESS;
	}
}

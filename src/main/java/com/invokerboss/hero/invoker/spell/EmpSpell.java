package com.invokerboss.hero.invoker.spell;

import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.ability.CastResult;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.hero.invoker.InvokerSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.invokerboss.core.combat.Targeting;
import com.invokerboss.entity.EmpEntity;
import net.minecraft.world.phys.Vec3;

/** WWW: delayed pulse at a point that burns hero mana (Wex), damaging by mana burned and refunding the caster. */
public class EmpSpell extends InvokerSpell {
	public EmpSpell() {
		super(0, 3, 0, 0xFFC77DFF);
	}

	@Override
	public CastResult cast(AbilityContext ctx) {
		ServerPlayer caster = ctx.caster();
		Vec3 p = Targeting.lookGround(caster, ctx.param("range", 30)).add(0, 1, 0);
		ctx.level().addFreshEntity(EmpEntity.create(ctx.level(), caster, p.x, p.y, p.z, ctx.paramTicks("delay", 2.9),
				ctx.paramF("radius", 5), ctx.paramF("mana_burn", 100), ctx.paramF("damage_per_mana", 0.02),
				ctx.paramF("mob_damage", 2), ctx.paramF("mana_restore", 0.5)));
		return CastResult.SUCCESS;
	}
}

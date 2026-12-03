package com.invokerboss.hero.invoker.spell;

import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.ability.CastResult;
import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.hero.invoker.InvokerSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.invokerboss.entity.ForgeSpiritEntity;
import com.invokerboss.hero.invoker.Orb;
import com.invokerboss.registry.ModEntities;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.AABB;

/**
 * EEQ: summons Forge Spirits (2 when Quas and Exort are both at least {@code double_spirit_level}). Health and lifetime
 * scale with Quas, damage and armor with Exort. Recasting replaces the previous spirits.
 */
public class ForgeSpiritSpell extends InvokerSpell {
	public ForgeSpiritSpell() {
		super(1, 0, 2, 0xFFFF7A3D);
	}

	@Override
	public CastResult cast(AbilityContext ctx) {
		ServerPlayer caster = ctx.caster();
		ServerLevel level = ctx.level();
		for (ForgeSpiritEntity old : level.getEntitiesOfClass(ForgeSpiritEntity.class, new AABB(caster.blockPosition()).inflate(256),
				s -> s.summoner() == caster)) {
			old.discard();
		}
		int threshold = (int) ctx.param("double_spirit_level", 4);
		boolean two = ctx.data().abilityLevel(Orb.QUAS.abilityId()) >= threshold && ctx.data().abilityLevel(Orb.EXORT.abilityId()) >= threshold;
		int count = two ? 2 : 1;
		for (int i = 0; i < count; i++) {
			ForgeSpiritEntity spirit = ModEntities.FORGE_SPIRIT.create(level, EntitySpawnReason.MOB_SUMMONED);
			if (spirit == null) continue;
			double side = count == 1 ? 0 : (i == 0 ? -1.2 : 1.2);
			var look = com.invokerboss.core.combat.Targeting.flatLook(caster);
			spirit.setPos(caster.getX() + look.x * 1.5 - look.z * side, caster.getY(), caster.getZ() + look.z * 1.5 + look.x * side);
			spirit.setYRot(caster.getYRot());
			spirit.configure(caster, ctx.paramF("health", 10), ctx.paramF("armor", 1), ctx.paramF("damage", 2),
					ctx.paramF("attack_range", 12), ctx.paramTicks("attack_interval", 1.25), ctx.paramTicks("duration", 30));
			level.addFreshEntity(spirit);
			SpellFx.play(level, spirit.position().add(0, 0.7, 0), "forge_spirit");
		}
		return CastResult.SUCCESS;
	}
}

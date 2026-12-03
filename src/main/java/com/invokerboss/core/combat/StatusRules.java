package com.invokerboss.core.combat;

import com.invokerboss.api.ability.Ability;
import com.invokerboss.core.AbilityEvents;
import com.invokerboss.effect.GhostWalkEffect;
import com.invokerboss.hero.invoker.InvokerSpell;
import com.invokerboss.hero.invoker.InvokerSpells;
import com.invokerboss.hero.invoker.spell.TornadoLift;
import com.invokerboss.registry.ModEffects;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;

/** Stun / disarm / cyclone / ghost-walk rules wired into Fabric events. */
public final class StatusRules {
	private StatusRules() {}

	public static boolean isStunned(LivingEntity e) {
		return e.hasEffect(ModEffects.STUN) || e.hasEffect(ModEffects.CYCLONE);
	}

	public static boolean cannotAttack(LivingEntity e) {
		return isStunned(e) || e.hasEffect(ModEffects.DISARM);
	}

	public static void init() {
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((victim, source, amount) -> {
			// cycloned units are invulnerable (except to /kill-type damage)
			if (TornadoLift.isLifted(victim) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
			// stunned/disarmed attackers cannot land direct (melee) hits
			if (source.getEntity() instanceof LivingEntity attacker && source.getDirectEntity() == attacker
					&& !SpellDamage.isSpell(source) && cannotAttack(attacker)) return false;
			return true;
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((victim, source, base, taken, blocked) -> {
			if (source.getEntity() instanceof LivingEntity attacker && attacker != victim) GhostWalkEffect.breakOn(attacker);
		});
		AbilityEvents.AFTER_CAST.register(ctx -> {
			Ability a = ctx.ability();
			if (a instanceof InvokerSpell && a != InvokerSpells.GHOST_WALK) GhostWalkEffect.breakOn(ctx.caster());
		});
		ServerTickEvents.END_SERVER_TICK.register(TornadoLift::tick);
		ServerLifecycleEvents.SERVER_STOPPED.register(s -> TornadoLift.clear());
	}
}

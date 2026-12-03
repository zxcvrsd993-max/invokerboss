package com.invokerboss.core.combat;

import com.invokerboss.config.InvokerConfig;
import com.invokerboss.core.HeroSummon;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/** Who a hero's spells may hit (server config: PvP and friendly fire). */
public final class CombatRules {
	private CombatRules() {}

	/** True if {@code target} is the caster or on the caster's side (team, own summons/pets, summoner). */
	public static boolean isAlly(@Nullable Entity caster, Entity target) {
		if (caster == null) return false;
		if (caster == target) return true;
		if (caster.isAlliedTo(target)) return true;
		if (target instanceof HeroSummon s && s.summoner() == caster) return true;
		if (caster instanceof HeroSummon s && s.summoner() == target) return true;
		if (target instanceof OwnableEntity o && o.getOwner() == caster) return true;
		return false;
	}

	/** Whether a harmful spell from {@code caster} may affect {@code target}. */
	public static boolean canHarm(@Nullable Entity caster, Entity target) {
		if (!(target instanceof LivingEntity living) || !living.isAlive() || target.isSpectator()) return false;
		if (target instanceof ArmorStand) return false;
		if (target instanceof Player p && (p.isCreative() || p.isSpectator())) return false;
		if (caster == target) return false;
		Entity owner = caster instanceof HeroSummon s ? s.summoner() : caster;
		if (owner == target) return false;
		InvokerConfig cfg = InvokerConfig.get();
		if (target instanceof Player && !cfg.spellsAffectPlayers) return false;
		if (!cfg.friendlyFire && isAlly(owner, target)) return false;
		return true;
	}

	/** Whether a beneficial spell may target {@code target}. */
	public static boolean canHelp(Entity caster, Entity target) {
		return target instanceof LivingEntity l && l.isAlive() && (target == caster || isAlly(caster, target));
	}
}

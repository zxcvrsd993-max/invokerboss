package com.invokerboss.core.combat;

import com.invokerboss.config.InvokerConfig;
import com.invokerboss.util.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/** Spell damage: own damage type (ignores armor and the hurt cooldown, no vanilla knockback). */
public final class SpellDamage {
	public static final ResourceKey<DamageType> SPELL = ResourceKey.create(Registries.DAMAGE_TYPE, Ids.of("spell"));

	private SpellDamage() {}

	public static DamageSource source(ServerLevel level, @Nullable Entity direct, @Nullable Entity caster) {
		return level.damageSources().source(SPELL, direct, caster);
	}

	public static boolean isSpell(DamageSource source) {
		return source.is(SPELL);
	}

	/** Deals spell damage if the rules allow; returns true if damage was applied. */
	public static boolean hurt(ServerLevel level, @Nullable Entity direct, @Nullable Entity caster, LivingEntity target, float amount) {
		if (amount <= 0 || !CombatRules.canHarm(caster, target)) return false;
		float scaled = (float) (amount * InvokerConfig.get().spellDamageMultiplier);
		return target.hurtServer(level, source(level, direct, caster), scaled);
	}
}

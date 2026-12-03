package com.invokerboss.registry;

import com.invokerboss.core.fx.SpellFx;
import com.invokerboss.effect.ChaosBurnEffect;
import com.invokerboss.effect.ColdSnapEffect;
import com.invokerboss.effect.GhostWalkEffect;
import com.invokerboss.effect.SpeedShiftEffect;
import com.invokerboss.effect.SpellEffect;
import com.invokerboss.effect.StunEffect;
import com.invokerboss.util.Ids;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class ModEffects {
	/** Frozen / stunned: cannot move, jump, attack or cast. */
	public static final Holder<MobEffect> STUN = register("stun", new StunEffect(0xB8E8FF)
			.addAttributeModifier(Attributes.MOVEMENT_SPEED, Ids.of("stun_speed"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
			.addAttributeModifier(Attributes.JUMP_STRENGTH, Ids.of("stun_jump"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
	/** Cannot attack (Deafening Blast). */
	public static final Holder<MobEffect> DISARM = register("disarm", new SpellEffect(MobEffectCategory.HARMFUL, 0xE8E8FF));
	/** Movement slow, amplifier = percent. */
	public static final Holder<MobEffect> SLOW = register("slow", new SpeedShiftEffect(MobEffectCategory.HARMFUL, 0x6EA8D8, "spell_slow", 0, -1));
	/** Alacrity attack speed: +1% of base per amplifier level. */
	public static final Holder<MobEffect> ALACRITY = register("alacrity", new SpellEffect(MobEffectCategory.BENEFICIAL, 0xFF9BD5)
			.addAttributeModifier(Attributes.ATTACK_SPEED, Ids.of("alacrity_speed"), 0.01, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
	/** Alacrity bonus damage: +0.1 per amplifier level (hidden icon, paired with ALACRITY). */
	public static final Holder<MobEffect> EMPOWER = register("empower", new SpellEffect(MobEffectCategory.BENEFICIAL, 0xFF7A3D)
			.addAttributeModifier(Attributes.ATTACK_DAMAGE, Ids.of("alacrity_damage"), 0.1, AttributeModifier.Operation.ADD_VALUE));
	public static final Holder<MobEffect> COLD_SNAP = register("cold_snap", new ColdSnapEffect());
	public static final Holder<MobEffect> GHOST_WALK = register("ghost_walk", new GhostWalkEffect());
	public static final Holder<MobEffect> CHAOS_BURN = register("chaos_burn", new ChaosBurnEffect());
	/** Lifted by a Tornado: invulnerable and helpless. */
	public static final Holder<MobEffect> CYCLONE = register("cyclone", new StunEffect(0xB5E6C8));

	private ModEffects() {}

	private static Holder<MobEffect> register(String name, MobEffect effect) {
		return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Ids.of(name), effect);
	}

	public static int slowAmplifier(double fraction) {
		return ((SpeedShiftEffect) SLOW.value()).amplifierFor(fraction);
	}

	public static int ghostWalkAmplifier(double selfSpeed) {
		return ((SpeedShiftEffect) GHOST_WALK.value()).amplifierFor(selfSpeed);
	}

	public static void fx(ServerLevel level, Entity at, String key) {
		SpellFx.play(level, at.position().add(0, at.getBbHeight() / 2, 0), key);
	}

	public static void init() {}
}

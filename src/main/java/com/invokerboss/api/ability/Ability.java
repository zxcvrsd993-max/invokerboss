package com.invokerboss.api.ability;

import com.invokerboss.api.DotaRegistries;
import com.invokerboss.api.balance.Balance;
import com.invokerboss.api.balance.LevelSource;
import com.invokerboss.api.balance.ParamSet;
import com.invokerboss.api.resource.ResourceType;
import com.invokerboss.api.resource.ResourceTypes;
import com.invokerboss.data.HeroData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * A hero ability. Instances are registered in {@link DotaRegistries#ABILITIES}; all numbers come from the
 * datapack balance file {@code data/<ns>/dota/ability/<path>.json}. Standard keys:
 * {@code mana_cost}, {@code cooldown} (seconds), {@code cast_xp}. Everything else is ability-specific.
 *
 * <p>Server logic lives in {@link #cast}. Client visuals are registered separately (client
 * {@code AbilityFxRegistry}) keyed by the same id, so this class stays server-safe.
 */
public abstract class Ability {
	private final AbilityKind kind;
	private final int maxLevel;
	private final int color;

	protected Ability(AbilityKind kind, int maxLevel, int color) {
		this.kind = kind;
		this.maxLevel = maxLevel;
		this.color = color;
	}

	public final Identifier id() {
		Identifier id = DotaRegistries.ABILITIES.getKey(this);
		if (id == null) throw new IllegalStateException("Unregistered ability " + getClass().getName());
		return id;
	}

	public AbilityKind kind() { return kind; }

	/** Max learnable level (0 for abilities that are not learned directly). */
	public int maxLevel() { return maxLevel; }

	/** Theme color (ARGB) used by UI. */
	public int color() { return color; }

	public ResourceType resourceType() { return ResourceTypes.MANA; }

	public Component displayName() {
		return Component.translatable("ability." + id().getNamespace() + "." + id().getPath());
	}

	public Component description() {
		return Component.translatable("ability." + id().getNamespace() + "." + id().getPath() + ".desc");
	}

	public Identifier icon() {
		return Identifier.fromNamespaceAndPath(id().getNamespace(), "textures/gui/ability/" + id().getPath() + ".png");
	}

	/** How balance tables resolve levels for this ability. Default: "self" = learned level. */
	public LevelSource levelSource(HeroData data) {
		Identifier self = id();
		return source -> LevelSource.SELF.equals(source) ? data.abilityLevel(self) : data.levelOf(source);
	}

	public ParamSet params(boolean client) {
		return Balance.of(client).ability(id());
	}

	/** Whether a successful cast grants hero XP (spells yes; orbs/Invoke/toggles no). */
	public boolean grantsCastXp() {
		return kind != AbilityKind.UTILITY;
	}

	/** Whether the player's build allows this ability at all (e.g. required orb levels). */
	public boolean isUnlocked(HeroData data) {
		return maxLevel <= 0 || data.abilityLevel(id()) > 0;
	}

	public float cost(AbilityContext ctx) {
		return ctx.paramF("mana_cost", 0);
	}

	public int cooldownTicks(AbilityContext ctx) {
		return ctx.paramTicks("cooldown", 0);
	}

	/** Server-side effect. Called only after unlock/cooldown/resource checks passed. */
	public abstract CastResult cast(AbilityContext ctx);
}

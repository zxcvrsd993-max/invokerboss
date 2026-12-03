package com.invokerboss.api.hero;

import com.invokerboss.api.DotaRegistries;
import com.invokerboss.api.ability.Ability;
import com.invokerboss.api.balance.Balance;
import com.invokerboss.api.balance.ParamSet;
import com.invokerboss.api.resource.ResourceType;
import com.invokerboss.data.HeroData;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/**
 * A playable hero: its learnable abilities, resources and input handling. Hero-wide numbers come from
 * {@code data/<ns>/dota/hero/<path>.json}: {@code max_level}, {@code start_points},
 * {@code points_per_level}, {@code xp_to_next} and {@code <resource>_max}/{@code <resource>_regen}
 * per resource type (e.g. {@code mana_max}).
 */
public abstract class Hero {
	public final Identifier id() {
		Identifier id = DotaRegistries.HEROES.getKey(this);
		if (id == null) throw new IllegalStateException("Unregistered hero " + getClass().getName());
		return id;
	}

	public Component displayName() {
		return Component.translatable("hero." + id().getNamespace() + "." + id().getPath());
	}

	public ParamSet params(boolean client) {
		return Balance.of(client).hero(id());
	}

	/** Abilities that skill points can be spent on, in UI order. */
	public abstract List<Ability> learnableAbilities();

	/** All abilities shown in the hero screen (learnable + derived spells). */
	public abstract List<Ability> allAbilities();

	public abstract List<ResourceType> resources();

	/** Handles a key intent from the client. Runs on the server thread. */
	public abstract void onKey(ServerPlayer player, HeroKey key);

	/** Called every server tick for players playing this hero. */
	public void tick(ServerPlayer player, HeroData data) {}

	/** Called on join/respawn/level change so the hero can (re)apply passives. */
	public void refresh(ServerPlayer player) {}

	/** Called when a player stops playing this hero (hero switch or reset) to clear its state. */
	public void cleanup(ServerPlayer player) {}

	/** Extra rule for learning: e.g. Dota ultimates only at hero levels 6/12/18. */
	public boolean canLearn(HeroData data, Ability ability) {
		return data.abilityLevel(ability.id()) < ability.maxLevel();
	}
}

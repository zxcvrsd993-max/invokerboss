package com.invokerboss.core;

import com.invokerboss.api.DotaRegistries;
import com.invokerboss.api.ability.Ability;
import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.ability.CastResult;
import com.invokerboss.api.balance.LevelSource;
import com.invokerboss.api.balance.ParamSet;
import com.invokerboss.api.hero.Hero;
import com.invokerboss.api.hero.HeroKey;
import com.invokerboss.api.resource.ResourcePool;
import com.invokerboss.api.resource.ResourceType;
import com.invokerboss.config.InvokerConfig;
import com.invokerboss.data.Cooldown;
import com.invokerboss.data.HeroData;
import com.invokerboss.data.ModAttachments;
import com.invokerboss.hero.invoker.InvokerHero;
import java.util.function.UnaryOperator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

/** Server-authoritative access to hero data and the shared cast pipeline. */
public final class HeroManager {
	private HeroManager() {}

	public static HeroData get(Player player) {
		HeroData data = player.getAttached(ModAttachments.HERO_DATA);
		return data != null ? data : HeroData.fresh(InvokerHero.ID, 1);
	}

	/** Client-side read; null until the first sync arrives. */
	public static @Nullable HeroData getSynced(Player player) {
		return player.getAttached(ModAttachments.HERO_DATA);
	}

	public static void set(ServerPlayer player, HeroData data) {
		player.setAttached(ModAttachments.HERO_DATA, data);
	}

	public static HeroData update(ServerPlayer player, UnaryOperator<HeroData> op) {
		HeroData data = op.apply(get(player));
		set(player, data);
		return data;
	}

	public static @Nullable Hero hero(HeroData data) {
		return DotaRegistries.HEROES.getValue(data.hero());
	}

	/** Creates data for new players and recomputes level-dependent stats (resource max/regen). */
	public static void refresh(ServerPlayer player) {
		HeroData data = player.getAttached(ModAttachments.HERO_DATA);
		Hero hero;
		if (data == null) {
			hero = DotaRegistries.HEROES.getValue(InvokerHero.ID);
			int start = (int) hero.params(false).get("start_points", LevelSource.constant(1), 1);
			data = HeroData.fresh(InvokerHero.ID, start);
		} else {
			hero = hero(data);
			if (hero == null) { // hero removed from the game: fall back
				data = HeroData.fresh(InvokerHero.ID, 1);
				hero = DotaRegistries.HEROES.getValue(InvokerHero.ID);
			}
		}
		long now = player.level().getGameTime();
		ParamSet params = hero.params(false);
		for (ResourceType type : hero.resources()) {
			String key = type.id().getPath();
			float max = params.getFloat(key + "_max", data, 100);
			float regen = params.getFloat(key + "_regen", data, 1);
			ResourcePool pool = data.resources().get(type.id());
			pool = pool == null ? new ResourcePool(max, max, regen, now) : pool.withStats(now, max, regen);
			data = data.withResource(type, pool);
		}
		set(player, data);
		hero.refresh(player);
	}

	public static void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			HeroData data = get(player);
			Hero hero = hero(data);
			if (hero != null) hero.tick(player, data);
		}
	}

	public static void handleKey(ServerPlayer player, HeroKey key) {
		if (!player.isAlive() || player.isSpectator()) return;
		if (com.invokerboss.core.combat.StatusRules.isStunned(player)) {
			player.sendOverlayMessage(Component.translatable("msg.invokerboss.stunned"));
			return;
		}
		Hero hero = hero(get(player));
		if (hero != null) hero.onKey(player, key);
	}

	/**
	 * Full validation + cast + charge. Returns true if the ability was cast.
	 * Abilities may modify hero data inside {@link Ability#cast}; costs are applied on the fresh data afterwards.
	 */
	public static boolean tryCast(ServerPlayer player, Ability ability) {
		if (!player.isAlive() || player.isSpectator()) return false;
		HeroData data = get(player);
		long now = player.level().getGameTime();
		if (!ability.isUnlocked(data)) {
			player.sendOverlayMessage(Component.translatable("msg.invokerboss.locked", ability.displayName()));
			return false;
		}
		Cooldown cd = data.cooldown(ability.id());
		if (cd != null && cd.active(now) && !(player.isCreative() && InvokerConfig.get().creativeIgnoresCosts)) {
			player.sendOverlayMessage(Component.translatable("msg.invokerboss.cooldown", ability.displayName(),
					String.format("%.1f", cd.remainingSeconds(now, 0))));
			return false;
		}
		boolean free = player.isCreative() && InvokerConfig.get().creativeIgnoresCosts;
		AbilityContext ctx = new AbilityContext(player, data, ability, now);
		float cost = ability.cost(ctx);
		ResourceType type = ability.resourceType();
		if (free) cost = 0;
		if (cost > 0 && !data.resource(type).has(now, cost)) {
			player.sendOverlayMessage(Component.translatable("msg.invokerboss.no_resource", type.displayName()));
			return false;
		}
		CastResult result = ability.cast(ctx);
		if (result.message() != null) player.sendOverlayMessage(result.message());
		if (!result.success()) return false;
		if (result.chargeCosts()) {
			int cdTicks = free ? 0 : ability.cooldownTicks(ctx);
			HeroData fresh = get(player);
			if (cost > 0) fresh = fresh.withResource(type, fresh.resource(type).spend(now, cost));
			if (cdTicks > 0) {
				fresh = fresh.withCooldown(ability.id(), new Cooldown(now, now + cdTicks), now);
			}
			set(player, fresh);
			AbilityEvents.AFTER_CAST.invoker().afterCast(ctx);
		}
		return true;
	}
}

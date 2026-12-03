package com.invokerboss.core;

import com.invokerboss.api.DotaRegistries;
import com.invokerboss.api.ability.Ability;
import com.invokerboss.api.ability.AbilityContext;
import com.invokerboss.api.balance.LevelSource;
import com.invokerboss.api.balance.ParamSet;
import com.invokerboss.api.hero.Hero;
import com.invokerboss.config.InvokerConfig;
import com.invokerboss.data.HeroData;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Hero levels, experience and skill points (server side). */
public final class Progression {
	private Progression() {}

	public static void init() {
		AbilityEvents.AFTER_CAST.register(Progression::onCast);
	}

	// ---- queries ----

	public static int maxLevel(Hero hero) {
		return (int) hero.params(false).get("max_level", LevelSource.constant(1), 21);
	}

	public static int xpToNext(Hero hero, HeroData data, boolean client) {
		return Math.max(1, (int) hero.params(client).get("xp_to_next", data, 100));
	}

	/** Total skill points a hero of {@code level} has earned. */
	public static int totalPoints(Hero hero, int level) {
		ParamSet p = hero.params(false);
		int start = (int) p.get("start_points", LevelSource.constant(1), 1);
		int perLevel = (int) p.get("points_per_level", LevelSource.constant(1), 1);
		return start + perLevel * Math.max(0, level - 1);
	}

	public static int spentPoints(Hero hero, HeroData data) {
		int spent = 0;
		for (Ability a : hero.learnableAbilities()) spent += data.abilityLevel(a.id());
		return spent;
	}

	// ---- XP sources ----

	private static void onCast(AbilityContext ctx) {
		if (ctx.ability().grantsCastXp()) {
			addXp(ctx.caster(), InvokerConfig.get().xpPerSpellCast);
		}
	}

	/** Called on any living entity death; credits the killing hero (or the owner of a killing summon). */
	public static void onKill(LivingEntity victim, DamageSource source) {
		ServerPlayer killer = creditedPlayer(source.getEntity());
		if (killer == null || killer == victim) return;
		double xp = victim.getMaxHealth() * InvokerConfig.get().xpPerMobHealth;
		if (victim instanceof Player) xp *= InvokerConfig.get().xpPlayerKillMultiplier;
		addXp(killer, (int) Math.round(xp));
	}

	private static ServerPlayer creditedPlayer(Entity entity) {
		if (entity instanceof ServerPlayer p) return p;
		if (entity instanceof HeroSummon s && s.summoner() instanceof ServerPlayer p) return p;
		return null;
	}

	// ---- mutations ----

	public static void addXp(ServerPlayer player, int amount) {
		if (amount <= 0) return;
		HeroData data = HeroManager.get(player);
		Hero hero = HeroManager.hero(data);
		if (hero == null) return;
		int max = maxLevel(hero);
		if (data.level() >= max) return;
		int level = data.level(), xp = data.xp() + amount, points = data.skillPoints();
		int gained = 0;
		while (level < max) {
			int need = xpToNext(hero, data.withProgress(level, 0, points), false);
			if (xp < need) break;
			xp -= need;
			level++;
			gained++;
		}
		if (level >= max) xp = 0;
		points += totalPoints(hero, level) - totalPoints(hero, data.level());
		HeroManager.set(player, data.withProgress(level, xp, points));
		if (gained > 0) {
			HeroManager.refresh(player);
			player.sendSystemMessage(Component.translatable("msg.invokerboss.level_up", level));
			player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
					SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 1.2f);
		}
	}

	/** Sets the hero level; skill points are recomputed, refunding learned levels if they no longer fit. */
	public static void setLevel(ServerPlayer player, int level) {
		HeroData data = HeroManager.get(player);
		Hero hero = HeroManager.hero(data);
		if (hero == null) return;
		level = Math.max(1, Math.min(maxLevel(hero), level));
		int total = totalPoints(hero, level);
		int spent = spentPoints(hero, data);
		if (spent > total) {
			hero.cleanup(player);
			data = data.withAbilityLevels(Map.of());
			spent = 0;
		}
		HeroManager.set(player, data.withProgress(level, 0, total - spent));
		HeroManager.refresh(player);
	}

	public static void addPoints(ServerPlayer player, int points) {
		HeroManager.update(player, d -> d.withProgress(d.level(), d.xp(), Math.max(0, d.skillPoints() + points)));
	}

	/** Back to a level-1 hero: no learned abilities, no cooldowns, empty orbs/slots. */
	/** Switches the player to another hero, keeping hero level (XP and learned abilities restart). */
	public static boolean switchHero(ServerPlayer player, net.minecraft.resources.Identifier heroId) {
		Hero next = DotaRegistries.HEROES.getValue(heroId);
		if (next == null) return false;
		HeroData data = HeroManager.get(player);
		Hero old = HeroManager.hero(data);
		if (old != null) old.cleanup(player);
		int level = Math.max(1, Math.min(data.level(), maxLevel(next)));
		int points = totalPoints(next, level);
		HeroManager.set(player, HeroData.fresh(heroId, points).withProgress(level, 0, points));
		HeroManager.refresh(player);
		fillResources(player);
		return true;
	}

	private static void fillResources(ServerPlayer player) {
		long now = player.level().getGameTime();
		HeroManager.update(player, d -> {
			for (var entry : d.resources().entrySet()) {
				var type = DotaRegistries.RESOURCE_TYPES.getValue(entry.getKey());
				if (type != null) d = d.withResource(type, entry.getValue().full(now));
			}
			return d;
		});
	}

	public static void reset(ServerPlayer player) {
		HeroData data = HeroManager.get(player);
		Hero hero = HeroManager.hero(data);
		if (hero != null) hero.cleanup(player);
		int start = hero == null ? 1 : totalPoints(hero, 1);
		HeroManager.set(player, HeroData.fresh(data.hero(), start));
		HeroManager.refresh(player);
		fillResources(player);
	}

	/** Spends a skill point on {@code abilityId} if the hero allows it. */
	public static boolean learn(ServerPlayer player, Identifier abilityId) {
		HeroData data = HeroManager.get(player);
		Hero hero = HeroManager.hero(data);
		Ability ability = DotaRegistries.ABILITIES.getValue(abilityId);
		if (hero == null || ability == null || data.skillPoints() <= 0) return false;
		if (!hero.learnableAbilities().contains(ability) || !hero.canLearn(data, ability)) return false;
		HeroData updated = data.withAbilityLevel(abilityId, data.abilityLevel(abilityId) + 1);
		updated = updated.withProgress(updated.level(), updated.xp(), updated.skillPoints() - 1);
		HeroManager.set(player, updated);
		HeroManager.refresh(player);
		return true;
	}
}

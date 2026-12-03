package com.invokerboss.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.invokerboss.InvokerMod;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Server rules ({@code config/invokerboss.json}). Spell numbers live in the datapack
 * ({@code data/invokerboss/dota/...}); this file holds rules that are not "balance".
 * Missing keys keep their defaults; the file is rewritten with all keys on load.
 */
public final class InvokerConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static volatile InvokerConfig instance = new InvokerConfig();

	// ---- progression ----
	/** Hero XP per point of max health of a killed mob. */
	public double xpPerMobHealth = 1.0;
	/** Multiplier applied for killing players. */
	public double xpPlayerKillMultiplier = 3.0;
	/** Hero XP per successful spell cast (not orbs/Invoke). */
	public int xpPerSpellCast = 8;

	// ---- combat rules ----
	/** Whether spells can damage/affect other players at all. */
	public boolean spellsAffectPlayers = true;
	/** Whether spells can hit teammates (same scoreboard team) and the caster's own summons/pets. */
	public boolean friendlyFire = false;
	/** Global multiplier for spell damage. */
	public double spellDamageMultiplier = 1.0;

	// ---- world ----
	/** Ice Wall places temporary blocks (always restored). If false, it is a pure entity effect. */
	public boolean iceWallPlacesBlocks = true;

	// ---- misc ----
	/** Creative-mode players ignore cooldowns and mana (handy for testing). */
	public boolean creativeIgnoresCosts = false;

	public static InvokerConfig get() {
		return instance;
	}

	public static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve(InvokerMod.MOD_ID + ".json");
	}

	public static void load() {
		Path path = path();
		InvokerConfig cfg = new InvokerConfig();
		if (Files.exists(path)) {
			try (Reader r = Files.newBufferedReader(path)) {
				InvokerConfig read = GSON.fromJson(r, InvokerConfig.class);
				if (read != null) cfg = read;
			} catch (Exception e) {
				InvokerMod.LOG.error("Failed to read {}, using defaults", path, e);
			}
		}
		instance = cfg;
		try {
			Files.createDirectories(path.getParent());
			try (Writer w = Files.newBufferedWriter(path)) {
				GSON.toJson(cfg, w);
			}
		} catch (Exception e) {
			InvokerMod.LOG.warn("Failed to write {}", path, e);
		}
	}
}

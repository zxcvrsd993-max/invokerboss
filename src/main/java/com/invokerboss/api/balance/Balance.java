package com.invokerboss.api.balance;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.invokerboss.InvokerMod;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

/**
 * Balance tables for abilities and heroes. The server copy is loaded from datapacks
 * ({@code data/<ns>/dota/ability/<path>.json} → ability {@code <ns>:<path>}, same for {@code dota/hero}),
 * and the raw JSON is synced to clients so UIs show the exact server numbers.
 */
public final class Balance {
	public static final Balance SERVER = new Balance();
	public static final Balance CLIENT = new Balance();

	private volatile Map<Identifier, ParamSet> abilities = Map.of();
	private volatile Map<Identifier, ParamSet> heroes = Map.of();
	private volatile Map<Identifier, String> rawAbilities = Map.of();
	private volatile Map<Identifier, String> rawHeroes = Map.of();

	public static Balance of(Level level) {
		return level.isClientSide() ? CLIENT : SERVER;
	}

	public static Balance of(boolean client) {
		return client ? CLIENT : SERVER;
	}

	public ParamSet ability(Identifier id) {
		return abilities.getOrDefault(id, ParamSet.EMPTY);
	}

	public ParamSet hero(Identifier id) {
		return heroes.getOrDefault(id, ParamSet.EMPTY);
	}

	public Map<Identifier, String> rawAbilities() { return rawAbilities; }
	public Map<Identifier, String> rawHeroes() { return rawHeroes; }

	public void load(Map<Identifier, JsonElement> abilityJson, Map<Identifier, JsonElement> heroJson) {
		Map<Identifier, String> ra = new HashMap<>();
		Map<Identifier, String> rh = new HashMap<>();
		abilityJson.forEach((k, v) -> ra.put(k, v.toString()));
		heroJson.forEach((k, v) -> rh.put(k, v.toString()));
		loadRaw(ra, rh);
	}

	public void loadRaw(Map<Identifier, String> abilityJson, Map<Identifier, String> heroJson) {
		this.abilities = parseAll(abilityJson);
		this.heroes = parseAll(heroJson);
		this.rawAbilities = Map.copyOf(abilityJson);
		this.rawHeroes = Map.copyOf(heroJson);
		InvokerMod.LOG.info("Loaded balance: {} abilities, {} heroes", abilities.size(), heroes.size());
	}

	private static Map<Identifier, ParamSet> parseAll(Map<Identifier, String> raw) {
		Map<Identifier, ParamSet> out = new HashMap<>();
		raw.forEach((id, json) -> {
			try {
				out.put(id, ParamSet.parse(JsonParser.parseString(json)));
			} catch (Exception e) {
				InvokerMod.LOG.error("Bad balance file for {}: {}", id, e.getMessage());
			}
		});
		return Map.copyOf(out);
	}
}

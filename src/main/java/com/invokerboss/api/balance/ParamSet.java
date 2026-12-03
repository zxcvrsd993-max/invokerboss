package com.invokerboss.api.balance;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** All balance numbers of one ability or hero, loaded from a datapack JSON file. */
public final class ParamSet {
	public static final ParamSet EMPTY = new ParamSet(Map.of());

	private final Map<String, ParamValue> values;

	public ParamSet(Map<String, ParamValue> values) {
		this.values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
	}

	public static ParamSet parse(JsonElement json) {
		Map<String, ParamValue> map = new LinkedHashMap<>();
		JsonObject obj = json.getAsJsonObject();
		for (var entry : obj.entrySet()) {
			if (entry.getKey().startsWith("_")) continue; // comments / metadata
			map.put(entry.getKey(), ParamValue.parse(entry.getValue()));
		}
		return new ParamSet(map);
	}

	public double get(String key, LevelSource levels, double fallback) {
		ParamValue v = values.get(key);
		return v == null ? fallback : v.resolve(levels);
	}

	public float getFloat(String key, LevelSource levels, double fallback) {
		return (float) get(key, levels, fallback);
	}

	public ParamValue raw(String key) {
		return values.get(key);
	}

	public boolean has(String key) {
		return values.containsKey(key);
	}

	public Map<String, ParamValue> all() {
		return values;
	}
}

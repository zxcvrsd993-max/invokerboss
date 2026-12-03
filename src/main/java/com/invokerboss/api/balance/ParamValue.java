package com.invokerboss.api.balance;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

/**
 * A balance number: either a constant or a per-level table scaled by a level source.
 * <pre>
 *   "cooldown": 20                                   constant
 *   "damage":   [40, 60, 80]                          by the ability's own level ("self")
 *   "duration": {"scale": "invokerboss:quas", "values": [1, 1.5, 2]}   by another ability's level
 *   "mana_max": {"scale": "hero_level", "base": 100, "per_level": 12}   linear
 * </pre>
 * Level 0 (not learned) maps to the first entry; levels past the table clamp to the last entry.
 */
public sealed interface ParamValue {
	double resolve(LevelSource levels);

	/** Values for display, one per level (constant → single value). */
	double[] table();

	String source();

	record Constant(double value) implements ParamValue {
		public double resolve(LevelSource levels) { return value; }
		public double[] table() { return new double[] {value}; }
		public String source() { return LevelSource.SELF; }
	}

	record Table(String source, double[] values) implements ParamValue {
		public double resolve(LevelSource levels) {
			int lvl = levels.levelOf(source);
			int idx = Math.max(0, Math.min(values.length - 1, lvl - 1));
			return values[idx];
		}
		public double[] table() { return values.clone(); }
	}

	record Linear(String source, double base, double perLevel) implements ParamValue {
		public double resolve(LevelSource levels) {
			return base + perLevel * Math.max(0, levels.levelOf(source) - 1);
		}
		public double[] table() { return new double[] {base, base + perLevel}; }
	}

	static ParamValue parse(JsonElement e) {
		if (e.isJsonPrimitive()) return new Constant(e.getAsDouble());
		if (e.isJsonArray()) return new Table(LevelSource.SELF, toArray(e.getAsJsonArray()));
		if (e.isJsonObject()) {
			JsonObject o = e.getAsJsonObject();
			String source = o.has("scale") ? o.get("scale").getAsString() : LevelSource.SELF;
			if (o.has("values")) return new Table(source, toArray(o.getAsJsonArray("values")));
			if (o.has("base")) return new Linear(source, o.get("base").getAsDouble(),
					o.has("per_level") ? o.get("per_level").getAsDouble() : 0);
		}
		throw new JsonParseException("Invalid balance value: " + e);
	}

	private static double[] toArray(JsonArray arr) {
		if (arr.isEmpty()) throw new JsonParseException("Empty balance table");
		double[] out = new double[arr.size()];
		for (int i = 0; i < out.length; i++) out[i] = arr.get(i).getAsDouble();
		return out;
	}
}

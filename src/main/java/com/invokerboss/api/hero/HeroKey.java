package com.invokerboss.api.hero;

/**
 * Generic hero input slots. Each hero decides what a key does (Invoker: Quas, Wex, Exort, Invoke,
 * cast slot 1, cast slot 2). Clients only ever send these intents; all logic runs on the server.
 */
public enum HeroKey {
	ABILITY_1,
	ABILITY_2,
	ABILITY_3,
	ABILITY_4,
	ABILITY_5,
	ABILITY_6;

	private static final HeroKey[] VALUES = values();

	public static HeroKey byId(int id) {
		return id >= 0 && id < VALUES.length ? VALUES[id] : null;
	}
}

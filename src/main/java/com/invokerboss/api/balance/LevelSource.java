package com.invokerboss.api.balance;

/** Supplies levels for balance scaling sources ("self", "hero_level" or an ability id). */
@FunctionalInterface
public interface LevelSource {
	String SELF = "self";
	String HERO_LEVEL = "hero_level";

	int levelOf(String source);

	static LevelSource constant(int level) {
		return s -> level;
	}
}

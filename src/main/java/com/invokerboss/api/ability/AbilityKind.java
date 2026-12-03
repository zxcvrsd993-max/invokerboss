package com.invokerboss.api.ability;

public enum AbilityKind {
	/** Learnable with skill points, has levels (e.g. Quas). */
	BASIC,
	/** Ultimate-type learnable ability. */
	ULTIMATE,
	/** Not learned directly; level derived from other abilities (e.g. Invoker's spells). */
	DERIVED,
	/** Hero-internal utility ability (e.g. Invoke). */
	UTILITY
}

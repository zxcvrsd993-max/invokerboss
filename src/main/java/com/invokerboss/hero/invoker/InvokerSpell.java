package com.invokerboss.hero.invoker;

import com.invokerboss.api.ability.Ability;
import com.invokerboss.api.ability.AbilityKind;
import com.invokerboss.api.balance.LevelSource;
import com.invokerboss.data.HeroData;

/**
 * A spell produced by Invoke. It has no own level: every balance value names the orb it scales with
 * ({@code {"scale": "invokerboss:quas", "values": [...]}}), exactly like Dota.
 */
public abstract class InvokerSpell extends Ability {
	private final int quas;
	private final int wex;
	private final int exort;

	protected InvokerSpell(int quas, int wex, int exort, int color) {
		super(AbilityKind.DERIVED, 0, color);
		if (quas + wex + exort != InvokerState.MAX_ORBS) throw new IllegalArgumentException("Recipe must use 3 orbs");
		this.quas = quas;
		this.wex = wex;
		this.exort = exort;
	}

	public int count(Orb orb) {
		return switch (orb) {
			case QUAS -> quas;
			case WEX -> wex;
			case EXORT -> exort;
		};
	}

	/** Recipe key, e.g. "QQW". */
	public String recipe() {
		return "Q".repeat(quas) + "W".repeat(wex) + "E".repeat(exort);
	}

	@Override
	public boolean isUnlocked(HeroData data) {
		for (Orb orb : Orb.values()) {
			if (count(orb) > 0 && data.abilityLevel(orb.abilityId()) <= 0) return false;
		}
		return true;
	}

	@Override
	public LevelSource levelSource(HeroData data) {
		return source -> LevelSource.SELF.equals(source) ? 1 : data.levelOf(source);
	}
}

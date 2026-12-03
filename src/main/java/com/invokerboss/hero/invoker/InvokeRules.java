package com.invokerboss.hero.invoker;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.Identifier;

/** Pure Dota Invoke slot rules, separated for testing. */
public final class InvokeRules {
	private InvokeRules() {}

	public enum Outcome {
		/** New spell placed in slot 1, old slot 1 moved to slot 2. Invoke goes on cooldown. */
		INVOKED,
		/** Spell was in slot 2: slots swapped, no cooldown/mana. */
		SWAPPED,
		/** Spell already in slot 1: nothing happens, no cooldown/mana. */
		ALREADY_FIRST
	}

	public record Result(Outcome outcome, List<Identifier> slots) {}

	public static Result apply(List<Identifier> slots, Identifier spell) {
		Identifier first = slots.isEmpty() ? null : slots.get(0);
		Identifier second = slots.size() > 1 ? slots.get(1) : null;
		if (spell.equals(first)) return new Result(Outcome.ALREADY_FIRST, slots);
		List<Identifier> out = new ArrayList<>(2);
		out.add(spell);
		if (first != null) out.add(first);
		return new Result(spell.equals(second) ? Outcome.SWAPPED : Outcome.INVOKED, out);
	}
}

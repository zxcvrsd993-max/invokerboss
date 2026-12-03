package com.invokerboss.hero.invoker;

import com.invokerboss.api.DotaRegistries;
import com.invokerboss.hero.invoker.spell.PlaceholderSpell;
import com.invokerboss.util.Ids;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Registry;

/** Registers Invoker's abilities and maps orb combinations to spells. */
public final class InvokerSpells {
	private static final Map<Integer, InvokerSpell> BY_RECIPE = new HashMap<>();
	private static final List<InvokerSpell> ALL = new ArrayList<>();

	public static final OrbAbility QUAS = Registry.register(DotaRegistries.ABILITIES, Orb.QUAS.abilityId(), new OrbAbility(Orb.QUAS));
	public static final OrbAbility WEX = Registry.register(DotaRegistries.ABILITIES, Orb.WEX.abilityId(), new OrbAbility(Orb.WEX));
	public static final OrbAbility EXORT = Registry.register(DotaRegistries.ABILITIES, Orb.EXORT.abilityId(), new OrbAbility(Orb.EXORT));
	public static final InvokeAbility INVOKE = Registry.register(DotaRegistries.ABILITIES, Ids.of("invoke"), new InvokeAbility());

	public static final InvokerSpell COLD_SNAP = spell("cold_snap", new PlaceholderSpell(3, 0, 0, 0xFF7FD8FF));
	public static final InvokerSpell GHOST_WALK = spell("ghost_walk", new PlaceholderSpell(2, 1, 0, 0xFF9FB8FF));
	public static final InvokerSpell ICE_WALL = spell("ice_wall", new PlaceholderSpell(2, 0, 1, 0xFFA8F0FF));
	public static final InvokerSpell EMP = spell("emp", new PlaceholderSpell(0, 3, 0, 0xFFC77DFF));
	public static final InvokerSpell TORNADO = spell("tornado", new PlaceholderSpell(1, 2, 0, 0xFFB5E6C8));
	public static final InvokerSpell ALACRITY = spell("alacrity", new PlaceholderSpell(0, 2, 1, 0xFFFF9BD5));
	public static final InvokerSpell SUN_STRIKE = spell("sun_strike", new PlaceholderSpell(0, 0, 3, 0xFFFFD34D));
	public static final InvokerSpell FORGE_SPIRIT = spell("forge_spirit", new PlaceholderSpell(1, 0, 2, 0xFFFF7A3D));
	public static final InvokerSpell CHAOS_METEOR = spell("chaos_meteor", new PlaceholderSpell(0, 1, 2, 0xFFFF4D1F));
	public static final InvokerSpell DEAFENING_BLAST = spell("deafening_blast", new PlaceholderSpell(1, 1, 1, 0xFFE8E8FF));

	private InvokerSpells() {}

	private static InvokerSpell spell(String name, InvokerSpell spell) {
		Registry.register(DotaRegistries.ABILITIES, Ids.of(name), spell);
		InvokerSpell prev = BY_RECIPE.put(key(spell.count(Orb.QUAS), spell.count(Orb.WEX), spell.count(Orb.EXORT)), spell);
		if (prev != null) throw new IllegalStateException("Duplicate Invoker recipe " + spell.recipe());
		ALL.add(spell);
		return spell;
	}

	private static int key(int q, int w, int e) {
		return q * 100 + w * 10 + e;
	}

	public static InvokerSpell byOrbs(List<Orb> orbs) {
		int q = 0, w = 0, e = 0;
		for (Orb o : orbs) {
			switch (o) {
				case QUAS -> q++;
				case WEX -> w++;
				case EXORT -> e++;
			}
		}
		return BY_RECIPE.get(key(q, w, e));
	}

	public static List<InvokerSpell> all() {
		return List.copyOf(ALL);
	}

	public static List<OrbAbility> orbs() {
		return List.of(QUAS, WEX, EXORT);
	}

	public static void init() {}
}

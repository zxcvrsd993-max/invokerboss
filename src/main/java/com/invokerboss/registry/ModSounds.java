package com.invokerboss.registry;

import com.invokerboss.util.Ids;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import org.jspecify.annotations.Nullable;

/** Spell sounds. Files: assets/invokerboss/sounds/*.ogg (procedural placeholders, see tools/gen_sounds.py). */
public final class ModSounds {
	private static final Map<String, SoundEvent> BY_NAME = new LinkedHashMap<>();

	public static final String[] NAMES = {
			"orb_quas", "orb_wex", "orb_exort", "invoke",
			"cold_snap", "cold_snap_proc", "ghost_walk", "ice_wall", "emp_charge", "emp_blast", "tornado", "tornado_land",
			"alacrity", "sun_strike_charge", "sun_strike_blast", "forge_spirit", "forge_spirit_attack",
			"meteor_incoming", "meteor_impact", "deafening_blast"
	};

	static {
		for (String name : NAMES) {
			Identifier id = Ids.of(name);
			BY_NAME.put(name, Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id)));
		}
	}

	private ModSounds() {}

	public static @Nullable SoundEvent get(String name) {
		return BY_NAME.get(name);
	}

	public static void init() {}
}

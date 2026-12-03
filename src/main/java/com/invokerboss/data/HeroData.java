package com.invokerboss.data;

import com.invokerboss.api.balance.LevelSource;
import com.invokerboss.api.resource.ResourcePool;
import com.invokerboss.api.resource.ResourceType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

/**
 * Hero-agnostic per-player progression and combat state. Immutable: every change creates a new
 * instance and is stored with {@code setAttached}, which triggers persistence and client sync.
 *
 * @param hero          selected hero id
 * @param level         hero level (1..max)
 * @param xp            experience towards the next level
 * @param skillPoints   unspent skill points
 * @param abilityLevels learned levels of learnable abilities (Invoker: quas/wex/exort)
 * @param resources     resource pools by resource type id
 * @param cooldowns     active cooldowns by ability id
 */
public record HeroData(
		Identifier hero,
		int level,
		int xp,
		int skillPoints,
		Map<Identifier, Integer> abilityLevels,
		Map<Identifier, ResourcePool> resources,
		Map<Identifier, Cooldown> cooldowns
) implements LevelSource {
	public HeroData {
		abilityLevels = Map.copyOf(abilityLevels);
		resources = Map.copyOf(resources);
		cooldowns = Map.copyOf(cooldowns);
	}

	public static final Codec<HeroData> CODEC = RecordCodecBuilder.create(i -> i.group(
			Identifier.CODEC.fieldOf("hero").forGetter(HeroData::hero),
			Codec.INT.fieldOf("level").forGetter(HeroData::level),
			Codec.INT.fieldOf("xp").forGetter(HeroData::xp),
			Codec.INT.fieldOf("skill_points").forGetter(HeroData::skillPoints),
			Codec.unboundedMap(Identifier.CODEC, Codec.INT).fieldOf("ability_levels").forGetter(HeroData::abilityLevels),
			Codec.unboundedMap(Identifier.CODEC, ResourcePool.CODEC).fieldOf("resources").forGetter(HeroData::resources),
			Codec.unboundedMap(Identifier.CODEC, Cooldown.CODEC).fieldOf("cooldowns").forGetter(HeroData::cooldowns)
	).apply(i, HeroData::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, HeroData> STREAM_CODEC = StreamCodec.composite(
			Identifier.STREAM_CODEC, HeroData::hero,
			ByteBufCodecs.VAR_INT, HeroData::level,
			ByteBufCodecs.VAR_INT, HeroData::xp,
			ByteBufCodecs.VAR_INT, HeroData::skillPoints,
			ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, ByteBufCodecs.VAR_INT), HeroData::abilityLevels,
			ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, ResourcePool.STREAM_CODEC), HeroData::resources,
			ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, Cooldown.STREAM_CODEC), HeroData::cooldowns,
			HeroData::new);

	public static HeroData fresh(Identifier hero, int startPoints) {
		return new HeroData(hero, 1, 0, startPoints, Map.of(), Map.of(), Map.of());
	}

	// ---- queries ----

	public int abilityLevel(Identifier ability) {
		return abilityLevels.getOrDefault(ability, 0);
	}

	public ResourcePool resource(ResourceType type) {
		return resources.getOrDefault(type.id(), ResourcePool.EMPTY);
	}

	public Cooldown cooldown(Identifier ability) {
		return cooldowns.get(ability);
	}

	public boolean onCooldown(Identifier ability, long now) {
		Cooldown c = cooldowns.get(ability);
		return c != null && c.active(now);
	}

	@Override
	public int levelOf(String source) {
		if (HERO_LEVEL.equals(source)) return level;
		Identifier id = Identifier.tryParse(source);
		return id == null ? 0 : abilityLevel(id);
	}

	// ---- modifications (return new instances) ----

	public HeroData withHero(Identifier newHero) {
		return new HeroData(newHero, level, xp, skillPoints, abilityLevels, resources, cooldowns);
	}

	public HeroData withProgress(int newLevel, int newXp, int newPoints) {
		return new HeroData(hero, newLevel, newXp, newPoints, abilityLevels, resources, cooldowns);
	}

	public HeroData withAbilityLevel(Identifier ability, int lvl) {
		Map<Identifier, Integer> m = new HashMap<>(abilityLevels);
		if (lvl <= 0) m.remove(ability); else m.put(ability, lvl);
		return new HeroData(hero, level, xp, skillPoints, m, resources, cooldowns);
	}

	public HeroData withAbilityLevels(Map<Identifier, Integer> levels) {
		return new HeroData(hero, level, xp, skillPoints, levels, resources, cooldowns);
	}

	public HeroData withResource(ResourceType type, ResourcePool pool) {
		Map<Identifier, ResourcePool> m = new HashMap<>(resources);
		m.put(type.id(), pool);
		return new HeroData(hero, level, xp, skillPoints, abilityLevels, m, cooldowns);
	}

	public HeroData withCooldown(Identifier ability, Cooldown cd, long now) {
		Map<Identifier, Cooldown> m = new HashMap<>();
		cooldowns.forEach((k, v) -> { if (v.active(now)) m.put(k, v); }); // prune expired
		if (cd == null) m.remove(ability); else m.put(ability, cd);
		return new HeroData(hero, level, xp, skillPoints, abilityLevels, resources, m);
	}

	public HeroData clearCooldowns() {
		return new HeroData(hero, level, xp, skillPoints, abilityLevels, resources, Map.of());
	}
}

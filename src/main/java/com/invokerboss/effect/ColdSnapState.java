package com.invokerboss.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;

/** Parameters of an active Cold Snap on its victim (stored as a persistent entity attachment). */
public record ColdSnapState(UUID caster, float damage, int freezeTicks, int intervalTicks, float threshold, long nextProc) {
	public static final Codec<ColdSnapState> CODEC = RecordCodecBuilder.create(i -> i.group(
			UUIDUtil.CODEC.fieldOf("caster").forGetter(ColdSnapState::caster),
			Codec.FLOAT.fieldOf("damage").forGetter(ColdSnapState::damage),
			Codec.INT.fieldOf("freeze").forGetter(ColdSnapState::freezeTicks),
			Codec.INT.fieldOf("interval").forGetter(ColdSnapState::intervalTicks),
			Codec.FLOAT.fieldOf("threshold").forGetter(ColdSnapState::threshold),
			Codec.LONG.fieldOf("next").forGetter(ColdSnapState::nextProc)
	).apply(i, ColdSnapState::new));

	public ColdSnapState withNext(long next) {
		return new ColdSnapState(caster, damage, freezeTicks, intervalTicks, threshold, next);
	}
}

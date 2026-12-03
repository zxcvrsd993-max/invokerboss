package com.invokerboss.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Cooldown window in level game time ticks. */
public record Cooldown(long start, long end) {
	public static final Codec<Cooldown> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.LONG.fieldOf("start").forGetter(Cooldown::start),
			Codec.LONG.fieldOf("end").forGetter(Cooldown::end)
	).apply(i, Cooldown::new));

	public static final StreamCodec<ByteBuf, Cooldown> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_LONG, Cooldown::start,
			ByteBufCodecs.VAR_LONG, Cooldown::end,
			Cooldown::new);

	public boolean active(long now) {
		return now < end;
	}

	public float remainingSeconds(long now, float partial) {
		return Math.max(0f, (end - now - partial) / 20f);
	}

	/** 1 = just started, 0 = ready. */
	public float fraction(long now, float partial) {
		long total = end - start;
		if (total <= 0) return 0f;
		return Math.max(0f, Math.min(1f, (end - now - partial) / (float) total));
	}
}

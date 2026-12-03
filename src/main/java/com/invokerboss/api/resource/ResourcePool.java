package com.invokerboss.api.resource;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/**
 * Immutable, time-stamped resource value. Regeneration is computed lazily from {@code stamp}
 * (level game time), so the pool only needs to be synced when it is spent or its stats change,
 * not every tick. Client and server evaluate the same formula.
 */
public record ResourcePool(float value, float max, float regenPerSecond, long stamp) {
	public static final ResourcePool EMPTY = new ResourcePool(0, 0, 0, 0);

	public static final Codec<ResourcePool> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.FLOAT.fieldOf("value").forGetter(ResourcePool::value),
			Codec.FLOAT.fieldOf("max").forGetter(ResourcePool::max),
			Codec.FLOAT.fieldOf("regen").forGetter(ResourcePool::regenPerSecond),
			Codec.LONG.fieldOf("stamp").forGetter(ResourcePool::stamp)
	).apply(i, ResourcePool::new));

	public static final StreamCodec<ByteBuf, ResourcePool> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.FLOAT, ResourcePool::value,
			ByteBufCodecs.FLOAT, ResourcePool::max,
			ByteBufCodecs.FLOAT, ResourcePool::regenPerSecond,
			ByteBufCodecs.VAR_LONG, ResourcePool::stamp,
			ResourcePool::new);

	public float current(long now) {
		return current(now, 0f);
	}

	public float current(long now, float partialTick) {
		float elapsed = Math.max(0f, (now - stamp) + partialTick) / 20f;
		return Mth.clamp(value + regenPerSecond * elapsed, 0f, max);
	}

	public boolean has(long now, float amount) {
		return current(now) + 1.0e-4f >= amount;
	}

	public ResourcePool spend(long now, float amount) {
		return new ResourcePool(Math.max(0f, current(now) - amount), max, regenPerSecond, now);
	}

	public ResourcePool add(long now, float amount) {
		return new ResourcePool(Mth.clamp(current(now) + amount, 0f, max), max, regenPerSecond, now);
	}

	public ResourcePool full(long now) {
		return new ResourcePool(max, max, regenPerSecond, now);
	}

	/** Changes max/regen keeping the current fill ratio (as Dota does when max mana grows). */
	public ResourcePool withStats(long now, float newMax, float newRegen) {
		if (newMax == max && newRegen == regenPerSecond) return this;
		float cur = current(now);
		float ratio = max <= 0 ? 1f : cur / max;
		return new ResourcePool(newMax * ratio, newMax, newRegen, now);
	}
}

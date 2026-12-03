package com.invokerboss.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Temporary blocks in one chunk with the states to restore. Immutable; stored as a persistent chunk attachment. */
public record TempBlockSet(Map<BlockPos, Entry> entries) {
	public static final TempBlockSet EMPTY = new TempBlockSet(Map.of());

	public record Entry(BlockState original, long expire) {}

	private record Flat(BlockPos pos, BlockState original, long expire) {
		static final Codec<Flat> CODEC = RecordCodecBuilder.create(i -> i.group(
				BlockPos.CODEC.fieldOf("pos").forGetter(Flat::pos),
				BlockState.CODEC.fieldOf("original").forGetter(Flat::original),
				Codec.LONG.fieldOf("expire").forGetter(Flat::expire)
		).apply(i, Flat::new));
	}

	public static final Codec<TempBlockSet> CODEC = Flat.CODEC.listOf().xmap(
			list -> {
				Map<BlockPos, Entry> m = new HashMap<>();
				for (Flat f : list) m.put(f.pos(), new Entry(f.original(), f.expire()));
				return new TempBlockSet(m);
			},
			set -> set.entries().entrySet().stream().map(e -> new Flat(e.getKey(), e.getValue().original(), e.getValue().expire())).toList());

	public TempBlockSet {
		entries = Map.copyOf(entries);
	}

	public TempBlockSet with(BlockPos pos, Entry entry) {
		Map<BlockPos, Entry> m = new HashMap<>(entries);
		m.putIfAbsent(pos.immutable(), entry); // keep the first original if re-covered
		return new TempBlockSet(m);
	}

	public TempBlockSet without(List<BlockPos> positions) {
		Map<BlockPos, Entry> m = new HashMap<>(entries);
		positions.forEach(m::remove);
		return new TempBlockSet(m);
	}

	public boolean isEmpty() {
		return entries.isEmpty();
	}
}

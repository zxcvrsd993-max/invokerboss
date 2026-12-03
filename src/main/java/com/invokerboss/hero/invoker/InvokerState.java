package com.invokerboss.hero.invoker;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

/**
 * Invoker-specific state, synced to everyone tracking the player (others see the orbs).
 *
 * @param orbs  orb queue, oldest first, at most {@link #MAX_ORBS}
 * @param slots invoked spells; index 0 = slot 1 (D in Dota), index 1 = slot 2 (F)
 */
public record InvokerState(List<Orb> orbs, List<Identifier> slots) {
	public static final int MAX_ORBS = 3;
	public static final int MAX_SLOTS = 2;
	public static final InvokerState EMPTY = new InvokerState(List.of(), List.of());

	public InvokerState {
		orbs = List.copyOf(orbs.size() > MAX_ORBS ? orbs.subList(orbs.size() - MAX_ORBS, orbs.size()) : orbs);
		slots = List.copyOf(slots.size() > MAX_SLOTS ? slots.subList(0, MAX_SLOTS) : slots);
	}

	public static final Codec<InvokerState> CODEC = RecordCodecBuilder.create(i -> i.group(
			Orb.CODEC.listOf().fieldOf("orbs").forGetter(InvokerState::orbs),
			Identifier.CODEC.listOf().fieldOf("slots").forGetter(InvokerState::slots)
	).apply(i, InvokerState::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, InvokerState> STREAM_CODEC = StreamCodec.composite(
			Orb.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ORBS)), InvokerState::orbs,
			Identifier.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_SLOTS)), InvokerState::slots,
			InvokerState::new);

	/** Pushes a new orb, evicting the oldest one when full (Dota orb queue). */
	public InvokerState pushOrb(Orb orb) {
		List<Orb> list = new ArrayList<>(orbs);
		list.add(orb);
		if (list.size() > MAX_ORBS) list.removeFirst();
		return new InvokerState(list, slots);
	}

	public int count(Orb orb) {
		int c = 0;
		for (Orb o : orbs) if (o == orb) c++;
		return c;
	}

	public Identifier slot(int index) {
		return index < slots.size() ? slots.get(index) : null;
	}

	public InvokerState withSlots(List<Identifier> newSlots) {
		return new InvokerState(orbs, newSlots);
	}

	public InvokerState withOrbs(List<Orb> newOrbs) {
		return new InvokerState(newOrbs, slots);
	}
}

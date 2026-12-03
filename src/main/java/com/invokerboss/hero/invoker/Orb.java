package com.invokerboss.hero.invoker;

import com.invokerboss.util.Ids;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;

public enum Orb implements StringRepresentable {
	QUAS("quas", 0xFF4FC3FF),
	WEX("wex", 0xFFD36BFF),
	EXORT("exort", 0xFFFF8A2B);

	public static final Codec<Orb> CODEC = StringRepresentable.fromEnum(Orb::values);
	public static final StreamCodec<ByteBuf, Orb> STREAM_CODEC = ByteBufCodecs.idMapper(i -> values()[i], Orb::ordinal);

	private final String name;
	private final int color;
	private final Identifier abilityId;

	Orb(String name, int color) {
		this.name = name;
		this.color = color;
		this.abilityId = Ids.of(name);
	}

	/** Id of the learnable orb ability whose level drives this orb's power. */
	public Identifier abilityId() { return abilityId; }

	public int color() { return color; }

	@Override
	public String getSerializedName() { return name; }
}

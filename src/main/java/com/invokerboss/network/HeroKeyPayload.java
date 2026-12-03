package com.invokerboss.network;

import com.invokerboss.util.Ids;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** C2S: the player pressed a hero key. Only an intent; the server validates everything. */
public record HeroKeyPayload(int key) implements CustomPacketPayload {
	public static final Type<HeroKeyPayload> TYPE = new Type<>(Ids.of("hero_key"));
	public static final StreamCodec<ByteBuf, HeroKeyPayload> CODEC =
			ByteBufCodecs.VAR_INT.map(HeroKeyPayload::new, HeroKeyPayload::key);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}

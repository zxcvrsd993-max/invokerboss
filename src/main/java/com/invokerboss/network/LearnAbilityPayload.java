package com.invokerboss.network;

import com.invokerboss.util.Ids;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** C2S: spend one skill point on an ability (validated server-side). */
public record LearnAbilityPayload(Identifier ability) implements CustomPacketPayload {
	public static final Type<LearnAbilityPayload> TYPE = new Type<>(Ids.of("learn_ability"));
	public static final StreamCodec<ByteBuf, LearnAbilityPayload> CODEC =
			Identifier.STREAM_CODEC.map(LearnAbilityPayload::new, LearnAbilityPayload::ability);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}

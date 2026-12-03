package com.invokerboss.network;

import com.invokerboss.util.Ids;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** S2C: raw balance JSON so client UIs show the server's numbers. */
public record BalanceSyncPayload(Map<Identifier, String> abilities, Map<Identifier, String> heroes) implements CustomPacketPayload {
	public static final int MAX_SIZE = 4 * 1024 * 1024;
	public static final Type<BalanceSyncPayload> TYPE = new Type<>(Ids.of("balance_sync"));
	private static final StreamCodec<RegistryFriendlyByteBuf, Map<Identifier, String>> MAP =
			ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, ByteBufCodecs.stringUtf8(1 << 20));
	public static final StreamCodec<RegistryFriendlyByteBuf, BalanceSyncPayload> CODEC = StreamCodec.composite(
			MAP, BalanceSyncPayload::abilities,
			MAP, BalanceSyncPayload::heroes,
			BalanceSyncPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}

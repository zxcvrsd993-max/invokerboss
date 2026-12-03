package com.invokerboss.client.network;

import com.invokerboss.api.balance.Balance;
import com.invokerboss.network.BalanceSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import java.util.Map;

public final class ClientNetworking {
	private ClientNetworking() {}

	public static void init() {
		ClientPlayNetworking.registerGlobalReceiver(BalanceSyncPayload.TYPE, (payload, ctx) ->
				Balance.CLIENT.loadRaw(payload.abilities(), payload.heroes()));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> Balance.CLIENT.loadRaw(Map.of(), Map.of()));
	}
}

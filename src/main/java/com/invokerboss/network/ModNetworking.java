package com.invokerboss.network;

import com.invokerboss.api.balance.Balance;
import com.invokerboss.api.hero.HeroKey;
import com.invokerboss.core.HeroManager;
import com.invokerboss.core.Progression;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class ModNetworking {
	private ModNetworking() {}

	public static void init() {
		PayloadTypeRegistry.serverboundPlay().register(HeroKeyPayload.TYPE, HeroKeyPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(LearnAbilityPayload.TYPE, LearnAbilityPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().registerLarge(BalanceSyncPayload.TYPE, BalanceSyncPayload.CODEC, BalanceSyncPayload.MAX_SIZE);

		ServerPlayNetworking.registerGlobalReceiver(HeroKeyPayload.TYPE, (payload, ctx) -> {
			HeroKey key = HeroKey.byId(payload.key());
			if (key != null) HeroManager.handleKey(ctx.player(), key);
		});
		ServerPlayNetworking.registerGlobalReceiver(LearnAbilityPayload.TYPE, (payload, ctx) ->
				Progression.learn(ctx.player(), payload.ability()));
	}

	public static void syncBalance(ServerPlayer player) {
		if (ServerPlayNetworking.canSend(player, BalanceSyncPayload.TYPE)) {
			ServerPlayNetworking.send(player, new BalanceSyncPayload(Balance.SERVER.rawAbilities(), Balance.SERVER.rawHeroes()));
		}
	}
}

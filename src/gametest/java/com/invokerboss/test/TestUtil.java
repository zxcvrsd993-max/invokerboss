package com.invokerboss.test;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

final class TestUtil {
	private TestUtil() {}

	static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	static void check(boolean condition, String what) {
		if (!condition) throw new AssertionError("Check failed: " + what);
	}
}

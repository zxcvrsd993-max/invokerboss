package com.invokerboss.test;

import com.invokerboss.api.hero.HeroKey;
import com.invokerboss.api.resource.ResourceTypes;
import com.invokerboss.client.keybind.ModKeys;
import com.invokerboss.core.HeroManager;
import com.invokerboss.data.HeroData;
import com.invokerboss.hero.invoker.InvokerHero;
import com.invokerboss.hero.invoker.InvokerSpells;
import com.invokerboss.hero.invoker.InvokerState;
import com.invokerboss.hero.invoker.Orb;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

@SuppressWarnings("UnstableApiUsage")
public class InvokerClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext ctx) {
		TestWorldSave save;
		try (TestSingleplayerContext sp = ctx.worldBuilder().create()) {
			save = sp.getWorldSave();
			sp.getConnection().waitForChunksRender();
			ctx.waitTicks(20);

			coreScenario(ctx, sp.getServer(), "singleplayer");
		}

		// persistence: reopen the world
		try (TestSingleplayerContext sp = save.open()) {
			sp.getConnection().waitForChunksRender();
			ctx.waitTicks(10);
			sp.getServer().runOnServer(server -> {
				ServerPlayer p = player(server);
				HeroData d = HeroManager.get(p);
				check(d.abilityLevel(Orb.QUAS.abilityId()) == 1, "orb level persisted");
				InvokerState s = InvokerHero.state(p);
				check(s.slots().equals(List.of(InvokerSpells.COLD_SNAP.id(), InvokerSpells.SUN_STRIKE.id())), "slots persisted " + s.slots());
			});
			ctx.runOnClient(mc -> check(HeroManager.getSynced(mc.player) != null, "client data after rejoin"));
		}

		// multiplayer: same scenario against a real dedicated server
		try (TestDedicatedServerContext srv = ctx.worldBuilder().createServer();
				TestDedicatedServerConnection conn = srv.connect()) {
			conn.waitForChunksRender();
			ctx.waitTicks(20);
			coreScenario(ctx, srv, "dedicated");
		}
	}


	/** Orbs, Invoke rules, mana and cooldowns; works on the integrated and on a dedicated server. */
	private static void coreScenario(ClientGameTestContext ctx, TestServerContext host, String name) {
			// learn all three orbs (through the same server path the hero screen uses)
			host.runOnServer(server -> {
				ServerPlayer p = player(server);
				HeroManager.set(p, HeroManager.get(p).withProgress(1, 0, 3));
				for (Orb orb : Orb.values()) {
					check(com.invokerboss.core.Progression.learn(p, orb.abilityId()), "learn " + orb);
				}
			});
			ctx.waitTicks(5);

			// orb queue: Q Q W E -> [Q, W, E] (oldest Q evicted)
			press(ctx, HeroKey.ABILITY_1);
			press(ctx, HeroKey.ABILITY_1);
			press(ctx, HeroKey.ABILITY_2);
			press(ctx, HeroKey.ABILITY_3);
			host.runOnServer(server -> {
				InvokerState s = InvokerHero.state(player(server));
				check(s.orbs().equals(List.of(Orb.QUAS, Orb.WEX, Orb.EXORT)), "orb queue " + s.orbs());
			});
			// client got the synced orbs
			ctx.runOnClient(mc -> check(InvokerHero.state(mc.player).orbs().size() == 3, "client orb sync"));

			// Invoke -> Deafening Blast in slot 1
			press(ctx, HeroKey.ABILITY_4);
			host.runOnServer(server -> {
				ServerPlayer p = player(server);
				InvokerState s = InvokerHero.state(p);
				check(InvokerSpells.DEAFENING_BLAST.id().equals(s.slot(0)), "invoke slot1 " + s.slots());
				check(HeroManager.get(p).onCooldown(InvokerSpells.INVOKE.id(), p.level().getGameTime()), "invoke cooldown");
			});

			// cast slot 1: spends mana and starts the spell cooldown
			press(ctx, HeroKey.ABILITY_5);
			host.runOnServer(server -> {
				ServerPlayer p = player(server);
				HeroData d = HeroManager.get(p);
				long now = p.level().getGameTime();
				float mana = d.resource(ResourceTypes.MANA).current(now);
				check(mana < d.resource(ResourceTypes.MANA).max() - 200, "mana spent: " + mana);
				check(d.onCooldown(InvokerSpells.DEAFENING_BLAST.id(), now), "spell cooldown");
			});
			ctx.waitTicks(10);
			ctx.takeScreenshot("phase1-hud-" + name);

			// Invoke slot rules with cooldown cleared: QQQ -> [CS, DB]; EEE -> [SS, CS]; QQQ again -> swap [CS, SS]
			host.runOnServer(server -> {
				ServerPlayer p = player(server);
				HeroManager.set(p, HeroManager.get(p).clearCooldowns());
			});
			invoke(ctx, host, HeroKey.ABILITY_1);
			invoke(ctx, host, HeroKey.ABILITY_3);
			host.runOnServer(server -> {
				InvokerState s = InvokerHero.state(player(server));
				check(s.slots().equals(List.of(InvokerSpells.SUN_STRIKE.id(), InvokerSpells.COLD_SNAP.id())), "slots " + s.slots());
			});
			// swap: re-invoking a spell from slot 2 is free (no cooldown)
			for (int i = 0; i < 3; i++) press(ctx, HeroKey.ABILITY_1);
			press(ctx, HeroKey.ABILITY_4); // Invoke is on cooldown from EEE, so this must fail...
			host.runOnServer(server -> {
				ServerPlayer p = player(server);
				HeroManager.set(p, HeroManager.get(p).clearCooldowns());
			});
			press(ctx, HeroKey.ABILITY_4); // ...and succeed once ready
			host.runOnServer(server -> {
				ServerPlayer p = player(server);
				InvokerState s = InvokerHero.state(p);
				check(s.slots().equals(List.of(InvokerSpells.COLD_SNAP.id(), InvokerSpells.SUN_STRIKE.id())), "swap " + s.slots());
				check(!HeroManager.get(p).onCooldown(InvokerSpells.INVOKE.id(), p.level().getGameTime()), "swap is free");
			});
	}

	private static void invoke(ClientGameTestContext ctx, TestServerContext host, HeroKey orb) {
		for (int i = 0; i < 3; i++) press(ctx, orb);
		press(ctx, HeroKey.ABILITY_4);
		host.runOnServer(srv -> {
			ServerPlayer p = player(srv);
			HeroManager.set(p, HeroManager.get(p).clearCooldowns());
		});
	}

	private static void press(ClientGameTestContext ctx, HeroKey key) {
		ctx.getInput().pressKey(ModKeys.HERO_KEYS.get(key));
		ctx.waitTicks(3);
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	private static void check(boolean condition, String what) {
		if (!condition) throw new AssertionError("Check failed: " + what);
	}
}

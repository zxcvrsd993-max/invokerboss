package com.invokerboss.test;

import static com.invokerboss.test.TestUtil.check;
import static com.invokerboss.test.TestUtil.player;

import com.invokerboss.client.screen.HeroScreen;
import com.invokerboss.core.HeroManager;
import com.invokerboss.data.HeroData;
import com.invokerboss.hero.invoker.Orb;
import com.invokerboss.network.LearnAbilityPayload;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;

@SuppressWarnings("UnstableApiUsage")
public class ProgressionClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext ctx) {
		try (TestSingleplayerContext sp = ctx.worldBuilder().create()) {
			sp.getConnection().waitForChunksRender();
			ctx.waitTicks(10);

			// /invoker level set 5 -> 1 + 4 points
			sp.getServer().runCommand("invoker level set 5 @a");
			ctx.waitTicks(2);
			sp.getServer().runOnServer(s -> {
				HeroData d = HeroManager.get(player(s));
				check(d.level() == 5 && d.skillPoints() == 5, "level set: " + d);
			});

			// learn through the client packet (what the + buttons send), incl. an invalid one
			ctx.runOnClient(mc -> {
				ClientPlayNetworking.send(new LearnAbilityPayload(Orb.QUAS.abilityId()));
				ClientPlayNetworking.send(new LearnAbilityPayload(Orb.QUAS.abilityId()));
				ClientPlayNetworking.send(new LearnAbilityPayload(Orb.EXORT.abilityId()));
				ClientPlayNetworking.send(new LearnAbilityPayload(com.invokerboss.hero.invoker.InvokerSpells.SUN_STRIKE.id())); // not learnable
			});
			ctx.waitTicks(5);
			sp.getServer().runOnServer(s -> {
				HeroData d = HeroManager.get(player(s));
				check(d.abilityLevel(Orb.QUAS.abilityId()) == 2 && d.abilityLevel(Orb.EXORT.abilityId()) == 1, "learn " + d.abilityLevels());
				check(d.skillPoints() == 2, "points after learn " + d.skillPoints());
			});

			// /invoker points add 10 then try to overflow Quas past 7
			sp.getServer().runCommand("invoker points add 10 @a");
			ctx.waitTicks(2);
			ctx.runOnClient(mc -> { for (int i = 0; i < 9; i++) ClientPlayNetworking.send(new LearnAbilityPayload(Orb.QUAS.abilityId())); });
			ctx.waitTicks(5);
			sp.getServer().runOnServer(s -> {
				HeroData d = HeroManager.get(player(s));
				check(d.abilityLevel(Orb.QUAS.abilityId()) == 7, "quas capped at 7: " + d.abilityLevels());
				check(d.skillPoints() == 12 - 5, "points after cap " + d.skillPoints());
			});

			// XP from a kill
			sp.getServer().runOnServer(s -> {
				ServerPlayer p = player(s);
				int before = HeroManager.get(p).xp() + HeroManager.get(p).level() * 100000;
				Zombie z = EntityTypes.ZOMBIE.create(p.level(), EntitySpawnReason.COMMAND);
				z.setPos(p.getX() + 2, p.getY(), p.getZ());
				p.level().addFreshEntity(z);
				z.hurtServer(p.level(), p.damageSources().playerAttack(p), 1000f);
				int after = HeroManager.get(p).xp() + HeroManager.get(p).level() * 100000;
				check(after > before, "kill xp " + before + " -> " + after);
			});

			// level-up via xp: 10000 xp from level 5 should reach max level 21
			sp.getServer().runCommand("invoker xp add 100000 @a");
			ctx.waitTicks(2);
			sp.getServer().runOnServer(s -> {
				HeroData d = HeroManager.get(player(s));
				check(d.level() == 21, "max level " + d.level());
			});

			// hero screen renders with data
			ctx.setScreen(HeroScreen::new);
			ctx.waitTicks(5);
			ctx.takeScreenshot("phase2-hero-screen");
			ctx.setScreen(() -> null);

			// reset
			sp.getServer().runCommand("invoker reset @a");
			ctx.waitTicks(2);
			sp.getServer().runOnServer(s -> {
				HeroData d = HeroManager.get(player(s));
				check(d.level() == 1 && d.abilityLevels().isEmpty() && d.skillPoints() == 1, "reset " + d);
			});

			// hero switch keeps the level and refunds every point
			sp.getServer().runCommand("invoker level set 7 @a");
			sp.getServer().runCommand("invoker points add 0 @a");
			ctx.runOnClient(mc -> ClientPlayNetworking.send(new LearnAbilityPayload(Orb.WEX.abilityId())));
			ctx.waitTicks(3);
			sp.getServer().runCommand("invoker hero invokerboss:invoker @a");
			ctx.waitTicks(2);
			sp.getServer().runOnServer(s -> {
				HeroData d = HeroManager.get(player(s));
				check(d.level() == 7 && d.abilityLevels().isEmpty() && d.skillPoints() == 7, "hero switch " + d);
			});
		}
	}
}

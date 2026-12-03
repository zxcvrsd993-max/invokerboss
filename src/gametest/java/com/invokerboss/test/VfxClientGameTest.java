package com.invokerboss.test;

import static com.invokerboss.test.TestUtil.check;
import static com.invokerboss.test.TestUtil.player;

import com.invokerboss.api.ability.Ability;
import com.invokerboss.api.resource.ResourceTypes;
import com.invokerboss.core.HeroManager;
import com.invokerboss.hero.invoker.InvokerHero;
import com.invokerboss.hero.invoker.InvokerSpells;
import com.invokerboss.hero.invoker.InvokerState;
import com.invokerboss.hero.invoker.Orb;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;

/** Renders every spell visual, the orbs and the HUD, and saves screenshots (build/run/clientGameTest/screenshots). */
@SuppressWarnings("UnstableApiUsage")
public class VfxClientGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext ctx) {
		try (TestSingleplayerContext sp = ctx.worldBuilder().create()) {
			TestServerContext host = sp.getServer();
			sp.getConnection().waitForChunksRender();
			host.runCommand("time set 13000");
			host.runCommand("gamemode survival @a");
			host.runCommand("invoker level set 21 @a");
			host.runOnServer(s -> {
				ServerPlayer p = player(s);
				HeroManager.update(p, d -> d.withAbilityLevel(Orb.QUAS.abilityId(), 7).withAbilityLevel(Orb.WEX.abilityId(), 7)
						.withAbilityLevel(Orb.EXORT.abilityId(), 7));
				HeroManager.refresh(p);
				InvokerHero.setState(p, new InvokerState(List.of(Orb.QUAS, Orb.WEX, Orb.EXORT),
						List.of(InvokerSpells.SUN_STRIKE.id(), InvokerSpells.COLD_SNAP.id())));
			});
			ctx.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			host.runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 10");
			ctx.waitTicks(20);
			ctx.takeScreenshot("vfx-orbs");
			ctx.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));

			shot(ctx, host, InvokerSpells.SUN_STRIKE, 15, 20, "vfx-sun-strike-warning", 6);
			ctx.waitTicks(16);
			ctx.takeScreenshot("vfx-sun-strike-beam");
			ctx.waitTicks(20);
			shot(ctx, host, InvokerSpells.EMP, 15, 40, "vfx-emp", 6);
			ctx.waitTicks(25);
			ctx.takeScreenshot("vfx-emp-burst");
			ctx.waitTicks(20);
			shot(ctx, host, InvokerSpells.CHAOS_METEOR, 15, 14, "vfx-meteor-fall", 6);
			ctx.waitTicks(20);
			ctx.takeScreenshot("vfx-meteor-roll");
			ctx.waitTicks(40);
			shot(ctx, host, InvokerSpells.TORNADO, 0, 8, "vfx-tornado", 8);
			ctx.waitTicks(40);
			shot(ctx, host, InvokerSpells.DEAFENING_BLAST, 0, 6, "vfx-deafening-blast", 8);
			ctx.waitTicks(20);
			shot(ctx, host, InvokerSpells.COLD_SNAP, 0, 4, "vfx-cold-snap", 5);
			shot(ctx, host, InvokerSpells.FORGE_SPIRIT, 0, 30, "vfx-forge-spirit", 4);
			host.runCommand("kill @e[type=!player]");
			shot(ctx, host, InvokerSpells.ICE_WALL, 10, 12, "vfx-ice-wall", 6);
			ctx.takeScreenshot("vfx-hud-cooldowns");
			host.runCommand("kill @e[type=!player]");
			ctx.waitTicks(5);
		}
	}

	/** Spawns a dummy ahead, casts the spell, waits and takes a screenshot. */
	private static void shot(ClientGameTestContext ctx, TestServerContext host, Ability spell, float pitch, int wait, String name, double dist) {
		host.runCommand("kill @e[type=zombie]");
		host.runCommand("tp @a 0.5 -60 0.5 -90 " + pitch);
		host.runOnServer(s -> {
			ServerPlayer p = player(s);
			Zombie z = EntityTypes.ZOMBIE.create(p.level(), EntitySpawnReason.COMMAND);
			z.setNoAi(true);
			z.getAttribute(Attributes.MAX_HEALTH).setBaseValue(500);
			z.setHealth(500);
			z.setPos(p.getX() + dist, p.getY(), p.getZ());
			p.level().addFreshEntity(z);
		});
		ctx.waitTicks(3);
		host.runOnServer(s -> {
			ServerPlayer p = player(s);
			long now = p.level().getGameTime();
			HeroManager.update(p, d -> d.withResource(ResourceTypes.MANA, d.resource(ResourceTypes.MANA).full(now)));
			check(HeroManager.tryCast(p, spell), "cast " + spell.id());
		});
		// watch from the side
		host.runCommand("execute as @a at @s run tp @s ~" + (dist / 2) + " ~ ~9 facing ~" + dist + " ~1.5 ~");
		ctx.waitTicks(wait);
		ctx.takeScreenshot(name);
	}
}

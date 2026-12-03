package com.invokerboss.test;

import static com.invokerboss.test.TestUtil.check;
import static com.invokerboss.test.TestUtil.player;

import com.invokerboss.api.ability.Ability;
import com.invokerboss.api.resource.ResourceTypes;
import com.invokerboss.block.TempBlocks;
import com.invokerboss.core.HeroManager;
import com.invokerboss.entity.ForgeSpiritEntity;
import com.invokerboss.hero.invoker.InvokerSpells;
import com.invokerboss.hero.invoker.Orb;
import com.invokerboss.registry.ModBlocks;
import com.invokerboss.registry.ModEffects;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.Blocks;
import com.invokerboss.block.TempBlockSet;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.phys.AABB;

/** Casts every spell against dummies and checks its effect; checks temporary blocks are always restored. */
@SuppressWarnings("UnstableApiUsage")
public class SpellsClientGameTest implements FabricClientGameTest {
	private static final float HP = 500f;
	private static Zombie dummy;
	private static BlockPos tempPos;

	@Override
	public void runTest(ClientGameTestContext ctx) {
		TestWorldSave save;
		try (TestSingleplayerContext sp = ctx.worldBuilder().create()) {
			save = sp.getWorldSave();
			sp.getConnection().waitForChunksRender();
			ctx.waitTicks(20);
			spells(ctx, sp.getServer());
			chunkUnloadRestores(ctx, sp.getServer());

			// a temp block left at shutdown must be restored
			sp.getServer().runOnServer(s -> {
				ServerPlayer p = player(s);
				tempPos = p.blockPosition().offset(3, 0, 3);
				check(TempBlocks.place(p.level(), tempPos, ModBlocks.ICE_WALL.defaultBlockState(), p.level().getGameTime() + 100000), "place temp");
			});
			ctx.waitTicks(2);
		}
		try (TestSingleplayerContext sp = save.open()) {
			sp.getConnection().waitForChunksRender();
			ctx.waitTicks(5);
			sp.getServer().runOnServer(s -> check(player(s).level().getBlockState(tempPos).isAir(), "temp block restored after shutdown"));
		}

		try (TestDedicatedServerContext srv = ctx.worldBuilder().createServer();
				TestDedicatedServerConnection conn = srv.connect()) {
			conn.waitForChunksRender();
			ctx.waitTicks(20);
			spells(ctx, srv);
		}
	}

	private static void spells(ClientGameTestContext ctx, TestServerContext host) {
		host.runCommand("invoker level set 21 @a");
		host.runCommand("gamemode survival @a");
		host.runOnServer(s -> {
			ServerPlayer p = player(s);
			HeroManager.update(p, d -> d.withAbilityLevel(Orb.QUAS.abilityId(), 7).withAbilityLevel(Orb.WEX.abilityId(), 7)
					.withAbilityLevel(Orb.EXORT.abilityId(), 7));
			HeroManager.refresh(p);
		});
		ctx.waitTicks(2);

		// Cold Snap: freeze + bonus damage
		cast(ctx, host, 4, 0, InvokerSpells.COLD_SNAP, 5, z -> {
			check(z.hasEffect(ModEffects.COLD_SNAP) && z.hasEffect(ModEffects.STUN), "cold snap effects");
			check(z.getHealth() < HP, "cold snap damage");
		});
		// Sun Strike: delayed damage at the ground point
		cast(ctx, host, 6, 15, InvokerSpells.SUN_STRIKE, 50, z -> check(z.getHealth() <= HP - 15, "sun strike damage " + z.getHealth()));
		// Chaos Meteor: falls, rolls, burns
		cast(ctx, host, 6, 15, InvokerSpells.CHAOS_METEOR, 50, z -> check(z.getHealth() < HP, "chaos meteor damage " + z.getHealth()));
		// E.M.P.
		cast(ctx, host, 6, 15, InvokerSpells.EMP, 75, z -> check(z.getHealth() < HP, "emp damage " + z.getHealth()));
		// Tornado: lift, then landing damage
		cast(ctx, host, 4, 0, InvokerSpells.TORNADO, 10, z -> check(z.hasEffect(ModEffects.CYCLONE), "tornado lift"));
		ctx.waitTicks(60);
		host.runOnServer(s -> check(dummy.getHealth() < HP && !dummy.hasEffect(ModEffects.CYCLONE), "tornado landing " + dummy.getHealth()));
		// Deafening Blast: damage + disarm
		cast(ctx, host, 4, 0, InvokerSpells.DEAFENING_BLAST, 15, z -> {
			check(z.hasEffect(ModEffects.DISARM), "blast disarm");
			check(z.getHealth() < HP, "blast damage");
		});
		// Ice Wall: blocks appear, slow, then all blocks restored
		cast(ctx, host, 4, 0, InvokerSpells.ICE_WALL, 30, z -> {
			check(countIce((ServerLevel) z.level(), z.blockPosition()) > 0, "ice wall blocks");
			check(z.hasEffect(ModEffects.SLOW), "ice wall slow");
		});
		ctx.waitTicks(200);
		host.runOnServer(s -> check(countIce(player(s).level(), player(s).blockPosition()) == 0, "ice wall restored"));
		// Ghost Walk, broken by the next cast
		cast(ctx, host, 4, 0, InvokerSpells.GHOST_WALK, 3, z -> {
			ServerPlayer p = player(z.level().getServer());
			check(p.hasEffect(ModEffects.GHOST_WALK) && p.hasEffect(MobEffects.INVISIBILITY), "ghost walk on");
		});
		cast(ctx, host, 4, 0, InvokerSpells.ALACRITY, 3, z -> {
			ServerPlayer p = player(z.level().getServer());
			check(!p.hasEffect(ModEffects.GHOST_WALK), "ghost walk broken by cast");
			check(p.hasEffect(ModEffects.ALACRITY) && p.hasEffect(ModEffects.EMPOWER), "alacrity on self");
		});
		// Forge Spirit: 2 spirits at Quas/Exort 7, recast replaces them, spirits attack the caster's target
		cast(ctx, host, 6, 0, InvokerSpells.FORGE_SPIRIT, 3, z -> check(spirits((ServerLevel) z.level()) == 2, "two spirits " + spirits((ServerLevel) z.level())));
		host.runOnServer(s -> {
			ServerPlayer p = player(s);
			dummy.hurtServer(p.level(), p.damageSources().playerAttack(p), 1f);
			prep(p);
			check(HeroManager.tryCast(p, InvokerSpells.FORGE_SPIRIT), "recast spirits");
			check(spirits(p.level()) == 2, "recast replaced spirits " + spirits(p.level()));
			p.setLastHurtMob(dummy);
		});
		ctx.waitTicks(100);
		host.runOnServer(s -> check(dummy.getHealth() < HP - 1, "spirits attacked " + dummy.getHealth()));
		host.runCommand("kill @e[type=!player]");
		ctx.waitTicks(2);
	}

	/**
	 * The test runner gives ticks no spare time, so vanilla never drains its unload queue here; fire the Fabric chunk
	 * events directly on a loaded chunk instead (the handlers only touch the LevelChunk, like the real unload/load).
	 */
	private static void chunkUnloadRestores(ClientGameTestContext ctx, TestServerContext host) {
		host.runOnServer(s -> {
			ServerPlayer p = player(s);
			ServerLevel level = p.level();
			BlockPos pos = p.blockPosition().offset(2, 0, -2);
			check(TempBlocks.place(level, pos, ModBlocks.ICE_WALL.defaultBlockState(), level.getGameTime() + 100000), "place temp");
			LevelChunk chunk = level.getChunkAt(pos);
			ServerChunkEvents.CHUNK_UNLOAD.invoker().onChunkUnload(level, chunk);
			check(chunk.getBlockState(pos).isAir(), "restored on unload: " + chunk.getBlockState(pos));
			check(!chunk.hasAttached(TempBlocks.CHUNK_DATA), "unload clears chunk data");

			// crash leftover: a temp block saved together with its record
			chunk.setBlockState(pos, ModBlocks.ICE_WALL.defaultBlockState(), 0);
			chunk.setAttached(TempBlocks.CHUNK_DATA, TempBlockSet.EMPTY.with(pos, new TempBlockSet.Entry(Blocks.AIR.defaultBlockState(), 1)));
			ServerChunkEvents.CHUNK_LOAD.invoker().onChunkLoad(level, chunk, false);
			check(chunk.getBlockState(pos).isAir(), "restored on load: " + chunk.getBlockState(pos));
			check(!chunk.hasAttached(TempBlocks.CHUNK_DATA), "load clears chunk data");
			level.sendBlockUpdated(pos, Blocks.AIR.defaultBlockState(), Blocks.AIR.defaultBlockState(), 3);
		});
		ctx.waitTicks(2);
	}

	/** Spawns a dummy at +dx blocks east, faces east with the given pitch, casts, waits and checks. */
	private static void cast(ClientGameTestContext ctx, TestServerContext host, double dx, float pitch, Ability spell, int wait, Consumer<Zombie> check) {
		host.runCommand("kill @e[type=zombie]");
		host.runOnServer(s -> {
			ServerPlayer p = player(s);
			p.removeAllEffects();
			Zombie z = EntityTypes.ZOMBIE.create(p.level(), EntitySpawnReason.COMMAND);
			z.setNoAi(true);
			z.setPersistenceRequired();
			z.getAttribute(Attributes.MAX_HEALTH).setBaseValue(HP);
			z.setHealth(HP);
			z.setPos(Math.floor(p.getX()) + 0.5 + dx, p.getY(), Math.floor(p.getZ()) + 0.5);
			p.level().addFreshEntity(z);
			dummy = z;
		});
		host.runCommand("execute as @a at @s align xz run tp @s ~0.5 ~ ~0.5 -90 " + pitch);
		ctx.waitTicks(3);
		host.runOnServer(s -> {
			ServerPlayer p = player(s);
			prep(p);
			check(HeroManager.tryCast(p, spell), "cast " + spell.id());
		});
		ctx.waitTicks(wait);
		host.runOnServer(s -> check.accept(dummy));
	}

	private static void prep(ServerPlayer p) {
		long now = p.level().getGameTime();
		HeroManager.update(p, d -> d.clearCooldowns().withResource(ResourceTypes.MANA, d.resource(ResourceTypes.MANA).full(now)));
	}

	private static int countIce(ServerLevel level, BlockPos around) {
		int n = 0;
		for (BlockPos pos : BlockPos.betweenClosed(around.offset(-12, -3, -12), around.offset(12, 4, 12))) {
			if (level.getBlockState(pos).is(ModBlocks.ICE_WALL)) n++;
		}
		return n;
	}

	private static int spirits(ServerLevel level) {
		return level.getEntitiesOfClass(ForgeSpiritEntity.class, new AABB(BlockPos.ZERO).inflate(30000000)).size();
	}
}

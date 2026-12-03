package com.invokerboss.block;

import com.invokerboss.InvokerMod;
import com.invokerboss.util.Ids;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Temporary world edits that are always undone (Ice Wall). The original block states are stored on the
 * chunk itself (persistent chunk attachment), so restoration survives anything:
 * <ul>
 *   <li>expiry — restored by the server tick;</li>
 *   <li>chunk unload — restored inside the chunk right before it is saved;</li>
 *   <li>server stop — everything restored in {@code SERVER_STOPPING};</li>
 *   <li>crash — leftovers restored as soon as the chunk loads again.</li>
 * </ul>
 * Temporary blocks also self-check with scheduled ticks and vanish if their record is gone.
 */
public final class TempBlocks {
	public static final AttachmentType<TempBlockSet> CHUNK_DATA = AttachmentRegistry.<TempBlockSet>builder()
			.persistent(TempBlockSet.CODEC)
			.buildAndRegister(Ids.of("temp_blocks"));

	/** Chunks with pending entries, per level (in memory only; rebuilt on chunk load). */
	private static final Map<ServerLevel, Set<Long>> ACTIVE = new HashMap<>();

	private TempBlocks() {}

	public static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(TempBlocks::tick);
		ServerChunkEvents.CHUNK_UNLOAD.register(TempBlocks::onUnload);
		ServerChunkEvents.CHUNK_LOAD.register((level, chunk, generated) -> onLoad(level, chunk));
		ServerLifecycleEvents.SERVER_STOPPING.register(TempBlocks::restoreAll);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> ACTIVE.clear());
	}

	/** Replaces an air block with {@code state} until {@code expire} (level game time). Returns false if not placed. */
	public static boolean place(ServerLevel level, BlockPos pos, BlockState state, long expire) {
		if (!level.isLoaded(pos) || !level.isInWorldBounds(pos)) return false;
		BlockState current = level.getBlockState(pos);
		if (!current.isAir()) return false;
		LevelChunk chunk = level.getChunkAt(pos);
		TempBlockSet set = chunk.getAttachedOrElse(CHUNK_DATA, TempBlockSet.EMPTY);
		chunk.setAttached(CHUNK_DATA, set.with(pos, new TempBlockSet.Entry(current, expire)));
		level.setBlock(pos, state, Block.UPDATE_ALL);
		ACTIVE.computeIfAbsent(level, l -> new HashSet<>()).add(chunk.getPos().pack());
		return true;
	}

	public static boolean isTracked(ServerLevel level, BlockPos pos) {
		if (!level.isLoaded(pos)) return true;
		TempBlockSet set = level.getChunkAt(pos).getAttached(CHUNK_DATA);
		return set != null && set.entries().containsKey(pos);
	}

	/** Restores the given positions now (e.g. when an Ice Wall ends early). */
	public static void restore(ServerLevel level, List<BlockPos> positions) {
		Map<Long, List<BlockPos>> byChunk = new HashMap<>();
		for (BlockPos p : positions) byChunk.computeIfAbsent(ChunkPos.pack(p), k -> new ArrayList<>()).add(p);
		byChunk.forEach((key, list) -> {
			BlockPos first = list.getFirst();
			if (!level.isLoaded(first)) return; // will be handled on load / was handled on unload
			LevelChunk chunk = level.getChunkAt(first);
			TempBlockSet set = chunk.getAttached(CHUNK_DATA);
			if (set == null) return;
			List<BlockPos> done = new ArrayList<>();
			for (BlockPos p : list) {
				TempBlockSet.Entry e = set.entries().get(p);
				if (e == null) continue;
				restoreBlock(level, p, e.original());
				done.add(p);
			}
			store(chunk, set.without(done));
		});
	}

	private static void tick(ServerLevel level) {
		if (level.getGameTime() % 5 != 0) return;
		Set<Long> chunks = ACTIVE.get(level);
		if (chunks == null || chunks.isEmpty()) return;
		long now = level.getGameTime();
		for (Long key : List.copyOf(chunks)) {
			ChunkPos cp = ChunkPos.unpack(key);
			if (!level.hasChunk(cp.x(), cp.z())) {
				chunks.remove(key);
				continue;
			}
			LevelChunk chunk = level.getChunk(cp.x(), cp.z());
			TempBlockSet set = chunk.getAttached(CHUNK_DATA);
			if (set == null || set.isEmpty()) {
				chunks.remove(key);
				continue;
			}
			List<BlockPos> expired = new ArrayList<>();
			set.entries().forEach((pos, e) -> {
				if (e.expire() <= now) {
					restoreBlock(level, pos, e.original());
					expired.add(pos);
				}
			});
			if (!expired.isEmpty()) {
				TempBlockSet left = set.without(expired);
				store(chunk, left);
				if (left.isEmpty()) chunks.remove(key);
			}
		}
	}

	private static void restoreBlock(ServerLevel level, BlockPos pos, BlockState original) {
		if (level.getBlockState(pos).getBlock() instanceof TemporaryBlock) {
			level.setBlock(pos, original, Block.UPDATE_ALL);
		}
	}

	/** Chunk is about to be saved and dropped: write the originals straight into it. */
	private static void onUnload(ServerLevel level, LevelChunk chunk) {
		TempBlockSet set = chunk.getAttached(CHUNK_DATA);
		Set<Long> active = ACTIVE.get(level);
		if (active != null) active.remove(chunk.getPos().pack());
		if (set == null || set.isEmpty()) return;
		InvokerMod.LOG.debug("Restoring {} temporary blocks in unloading chunk {}", set.entries().size(), chunk.getPos());
		set.entries().forEach((pos, e) -> {
			if (chunk.getBlockState(pos).getBlock() instanceof TemporaryBlock) {
				chunk.setBlockState(pos, e.original(), 0);
			}
		});
		chunk.removeAttached(CHUNK_DATA);
		chunk.markUnsaved();
	}

	/** Leftovers after a crash: restore immediately (the effect that owned them no longer exists). */
	private static void onLoad(ServerLevel level, LevelChunk chunk) {
		TempBlockSet set = chunk.getAttached(CHUNK_DATA);
		if (set == null || set.isEmpty()) return;
		InvokerMod.LOG.info("Restoring {} leftover temporary blocks in chunk {}", set.entries().size(), chunk.getPos());
		set.entries().forEach((pos, e) -> {
			if (chunk.getBlockState(pos).getBlock() instanceof TemporaryBlock) {
				chunk.setBlockState(pos, e.original(), 0);
			}
		});
		chunk.removeAttached(CHUNK_DATA);
		chunk.markUnsaved();
	}

	private static void restoreAll(MinecraftServer server) {
		int count = 0;
		for (ServerLevel level : server.getAllLevels()) {
			Set<Long> chunks = ACTIVE.remove(level);
			if (chunks == null) continue;
			for (Long key : chunks) {
				ChunkPos cp = ChunkPos.unpack(key);
				if (!level.hasChunk(cp.x(), cp.z())) continue;
				LevelChunk chunk = level.getChunk(cp.x(), cp.z());
				TempBlockSet set = chunk.getAttached(CHUNK_DATA);
				if (set == null) continue;
				for (var e : set.entries().entrySet()) {
					restoreBlock(level, e.getKey(), e.getValue().original());
					count++;
				}
				chunk.removeAttached(CHUNK_DATA);
			}
		}
		if (count > 0) InvokerMod.LOG.info("Restored {} temporary blocks on shutdown", count);
	}

	private static void store(LevelChunk chunk, TempBlockSet set) {
		if (set.isEmpty()) chunk.removeAttached(CHUNK_DATA); else chunk.setAttached(CHUNK_DATA, set);
	}
}

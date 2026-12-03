package com.invokerboss.registry;

import com.invokerboss.block.TemporaryBlock;
import com.invokerboss.util.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
	/** Translucent Ice Wall block. Unbreakable, no item, no drops; always restored by TempBlocks. */
	public static final Block ICE_WALL = Blocks.register(ResourceKey.create(Registries.BLOCK, Ids.of("ice_wall")),
			TemporaryBlock::new,
			BlockBehaviour.Properties.of()
					.mapColor(MapColor.ICE)
					.strength(-1.0F, 3600000.0F)
					.noLootTable()
					.noOcclusion()
					.friction(0.98F)
					.sound(SoundType.GLASS)
					.lightLevel(s -> 7)
					.pushReaction(PushReaction.IMMOVEABLE)
					.isRedstoneConductor((s, l, p) -> false)
					.isSuffocating((s, l, p) -> false)
					.isViewBlocking((s, l, p, box) -> false));

	private ModBlocks() {}

	public static void init() {}
}

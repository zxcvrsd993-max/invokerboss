package com.invokerboss.client.render.spell;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

/** Base for procedural spell visuals: never frustum-culled by its tiny hitbox, always full-bright. */
public abstract class FxEntityRenderer<T extends Entity, S extends EntityRenderState> extends EntityRenderer<T, S> {
	protected FxEntityRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected boolean affectedByCulling(T entity) {
		return false;
	}

	@Override
	protected int getBlockLightLevel(T entity, BlockPos pos) {
		return 15;
	}
}

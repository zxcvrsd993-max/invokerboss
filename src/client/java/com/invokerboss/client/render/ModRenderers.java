package com.invokerboss.client.render;

import com.invokerboss.registry.ModEntities;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.NoopRenderer;

/** Entity renderer registration. */
public final class ModRenderers {
	private ModRenderers() {}

	public static void init() {
		EntityRendererRegistry.register(ModEntities.SUN_STRIKE, NoopRenderer::new);
		EntityRendererRegistry.register(ModEntities.EMP, NoopRenderer::new);
		EntityRendererRegistry.register(ModEntities.TORNADO, NoopRenderer::new);
		EntityRendererRegistry.register(ModEntities.CHAOS_METEOR, NoopRenderer::new);
		EntityRendererRegistry.register(ModEntities.DEAFENING_BLAST, NoopRenderer::new);
		EntityRendererRegistry.register(ModEntities.ICE_WALL, NoopRenderer::new);
		EntityRendererRegistry.register(ModEntities.FORGE_SPIRIT, NoopRenderer::new);
		EntityRendererRegistry.register(ModEntities.SPIRIT_BOLT, NoopRenderer::new);
	}
}

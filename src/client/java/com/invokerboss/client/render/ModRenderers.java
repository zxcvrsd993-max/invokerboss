package com.invokerboss.client.render;

import com.invokerboss.client.render.spell.ChaosMeteorRenderer;
import com.invokerboss.client.render.spell.DeafeningBlastRenderer;
import com.invokerboss.client.render.spell.EmpRenderer;
import com.invokerboss.client.render.spell.IceWallRenderer;
import com.invokerboss.client.render.spell.SpiritBoltRenderer;
import com.invokerboss.client.render.spell.SunStrikeRenderer;
import com.invokerboss.client.render.spell.TornadoRenderer;
import com.invokerboss.client.render.spirit.ForgeSpiritModel;
import com.invokerboss.client.render.spirit.ForgeSpiritRenderer;
import com.invokerboss.registry.ModEntities;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

/** Entity renderer and model layer registration. */
public final class ModRenderers {
	private ModRenderers() {}

	public static void init() {
		ModelLayerRegistry.registerModelLayer(ForgeSpiritModel.LAYER, ForgeSpiritModel::createLayer);
		EntityRendererRegistry.register(ModEntities.SUN_STRIKE, SunStrikeRenderer::new);
		EntityRendererRegistry.register(ModEntities.EMP, EmpRenderer::new);
		EntityRendererRegistry.register(ModEntities.TORNADO, TornadoRenderer::new);
		EntityRendererRegistry.register(ModEntities.CHAOS_METEOR, ChaosMeteorRenderer::new);
		EntityRendererRegistry.register(ModEntities.DEAFENING_BLAST, DeafeningBlastRenderer::new);
		EntityRendererRegistry.register(ModEntities.ICE_WALL, IceWallRenderer::new);
		EntityRendererRegistry.register(ModEntities.FORGE_SPIRIT, ForgeSpiritRenderer::new);
		EntityRendererRegistry.register(ModEntities.SPIRIT_BOLT, SpiritBoltRenderer::new);
		OrbRenderer.init();
	}
}

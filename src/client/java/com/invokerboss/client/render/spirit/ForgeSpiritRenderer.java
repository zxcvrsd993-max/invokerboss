package com.invokerboss.client.render.spirit;

import com.invokerboss.entity.ForgeSpiritEntity;
import com.invokerboss.util.Ids;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/** Forge Spirit: rock body texture plus an emissive layer for the lava cracks and eyes. */
public class ForgeSpiritRenderer extends MobRenderer<ForgeSpiritEntity, LivingEntityRenderState, ForgeSpiritModel> {
	private static final Identifier TEXTURE = Ids.of("textures/entity/forge_spirit.png");
	private static final RenderType GLOW = RenderTypes.eyes(Ids.of("textures/entity/forge_spirit_glow.png"));

	public ForgeSpiritRenderer(EntityRendererProvider.Context context) {
		super(context, new ForgeSpiritModel(context.bakeLayer(ForgeSpiritModel.LAYER)), 0.45f);
		addLayer(new EyesLayer<>(this) {
			@Override
			public RenderType renderType() {
				return GLOW;
			}
		});
	}

	@Override
	protected int getBlockLightLevel(ForgeSpiritEntity entity, BlockPos pos) {
		return 15;
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return TEXTURE;
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}
}

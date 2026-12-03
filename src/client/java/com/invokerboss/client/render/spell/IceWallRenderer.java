package com.invokerboss.client.render.spell;

import static com.invokerboss.client.render.fx.FxDraw.argb;

import com.invokerboss.client.render.fx.FxDraw;
import com.invokerboss.entity.IceWallEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;

/** The wall itself is translucent ice blocks; this adds a cold glow pulse at its centre while it lasts. */
public class IceWallRenderer extends FxEntityRenderer<IceWallEntity, EntityRenderState> {
	public IceWallRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public EntityRenderState createRenderState() {
		return new EntityRenderState();
	}

	@Override
	public void submit(EntityRenderState s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
		float pulse = 0.5f + 0.5f * Mth.sin(s.ageInTicks * 0.25f);
		float grow = Mth.clamp(s.ageInTicks / 6f, 0, 1);
		out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.GLOW), (p, b) ->
				FxDraw.ring(b, p, 0, 3.5f * grow, 0.04f, argb(0xBFF0FF, 0.35f + 0.2f * pulse), argb(0x7FD8FF, 0), 24, 0));
		super.submit(s, pose, out, camera);
	}
}

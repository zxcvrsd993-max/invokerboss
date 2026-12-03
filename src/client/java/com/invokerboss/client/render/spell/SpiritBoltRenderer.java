package com.invokerboss.client.render.spell;

import static com.invokerboss.client.render.fx.FxDraw.argb;

import com.invokerboss.client.render.fx.FxDraw;
import com.invokerboss.entity.SpiritBoltEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

/** Forge Spirit fire bolt: a bright core with a glowing halo. */
public class SpiritBoltRenderer extends FxEntityRenderer<SpiritBoltEntity, EntityRenderState> {
	public SpiritBoltRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public EntityRenderState createRenderState() {
		return new EntityRenderState();
	}

	@Override
	public void submit(EntityRenderState s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
		pose.pushPose();
		pose.translate(0, 0.15f, 0);
		pose.rotate(camera.orientation);
		out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.GLOW), (p, b) -> {
			FxDraw.quad(b, p, 0.55f, argb(0xFF7A2B, 0.9f));
			FxDraw.quad(b, p, 0.25f, argb(0xFFF0C0, 1f));
		});
		pose.popPose();
		super.submit(s, pose, out, camera);
	}
}

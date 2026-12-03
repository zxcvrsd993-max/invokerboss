package com.invokerboss.client.render.spell;

import static com.invokerboss.client.render.fx.FxDraw.argb;

import com.invokerboss.client.render.fx.FxDraw;
import com.invokerboss.entity.DeafeningBlastEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;

/** A widening half-ring of sound travelling forward, with fainter echoes behind it. */
public class DeafeningBlastRenderer extends FxEntityRenderer<DeafeningBlastEntity, DeafeningBlastRenderer.State> {
	private static final int CORE = 0xFFFFFF;
	private static final int EDGE = 0xB9D9FF;
	private static final float ARC = 80 * Mth.DEG_TO_RAD;

	public static class State extends EntityRenderState {
		float width;
		float yaw;
	}

	public DeafeningBlastRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(DeafeningBlastEntity entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.width = entity.width();
		state.yaw = entity.getYRot();
	}

	@Override
	public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
		float age = s.ageInTicks;
		float w = s.width;
		float fadeIn = Mth.clamp(age / 3f, 0, 1);
		pose.pushPose();
		// local +X = forward: the tube angles -ARC..ARC are centred on +X
		pose.rotate(Axis.YP.rotationDegrees(-s.yaw - 90));
		out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.SWIRL), (p, b) -> {
			for (int echo = 0; echo < 3; echo++) {
				float back = echo * 0.7f;
				float r = Math.max(0.3f, w - echo * 0.25f);
				float a = (0.75f - echo * 0.25f) * fadeIn;
				float h = 0.6f + 0.35f * w;
				// lower half and upper half so the band is brightest in the middle
				FxDraw.tube(b, p, -back, 0, r, -h, argb(EDGE, 0), -back, 0, r, 0, argb(CORE, a), 24, -ARC, ARC, age * 0.15f, 1, 0, 0.5f);
				FxDraw.tube(b, p, -back, 0, r, 0, argb(CORE, a), -back, 0, r, h, argb(EDGE, 0), 24, -ARC, ARC, age * 0.15f, 1, 0.5f, 1);
			}
		});
		pose.popPose();
		super.submit(s, pose, out, camera);
	}
}

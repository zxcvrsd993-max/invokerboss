package com.invokerboss.client.render.spell;

import static com.invokerboss.client.render.fx.FxDraw.argb;

import com.invokerboss.client.render.fx.FxDraw;
import com.invokerboss.entity.EmpEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;

/** A crackling sphere that grows while charging and bursts into an expanding shell. */
public class EmpRenderer extends FxEntityRenderer<EmpEntity, EmpRenderer.State> {
	private static final int VIOLET = 0xC77DFF;
	private static final int PALE = 0xF0DDFF;

	public static class State extends EntityRenderState {
		float delay;
		float radius;
	}

	public EmpRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(EmpEntity entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.delay = Math.max(1, entity.delay());
		state.radius = entity.radius();
	}

	@Override
	public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
		float age = s.ageInTicks, r = s.radius;
		pose.pushPose();
		if (age < s.delay) {
			float t = age / s.delay;
			float size = r * (0.12f + 0.55f * (float) Math.pow(t, 0.7));
			float flicker = 0.75f + 0.25f * Mth.sin(age * 1.7f) * Mth.sin(age * 0.9f);
			pose.rotate(Axis.YP.rotationDegrees(age * 9));
			out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.SWIRL), (p, b) -> {
				FxDraw.sphere(b, p, size, argb(VIOLET, (0.35f + 0.35f * t) * flicker), 24, age * 0.03f, age * 0.02f);
				FxDraw.sphere(b, p, size * 0.8f, argb(PALE, 0.4f * flicker), 18, -age * 0.05f, 0);
			});
			out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.GLOW), (p, b) ->
					FxDraw.sphere(b, p, size * 0.35f, argb(0xFFFFFF, 0.9f), 12, 0, 0));
			// ground ring showing the area
			pose.translate(0, -0.95f, 0);
			out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.WHITE), (p, b) ->
					FxDraw.ring(b, p, r - 0.12f, r, 0, argb(VIOLET, 0.25f + 0.35f * t), argb(VIOLET, 0.1f), 40, 0));
		} else {
			float k = Mth.clamp((age - s.delay) / EmpEntity.PULSE_TICKS, 0, 1);
			float fade = (1 - k) * (1 - k);
			out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.SWIRL), (p, b) ->
					FxDraw.sphere(b, p, r * (0.7f + 0.5f * k), argb(VIOLET, 0.7f * fade), 28, age * 0.05f, 0));
			out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.GLOW), (p, b) ->
					FxDraw.ring(b, p, 0, r * (1 + 1.2f * k), -0.9f, argb(PALE, 0.8f * fade), argb(VIOLET, 0), 40, 0));
		}
		pose.popPose();
		super.submit(s, pose, out, camera);
	}
}

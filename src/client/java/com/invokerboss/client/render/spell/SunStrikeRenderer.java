package com.invokerboss.client.render.spell;

import static com.invokerboss.client.render.fx.FxDraw.argb;

import com.invokerboss.client.render.fx.FxDraw;
import com.invokerboss.entity.SunStrikeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;

/** Warning circle while charging, then a tall beam of sunlight. */
public class SunStrikeRenderer extends FxEntityRenderer<SunStrikeEntity, SunStrikeRenderer.State> {
	private static final int GOLD = 0xFFC83C;
	private static final int PALE = 0xFFF4C8;

	public static class State extends EntityRenderState {
		float delay;
		float radius;
	}

	public SunStrikeRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(SunStrikeEntity entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.delay = Math.max(1, entity.delay());
		state.radius = entity.radius();
	}

	@Override
	public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
		float age = s.ageInTicks, r = s.radius;
		if (age < s.delay) {
			float t = age / s.delay;
			float pulse = 0.5f + 0.5f * Mth.sin(age * 0.6f);
			out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.WHITE), (p, b) -> {
				FxDraw.ring(b, p, 0, r * 0.88f, 0.06f, argb(GOLD, 0.05f + 0.2f * t), argb(GOLD, 0.15f + 0.25f * t), 40, 0);
				FxDraw.ring(b, p, r * 0.88f, r, 0.07f, argb(PALE, 0.5f + 0.3f * pulse), argb(GOLD, 0.2f), 40, 0);
				float closing = r * (2.2f - 1.2f * t);
				FxDraw.ring(b, p, closing - 0.08f, closing, 0.08f, argb(GOLD, 0.6f * t), argb(GOLD, 0.6f * t), 40, 0);
			});
			out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.BEAM), (p, b) ->
					FxDraw.tube(b, p, 0.08f + 0.2f * t, 0, argb(PALE, 0.35f * t), 0.08f + 0.2f * t, 48, argb(GOLD, 0), 12, 0, 2, -age * 0.05f, 6 - age * 0.05f));
		} else {
			float k = Mth.clamp((age - s.delay) / SunStrikeEntity.BEAM_TICKS, 0, 1);
			float fade = 1 - k;
			out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.BEAM), (p, b) -> {
				float core = r * 0.45f * (1 - 0.4f * k);
				FxDraw.tube(b, p, core, 0, argb(0xFFFFFF, fade), core * 0.8f, 64, argb(PALE, 0), 16, age * 0.02f, 2, -age * 0.15f, 8 - age * 0.15f);
				FxDraw.tube(b, p, r * 0.95f, 0, argb(GOLD, 0.55f * fade), r * 0.7f, 64, argb(GOLD, 0), 20, -age * 0.03f, 3, -age * 0.1f, 6 - age * 0.1f);
			});
			out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.GLOW), (p, b) ->
					FxDraw.ring(b, p, 0, r * (1.3f + k), 0.08f, argb(0xFFFFFF, 0.9f * fade), argb(GOLD, 0), 32, 0));
		}
		super.submit(s, pose, out, camera);
	}
}

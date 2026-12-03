package com.invokerboss.client.render.spell;

import static com.invokerboss.client.render.fx.FxDraw.argb;

import com.invokerboss.client.render.fx.FxDraw;
import com.invokerboss.entity.TornadoEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;

/** A swaying, spinning funnel built from stacked cone layers. */
public class TornadoRenderer extends FxEntityRenderer<TornadoEntity, EntityRenderState> {
	private static final int LAYERS = 12;
	private static final float HEIGHT = 4.6f;
	private static final int AIR = 0xD6F2E4;
	private static final int DUST = 0xA8BFB0;

	public TornadoRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public EntityRenderState createRenderState() {
		return new EntityRenderState();
	}

	private static float radius(float h) {
		float t = h / HEIGHT;
		return 0.25f + 1.9f * t * t;
	}

	private static float swayX(float h, float age) {
		return Mth.sin(age * 0.17f + h * 0.9f) * 0.22f * (h / HEIGHT);
	}

	private static float swayZ(float h, float age) {
		return Mth.cos(age * 0.13f + h * 0.7f) * 0.22f * (h / HEIGHT);
	}

	@Override
	public void submit(EntityRenderState s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
		float age = s.ageInTicks;
		float fadeIn = Mth.clamp(age / 8f, 0, 1);
		out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.SWIRL), (p, b) -> {
			for (int i = 0; i < LAYERS; i++) {
				float h0 = HEIGHT * i / LAYERS, h1 = HEIGHT * (i + 1) / LAYERS;
				float a0 = (0.55f - 0.25f * i / LAYERS) * fadeIn, a1 = (0.55f - 0.25f * (i + 1) / LAYERS) * fadeIn;
				if (i == LAYERS - 1) a1 = 0;
				float spin = age * (0.09f + 0.012f * i);
				FxDraw.tube(b, p, swayX(h0, age), swayZ(h0, age), radius(h0), h0, argb(AIR, a0),
						swayX(h1, age), swayZ(h1, age), radius(h1), h1, argb(AIR, a1), 20, 0, Mth.TWO_PI, spin, 2, h0 / HEIGHT, h1 / HEIGHT);
				// inner, counter-spinning layer
				FxDraw.tube(b, p, swayX(h0, age), swayZ(h0, age), radius(h0) * 0.6f, h0, argb(DUST, a0 * 0.6f),
						swayX(h1, age), swayZ(h1, age), radius(h1) * 0.6f, h1, argb(DUST, a1 * 0.6f), 14, 0, Mth.TWO_PI, -spin * 1.4f, 1, h0 / HEIGHT, h1 / HEIGHT);
			}
		});
		// dust swirl on the ground
		out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.SWIRL), (p, b) ->
				FxDraw.ring(b, p, 0.2f, 1.6f, 0.05f, argb(DUST, 0.45f * fadeIn), argb(DUST, 0), 24, age * 0.12f));
		super.submit(s, pose, out, camera);
	}
}

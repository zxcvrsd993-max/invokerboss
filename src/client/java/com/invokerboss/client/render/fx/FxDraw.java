package com.invokerboss.client.render.fx;

import com.invokerboss.util.Ids;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

/**
 * Procedural geometry for spell visuals: glowing tubes, rings, spheres and billboards drawn with an emissive,
 * translucent, double-sided render type. Textures are in assets/invokerboss/textures/fx (procedural placeholders).
 */
public final class FxDraw {
	public static final Identifier WHITE = Ids.of("textures/fx/white.png");
	public static final Identifier GLOW = Ids.of("textures/fx/glow.png");
	public static final Identifier SWIRL = Ids.of("textures/fx/swirl.png");
	public static final Identifier BEAM = Ids.of("textures/fx/beam.png");
	public static final Identifier METEOR = Ids.of("textures/fx/meteor.png");

	private FxDraw() {}

	public static RenderType glow(Identifier texture) {
		return RenderTypes.entityTranslucentEmissive(texture);
	}

	public static int argb(int rgb, float alpha) {
		return (Mth.clamp((int) (alpha * 255), 0, 255) << 24) | (rgb & 0xFFFFFF);
	}

	public static void vertex(VertexConsumer b, PoseStack.Pose p, float x, float y, float z, int argb, float u, float v) {
		b.addVertex(p, x, y, z).setColor(argb).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(p, 0, 1, 0);
	}

	/**
	 * Side of a (possibly skewed) truncated cone around the Y axis between angles a0..a1 (radians).
	 * u runs around (uRepeat times over the full circle, plus uOff), v runs from v0 at the bottom to v1 at the top.
	 */
	public static void tube(VertexConsumer b, PoseStack.Pose p, float cx0, float cz0, float r0, float y0, int c0,
			float cx1, float cz1, float r1, float y1, int c1, int segs, float a0, float a1, float uOff, float uRepeat, float v0, float v1) {
		float span = a1 - a0;
		for (int i = 0; i < segs; i++) {
			float t0 = i / (float) segs, t1 = (i + 1) / (float) segs;
			float th0 = a0 + span * t0, th1 = a0 + span * t1;
			float s0 = Mth.sin(th0), k0 = Mth.cos(th0), s1 = Mth.sin(th1), k1 = Mth.cos(th1);
			float u0 = uOff + uRepeat * (th0 / Mth.TWO_PI), u1 = uOff + uRepeat * (th1 / Mth.TWO_PI);
			vertex(b, p, cx0 + k0 * r0, y0, cz0 + s0 * r0, c0, u0, v0);
			vertex(b, p, cx0 + k1 * r0, y0, cz0 + s1 * r0, c0, u1, v0);
			vertex(b, p, cx1 + k1 * r1, y1, cz1 + s1 * r1, c1, u1, v1);
			vertex(b, p, cx1 + k0 * r1, y1, cz1 + s0 * r1, c1, u0, v1);
		}
	}

	public static void tube(VertexConsumer b, PoseStack.Pose p, float r0, float y0, int c0, float r1, float y1, int c1, int segs,
			float uOff, float uRepeat, float v0, float v1) {
		tube(b, p, 0, 0, r0, y0, c0, 0, 0, r1, y1, c1, segs, 0, Mth.TWO_PI, uOff, uRepeat, v0, v1);
	}

	/** Flat horizontal annulus at height y; colors fade from inner to outer edge. */
	public static void ring(VertexConsumer b, PoseStack.Pose p, float rIn, float rOut, float y, int cIn, int cOut, int segs, float uOff) {
		for (int i = 0; i < segs; i++) {
			float th0 = Mth.TWO_PI * i / segs, th1 = Mth.TWO_PI * (i + 1) / segs;
			float s0 = Mth.sin(th0), k0 = Mth.cos(th0), s1 = Mth.sin(th1), k1 = Mth.cos(th1);
			float u0 = uOff + i / (float) segs, u1 = uOff + (i + 1) / (float) segs;
			vertex(b, p, k0 * rIn, y, s0 * rIn, cIn, u0, 0);
			vertex(b, p, k0 * rOut, y, s0 * rOut, cOut, u0, 1);
			vertex(b, p, k1 * rOut, y, s1 * rOut, cOut, u1, 1);
			vertex(b, p, k1 * rIn, y, s1 * rIn, cIn, u1, 0);
		}
	}

	/** UV sphere. */
	public static void sphere(VertexConsumer b, PoseStack.Pose p, float r, int color, int segs, float uOff, float vOff) {
		int rings = Math.max(4, segs / 2);
		for (int j = 0; j < rings; j++) {
			float ph0 = Mth.PI * j / rings - Mth.HALF_PI, ph1 = Mth.PI * (j + 1) / rings - Mth.HALF_PI;
			float y0 = Mth.sin(ph0) * r, y1 = Mth.sin(ph1) * r, q0 = Mth.cos(ph0) * r, q1 = Mth.cos(ph1) * r;
			float v0 = vOff + j / (float) rings, v1 = vOff + (j + 1) / (float) rings;
			for (int i = 0; i < segs; i++) {
				float th0 = Mth.TWO_PI * i / segs, th1 = Mth.TWO_PI * (i + 1) / segs;
				float u0 = uOff + i / (float) segs, u1 = uOff + (i + 1) / (float) segs;
				vertex(b, p, Mth.cos(th0) * q0, y0, Mth.sin(th0) * q0, color, u0, v0);
				vertex(b, p, Mth.cos(th1) * q0, y0, Mth.sin(th1) * q0, color, u1, v0);
				vertex(b, p, Mth.cos(th1) * q1, y1, Mth.sin(th1) * q1, color, u1, v1);
				vertex(b, p, Mth.cos(th0) * q1, y1, Mth.sin(th0) * q1, color, u0, v1);
			}
		}
	}

	/** Quad in the XY plane centered on the origin (rotate the pose to the camera first for a billboard). */
	public static void quad(VertexConsumer b, PoseStack.Pose p, float half, int color) {
		vertex(b, p, -half, -half, 0, color, 0, 1);
		vertex(b, p, half, -half, 0, color, 1, 1);
		vertex(b, p, half, half, 0, color, 1, 0);
		vertex(b, p, -half, half, 0, color, 0, 0);
	}
}

package com.invokerboss.client.render;

import static com.invokerboss.client.render.fx.FxDraw.argb;

import com.invokerboss.client.config.ClientConfig;
import com.invokerboss.client.render.fx.FxDraw;
import com.invokerboss.hero.invoker.InvokerAttachments;
import com.invokerboss.hero.invoker.InvokerState;
import com.invokerboss.hero.invoker.Orb;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Invoker's active orbs circling above every player who has them (synced to all clients). Hidden for invisible players
 * (Ghost Walk) and for yourself in first person, where the HUD shows them.
 */
public final class OrbRenderer {
	private record OrbDraw(Vec3 pos, int color, float phase) {}

	private static final List<OrbDraw> FRAME = new ArrayList<>();
	private static final float ORBIT = 0.75f;

	private OrbRenderer() {}

	public static void init() {
		LevelRenderEvents.END_EXTRACTION.register(OrbRenderer::extract);
		LevelRenderEvents.COLLECT_SUBMITS.register(OrbRenderer::submit);
	}

	private static void extract(LevelExtractionContext ctx) {
		FRAME.clear();
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !ClientConfig.get().showOrbs) return;
		float partial = ctx.deltaTracker().getGameTimeDeltaPartialTick(false);
		boolean firstPerson = mc.options.getCameraType().isFirstPerson() && !ClientConfig.get().showOwnOrbsInFirstPerson;
		for (Player player : ctx.level().players()) {
			if (player == mc.player && firstPerson) continue;
			if (player.isSpectator() || player.isInvisibleTo(mc.player)) continue;
			InvokerState state = player.getAttached(InvokerAttachments.STATE);
			if (state == null || state.orbs().isEmpty()) continue;
			Vec3 base = player.getPosition(partial);
			float age = player.tickCount + partial;
			float height = player.getBbHeight() + 0.25f;
			List<Orb> orbs = state.orbs();
			for (int i = 0; i < orbs.size(); i++) {
				float a = age * 0.07f + i * Mth.TWO_PI / 3f;
				float bob = Mth.sin(age * 0.11f + i * 2.1f) * 0.08f;
				Vec3 p = base.add(Mth.cos(a) * ORBIT, height + bob, Mth.sin(a) * ORBIT);
				FRAME.add(new OrbDraw(p, orbs.get(i).color(), age * 0.2f + i));
			}
		}
	}

	private static void submit(LevelRenderContext ctx) {
		if (FRAME.isEmpty()) return;
		CameraRenderState camera = ctx.levelState().cameraRenderState;
		Vec3 cam = camera.pos;
		PoseStack pose = ctx.poseStack();
		SubmitNodeCollector out = ctx.submitNodeCollector();
		for (OrbDraw orb : FRAME) {
			pose.pushPose();
			pose.translate(orb.pos.x - cam.x, orb.pos.y - cam.y, orb.pos.z - cam.z);
			int rgb = orb.color & 0xFFFFFF;
			float pulse = 0.85f + 0.15f * Mth.sin(orb.phase);
			pose.pushPose();
			pose.rotate(camera.orientation);
			out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.GLOW), (p, b) -> FxDraw.quad(b, p, 0.38f * pulse, argb(rgb, 0.85f)));
			pose.popPose();
			out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.SWIRL), (p, b) -> {
				FxDraw.sphere(b, p, 0.13f, argb(rgb, 0.95f), 12, orb.phase * 0.1f, 0);
				FxDraw.sphere(b, p, 0.08f, argb(0xFFFFFF, 0.9f), 8, 0, 0);
			});
			pose.popPose();
		}
	}
}

package com.invokerboss.client.render.spell;

import static com.invokerboss.client.render.fx.FxDraw.argb;

import com.invokerboss.client.render.fx.FxDraw;
import com.invokerboss.entity.ChaosMeteorEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A molten rock wrapped in flames: a burning trail while falling, rolling along the ground after impact. */
public class ChaosMeteorRenderer extends FxEntityRenderer<ChaosMeteorEntity, ChaosMeteorRenderer.State> {
	private static final float ROCK = 0.85f;
	private static final int FIRE = 0xFF6A1F;
	private static final int HOT = 0xFFD27A;

	public static class State extends EntityRenderState {
		float fall;
		float yaw;
	}

	public ChaosMeteorRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(ChaosMeteorEntity entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.fall = Math.max(1, entity.fallTicks());
		state.yaw = entity.getYRot();
	}

	@Override
	public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
		float age = s.ageInTicks;
		boolean falling = age < s.fall;
		float yawRad = s.yaw * Mth.DEG_TO_RAD;
		Vector3f forward = new Vector3f(-Mth.sin(yawRad), 0, Mth.cos(yawRad));
		pose.pushPose();
		pose.translate(0, ROCK, 0);

		if (falling) {
			// trail points back up the fall path
			Vector3f back = new Vector3f(forward).mul(-6).add(0, 14, 0).normalize();
			pose.pushPose();
			pose.rotate(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), back));
			out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.SWIRL), (p, b) -> {
				FxDraw.tube(b, p, ROCK * 1.1f, 0, argb(HOT, 0.8f), 0.05f, 7, argb(FIRE, 0), 16, age * 0.1f, 2, -age * 0.2f, 1 - age * 0.2f);
				FxDraw.tube(b, p, ROCK * 1.5f, -0.3f, argb(FIRE, 0.45f), 0.1f, 9, argb(FIRE, 0), 16, -age * 0.07f, 2, -age * 0.15f, 1 - age * 0.15f);
			});
			pose.popPose();
		}

		// rolling rock: rotate around the axis perpendicular to the travel direction
		pose.pushPose();
		Vector3f axis = new Vector3f(forward.z, 0, -forward.x);
		float roll = falling ? age * 0.25f : (s.fall * 0.25f + (age - s.fall) * 0.42f);
		pose.rotate(new Quaternionf().rotationAxis(roll, axis));
		pose.rotate(Axis.XP.rotationDegrees(23));
		out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.METEOR), (p, b) -> FxDraw.sphere(b, p, ROCK, 0xFFFFFFFF, 18, 0, 0));
		pose.popPose();

		// flame shell
		float flicker = 0.85f + 0.15f * Mth.sin(age * 1.3f);
		out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.SWIRL), (p, b) -> {
			FxDraw.sphere(b, p, ROCK * 1.22f * flicker, argb(FIRE, 0.55f), 20, age * 0.06f, -age * 0.08f);
			FxDraw.sphere(b, p, ROCK * 1.45f, argb(FIRE, 0.25f), 16, -age * 0.04f, -age * 0.05f);
		});
		if (!falling) {
			out.submitCustomGeometry(pose, FxDraw.glow(FxDraw.GLOW), (p, b) ->
					FxDraw.ring(b, p, 0, 2.6f, -ROCK + 0.05f, argb(FIRE, 0.45f * flicker), argb(FIRE, 0), 24, 0));
		}
		pose.popPose();
		super.submit(s, pose, out, camera);
	}
}

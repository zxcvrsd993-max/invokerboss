package com.invokerboss.client.render.spirit;

import com.invokerboss.util.Ids;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Floating molten-rock elemental: horned head, heavy arms, a tapering tail and orbiting embers of rock. */
public class ForgeSpiritModel extends EntityModel<LivingEntityRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Ids.of("forge_spirit"), "main");
	private static final int CHUNKS = 3;

	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart[] chunks = new ModelPart[CHUNKS];

	public ForgeSpiritModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		for (int i = 0; i < CHUNKS; i++) chunks[i] = root.getChild("chunk" + i);
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 12).addBox(-4, 0, -3, 8, 10, 6),
				PartPose.offset(0, 8, 0));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(28, 12).addBox(-2, 0, -1.5f, 4, 5, 3),
				PartPose.offsetAndRotation(0, 10, 0, 0.12f, 0, 0));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3, -6, -3, 6, 6, 6),
				PartPose.offset(0, 8, 0));
		head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(44, 0).addBox(-0.5f, -3, -0.5f, 1, 3, 1),
				PartPose.offsetAndRotation(-2.5f, -6, 0, 0, 0, -0.35f));
		head.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(44, 0).mirror().addBox(-0.5f, -3, -0.5f, 1, 3, 1),
				PartPose.offsetAndRotation(2.5f, -6, 0, 0, 0, 0.35f));
		root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(32, 0).addBox(-3, -1, -1.5f, 3, 8, 3),
				PartPose.offset(-4, 9.5f, 0));
		root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 0).mirror().addBox(0, -1, -1.5f, 3, 8, 3),
				PartPose.offset(4, 9.5f, 0));
		for (int i = 0; i < CHUNKS; i++) {
			root.addOrReplaceChild("chunk" + i, CubeListBuilder.create().texOffs(48, 0).addBox(-1, -1, -1, 2, 2, 2), PartPose.ZERO);
		}
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(LivingEntityRenderState state) {
		super.setupAnim(state);
		float age = state.ageInTicks;
		float bob = Mth.sin(age * 0.12f) * 1.2f - 1.5f;
		body.y += bob;
		head.y += bob;
		rightArm.y += bob;
		leftArm.y += bob;
		head.yRot = state.yRot * Mth.DEG_TO_RAD;
		head.xRot = state.xRot * Mth.DEG_TO_RAD;
		body.yRot = Mth.sin(age * 0.05f) * 0.08f;
		float swing = Mth.cos(state.walkAnimationPos * 0.6662f) * 0.6f * state.walkAnimationSpeed;
		rightArm.xRot = -0.25f + swing + Mth.sin(age * 0.09f) * 0.12f;
		leftArm.xRot = -0.25f - swing + Mth.sin(age * 0.09f + 1.5f) * 0.12f;
		rightArm.zRot = 0.18f + Mth.sin(age * 0.07f) * 0.06f;
		leftArm.zRot = -0.18f - Mth.sin(age * 0.07f) * 0.06f;
		for (int i = 0; i < CHUNKS; i++) {
			float a = age * 0.11f + i * Mth.TWO_PI / CHUNKS;
			chunks[i].x = Mth.cos(a) * 8.5f;
			chunks[i].z = Mth.sin(a) * 8.5f;
			chunks[i].y = 12 + bob + Mth.sin(age * 0.2f + i * 2) * 2.5f;
			chunks[i].yRot = age * 0.2f + i;
			chunks[i].xRot = age * 0.13f;
		}
	}
}

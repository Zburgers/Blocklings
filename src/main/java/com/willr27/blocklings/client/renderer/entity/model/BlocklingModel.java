package com.willr27.blocklings.client.renderer.entity.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.client.renderer.entity.BlocklingRenderState;
import com.willr27.blocklings.entity.blockling.BlocklingHand;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;


public class BlocklingModel extends EntityModel<BlocklingRenderState>
{
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("blocklings", "blocklingmodel"), "main");
	/**
	 * The initial x rotation for the body.
	 */
	public static final float BODY_BASE_ROT_X = 0.0872665f;

	/**
	 * The initial x rotation for the right leg.
	 */
	public static final float RIGHT_LEG_BASE_ROT_X = -BODY_BASE_ROT_X;

	/**
	 * The initial x rotation for the left leg.
	 */
	public static final float LEFT_LEG_BASE_ROT_X = -BODY_BASE_ROT_X;

	/**
	 * The initial x rotation for the right arm.
	 */
	public static final float RIGHT_ARM_BASE_ROT_X = 0.785398f - BODY_BASE_ROT_X;

	/**
	 * The initial x rotation for the left arm.
	 */
	public static final float LEFT_ARM_BASE_ROT_X =  0.785398f - BODY_BASE_ROT_X;
	private ModelPart body;
	private ModelPart rightLeg;
	private ModelPart leftLeg;
	private ModelPart rightArm;
	private ModelPart leftArm;

	/**
	 * The blockling's x scale.
	 */

	/**
	 * The blockling's y scale.
	 */
	public BlocklingModel(ModelPart root) {
		super(root);
		body = root.getChild("body");
		rightLeg = body.getChild("rightLeg");
		leftLeg = body.getChild("leftLeg");
		rightArm = body.getChild("rightArm");
		leftArm = body.getChild("leftArm");

		setRotation(this.body, BODY_BASE_ROT_X, 0.0f, 0.0f);
		setRotation(this.rightLeg, -RIGHT_LEG_BASE_ROT_X, 0.0f, 0.0f);
		setRotation(this.leftLeg, -LEFT_LEG_BASE_ROT_X, 0.0f, 0.0f);
		setRotation(this.rightArm, RIGHT_ARM_BASE_ROT_X, 0.0f, 0.0f);
		setRotation(this.leftArm, LEFT_ARM_BASE_ROT_X, 0.0f, 0.0f);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 0).addBox(-6.0F, -3.0F, -6.0F, 12.0F, 12.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 13.0F, 0.0F));

		PartDefinition rightLeg = body.addOrReplaceChild("rightLeg", CubeListBuilder.create().texOffs(16, 24).addBox(-1.5F, 1.0F, -3.5F, 5.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, 4.0F, 0.5F));

		PartDefinition leftLeg = body.addOrReplaceChild("leftLeg", CubeListBuilder.create().texOffs(42, 24).addBox(-3.5F, 1.0F, -3.5F, 5.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, 4.0F, 0.5F));

		PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create().texOffs(0, 12).addBox(0.0F, 0.0F, -7.0F, 2.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-8.0F, 0.0F, 0.0F));

		PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create().texOffs(64, 12).addBox(-2.0F, 0.0F, -7.0F, 2.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(8.0F, 0.0F, 0.0F));

		PartDefinition rightEye = body.addOrReplaceChild("rightEye", CubeListBuilder.create().texOffs(22, 8).addBox(-1.0F, -0.2F, 1.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 3.0F, -8.0F));

		PartDefinition leftEye = body.addOrReplaceChild("leftEye", CubeListBuilder.create().texOffs(52, 8).addBox(-1.0F, -0.2F, 1.5F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 3.0F, -8.0F));

		return LayerDefinition.create(meshdefinition, 128, 64);
	}

	@Override
	public void setupAnim(BlocklingRenderState state)
	{
		super.setupAnim(state);
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;

		limbSwing *= 0.5f;
		limbSwing += ageInTicks / 20.0f;

		float rightLegSwingAmount = limbSwingAmount;
		float leftLegSwingAmount = limbSwingAmount;

		if (limbSwingAmount > 1.0f)
		{
			limbSwingAmount = 1.0f;
		}
		limbSwingAmount += 0.1f;

		float rightArmSwingAmount = limbSwingAmount;
		float leftArmSwingAmount = limbSwingAmount;

		float bodySwing = 0.0f;
		float rightArmSwing = 0.0f;
		float leftArmSwing = 0.0f;
		float rightLegSwing = 0.0f;
		float leftLegSwing = 0.0f;

		float weaponBonusRotX = 0.7f;

		BlocklingHand hand = state.hand;
		BlocklingHand attackingHand = state.attackingHand;

		if (state.hasTarget)
		{
			if (attackingHand == BlocklingHand.MAIN || attackingHand == BlocklingHand.BOTH)
			{
				rightArmSwing -= state.mainHand.isEmpty() ? 0.0f : weaponBonusRotX;
				rightArmSwingAmount /= 2.0f;
			}

			if (attackingHand == BlocklingHand.OFF || attackingHand == BlocklingHand.BOTH)
			{
				leftArmSwing += state.offHand.isEmpty() ? 0.0f : weaponBonusRotX;
				leftArmSwingAmount /= 2.0f;
			}
		}

		if (state.mainAttack)
		{
			float percent = state.attackProgress;
			float attackSwing = (Mth.cos(percent * (float) Math.PI / 2.0f) * 2.0f);
			rightArmSwing += state.mainHand.isEmpty() ? -attackSwing : attackSwing;
		}

		if (state.offAttack)
		{
			float percent = state.attackProgress;
			float attackSwing = (Mth.cos(percent * (float) Math.PI / 2.0f) * 2.0f);
			leftArmSwing -= state.offHand.isEmpty() ? -attackSwing : attackSwing;
		}

		if (state.gathering)
		{
			if (hand == BlocklingHand.MAIN || hand == BlocklingHand.BOTH)
			{
				rightArmSwing = (Mth.cos(ageInTicks + (float) Math.PI) * 1.0f);
			}

			if (hand == BlocklingHand.OFF || hand == BlocklingHand.BOTH)
			{
				leftArmSwing = (Mth.cos(ageInTicks + (float) Math.PI) * 1.0f);
			}
		}

		bodySwing += (Mth.cos(limbSwing + (float) Math.PI) * limbSwingAmount * 0.1f);
		rightArmSwing += (Mth.cos(limbSwing + (float) Math.PI) * rightArmSwingAmount * 0.8f);
		leftArmSwing += (Mth.cos(limbSwing + (float) Math.PI) * leftArmSwingAmount) * 0.8f;
		rightLegSwing += (Mth.cos(limbSwing + (float) Math.PI) * rightLegSwingAmount * 0.5f);
		leftLegSwing += (Mth.cos(limbSwing + (float) Math.PI) * leftLegSwingAmount * 0.5f);

		rightArm.xRot = rightArmSwing + RIGHT_ARM_BASE_ROT_X;
		leftArm.xRot = LEFT_ARM_BASE_ROT_X - leftArmSwing;
		rightLeg.xRot = RIGHT_LEG_BASE_ROT_X - rightLegSwing;
		leftLeg.xRot = leftLegSwing + LEFT_LEG_BASE_ROT_X;

		body.xRot = BODY_BASE_ROT_X;
		body.zRot = bodySwing;
		rightLeg.zRot = -body.zRot;
		leftLeg.zRot = -body.zRot;
	}

	public void translateToHand(HumanoidArm arm, PoseStack poseStack)
	{
		body.translateAndRotate(poseStack);

		if (arm == HumanoidArm.LEFT)
		{
			leftArm.translateAndRotate(poseStack);
		}
		else
		{
			rightArm.translateAndRotate(poseStack);
		}
	}

	/**
	 * Helper to set all rotations in one go.
	 *
	 * @param model the model to set the rotations for.
	 * @param x the x rotation.
	 * @param y the y rotation.
	 * @param z the z rotation.
	 */
	private static void setRotation(ModelPart model, float x, float y, float z)
	{
		model.xRot = x;
		model.yRot = y;
		model.zRot = z;
	}
}
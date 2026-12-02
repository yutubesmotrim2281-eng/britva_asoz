package net.minecraft.client.model;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.client.animation.definitions.WardenAnimation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.WardenRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WardenModel extends EntityModel<WardenRenderState> {
   private static final float DEFAULT_ARM_X_Y = 13.0F;
   private static final float DEFAULT_ARM_Z = 1.0F;
   protected final ModelPart bone;
   protected final ModelPart body;
   protected final ModelPart head;
   protected final ModelPart rightTendril;
   protected final ModelPart leftTendril;
   protected final ModelPart leftLeg;
   protected final ModelPart leftArm;
   protected final ModelPart leftRibcage;
   protected final ModelPart rightArm;
   protected final ModelPart rightLeg;
   protected final ModelPart rightRibcage;
   private final List<ModelPart> tendrilsLayerModelParts;
   private final List<ModelPart> heartLayerModelParts;
   private final List<ModelPart> bioluminescentLayerModelParts;
   private final List<ModelPart> pulsatingSpotsLayerModelParts;

   private void animateWalk(float arg0_m1566144c763de8b3, float arg1_m1566144c763de8b3) {
      float local3_1_m1566144c763de8b3 = Math.min(0.5F, 3.0F * arg1_m1566144c763de8b3);
      float local4_2_m1566144c763de8b3 = arg0_m1566144c763de8b3 * 0.8662F;
      float local5_3_m1566144c763de8b3 = Mth.cos(local4_2_m1566144c763de8b3);
      float local6_4_m1566144c763de8b3 = Mth.sin(local4_2_m1566144c763de8b3);
      float local7_5_m1566144c763de8b3 = Math.min(0.35F, local3_1_m1566144c763de8b3);
      this.head.zRot += 0.3F * local6_4_m1566144c763de8b3 * local3_1_m1566144c763de8b3;
      this.head.xRot = this.head.xRot + 1.2F * Mth.cos(local4_2_m1566144c763de8b3 + (float) (Math.PI / 2)) * local7_5_m1566144c763de8b3;
      this.body.zRot = 0.1F * local6_4_m1566144c763de8b3 * local3_1_m1566144c763de8b3;
      this.body.xRot = 1.0F * local5_3_m1566144c763de8b3 * local7_5_m1566144c763de8b3;
      this.leftLeg.xRot = 1.0F * local5_3_m1566144c763de8b3 * local3_1_m1566144c763de8b3;
      this.rightLeg.xRot = 1.0F * Mth.cos(local4_2_m1566144c763de8b3 + (float) Math.PI) * local3_1_m1566144c763de8b3;
      this.leftArm.xRot = -(0.8F * local5_3_m1566144c763de8b3 * local3_1_m1566144c763de8b3);
      this.leftArm.zRot = 0.0F;
      this.rightArm.xRot = -(0.8F * local6_4_m1566144c763de8b3 * local3_1_m1566144c763de8b3);
      this.rightArm.zRot = 0.0F;
      this.resetArmPoses();
   }

   public List<ModelPart> getBioluminescentLayerModelParts(WardenRenderState arg0_m2ded00026053fd45) {
      return this.bioluminescentLayerModelParts;
   }

   private void resetArmPoses() {
      this.leftArm.yRot = 0.0F;
      this.leftArm.z = 1.0F;
      this.leftArm.x = 13.0F;
      this.leftArm.y = -13.0F;
      this.rightArm.yRot = 0.0F;
      this.rightArm.z = 1.0F;
      this.rightArm.x = -13.0F;
      this.rightArm.y = -13.0F;
   }

   private void animateIdlePose(float arg0_m80435d93039b981e) {
      float local2_1_m80435d93039b981e = arg0_m80435d93039b981e * 0.1F;
      float local3_2_m80435d93039b981e = Mth.cos(local2_1_m80435d93039b981e);
      float local4_3_m80435d93039b981e = Mth.sin(local2_1_m80435d93039b981e);
      this.head.zRot += 0.06F * local3_2_m80435d93039b981e;
      this.head.xRot += 0.06F * local4_3_m80435d93039b981e;
      this.body.zRot += 0.025F * local4_3_m80435d93039b981e;
      this.body.xRot += 0.025F * local3_2_m80435d93039b981e;
   }

   public WardenModel(ModelPart arg0_m41967b664524380b) {
      super(arg0_m41967b664524380b, RenderType::entityCutoutNoCull);
      this.bone = arg0_m41967b664524380b.getChild("bone");
      this.body = this.bone.getChild("body");
      this.head = this.body.getChild("head");
      this.rightLeg = this.bone.getChild("right_leg");
      this.leftLeg = this.bone.getChild("left_leg");
      this.rightArm = this.body.getChild("right_arm");
      this.leftArm = this.body.getChild("left_arm");
      this.rightTendril = this.head.getChild("right_tendril");
      this.leftTendril = this.head.getChild("left_tendril");
      this.rightRibcage = this.body.getChild("right_ribcage");
      this.leftRibcage = this.body.getChild("left_ribcage");
      this.tendrilsLayerModelParts = ImmutableList.of(this.leftTendril, this.rightTendril);
      this.heartLayerModelParts = ImmutableList.of(this.body);
      this.bioluminescentLayerModelParts = ImmutableList.of(this.head, this.leftArm, this.rightArm, this.leftLeg, this.rightLeg);
      this.pulsatingSpotsLayerModelParts = ImmutableList.of(this.body, this.head, this.leftArm, this.rightArm, this.leftLeg, this.rightLeg);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m0ae1b80d4d556e9b = new MeshDefinition();
      PartDefinition local1_1_m0ae1b80d4d556e9b = local0_0_m0ae1b80d4d556e9b.getRoot();
      PartDefinition local2_2_m0ae1b80d4d556e9b = local1_1_m0ae1b80d4d556e9b.addOrReplaceChild(
         "bone", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F)
      );
      PartDefinition local3_3_m0ae1b80d4d556e9b = local2_2_m0ae1b80d4d556e9b.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -13.0F, -4.0F, 18.0F, 21.0F, 11.0F), PartPose.offset(0.0F, -21.0F, 0.0F)
      );
      local3_3_m0ae1b80d4d556e9b.addOrReplaceChild(
         "right_ribcage", CubeListBuilder.create().texOffs(90, 11).addBox(-2.0F, -11.0F, -0.1F, 9.0F, 21.0F, 0.0F), PartPose.offset(-7.0F, -2.0F, -4.0F)
      );
      local3_3_m0ae1b80d4d556e9b.addOrReplaceChild(
         "left_ribcage",
         CubeListBuilder.create().texOffs(90, 11).mirror().addBox(-7.0F, -11.0F, -0.1F, 9.0F, 21.0F, 0.0F).mirror(false),
         PartPose.offset(7.0F, -2.0F, -4.0F)
      );
      PartDefinition local4_4_m0ae1b80d4d556e9b = local3_3_m0ae1b80d4d556e9b.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(0, 32).addBox(-8.0F, -16.0F, -5.0F, 16.0F, 16.0F, 10.0F), PartPose.offset(0.0F, -13.0F, 0.0F)
      );
      local4_4_m0ae1b80d4d556e9b.addOrReplaceChild(
         "right_tendril", CubeListBuilder.create().texOffs(52, 32).addBox(-16.0F, -13.0F, 0.0F, 16.0F, 16.0F, 0.0F), PartPose.offset(-8.0F, -12.0F, 0.0F)
      );
      local4_4_m0ae1b80d4d556e9b.addOrReplaceChild(
         "left_tendril", CubeListBuilder.create().texOffs(58, 0).addBox(0.0F, -13.0F, 0.0F, 16.0F, 16.0F, 0.0F), PartPose.offset(8.0F, -12.0F, 0.0F)
      );
      local3_3_m0ae1b80d4d556e9b.addOrReplaceChild(
         "right_arm", CubeListBuilder.create().texOffs(44, 50).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 28.0F, 8.0F), PartPose.offset(-13.0F, -13.0F, 1.0F)
      );
      local3_3_m0ae1b80d4d556e9b.addOrReplaceChild(
         "left_arm", CubeListBuilder.create().texOffs(0, 58).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 28.0F, 8.0F), PartPose.offset(13.0F, -13.0F, 1.0F)
      );
      local2_2_m0ae1b80d4d556e9b.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(76, 48).addBox(-3.1F, 0.0F, -3.0F, 6.0F, 13.0F, 6.0F), PartPose.offset(-5.9F, -13.0F, 0.0F)
      );
      local2_2_m0ae1b80d4d556e9b.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(76, 76).addBox(-2.9F, 0.0F, -3.0F, 6.0F, 13.0F, 6.0F), PartPose.offset(5.9F, -13.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_m0ae1b80d4d556e9b, 128, 128);
   }

   public List<ModelPart> getPulsatingSpotsLayerModelParts(WardenRenderState arg0_m60897961b3757cb3) {
      return this.pulsatingSpotsLayerModelParts;
   }

   public void setupAnim(WardenRenderState arg0_m9b0839dc464fb25b) {
      super.setupAnim(arg0_m9b0839dc464fb25b);
      this.animateHeadLookTarget(arg0_m9b0839dc464fb25b.yRot, arg0_m9b0839dc464fb25b.xRot);
      this.animateWalk(arg0_m9b0839dc464fb25b.walkAnimationPos, arg0_m9b0839dc464fb25b.walkAnimationSpeed);
      this.animateIdlePose(arg0_m9b0839dc464fb25b.ageInTicks);
      this.animateTendrils(arg0_m9b0839dc464fb25b, arg0_m9b0839dc464fb25b.ageInTicks);
      this.animate(arg0_m9b0839dc464fb25b.attackAnimationState, WardenAnimation.WARDEN_ATTACK, arg0_m9b0839dc464fb25b.ageInTicks);
      this.animate(arg0_m9b0839dc464fb25b.sonicBoomAnimationState, WardenAnimation.WARDEN_SONIC_BOOM, arg0_m9b0839dc464fb25b.ageInTicks);
      this.animate(arg0_m9b0839dc464fb25b.diggingAnimationState, WardenAnimation.WARDEN_DIG, arg0_m9b0839dc464fb25b.ageInTicks);
      this.animate(arg0_m9b0839dc464fb25b.emergeAnimationState, WardenAnimation.WARDEN_EMERGE, arg0_m9b0839dc464fb25b.ageInTicks);
      this.animate(arg0_m9b0839dc464fb25b.roarAnimationState, WardenAnimation.WARDEN_ROAR, arg0_m9b0839dc464fb25b.ageInTicks);
      this.animate(arg0_m9b0839dc464fb25b.sniffAnimationState, WardenAnimation.WARDEN_SNIFF, arg0_m9b0839dc464fb25b.ageInTicks);
   }

   private void animateTendrils(WardenRenderState arg0_mccfb1e8247b421dc, float arg1_mccfb1e8247b421dc) {
      float local3_1_mccfb1e8247b421dc = arg0_mccfb1e8247b421dc.tendrilAnimation * (float)(Math.cos(arg1_mccfb1e8247b421dc * 2.25) * Math.PI * 0.1F);
      this.leftTendril.xRot = local3_1_mccfb1e8247b421dc;
      this.rightTendril.xRot = -local3_1_mccfb1e8247b421dc;
   }

   public List<ModelPart> getTendrilsLayerModelParts(WardenRenderState arg0_mb3cbc3247942cc9f) {
      return this.tendrilsLayerModelParts;
   }

   public List<ModelPart> getHeartLayerModelParts(WardenRenderState arg0_m165761df3d71531b) {
      return this.heartLayerModelParts;
   }

   private void animateHeadLookTarget(float arg0_m91625054dffcaaf7, float arg1_m91625054dffcaaf7) {
      this.head.xRot = arg1_m91625054dffcaaf7 * (float) (Math.PI / 180.0);
      this.head.yRot = arg0_m91625054dffcaaf7 * (float) (Math.PI / 180.0);
   }
}

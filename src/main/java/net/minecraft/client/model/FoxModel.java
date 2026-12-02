package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FoxModel extends EntityModel<FoxRenderState> {
   public static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(true, 8.0F, 3.35F, Set.of("head"));
   public final ModelPart head;
   private final ModelPart body;
   private final ModelPart rightHindLeg;
   private final ModelPart leftHindLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart leftFrontLeg;
   private final ModelPart tail;
   private static final int LEG_SIZE = 6;
   private static final float HEAD_HEIGHT = 16.5F;
   private static final float LEG_POS = 17.5F;
   private float legMotionPos;

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_ma0129ca472954437 = new MeshDefinition();
      PartDefinition local1_1_ma0129ca472954437 = local0_0_ma0129ca472954437.getRoot();
      PartDefinition local2_2_ma0129ca472954437 = local1_1_ma0129ca472954437.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(1, 5).addBox(-3.0F, -2.0F, -5.0F, 8.0F, 6.0F, 6.0F), PartPose.offset(-1.0F, 16.5F, -3.0F)
      );
      local2_2_ma0129ca472954437.addOrReplaceChild(
         "right_ear", CubeListBuilder.create().texOffs(8, 1).addBox(-3.0F, -4.0F, -4.0F, 2.0F, 2.0F, 1.0F), PartPose.ZERO
      );
      local2_2_ma0129ca472954437.addOrReplaceChild(
         "left_ear", CubeListBuilder.create().texOffs(15, 1).addBox(3.0F, -4.0F, -4.0F, 2.0F, 2.0F, 1.0F), PartPose.ZERO
      );
      local2_2_ma0129ca472954437.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(6, 18).addBox(-1.0F, 2.01F, -8.0F, 4.0F, 2.0F, 3.0F), PartPose.ZERO);
      PartDefinition local3_3_ma0129ca472954437 = local1_1_ma0129ca472954437.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(24, 15).addBox(-3.0F, 3.999F, -3.5F, 6.0F, 11.0F, 6.0F),
         PartPose.offsetAndRotation(0.0F, 16.0F, -6.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      CubeDeformation local4_4_ma0129ca472954437 = new CubeDeformation(0.001F);
      CubeListBuilder local5_5_ma0129ca472954437 = CubeListBuilder.create()
         .texOffs(4, 24)
         .addBox(2.0F, 0.5F, -1.0F, 2.0F, 6.0F, 2.0F, local4_4_ma0129ca472954437);
      CubeListBuilder local6_6_ma0129ca472954437 = CubeListBuilder.create()
         .texOffs(13, 24)
         .addBox(2.0F, 0.5F, -1.0F, 2.0F, 6.0F, 2.0F, local4_4_ma0129ca472954437);
      local1_1_ma0129ca472954437.addOrReplaceChild("right_hind_leg", local6_6_ma0129ca472954437, PartPose.offset(-5.0F, 17.5F, 7.0F));
      local1_1_ma0129ca472954437.addOrReplaceChild("left_hind_leg", local5_5_ma0129ca472954437, PartPose.offset(-1.0F, 17.5F, 7.0F));
      local1_1_ma0129ca472954437.addOrReplaceChild("right_front_leg", local6_6_ma0129ca472954437, PartPose.offset(-5.0F, 17.5F, 0.0F));
      local1_1_ma0129ca472954437.addOrReplaceChild("left_front_leg", local5_5_ma0129ca472954437, PartPose.offset(-1.0F, 17.5F, 0.0F));
      local3_3_ma0129ca472954437.addOrReplaceChild(
         "tail",
         CubeListBuilder.create().texOffs(30, 0).addBox(2.0F, 0.0F, -1.0F, 4.0F, 9.0F, 5.0F),
         PartPose.offsetAndRotation(-4.0F, 15.0F, -1.0F, -0.05235988F, 0.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_ma0129ca472954437, 48, 32);
   }

   public void setupAnim(FoxRenderState arg0_m66c2c2bc9881e51d) {
      super.setupAnim(arg0_m66c2c2bc9881e51d);
      float local2_1_m66c2c2bc9881e51d = arg0_m66c2c2bc9881e51d.walkAnimationSpeed;
      float local3_2_m66c2c2bc9881e51d = arg0_m66c2c2bc9881e51d.walkAnimationPos;
      this.rightHindLeg.xRot = Mth.cos(local3_2_m66c2c2bc9881e51d * 0.6662F) * 1.4F * local2_1_m66c2c2bc9881e51d;
      this.leftHindLeg.xRot = Mth.cos(local3_2_m66c2c2bc9881e51d * 0.6662F + (float) Math.PI) * 1.4F * local2_1_m66c2c2bc9881e51d;
      this.rightFrontLeg.xRot = Mth.cos(local3_2_m66c2c2bc9881e51d * 0.6662F + (float) Math.PI) * 1.4F * local2_1_m66c2c2bc9881e51d;
      this.leftFrontLeg.xRot = Mth.cos(local3_2_m66c2c2bc9881e51d * 0.6662F) * 1.4F * local2_1_m66c2c2bc9881e51d;
      this.head.zRot = arg0_m66c2c2bc9881e51d.headRollAngle;
      this.rightHindLeg.visible = true;
      this.leftHindLeg.visible = true;
      this.rightFrontLeg.visible = true;
      this.leftFrontLeg.visible = true;
      float local4_3_m66c2c2bc9881e51d = arg0_m66c2c2bc9881e51d.ageScale;
      if (arg0_m66c2c2bc9881e51d.isCrouching) {
         this.body.xRot += 0.10471976F;
         float local5_4_m66c2c2bc9881e51d = arg0_m66c2c2bc9881e51d.crouchAmount;
         this.body.y += local5_4_m66c2c2bc9881e51d * local4_3_m66c2c2bc9881e51d;
         this.head.y += local5_4_m66c2c2bc9881e51d * local4_3_m66c2c2bc9881e51d;
      } else if (arg0_m66c2c2bc9881e51d.isSleeping) {
         this.body.zRot = (float) (-Math.PI / 2);
         this.body.y += 5.0F * local4_3_m66c2c2bc9881e51d;
         this.tail.xRot = (float) (-Math.PI * 5.0 / 6.0);
         if (arg0_m66c2c2bc9881e51d.isBaby) {
            this.tail.xRot = -2.1816616F;
            this.body.z += 2.0F;
         }

         this.head.x += 2.0F * local4_3_m66c2c2bc9881e51d;
         this.head.y += 2.99F * local4_3_m66c2c2bc9881e51d;
         this.head.yRot = (float) (-Math.PI * 2.0 / 3.0);
         this.head.zRot = 0.0F;
         this.rightHindLeg.visible = false;
         this.leftHindLeg.visible = false;
         this.rightFrontLeg.visible = false;
         this.leftFrontLeg.visible = false;
      } else if (arg0_m66c2c2bc9881e51d.isSitting) {
         this.body.xRot = (float) (Math.PI / 6);
         this.body.y -= 7.0F * local4_3_m66c2c2bc9881e51d;
         this.body.z += 3.0F * local4_3_m66c2c2bc9881e51d;
         this.tail.xRot = (float) (Math.PI / 4);
         this.tail.z -= 1.0F * local4_3_m66c2c2bc9881e51d;
         this.head.xRot = 0.0F;
         this.head.yRot = 0.0F;
         if (arg0_m66c2c2bc9881e51d.isBaby) {
            this.head.y--;
            this.head.z -= 0.375F;
         } else {
            this.head.y -= 6.5F;
            this.head.z += 2.75F;
         }

         this.rightHindLeg.xRot = (float) (-Math.PI * 5.0 / 12.0);
         this.rightHindLeg.y += 4.0F * local4_3_m66c2c2bc9881e51d;
         this.rightHindLeg.z -= 0.25F * local4_3_m66c2c2bc9881e51d;
         this.leftHindLeg.xRot = (float) (-Math.PI * 5.0 / 12.0);
         this.leftHindLeg.y += 4.0F * local4_3_m66c2c2bc9881e51d;
         this.leftHindLeg.z -= 0.25F * local4_3_m66c2c2bc9881e51d;
         this.rightFrontLeg.xRot = (float) (-Math.PI / 12);
         this.leftFrontLeg.xRot = (float) (-Math.PI / 12);
      }

      if (!arg0_m66c2c2bc9881e51d.isSleeping && !arg0_m66c2c2bc9881e51d.isFaceplanted && !arg0_m66c2c2bc9881e51d.isCrouching) {
         this.head.xRot = arg0_m66c2c2bc9881e51d.xRot * (float) (Math.PI / 180.0);
         this.head.yRot = arg0_m66c2c2bc9881e51d.yRot * (float) (Math.PI / 180.0);
      }

      if (arg0_m66c2c2bc9881e51d.isSleeping) {
         this.head.xRot = 0.0F;
         this.head.yRot = (float) (-Math.PI * 2.0 / 3.0);
         this.head.zRot = Mth.cos(arg0_m66c2c2bc9881e51d.ageInTicks * 0.027F) / 22.0F;
      }

      if (arg0_m66c2c2bc9881e51d.isCrouching) {
         float local5_14_m66c2c2bc9881e51d = Mth.cos(arg0_m66c2c2bc9881e51d.ageInTicks) * 0.01F;
         this.body.yRot = local5_14_m66c2c2bc9881e51d;
         this.rightHindLeg.zRot = local5_14_m66c2c2bc9881e51d;
         this.leftHindLeg.zRot = local5_14_m66c2c2bc9881e51d;
         this.rightFrontLeg.zRot = local5_14_m66c2c2bc9881e51d / 2.0F;
         this.leftFrontLeg.zRot = local5_14_m66c2c2bc9881e51d / 2.0F;
      }

      if (arg0_m66c2c2bc9881e51d.isFaceplanted) {
         float local5_16_m66c2c2bc9881e51d = 0.1F;
         this.legMotionPos += 0.67F;
         this.rightHindLeg.xRot = Mth.cos(this.legMotionPos * 0.4662F) * 0.1F;
         this.leftHindLeg.xRot = Mth.cos(this.legMotionPos * 0.4662F + (float) Math.PI) * 0.1F;
         this.rightFrontLeg.xRot = Mth.cos(this.legMotionPos * 0.4662F + (float) Math.PI) * 0.1F;
         this.leftFrontLeg.xRot = Mth.cos(this.legMotionPos * 0.4662F) * 0.1F;
      }
   }

   public FoxModel(ModelPart arg0_m50d7b3e232c718c9) {
      super(arg0_m50d7b3e232c718c9);
      this.head = arg0_m50d7b3e232c718c9.getChild("head");
      this.body = arg0_m50d7b3e232c718c9.getChild("body");
      this.rightHindLeg = arg0_m50d7b3e232c718c9.getChild("right_hind_leg");
      this.leftHindLeg = arg0_m50d7b3e232c718c9.getChild("left_hind_leg");
      this.rightFrontLeg = arg0_m50d7b3e232c718c9.getChild("right_front_leg");
      this.leftFrontLeg = arg0_m50d7b3e232c718c9.getChild("left_front_leg");
      this.tail = this.body.getChild("tail");
   }
}

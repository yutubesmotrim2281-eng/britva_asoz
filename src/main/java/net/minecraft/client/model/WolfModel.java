package net.minecraft.client.model;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WolfModel extends EntityModel<WolfRenderState> {
   public static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(Set.of("head"));
   private static final String REAL_HEAD = "real_head";
   private static final String UPPER_BODY = "upper_body";
   private static final String REAL_TAIL = "real_tail";
   private final ModelPart head;
   private final ModelPart realHead;
   private final ModelPart body;
   private final ModelPart rightHindLeg;
   private final ModelPart leftHindLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart leftFrontLeg;
   private final ModelPart tail;
   private final ModelPart realTail;
   private final ModelPart upperBody;
   private static final int LEG_SIZE = 8;

   public WolfModel(ModelPart arg0_m0d5643116b0874db) {
      super(arg0_m0d5643116b0874db);
      this.head = arg0_m0d5643116b0874db.getChild("head");
      this.realHead = this.head.getChild("real_head");
      this.body = arg0_m0d5643116b0874db.getChild("body");
      this.upperBody = arg0_m0d5643116b0874db.getChild("upper_body");
      this.rightHindLeg = arg0_m0d5643116b0874db.getChild("right_hind_leg");
      this.leftHindLeg = arg0_m0d5643116b0874db.getChild("left_hind_leg");
      this.rightFrontLeg = arg0_m0d5643116b0874db.getChild("right_front_leg");
      this.leftFrontLeg = arg0_m0d5643116b0874db.getChild("left_front_leg");
      this.tail = arg0_m0d5643116b0874db.getChild("tail");
      this.realTail = this.tail.getChild("real_tail");
   }

   public void setupAnim(WolfRenderState arg0_mf48cc5b37968ddcb) {
      super.setupAnim(arg0_mf48cc5b37968ddcb);
      float local2_1_mf48cc5b37968ddcb = arg0_mf48cc5b37968ddcb.walkAnimationPos;
      float local3_2_mf48cc5b37968ddcb = arg0_mf48cc5b37968ddcb.walkAnimationSpeed;
      if (arg0_mf48cc5b37968ddcb.isAngry) {
         this.tail.yRot = 0.0F;
      } else {
         this.tail.yRot = Mth.cos(local2_1_mf48cc5b37968ddcb * 0.6662F) * 1.4F * local3_2_mf48cc5b37968ddcb;
      }

      if (arg0_mf48cc5b37968ddcb.isSitting) {
         float local4_5_mf48cc5b37968ddcb = arg0_mf48cc5b37968ddcb.ageScale;
         this.upperBody.y += 2.0F * local4_5_mf48cc5b37968ddcb;
         this.upperBody.xRot = (float) (Math.PI * 2.0 / 5.0);
         this.upperBody.yRot = 0.0F;
         this.body.y += 4.0F * local4_5_mf48cc5b37968ddcb;
         this.body.z -= 2.0F * local4_5_mf48cc5b37968ddcb;
         this.body.xRot = (float) (Math.PI / 4);
         this.tail.y += 9.0F * local4_5_mf48cc5b37968ddcb;
         this.tail.z -= 2.0F * local4_5_mf48cc5b37968ddcb;
         this.rightHindLeg.y += 6.7F * local4_5_mf48cc5b37968ddcb;
         this.rightHindLeg.z -= 5.0F * local4_5_mf48cc5b37968ddcb;
         this.rightHindLeg.xRot = (float) (Math.PI * 3.0 / 2.0);
         this.leftHindLeg.y += 6.7F * local4_5_mf48cc5b37968ddcb;
         this.leftHindLeg.z -= 5.0F * local4_5_mf48cc5b37968ddcb;
         this.leftHindLeg.xRot = (float) (Math.PI * 3.0 / 2.0);
         this.rightFrontLeg.xRot = 5.811947F;
         this.rightFrontLeg.x += 0.01F * local4_5_mf48cc5b37968ddcb;
         this.rightFrontLeg.y += 1.0F * local4_5_mf48cc5b37968ddcb;
         this.leftFrontLeg.xRot = 5.811947F;
         this.leftFrontLeg.x -= 0.01F * local4_5_mf48cc5b37968ddcb;
         this.leftFrontLeg.y += 1.0F * local4_5_mf48cc5b37968ddcb;
      } else {
         this.rightHindLeg.xRot = Mth.cos(local2_1_mf48cc5b37968ddcb * 0.6662F) * 1.4F * local3_2_mf48cc5b37968ddcb;
         this.leftHindLeg.xRot = Mth.cos(local2_1_mf48cc5b37968ddcb * 0.6662F + (float) Math.PI) * 1.4F * local3_2_mf48cc5b37968ddcb;
         this.rightFrontLeg.xRot = Mth.cos(local2_1_mf48cc5b37968ddcb * 0.6662F + (float) Math.PI) * 1.4F * local3_2_mf48cc5b37968ddcb;
         this.leftFrontLeg.xRot = Mth.cos(local2_1_mf48cc5b37968ddcb * 0.6662F) * 1.4F * local3_2_mf48cc5b37968ddcb;
      }

      this.realHead.zRot = arg0_mf48cc5b37968ddcb.headRollAngle + arg0_mf48cc5b37968ddcb.getBodyRollAngle(0.0F);
      this.upperBody.zRot = arg0_mf48cc5b37968ddcb.getBodyRollAngle(-0.08F);
      this.body.zRot = arg0_mf48cc5b37968ddcb.getBodyRollAngle(-0.16F);
      this.realTail.zRot = arg0_mf48cc5b37968ddcb.getBodyRollAngle(-0.2F);
      this.head.xRot = arg0_mf48cc5b37968ddcb.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = arg0_mf48cc5b37968ddcb.yRot * (float) (Math.PI / 180.0);
      this.tail.xRot = arg0_mf48cc5b37968ddcb.tailAngle;
   }

   public static MeshDefinition createMeshDefinition(CubeDeformation arg0_m0c43e4f9aadf2507) {
      MeshDefinition local1_1_m0c43e4f9aadf2507 = new MeshDefinition();
      PartDefinition local2_2_m0c43e4f9aadf2507 = local1_1_m0c43e4f9aadf2507.getRoot();
      float local3_3_m0c43e4f9aadf2507 = 13.5F;
      PartDefinition local4_4_m0c43e4f9aadf2507 = local2_2_m0c43e4f9aadf2507.addOrReplaceChild(
         "head", CubeListBuilder.create(), PartPose.offset(-1.0F, 13.5F, -7.0F)
      );
      local4_4_m0c43e4f9aadf2507.addOrReplaceChild(
         "real_head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-2.0F, -3.0F, -2.0F, 6.0F, 6.0F, 4.0F, arg0_m0c43e4f9aadf2507)
            .texOffs(16, 14)
            .addBox(-2.0F, -5.0F, 0.0F, 2.0F, 2.0F, 1.0F, arg0_m0c43e4f9aadf2507)
            .texOffs(16, 14)
            .addBox(2.0F, -5.0F, 0.0F, 2.0F, 2.0F, 1.0F, arg0_m0c43e4f9aadf2507)
            .texOffs(0, 10)
            .addBox(-0.5F, -0.001F, -5.0F, 3.0F, 3.0F, 4.0F, arg0_m0c43e4f9aadf2507),
         PartPose.ZERO
      );
      local2_2_m0c43e4f9aadf2507.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(18, 14).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F, arg0_m0c43e4f9aadf2507),
         PartPose.offsetAndRotation(0.0F, 14.0F, 2.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      local2_2_m0c43e4f9aadf2507.addOrReplaceChild(
         "upper_body",
         CubeListBuilder.create().texOffs(21, 0).addBox(-3.0F, -3.0F, -3.0F, 8.0F, 6.0F, 7.0F, arg0_m0c43e4f9aadf2507),
         PartPose.offsetAndRotation(-1.0F, 14.0F, -3.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      CubeListBuilder local5_5_m0c43e4f9aadf2507 = CubeListBuilder.create().texOffs(0, 18).addBox(0.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, arg0_m0c43e4f9aadf2507);
      local2_2_m0c43e4f9aadf2507.addOrReplaceChild("right_hind_leg", local5_5_m0c43e4f9aadf2507, PartPose.offset(-2.5F, 16.0F, 7.0F));
      local2_2_m0c43e4f9aadf2507.addOrReplaceChild("left_hind_leg", local5_5_m0c43e4f9aadf2507, PartPose.offset(0.5F, 16.0F, 7.0F));
      local2_2_m0c43e4f9aadf2507.addOrReplaceChild("right_front_leg", local5_5_m0c43e4f9aadf2507, PartPose.offset(-2.5F, 16.0F, -4.0F));
      local2_2_m0c43e4f9aadf2507.addOrReplaceChild("left_front_leg", local5_5_m0c43e4f9aadf2507, PartPose.offset(0.5F, 16.0F, -4.0F));
      PartDefinition local6_6_m0c43e4f9aadf2507 = local2_2_m0c43e4f9aadf2507.addOrReplaceChild(
         "tail", CubeListBuilder.create(), PartPose.offsetAndRotation(-1.0F, 12.0F, 8.0F, (float) (Math.PI / 5), 0.0F, 0.0F)
      );
      local6_6_m0c43e4f9aadf2507.addOrReplaceChild(
         "real_tail", CubeListBuilder.create().texOffs(9, 18).addBox(0.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, arg0_m0c43e4f9aadf2507), PartPose.ZERO
      );
      return local1_1_m0c43e4f9aadf2507;
   }
}

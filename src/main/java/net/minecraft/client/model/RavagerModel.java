package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.RavagerRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RavagerModel extends EntityModel<RavagerRenderState> {
   private final ModelPart head;
   private final ModelPart mouth;
   private final ModelPart rightHindLeg;
   private final ModelPart leftHindLeg;
   private final ModelPart rightFrontLeg;
   private final ModelPart leftFrontLeg;
   private final ModelPart neck;

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m19a65d58bf482d00 = new MeshDefinition();
      PartDefinition local1_1_m19a65d58bf482d00 = local0_0_m19a65d58bf482d00.getRoot();
      int local2_2_m19a65d58bf482d00 = 16;
      PartDefinition local3_3_m19a65d58bf482d00 = local1_1_m19a65d58bf482d00.addOrReplaceChild(
         "neck", CubeListBuilder.create().texOffs(68, 73).addBox(-5.0F, -1.0F, -18.0F, 10.0F, 10.0F, 18.0F), PartPose.offset(0.0F, -7.0F, 5.5F)
      );
      PartDefinition local4_4_m19a65d58bf482d00 = local3_3_m19a65d58bf482d00.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -20.0F, -14.0F, 16.0F, 20.0F, 16.0F).texOffs(0, 0).addBox(-2.0F, -6.0F, -18.0F, 4.0F, 8.0F, 4.0F),
         PartPose.offset(0.0F, 16.0F, -17.0F)
      );
      local4_4_m19a65d58bf482d00.addOrReplaceChild(
         "right_horn",
         CubeListBuilder.create().texOffs(74, 55).addBox(0.0F, -14.0F, -2.0F, 2.0F, 14.0F, 4.0F),
         PartPose.offsetAndRotation(-10.0F, -14.0F, -8.0F, 1.0995574F, 0.0F, 0.0F)
      );
      local4_4_m19a65d58bf482d00.addOrReplaceChild(
         "left_horn",
         CubeListBuilder.create().texOffs(74, 55).mirror().addBox(0.0F, -14.0F, -2.0F, 2.0F, 14.0F, 4.0F),
         PartPose.offsetAndRotation(8.0F, -14.0F, -8.0F, 1.0995574F, 0.0F, 0.0F)
      );
      local4_4_m19a65d58bf482d00.addOrReplaceChild(
         "mouth", CubeListBuilder.create().texOffs(0, 36).addBox(-8.0F, 0.0F, -16.0F, 16.0F, 3.0F, 16.0F), PartPose.offset(0.0F, -2.0F, 2.0F)
      );
      local1_1_m19a65d58bf482d00.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 55)
            .addBox(-7.0F, -10.0F, -7.0F, 14.0F, 16.0F, 20.0F)
            .texOffs(0, 91)
            .addBox(-6.0F, 6.0F, -7.0F, 12.0F, 13.0F, 18.0F),
         PartPose.offsetAndRotation(0.0F, 1.0F, 2.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      local1_1_m19a65d58bf482d00.addOrReplaceChild(
         "right_hind_leg", CubeListBuilder.create().texOffs(96, 0).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F), PartPose.offset(-8.0F, -13.0F, 18.0F)
      );
      local1_1_m19a65d58bf482d00.addOrReplaceChild(
         "left_hind_leg", CubeListBuilder.create().texOffs(96, 0).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F), PartPose.offset(8.0F, -13.0F, 18.0F)
      );
      local1_1_m19a65d58bf482d00.addOrReplaceChild(
         "right_front_leg", CubeListBuilder.create().texOffs(64, 0).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F), PartPose.offset(-8.0F, -13.0F, -5.0F)
      );
      local1_1_m19a65d58bf482d00.addOrReplaceChild(
         "left_front_leg", CubeListBuilder.create().texOffs(64, 0).mirror().addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F), PartPose.offset(8.0F, -13.0F, -5.0F)
      );
      return LayerDefinition.create(local0_0_m19a65d58bf482d00, 128, 128);
   }

   public RavagerModel(ModelPart arg0_ma81a13c5035b3643) {
      super(arg0_ma81a13c5035b3643);
      this.neck = arg0_ma81a13c5035b3643.getChild("neck");
      this.head = this.neck.getChild("head");
      this.mouth = this.head.getChild("mouth");
      this.rightHindLeg = arg0_ma81a13c5035b3643.getChild("right_hind_leg");
      this.leftHindLeg = arg0_ma81a13c5035b3643.getChild("left_hind_leg");
      this.rightFrontLeg = arg0_ma81a13c5035b3643.getChild("right_front_leg");
      this.leftFrontLeg = arg0_ma81a13c5035b3643.getChild("left_front_leg");
   }

   public void setupAnim(RavagerRenderState arg0_m70b9943d3c7f404e) {
      super.setupAnim(arg0_m70b9943d3c7f404e);
      float local2_1_m70b9943d3c7f404e = arg0_m70b9943d3c7f404e.stunnedTicksRemaining;
      float local3_2_m70b9943d3c7f404e = arg0_m70b9943d3c7f404e.attackTicksRemaining;
      int local4_3_m70b9943d3c7f404e = 10;
      if (local3_2_m70b9943d3c7f404e > 0.0F) {
         float local5_4_m70b9943d3c7f404e = Mth.triangleWave(local3_2_m70b9943d3c7f404e, 10.0F);
         float local6_5_m70b9943d3c7f404e = (1.0F + local5_4_m70b9943d3c7f404e) * 0.5F;
         float local7_6_m70b9943d3c7f404e = local6_5_m70b9943d3c7f404e * local6_5_m70b9943d3c7f404e * local6_5_m70b9943d3c7f404e * 12.0F;
         float local8_7_m70b9943d3c7f404e = local7_6_m70b9943d3c7f404e * Mth.sin(this.neck.xRot);
         this.neck.z = -6.5F + local7_6_m70b9943d3c7f404e;
         this.neck.y = -7.0F - local8_7_m70b9943d3c7f404e;
         if (local3_2_m70b9943d3c7f404e > 5.0F) {
            this.mouth.xRot = Mth.sin((-4.0F + local3_2_m70b9943d3c7f404e) / 4.0F) * (float) Math.PI * 0.4F;
         } else {
            this.mouth.xRot = (float) (Math.PI / 20) * Mth.sin((float) Math.PI * local3_2_m70b9943d3c7f404e / 10.0F);
         }
      } else {
         float local5_11_m70b9943d3c7f404e = -1.0F;
         float local6_12_m70b9943d3c7f404e = -1.0F * Mth.sin(this.neck.xRot);
         this.neck.x = 0.0F;
         this.neck.y = -7.0F - local6_12_m70b9943d3c7f404e;
         this.neck.z = 5.5F;
         boolean local7_15_m70b9943d3c7f404e = local2_1_m70b9943d3c7f404e > 0.0F;
         this.neck.xRot = local7_15_m70b9943d3c7f404e ? 0.21991149F : 0.0F;
         this.mouth.xRot = (float) Math.PI * (local7_15_m70b9943d3c7f404e ? 0.05F : 0.01F);
         if (local7_15_m70b9943d3c7f404e) {
            double local8_20_m70b9943d3c7f404e = local2_1_m70b9943d3c7f404e / 40.0;
            this.neck.x = (float)Math.sin(local8_20_m70b9943d3c7f404e * 10.0) * 3.0F;
         } else if (arg0_m70b9943d3c7f404e.roarAnimation > 0.0) {
            float local8_23_m70b9943d3c7f404e = Mth.sin(arg0_m70b9943d3c7f404e.roarAnimation * (float) Math.PI * 0.25F);
            this.mouth.xRot = (float) (Math.PI / 2) * local8_23_m70b9943d3c7f404e;
         }
      }

      this.head.xRot = arg0_m70b9943d3c7f404e.xRot * (float) (Math.PI / 180.0);
      this.head.yRot = arg0_m70b9943d3c7f404e.yRot * (float) (Math.PI / 180.0);
      float local5_25_m70b9943d3c7f404e = arg0_m70b9943d3c7f404e.walkAnimationPos;
      float local6_26_m70b9943d3c7f404e = 0.4F * arg0_m70b9943d3c7f404e.walkAnimationSpeed;
      this.rightHindLeg.xRot = Mth.cos(local5_25_m70b9943d3c7f404e * 0.6662F) * local6_26_m70b9943d3c7f404e;
      this.leftHindLeg.xRot = Mth.cos(local5_25_m70b9943d3c7f404e * 0.6662F + (float) Math.PI) * local6_26_m70b9943d3c7f404e;
      this.rightFrontLeg.xRot = Mth.cos(local5_25_m70b9943d3c7f404e * 0.6662F + (float) Math.PI) * local6_26_m70b9943d3c7f404e;
      this.leftFrontLeg.xRot = Mth.cos(local5_25_m70b9943d3c7f404e * 0.6662F) * local6_26_m70b9943d3c7f404e;
   }
}

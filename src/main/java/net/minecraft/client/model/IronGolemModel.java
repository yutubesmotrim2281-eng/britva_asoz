package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class IronGolemModel extends EntityModel<IronGolemRenderState> {
   private final ModelPart head;
   private final ModelPart rightArm;
   private final ModelPart leftArm;
   private final ModelPart rightLeg;
   private final ModelPart leftLeg;

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_maf7833cc13af5668 = new MeshDefinition();
      PartDefinition local1_1_maf7833cc13af5668 = local0_0_maf7833cc13af5668.getRoot();
      local1_1_maf7833cc13af5668.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -12.0F, -5.5F, 8.0F, 10.0F, 8.0F).texOffs(24, 0).addBox(-1.0F, -5.0F, -7.5F, 2.0F, 4.0F, 2.0F),
         PartPose.offset(0.0F, -7.0F, -2.0F)
      );
      local1_1_maf7833cc13af5668.addOrReplaceChild(
         "body",
         CubeListBuilder.create()
            .texOffs(0, 40)
            .addBox(-9.0F, -2.0F, -6.0F, 18.0F, 12.0F, 11.0F)
            .texOffs(0, 70)
            .addBox(-4.5F, 10.0F, -3.0F, 9.0F, 5.0F, 6.0F, new CubeDeformation(0.5F)),
         PartPose.offset(0.0F, -7.0F, 0.0F)
      );
      local1_1_maf7833cc13af5668.addOrReplaceChild(
         "right_arm", CubeListBuilder.create().texOffs(60, 21).addBox(-13.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F), PartPose.offset(0.0F, -7.0F, 0.0F)
      );
      local1_1_maf7833cc13af5668.addOrReplaceChild(
         "left_arm", CubeListBuilder.create().texOffs(60, 58).addBox(9.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F), PartPose.offset(0.0F, -7.0F, 0.0F)
      );
      local1_1_maf7833cc13af5668.addOrReplaceChild(
         "right_leg", CubeListBuilder.create().texOffs(37, 0).addBox(-3.5F, -3.0F, -3.0F, 6.0F, 16.0F, 5.0F), PartPose.offset(-4.0F, 11.0F, 0.0F)
      );
      local1_1_maf7833cc13af5668.addOrReplaceChild(
         "left_leg", CubeListBuilder.create().texOffs(60, 0).mirror().addBox(-3.5F, -3.0F, -3.0F, 6.0F, 16.0F, 5.0F), PartPose.offset(5.0F, 11.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_maf7833cc13af5668, 128, 128);
   }

   public IronGolemModel(ModelPart arg0_m8e8ac61079818fe7) {
      super(arg0_m8e8ac61079818fe7);
      this.head = arg0_m8e8ac61079818fe7.getChild("head");
      this.rightArm = arg0_m8e8ac61079818fe7.getChild("right_arm");
      this.leftArm = arg0_m8e8ac61079818fe7.getChild("left_arm");
      this.rightLeg = arg0_m8e8ac61079818fe7.getChild("right_leg");
      this.leftLeg = arg0_m8e8ac61079818fe7.getChild("left_leg");
   }

   public void setupAnim(IronGolemRenderState arg0_m64e1bfdf129249fa) {
      super.setupAnim(arg0_m64e1bfdf129249fa);
      float local2_1_m64e1bfdf129249fa = arg0_m64e1bfdf129249fa.attackTicksRemaining;
      float local3_2_m64e1bfdf129249fa = arg0_m64e1bfdf129249fa.walkAnimationSpeed;
      float local4_3_m64e1bfdf129249fa = arg0_m64e1bfdf129249fa.walkAnimationPos;
      if (local2_1_m64e1bfdf129249fa > 0.0F) {
         this.rightArm.xRot = -2.0F + 1.5F * Mth.triangleWave(local2_1_m64e1bfdf129249fa, 10.0F);
         this.leftArm.xRot = -2.0F + 1.5F * Mth.triangleWave(local2_1_m64e1bfdf129249fa, 10.0F);
      } else {
         int local5_5_m64e1bfdf129249fa = arg0_m64e1bfdf129249fa.offerFlowerTick;
         if (local5_5_m64e1bfdf129249fa > 0) {
            this.rightArm.xRot = -0.8F + 0.025F * Mth.triangleWave(local5_5_m64e1bfdf129249fa, 70.0F);
            this.leftArm.xRot = 0.0F;
         } else {
            this.rightArm.xRot = (-0.2F + 1.5F * Mth.triangleWave(local4_3_m64e1bfdf129249fa, 13.0F)) * local3_2_m64e1bfdf129249fa;
            this.leftArm.xRot = (-0.2F - 1.5F * Mth.triangleWave(local4_3_m64e1bfdf129249fa, 13.0F)) * local3_2_m64e1bfdf129249fa;
         }
      }

      this.head.yRot = arg0_m64e1bfdf129249fa.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = arg0_m64e1bfdf129249fa.xRot * (float) (Math.PI / 180.0);
      this.rightLeg.xRot = -1.5F * Mth.triangleWave(local4_3_m64e1bfdf129249fa, 13.0F) * local3_2_m64e1bfdf129249fa;
      this.leftLeg.xRot = 1.5F * Mth.triangleWave(local4_3_m64e1bfdf129249fa, 13.0F) * local3_2_m64e1bfdf129249fa;
      this.rightLeg.yRot = 0.0F;
      this.leftLeg.yRot = 0.0F;
   }

   public ModelPart getFlowerHoldingArm() {
      return this.rightArm;
   }
}

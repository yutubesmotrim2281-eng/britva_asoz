package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AbstractPiglinModel<S extends HumanoidRenderState> extends HumanoidModel<S> {
   private static final String LEFT_SLEEVE = "left_sleeve";
   private static final String RIGHT_SLEEVE = "right_sleeve";
   private static final String LEFT_PANTS = "left_pants";
   private static final String RIGHT_PANTS = "right_pants";
   public final ModelPart leftSleeve = this.leftArm.getChild("left_sleeve");
   public final ModelPart rightSleeve = this.rightArm.getChild("right_sleeve");
   public final ModelPart leftPants = this.leftLeg.getChild("left_pants");
   public final ModelPart rightPants = this.rightLeg.getChild("right_pants");
   public final ModelPart jacket = this.body.getChild("jacket");
   public final ModelPart rightEar = this.head.getChild("right_ear");
   public final ModelPart leftEar = this.head.getChild("left_ear");

   @Override
   public void setupAnim(S arg0_m20fb86ade06b2b7d) {
      super.setupAnim(arg0_m20fb86ade06b2b7d);
      float local2_1_m20fb86ade06b2b7d = arg0_m20fb86ade06b2b7d.walkAnimationPos;
      float local3_2_m20fb86ade06b2b7d = arg0_m20fb86ade06b2b7d.walkAnimationSpeed;
      float local4_3_m20fb86ade06b2b7d = (float) (Math.PI / 6);
      float local5_4_m20fb86ade06b2b7d = arg0_m20fb86ade06b2b7d.ageInTicks * 0.1F + local2_1_m20fb86ade06b2b7d * 0.5F;
      float local6_5_m20fb86ade06b2b7d = 0.08F + local3_2_m20fb86ade06b2b7d * 0.4F;
      this.leftEar.zRot = (float) (-Math.PI / 6) - Mth.cos(local5_4_m20fb86ade06b2b7d * 1.2F) * local6_5_m20fb86ade06b2b7d;
      this.rightEar.zRot = (float) (Math.PI / 6) + Mth.cos(local5_4_m20fb86ade06b2b7d) * local6_5_m20fb86ade06b2b7d;
   }

   public static PartDefinition addHead(CubeDeformation arg0_m63e25d9122eb8904, MeshDefinition arg1_m63e25d9122eb8904) {
      PartDefinition local2_1_m63e25d9122eb8904 = arg1_m63e25d9122eb8904.getRoot();
      PartDefinition local3_2_m63e25d9122eb8904 = local2_1_m63e25d9122eb8904.addOrReplaceChild(
         "head",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-5.0F, -8.0F, -4.0F, 10.0F, 8.0F, 8.0F, arg0_m63e25d9122eb8904)
            .texOffs(31, 1)
            .addBox(-2.0F, -4.0F, -5.0F, 4.0F, 4.0F, 1.0F, arg0_m63e25d9122eb8904)
            .texOffs(2, 4)
            .addBox(2.0F, -2.0F, -5.0F, 1.0F, 2.0F, 1.0F, arg0_m63e25d9122eb8904)
            .texOffs(2, 0)
            .addBox(-3.0F, -2.0F, -5.0F, 1.0F, 2.0F, 1.0F, arg0_m63e25d9122eb8904),
         PartPose.ZERO
      );
      local3_2_m63e25d9122eb8904.addOrReplaceChild(
         "left_ear",
         CubeListBuilder.create().texOffs(51, 6).addBox(0.0F, 0.0F, -2.0F, 1.0F, 5.0F, 4.0F, arg0_m63e25d9122eb8904),
         PartPose.offsetAndRotation(4.5F, -6.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6))
      );
      local3_2_m63e25d9122eb8904.addOrReplaceChild(
         "right_ear",
         CubeListBuilder.create().texOffs(39, 6).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 5.0F, 4.0F, arg0_m63e25d9122eb8904),
         PartPose.offsetAndRotation(-4.5F, -6.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 6))
      );
      return local3_2_m63e25d9122eb8904;
   }

   @Override
   public void setAllVisible(boolean arg0_m123c32a2b1981bf6) {
      super.setAllVisible(arg0_m123c32a2b1981bf6);
      this.leftSleeve.visible = arg0_m123c32a2b1981bf6;
      this.rightSleeve.visible = arg0_m123c32a2b1981bf6;
      this.leftPants.visible = arg0_m123c32a2b1981bf6;
      this.rightPants.visible = arg0_m123c32a2b1981bf6;
      this.jacket.visible = arg0_m123c32a2b1981bf6;
   }

   public static MeshDefinition createMesh(CubeDeformation arg0_mad3b91851f0a3ed7) {
      MeshDefinition local1_1_mad3b91851f0a3ed7 = PlayerModel.createMesh(arg0_mad3b91851f0a3ed7, false);
      PartDefinition local2_2_mad3b91851f0a3ed7 = local1_1_mad3b91851f0a3ed7.getRoot();
      local2_2_mad3b91851f0a3ed7.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, arg0_mad3b91851f0a3ed7), PartPose.ZERO
      );
      PartDefinition local3_3_mad3b91851f0a3ed7 = addHead(arg0_mad3b91851f0a3ed7, local1_1_mad3b91851f0a3ed7);
      local3_3_mad3b91851f0a3ed7.clearChild("hat");
      return local1_1_mad3b91851f0a3ed7;
   }

   public AbstractPiglinModel(ModelPart arg0_m8261fa0ad51143ff) {
      super(arg0_m8261fa0ad51143ff, RenderType::entityTranslucent);
   }
}

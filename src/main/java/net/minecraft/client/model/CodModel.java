package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CodModel extends EntityModel<LivingEntityRenderState> {
   private final ModelPart tailFin;

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m39ada241c64df8b9 = new MeshDefinition();
      PartDefinition local1_1_m39ada241c64df8b9 = local0_0_m39ada241c64df8b9.getRoot();
      int local2_2_m39ada241c64df8b9 = 22;
      local1_1_m39ada241c64df8b9.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 4.0F, 7.0F), PartPose.offset(0.0F, 22.0F, 0.0F)
      );
      local1_1_m39ada241c64df8b9.addOrReplaceChild(
         "head", CubeListBuilder.create().texOffs(11, 0).addBox(-1.0F, -2.0F, -3.0F, 2.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 22.0F, 0.0F)
      );
      local1_1_m39ada241c64df8b9.addOrReplaceChild(
         "nose", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 3.0F, 1.0F), PartPose.offset(0.0F, 22.0F, -3.0F)
      );
      local1_1_m39ada241c64df8b9.addOrReplaceChild(
         "right_fin",
         CubeListBuilder.create().texOffs(22, 1).addBox(-2.0F, 0.0F, -1.0F, 2.0F, 0.0F, 2.0F),
         PartPose.offsetAndRotation(-1.0F, 23.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 4))
      );
      local1_1_m39ada241c64df8b9.addOrReplaceChild(
         "left_fin",
         CubeListBuilder.create().texOffs(22, 4).addBox(0.0F, 0.0F, -1.0F, 2.0F, 0.0F, 2.0F),
         PartPose.offsetAndRotation(1.0F, 23.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4))
      );
      local1_1_m39ada241c64df8b9.addOrReplaceChild(
         "tail_fin", CubeListBuilder.create().texOffs(22, 3).addBox(0.0F, -2.0F, 0.0F, 0.0F, 4.0F, 4.0F), PartPose.offset(0.0F, 22.0F, 7.0F)
      );
      local1_1_m39ada241c64df8b9.addOrReplaceChild(
         "top_fin", CubeListBuilder.create().texOffs(20, -6).addBox(0.0F, -1.0F, -1.0F, 0.0F, 1.0F, 6.0F), PartPose.offset(0.0F, 20.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_m39ada241c64df8b9, 32, 32);
   }

   public void setupAnim(LivingEntityRenderState arg0_m4c99ac78f32d0362) {
      super.setupAnim(arg0_m4c99ac78f32d0362);
      float local2_3_m4c99ac78f32d0362 = arg0_m4c99ac78f32d0362.isInWater ? 1.0F : 1.5F;
      this.tailFin.yRot = -local2_3_m4c99ac78f32d0362 * 0.45F * Mth.sin(0.6F * arg0_m4c99ac78f32d0362.ageInTicks);
   }

   public CodModel(ModelPart arg0_m58e8c2febe77e7a7) {
      super(arg0_m58e8c2febe77e7a7);
      this.tailFin = arg0_m58e8c2febe77e7a7.getChild("tail_fin");
   }
}

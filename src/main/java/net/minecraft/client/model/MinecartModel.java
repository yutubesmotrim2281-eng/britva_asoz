package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MinecartModel extends EntityModel<MinecartRenderState> {
   public MinecartModel(ModelPart arg0_m323de8aed8cc9d12) {
      super(arg0_m323de8aed8cc9d12);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m60a30d2134653cc5 = new MeshDefinition();
      PartDefinition local1_1_m60a30d2134653cc5 = local0_0_m60a30d2134653cc5.getRoot();
      int local2_2_m60a30d2134653cc5 = 20;
      int local3_3_m60a30d2134653cc5 = 8;
      int local4_4_m60a30d2134653cc5 = 16;
      int local5_5_m60a30d2134653cc5 = 4;
      local1_1_m60a30d2134653cc5.addOrReplaceChild(
         "bottom",
         CubeListBuilder.create().texOffs(0, 10).addBox(-10.0F, -8.0F, -1.0F, 20.0F, 16.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, (float) (Math.PI / 2), 0.0F, 0.0F)
      );
      local1_1_m60a30d2134653cc5.addOrReplaceChild(
         "front",
         CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -9.0F, -1.0F, 16.0F, 8.0F, 2.0F),
         PartPose.offsetAndRotation(-9.0F, 4.0F, 0.0F, 0.0F, (float) (Math.PI * 3.0 / 2.0), 0.0F)
      );
      local1_1_m60a30d2134653cc5.addOrReplaceChild(
         "back",
         CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -9.0F, -1.0F, 16.0F, 8.0F, 2.0F),
         PartPose.offsetAndRotation(9.0F, 4.0F, 0.0F, 0.0F, (float) (Math.PI / 2), 0.0F)
      );
      local1_1_m60a30d2134653cc5.addOrReplaceChild(
         "left",
         CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -9.0F, -1.0F, 16.0F, 8.0F, 2.0F),
         PartPose.offsetAndRotation(0.0F, 4.0F, -7.0F, 0.0F, (float) Math.PI, 0.0F)
      );
      local1_1_m60a30d2134653cc5.addOrReplaceChild(
         "right", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -9.0F, -1.0F, 16.0F, 8.0F, 2.0F), PartPose.offset(0.0F, 4.0F, 7.0F)
      );
      return LayerDefinition.create(local0_0_m60a30d2134653cc5, 64, 32);
   }
}

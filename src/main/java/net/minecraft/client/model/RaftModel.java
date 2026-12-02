package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RaftModel extends AbstractBoatModel {
   public RaftModel(ModelPart arg0_m0f6ebd7fd8702f44) {
      super(arg0_m0f6ebd7fd8702f44);
   }

   public static LayerDefinition createChestRaftModel() {
      MeshDefinition local0_0_m77d2298e1feabbde = new MeshDefinition();
      PartDefinition local1_1_m77d2298e1feabbde = local0_0_m77d2298e1feabbde.getRoot();
      addCommonParts(local1_1_m77d2298e1feabbde);
      local1_1_m77d2298e1feabbde.addOrReplaceChild(
         "chest_bottom",
         CubeListBuilder.create().texOffs(0, 76).addBox(0.0F, 0.0F, 0.0F, 12.0F, 8.0F, 12.0F),
         PartPose.offsetAndRotation(-2.0F, -10.1F, -6.0F, 0.0F, (float) (-Math.PI / 2), 0.0F)
      );
      local1_1_m77d2298e1feabbde.addOrReplaceChild(
         "chest_lid",
         CubeListBuilder.create().texOffs(0, 59).addBox(0.0F, 0.0F, 0.0F, 12.0F, 4.0F, 12.0F),
         PartPose.offsetAndRotation(-2.0F, -14.1F, -6.0F, 0.0F, (float) (-Math.PI / 2), 0.0F)
      );
      local1_1_m77d2298e1feabbde.addOrReplaceChild(
         "chest_lock",
         CubeListBuilder.create().texOffs(0, 59).addBox(0.0F, 0.0F, 0.0F, 2.0F, 4.0F, 1.0F),
         PartPose.offsetAndRotation(-1.0F, -11.1F, -1.0F, 0.0F, (float) (-Math.PI / 2), 0.0F)
      );
      return LayerDefinition.create(local0_0_m77d2298e1feabbde, 128, 128);
   }

   public static LayerDefinition createRaftModel() {
      MeshDefinition local0_0_mca70361fbca7b084 = new MeshDefinition();
      PartDefinition local1_1_mca70361fbca7b084 = local0_0_mca70361fbca7b084.getRoot();
      addCommonParts(local1_1_mca70361fbca7b084);
      return LayerDefinition.create(local0_0_mca70361fbca7b084, 128, 64);
   }

   private static void addCommonParts(PartDefinition arg0_m5fd267793d651016) {
      arg0_m5fd267793d651016.addOrReplaceChild(
         "bottom",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-14.0F, -11.0F, -4.0F, 28.0F, 20.0F, 4.0F)
            .texOffs(0, 0)
            .addBox(-14.0F, -9.0F, -8.0F, 28.0F, 16.0F, 4.0F),
         PartPose.offsetAndRotation(0.0F, -2.1F, 1.0F, 1.5708F, 0.0F, 0.0F)
      );
      int local1_1_m5fd267793d651016 = 20;
      int local2_2_m5fd267793d651016 = 7;
      int local3_3_m5fd267793d651016 = 6;
      float local4_4_m5fd267793d651016 = -5.0F;
      arg0_m5fd267793d651016.addOrReplaceChild(
         "left_paddle",
         CubeListBuilder.create().texOffs(0, 24).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F).addBox(-1.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F),
         PartPose.offsetAndRotation(3.0F, -4.0F, 9.0F, 0.0F, 0.0F, (float) (Math.PI / 16))
      );
      arg0_m5fd267793d651016.addOrReplaceChild(
         "right_paddle",
         CubeListBuilder.create().texOffs(40, 24).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F).addBox(0.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F),
         PartPose.offsetAndRotation(3.0F, -4.0F, -9.0F, 0.0F, (float) Math.PI, (float) (Math.PI / 16))
      );
   }
}

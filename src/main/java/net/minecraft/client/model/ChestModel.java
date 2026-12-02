package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ChestModel extends Model {
   private static final String BOTTOM = "bottom";
   private static final String LID = "lid";
   private static final String LOCK = "lock";
   private final ModelPart lid;
   private final ModelPart lock;

   public void setupAnim(float arg0_m84f9d5bfc0f8a98b) {
      this.lid.xRot = -(arg0_m84f9d5bfc0f8a98b * (float) (Math.PI / 2));
      this.lock.xRot = this.lid.xRot;
   }

   public static LayerDefinition createDoubleBodyLeftLayer() {
      MeshDefinition local0_0_mfc4bc1f756af9c45 = new MeshDefinition();
      PartDefinition local1_1_mfc4bc1f756af9c45 = local0_0_mfc4bc1f756af9c45.getRoot();
      local1_1_mfc4bc1f756af9c45.addOrReplaceChild(
         "bottom", CubeListBuilder.create().texOffs(0, 19).addBox(0.0F, 0.0F, 1.0F, 15.0F, 10.0F, 14.0F), PartPose.ZERO
      );
      local1_1_mfc4bc1f756af9c45.addOrReplaceChild(
         "lid", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 15.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 9.0F, 1.0F)
      );
      local1_1_mfc4bc1f756af9c45.addOrReplaceChild(
         "lock", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -2.0F, 14.0F, 1.0F, 4.0F, 1.0F), PartPose.offset(0.0F, 9.0F, 1.0F)
      );
      return LayerDefinition.create(local0_0_mfc4bc1f756af9c45, 64, 64);
   }

   public static LayerDefinition createSingleBodyLayer() {
      MeshDefinition local0_0_m244e46bbf174384f = new MeshDefinition();
      PartDefinition local1_1_m244e46bbf174384f = local0_0_m244e46bbf174384f.getRoot();
      local1_1_m244e46bbf174384f.addOrReplaceChild(
         "bottom", CubeListBuilder.create().texOffs(0, 19).addBox(1.0F, 0.0F, 1.0F, 14.0F, 10.0F, 14.0F), PartPose.ZERO
      );
      local1_1_m244e46bbf174384f.addOrReplaceChild(
         "lid", CubeListBuilder.create().texOffs(0, 0).addBox(1.0F, 0.0F, 0.0F, 14.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 9.0F, 1.0F)
      );
      local1_1_m244e46bbf174384f.addOrReplaceChild(
         "lock", CubeListBuilder.create().texOffs(0, 0).addBox(7.0F, -2.0F, 14.0F, 2.0F, 4.0F, 1.0F), PartPose.offset(0.0F, 9.0F, 1.0F)
      );
      return LayerDefinition.create(local0_0_m244e46bbf174384f, 64, 64);
   }

   public static LayerDefinition createDoubleBodyRightLayer() {
      MeshDefinition local0_0_mde675cde0f68ff64 = new MeshDefinition();
      PartDefinition local1_1_mde675cde0f68ff64 = local0_0_mde675cde0f68ff64.getRoot();
      local1_1_mde675cde0f68ff64.addOrReplaceChild(
         "bottom", CubeListBuilder.create().texOffs(0, 19).addBox(1.0F, 0.0F, 1.0F, 15.0F, 10.0F, 14.0F), PartPose.ZERO
      );
      local1_1_mde675cde0f68ff64.addOrReplaceChild(
         "lid", CubeListBuilder.create().texOffs(0, 0).addBox(1.0F, 0.0F, 0.0F, 15.0F, 5.0F, 14.0F), PartPose.offset(0.0F, 9.0F, 1.0F)
      );
      local1_1_mde675cde0f68ff64.addOrReplaceChild(
         "lock", CubeListBuilder.create().texOffs(0, 0).addBox(15.0F, -2.0F, 14.0F, 1.0F, 4.0F, 1.0F), PartPose.offset(0.0F, 9.0F, 1.0F)
      );
      return LayerDefinition.create(local0_0_mde675cde0f68ff64, 64, 64);
   }

   public ChestModel(ModelPart arg0_m9a9fd528c4909a01) {
      super(arg0_m9a9fd528c4909a01, RenderType::entitySolid);
      this.lid = arg0_m9a9fd528c4909a01.getChild("lid");
      this.lock = arg0_m9a9fd528c4909a01.getChild("lock");
   }
}

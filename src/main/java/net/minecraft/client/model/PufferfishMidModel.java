package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class PufferfishMidModel extends EntityModel<EntityRenderState> {
   private final ModelPart leftBlueFin;
   private final ModelPart rightBlueFin;

   public PufferfishMidModel(ModelPart arg0_m4b6a555f73673307) {
      super(arg0_m4b6a555f73673307);
      this.leftBlueFin = arg0_m4b6a555f73673307.getChild("left_blue_fin");
      this.rightBlueFin = arg0_m4b6a555f73673307.getChild("right_blue_fin");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m046295e6615c3552 = new MeshDefinition();
      PartDefinition local1_1_m046295e6615c3552 = local0_0_m046295e6615c3552.getRoot();
      int local2_2_m046295e6615c3552 = 22;
      local1_1_m046295e6615c3552.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(12, 22).addBox(-2.5F, -5.0F, -2.5F, 5.0F, 5.0F, 5.0F), PartPose.offset(0.0F, 22.0F, 0.0F)
      );
      local1_1_m046295e6615c3552.addOrReplaceChild(
         "right_blue_fin", CubeListBuilder.create().texOffs(24, 0).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 0.0F, 2.0F), PartPose.offset(-2.5F, 18.0F, -1.5F)
      );
      local1_1_m046295e6615c3552.addOrReplaceChild(
         "left_blue_fin", CubeListBuilder.create().texOffs(24, 3).addBox(0.0F, 0.0F, 0.0F, 2.0F, 0.0F, 2.0F), PartPose.offset(2.5F, 18.0F, -1.5F)
      );
      local1_1_m046295e6615c3552.addOrReplaceChild(
         "top_front_fin",
         CubeListBuilder.create().texOffs(19, 17).addBox(-2.5F, -1.0F, 0.0F, 5.0F, 1.0F, 0.0F),
         PartPose.offsetAndRotation(0.0F, 17.0F, -2.5F, (float) (Math.PI / 4), 0.0F, 0.0F)
      );
      local1_1_m046295e6615c3552.addOrReplaceChild(
         "top_back_fin",
         CubeListBuilder.create().texOffs(11, 17).addBox(-2.5F, -1.0F, 0.0F, 5.0F, 1.0F, 0.0F),
         PartPose.offsetAndRotation(0.0F, 17.0F, 2.5F, (float) (-Math.PI / 4), 0.0F, 0.0F)
      );
      local1_1_m046295e6615c3552.addOrReplaceChild(
         "right_front_fin",
         CubeListBuilder.create().texOffs(5, 17).addBox(-1.0F, -5.0F, 0.0F, 1.0F, 5.0F, 0.0F),
         PartPose.offsetAndRotation(-2.5F, 22.0F, -2.5F, 0.0F, (float) (-Math.PI / 4), 0.0F)
      );
      local1_1_m046295e6615c3552.addOrReplaceChild(
         "right_back_fin",
         CubeListBuilder.create().texOffs(9, 17).addBox(-1.0F, -5.0F, 0.0F, 1.0F, 5.0F, 0.0F),
         PartPose.offsetAndRotation(-2.5F, 22.0F, 2.5F, 0.0F, (float) (Math.PI / 4), 0.0F)
      );
      local1_1_m046295e6615c3552.addOrReplaceChild(
         "left_back_fin",
         CubeListBuilder.create().texOffs(1, 17).addBox(0.0F, -5.0F, 0.0F, 1.0F, 5.0F, 0.0F),
         PartPose.offsetAndRotation(2.5F, 22.0F, 2.5F, 0.0F, (float) (-Math.PI / 4), 0.0F)
      );
      local1_1_m046295e6615c3552.addOrReplaceChild(
         "left_front_fin",
         CubeListBuilder.create().texOffs(1, 17).addBox(0.0F, -5.0F, 0.0F, 1.0F, 5.0F, 0.0F),
         PartPose.offsetAndRotation(2.5F, 22.0F, -2.5F, 0.0F, (float) (Math.PI / 4), 0.0F)
      );
      local1_1_m046295e6615c3552.addOrReplaceChild(
         "bottom_back_fin",
         CubeListBuilder.create().texOffs(18, 20).addBox(0.0F, 0.0F, 0.0F, 5.0F, 1.0F, 0.0F),
         PartPose.offsetAndRotation(-2.5F, 22.0F, 2.5F, (float) (Math.PI / 4), 0.0F, 0.0F)
      );
      local1_1_m046295e6615c3552.addOrReplaceChild(
         "bottom_front_fin",
         CubeListBuilder.create().texOffs(17, 19).addBox(-2.5F, 0.0F, 0.0F, 5.0F, 1.0F, 1.0F),
         PartPose.offsetAndRotation(0.0F, 22.0F, -2.5F, (float) (-Math.PI / 4), 0.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_m046295e6615c3552, 32, 32);
   }

   @Override
   public void setupAnim(EntityRenderState arg0_m7c3d90e6d0a1b340) {
      super.setupAnim(arg0_m7c3d90e6d0a1b340);
      this.rightBlueFin.zRot = -0.2F + 0.4F * Mth.sin(arg0_m7c3d90e6d0a1b340.ageInTicks * 0.2F);
      this.leftBlueFin.zRot = 0.2F - 0.4F * Mth.sin(arg0_m7c3d90e6d0a1b340.ageInTicks * 0.2F);
   }
}

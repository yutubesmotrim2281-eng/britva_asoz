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
public class PufferfishSmallModel extends EntityModel<EntityRenderState> {
   private final ModelPart leftFin;
   private final ModelPart rightFin;

   @Override
   public void setupAnim(EntityRenderState arg0_m92b2212bad7a3754) {
      super.setupAnim(arg0_m92b2212bad7a3754);
      this.rightFin.zRot = -0.2F + 0.4F * Mth.sin(arg0_m92b2212bad7a3754.ageInTicks * 0.2F);
      this.leftFin.zRot = 0.2F - 0.4F * Mth.sin(arg0_m92b2212bad7a3754.ageInTicks * 0.2F);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_me92d5b84729a4291 = new MeshDefinition();
      PartDefinition local1_1_me92d5b84729a4291 = local0_0_me92d5b84729a4291.getRoot();
      int local2_2_me92d5b84729a4291 = 23;
      local1_1_me92d5b84729a4291.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 23.0F, 0.0F)
      );
      local1_1_me92d5b84729a4291.addOrReplaceChild(
         "right_eye", CubeListBuilder.create().texOffs(24, 6).addBox(-1.5F, 0.0F, -1.5F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 20.0F, 0.0F)
      );
      local1_1_me92d5b84729a4291.addOrReplaceChild(
         "left_eye", CubeListBuilder.create().texOffs(28, 6).addBox(0.5F, 0.0F, -1.5F, 1.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 20.0F, 0.0F)
      );
      local1_1_me92d5b84729a4291.addOrReplaceChild(
         "back_fin", CubeListBuilder.create().texOffs(-3, 0).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 0.0F, 3.0F), PartPose.offset(0.0F, 22.0F, 1.5F)
      );
      local1_1_me92d5b84729a4291.addOrReplaceChild(
         "right_fin", CubeListBuilder.create().texOffs(25, 0).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 0.0F, 2.0F), PartPose.offset(-1.5F, 22.0F, -1.5F)
      );
      local1_1_me92d5b84729a4291.addOrReplaceChild(
         "left_fin", CubeListBuilder.create().texOffs(25, 0).addBox(0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 2.0F), PartPose.offset(1.5F, 22.0F, -1.5F)
      );
      return LayerDefinition.create(local0_0_me92d5b84729a4291, 32, 32);
   }

   public PufferfishSmallModel(ModelPart arg0_m999f125ddb7f8ec8) {
      super(arg0_m999f125ddb7f8ec8);
      this.leftFin = arg0_m999f125ddb7f8ec8.getChild("left_fin");
      this.rightFin = arg0_m999f125ddb7f8ec8.getChild("right_fin");
   }
}

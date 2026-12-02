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
public class PufferfishBigModel extends EntityModel<EntityRenderState> {
   private final ModelPart leftBlueFin;
   private final ModelPart rightBlueFin;

   @Override
   public void setupAnim(EntityRenderState arg0_me63ea7c40b50a737) {
      super.setupAnim(arg0_me63ea7c40b50a737);
      this.rightBlueFin.zRot = -0.2F + 0.4F * Mth.sin(arg0_me63ea7c40b50a737.ageInTicks * 0.2F);
      this.leftBlueFin.zRot = 0.2F - 0.4F * Mth.sin(arg0_me63ea7c40b50a737.ageInTicks * 0.2F);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m2fccc9e8b1c8bd48 = new MeshDefinition();
      PartDefinition local1_1_m2fccc9e8b1c8bd48 = local0_0_m2fccc9e8b1c8bd48.getRoot();
      int local2_2_m2fccc9e8b1c8bd48 = 22;
      local1_1_m2fccc9e8b1c8bd48.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offset(0.0F, 22.0F, 0.0F)
      );
      local1_1_m2fccc9e8b1c8bd48.addOrReplaceChild(
         "right_blue_fin", CubeListBuilder.create().texOffs(24, 0).addBox(-2.0F, 0.0F, -1.0F, 2.0F, 1.0F, 2.0F), PartPose.offset(-4.0F, 15.0F, -2.0F)
      );
      local1_1_m2fccc9e8b1c8bd48.addOrReplaceChild(
         "left_blue_fin", CubeListBuilder.create().texOffs(24, 3).addBox(0.0F, 0.0F, -1.0F, 2.0F, 1.0F, 2.0F), PartPose.offset(4.0F, 15.0F, -2.0F)
      );
      local1_1_m2fccc9e8b1c8bd48.addOrReplaceChild(
         "top_front_fin",
         CubeListBuilder.create().texOffs(15, 17).addBox(-4.0F, -1.0F, 0.0F, 8.0F, 1.0F, 0.0F),
         PartPose.offsetAndRotation(0.0F, 14.0F, -4.0F, (float) (Math.PI / 4), 0.0F, 0.0F)
      );
      local1_1_m2fccc9e8b1c8bd48.addOrReplaceChild(
         "top_middle_fin", CubeListBuilder.create().texOffs(14, 16).addBox(-4.0F, -1.0F, 0.0F, 8.0F, 1.0F, 1.0F), PartPose.offset(0.0F, 14.0F, 0.0F)
      );
      local1_1_m2fccc9e8b1c8bd48.addOrReplaceChild(
         "top_back_fin",
         CubeListBuilder.create().texOffs(23, 18).addBox(-4.0F, -1.0F, 0.0F, 8.0F, 1.0F, 0.0F),
         PartPose.offsetAndRotation(0.0F, 14.0F, 4.0F, (float) (-Math.PI / 4), 0.0F, 0.0F)
      );
      local1_1_m2fccc9e8b1c8bd48.addOrReplaceChild(
         "right_front_fin",
         CubeListBuilder.create().texOffs(5, 17).addBox(-1.0F, -8.0F, 0.0F, 1.0F, 8.0F, 0.0F),
         PartPose.offsetAndRotation(-4.0F, 22.0F, -4.0F, 0.0F, (float) (-Math.PI / 4), 0.0F)
      );
      local1_1_m2fccc9e8b1c8bd48.addOrReplaceChild(
         "left_front_fin",
         CubeListBuilder.create().texOffs(1, 17).addBox(0.0F, -8.0F, 0.0F, 1.0F, 8.0F, 0.0F),
         PartPose.offsetAndRotation(4.0F, 22.0F, -4.0F, 0.0F, (float) (Math.PI / 4), 0.0F)
      );
      local1_1_m2fccc9e8b1c8bd48.addOrReplaceChild(
         "bottom_front_fin",
         CubeListBuilder.create().texOffs(15, 20).addBox(-4.0F, 0.0F, 0.0F, 8.0F, 1.0F, 0.0F),
         PartPose.offsetAndRotation(0.0F, 22.0F, -4.0F, (float) (-Math.PI / 4), 0.0F, 0.0F)
      );
      local1_1_m2fccc9e8b1c8bd48.addOrReplaceChild(
         "bottom_middle_fin", CubeListBuilder.create().texOffs(15, 20).addBox(-4.0F, 0.0F, 0.0F, 8.0F, 1.0F, 0.0F), PartPose.offset(0.0F, 22.0F, 0.0F)
      );
      local1_1_m2fccc9e8b1c8bd48.addOrReplaceChild(
         "bottom_back_fin",
         CubeListBuilder.create().texOffs(15, 20).addBox(-4.0F, 0.0F, 0.0F, 8.0F, 1.0F, 0.0F),
         PartPose.offsetAndRotation(0.0F, 22.0F, 4.0F, (float) (Math.PI / 4), 0.0F, 0.0F)
      );
      local1_1_m2fccc9e8b1c8bd48.addOrReplaceChild(
         "right_back_fin",
         CubeListBuilder.create().texOffs(9, 17).addBox(-1.0F, -8.0F, 0.0F, 1.0F, 8.0F, 0.0F),
         PartPose.offsetAndRotation(-4.0F, 22.0F, 4.0F, 0.0F, (float) (Math.PI / 4), 0.0F)
      );
      local1_1_m2fccc9e8b1c8bd48.addOrReplaceChild(
         "left_back_fin",
         CubeListBuilder.create().texOffs(9, 17).addBox(0.0F, -8.0F, 0.0F, 1.0F, 8.0F, 0.0F),
         PartPose.offsetAndRotation(4.0F, 22.0F, 4.0F, 0.0F, (float) (-Math.PI / 4), 0.0F)
      );
      return LayerDefinition.create(local0_0_m2fccc9e8b1c8bd48, 32, 32);
   }

   public PufferfishBigModel(ModelPart arg0_md52f0e64aec89633) {
      super(arg0_md52f0e64aec89633);
      this.leftBlueFin = arg0_md52f0e64aec89633.getChild("left_blue_fin");
      this.rightBlueFin = arg0_md52f0e64aec89633.getChild("right_blue_fin");
   }
}

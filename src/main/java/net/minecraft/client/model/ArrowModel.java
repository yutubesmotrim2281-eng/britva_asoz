package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ArrowModel extends EntityModel<ArrowRenderState> {
   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_mb29b1454f8f30458 = new MeshDefinition();
      PartDefinition local1_1_mb29b1454f8f30458 = local0_0_mb29b1454f8f30458.getRoot();
      local1_1_mb29b1454f8f30458.addOrReplaceChild(
         "back",
         CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -2.5F, -2.5F, 0.0F, 5.0F, 5.0F),
         PartPose.offsetAndRotation(-11.0F, 0.0F, 0.0F, (float) (Math.PI / 4), 0.0F, 0.0F).withScale(0.8F)
      );
      CubeListBuilder local2_2_mb29b1454f8f30458 = CubeListBuilder.create()
         .texOffs(0, 0)
         .addBox(-12.0F, -2.0F, 0.0F, 16.0F, 4.0F, 0.0F, CubeDeformation.NONE, 1.0F, 0.8F);
      local1_1_mb29b1454f8f30458.addOrReplaceChild("cross_1", local2_2_mb29b1454f8f30458, PartPose.rotation((float) (Math.PI / 4), 0.0F, 0.0F));
      local1_1_mb29b1454f8f30458.addOrReplaceChild("cross_2", local2_2_mb29b1454f8f30458, PartPose.rotation((float) (Math.PI * 3.0 / 4.0), 0.0F, 0.0F));
      return LayerDefinition.create(local0_0_mb29b1454f8f30458.transformed(arg0_m8813e6046cf1380e -> arg0_m8813e6046cf1380e.scaled(0.9F)), 32, 32);
   }

   public ArrowModel(ModelPart arg0_me7de34b744597e7b) {
      super(arg0_me7de34b744597e7b, RenderType::entityCutout);
   }

   public void setupAnim(ArrowRenderState arg0_m00a8e5f204111ef8) {
      super.setupAnim(arg0_m00a8e5f204111ef8);
      if (arg0_m00a8e5f204111ef8.shake > 0.0F) {
         float local2_1_m00a8e5f204111ef8 = -Mth.sin(arg0_m00a8e5f204111ef8.shake * 3.0F) * arg0_m00a8e5f204111ef8.shake;
         this.root.zRot += local2_1_m00a8e5f204111ef8 * (float) (Math.PI / 180.0);
      }
   }
}

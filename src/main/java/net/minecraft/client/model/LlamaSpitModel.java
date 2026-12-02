package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LlamaSpitModel extends EntityModel<EntityRenderState> {
   private static final String MAIN = "main";

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_md2785bcabddc8fee = new MeshDefinition();
      PartDefinition local1_1_md2785bcabddc8fee = local0_0_md2785bcabddc8fee.getRoot();
      int local2_2_md2785bcabddc8fee = 2;
      local1_1_md2785bcabddc8fee.addOrReplaceChild(
         "main",
         CubeListBuilder.create()
            .texOffs(0, 0)
            .addBox(-4.0F, 0.0F, 0.0F, 2.0F, 2.0F, 2.0F)
            .addBox(0.0F, -4.0F, 0.0F, 2.0F, 2.0F, 2.0F)
            .addBox(0.0F, 0.0F, -4.0F, 2.0F, 2.0F, 2.0F)
            .addBox(0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 2.0F)
            .addBox(2.0F, 0.0F, 0.0F, 2.0F, 2.0F, 2.0F)
            .addBox(0.0F, 2.0F, 0.0F, 2.0F, 2.0F, 2.0F)
            .addBox(0.0F, 0.0F, 2.0F, 2.0F, 2.0F, 2.0F),
         PartPose.ZERO
      );
      return LayerDefinition.create(local0_0_md2785bcabddc8fee, 64, 32);
   }

   public LlamaSpitModel(ModelPart arg0_m4c715316015c1e81) {
      super(arg0_m4c715316015c1e81);
   }
}

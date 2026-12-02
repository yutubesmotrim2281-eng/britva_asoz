package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TadpoleModel extends EntityModel<LivingEntityRenderState> {
   private final ModelPart tail;

   public TadpoleModel(ModelPart arg0_m2f64d75fcc758495) {
      super(arg0_m2f64d75fcc758495, RenderType::entityCutoutNoCull);
      this.tail = arg0_m2f64d75fcc758495.getChild("tail");
   }

   public void setupAnim(LivingEntityRenderState arg0_m47412e3c626ddd88) {
      super.setupAnim(arg0_m47412e3c626ddd88);
      float local2_3_m47412e3c626ddd88 = arg0_m47412e3c626ddd88.isInWater ? 1.0F : 1.5F;
      this.tail.yRot = -local2_3_m47412e3c626ddd88 * 0.25F * Mth.sin(0.3F * arg0_m47412e3c626ddd88.ageInTicks);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_mbe2c7f5539c6c1b5 = new MeshDefinition();
      PartDefinition local1_1_mbe2c7f5539c6c1b5 = local0_0_mbe2c7f5539c6c1b5.getRoot();
      float local2_2_mbe2c7f5539c6c1b5 = 0.0F;
      float local3_3_mbe2c7f5539c6c1b5 = 22.0F;
      float local4_4_mbe2c7f5539c6c1b5 = -3.0F;
      local1_1_mbe2c7f5539c6c1b5.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.0F, 0.0F, 3.0F, 2.0F, 3.0F), PartPose.offset(0.0F, 22.0F, -3.0F)
      );
      local1_1_mbe2c7f5539c6c1b5.addOrReplaceChild(
         "tail", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 7.0F), PartPose.offset(0.0F, 22.0F, 0.0F)
      );
      return LayerDefinition.create(local0_0_mbe2c7f5539c6c1b5, 16, 16);
   }
}

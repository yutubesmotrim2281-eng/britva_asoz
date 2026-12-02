package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.TropicalFishRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TropicalFishModelA extends EntityModel<TropicalFishRenderState> {
   private final ModelPart tail;

   public static LayerDefinition createBodyLayer(CubeDeformation arg0_m66bdb96d4daf2b27) {
      MeshDefinition local1_1_m66bdb96d4daf2b27 = new MeshDefinition();
      PartDefinition local2_2_m66bdb96d4daf2b27 = local1_1_m66bdb96d4daf2b27.getRoot();
      int local3_3_m66bdb96d4daf2b27 = 22;
      local2_2_m66bdb96d4daf2b27.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.5F, -3.0F, 2.0F, 3.0F, 6.0F, arg0_m66bdb96d4daf2b27),
         PartPose.offset(0.0F, 22.0F, 0.0F)
      );
      local2_2_m66bdb96d4daf2b27.addOrReplaceChild(
         "tail",
         CubeListBuilder.create().texOffs(22, -6).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 6.0F, arg0_m66bdb96d4daf2b27),
         PartPose.offset(0.0F, 22.0F, 3.0F)
      );
      local2_2_m66bdb96d4daf2b27.addOrReplaceChild(
         "right_fin",
         CubeListBuilder.create().texOffs(2, 16).addBox(-2.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, arg0_m66bdb96d4daf2b27),
         PartPose.offsetAndRotation(-1.0F, 22.5F, 0.0F, 0.0F, (float) (Math.PI / 4), 0.0F)
      );
      local2_2_m66bdb96d4daf2b27.addOrReplaceChild(
         "left_fin",
         CubeListBuilder.create().texOffs(2, 12).addBox(0.0F, -1.0F, 0.0F, 2.0F, 2.0F, 0.0F, arg0_m66bdb96d4daf2b27),
         PartPose.offsetAndRotation(1.0F, 22.5F, 0.0F, 0.0F, (float) (-Math.PI / 4), 0.0F)
      );
      local2_2_m66bdb96d4daf2b27.addOrReplaceChild(
         "top_fin",
         CubeListBuilder.create().texOffs(10, -5).addBox(0.0F, -3.0F, 0.0F, 0.0F, 3.0F, 6.0F, arg0_m66bdb96d4daf2b27),
         PartPose.offset(0.0F, 20.5F, -3.0F)
      );
      return LayerDefinition.create(local1_1_m66bdb96d4daf2b27, 32, 32);
   }

   public void setupAnim(TropicalFishRenderState arg0_m7d291829ae542276) {
      super.setupAnim(arg0_m7d291829ae542276);
      float local2_3_m7d291829ae542276 = arg0_m7d291829ae542276.isInWater ? 1.0F : 1.5F;
      this.tail.yRot = -local2_3_m7d291829ae542276 * 0.45F * Mth.sin(0.6F * arg0_m7d291829ae542276.ageInTicks);
   }

   public TropicalFishModelA(ModelPart arg0_m3c89ed5f956df01f) {
      super(arg0_m3c89ed5f956df01f);
      this.tail = arg0_m3c89ed5f956df01f.getChild("tail");
   }
}

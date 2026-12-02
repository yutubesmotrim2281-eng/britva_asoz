package net.minecraft.client.model;

import java.util.Arrays;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LavaSlimeModel extends EntityModel<SlimeRenderState> {
   private static final int SEGMENT_COUNT = 8;
   private final ModelPart[] bodyCubes = new ModelPart[8];

   public LavaSlimeModel(ModelPart arg0_m62bb0a4a7ccb6081) {
      super(arg0_m62bb0a4a7ccb6081);
      Arrays.setAll(this.bodyCubes, arg1_m21a2029758d0928f -> arg0_m62bb0a4a7ccb6081.getChild(getSegmentName(arg1_m21a2029758d0928f)));
   }

   public void setupAnim(SlimeRenderState arg0_m39aff5426c595602) {
      super.setupAnim(arg0_m39aff5426c595602);
      float local2_1_m39aff5426c595602 = Math.max(0.0F, arg0_m39aff5426c595602.squish);

      for (int local3_2_m39aff5426c595602 = 0; local3_2_m39aff5426c595602 < this.bodyCubes.length; local3_2_m39aff5426c595602++) {
         this.bodyCubes[local3_2_m39aff5426c595602].y = -(4 - local3_2_m39aff5426c595602) * local2_1_m39aff5426c595602 * 1.7F;
      }
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_mb4ab55607e7d1a03 = new MeshDefinition();
      PartDefinition local1_1_mb4ab55607e7d1a03 = local0_0_mb4ab55607e7d1a03.getRoot();

      for (int local2_2_mb4ab55607e7d1a03 = 0; local2_2_mb4ab55607e7d1a03 < 8; local2_2_mb4ab55607e7d1a03++) {
         int local3_3_mb4ab55607e7d1a03 = 0;
         int local4_4_mb4ab55607e7d1a03 = 0;
         if (local2_2_mb4ab55607e7d1a03 > 0 && local2_2_mb4ab55607e7d1a03 < 4) {
            local4_4_mb4ab55607e7d1a03 += 9 * local2_2_mb4ab55607e7d1a03;
         } else if (local2_2_mb4ab55607e7d1a03 > 3) {
            local3_3_mb4ab55607e7d1a03 = 32;
            local4_4_mb4ab55607e7d1a03 += 9 * local2_2_mb4ab55607e7d1a03 - 36;
         }

         local1_1_mb4ab55607e7d1a03.addOrReplaceChild(
            getSegmentName(local2_2_mb4ab55607e7d1a03),
            CubeListBuilder.create()
               .texOffs(local3_3_mb4ab55607e7d1a03, local4_4_mb4ab55607e7d1a03)
               .addBox(-4.0F, 16 + local2_2_mb4ab55607e7d1a03, -4.0F, 8.0F, 1.0F, 8.0F),
            PartPose.ZERO
         );
      }

      local1_1_mb4ab55607e7d1a03.addOrReplaceChild(
         "inside_cube", CubeListBuilder.create().texOffs(24, 40).addBox(-2.0F, 18.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.ZERO
      );
      return LayerDefinition.create(local0_0_mb4ab55607e7d1a03, 64, 64);
   }

   private static String getSegmentName(int arg0_m6bc286b2c096fc0c) {
      return "cube" + arg0_m6bc286b2c096fc0c;
   }
}

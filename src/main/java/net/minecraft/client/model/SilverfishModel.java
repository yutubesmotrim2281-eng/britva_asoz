package net.minecraft.client.model;

import java.util.Arrays;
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
public class SilverfishModel extends EntityModel<EntityRenderState> {
   private static final int BODY_COUNT = 7;
   private final ModelPart[] bodyParts = new ModelPart[7];
   private final ModelPart[] bodyLayers = new ModelPart[3];
   private static final int[][] BODY_SIZES = new int[][]{{3, 2, 2}, {4, 3, 2}, {6, 4, 3}, {3, 3, 3}, {2, 2, 3}, {2, 1, 2}, {1, 1, 2}};
   private static final int[][] BODY_TEXS = new int[][]{{0, 0}, {0, 4}, {0, 9}, {0, 16}, {0, 22}, {11, 0}, {13, 4}};

   private static String getSegmentName(int arg0_mb03b855adf1da3c2) {
      return "segment" + arg0_mb03b855adf1da3c2;
   }

   public SilverfishModel(ModelPart arg0_m1c554de55c8554a0) {
      super(arg0_m1c554de55c8554a0);
      Arrays.setAll(this.bodyParts, arg1_m4a57e1d47233a6ac -> arg0_m1c554de55c8554a0.getChild(getSegmentName(arg1_m4a57e1d47233a6ac)));
      Arrays.setAll(this.bodyLayers, arg1_mc25b2b0748892725 -> arg0_m1c554de55c8554a0.getChild(getLayerName(arg1_mc25b2b0748892725)));
   }

   private static String getLayerName(int arg0_me4b3b3e54687dd32) {
      return "layer" + arg0_me4b3b3e54687dd32;
   }

   @Override
   public void setupAnim(EntityRenderState arg0_mb2afeab7d6902d59) {
      super.setupAnim(arg0_mb2afeab7d6902d59);

      for (int local2_1_mb2afeab7d6902d59 = 0; local2_1_mb2afeab7d6902d59 < this.bodyParts.length; local2_1_mb2afeab7d6902d59++) {
         this.bodyParts[local2_1_mb2afeab7d6902d59].yRot = Mth.cos(
               arg0_mb2afeab7d6902d59.ageInTicks * 0.9F + local2_1_mb2afeab7d6902d59 * 0.15F * (float) Math.PI
            )
            * (float) Math.PI
            * 0.05F
            * (1 + Math.abs(local2_1_mb2afeab7d6902d59 - 2));
         this.bodyParts[local2_1_mb2afeab7d6902d59].x = Mth.sin(arg0_mb2afeab7d6902d59.ageInTicks * 0.9F + local2_1_mb2afeab7d6902d59 * 0.15F * (float) Math.PI)
            * (float) Math.PI
            * 0.2F
            * Math.abs(local2_1_mb2afeab7d6902d59 - 2);
      }

      this.bodyLayers[0].yRot = this.bodyParts[2].yRot;
      this.bodyLayers[1].yRot = this.bodyParts[4].yRot;
      this.bodyLayers[1].x = this.bodyParts[4].x;
      this.bodyLayers[2].yRot = this.bodyParts[1].yRot;
      this.bodyLayers[2].x = this.bodyParts[1].x;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m9810e0dc3ab702ce = new MeshDefinition();
      PartDefinition local1_1_m9810e0dc3ab702ce = local0_0_m9810e0dc3ab702ce.getRoot();
      float[] local2_2_m9810e0dc3ab702ce = new float[7];
      float local3_3_m9810e0dc3ab702ce = -3.5F;

      for (int local4_4_m9810e0dc3ab702ce = 0; local4_4_m9810e0dc3ab702ce < 7; local4_4_m9810e0dc3ab702ce++) {
         local1_1_m9810e0dc3ab702ce.addOrReplaceChild(
            getSegmentName(local4_4_m9810e0dc3ab702ce),
            CubeListBuilder.create()
               .texOffs(BODY_TEXS[local4_4_m9810e0dc3ab702ce][0], BODY_TEXS[local4_4_m9810e0dc3ab702ce][1])
               .addBox(
                  BODY_SIZES[local4_4_m9810e0dc3ab702ce][0] * -0.5F,
                  0.0F,
                  BODY_SIZES[local4_4_m9810e0dc3ab702ce][2] * -0.5F,
                  BODY_SIZES[local4_4_m9810e0dc3ab702ce][0],
                  BODY_SIZES[local4_4_m9810e0dc3ab702ce][1],
                  BODY_SIZES[local4_4_m9810e0dc3ab702ce][2]
               ),
            PartPose.offset(0.0F, 24 - BODY_SIZES[local4_4_m9810e0dc3ab702ce][1], local3_3_m9810e0dc3ab702ce)
         );
         local2_2_m9810e0dc3ab702ce[local4_4_m9810e0dc3ab702ce] = local3_3_m9810e0dc3ab702ce;
         if (local4_4_m9810e0dc3ab702ce < 6) {
            local3_3_m9810e0dc3ab702ce += (BODY_SIZES[local4_4_m9810e0dc3ab702ce][2] + BODY_SIZES[local4_4_m9810e0dc3ab702ce + 1][2]) * 0.5F;
         }
      }

      local1_1_m9810e0dc3ab702ce.addOrReplaceChild(
         getLayerName(0),
         CubeListBuilder.create().texOffs(20, 0).addBox(-5.0F, 0.0F, BODY_SIZES[2][2] * -0.5F, 10.0F, 8.0F, BODY_SIZES[2][2]),
         PartPose.offset(0.0F, 16.0F, local2_2_m9810e0dc3ab702ce[2])
      );
      local1_1_m9810e0dc3ab702ce.addOrReplaceChild(
         getLayerName(1),
         CubeListBuilder.create().texOffs(20, 11).addBox(-3.0F, 0.0F, BODY_SIZES[4][2] * -0.5F, 6.0F, 4.0F, BODY_SIZES[4][2]),
         PartPose.offset(0.0F, 20.0F, local2_2_m9810e0dc3ab702ce[4])
      );
      local1_1_m9810e0dc3ab702ce.addOrReplaceChild(
         getLayerName(2),
         CubeListBuilder.create().texOffs(20, 18).addBox(-3.0F, 0.0F, BODY_SIZES[4][2] * -0.5F, 6.0F, 5.0F, BODY_SIZES[1][2]),
         PartPose.offset(0.0F, 19.0F, local2_2_m9810e0dc3ab702ce[1])
      );
      return LayerDefinition.create(local0_0_m9810e0dc3ab702ce, 64, 32);
   }
}

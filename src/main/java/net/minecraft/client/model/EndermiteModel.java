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
public class EndermiteModel extends EntityModel<EntityRenderState> {
   private static final int BODY_COUNT = 4;
   private static final int[][] BODY_SIZES = new int[][]{{4, 3, 2}, {6, 4, 5}, {3, 3, 1}, {1, 2, 1}};
   private static final int[][] BODY_TEXS = new int[][]{{0, 0}, {0, 5}, {0, 14}, {0, 18}};
   private final ModelPart[] bodyParts = new ModelPart[4];

   public EndermiteModel(ModelPart arg0_mebd02465a8dfddb9) {
      super(arg0_mebd02465a8dfddb9);

      for (int local2_1_mebd02465a8dfddb9 = 0; local2_1_mebd02465a8dfddb9 < 4; local2_1_mebd02465a8dfddb9++) {
         this.bodyParts[local2_1_mebd02465a8dfddb9] = arg0_mebd02465a8dfddb9.getChild(createSegmentName(local2_1_mebd02465a8dfddb9));
      }
   }

   @Override
   public void setupAnim(EntityRenderState arg0_m2e745419b456d909) {
      super.setupAnim(arg0_m2e745419b456d909);

      for (int local2_1_m2e745419b456d909 = 0; local2_1_m2e745419b456d909 < this.bodyParts.length; local2_1_m2e745419b456d909++) {
         this.bodyParts[local2_1_m2e745419b456d909].yRot = Mth.cos(
               arg0_m2e745419b456d909.ageInTicks * 0.9F + local2_1_m2e745419b456d909 * 0.15F * (float) Math.PI
            )
            * (float) Math.PI
            * 0.01F
            * (1 + Math.abs(local2_1_m2e745419b456d909 - 2));
         this.bodyParts[local2_1_m2e745419b456d909].x = Mth.sin(arg0_m2e745419b456d909.ageInTicks * 0.9F + local2_1_m2e745419b456d909 * 0.15F * (float) Math.PI)
            * (float) Math.PI
            * 0.1F
            * Math.abs(local2_1_m2e745419b456d909 - 2);
      }
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_md86579c8f00df3ff = new MeshDefinition();
      PartDefinition local1_1_md86579c8f00df3ff = local0_0_md86579c8f00df3ff.getRoot();
      float local2_2_md86579c8f00df3ff = -3.5F;

      for (int local3_3_md86579c8f00df3ff = 0; local3_3_md86579c8f00df3ff < 4; local3_3_md86579c8f00df3ff++) {
         local1_1_md86579c8f00df3ff.addOrReplaceChild(
            createSegmentName(local3_3_md86579c8f00df3ff),
            CubeListBuilder.create()
               .texOffs(BODY_TEXS[local3_3_md86579c8f00df3ff][0], BODY_TEXS[local3_3_md86579c8f00df3ff][1])
               .addBox(
                  BODY_SIZES[local3_3_md86579c8f00df3ff][0] * -0.5F,
                  0.0F,
                  BODY_SIZES[local3_3_md86579c8f00df3ff][2] * -0.5F,
                  BODY_SIZES[local3_3_md86579c8f00df3ff][0],
                  BODY_SIZES[local3_3_md86579c8f00df3ff][1],
                  BODY_SIZES[local3_3_md86579c8f00df3ff][2]
               ),
            PartPose.offset(0.0F, 24 - BODY_SIZES[local3_3_md86579c8f00df3ff][1], local2_2_md86579c8f00df3ff)
         );
         if (local3_3_md86579c8f00df3ff < 3) {
            local2_2_md86579c8f00df3ff += (BODY_SIZES[local3_3_md86579c8f00df3ff][2] + BODY_SIZES[local3_3_md86579c8f00df3ff + 1][2]) * 0.5F;
         }
      }

      return LayerDefinition.create(local0_0_md86579c8f00df3ff, 64, 32);
   }

   private static String createSegmentName(int arg0_mb5b2b25bff83a395) {
      return "segment" + arg0_mb5b2b25bff83a395;
   }
}

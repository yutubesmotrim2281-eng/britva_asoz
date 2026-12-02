package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.GhastRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GhastModel extends EntityModel<GhastRenderState> {
   private final ModelPart[] tentacles = new ModelPart[9];

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m12c2ffaaea2f5999 = new MeshDefinition();
      PartDefinition local1_1_m12c2ffaaea2f5999 = local0_0_m12c2ffaaea2f5999.getRoot();
      local1_1_m12c2ffaaea2f5999.addOrReplaceChild(
         "body", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -8.0F, -8.0F, 16.0F, 16.0F, 16.0F), PartPose.offset(0.0F, 17.6F, 0.0F)
      );
      RandomSource local2_2_m12c2ffaaea2f5999 = RandomSource.create(1660L);

      for (int local3_3_m12c2ffaaea2f5999 = 0; local3_3_m12c2ffaaea2f5999 < 9; local3_3_m12c2ffaaea2f5999++) {
         float local4_4_m12c2ffaaea2f5999 = ((local3_3_m12c2ffaaea2f5999 % 3 - local3_3_m12c2ffaaea2f5999 / 3 % 2 * 0.5F + 0.25F) / 2.0F * 2.0F - 1.0F) * 5.0F;
         float local5_5_m12c2ffaaea2f5999 = (local3_3_m12c2ffaaea2f5999 / 3 / 2.0F * 2.0F - 1.0F) * 5.0F;
         int local6_6_m12c2ffaaea2f5999 = local2_2_m12c2ffaaea2f5999.nextInt(7) + 8;
         local1_1_m12c2ffaaea2f5999.addOrReplaceChild(
            createTentacleName(local3_3_m12c2ffaaea2f5999),
            CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, local6_6_m12c2ffaaea2f5999, 2.0F),
            PartPose.offset(local4_4_m12c2ffaaea2f5999, 24.6F, local5_5_m12c2ffaaea2f5999)
         );
      }

      return LayerDefinition.create(local0_0_m12c2ffaaea2f5999, 64, 32).apply(MeshTransformer.scaling(4.5F));
   }

   public void setupAnim(GhastRenderState arg0_m2e47244ea4744a51) {
      super.setupAnim(arg0_m2e47244ea4744a51);

      for (int local2_1_m2e47244ea4744a51 = 0; local2_1_m2e47244ea4744a51 < this.tentacles.length; local2_1_m2e47244ea4744a51++) {
         this.tentacles[local2_1_m2e47244ea4744a51].xRot = 0.2F * Mth.sin(arg0_m2e47244ea4744a51.ageInTicks * 0.3F + local2_1_m2e47244ea4744a51) + 0.4F;
      }
   }

   private static String createTentacleName(int arg0_m2f801d2819a01186) {
      return "tentacle" + arg0_m2f801d2819a01186;
   }

   public GhastModel(ModelPart arg0_me17a8ddc3b60b5a8) {
      super(arg0_me17a8ddc3b60b5a8);

      for (int local2_1_me17a8ddc3b60b5a8 = 0; local2_1_me17a8ddc3b60b5a8 < this.tentacles.length; local2_1_me17a8ddc3b60b5a8++) {
         this.tentacles[local2_1_me17a8ddc3b60b5a8] = arg0_me17a8ddc3b60b5a8.getChild(createTentacleName(local2_1_me17a8ddc3b60b5a8));
      }
   }
}

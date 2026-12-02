package net.minecraft.client.model;

import java.util.Arrays;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.SquidRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SquidModel extends EntityModel<SquidRenderState> {
   public static final MeshTransformer BABY_TRANSFORMER = MeshTransformer.scaling(0.5F);
   private final ModelPart[] tentacles = new ModelPart[8];

   private static String createTentacleName(int arg0_m476145b9c4a0d40c) {
      return "tentacle" + arg0_m476145b9c4a0d40c;
   }

   public void setupAnim(SquidRenderState arg0_mf14e40967d6b2be5) {
      super.setupAnim(arg0_mf14e40967d6b2be5);

      for (ModelPart local5_2_mf14e40967d6b2be5 : this.tentacles) {
         local5_2_mf14e40967d6b2be5.xRot = arg0_mf14e40967d6b2be5.tentacleAngle;
      }
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_m20f261b8077ed305 = new MeshDefinition();
      PartDefinition local1_1_m20f261b8077ed305 = local0_0_m20f261b8077ed305.getRoot();
      CubeDeformation local2_2_m20f261b8077ed305 = new CubeDeformation(0.02F);
      int local3_3_m20f261b8077ed305 = -16;
      local1_1_m20f261b8077ed305.addOrReplaceChild(
         "body",
         CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -8.0F, -6.0F, 12.0F, 16.0F, 12.0F, local2_2_m20f261b8077ed305),
         PartPose.offset(0.0F, 8.0F, 0.0F)
      );
      int local4_4_m20f261b8077ed305 = 8;
      CubeListBuilder local5_5_m20f261b8077ed305 = CubeListBuilder.create().texOffs(48, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 18.0F, 2.0F);

      for (int local6_6_m20f261b8077ed305 = 0; local6_6_m20f261b8077ed305 < 8; local6_6_m20f261b8077ed305++) {
         double local7_7_m20f261b8077ed305 = local6_6_m20f261b8077ed305 * Math.PI * 2.0 / 8.0;
         float local9_8_m20f261b8077ed305 = (float)Math.cos(local7_7_m20f261b8077ed305) * 5.0F;
         float local10_9_m20f261b8077ed305 = 15.0F;
         float local11_10_m20f261b8077ed305 = (float)Math.sin(local7_7_m20f261b8077ed305) * 5.0F;
         local7_7_m20f261b8077ed305 = local6_6_m20f261b8077ed305 * Math.PI * -2.0 / 8.0 + (Math.PI / 2);
         float local12_11_m20f261b8077ed305 = (float)local7_7_m20f261b8077ed305;
         local1_1_m20f261b8077ed305.addOrReplaceChild(
            createTentacleName(local6_6_m20f261b8077ed305),
            local5_5_m20f261b8077ed305,
            PartPose.offsetAndRotation(local9_8_m20f261b8077ed305, 15.0F, local11_10_m20f261b8077ed305, 0.0F, local12_11_m20f261b8077ed305, 0.0F)
         );
      }

      return LayerDefinition.create(local0_0_m20f261b8077ed305, 64, 32);
   }

   public SquidModel(ModelPart arg0_ma496978caa25434f) {
      super(arg0_ma496978caa25434f);
      Arrays.setAll(this.tentacles, arg1_m2106d3b98e13401e -> arg0_ma496978caa25434f.getChild(createTentacleName(arg1_m2106d3b98e13401e)));
   }
}

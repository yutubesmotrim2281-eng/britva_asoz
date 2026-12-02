package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpinAttackEffectModel extends EntityModel<PlayerRenderState> {
   private static final int BOX_COUNT = 2;
   private final ModelPart[] boxes = new ModelPart[2];

   public void setupAnim(PlayerRenderState arg0_md446c5dfd4a54a54) {
      super.setupAnim(arg0_md446c5dfd4a54a54);

      for (int local2_1_md446c5dfd4a54a54 = 0; local2_1_md446c5dfd4a54a54 < this.boxes.length; local2_1_md446c5dfd4a54a54++) {
         float local3_2_md446c5dfd4a54a54 = arg0_md446c5dfd4a54a54.ageInTicks * -(45 + (local2_1_md446c5dfd4a54a54 + 1) * 5);
         this.boxes[local2_1_md446c5dfd4a54a54].yRot = Mth.wrapDegrees(local3_2_md446c5dfd4a54a54) * (float) (Math.PI / 180.0);
      }
   }

   private static String boxName(int arg0_m2811ce56d3a22bdf) {
      return "box" + arg0_m2811ce56d3a22bdf;
   }

   public static LayerDefinition createLayer() {
      MeshDefinition local0_0_m2a5130369c42a1c1 = new MeshDefinition();
      PartDefinition local1_1_m2a5130369c42a1c1 = local0_0_m2a5130369c42a1c1.getRoot();

      for (int local2_2_m2a5130369c42a1c1 = 0; local2_2_m2a5130369c42a1c1 < 2; local2_2_m2a5130369c42a1c1++) {
         float local3_3_m2a5130369c42a1c1 = -3.2F + 9.6F * (local2_2_m2a5130369c42a1c1 + 1);
         float local4_4_m2a5130369c42a1c1 = 0.75F * (local2_2_m2a5130369c42a1c1 + 1);
         local1_1_m2a5130369c42a1c1.addOrReplaceChild(
            boxName(local2_2_m2a5130369c42a1c1),
            CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -16.0F + local3_3_m2a5130369c42a1c1, -8.0F, 16.0F, 32.0F, 16.0F),
            PartPose.ZERO.withScale(local4_4_m2a5130369c42a1c1)
         );
      }

      return LayerDefinition.create(local0_0_m2a5130369c42a1c1, 64, 64);
   }

   public SpinAttackEffectModel(ModelPart arg0_m5c29ed473e89b53a) {
      super(arg0_m5c29ed473e89b53a);

      for (int local2_1_m5c29ed473e89b53a = 0; local2_1_m5c29ed473e89b53a < 2; local2_1_m5c29ed473e89b53a++) {
         this.boxes[local2_1_m5c29ed473e89b53a] = arg0_m5c29ed473e89b53a.getChild(boxName(local2_1_m5c29ed473e89b53a));
      }
   }
}

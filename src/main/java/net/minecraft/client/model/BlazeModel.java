package net.minecraft.client.model;

import java.util.Arrays;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BlazeModel extends EntityModel<LivingEntityRenderState> {
   private final ModelPart[] upperBodyParts;
   private final ModelPart head;

   public BlazeModel(ModelPart arg0_m9d936586897faf97) {
      super(arg0_m9d936586897faf97);
      this.head = arg0_m9d936586897faf97.getChild("head");
      this.upperBodyParts = new ModelPart[12];
      Arrays.setAll(this.upperBodyParts, arg1_m0e5d19695ab660b1 -> arg0_m9d936586897faf97.getChild(getPartName(arg1_m0e5d19695ab660b1)));
   }

   private static String getPartName(int arg0_mbaffdbe888f8b922) {
      return "part" + arg0_mbaffdbe888f8b922;
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition local0_0_mba7f90438eb4a904 = new MeshDefinition();
      PartDefinition local1_1_mba7f90438eb4a904 = local0_0_mba7f90438eb4a904.getRoot();
      local1_1_mba7f90438eb4a904.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
      float local2_2_mba7f90438eb4a904 = 0.0F;
      CubeListBuilder local3_3_mba7f90438eb4a904 = CubeListBuilder.create().texOffs(0, 16).addBox(0.0F, 0.0F, 0.0F, 2.0F, 8.0F, 2.0F);

      for (int local4_4_mba7f90438eb4a904 = 0; local4_4_mba7f90438eb4a904 < 4; local4_4_mba7f90438eb4a904++) {
         float local5_5_mba7f90438eb4a904 = Mth.cos(local2_2_mba7f90438eb4a904) * 9.0F;
         float local6_6_mba7f90438eb4a904 = -2.0F + Mth.cos(local4_4_mba7f90438eb4a904 * 2 * 0.25F);
         float local7_7_mba7f90438eb4a904 = Mth.sin(local2_2_mba7f90438eb4a904) * 9.0F;
         local1_1_mba7f90438eb4a904.addOrReplaceChild(
            getPartName(local4_4_mba7f90438eb4a904),
            local3_3_mba7f90438eb4a904,
            PartPose.offset(local5_5_mba7f90438eb4a904, local6_6_mba7f90438eb4a904, local7_7_mba7f90438eb4a904)
         );
         local2_2_mba7f90438eb4a904++;
      }

      local2_2_mba7f90438eb4a904 = (float) (Math.PI / 4);

      for (int local4_10_mba7f90438eb4a904 = 4; local4_10_mba7f90438eb4a904 < 8; local4_10_mba7f90438eb4a904++) {
         float local5_11_mba7f90438eb4a904 = Mth.cos(local2_2_mba7f90438eb4a904) * 7.0F;
         float local6_12_mba7f90438eb4a904 = 2.0F + Mth.cos(local4_10_mba7f90438eb4a904 * 2 * 0.25F);
         float local7_13_mba7f90438eb4a904 = Mth.sin(local2_2_mba7f90438eb4a904) * 7.0F;
         local1_1_mba7f90438eb4a904.addOrReplaceChild(
            getPartName(local4_10_mba7f90438eb4a904),
            local3_3_mba7f90438eb4a904,
            PartPose.offset(local5_11_mba7f90438eb4a904, local6_12_mba7f90438eb4a904, local7_13_mba7f90438eb4a904)
         );
         local2_2_mba7f90438eb4a904++;
      }

      local2_2_mba7f90438eb4a904 = 0.47123894F;

      for (int local4_16_mba7f90438eb4a904 = 8; local4_16_mba7f90438eb4a904 < 12; local4_16_mba7f90438eb4a904++) {
         float local5_17_mba7f90438eb4a904 = Mth.cos(local2_2_mba7f90438eb4a904) * 5.0F;
         float local6_18_mba7f90438eb4a904 = 11.0F + Mth.cos(local4_16_mba7f90438eb4a904 * 1.5F * 0.5F);
         float local7_19_mba7f90438eb4a904 = Mth.sin(local2_2_mba7f90438eb4a904) * 5.0F;
         local1_1_mba7f90438eb4a904.addOrReplaceChild(
            getPartName(local4_16_mba7f90438eb4a904),
            local3_3_mba7f90438eb4a904,
            PartPose.offset(local5_17_mba7f90438eb4a904, local6_18_mba7f90438eb4a904, local7_19_mba7f90438eb4a904)
         );
         local2_2_mba7f90438eb4a904++;
      }

      return LayerDefinition.create(local0_0_mba7f90438eb4a904, 64, 32);
   }

   public void setupAnim(LivingEntityRenderState arg0_mf53bf642a3e7107b) {
      super.setupAnim(arg0_mf53bf642a3e7107b);
      float local2_1_mf53bf642a3e7107b = arg0_mf53bf642a3e7107b.ageInTicks * (float) Math.PI * -0.1F;

      for (int local3_2_mf53bf642a3e7107b = 0; local3_2_mf53bf642a3e7107b < 4; local3_2_mf53bf642a3e7107b++) {
         this.upperBodyParts[local3_2_mf53bf642a3e7107b].y = -2.0F + Mth.cos((local3_2_mf53bf642a3e7107b * 2 + arg0_mf53bf642a3e7107b.ageInTicks) * 0.25F);
         this.upperBodyParts[local3_2_mf53bf642a3e7107b].x = Mth.cos(local2_1_mf53bf642a3e7107b) * 9.0F;
         this.upperBodyParts[local3_2_mf53bf642a3e7107b].z = Mth.sin(local2_1_mf53bf642a3e7107b) * 9.0F;
         local2_1_mf53bf642a3e7107b++;
      }

      local2_1_mf53bf642a3e7107b = (float) (Math.PI / 4) + arg0_mf53bf642a3e7107b.ageInTicks * (float) Math.PI * 0.03F;

      for (int local3_4_mf53bf642a3e7107b = 4; local3_4_mf53bf642a3e7107b < 8; local3_4_mf53bf642a3e7107b++) {
         this.upperBodyParts[local3_4_mf53bf642a3e7107b].y = 2.0F + Mth.cos((local3_4_mf53bf642a3e7107b * 2 + arg0_mf53bf642a3e7107b.ageInTicks) * 0.25F);
         this.upperBodyParts[local3_4_mf53bf642a3e7107b].x = Mth.cos(local2_1_mf53bf642a3e7107b) * 7.0F;
         this.upperBodyParts[local3_4_mf53bf642a3e7107b].z = Mth.sin(local2_1_mf53bf642a3e7107b) * 7.0F;
         local2_1_mf53bf642a3e7107b++;
      }

      local2_1_mf53bf642a3e7107b = 0.47123894F + arg0_mf53bf642a3e7107b.ageInTicks * (float) Math.PI * -0.05F;

      for (int local3_6_mf53bf642a3e7107b = 8; local3_6_mf53bf642a3e7107b < 12; local3_6_mf53bf642a3e7107b++) {
         this.upperBodyParts[local3_6_mf53bf642a3e7107b].y = 11.0F + Mth.cos((local3_6_mf53bf642a3e7107b * 1.5F + arg0_mf53bf642a3e7107b.ageInTicks) * 0.5F);
         this.upperBodyParts[local3_6_mf53bf642a3e7107b].x = Mth.cos(local2_1_mf53bf642a3e7107b) * 5.0F;
         this.upperBodyParts[local3_6_mf53bf642a3e7107b].z = Mth.sin(local2_1_mf53bf642a3e7107b) * 5.0F;
         local2_1_mf53bf642a3e7107b++;
      }

      this.head.yRot = arg0_mf53bf642a3e7107b.yRot * (float) (Math.PI / 180.0);
      this.head.xRot = arg0_mf53bf642a3e7107b.xRot * (float) (Math.PI / 180.0);
   }
}

package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BannerModel extends Model {
   public static final int BANNER_WIDTH = 20;
   public static final int BANNER_HEIGHT = 40;
   public static final String FLAG = "flag";
   private static final String POLE = "pole";
   private static final String BAR = "bar";

   public BannerModel(ModelPart arg0_m30874f19c16c58a5) {
      super(arg0_m30874f19c16c58a5, RenderType::entitySolid);
   }

   public static LayerDefinition createBodyLayer(boolean arg0_m5b64f0d064b86d59) {
      MeshDefinition local1_1_m5b64f0d064b86d59 = new MeshDefinition();
      PartDefinition local2_2_m5b64f0d064b86d59 = local1_1_m5b64f0d064b86d59.getRoot();
      if (arg0_m5b64f0d064b86d59) {
         local2_2_m5b64f0d064b86d59.addOrReplaceChild(
            "pole", CubeListBuilder.create().texOffs(44, 0).addBox(-1.0F, -42.0F, -1.0F, 2.0F, 42.0F, 2.0F), PartPose.ZERO
         );
      }

      local2_2_m5b64f0d064b86d59.addOrReplaceChild(
         "bar",
         CubeListBuilder.create()
            .texOffs(0, 42)
            .addBox(-10.0F, arg0_m5b64f0d064b86d59 ? -44.0F : -20.5F, arg0_m5b64f0d064b86d59 ? -1.0F : 9.5F, 20.0F, 2.0F, 2.0F),
         PartPose.ZERO
      );
      return LayerDefinition.create(local1_1_m5b64f0d064b86d59, 64, 64);
   }
}

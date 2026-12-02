package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BannerFlagModel extends Model {
   private final ModelPart flag;

   public static LayerDefinition createFlagLayer(boolean arg0_m7c408d1e1c2bd451) {
      MeshDefinition local1_1_m7c408d1e1c2bd451 = new MeshDefinition();
      PartDefinition local2_2_m7c408d1e1c2bd451 = local1_1_m7c408d1e1c2bd451.getRoot();
      local2_2_m7c408d1e1c2bd451.addOrReplaceChild(
         "flag",
         CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, 0.0F, -2.0F, 20.0F, 40.0F, 1.0F),
         PartPose.offset(0.0F, arg0_m7c408d1e1c2bd451 ? -44.0F : -20.5F, arg0_m7c408d1e1c2bd451 ? 0.0F : 10.5F)
      );
      return LayerDefinition.create(local1_1_m7c408d1e1c2bd451, 64, 64);
   }

   public void setupAnim(float arg0_m7c1ac3577715667f) {
      this.flag.xRot = (-0.0125F + 0.01F * Mth.cos((float) (Math.PI * 2) * arg0_m7c1ac3577715667f)) * (float) Math.PI;
   }

   public BannerFlagModel(ModelPart arg0_m03c83779d5cecce2) {
      super(arg0_m03c83779d5cecce2, RenderType::entitySolid);
      this.flag = arg0_m03c83779d5cecce2.getChild("flag");
   }
}

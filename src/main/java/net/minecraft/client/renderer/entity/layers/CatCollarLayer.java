package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.CatModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CatCollarLayer extends RenderLayer<CatRenderState, CatModel> {
   private static final ResourceLocation CAT_COLLAR_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/cat/cat_collar.png");
   private final CatModel adultModel;
   private final CatModel babyModel;

   public void render(
      PoseStack arg0_m1256a3bc7644bc22,
      MultiBufferSource arg1_m1256a3bc7644bc22,
      int arg2_m1256a3bc7644bc22,
      CatRenderState arg3_m1256a3bc7644bc22,
      float arg4_m1256a3bc7644bc22,
      float arg5_m1256a3bc7644bc22
   ) {
      DyeColor local7_1_m1256a3bc7644bc22 = arg3_m1256a3bc7644bc22.collarColor;
      if (local7_1_m1256a3bc7644bc22 != null) {
         int local8_2_m1256a3bc7644bc22 = local7_1_m1256a3bc7644bc22.getTextureDiffuseColor();
         CatModel local9_5_m1256a3bc7644bc22 = arg3_m1256a3bc7644bc22.isBaby ? this.babyModel : this.adultModel;
         coloredCutoutModelCopyLayerRender(
            local9_5_m1256a3bc7644bc22,
            CAT_COLLAR_LOCATION,
            arg0_m1256a3bc7644bc22,
            arg1_m1256a3bc7644bc22,
            arg2_m1256a3bc7644bc22,
            arg3_m1256a3bc7644bc22,
            local8_2_m1256a3bc7644bc22
         );
      }
   }

   public CatCollarLayer(RenderLayerParent<CatRenderState, CatModel> arg0_m31377315e81a8fd7, EntityModelSet arg1_m31377315e81a8fd7) {
      super(arg0_m31377315e81a8fd7);
      this.adultModel = new CatModel(arg1_m31377315e81a8fd7.bakeLayer(ModelLayers.CAT_COLLAR));
      this.babyModel = new CatModel(arg1_m31377315e81a8fd7.bakeLayer(ModelLayers.CAT_BABY_COLLAR));
   }
}

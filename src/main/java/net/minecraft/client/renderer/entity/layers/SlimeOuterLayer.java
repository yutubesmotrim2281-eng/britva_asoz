package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.SlimeModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SlimeRenderer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SlimeOuterLayer extends RenderLayer<SlimeRenderState, SlimeModel> {
   private final SlimeModel model;

   public SlimeOuterLayer(RenderLayerParent<SlimeRenderState, SlimeModel> arg0_m5b7486dccc8f2d0f, EntityModelSet arg1_m5b7486dccc8f2d0f) {
      super(arg0_m5b7486dccc8f2d0f);
      this.model = new SlimeModel(arg1_m5b7486dccc8f2d0f.bakeLayer(ModelLayers.SLIME_OUTER));
   }

   public void render(
      PoseStack arg0_m2c76c91ca485906e,
      MultiBufferSource arg1_m2c76c91ca485906e,
      int arg2_m2c76c91ca485906e,
      SlimeRenderState arg3_m2c76c91ca485906e,
      float arg4_m2c76c91ca485906e,
      float arg5_m2c76c91ca485906e
   ) {
      boolean local7_3_m2c76c91ca485906e = arg3_m2c76c91ca485906e.appearsGlowing && arg3_m2c76c91ca485906e.isInvisible;
      if (!arg3_m2c76c91ca485906e.isInvisible || local7_3_m2c76c91ca485906e) {
         VertexConsumer local8_5_m2c76c91ca485906e;
         if (local7_3_m2c76c91ca485906e) {
            local8_5_m2c76c91ca485906e = arg1_m2c76c91ca485906e.getBuffer(RenderType.outline(SlimeRenderer.SLIME_LOCATION));
         } else {
            local8_5_m2c76c91ca485906e = arg1_m2c76c91ca485906e.getBuffer(RenderType.entityTranslucent(SlimeRenderer.SLIME_LOCATION));
         }

         this.model.setupAnim(arg3_m2c76c91ca485906e);
         this.model
            .renderToBuffer(
               arg0_m2c76c91ca485906e, local8_5_m2c76c91ca485906e, arg2_m2c76c91ca485906e, LivingEntityRenderer.getOverlayCoords(arg3_m2c76c91ca485906e, 0.0F)
            );
      }
   }
}

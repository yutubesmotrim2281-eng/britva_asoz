package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LivingEntityEmissiveLayer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
   private final ResourceLocation texture;
   private final LivingEntityEmissiveLayer.AlphaFunction<S> alphaFunction;
   private final LivingEntityEmissiveLayer.DrawSelector<S, M> drawSelector;
   private final Function<ResourceLocation, RenderType> bufferProvider;
   private final boolean alwaysVisible;

   public void render(
      PoseStack arg0_m4e53156bd2998d19,
      MultiBufferSource arg1_m4e53156bd2998d19,
      int arg2_m4e53156bd2998d19,
      S arg3_m4e53156bd2998d19,
      float arg4_m4e53156bd2998d19,
      float arg5_m4e53156bd2998d19
   ) {
      if ((!arg3_m4e53156bd2998d19.isInvisible || this.alwaysVisible) && this.onlyDrawSelectedParts(arg3_m4e53156bd2998d19)) {
         VertexConsumer local7_2_m4e53156bd2998d19 = arg1_m4e53156bd2998d19.getBuffer(this.bufferProvider.apply(this.texture));
         float local8_3_m4e53156bd2998d19 = this.alphaFunction.apply(arg3_m4e53156bd2998d19, arg3_m4e53156bd2998d19.ageInTicks);
         int local9_4_m4e53156bd2998d19 = ARGB.color(Mth.floor(local8_3_m4e53156bd2998d19 * 255.0F), 255, 255, 255);
         this.getParentModel()
            .renderToBuffer(
               arg0_m4e53156bd2998d19,
               local7_2_m4e53156bd2998d19,
               arg2_m4e53156bd2998d19,
               LivingEntityRenderer.getOverlayCoords(arg3_m4e53156bd2998d19, 0.0F),
               local9_4_m4e53156bd2998d19
            );
         this.resetDrawForAllParts();
      }
   }

   private void resetDrawForAllParts() {
      this.getParentModel().allParts().forEach(arg0_m28a639d0a8db6c9a -> arg0_m28a639d0a8db6c9a.skipDraw = false);
   }

   public LivingEntityEmissiveLayer(
      RenderLayerParent<S, M> arg0_m0b82b7d494788990,
      ResourceLocation arg1_m0b82b7d494788990,
      LivingEntityEmissiveLayer.AlphaFunction<S> arg2_m0b82b7d494788990,
      LivingEntityEmissiveLayer.DrawSelector<S, M> arg3_m0b82b7d494788990,
      Function<ResourceLocation, RenderType> arg4_m0b82b7d494788990,
      boolean arg5_m0b82b7d494788990
   ) {
      super(arg0_m0b82b7d494788990);
      this.texture = arg1_m0b82b7d494788990;
      this.alphaFunction = arg2_m0b82b7d494788990;
      this.drawSelector = arg3_m0b82b7d494788990;
      this.bufferProvider = arg4_m0b82b7d494788990;
      this.alwaysVisible = arg5_m0b82b7d494788990;
   }

   private boolean onlyDrawSelectedParts(S arg0_m8af3506ac682f1f1) {
      List<ModelPart> local2_1_m8af3506ac682f1f1 = this.drawSelector.getPartsToDraw(this.getParentModel(), arg0_m8af3506ac682f1f1);
      if (local2_1_m8af3506ac682f1f1.isEmpty()) {
         return false;
      }

      this.getParentModel().allParts().forEach(arg0_meb9735001743ce04 -> arg0_meb9735001743ce04.skipDraw = true);
      local2_1_m8af3506ac682f1f1.forEach(arg0_m4c18e16d8f617a16 -> arg0_m4c18e16d8f617a16.skipDraw = false);
      return true;
   }

   @OnlyIn(Dist.CLIENT)
   public interface AlphaFunction<S extends LivingEntityRenderState> {
      float apply(S var1, float var2);
   }

   @OnlyIn(Dist.CLIENT)
   public interface DrawSelector<S extends LivingEntityRenderState, M extends EntityModel<S>> {
      List<ModelPart> getPartsToDraw(M var1, S var2);
   }
}

package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class RenderLayer<S extends EntityRenderState, M extends EntityModel<? super S>> {
   private final RenderLayerParent<S, M> renderer;

   public RenderLayer(RenderLayerParent<S, M> arg0_mdd9364642d1fc8fa) {
      this.renderer = arg0_mdd9364642d1fc8fa;
   }

   protected static void renderColoredCutoutModel(
      EntityModel<?> arg0_me3253ba4de8ac8fe,
      ResourceLocation arg1_me3253ba4de8ac8fe,
      PoseStack arg2_me3253ba4de8ac8fe,
      MultiBufferSource arg3_me3253ba4de8ac8fe,
      int arg4_me3253ba4de8ac8fe,
      LivingEntityRenderState arg5_me3253ba4de8ac8fe,
      int arg6_me3253ba4de8ac8fe
   ) {
      VertexConsumer local7_1_me3253ba4de8ac8fe = arg3_me3253ba4de8ac8fe.getBuffer(RenderType.entityCutoutNoCull(arg1_me3253ba4de8ac8fe));
      arg0_me3253ba4de8ac8fe.renderToBuffer(
         arg2_me3253ba4de8ac8fe,
         local7_1_me3253ba4de8ac8fe,
         arg4_me3253ba4de8ac8fe,
         LivingEntityRenderer.getOverlayCoords(arg5_me3253ba4de8ac8fe, 0.0F),
         arg6_me3253ba4de8ac8fe
      );
   }

   public M getParentModel() {
      return this.renderer.getModel();
   }

   protected static <S extends LivingEntityRenderState> void coloredCutoutModelCopyLayerRender(
      EntityModel<S> arg0_m017a015f9389ea4e,
      ResourceLocation arg1_m017a015f9389ea4e,
      PoseStack arg2_m017a015f9389ea4e,
      MultiBufferSource arg3_m017a015f9389ea4e,
      int arg4_m017a015f9389ea4e,
      S arg5_m017a015f9389ea4e,
      int arg6_m017a015f9389ea4e
   ) {
      if (!arg5_m017a015f9389ea4e.isInvisible) {
         arg0_m017a015f9389ea4e.setupAnim(arg5_m017a015f9389ea4e);
         renderColoredCutoutModel(
            arg0_m017a015f9389ea4e,
            arg1_m017a015f9389ea4e,
            arg2_m017a015f9389ea4e,
            arg3_m017a015f9389ea4e,
            arg4_m017a015f9389ea4e,
            arg5_m017a015f9389ea4e,
            arg6_m017a015f9389ea4e
         );
      }
   }

   public abstract void render(PoseStack var1, MultiBufferSource var2, int var3, S var4, float var5, float var6);
}

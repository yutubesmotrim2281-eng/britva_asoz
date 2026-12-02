package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.SaddleableRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SaddleLayer<S extends LivingEntityRenderState & SaddleableRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
   private final ResourceLocation textureLocation;
   private final M adultModel;
   private final M babyModel;

   public SaddleLayer(RenderLayerParent<S, M> arg0_m5d7e7b781cff0514, M arg1_m5d7e7b781cff0514, ResourceLocation arg2_m5d7e7b781cff0514) {
      this(arg0_m5d7e7b781cff0514, arg1_m5d7e7b781cff0514, arg1_m5d7e7b781cff0514, arg2_m5d7e7b781cff0514);
   }

   public void render(
      PoseStack arg0_mb6119511e3f151f4,
      MultiBufferSource arg1_mb6119511e3f151f4,
      int arg2_mb6119511e3f151f4,
      S arg3_mb6119511e3f151f4,
      float arg4_mb6119511e3f151f4,
      float arg5_mb6119511e3f151f4
   ) {
      if (arg3_mb6119511e3f151f4.isSaddled()) {
         M local7_3_mb6119511e3f151f4 = arg3_mb6119511e3f151f4.isBaby ? this.babyModel : this.adultModel;
         local7_3_mb6119511e3f151f4.setupAnim(arg3_mb6119511e3f151f4);
         VertexConsumer local8_4_mb6119511e3f151f4 = arg1_mb6119511e3f151f4.getBuffer(RenderType.entityCutoutNoCull(this.textureLocation));
         local7_3_mb6119511e3f151f4.renderToBuffer(arg0_mb6119511e3f151f4, local8_4_mb6119511e3f151f4, arg2_mb6119511e3f151f4, OverlayTexture.NO_OVERLAY);
      }
   }

   public SaddleLayer(
      RenderLayerParent<S, M> arg0_m8cd75f6e2eb42a3d, M arg1_m8cd75f6e2eb42a3d, M arg2_m8cd75f6e2eb42a3d, ResourceLocation arg3_m8cd75f6e2eb42a3d
   ) {
      super(arg0_m8cd75f6e2eb42a3d);
      this.adultModel = arg1_m8cd75f6e2eb42a3d;
      this.babyModel = arg2_m8cd75f6e2eb42a3d;
      this.textureLocation = arg3_m8cd75f6e2eb42a3d;
   }
}

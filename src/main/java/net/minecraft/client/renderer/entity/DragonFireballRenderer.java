package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DragonFireballRenderer extends EntityRenderer<DragonFireball, EntityRenderState> {
   private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/enderdragon/dragon_fireball.png");
   private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(TEXTURE_LOCATION);

   public DragonFireballRenderer(EntityRendererProvider.Context arg0_m7f6ab6576dc63c15) {
      super(arg0_m7f6ab6576dc63c15);
   }

   @Override
   public void render(
      EntityRenderState arg0_m88d9124d1ed868a0, PoseStack arg1_m88d9124d1ed868a0, MultiBufferSource arg2_m88d9124d1ed868a0, int arg3_m88d9124d1ed868a0
   ) {
      arg1_m88d9124d1ed868a0.pushPose();
      arg1_m88d9124d1ed868a0.scale(2.0F, 2.0F, 2.0F);
      arg1_m88d9124d1ed868a0.mulPose(this.entityRenderDispatcher.cameraOrientation());
      PoseStack.Pose local5_1_m88d9124d1ed868a0 = arg1_m88d9124d1ed868a0.last();
      VertexConsumer local6_2_m88d9124d1ed868a0 = arg2_m88d9124d1ed868a0.getBuffer(RENDER_TYPE);
      vertex(local6_2_m88d9124d1ed868a0, local5_1_m88d9124d1ed868a0, arg3_m88d9124d1ed868a0, 0.0F, 0, 0, 1);
      vertex(local6_2_m88d9124d1ed868a0, local5_1_m88d9124d1ed868a0, arg3_m88d9124d1ed868a0, 1.0F, 0, 1, 1);
      vertex(local6_2_m88d9124d1ed868a0, local5_1_m88d9124d1ed868a0, arg3_m88d9124d1ed868a0, 1.0F, 1, 1, 0);
      vertex(local6_2_m88d9124d1ed868a0, local5_1_m88d9124d1ed868a0, arg3_m88d9124d1ed868a0, 0.0F, 1, 0, 0);
      arg1_m88d9124d1ed868a0.popPose();
      super.render(arg0_m88d9124d1ed868a0, arg1_m88d9124d1ed868a0, arg2_m88d9124d1ed868a0, arg3_m88d9124d1ed868a0);
   }

   private static void vertex(
      VertexConsumer arg0_ma1dd93ee28ff0716,
      PoseStack.Pose arg1_ma1dd93ee28ff0716,
      int arg2_ma1dd93ee28ff0716,
      float arg3_ma1dd93ee28ff0716,
      int arg4_ma1dd93ee28ff0716,
      int arg5_ma1dd93ee28ff0716,
      int arg6_ma1dd93ee28ff0716
   ) {
      arg0_ma1dd93ee28ff0716.addVertex(arg1_ma1dd93ee28ff0716, arg3_ma1dd93ee28ff0716 - 0.5F, arg4_ma1dd93ee28ff0716 - 0.25F, 0.0F)
         .setColor(-1)
         .setUv(arg5_ma1dd93ee28ff0716, arg6_ma1dd93ee28ff0716)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(arg2_ma1dd93ee28ff0716)
         .setNormal(arg1_ma1dd93ee28ff0716, 0.0F, 1.0F, 0.0F);
   }

   protected int getBlockLightLevel(DragonFireball arg0_me8fc20d1d37a8189, BlockPos arg1_me8fc20d1d37a8189) {
      return 15;
   }

   @Override
   public EntityRenderState createRenderState() {
      return new EntityRenderState();
   }
}

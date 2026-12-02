package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public abstract class StuckInBodyLayer<M extends PlayerModel> extends RenderLayer<PlayerRenderState, M> {
   private final Model model;
   private final ResourceLocation texture;
   private final StuckInBodyLayer.PlacementStyle placementStyle;

   private void renderStuckItem(
      PoseStack arg0_m65457120b8f1075d,
      MultiBufferSource arg1_m65457120b8f1075d,
      int arg2_m65457120b8f1075d,
      float arg3_m65457120b8f1075d,
      float arg4_m65457120b8f1075d,
      float arg5_m65457120b8f1075d
   ) {
      float local7_1_m65457120b8f1075d = Mth.sqrt(arg3_m65457120b8f1075d * arg3_m65457120b8f1075d + arg5_m65457120b8f1075d * arg5_m65457120b8f1075d);
      float local8_2_m65457120b8f1075d = (float)(Math.atan2(arg3_m65457120b8f1075d, arg5_m65457120b8f1075d) * 180.0 / (float) Math.PI);
      float local9_3_m65457120b8f1075d = (float)(Math.atan2(arg4_m65457120b8f1075d, local7_1_m65457120b8f1075d) * 180.0 / (float) Math.PI);
      arg0_m65457120b8f1075d.mulPose(com.mojang.math.Axis.YP.rotationDegrees(local8_2_m65457120b8f1075d - 90.0F));
      arg0_m65457120b8f1075d.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(local9_3_m65457120b8f1075d));
      this.model
         .renderToBuffer(
            arg0_m65457120b8f1075d, arg1_m65457120b8f1075d.getBuffer(this.model.renderType(this.texture)), arg2_m65457120b8f1075d, OverlayTexture.NO_OVERLAY
         );
   }

   public StuckInBodyLayer(
      LivingEntityRenderer<?, PlayerRenderState, M> arg0_mc96d726c7e002f70,
      Model arg1_mc96d726c7e002f70,
      ResourceLocation arg2_mc96d726c7e002f70,
      StuckInBodyLayer.PlacementStyle arg3_mc96d726c7e002f70
   ) {
      super(arg0_mc96d726c7e002f70);
      this.model = arg1_mc96d726c7e002f70;
      this.texture = arg2_mc96d726c7e002f70;
      this.placementStyle = arg3_mc96d726c7e002f70;
   }

   protected abstract int numStuck(PlayerRenderState var1);

   private static float snapToFace(float arg0_m6497640ea0bc7fec) {
      return arg0_m6497640ea0bc7fec > 0.5F ? 1.0F : 0.5F;
   }

   public void render(
      PoseStack arg0_me32f131398b7a804,
      MultiBufferSource arg1_me32f131398b7a804,
      int arg2_me32f131398b7a804,
      PlayerRenderState arg3_me32f131398b7a804,
      float arg4_me32f131398b7a804,
      float arg5_me32f131398b7a804
   ) {
      int local7_1_me32f131398b7a804 = this.numStuck(arg3_me32f131398b7a804);
      if (local7_1_me32f131398b7a804 > 0) {
         RandomSource local8_2_me32f131398b7a804 = RandomSource.create(arg3_me32f131398b7a804.id);

         for (int local9_3_me32f131398b7a804 = 0; local9_3_me32f131398b7a804 < local7_1_me32f131398b7a804; local9_3_me32f131398b7a804++) {
            ModelPart local10_4_me32f131398b7a804 = this.getParentModel().getRandomBodyPart(local8_2_me32f131398b7a804);
            if (!local10_4_me32f131398b7a804.cubes.isEmpty()) {
               arg0_me32f131398b7a804.pushPose();
               ModelPart.Cube local11_6_me32f131398b7a804 = local10_4_me32f131398b7a804.getRandomCube(local8_2_me32f131398b7a804);
               local10_4_me32f131398b7a804.translateAndRotate(arg0_me32f131398b7a804);
               float local12_7_me32f131398b7a804 = local8_2_me32f131398b7a804.nextFloat();
               float local13_8_me32f131398b7a804 = local8_2_me32f131398b7a804.nextFloat();
               float local14_9_me32f131398b7a804 = local8_2_me32f131398b7a804.nextFloat();
               if (this.placementStyle == StuckInBodyLayer.PlacementStyle.ON_SURFACE) {
                  int local15_10_me32f131398b7a804 = local8_2_me32f131398b7a804.nextInt(3);
                  switch (local15_10_me32f131398b7a804) {
                     case 0:
                        local12_7_me32f131398b7a804 = snapToFace(local12_7_me32f131398b7a804);
                        break;
                     case 1:
                        local13_8_me32f131398b7a804 = snapToFace(local13_8_me32f131398b7a804);
                        break;
                     default:
                        local14_9_me32f131398b7a804 = snapToFace(local14_9_me32f131398b7a804);
                  }
               }

               arg0_me32f131398b7a804.translate(
                  Mth.lerp(local12_7_me32f131398b7a804, local11_6_me32f131398b7a804.minX, local11_6_me32f131398b7a804.maxX) / 16.0F,
                  Mth.lerp(local13_8_me32f131398b7a804, local11_6_me32f131398b7a804.minY, local11_6_me32f131398b7a804.maxY) / 16.0F,
                  Mth.lerp(local14_9_me32f131398b7a804, local11_6_me32f131398b7a804.minZ, local11_6_me32f131398b7a804.maxZ) / 16.0F
               );
               this.renderStuckItem(
                  arg0_me32f131398b7a804,
                  arg1_me32f131398b7a804,
                  arg2_me32f131398b7a804,
                  -(local12_7_me32f131398b7a804 * 2.0F - 1.0F),
                  -(local13_8_me32f131398b7a804 * 2.0F - 1.0F),
                  -(local14_9_me32f131398b7a804 * 2.0F - 1.0F)
               );
               arg0_me32f131398b7a804.popPose();
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum PlacementStyle {
      IN_CUBE,
      ON_SURFACE;
   }
}

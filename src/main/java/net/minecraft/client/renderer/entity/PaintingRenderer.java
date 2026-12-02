package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.PaintingRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.PaintingTextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public class PaintingRenderer extends EntityRenderer<Painting, PaintingRenderState> {
   public void extractRenderState(Painting arg0_mc636ff8355f1938c, PaintingRenderState arg1_mc636ff8355f1938c, float arg2_mc636ff8355f1938c) {
      super.extractRenderState(arg0_mc636ff8355f1938c, arg1_mc636ff8355f1938c, arg2_mc636ff8355f1938c);
      Direction local4_1_mc636ff8355f1938c = arg0_mc636ff8355f1938c.getDirection();
      PaintingVariant local5_2_mc636ff8355f1938c = arg0_mc636ff8355f1938c.getVariant().value();
      arg1_mc636ff8355f1938c.direction = local4_1_mc636ff8355f1938c;
      arg1_mc636ff8355f1938c.variant = local5_2_mc636ff8355f1938c;
      int local6_3_mc636ff8355f1938c = local5_2_mc636ff8355f1938c.width();
      int local7_4_mc636ff8355f1938c = local5_2_mc636ff8355f1938c.height();
      if (arg1_mc636ff8355f1938c.lightCoords.length != local6_3_mc636ff8355f1938c * local7_4_mc636ff8355f1938c) {
         arg1_mc636ff8355f1938c.lightCoords = new int[local6_3_mc636ff8355f1938c * local7_4_mc636ff8355f1938c];
      }

      float local8_6_mc636ff8355f1938c = -local6_3_mc636ff8355f1938c / 2.0F;
      float local9_7_mc636ff8355f1938c = -local7_4_mc636ff8355f1938c / 2.0F;
      Level local10_8_mc636ff8355f1938c = arg0_mc636ff8355f1938c.level();

      for (int local11_9_mc636ff8355f1938c = 0; local11_9_mc636ff8355f1938c < local7_4_mc636ff8355f1938c; local11_9_mc636ff8355f1938c++) {
         for (int local12_10_mc636ff8355f1938c = 0; local12_10_mc636ff8355f1938c < local6_3_mc636ff8355f1938c; local12_10_mc636ff8355f1938c++) {
            float local13_11_mc636ff8355f1938c = local12_10_mc636ff8355f1938c + local8_6_mc636ff8355f1938c + 0.5F;
            float local14_12_mc636ff8355f1938c = local11_9_mc636ff8355f1938c + local9_7_mc636ff8355f1938c + 0.5F;
            int local15_13_mc636ff8355f1938c = arg0_mc636ff8355f1938c.getBlockX();
            int local16_14_mc636ff8355f1938c = Mth.floor(arg0_mc636ff8355f1938c.getY() + local14_12_mc636ff8355f1938c);
            int local17_15_mc636ff8355f1938c = arg0_mc636ff8355f1938c.getBlockZ();
            switch (local4_1_mc636ff8355f1938c) {
               case NORTH:
                  local15_13_mc636ff8355f1938c = Mth.floor(arg0_mc636ff8355f1938c.getX() + local13_11_mc636ff8355f1938c);
                  break;
               case WEST:
                  local17_15_mc636ff8355f1938c = Mth.floor(arg0_mc636ff8355f1938c.getZ() - local13_11_mc636ff8355f1938c);
                  break;
               case SOUTH:
                  local15_13_mc636ff8355f1938c = Mth.floor(arg0_mc636ff8355f1938c.getX() - local13_11_mc636ff8355f1938c);
                  break;
               case EAST:
                  local17_15_mc636ff8355f1938c = Mth.floor(arg0_mc636ff8355f1938c.getZ() + local13_11_mc636ff8355f1938c);
            }

            arg1_mc636ff8355f1938c.lightCoords[local12_10_mc636ff8355f1938c + local11_9_mc636ff8355f1938c * local6_3_mc636ff8355f1938c] = LevelRenderer.getLightColor(
               local10_8_mc636ff8355f1938c, new BlockPos(local15_13_mc636ff8355f1938c, local16_14_mc636ff8355f1938c, local17_15_mc636ff8355f1938c)
            );
         }
      }
   }

   private void vertex(
      PoseStack.Pose arg0_m222bc0af5790e650,
      VertexConsumer arg1_m222bc0af5790e650,
      float arg2_m222bc0af5790e650,
      float arg3_m222bc0af5790e650,
      float arg4_m222bc0af5790e650,
      float arg5_m222bc0af5790e650,
      float arg6_m222bc0af5790e650,
      int arg7_m222bc0af5790e650,
      int arg8_m222bc0af5790e650,
      int arg9_m222bc0af5790e650,
      int arg10_m222bc0af5790e650
   ) {
      arg1_m222bc0af5790e650.addVertex(arg0_m222bc0af5790e650, arg2_m222bc0af5790e650, arg3_m222bc0af5790e650, arg6_m222bc0af5790e650)
         .setColor(-1)
         .setUv(arg4_m222bc0af5790e650, arg5_m222bc0af5790e650)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(arg10_m222bc0af5790e650)
         .setNormal(arg0_m222bc0af5790e650, arg7_m222bc0af5790e650, arg8_m222bc0af5790e650, arg9_m222bc0af5790e650);
   }

   public PaintingRenderer(EntityRendererProvider.Context arg0_m3c0b15dced493cb1) {
      super(arg0_m3c0b15dced493cb1);
   }

   public void render(
      PaintingRenderState arg0_md91c23ec27a5192c, PoseStack arg1_md91c23ec27a5192c, MultiBufferSource arg2_md91c23ec27a5192c, int arg3_md91c23ec27a5192c
   ) {
      PaintingVariant local5_1_md91c23ec27a5192c = arg0_md91c23ec27a5192c.variant;
      if (local5_1_md91c23ec27a5192c != null) {
         arg1_md91c23ec27a5192c.pushPose();
         arg1_md91c23ec27a5192c.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180 - arg0_md91c23ec27a5192c.direction.get2DDataValue() * 90));
         PaintingTextureManager local6_2_md91c23ec27a5192c = Minecraft.getInstance().getPaintingTextures();
         TextureAtlasSprite local7_3_md91c23ec27a5192c = local6_2_md91c23ec27a5192c.getBackSprite();
         VertexConsumer local8_4_md91c23ec27a5192c = arg2_md91c23ec27a5192c.getBuffer(
            RenderType.entitySolidZOffsetForward(local7_3_md91c23ec27a5192c.atlasLocation())
         );
         this.renderPainting(
            arg1_md91c23ec27a5192c,
            local8_4_md91c23ec27a5192c,
            arg0_md91c23ec27a5192c.lightCoords,
            local5_1_md91c23ec27a5192c.width(),
            local5_1_md91c23ec27a5192c.height(),
            local6_2_md91c23ec27a5192c.get(local5_1_md91c23ec27a5192c),
            local7_3_md91c23ec27a5192c
         );
         arg1_md91c23ec27a5192c.popPose();
         super.render(arg0_md91c23ec27a5192c, arg1_md91c23ec27a5192c, arg2_md91c23ec27a5192c, arg3_md91c23ec27a5192c);
      }
   }

   private void renderPainting(
      PoseStack arg0_m36e0d4f1cb52b01c,
      VertexConsumer arg1_m36e0d4f1cb52b01c,
      int[] arg2_m36e0d4f1cb52b01c,
      int arg3_m36e0d4f1cb52b01c,
      int arg4_m36e0d4f1cb52b01c,
      TextureAtlasSprite arg5_m36e0d4f1cb52b01c,
      TextureAtlasSprite arg6_m36e0d4f1cb52b01c
   ) {
      PoseStack.Pose local8_1_m36e0d4f1cb52b01c = arg0_m36e0d4f1cb52b01c.last();
      float local9_2_m36e0d4f1cb52b01c = -arg3_m36e0d4f1cb52b01c / 2.0F;
      float local10_3_m36e0d4f1cb52b01c = -arg4_m36e0d4f1cb52b01c / 2.0F;
      float local11_4_m36e0d4f1cb52b01c = 0.03125F;
      float local12_5_m36e0d4f1cb52b01c = arg6_m36e0d4f1cb52b01c.getU0();
      float local13_6_m36e0d4f1cb52b01c = arg6_m36e0d4f1cb52b01c.getU1();
      float local14_7_m36e0d4f1cb52b01c = arg6_m36e0d4f1cb52b01c.getV0();
      float local15_8_m36e0d4f1cb52b01c = arg6_m36e0d4f1cb52b01c.getV1();
      float local16_9_m36e0d4f1cb52b01c = arg6_m36e0d4f1cb52b01c.getU0();
      float local17_10_m36e0d4f1cb52b01c = arg6_m36e0d4f1cb52b01c.getU1();
      float local18_11_m36e0d4f1cb52b01c = arg6_m36e0d4f1cb52b01c.getV0();
      float local19_12_m36e0d4f1cb52b01c = arg6_m36e0d4f1cb52b01c.getV(0.0625F);
      float local20_13_m36e0d4f1cb52b01c = arg6_m36e0d4f1cb52b01c.getU0();
      float local21_14_m36e0d4f1cb52b01c = arg6_m36e0d4f1cb52b01c.getU(0.0625F);
      float local22_15_m36e0d4f1cb52b01c = arg6_m36e0d4f1cb52b01c.getV0();
      float local23_16_m36e0d4f1cb52b01c = arg6_m36e0d4f1cb52b01c.getV1();
      double local24_17_m36e0d4f1cb52b01c = 1.0 / arg3_m36e0d4f1cb52b01c;
      double local26_18_m36e0d4f1cb52b01c = 1.0 / arg4_m36e0d4f1cb52b01c;

      for (int local28_19_m36e0d4f1cb52b01c = 0; local28_19_m36e0d4f1cb52b01c < arg3_m36e0d4f1cb52b01c; local28_19_m36e0d4f1cb52b01c++) {
         for (int local29_20_m36e0d4f1cb52b01c = 0; local29_20_m36e0d4f1cb52b01c < arg4_m36e0d4f1cb52b01c; local29_20_m36e0d4f1cb52b01c++) {
            float local30_21_m36e0d4f1cb52b01c = local9_2_m36e0d4f1cb52b01c + (local28_19_m36e0d4f1cb52b01c + 1);
            float local31_22_m36e0d4f1cb52b01c = local9_2_m36e0d4f1cb52b01c + local28_19_m36e0d4f1cb52b01c;
            float local32_23_m36e0d4f1cb52b01c = local10_3_m36e0d4f1cb52b01c + (local29_20_m36e0d4f1cb52b01c + 1);
            float local33_24_m36e0d4f1cb52b01c = local10_3_m36e0d4f1cb52b01c + local29_20_m36e0d4f1cb52b01c;
            int local34_25_m36e0d4f1cb52b01c = arg2_m36e0d4f1cb52b01c[local28_19_m36e0d4f1cb52b01c + local29_20_m36e0d4f1cb52b01c * arg3_m36e0d4f1cb52b01c];
            float local35_26_m36e0d4f1cb52b01c = arg5_m36e0d4f1cb52b01c.getU(
               (float)(local24_17_m36e0d4f1cb52b01c * (arg3_m36e0d4f1cb52b01c - local28_19_m36e0d4f1cb52b01c))
            );
            float local36_27_m36e0d4f1cb52b01c = arg5_m36e0d4f1cb52b01c.getU(
               (float)(local24_17_m36e0d4f1cb52b01c * (arg3_m36e0d4f1cb52b01c - (local28_19_m36e0d4f1cb52b01c + 1)))
            );
            float local37_28_m36e0d4f1cb52b01c = arg5_m36e0d4f1cb52b01c.getV(
               (float)(local26_18_m36e0d4f1cb52b01c * (arg4_m36e0d4f1cb52b01c - local29_20_m36e0d4f1cb52b01c))
            );
            float local38_29_m36e0d4f1cb52b01c = arg5_m36e0d4f1cb52b01c.getV(
               (float)(local26_18_m36e0d4f1cb52b01c * (arg4_m36e0d4f1cb52b01c - (local29_20_m36e0d4f1cb52b01c + 1)))
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local30_21_m36e0d4f1cb52b01c,
               local33_24_m36e0d4f1cb52b01c,
               local36_27_m36e0d4f1cb52b01c,
               local37_28_m36e0d4f1cb52b01c,
               -0.03125F,
               0,
               0,
               -1,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local31_22_m36e0d4f1cb52b01c,
               local33_24_m36e0d4f1cb52b01c,
               local35_26_m36e0d4f1cb52b01c,
               local37_28_m36e0d4f1cb52b01c,
               -0.03125F,
               0,
               0,
               -1,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local31_22_m36e0d4f1cb52b01c,
               local32_23_m36e0d4f1cb52b01c,
               local35_26_m36e0d4f1cb52b01c,
               local38_29_m36e0d4f1cb52b01c,
               -0.03125F,
               0,
               0,
               -1,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local30_21_m36e0d4f1cb52b01c,
               local32_23_m36e0d4f1cb52b01c,
               local36_27_m36e0d4f1cb52b01c,
               local38_29_m36e0d4f1cb52b01c,
               -0.03125F,
               0,
               0,
               -1,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local30_21_m36e0d4f1cb52b01c,
               local32_23_m36e0d4f1cb52b01c,
               local13_6_m36e0d4f1cb52b01c,
               local14_7_m36e0d4f1cb52b01c,
               0.03125F,
               0,
               0,
               1,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local31_22_m36e0d4f1cb52b01c,
               local32_23_m36e0d4f1cb52b01c,
               local12_5_m36e0d4f1cb52b01c,
               local14_7_m36e0d4f1cb52b01c,
               0.03125F,
               0,
               0,
               1,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local31_22_m36e0d4f1cb52b01c,
               local33_24_m36e0d4f1cb52b01c,
               local12_5_m36e0d4f1cb52b01c,
               local15_8_m36e0d4f1cb52b01c,
               0.03125F,
               0,
               0,
               1,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local30_21_m36e0d4f1cb52b01c,
               local33_24_m36e0d4f1cb52b01c,
               local13_6_m36e0d4f1cb52b01c,
               local15_8_m36e0d4f1cb52b01c,
               0.03125F,
               0,
               0,
               1,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local30_21_m36e0d4f1cb52b01c,
               local32_23_m36e0d4f1cb52b01c,
               local16_9_m36e0d4f1cb52b01c,
               local18_11_m36e0d4f1cb52b01c,
               -0.03125F,
               0,
               1,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local31_22_m36e0d4f1cb52b01c,
               local32_23_m36e0d4f1cb52b01c,
               local17_10_m36e0d4f1cb52b01c,
               local18_11_m36e0d4f1cb52b01c,
               -0.03125F,
               0,
               1,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local31_22_m36e0d4f1cb52b01c,
               local32_23_m36e0d4f1cb52b01c,
               local17_10_m36e0d4f1cb52b01c,
               local19_12_m36e0d4f1cb52b01c,
               0.03125F,
               0,
               1,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local30_21_m36e0d4f1cb52b01c,
               local32_23_m36e0d4f1cb52b01c,
               local16_9_m36e0d4f1cb52b01c,
               local19_12_m36e0d4f1cb52b01c,
               0.03125F,
               0,
               1,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local30_21_m36e0d4f1cb52b01c,
               local33_24_m36e0d4f1cb52b01c,
               local16_9_m36e0d4f1cb52b01c,
               local18_11_m36e0d4f1cb52b01c,
               0.03125F,
               0,
               -1,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local31_22_m36e0d4f1cb52b01c,
               local33_24_m36e0d4f1cb52b01c,
               local17_10_m36e0d4f1cb52b01c,
               local18_11_m36e0d4f1cb52b01c,
               0.03125F,
               0,
               -1,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local31_22_m36e0d4f1cb52b01c,
               local33_24_m36e0d4f1cb52b01c,
               local17_10_m36e0d4f1cb52b01c,
               local19_12_m36e0d4f1cb52b01c,
               -0.03125F,
               0,
               -1,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local30_21_m36e0d4f1cb52b01c,
               local33_24_m36e0d4f1cb52b01c,
               local16_9_m36e0d4f1cb52b01c,
               local19_12_m36e0d4f1cb52b01c,
               -0.03125F,
               0,
               -1,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local30_21_m36e0d4f1cb52b01c,
               local32_23_m36e0d4f1cb52b01c,
               local21_14_m36e0d4f1cb52b01c,
               local22_15_m36e0d4f1cb52b01c,
               0.03125F,
               -1,
               0,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local30_21_m36e0d4f1cb52b01c,
               local33_24_m36e0d4f1cb52b01c,
               local21_14_m36e0d4f1cb52b01c,
               local23_16_m36e0d4f1cb52b01c,
               0.03125F,
               -1,
               0,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local30_21_m36e0d4f1cb52b01c,
               local33_24_m36e0d4f1cb52b01c,
               local20_13_m36e0d4f1cb52b01c,
               local23_16_m36e0d4f1cb52b01c,
               -0.03125F,
               -1,
               0,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local30_21_m36e0d4f1cb52b01c,
               local32_23_m36e0d4f1cb52b01c,
               local20_13_m36e0d4f1cb52b01c,
               local22_15_m36e0d4f1cb52b01c,
               -0.03125F,
               -1,
               0,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local31_22_m36e0d4f1cb52b01c,
               local32_23_m36e0d4f1cb52b01c,
               local21_14_m36e0d4f1cb52b01c,
               local22_15_m36e0d4f1cb52b01c,
               -0.03125F,
               1,
               0,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local31_22_m36e0d4f1cb52b01c,
               local33_24_m36e0d4f1cb52b01c,
               local21_14_m36e0d4f1cb52b01c,
               local23_16_m36e0d4f1cb52b01c,
               -0.03125F,
               1,
               0,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local31_22_m36e0d4f1cb52b01c,
               local33_24_m36e0d4f1cb52b01c,
               local20_13_m36e0d4f1cb52b01c,
               local23_16_m36e0d4f1cb52b01c,
               0.03125F,
               1,
               0,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
            this.vertex(
               local8_1_m36e0d4f1cb52b01c,
               arg1_m36e0d4f1cb52b01c,
               local31_22_m36e0d4f1cb52b01c,
               local32_23_m36e0d4f1cb52b01c,
               local20_13_m36e0d4f1cb52b01c,
               local22_15_m36e0d4f1cb52b01c,
               0.03125F,
               1,
               0,
               0,
               local34_25_m36e0d4f1cb52b01c
            );
         }
      }
   }

   public PaintingRenderState createRenderState() {
      return new PaintingRenderState();
   }
}

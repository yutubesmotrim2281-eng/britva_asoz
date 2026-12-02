package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractSignRenderer implements BlockEntityRenderer<SignBlockEntity> {
   private static final int BLACK_TEXT_OUTLINE_COLOR = -988212;
   private static final int OUTLINE_RENDER_DISTANCE = Mth.square(16);
   private final Font font;

   protected void renderSign(
      PoseStack arg0_m658c6032dec6b38e,
      MultiBufferSource arg1_m658c6032dec6b38e,
      int arg2_m658c6032dec6b38e,
      int arg3_m658c6032dec6b38e,
      WoodType arg4_m658c6032dec6b38e,
      Model arg5_m658c6032dec6b38e
   ) {
      arg0_m658c6032dec6b38e.pushPose();
      float local7_1_m658c6032dec6b38e = this.getSignModelRenderScale();
      arg0_m658c6032dec6b38e.scale(local7_1_m658c6032dec6b38e, -local7_1_m658c6032dec6b38e, -local7_1_m658c6032dec6b38e);
      Material local8_2_m658c6032dec6b38e = this.getSignMaterial(arg4_m658c6032dec6b38e);
      VertexConsumer local9_3_m658c6032dec6b38e = local8_2_m658c6032dec6b38e.buffer(arg1_m658c6032dec6b38e, arg5_m658c6032dec6b38e::renderType);
      arg5_m658c6032dec6b38e.renderToBuffer(arg0_m658c6032dec6b38e, local9_3_m658c6032dec6b38e, arg2_m658c6032dec6b38e, arg3_m658c6032dec6b38e);
      arg0_m658c6032dec6b38e.popPose();
   }

   protected abstract float getSignTextRenderScale();

   private void renderSignWithText(
      SignBlockEntity arg0_m3f4a771fa8490ace,
      PoseStack arg1_m3f4a771fa8490ace,
      MultiBufferSource arg2_m3f4a771fa8490ace,
      int arg3_m3f4a771fa8490ace,
      int arg4_m3f4a771fa8490ace,
      BlockState arg5_m3f4a771fa8490ace,
      SignBlock arg6_m3f4a771fa8490ace,
      WoodType arg7_m3f4a771fa8490ace,
      Model arg8_m3f4a771fa8490ace
   ) {
      arg1_m3f4a771fa8490ace.pushPose();
      this.translateSign(arg1_m3f4a771fa8490ace, -arg6_m3f4a771fa8490ace.getYRotationDegrees(arg5_m3f4a771fa8490ace), arg5_m3f4a771fa8490ace);
      this.renderSign(
         arg1_m3f4a771fa8490ace, arg2_m3f4a771fa8490ace, arg3_m3f4a771fa8490ace, arg4_m3f4a771fa8490ace, arg7_m3f4a771fa8490ace, arg8_m3f4a771fa8490ace
      );
      this.renderSignText(
         arg0_m3f4a771fa8490ace.getBlockPos(),
         arg0_m3f4a771fa8490ace.getFrontText(),
         arg1_m3f4a771fa8490ace,
         arg2_m3f4a771fa8490ace,
         arg3_m3f4a771fa8490ace,
         arg0_m3f4a771fa8490ace.getTextLineHeight(),
         arg0_m3f4a771fa8490ace.getMaxTextLineWidth(),
         true
      );
      this.renderSignText(
         arg0_m3f4a771fa8490ace.getBlockPos(),
         arg0_m3f4a771fa8490ace.getBackText(),
         arg1_m3f4a771fa8490ace,
         arg2_m3f4a771fa8490ace,
         arg3_m3f4a771fa8490ace,
         arg0_m3f4a771fa8490ace.getTextLineHeight(),
         arg0_m3f4a771fa8490ace.getMaxTextLineWidth(),
         false
      );
      arg1_m3f4a771fa8490ace.popPose();
   }

   protected abstract float getSignModelRenderScale();

   public void render(
      SignBlockEntity arg0_mc4b7182ba4cc1dd5,
      float arg1_mc4b7182ba4cc1dd5,
      PoseStack arg2_mc4b7182ba4cc1dd5,
      MultiBufferSource arg3_mc4b7182ba4cc1dd5,
      int arg4_mc4b7182ba4cc1dd5,
      int arg5_mc4b7182ba4cc1dd5
   ) {
      BlockState local7_1_mc4b7182ba4cc1dd5 = arg0_mc4b7182ba4cc1dd5.getBlockState();
      SignBlock local8_2_mc4b7182ba4cc1dd5 = (SignBlock)local7_1_mc4b7182ba4cc1dd5.getBlock();
      Model local9_3_mc4b7182ba4cc1dd5 = this.getSignModel(local7_1_mc4b7182ba4cc1dd5, local8_2_mc4b7182ba4cc1dd5.type());
      this.renderSignWithText(
         arg0_mc4b7182ba4cc1dd5,
         arg2_mc4b7182ba4cc1dd5,
         arg3_mc4b7182ba4cc1dd5,
         arg4_mc4b7182ba4cc1dd5,
         arg5_mc4b7182ba4cc1dd5,
         local7_1_mc4b7182ba4cc1dd5,
         local8_2_mc4b7182ba4cc1dd5,
         local8_2_mc4b7182ba4cc1dd5.type(),
         local9_3_mc4b7182ba4cc1dd5
      );
   }

   protected abstract Model getSignModel(BlockState var1, WoodType var2);

   protected abstract Vec3 getTextOffset();

   protected abstract Material getSignMaterial(WoodType var1);

   public static int getDarkColor(SignText arg0_ma3a28497151175d6) {
      int local1_1_ma3a28497151175d6 = arg0_ma3a28497151175d6.getColor().getTextColor();
      if (local1_1_ma3a28497151175d6 == DyeColor.BLACK.getTextColor() && arg0_ma3a28497151175d6.hasGlowingText()) {
         return -988212;
      }

      double local2_3_ma3a28497151175d6 = 0.4;
      int local4_4_ma3a28497151175d6 = (int)(ARGB.red(local1_1_ma3a28497151175d6) * 0.4);
      int local5_5_ma3a28497151175d6 = (int)(ARGB.green(local1_1_ma3a28497151175d6) * 0.4);
      int local6_6_ma3a28497151175d6 = (int)(ARGB.blue(local1_1_ma3a28497151175d6) * 0.4);
      return ARGB.color(0, local4_4_ma3a28497151175d6, local5_5_ma3a28497151175d6, local6_6_ma3a28497151175d6);
   }

   private void translateSignText(PoseStack arg0_m68a49977105a35c4, boolean arg1_m68a49977105a35c4, Vec3 arg2_m68a49977105a35c4) {
      if (!arg1_m68a49977105a35c4) {
         arg0_m68a49977105a35c4.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F));
      }

      float local4_2_m68a49977105a35c4 = 0.015625F * this.getSignTextRenderScale();
      arg0_m68a49977105a35c4.translate(arg2_m68a49977105a35c4);
      arg0_m68a49977105a35c4.scale(local4_2_m68a49977105a35c4, -local4_2_m68a49977105a35c4, local4_2_m68a49977105a35c4);
   }

   private void renderSignText(
      BlockPos arg0_me35a7b9a2860515d,
      SignText arg1_me35a7b9a2860515d,
      PoseStack arg2_me35a7b9a2860515d,
      MultiBufferSource arg3_me35a7b9a2860515d,
      int arg4_me35a7b9a2860515d,
      int arg5_me35a7b9a2860515d,
      int arg6_me35a7b9a2860515d,
      boolean arg7_me35a7b9a2860515d
   ) {
      arg2_me35a7b9a2860515d.pushPose();
      this.translateSignText(arg2_me35a7b9a2860515d, arg7_me35a7b9a2860515d, this.getTextOffset());
      int local9_1_me35a7b9a2860515d = getDarkColor(arg1_me35a7b9a2860515d);
      int local10_2_me35a7b9a2860515d = 4 * arg5_me35a7b9a2860515d / 2;
      FormattedCharSequence[] local11_3_me35a7b9a2860515d = arg1_me35a7b9a2860515d.getRenderMessages(
         Minecraft.getInstance().isTextFilteringEnabled(), arg1_mb2e8842561556c7e -> {
            List<FormattedCharSequence> local3_1_mb2e8842561556c7e = this.font.split(arg1_mb2e8842561556c7e, arg6_me35a7b9a2860515d);
            return local3_1_mb2e8842561556c7e.isEmpty() ? FormattedCharSequence.EMPTY : local3_1_mb2e8842561556c7e.get(0);
         }
      );
      int local12_4_me35a7b9a2860515d;
      boolean local13_5_me35a7b9a2860515d;
      int local14_6_me35a7b9a2860515d;
      if (arg1_me35a7b9a2860515d.hasGlowingText()) {
         local12_4_me35a7b9a2860515d = arg1_me35a7b9a2860515d.getColor().getTextColor();
         local13_5_me35a7b9a2860515d = isOutlineVisible(arg0_me35a7b9a2860515d, local12_4_me35a7b9a2860515d);
         local14_6_me35a7b9a2860515d = 15728880;
      } else {
         local12_4_me35a7b9a2860515d = local9_1_me35a7b9a2860515d;
         local13_5_me35a7b9a2860515d = false;
         local14_6_me35a7b9a2860515d = arg4_me35a7b9a2860515d;
      }

      for (int local15_11_me35a7b9a2860515d = 0; local15_11_me35a7b9a2860515d < 4; local15_11_me35a7b9a2860515d++) {
         FormattedCharSequence local16_12_me35a7b9a2860515d = local11_3_me35a7b9a2860515d[local15_11_me35a7b9a2860515d];
         float local17_13_me35a7b9a2860515d = -this.font.width(local16_12_me35a7b9a2860515d) / 2;
         if (local13_5_me35a7b9a2860515d) {
            this.font
               .drawInBatch8xOutline(
                  local16_12_me35a7b9a2860515d,
                  local17_13_me35a7b9a2860515d,
                  local15_11_me35a7b9a2860515d * arg5_me35a7b9a2860515d - local10_2_me35a7b9a2860515d,
                  local12_4_me35a7b9a2860515d,
                  local9_1_me35a7b9a2860515d,
                  arg2_me35a7b9a2860515d.last().pose(),
                  arg3_me35a7b9a2860515d,
                  local14_6_me35a7b9a2860515d
               );
         } else {
            this.font
               .drawInBatch(
                  local16_12_me35a7b9a2860515d,
                  local17_13_me35a7b9a2860515d,
                  local15_11_me35a7b9a2860515d * arg5_me35a7b9a2860515d - local10_2_me35a7b9a2860515d,
                  local12_4_me35a7b9a2860515d,
                  false,
                  arg2_me35a7b9a2860515d.last().pose(),
                  arg3_me35a7b9a2860515d,
                  Font.DisplayMode.POLYGON_OFFSET,
                  0,
                  local14_6_me35a7b9a2860515d
               );
         }
      }

      arg2_me35a7b9a2860515d.popPose();
   }

   private static boolean isOutlineVisible(BlockPos arg0_m27f81e60ac26f41a, int arg1_m27f81e60ac26f41a) {
      if (arg1_m27f81e60ac26f41a == DyeColor.BLACK.getTextColor()) {
         return true;
      }

      Minecraft local2_2_m27f81e60ac26f41a = Minecraft.getInstance();
      LocalPlayer local3_3_m27f81e60ac26f41a = local2_2_m27f81e60ac26f41a.player;
      if (local3_3_m27f81e60ac26f41a != null && local2_2_m27f81e60ac26f41a.options.getCameraType().isFirstPerson() && local3_3_m27f81e60ac26f41a.isScoping()) {
         return true;
      }

      Entity local4_5_m27f81e60ac26f41a = local2_2_m27f81e60ac26f41a.getCameraEntity();
      return local4_5_m27f81e60ac26f41a != null && local4_5_m27f81e60ac26f41a.distanceToSqr(Vec3.atCenterOf(arg0_m27f81e60ac26f41a)) < OUTLINE_RENDER_DISTANCE;
   }

   protected abstract void translateSign(PoseStack var1, float var2, BlockState var3);

   public AbstractSignRenderer(BlockEntityRendererProvider.Context arg0_ma2081edfa30e9414) {
      this.font = arg0_ma2081edfa30e9414.getFont();
   }
}

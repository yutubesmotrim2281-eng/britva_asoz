package net.minecraft.client.renderer;

import britva.client.BritvaClient;
import britva.client.event.impl.OverlayRenderEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import com.mojang.math.Axis;
import sg.ShaderPackManager;

@OnlyIn(Dist.CLIENT)
public class ScreenEffectRenderer {
   private static final ResourceLocation UNDERWATER_LOCATION = ResourceLocation.withDefaultNamespace("textures/misc/underwater.png");

   private static void renderFire(PoseStack arg0_m85d1c59d3da620be, MultiBufferSource arg1_m85d1c59d3da620be) {
      OverlayRenderEvent local2_1_m85d1c59d3da620be = new OverlayRenderEvent(OverlayRenderEvent.OverlayType.FIRE_OVERLAY);
      BritvaClient.getInstance().getEventBus().post(local2_1_m85d1c59d3da620be);
      if (local2_1_m85d1c59d3da620be.isCancelled()) {
         local2_1_m85d1c59d3da620be.setCancelled(false);
      } else {
         TextureAtlasSprite local3_3_m85d1c59d3da620be = ModelBakery.FIRE_1.sprite();
         VertexConsumer local4_4_m85d1c59d3da620be = arg1_m85d1c59d3da620be.getBuffer(RenderType.fireScreenEffect(local3_3_m85d1c59d3da620be.atlasLocation()));
         float local5_5_m85d1c59d3da620be = local3_3_m85d1c59d3da620be.getU0();
         float local6_6_m85d1c59d3da620be = local3_3_m85d1c59d3da620be.getU1();
         float local7_7_m85d1c59d3da620be = (local5_5_m85d1c59d3da620be + local6_6_m85d1c59d3da620be) / 2.0F;
         float local8_8_m85d1c59d3da620be = local3_3_m85d1c59d3da620be.getV0();
         float local9_9_m85d1c59d3da620be = local3_3_m85d1c59d3da620be.getV1();
         float local10_10_m85d1c59d3da620be = (local8_8_m85d1c59d3da620be + local9_9_m85d1c59d3da620be) / 2.0F;
         float local11_11_m85d1c59d3da620be = local3_3_m85d1c59d3da620be.uvShrinkRatio();
         float local12_12_m85d1c59d3da620be = Mth.lerp(local11_11_m85d1c59d3da620be, local5_5_m85d1c59d3da620be, local7_7_m85d1c59d3da620be);
         float local13_13_m85d1c59d3da620be = Mth.lerp(local11_11_m85d1c59d3da620be, local6_6_m85d1c59d3da620be, local7_7_m85d1c59d3da620be);
         float local14_14_m85d1c59d3da620be = Mth.lerp(local11_11_m85d1c59d3da620be, local8_8_m85d1c59d3da620be, local10_10_m85d1c59d3da620be);
         float local15_15_m85d1c59d3da620be = Mth.lerp(local11_11_m85d1c59d3da620be, local9_9_m85d1c59d3da620be, local10_10_m85d1c59d3da620be);
         float local16_16_m85d1c59d3da620be = 1.0F;

         for (int local17_17_m85d1c59d3da620be = 0; local17_17_m85d1c59d3da620be < 2; local17_17_m85d1c59d3da620be++) {
            arg0_m85d1c59d3da620be.pushPose();
            float local18_18_m85d1c59d3da620be = -0.5F;
            float local19_19_m85d1c59d3da620be = 0.5F;
            float local20_20_m85d1c59d3da620be = -0.5F;
            float local21_21_m85d1c59d3da620be = 0.5F;
            float local22_22_m85d1c59d3da620be = -0.5F;
            arg0_m85d1c59d3da620be.translate(-(local17_17_m85d1c59d3da620be * 2 - 1) * 0.24F, -0.3F, 0.0F);
            arg0_m85d1c59d3da620be.mulPose(com.mojang.math.Axis.YP.rotationDegrees((local17_17_m85d1c59d3da620be * 2 - 1) * 10.0F));
            Matrix4f local23_23_m85d1c59d3da620be = arg0_m85d1c59d3da620be.last().pose();
            local4_4_m85d1c59d3da620be.addVertex(local23_23_m85d1c59d3da620be, -0.5F, -0.5F, -0.5F)
               .setUv(local13_13_m85d1c59d3da620be, local15_15_m85d1c59d3da620be)
               .setColor(1.0F, 1.0F, 1.0F, 0.9F);
            local4_4_m85d1c59d3da620be.addVertex(local23_23_m85d1c59d3da620be, 0.5F, -0.5F, -0.5F)
               .setUv(local12_12_m85d1c59d3da620be, local15_15_m85d1c59d3da620be)
               .setColor(1.0F, 1.0F, 1.0F, 0.9F);
            local4_4_m85d1c59d3da620be.addVertex(local23_23_m85d1c59d3da620be, 0.5F, 0.5F, -0.5F)
               .setUv(local12_12_m85d1c59d3da620be, local14_14_m85d1c59d3da620be)
               .setColor(1.0F, 1.0F, 1.0F, 0.9F);
            local4_4_m85d1c59d3da620be.addVertex(local23_23_m85d1c59d3da620be, -0.5F, 0.5F, -0.5F)
               .setUv(local13_13_m85d1c59d3da620be, local14_14_m85d1c59d3da620be)
               .setColor(1.0F, 1.0F, 1.0F, 0.9F);
            arg0_m85d1c59d3da620be.popPose();
         }
      }
   }

   private static void renderTex(TextureAtlasSprite arg0_mfd5e5ca6ce5678cd, PoseStack arg1_mfd5e5ca6ce5678cd, MultiBufferSource arg2_mfd5e5ca6ce5678cd) {
      float local3_1_mfd5e5ca6ce5678cd = 0.1F;
      int local4_2_mfd5e5ca6ce5678cd = ARGB.colorFromFloat(1.0F, 0.1F, 0.1F, 0.1F);
      float local5_3_mfd5e5ca6ce5678cd = -1.0F;
      float local6_4_mfd5e5ca6ce5678cd = 1.0F;
      float local7_5_mfd5e5ca6ce5678cd = -1.0F;
      float local8_6_mfd5e5ca6ce5678cd = 1.0F;
      float local9_7_mfd5e5ca6ce5678cd = -0.5F;
      float local10_8_mfd5e5ca6ce5678cd = arg0_mfd5e5ca6ce5678cd.getU0();
      float local11_9_mfd5e5ca6ce5678cd = arg0_mfd5e5ca6ce5678cd.getU1();
      float local12_10_mfd5e5ca6ce5678cd = arg0_mfd5e5ca6ce5678cd.getV0();
      float local13_11_mfd5e5ca6ce5678cd = arg0_mfd5e5ca6ce5678cd.getV1();
      Matrix4f local14_12_mfd5e5ca6ce5678cd = arg1_mfd5e5ca6ce5678cd.last().pose();
      VertexConsumer local15_13_mfd5e5ca6ce5678cd = arg2_mfd5e5ca6ce5678cd.getBuffer(RenderType.blockScreenEffect(arg0_mfd5e5ca6ce5678cd.atlasLocation()));
      local15_13_mfd5e5ca6ce5678cd.addVertex(local14_12_mfd5e5ca6ce5678cd, -1.0F, -1.0F, -0.5F)
         .setUv(local11_9_mfd5e5ca6ce5678cd, local13_11_mfd5e5ca6ce5678cd)
         .setColor(local4_2_mfd5e5ca6ce5678cd);
      local15_13_mfd5e5ca6ce5678cd.addVertex(local14_12_mfd5e5ca6ce5678cd, 1.0F, -1.0F, -0.5F)
         .setUv(local10_8_mfd5e5ca6ce5678cd, local13_11_mfd5e5ca6ce5678cd)
         .setColor(local4_2_mfd5e5ca6ce5678cd);
      local15_13_mfd5e5ca6ce5678cd.addVertex(local14_12_mfd5e5ca6ce5678cd, 1.0F, 1.0F, -0.5F)
         .setUv(local10_8_mfd5e5ca6ce5678cd, local12_10_mfd5e5ca6ce5678cd)
         .setColor(local4_2_mfd5e5ca6ce5678cd);
      local15_13_mfd5e5ca6ce5678cd.addVertex(local14_12_mfd5e5ca6ce5678cd, -1.0F, 1.0F, -0.5F)
         .setUv(local11_9_mfd5e5ca6ce5678cd, local12_10_mfd5e5ca6ce5678cd)
         .setColor(local4_2_mfd5e5ca6ce5678cd);
   }

   public static void renderScreenEffect(Minecraft arg0_m502a354f8d8f18e9, PoseStack arg1_m502a354f8d8f18e9, MultiBufferSource arg2_m502a354f8d8f18e9) {
      Player local3_1_m502a354f8d8f18e9 = arg0_m502a354f8d8f18e9.player;
      if (!local3_1_m502a354f8d8f18e9.noPhysics) {
         BlockState local4_2_m502a354f8d8f18e9 = getViewBlockingState(local3_1_m502a354f8d8f18e9);
         if (local4_2_m502a354f8d8f18e9 != null) {
            renderTex(
               arg0_m502a354f8d8f18e9.getBlockRenderer().getBlockModelShaper().getParticleIcon(local4_2_m502a354f8d8f18e9),
               arg1_m502a354f8d8f18e9,
               arg2_m502a354f8d8f18e9
            );
         }
      }

      if (!arg0_m502a354f8d8f18e9.player.isSpectator()) {
         if (arg0_m502a354f8d8f18e9.player.isEyeInFluid(FluidTags.WATER) && sg.ShaderPackManager.shouldRenderUnderwaterOverlay()) {
            renderWater(arg0_m502a354f8d8f18e9, arg1_m502a354f8d8f18e9, arg2_m502a354f8d8f18e9);
         }

         if (arg0_m502a354f8d8f18e9.player.isOnFire()) {
            renderFire(arg1_m502a354f8d8f18e9, arg2_m502a354f8d8f18e9);
         }
      }
   }

   private static void renderWater(Minecraft arg0_m4564980d770a3c8f, PoseStack arg1_m4564980d770a3c8f, MultiBufferSource arg2_m4564980d770a3c8f) {
      BlockPos local3_1_m4564980d770a3c8f = BlockPos.containing(
         arg0_m4564980d770a3c8f.player.getX(), arg0_m4564980d770a3c8f.player.getEyeY(), arg0_m4564980d770a3c8f.player.getZ()
      );
      float local4_2_m4564980d770a3c8f = LightTexture.getBrightness(
         arg0_m4564980d770a3c8f.player.level().dimensionType(), arg0_m4564980d770a3c8f.player.level().getMaxLocalRawBrightness(local3_1_m4564980d770a3c8f)
      );
      int local5_3_m4564980d770a3c8f = ARGB.colorFromFloat(0.1F, local4_2_m4564980d770a3c8f, local4_2_m4564980d770a3c8f, local4_2_m4564980d770a3c8f);
      float local6_4_m4564980d770a3c8f = 4.0F;
      float local7_5_m4564980d770a3c8f = -1.0F;
      float local8_6_m4564980d770a3c8f = 1.0F;
      float local9_7_m4564980d770a3c8f = -1.0F;
      float local10_8_m4564980d770a3c8f = 1.0F;
      float local11_9_m4564980d770a3c8f = -0.5F;
      float local12_10_m4564980d770a3c8f = -arg0_m4564980d770a3c8f.player.getYRot() / 64.0F;
      float local13_11_m4564980d770a3c8f = arg0_m4564980d770a3c8f.player.getXRot() / 64.0F;
      Matrix4f local14_12_m4564980d770a3c8f = arg1_m4564980d770a3c8f.last().pose();
      VertexConsumer local15_13_m4564980d770a3c8f = arg2_m4564980d770a3c8f.getBuffer(RenderType.blockScreenEffect(UNDERWATER_LOCATION));
      local15_13_m4564980d770a3c8f.addVertex(local14_12_m4564980d770a3c8f, -1.0F, -1.0F, -0.5F)
         .setUv(4.0F + local12_10_m4564980d770a3c8f, 4.0F + local13_11_m4564980d770a3c8f)
         .setColor(local5_3_m4564980d770a3c8f);
      local15_13_m4564980d770a3c8f.addVertex(local14_12_m4564980d770a3c8f, 1.0F, -1.0F, -0.5F)
         .setUv(0.0F + local12_10_m4564980d770a3c8f, 4.0F + local13_11_m4564980d770a3c8f)
         .setColor(local5_3_m4564980d770a3c8f);
      local15_13_m4564980d770a3c8f.addVertex(local14_12_m4564980d770a3c8f, 1.0F, 1.0F, -0.5F)
         .setUv(0.0F + local12_10_m4564980d770a3c8f, 0.0F + local13_11_m4564980d770a3c8f)
         .setColor(local5_3_m4564980d770a3c8f);
      local15_13_m4564980d770a3c8f.addVertex(local14_12_m4564980d770a3c8f, -1.0F, 1.0F, -0.5F)
         .setUv(4.0F + local12_10_m4564980d770a3c8f, 0.0F + local13_11_m4564980d770a3c8f)
         .setColor(local5_3_m4564980d770a3c8f);
   }

   @Nullable
   private static BlockState getViewBlockingState(Player arg0_m6416cdc9da5389af) {
      BlockPos.MutableBlockPos local1_1_m6416cdc9da5389af = new BlockPos.MutableBlockPos();

      for (int local2_2_m6416cdc9da5389af = 0; local2_2_m6416cdc9da5389af < 8; local2_2_m6416cdc9da5389af++) {
         double local3_3_m6416cdc9da5389af = arg0_m6416cdc9da5389af.getX()
            + ((local2_2_m6416cdc9da5389af >> 0) % 2 - 0.5F) * arg0_m6416cdc9da5389af.getBbWidth() * 0.8F;
         double local5_4_m6416cdc9da5389af = arg0_m6416cdc9da5389af.getEyeY()
            + ((local2_2_m6416cdc9da5389af >> 1) % 2 - 0.5F) * 0.1F * arg0_m6416cdc9da5389af.getScale();
         double local7_5_m6416cdc9da5389af = arg0_m6416cdc9da5389af.getZ()
            + ((local2_2_m6416cdc9da5389af >> 2) % 2 - 0.5F) * arg0_m6416cdc9da5389af.getBbWidth() * 0.8F;
         local1_1_m6416cdc9da5389af.set(local3_3_m6416cdc9da5389af, local5_4_m6416cdc9da5389af, local7_5_m6416cdc9da5389af);
         BlockState local9_6_m6416cdc9da5389af = arg0_m6416cdc9da5389af.level().getBlockState(local1_1_m6416cdc9da5389af);
         if (local9_6_m6416cdc9da5389af.getRenderShape() != RenderShape.INVISIBLE
            && local9_6_m6416cdc9da5389af.isViewBlocking(arg0_m6416cdc9da5389af.level(), local1_1_m6416cdc9da5389af)) {
            return local9_6_m6416cdc9da5389af;
         }
      }

      return null;
   }
}

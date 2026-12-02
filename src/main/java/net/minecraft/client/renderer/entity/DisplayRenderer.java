package net.minecraft.client.renderer.entity;

import britva.client.module.impl.render.NameTags;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.state.BlockDisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.DisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemDisplayEntityRenderState;
import net.minecraft.client.renderer.entity.state.TextDisplayEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Display;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import com.mojang.math.Axis;

@OnlyIn(Dist.CLIENT)
public abstract class DisplayRenderer<T extends Display, S, ST extends DisplayEntityRenderState> extends EntityRenderer<T, ST> {
   private final EntityRenderDispatcher entityRenderDispatcher;

   private static int getBrightnessOverride(Display arg0_m373068255810235e) {
      Display.RenderState local1_1_m373068255810235e = arg0_m373068255810235e.renderState();
      return local1_1_m373068255810235e != null ? local1_1_m373068255810235e.brightnessOverride() : -1;
   }

   protected float getShadowStrength(ST arg0_mb2063ac17af6098f) {
      Display.RenderState local2_1_mb2063ac17af6098f = arg0_mb2063ac17af6098f.renderState;
      return local2_1_mb2063ac17af6098f == null ? 0.0F : local2_1_mb2063ac17af6098f.shadowStrength().get(arg0_mb2063ac17af6098f.interpolationProgress);
   }

   private static <T extends Display> float entityYRot(T arg0_mc96f7bd3634fea40, float arg1_mc96f7bd3634fea40) {
      return arg0_mc96f7bd3634fea40.getYRot(arg1_mc96f7bd3634fea40);
   }

   protected DisplayRenderer(EntityRendererProvider.Context arg0_m3e576a70e89cefa6) {
      super(arg0_m3e576a70e89cefa6);
      this.entityRenderDispatcher = arg0_m3e576a70e89cefa6.getEntityRenderDispatcher();
   }

   private static <T extends Display> float entityXRot(T arg0_mbc6ce12b4561cf6b, float arg1_mbc6ce12b4561cf6b) {
      return arg0_mbc6ce12b4561cf6b.getXRot(arg1_mbc6ce12b4561cf6b);
   }

   protected float getShadowRadius(ST arg0_m61e77f3b1ec4cacc) {
      Display.RenderState local2_1_m61e77f3b1ec4cacc = arg0_m61e77f3b1ec4cacc.renderState;
      return local2_1_m61e77f3b1ec4cacc == null ? 0.0F : local2_1_m61e77f3b1ec4cacc.shadowRadius().get(arg0_m61e77f3b1ec4cacc.interpolationProgress);
   }

   public void render(ST arg0_mce4a94032c1ada51, PoseStack arg1_mce4a94032c1ada51, MultiBufferSource arg2_mce4a94032c1ada51, int arg3_mce4a94032c1ada51) {
      Display.RenderState local5_1_mce4a94032c1ada51 = arg0_mce4a94032c1ada51.renderState;
      if (local5_1_mce4a94032c1ada51 != null && arg0_mce4a94032c1ada51.hasSubState()) {
         float local6_2_mce4a94032c1ada51 = arg0_mce4a94032c1ada51.interpolationProgress;
         super.render(arg0_mce4a94032c1ada51, arg1_mce4a94032c1ada51, arg2_mce4a94032c1ada51, arg3_mce4a94032c1ada51);
         arg1_mce4a94032c1ada51.pushPose();
         arg1_mce4a94032c1ada51.mulPose(this.calculateOrientation(local5_1_mce4a94032c1ada51, arg0_mce4a94032c1ada51, new Quaternionf()));
         Transformation local7_3_mce4a94032c1ada51 = local5_1_mce4a94032c1ada51.transformation().get(local6_2_mce4a94032c1ada51);
         arg1_mce4a94032c1ada51.mulPose(local7_3_mce4a94032c1ada51.getMatrix());
         this.renderInner(arg0_mce4a94032c1ada51, arg1_mce4a94032c1ada51, arg2_mce4a94032c1ada51, arg3_mce4a94032c1ada51, local6_2_mce4a94032c1ada51);
         arg1_mce4a94032c1ada51.popPose();
      }
   }

   private Quaternionf calculateOrientation(Display.RenderState arg0_mf0c219632d96f358, ST arg1_mf0c219632d96f358, Quaternionf arg2_mf0c219632d96f358) {
      Camera local4_1_mf0c219632d96f358 = this.entityRenderDispatcher.camera;

      return switch (arg0_mf0c219632d96f358.billboardConstraints()) {
         case FIXED -> arg2_mf0c219632d96f358.rotationYXZ(
            (float) (-Math.PI / 180.0) * arg1_mf0c219632d96f358.entityYRot, (float) (Math.PI / 180.0) * arg1_mf0c219632d96f358.entityXRot, 0.0F
         );
         case HORIZONTAL -> arg2_mf0c219632d96f358.rotationYXZ(
            (float) (-Math.PI / 180.0) * arg1_mf0c219632d96f358.entityYRot, (float) (Math.PI / 180.0) * cameraXRot(local4_1_mf0c219632d96f358), 0.0F
         );
         case VERTICAL -> arg2_mf0c219632d96f358.rotationYXZ(
            (float) (-Math.PI / 180.0) * cameraYrot(local4_1_mf0c219632d96f358), (float) (Math.PI / 180.0) * arg1_mf0c219632d96f358.entityXRot, 0.0F
         );
         case CENTER -> arg2_mf0c219632d96f358.rotationYXZ(
            (float) (-Math.PI / 180.0) * cameraYrot(local4_1_mf0c219632d96f358), (float) (Math.PI / 180.0) * cameraXRot(local4_1_mf0c219632d96f358), 0.0F
         );
      };
   }

   private static float cameraYrot(Camera arg0_m07644f1c0910cd56) {
      return arg0_m07644f1c0910cd56.getYRot() - 180.0F;
   }

   public void extractRenderState(T arg0_m2a47d760bbbfb322, ST arg1_m2a47d760bbbfb322, float arg2_m2a47d760bbbfb322) {
      super.extractRenderState(arg0_m2a47d760bbbfb322, arg1_m2a47d760bbbfb322, arg2_m2a47d760bbbfb322);
      arg1_m2a47d760bbbfb322.renderState = arg0_m2a47d760bbbfb322.renderState();
      arg1_m2a47d760bbbfb322.interpolationProgress = arg0_m2a47d760bbbfb322.calculateInterpolationProgress(arg2_m2a47d760bbbfb322);
      arg1_m2a47d760bbbfb322.entityYRot = entityYRot(arg0_m2a47d760bbbfb322, arg2_m2a47d760bbbfb322);
      arg1_m2a47d760bbbfb322.entityXRot = entityXRot(arg0_m2a47d760bbbfb322, arg2_m2a47d760bbbfb322);
   }

   protected int getBlockLightLevel(T arg0_m30bb6ad00e073588, BlockPos arg1_m30bb6ad00e073588) {
      int local3_1_m30bb6ad00e073588 = getBrightnessOverride(arg0_m30bb6ad00e073588);
      return local3_1_m30bb6ad00e073588 != -1
         ? LightTexture.block(local3_1_m30bb6ad00e073588)
         : super.getBlockLightLevel(arg0_m30bb6ad00e073588, arg1_m30bb6ad00e073588);
   }

   protected int getSkyLightLevel(T arg0_m33f5b4e0de48f6f9, BlockPos arg1_m33f5b4e0de48f6f9) {
      int local3_1_m33f5b4e0de48f6f9 = getBrightnessOverride(arg0_m33f5b4e0de48f6f9);
      return local3_1_m33f5b4e0de48f6f9 != -1
         ? LightTexture.sky(local3_1_m33f5b4e0de48f6f9)
         : super.getSkyLightLevel(arg0_m33f5b4e0de48f6f9, arg1_m33f5b4e0de48f6f9);
   }

   private static float cameraXRot(Camera arg0_m216bc476d0928911) {
      return -arg0_m216bc476d0928911.getXRot();
   }

   protected AABB getBoundingBoxForCulling(T arg0_ma8a058f20e46c987) {
      return arg0_ma8a058f20e46c987.getBoundingBoxForCulling();
   }

   protected abstract void renderInner(ST var1, PoseStack var2, MultiBufferSource var3, int var4, float var5);

   protected boolean affectedByCulling(T arg0_m395bf802c9e5a563) {
      return arg0_m395bf802c9e5a563.affectedByCulling();
   }

   @OnlyIn(Dist.CLIENT)
   public static class BlockDisplayRenderer extends DisplayRenderer<Display.BlockDisplay, Display.BlockDisplay.BlockRenderState, BlockDisplayEntityRenderState> {
      private final BlockRenderDispatcher blockRenderer;

      public void renderInner(
         BlockDisplayEntityRenderState arg0_m9aa04a0f860e9767,
         PoseStack arg1_m9aa04a0f860e9767,
         MultiBufferSource arg2_m9aa04a0f860e9767,
         int arg3_m9aa04a0f860e9767,
         float arg4_m9aa04a0f860e9767
      ) {
         this.blockRenderer
            .renderSingleBlock(
               arg0_m9aa04a0f860e9767.blockRenderState.blockState(),
               arg1_m9aa04a0f860e9767,
               arg2_m9aa04a0f860e9767,
               arg3_m9aa04a0f860e9767,
               OverlayTexture.NO_OVERLAY
            );
      }

      public void extractRenderState(
         Display.BlockDisplay arg0_m09efc553a0a2b853, BlockDisplayEntityRenderState arg1_m09efc553a0a2b853, float arg2_m09efc553a0a2b853
      ) {
         super.extractRenderState(arg0_m09efc553a0a2b853, arg1_m09efc553a0a2b853, arg2_m09efc553a0a2b853);
         arg1_m09efc553a0a2b853.blockRenderState = arg0_m09efc553a0a2b853.blockRenderState();
      }

      public BlockDisplayEntityRenderState createRenderState() {
         return new BlockDisplayEntityRenderState();
      }

      protected BlockDisplayRenderer(EntityRendererProvider.Context arg0_mbcc101162f92a83c) {
         super(arg0_mbcc101162f92a83c);
         this.blockRenderer = arg0_mbcc101162f92a83c.getBlockRenderDispatcher();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class ItemDisplayRenderer extends DisplayRenderer<Display.ItemDisplay, Display.ItemDisplay.ItemRenderState, ItemDisplayEntityRenderState> {
      private final ItemModelResolver itemModelResolver;

      public void extractRenderState(
         Display.ItemDisplay arg0_mf37ce56c527685f2, ItemDisplayEntityRenderState arg1_mf37ce56c527685f2, float arg2_mf37ce56c527685f2
      ) {
         super.extractRenderState(arg0_mf37ce56c527685f2, arg1_mf37ce56c527685f2, arg2_mf37ce56c527685f2);
         Display.ItemDisplay.ItemRenderState local4_1_mf37ce56c527685f2 = arg0_mf37ce56c527685f2.itemRenderState();
         if (local4_1_mf37ce56c527685f2 != null) {
            this.itemModelResolver
               .updateForNonLiving(
                  arg1_mf37ce56c527685f2.item, local4_1_mf37ce56c527685f2.itemStack(), local4_1_mf37ce56c527685f2.itemTransform(), arg0_mf37ce56c527685f2
               );
         } else {
            arg1_mf37ce56c527685f2.item.clear();
         }
      }

      public void renderInner(
         ItemDisplayEntityRenderState arg0_mfa52bfa4f2af0c82,
         PoseStack arg1_mfa52bfa4f2af0c82,
         MultiBufferSource arg2_mfa52bfa4f2af0c82,
         int arg3_mfa52bfa4f2af0c82,
         float arg4_mfa52bfa4f2af0c82
      ) {
         if (!arg0_mfa52bfa4f2af0c82.item.isEmpty()) {
            arg1_mfa52bfa4f2af0c82.mulPose(com.mojang.math.Axis.YP.rotation((float) Math.PI));
            arg0_mfa52bfa4f2af0c82.item.render(arg1_mfa52bfa4f2af0c82, arg2_mfa52bfa4f2af0c82, arg3_mfa52bfa4f2af0c82, OverlayTexture.NO_OVERLAY);
         }
      }

      protected ItemDisplayRenderer(EntityRendererProvider.Context arg0_m8ba4e255d2327a3c) {
         super(arg0_m8ba4e255d2327a3c);
         this.itemModelResolver = arg0_m8ba4e255d2327a3c.getItemModelResolver();
      }

      public ItemDisplayEntityRenderState createRenderState() {
         return new ItemDisplayEntityRenderState();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class TextDisplayRenderer extends DisplayRenderer<Display.TextDisplay, Display.TextDisplay.TextRenderState, TextDisplayEntityRenderState> {
      private final Font font;

      protected TextDisplayRenderer(EntityRendererProvider.Context arg0_ma2d645fd2eb4ca87) {
         super(arg0_ma2d645fd2eb4ca87);
         this.font = arg0_ma2d645fd2eb4ca87.getFont();
      }

      public void renderInner(
         TextDisplayEntityRenderState arg0_mc7660e22dabeac26,
         PoseStack arg1_mc7660e22dabeac26,
         MultiBufferSource arg2_mc7660e22dabeac26,
         int arg3_mc7660e22dabeac26,
         float arg4_mc7660e22dabeac26
      ) {
         if (!NameTags.INSTANCE.get().isActiveForPrimarySession() || !NameTags.shouldCullVanillaNameTag(arg0_mc7660e22dabeac26)) {
            Display.TextDisplay.TextRenderState local6_2_mc7660e22dabeac26 = arg0_mc7660e22dabeac26.textRenderState;
            byte local7_3_mc7660e22dabeac26 = local6_2_mc7660e22dabeac26.flags();
            boolean local8_6_mc7660e22dabeac26 = (local7_3_mc7660e22dabeac26 & 2) != 0;
            boolean local9_9_mc7660e22dabeac26 = (local7_3_mc7660e22dabeac26 & 4) != 0;
            boolean local10_12_mc7660e22dabeac26 = (local7_3_mc7660e22dabeac26 & 1) != 0;
            Display.TextDisplay.Align local11_13_mc7660e22dabeac26 = Display.TextDisplay.getAlign(local7_3_mc7660e22dabeac26);
            byte local12_14_mc7660e22dabeac26 = (byte)local6_2_mc7660e22dabeac26.textOpacity().get(arg4_mc7660e22dabeac26);
            int local13_16_mc7660e22dabeac26;
            if (local9_9_mc7660e22dabeac26) {
               float local14_15_mc7660e22dabeac26 = Minecraft.getInstance().options.getBackgroundOpacity(0.25F);
               local13_16_mc7660e22dabeac26 = (int)(local14_15_mc7660e22dabeac26 * 255.0F) << 24;
            } else {
               local13_16_mc7660e22dabeac26 = local6_2_mc7660e22dabeac26.backgroundColor().get(arg4_mc7660e22dabeac26);
            }

            float local14_19_mc7660e22dabeac26 = 0.0F;
            Matrix4f local15_20_mc7660e22dabeac26 = arg1_mc7660e22dabeac26.last().pose();
            local15_20_mc7660e22dabeac26.rotate((float) Math.PI, 0.0F, 1.0F, 0.0F);
            local15_20_mc7660e22dabeac26.scale(-0.025F, -0.025F, -0.025F);
            Display.TextDisplay.CachedInfo local16_21_mc7660e22dabeac26 = arg0_mc7660e22dabeac26.cachedInfo;
            int local17_22_mc7660e22dabeac26 = 1;
            int local18_23_mc7660e22dabeac26 = 10;
            int local19_24_mc7660e22dabeac26 = local16_21_mc7660e22dabeac26.width();
            int local20_25_mc7660e22dabeac26 = local16_21_mc7660e22dabeac26.lines().size() * local18_23_mc7660e22dabeac26 - 1;
            local15_20_mc7660e22dabeac26.translate(1.0F - local19_24_mc7660e22dabeac26 / 2.0F, -local20_25_mc7660e22dabeac26, 0.0F);
            if (local13_16_mc7660e22dabeac26 != 0) {
               VertexConsumer local21_28_mc7660e22dabeac26 = arg2_mc7660e22dabeac26.getBuffer(
                  local8_6_mc7660e22dabeac26 ? RenderType.textBackgroundSeeThrough() : RenderType.textBackground()
               );
               local21_28_mc7660e22dabeac26.addVertex(local15_20_mc7660e22dabeac26, -1.0F, -1.0F, 0.0F)
                  .setColor(local13_16_mc7660e22dabeac26)
                  .setLight(arg3_mc7660e22dabeac26);
               local21_28_mc7660e22dabeac26.addVertex(local15_20_mc7660e22dabeac26, -1.0F, local20_25_mc7660e22dabeac26, 0.0F)
                  .setColor(local13_16_mc7660e22dabeac26)
                  .setLight(arg3_mc7660e22dabeac26);
               local21_28_mc7660e22dabeac26.addVertex(local15_20_mc7660e22dabeac26, local19_24_mc7660e22dabeac26, local20_25_mc7660e22dabeac26, 0.0F)
                  .setColor(local13_16_mc7660e22dabeac26)
                  .setLight(arg3_mc7660e22dabeac26);
               local21_28_mc7660e22dabeac26.addVertex(local15_20_mc7660e22dabeac26, local19_24_mc7660e22dabeac26, -1.0F, 0.0F)
                  .setColor(local13_16_mc7660e22dabeac26)
                  .setLight(arg3_mc7660e22dabeac26);
            }

            for (Display.TextDisplay.CachedLine local22_31_mc7660e22dabeac26 : local16_21_mc7660e22dabeac26.lines()) {
               float local23_37_mc7660e22dabeac26 = switch (local11_13_mc7660e22dabeac26) {
                  case LEFT -> 0.0F;
                  case RIGHT -> local19_24_mc7660e22dabeac26 - local22_31_mc7660e22dabeac26.width();
                  case CENTER -> local19_24_mc7660e22dabeac26 / 2.0F - local22_31_mc7660e22dabeac26.width() / 2.0F;
               };
               this.font
                  .drawInBatch(
                     local22_31_mc7660e22dabeac26.contents(),
                     local23_37_mc7660e22dabeac26,
                     local14_19_mc7660e22dabeac26,
                     local12_14_mc7660e22dabeac26 << 24 | 16777215,
                     local10_12_mc7660e22dabeac26,
                     local15_20_mc7660e22dabeac26,
                     arg2_mc7660e22dabeac26,
                     local8_6_mc7660e22dabeac26 ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.POLYGON_OFFSET,
                     0,
                     arg3_mc7660e22dabeac26
                  );
               local14_19_mc7660e22dabeac26 += local18_23_mc7660e22dabeac26;
            }
         }
      }

      public TextDisplayEntityRenderState createRenderState() {
         return new TextDisplayEntityRenderState();
      }

      private Display.TextDisplay.CachedInfo splitLines(Component arg0_mfdcf32afc35fcb09, int arg1_mfdcf32afc35fcb09) {
         List<FormattedCharSequence> local3_1_mfdcf32afc35fcb09 = this.font.split(arg0_mfdcf32afc35fcb09, arg1_mfdcf32afc35fcb09);
         List<Display.TextDisplay.CachedLine> local4_2_mfdcf32afc35fcb09 = new ArrayList<>(local3_1_mfdcf32afc35fcb09.size());
         int local5_3_mfdcf32afc35fcb09 = 0;

         for (FormattedCharSequence local7_5_mfdcf32afc35fcb09 : local3_1_mfdcf32afc35fcb09) {
            int local8_6_mfdcf32afc35fcb09 = this.font.width(local7_5_mfdcf32afc35fcb09);
            local5_3_mfdcf32afc35fcb09 = Math.max(local5_3_mfdcf32afc35fcb09, local8_6_mfdcf32afc35fcb09);
            local4_2_mfdcf32afc35fcb09.add(new Display.TextDisplay.CachedLine(local7_5_mfdcf32afc35fcb09, local8_6_mfdcf32afc35fcb09));
         }

         return new Display.TextDisplay.CachedInfo(local4_2_mfdcf32afc35fcb09, local5_3_mfdcf32afc35fcb09);
      }

      public void extractRenderState(
         Display.TextDisplay arg0_mc6a636c0a203d121, TextDisplayEntityRenderState arg1_mc6a636c0a203d121, float arg2_mc6a636c0a203d121
      ) {
         super.extractRenderState(arg0_mc6a636c0a203d121, arg1_mc6a636c0a203d121, arg2_mc6a636c0a203d121);
         arg1_mc6a636c0a203d121.textRenderState = arg0_mc6a636c0a203d121.textRenderState();
         arg1_mc6a636c0a203d121.cachedInfo = arg0_mc6a636c0a203d121.cacheDisplay(this::splitLines);
      }
   }
}

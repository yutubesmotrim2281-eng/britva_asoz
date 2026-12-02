package net.minecraft.client.gui;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Vector2ic;
import com.mojang.blaze3d.platform.Lighting;
import sg.UiRenderer;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public class GuiGraphics {
   public static final float MAX_GUI_Z = 10000.0F;
   public static final float MIN_GUI_Z = -10000.0F;
   private static final int EXTRA_SPACE_AFTER_FIRST_TOOLTIP_LINE = 2;
   private final Minecraft minecraft;
   private final PoseStack pose;
   private final MultiBufferSource.BufferSource bufferSource;
   private final GuiGraphics.ScissorStack scissorStack = new GuiGraphics.ScissorStack();
   private final GuiSpriteManager sprites;
   private final ItemStackRenderState scratchItemStackRenderState = new ItemStackRenderState();

   public void renderFakeItem(ItemStack arg0_md37105afda94b470, int arg1_md37105afda94b470, int arg2_md37105afda94b470, int arg3_md37105afda94b470) {
      this.renderItem(null, this.minecraft.level, arg0_md37105afda94b470, arg1_md37105afda94b470, arg2_md37105afda94b470, arg3_md37105afda94b470);
   }

   private void renderItemState(
      ItemStackRenderState arg0_m15410652ea59c02a,
      ItemStack arg1_m15410652ea59c02a,
      int arg2_m15410652ea59c02a,
      int arg3_m15410652ea59c02a,
      int arg4_m15410652ea59c02a,
      int arg5_m15410652ea59c02a,
      int arg6_m15410652ea59c02a
   ) {
      if (arg0_m15410652ea59c02a != null && !arg0_m15410652ea59c02a.isEmpty()) {
         this.pose.pushPose();
         this.pose.translate(arg2_m15410652ea59c02a + 8, arg3_m15410652ea59c02a + 8, 150 + (arg0_m15410652ea59c02a.isGui3d() ? arg5_m15410652ea59c02a : 0));
         MultiBufferSource local8_5_m15410652ea59c02a = this.bufferSource;
         boolean local9_6_m15410652ea59c02a = false;
         if (arg6_m15410652ea59c02a != -1) {
            local9_6_m15410652ea59c02a = ARGB.alpha(arg6_m15410652ea59c02a) < 255;
            local8_5_m15410652ea59c02a = new GuiGraphics.TintMultiBufferSource(this.bufferSource, arg6_m15410652ea59c02a, local9_6_m15410652ea59c02a);
         }

         ItemRenderer.setRenderItemGui(true);

         try {
            if (local9_6_m15410652ea59c02a) {
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
            }

            this.pose.scale(16.0F, -16.0F, 16.0F);
            boolean local10_14_m15410652ea59c02a = !arg0_m15410652ea59c02a.usesBlockLight();
            if (local10_14_m15410652ea59c02a) {
               this.flush();
               com.mojang.blaze3d.platform.Lighting.setupForFlatItems();
            }

            arg0_m15410652ea59c02a.render(this.pose, local8_5_m15410652ea59c02a, 15728880, OverlayTexture.NO_OVERLAY);
            this.flush();
            if (local10_14_m15410652ea59c02a) {
               com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
            }
         } catch (Throwable local10_19_m15410652ea59c02a) {
            CrashReport local11_20_m15410652ea59c02a = CrashReport.forThrowable(local10_19_m15410652ea59c02a, "Rendering cached item");
            CrashReportCategory local12_21_m15410652ea59c02a = local11_20_m15410652ea59c02a.addCategory("Cached item being rendered");
            local12_21_m15410652ea59c02a.setDetail("Item Type", () -> String.valueOf(arg1_m15410652ea59c02a.getItem()));
            local12_21_m15410652ea59c02a.setDetail("Item Components", () -> String.valueOf(arg1_m15410652ea59c02a.getComponents()));
            local12_21_m15410652ea59c02a.setDetail("Item Foil", () -> String.valueOf(arg1_m15410652ea59c02a.hasFoil()));
            throw new ReportedException(local11_20_m15410652ea59c02a);
         } finally {
            if (local9_6_m15410652ea59c02a) {
               RenderSystem.disableBlend();
            }

            ItemRenderer.setRenderItemGui(false);
         }

         this.pose.popPose();
      }
   }

   public void endFlatItems() {
      this.flush();
      ItemRenderer.setRenderItemGui(false);
      com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
   }

   public void blit(
      Function<ResourceLocation, RenderType> arg0_m68f8fa1d8a3387ad,
      ResourceLocation arg1_m68f8fa1d8a3387ad,
      int arg2_m68f8fa1d8a3387ad,
      int arg3_m68f8fa1d8a3387ad,
      float arg4_m68f8fa1d8a3387ad,
      float arg5_m68f8fa1d8a3387ad,
      int arg6_m68f8fa1d8a3387ad,
      int arg7_m68f8fa1d8a3387ad,
      int arg8_m68f8fa1d8a3387ad,
      int arg9_m68f8fa1d8a3387ad,
      int arg10_m68f8fa1d8a3387ad,
      int arg11_m68f8fa1d8a3387ad
   ) {
      this.blit(
         arg0_m68f8fa1d8a3387ad,
         arg1_m68f8fa1d8a3387ad,
         arg2_m68f8fa1d8a3387ad,
         arg3_m68f8fa1d8a3387ad,
         arg4_m68f8fa1d8a3387ad,
         arg5_m68f8fa1d8a3387ad,
         arg6_m68f8fa1d8a3387ad,
         arg7_m68f8fa1d8a3387ad,
         arg8_m68f8fa1d8a3387ad,
         arg9_m68f8fa1d8a3387ad,
         arg10_m68f8fa1d8a3387ad,
         arg11_m68f8fa1d8a3387ad,
         -1
      );
   }

   public void renderTooltip(
      Font arg0_mc5515bb7a1c965d4,
      List<FormattedCharSequence> arg1_mc5515bb7a1c965d4,
      ClientTooltipPositioner arg2_mc5515bb7a1c965d4,
      int arg3_mc5515bb7a1c965d4,
      int arg4_mc5515bb7a1c965d4
   ) {
      if (!sg.VanillaUiSkinRenderer.isActive() || !sg.VanillaUiSkinRenderer.drawTooltip(this, arg1_mc5515bb7a1c965d4, arg3_mc5515bb7a1c965d4, arg4_mc5515bb7a1c965d4)) {
         this.renderTooltipInternal(
            arg0_mc5515bb7a1c965d4,
            arg1_mc5515bb7a1c965d4.stream().map(ClientTooltipComponent::create).collect(Collectors.toList()),
            arg3_mc5515bb7a1c965d4,
            arg4_mc5515bb7a1c965d4,
            arg2_mc5515bb7a1c965d4,
            null
         );
      }
   }

   public void blitSprite(
      Function<ResourceLocation, RenderType> arg0_mef45762702256b34,
      ResourceLocation arg1_mef45762702256b34,
      int arg2_mef45762702256b34,
      int arg3_mef45762702256b34,
      int arg4_mef45762702256b34,
      int arg5_mef45762702256b34,
      int arg6_mef45762702256b34
   ) {
      TextureAtlasSprite local8_1_mef45762702256b34 = this.sprites.getSprite(arg1_mef45762702256b34);
      GuiSpriteScaling local9_2_mef45762702256b34 = this.sprites.getSpriteScaling(local8_1_mef45762702256b34);
      if (local9_2_mef45762702256b34 instanceof GuiSpriteScaling.Stretch) {
         this.blitSprite(
            arg0_mef45762702256b34,
            local8_1_mef45762702256b34,
            arg2_mef45762702256b34,
            arg3_mef45762702256b34,
            arg4_mef45762702256b34,
            arg5_mef45762702256b34,
            arg6_mef45762702256b34
         );
      } else if (local9_2_mef45762702256b34 instanceof GuiSpriteScaling.Tile local10_4_mef45762702256b34) {
         this.blitTiledSprite(
            arg0_mef45762702256b34,
            local8_1_mef45762702256b34,
            arg2_mef45762702256b34,
            arg3_mef45762702256b34,
            arg4_mef45762702256b34,
            arg5_mef45762702256b34,
            0,
            0,
            local10_4_mef45762702256b34.width(),
            local10_4_mef45762702256b34.height(),
            local10_4_mef45762702256b34.width(),
            local10_4_mef45762702256b34.height(),
            arg6_mef45762702256b34
         );
      } else if (local9_2_mef45762702256b34 instanceof GuiSpriteScaling.NineSlice local11_6_mef45762702256b34) {
         this.blitNineSlicedSprite(
            arg0_mef45762702256b34,
            local8_1_mef45762702256b34,
            local11_6_mef45762702256b34,
            arg2_mef45762702256b34,
            arg3_mef45762702256b34,
            arg4_mef45762702256b34,
            arg5_mef45762702256b34,
            arg6_mef45762702256b34
         );
      }
   }

   private void blitTiledSprite(
      Function<ResourceLocation, RenderType> arg0_m09811fdaebfa06f2,
      TextureAtlasSprite arg1_m09811fdaebfa06f2,
      int arg2_m09811fdaebfa06f2,
      int arg3_m09811fdaebfa06f2,
      int arg4_m09811fdaebfa06f2,
      int arg5_m09811fdaebfa06f2,
      int arg6_m09811fdaebfa06f2,
      int arg7_m09811fdaebfa06f2,
      int arg8_m09811fdaebfa06f2,
      int arg9_m09811fdaebfa06f2,
      int arg10_m09811fdaebfa06f2,
      int arg11_m09811fdaebfa06f2,
      int arg12_m09811fdaebfa06f2
   ) {
      if (arg4_m09811fdaebfa06f2 > 0 && arg5_m09811fdaebfa06f2 > 0) {
         if (arg8_m09811fdaebfa06f2 <= 0 || arg9_m09811fdaebfa06f2 <= 0) {
            throw new IllegalArgumentException("Tiled sprite texture size must be positive, got " + arg8_m09811fdaebfa06f2 + "x" + arg9_m09811fdaebfa06f2);
         }

         for (int local14_1_m09811fdaebfa06f2 = 0; local14_1_m09811fdaebfa06f2 < arg4_m09811fdaebfa06f2; local14_1_m09811fdaebfa06f2 += arg8_m09811fdaebfa06f2) {
            int local15_2_m09811fdaebfa06f2 = Math.min(arg8_m09811fdaebfa06f2, arg4_m09811fdaebfa06f2 - local14_1_m09811fdaebfa06f2);

            for (int local16_3_m09811fdaebfa06f2 = 0;
               local16_3_m09811fdaebfa06f2 < arg5_m09811fdaebfa06f2;
               local16_3_m09811fdaebfa06f2 += arg9_m09811fdaebfa06f2
            ) {
               int local17_4_m09811fdaebfa06f2 = Math.min(arg9_m09811fdaebfa06f2, arg5_m09811fdaebfa06f2 - local16_3_m09811fdaebfa06f2);
               this.blitSprite(
                  arg0_m09811fdaebfa06f2,
                  arg1_m09811fdaebfa06f2,
                  arg10_m09811fdaebfa06f2,
                  arg11_m09811fdaebfa06f2,
                  arg6_m09811fdaebfa06f2,
                  arg7_m09811fdaebfa06f2,
                  arg2_m09811fdaebfa06f2 + local14_1_m09811fdaebfa06f2,
                  arg3_m09811fdaebfa06f2 + local16_3_m09811fdaebfa06f2,
                  local15_2_m09811fdaebfa06f2,
                  local17_4_m09811fdaebfa06f2,
                  arg12_m09811fdaebfa06f2
               );
            }
         }
      }
   }

   public void drawWordWrap(
      Font arg0_md18b6ade29f5ce47,
      FormattedText arg1_md18b6ade29f5ce47,
      int arg2_md18b6ade29f5ce47,
      int arg3_md18b6ade29f5ce47,
      int arg4_md18b6ade29f5ce47,
      int arg5_md18b6ade29f5ce47,
      boolean arg6_md18b6ade29f5ce47
   ) {
      for (FormattedCharSequence local9_2_md18b6ade29f5ce47 : arg0_md18b6ade29f5ce47.split(arg1_md18b6ade29f5ce47, arg4_md18b6ade29f5ce47)) {
         this.drawString(
            arg0_md18b6ade29f5ce47, local9_2_md18b6ade29f5ce47, arg2_md18b6ade29f5ce47, arg3_md18b6ade29f5ce47, arg5_md18b6ade29f5ce47, arg6_md18b6ade29f5ce47
         );
         arg3_md18b6ade29f5ce47 += 9;
      }
   }

   public void renderItem(ItemStack arg0_m7b30e1fbc68677df, int arg1_m7b30e1fbc68677df, int arg2_m7b30e1fbc68677df) {
      this.renderItem(this.minecraft.player, this.minecraft.level, arg0_m7b30e1fbc68677df, arg1_m7b30e1fbc68677df, arg2_m7b30e1fbc68677df, -1);
   }

   public boolean containsPointInScissor(int arg0_me6a51f763cbcf8c4, int arg1_me6a51f763cbcf8c4) {
      return this.scissorStack.containsPoint(arg0_me6a51f763cbcf8c4, arg1_me6a51f763cbcf8c4);
   }

   private void renderItem(
      @Nullable LivingEntity arg0_m10c15286c26ea8e4,
      @Nullable Level arg1_m10c15286c26ea8e4,
      ItemStack arg2_m10c15286c26ea8e4,
      int arg3_m10c15286c26ea8e4,
      int arg4_m10c15286c26ea8e4,
      int arg5_m10c15286c26ea8e4,
      int arg6_m10c15286c26ea8e4
   ) {
      sg.UiRenderer.beforeVanillaDraw(this);
      this.renderItem(
         arg0_m10c15286c26ea8e4,
         arg1_m10c15286c26ea8e4,
         arg2_m10c15286c26ea8e4,
         arg3_m10c15286c26ea8e4,
         arg4_m10c15286c26ea8e4,
         arg5_m10c15286c26ea8e4,
         arg6_m10c15286c26ea8e4,
         1.0F
      );
   }

   public int guiWidth() {
      return this.minecraft.getWindow().getGuiScaledWidth();
   }

   public void drawSpecial(Consumer<MultiBufferSource> arg0_mb3017fc2eac13b0d) {
      arg0_mb3017fc2eac13b0d.accept(this.bufferSource);
      this.bufferSource.endBatch();
   }

   public void renderTooltip(
      Font arg0_m362816aaccfeed77,
      List<Component> arg1_m362816aaccfeed77,
      Optional<TooltipComponent> arg2_m362816aaccfeed77,
      int arg3_m362816aaccfeed77,
      int arg4_m362816aaccfeed77
   ) {
      this.renderTooltip(arg0_m362816aaccfeed77, arg1_m362816aaccfeed77, arg2_m362816aaccfeed77, arg3_m362816aaccfeed77, arg4_m362816aaccfeed77, null);
   }

   public void LoSientoWilson(
      ItemStack arg0_m926c7338153352fb, int arg1_m926c7338153352fb, int arg2_m926c7338153352fb, int arg3_m926c7338153352fb, float arg4_m926c7338153352fb
   ) {
      this.LoSientoWilson(
         this.minecraft.player,
         this.minecraft.level,
         arg0_m926c7338153352fb,
         arg1_m926c7338153352fb,
         arg2_m926c7338153352fb,
         arg3_m926c7338153352fb,
         arg4_m926c7338153352fb
      );
   }

   public void renderItemDecorations(
      Font arg0_m1a53017d80673f92,
      ItemStack arg1_m1a53017d80673f92,
      int arg2_m1a53017d80673f92,
      int arg3_m1a53017d80673f92,
      @Nullable String arg4_m1a53017d80673f92
   ) {
      if (!arg1_m1a53017d80673f92.isEmpty()) {
         this.pose.pushPose();
         this.renderItemBar(arg1_m1a53017d80673f92, arg2_m1a53017d80673f92, arg3_m1a53017d80673f92);
         this.renderItemCount(arg0_m1a53017d80673f92, arg1_m1a53017d80673f92, arg2_m1a53017d80673f92, arg3_m1a53017d80673f92, arg4_m1a53017d80673f92);
         this.renderItemCooldown(arg1_m1a53017d80673f92, arg2_m1a53017d80673f92, arg3_m1a53017d80673f92);
         this.pose.popPose();
      }
   }

   public void fillGradient(
      int arg0_mea1d6c161efaf552,
      int arg1_mea1d6c161efaf552,
      int arg2_mea1d6c161efaf552,
      int arg3_mea1d6c161efaf552,
      int arg4_mea1d6c161efaf552,
      int arg5_mea1d6c161efaf552
   ) {
      this.fillGradient(
         arg0_mea1d6c161efaf552, arg1_mea1d6c161efaf552, arg2_mea1d6c161efaf552, arg3_mea1d6c161efaf552, 0, arg4_mea1d6c161efaf552, arg5_mea1d6c161efaf552
      );
   }

   private VertexConsumer britvaBuffer(RenderType arg0_m72e44ecc58a4f1fb) {
      sg.UiRenderer.beforeVanillaDraw(this);
      return this.bufferSource.getBuffer(arg0_m72e44ecc58a4f1fb);
   }

   public void renderTooltip(
      Font arg0_m3a389bda8045df50,
      Component arg1_m3a389bda8045df50,
      int arg2_m3a389bda8045df50,
      int arg3_m3a389bda8045df50,
      @Nullable ResourceLocation arg4_m3a389bda8045df50
   ) {
      this.renderTooltip(
         arg0_m3a389bda8045df50, List.of(arg1_m3a389bda8045df50.getVisualOrderText()), arg2_m3a389bda8045df50, arg3_m3a389bda8045df50, arg4_m3a389bda8045df50
      );
   }

   public int drawString(
      Font arg0_mf52a79115dcf7d15, @Nullable String arg1_mf52a79115dcf7d15, int arg2_mf52a79115dcf7d15, int arg3_mf52a79115dcf7d15, int arg4_mf52a79115dcf7d15
   ) {
      return this.drawString(arg0_mf52a79115dcf7d15, arg1_mf52a79115dcf7d15, arg2_mf52a79115dcf7d15, arg3_mf52a79115dcf7d15, arg4_mf52a79115dcf7d15, true);
   }

   public void blitSprite(
      Function<ResourceLocation, RenderType> arg0_md388fea15e080855,
      TextureAtlasSprite arg1_md388fea15e080855,
      int arg2_md388fea15e080855,
      int arg3_md388fea15e080855,
      int arg4_md388fea15e080855,
      int arg5_md388fea15e080855,
      int arg6_md388fea15e080855
   ) {
      if (arg4_md388fea15e080855 != 0 && arg5_md388fea15e080855 != 0) {
         this.innerBlit(
            arg0_md388fea15e080855,
            arg1_md388fea15e080855.atlasLocation(),
            arg2_md388fea15e080855,
            arg2_md388fea15e080855 + arg4_md388fea15e080855,
            arg3_md388fea15e080855,
            arg3_md388fea15e080855 + arg5_md388fea15e080855,
            arg1_md388fea15e080855.getU0(),
            arg1_md388fea15e080855.getU1(),
            arg1_md388fea15e080855.getV0(),
            arg1_md388fea15e080855.getV1(),
            arg6_md388fea15e080855
         );
      }
   }

   private void renderTooltipInternal(
      Font arg0_m3c07c4a2013bd586,
      List<ClientTooltipComponent> arg1_m3c07c4a2013bd586,
      int arg2_m3c07c4a2013bd586,
      int arg3_m3c07c4a2013bd586,
      ClientTooltipPositioner arg4_m3c07c4a2013bd586,
      @Nullable ResourceLocation arg5_m3c07c4a2013bd586
   ) {
      if (!arg1_m3c07c4a2013bd586.isEmpty()) {
         int local7_1_m3c07c4a2013bd586 = 0;
         int local8_4_m3c07c4a2013bd586 = arg1_m3c07c4a2013bd586.size() == 1 ? -2 : 0;

         for (ClientTooltipComponent local10_6_m3c07c4a2013bd586 : arg1_m3c07c4a2013bd586) {
            int local11_7_m3c07c4a2013bd586 = local10_6_m3c07c4a2013bd586.getWidth(arg0_m3c07c4a2013bd586);
            if (local11_7_m3c07c4a2013bd586 > local7_1_m3c07c4a2013bd586) {
               local7_1_m3c07c4a2013bd586 = local11_7_m3c07c4a2013bd586;
            }

            local8_4_m3c07c4a2013bd586 += local10_6_m3c07c4a2013bd586.getHeight(arg0_m3c07c4a2013bd586);
         }

         int local9_11_m3c07c4a2013bd586 = local7_1_m3c07c4a2013bd586;
         int local10_12_m3c07c4a2013bd586 = local8_4_m3c07c4a2013bd586;
         Vector2ic local11_13_m3c07c4a2013bd586 = arg4_m3c07c4a2013bd586.positionTooltip(
            this.guiWidth(), this.guiHeight(), arg2_m3c07c4a2013bd586, arg3_m3c07c4a2013bd586, local7_1_m3c07c4a2013bd586, local8_4_m3c07c4a2013bd586
         );
         int local12_14_m3c07c4a2013bd586 = local11_13_m3c07c4a2013bd586.x();
         int local13_15_m3c07c4a2013bd586 = local11_13_m3c07c4a2013bd586.y();
         this.pose.pushPose();
         int local14_16_m3c07c4a2013bd586 = 400;
         TooltipRenderUtil.renderTooltipBackground(
            this,
            local12_14_m3c07c4a2013bd586,
            local13_15_m3c07c4a2013bd586,
            local7_1_m3c07c4a2013bd586,
            local8_4_m3c07c4a2013bd586,
            400,
            arg5_m3c07c4a2013bd586
         );
         this.pose.translate(0.0F, 0.0F, 400.0F);
         int local15_17_m3c07c4a2013bd586 = local13_15_m3c07c4a2013bd586;

         for (int local16_18_m3c07c4a2013bd586 = 0; local16_18_m3c07c4a2013bd586 < arg1_m3c07c4a2013bd586.size(); local16_18_m3c07c4a2013bd586++) {
            ClientTooltipComponent local17_19_m3c07c4a2013bd586 = arg1_m3c07c4a2013bd586.get(local16_18_m3c07c4a2013bd586);
            local17_19_m3c07c4a2013bd586.renderText(
               arg0_m3c07c4a2013bd586, local12_14_m3c07c4a2013bd586, local15_17_m3c07c4a2013bd586, this.pose.last().pose(), this.bufferSource
            );
            local15_17_m3c07c4a2013bd586 += local17_19_m3c07c4a2013bd586.getHeight(arg0_m3c07c4a2013bd586) + (local16_18_m3c07c4a2013bd586 == 0 ? 2 : 0);
         }

         local15_17_m3c07c4a2013bd586 = local13_15_m3c07c4a2013bd586;

         for (int local16_24_m3c07c4a2013bd586 = 0; local16_24_m3c07c4a2013bd586 < arg1_m3c07c4a2013bd586.size(); local16_24_m3c07c4a2013bd586++) {
            ClientTooltipComponent local17_25_m3c07c4a2013bd586 = arg1_m3c07c4a2013bd586.get(local16_24_m3c07c4a2013bd586);
            local17_25_m3c07c4a2013bd586.renderImage(
               arg0_m3c07c4a2013bd586,
               local12_14_m3c07c4a2013bd586,
               local15_17_m3c07c4a2013bd586,
               local9_11_m3c07c4a2013bd586,
               local10_12_m3c07c4a2013bd586,
               this
            );
            local15_17_m3c07c4a2013bd586 += local17_25_m3c07c4a2013bd586.getHeight(arg0_m3c07c4a2013bd586) + (local16_24_m3c07c4a2013bd586 == 0 ? 2 : 0);
         }

         this.pose.popPose();
      }
   }

   public void renderTooltip(
      Font arg0_mc000f1c7699fa7f2,
      List<? extends FormattedCharSequence> arg1_mc000f1c7699fa7f2,
      int arg2_mc000f1c7699fa7f2,
      int arg3_mc000f1c7699fa7f2,
      @Nullable ResourceLocation arg4_mc000f1c7699fa7f2
   ) {
      this.renderTooltipInternal(
         arg0_mc000f1c7699fa7f2,
         arg1_mc000f1c7699fa7f2.stream().map(ClientTooltipComponent::create).collect(Collectors.toList()),
         arg2_mc000f1c7699fa7f2,
         arg3_mc000f1c7699fa7f2,
         DefaultTooltipPositioner.INSTANCE,
         arg4_mc000f1c7699fa7f2
      );
   }

   private GuiGraphics(Minecraft arg0_m7a123a38a6628374, PoseStack arg1_m7a123a38a6628374, MultiBufferSource.BufferSource arg2_m7a123a38a6628374) {
      this.minecraft = arg0_m7a123a38a6628374;
      this.pose = arg1_m7a123a38a6628374;
      this.bufferSource = arg2_m7a123a38a6628374;
      this.sprites = arg0_m7a123a38a6628374.getGuiSprites();
   }

   public void renderComponentTooltip(
      Font arg0_me5e49697cbce2f34,
      List<Component> arg1_me5e49697cbce2f34,
      int arg2_me5e49697cbce2f34,
      int arg3_me5e49697cbce2f34,
      @Nullable ResourceLocation arg4_me5e49697cbce2f34
   ) {
      this.renderTooltipInternal(
         arg0_me5e49697cbce2f34,
         arg1_me5e49697cbce2f34.stream().map(Component::getVisualOrderText).map(ClientTooltipComponent::create).toList(),
         arg2_me5e49697cbce2f34,
         arg3_me5e49697cbce2f34,
         DefaultTooltipPositioner.INSTANCE,
         arg4_me5e49697cbce2f34
      );
   }

   private void LoSientoWilson(
      @Nullable LivingEntity arg0_mc631f1927dcfbc26,
      @Nullable Level arg1_mc631f1927dcfbc26,
      ItemStack arg2_mc631f1927dcfbc26,
      int arg3_mc631f1927dcfbc26,
      int arg4_mc631f1927dcfbc26,
      int arg5_mc631f1927dcfbc26,
      int arg6_mc631f1927dcfbc26,
      float arg7_mc631f1927dcfbc26
   ) {
      this.renderItem(
         arg0_mc631f1927dcfbc26,
         arg1_mc631f1927dcfbc26,
         arg2_mc631f1927dcfbc26,
         arg3_mc631f1927dcfbc26,
         arg4_mc631f1927dcfbc26,
         arg5_mc631f1927dcfbc26,
         arg6_mc631f1927dcfbc26,
         arg7_mc631f1927dcfbc26
      );
   }

   public void renderTooltip(Font arg0_m6ff6262e22282889, ItemStack arg1_m6ff6262e22282889, int arg2_m6ff6262e22282889, int arg3_m6ff6262e22282889) {
      this.renderTooltip(
         arg0_m6ff6262e22282889,
         Screen.getTooltipFromItem(this.minecraft, arg1_m6ff6262e22282889),
         arg1_m6ff6262e22282889.getTooltipImage(),
         arg2_m6ff6262e22282889,
         arg3_m6ff6262e22282889,
         arg1_m6ff6262e22282889.get(DataComponents.TOOLTIP_STYLE)
      );
   }

   private void renderItemCount(
      Font arg0_m8c8ce0154383ac9f,
      ItemStack arg1_m8c8ce0154383ac9f,
      int arg2_m8c8ce0154383ac9f,
      int arg3_m8c8ce0154383ac9f,
      @Nullable String arg4_m8c8ce0154383ac9f
   ) {
      if (arg1_m8c8ce0154383ac9f.getCount() != 1 || arg4_m8c8ce0154383ac9f != null) {
         String local6_4_m8c8ce0154383ac9f = arg4_m8c8ce0154383ac9f == null ? String.valueOf(arg1_m8c8ce0154383ac9f.getCount()) : arg4_m8c8ce0154383ac9f;
         this.pose.pushPose();
         this.pose.translate(0.0F, 0.0F, 200.0F);
         this.drawString(
            arg0_m8c8ce0154383ac9f,
            local6_4_m8c8ce0154383ac9f,
            arg2_m8c8ce0154383ac9f + 19 - 2 - arg0_m8c8ce0154383ac9f.width(local6_4_m8c8ce0154383ac9f),
            arg3_m8c8ce0154383ac9f + 6 + 3,
            -1,
            true
         );
         this.pose.popPose();
      }
   }

   public void flush() {
      this.bufferSource.endBatch();
      sg.UiRenderer.afterVanillaFlush(this);
   }

   private void innerBlit(
      Function<ResourceLocation, RenderType> arg0_mf2e3f9f17b9cdfed,
      ResourceLocation arg1_mf2e3f9f17b9cdfed,
      int arg2_mf2e3f9f17b9cdfed,
      int arg3_mf2e3f9f17b9cdfed,
      int arg4_mf2e3f9f17b9cdfed,
      int arg5_mf2e3f9f17b9cdfed,
      float arg6_mf2e3f9f17b9cdfed,
      float arg7_mf2e3f9f17b9cdfed,
      float arg8_mf2e3f9f17b9cdfed,
      float arg9_mf2e3f9f17b9cdfed,
      int arg10_mf2e3f9f17b9cdfed
   ) {
      RenderType local12_1_mf2e3f9f17b9cdfed = arg0_mf2e3f9f17b9cdfed.apply(arg1_mf2e3f9f17b9cdfed);
      Matrix4f local13_2_mf2e3f9f17b9cdfed = this.pose.last().pose();
      VertexConsumer local14_3_mf2e3f9f17b9cdfed = this.britvaBuffer(local12_1_mf2e3f9f17b9cdfed);
      local14_3_mf2e3f9f17b9cdfed.addVertex(local13_2_mf2e3f9f17b9cdfed, arg2_mf2e3f9f17b9cdfed, arg4_mf2e3f9f17b9cdfed, 0.0F)
         .setUv(arg6_mf2e3f9f17b9cdfed, arg8_mf2e3f9f17b9cdfed)
         .setColor(arg10_mf2e3f9f17b9cdfed);
      local14_3_mf2e3f9f17b9cdfed.addVertex(local13_2_mf2e3f9f17b9cdfed, arg2_mf2e3f9f17b9cdfed, arg5_mf2e3f9f17b9cdfed, 0.0F)
         .setUv(arg6_mf2e3f9f17b9cdfed, arg9_mf2e3f9f17b9cdfed)
         .setColor(arg10_mf2e3f9f17b9cdfed);
      local14_3_mf2e3f9f17b9cdfed.addVertex(local13_2_mf2e3f9f17b9cdfed, arg3_mf2e3f9f17b9cdfed, arg5_mf2e3f9f17b9cdfed, 0.0F)
         .setUv(arg7_mf2e3f9f17b9cdfed, arg9_mf2e3f9f17b9cdfed)
         .setColor(arg10_mf2e3f9f17b9cdfed);
      local14_3_mf2e3f9f17b9cdfed.addVertex(local13_2_mf2e3f9f17b9cdfed, arg3_mf2e3f9f17b9cdfed, arg4_mf2e3f9f17b9cdfed, 0.0F)
         .setUv(arg7_mf2e3f9f17b9cdfed, arg8_mf2e3f9f17b9cdfed)
         .setColor(arg10_mf2e3f9f17b9cdfed);
   }

   public int drawStringWithBackdrop(
      Font arg0_m7f3e2f50b46b83d0,
      Component arg1_m7f3e2f50b46b83d0,
      int arg2_m7f3e2f50b46b83d0,
      int arg3_m7f3e2f50b46b83d0,
      int arg4_m7f3e2f50b46b83d0,
      int arg5_m7f3e2f50b46b83d0
   ) {
      int local7_1_m7f3e2f50b46b83d0 = this.minecraft.options.getBackgroundColor(0.0F);
      if (local7_1_m7f3e2f50b46b83d0 != 0) {
         int local8_2_m7f3e2f50b46b83d0 = 2;
         this.fill(
            arg2_m7f3e2f50b46b83d0 - 2,
            arg3_m7f3e2f50b46b83d0 - 2,
            arg2_m7f3e2f50b46b83d0 + arg4_m7f3e2f50b46b83d0 + 2,
            arg3_m7f3e2f50b46b83d0 + 9 + 2,
            ARGB.multiply(local7_1_m7f3e2f50b46b83d0, arg5_m7f3e2f50b46b83d0)
         );
      }

      return this.drawString(arg0_m7f3e2f50b46b83d0, arg1_m7f3e2f50b46b83d0, arg2_m7f3e2f50b46b83d0, arg3_m7f3e2f50b46b83d0, arg5_m7f3e2f50b46b83d0, true);
   }

   public void fillGradient(
      RenderType arg0_m83681609dcc3a6b1,
      int arg1_m83681609dcc3a6b1,
      int arg2_m83681609dcc3a6b1,
      int arg3_m83681609dcc3a6b1,
      int arg4_m83681609dcc3a6b1,
      int arg5_m83681609dcc3a6b1,
      int arg6_m83681609dcc3a6b1,
      int arg7_m83681609dcc3a6b1
   ) {
      VertexConsumer local9_1_m83681609dcc3a6b1 = this.britvaBuffer(arg0_m83681609dcc3a6b1);
      this.fillGradient(
         local9_1_m83681609dcc3a6b1,
         arg1_m83681609dcc3a6b1,
         arg2_m83681609dcc3a6b1,
         arg3_m83681609dcc3a6b1,
         arg4_m83681609dcc3a6b1,
         arg7_m83681609dcc3a6b1,
         arg5_m83681609dcc3a6b1,
         arg6_m83681609dcc3a6b1
      );
   }

   public void fill(
      RenderType arg0_m1a5522b62055f6e1,
      int arg1_m1a5522b62055f6e1,
      int arg2_m1a5522b62055f6e1,
      int arg3_m1a5522b62055f6e1,
      int arg4_m1a5522b62055f6e1,
      int arg5_m1a5522b62055f6e1,
      int arg6_m1a5522b62055f6e1
   ) {
      Matrix4f local8_1_m1a5522b62055f6e1 = this.pose.last().pose();
      if (arg1_m1a5522b62055f6e1 < arg3_m1a5522b62055f6e1) {
         int local9_2_m1a5522b62055f6e1 = arg1_m1a5522b62055f6e1;
         arg1_m1a5522b62055f6e1 = arg3_m1a5522b62055f6e1;
         arg3_m1a5522b62055f6e1 = local9_2_m1a5522b62055f6e1;
      }

      if (arg2_m1a5522b62055f6e1 < arg4_m1a5522b62055f6e1) {
         int local9_4_m1a5522b62055f6e1 = arg2_m1a5522b62055f6e1;
         arg2_m1a5522b62055f6e1 = arg4_m1a5522b62055f6e1;
         arg4_m1a5522b62055f6e1 = local9_4_m1a5522b62055f6e1;
      }

      VertexConsumer local9_6_m1a5522b62055f6e1 = this.britvaBuffer(arg0_m1a5522b62055f6e1);
      local9_6_m1a5522b62055f6e1.addVertex(local8_1_m1a5522b62055f6e1, arg1_m1a5522b62055f6e1, arg2_m1a5522b62055f6e1, arg5_m1a5522b62055f6e1)
         .setColor(arg6_m1a5522b62055f6e1);
      local9_6_m1a5522b62055f6e1.addVertex(local8_1_m1a5522b62055f6e1, arg1_m1a5522b62055f6e1, arg4_m1a5522b62055f6e1, arg5_m1a5522b62055f6e1)
         .setColor(arg6_m1a5522b62055f6e1);
      local9_6_m1a5522b62055f6e1.addVertex(local8_1_m1a5522b62055f6e1, arg3_m1a5522b62055f6e1, arg4_m1a5522b62055f6e1, arg5_m1a5522b62055f6e1)
         .setColor(arg6_m1a5522b62055f6e1);
      local9_6_m1a5522b62055f6e1.addVertex(local8_1_m1a5522b62055f6e1, arg3_m1a5522b62055f6e1, arg2_m1a5522b62055f6e1, arg5_m1a5522b62055f6e1)
         .setColor(arg6_m1a5522b62055f6e1);
   }

   private void renderItemCooldown(ItemStack arg0_m7c838dd1660408ca, int arg1_m7c838dd1660408ca, int arg2_m7c838dd1660408ca) {
      LocalPlayer local4_1_m7c838dd1660408ca = this.minecraft.player;
      float local5_4_m7c838dd1660408ca = local4_1_m7c838dd1660408ca == null
         ? 0.0F
         : local4_1_m7c838dd1660408ca.getCooldowns()
            .getCooldownPercent(arg0_m7c838dd1660408ca, this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true));
      if (local5_4_m7c838dd1660408ca > 0.0F) {
         int local6_5_m7c838dd1660408ca = arg2_m7c838dd1660408ca + Mth.floor(16.0F * (1.0F - local5_4_m7c838dd1660408ca));
         int local7_6_m7c838dd1660408ca = local6_5_m7c838dd1660408ca + Mth.ceil(16.0F * local5_4_m7c838dd1660408ca);
         this.fill(
            RenderType.gui(),
            arg1_m7c838dd1660408ca,
            local6_5_m7c838dd1660408ca,
            arg1_m7c838dd1660408ca + 16,
            local7_6_m7c838dd1660408ca,
            200,
            Integer.MAX_VALUE
         );
      }
   }

   public GuiGraphics(Minecraft arg0_m6888679554ee7025, MultiBufferSource.BufferSource arg1_m6888679554ee7025) {
      this(arg0_m6888679554ee7025, new PoseStack(), arg1_m6888679554ee7025);
   }

   public void renderItemDecorations(Font arg0_mc10017ef8474fc05, ItemStack arg1_mc10017ef8474fc05, int arg2_mc10017ef8474fc05, int arg3_mc10017ef8474fc05) {
      this.renderItemDecorations(arg0_mc10017ef8474fc05, arg1_mc10017ef8474fc05, arg2_mc10017ef8474fc05, arg3_mc10017ef8474fc05, null);
   }

   public void vLine(
      RenderType arg0_me62e7ebab92d0113, int arg1_me62e7ebab92d0113, int arg2_me62e7ebab92d0113, int arg3_me62e7ebab92d0113, int arg4_me62e7ebab92d0113
   ) {
      if (arg3_me62e7ebab92d0113 < arg2_me62e7ebab92d0113) {
         int local6_1_me62e7ebab92d0113 = arg2_me62e7ebab92d0113;
         arg2_me62e7ebab92d0113 = arg3_me62e7ebab92d0113;
         arg3_me62e7ebab92d0113 = local6_1_me62e7ebab92d0113;
      }

      this.fill(
         arg0_me62e7ebab92d0113, arg1_me62e7ebab92d0113, arg2_me62e7ebab92d0113 + 1, arg1_me62e7ebab92d0113 + 1, arg3_me62e7ebab92d0113, arg4_me62e7ebab92d0113
      );
   }

   public void renderItemAlpha(
      ItemStack arg0_mfb6ac634fb99cda7,
      int arg1_mfb6ac634fb99cda7,
      int arg2_mfb6ac634fb99cda7,
      int arg3_mfb6ac634fb99cda7,
      int arg4_mfb6ac634fb99cda7,
      float arg5_mfb6ac634fb99cda7
   ) {
      this.renderItem(
         this.minecraft.player,
         this.minecraft.level,
         arg0_mfb6ac634fb99cda7,
         arg1_mfb6ac634fb99cda7,
         arg2_mfb6ac634fb99cda7,
         arg3_mfb6ac634fb99cda7,
         arg4_mfb6ac634fb99cda7,
         arg5_mfb6ac634fb99cda7
      );
   }

   public void blitSprite(
      Function<ResourceLocation, RenderType> arg0_me269939c859a30ef,
      ResourceLocation arg1_me269939c859a30ef,
      int arg2_me269939c859a30ef,
      int arg3_me269939c859a30ef,
      int arg4_me269939c859a30ef,
      int arg5_me269939c859a30ef,
      int arg6_me269939c859a30ef,
      int arg7_me269939c859a30ef,
      int arg8_me269939c859a30ef,
      int arg9_me269939c859a30ef
   ) {
      TextureAtlasSprite local11_1_me269939c859a30ef = this.sprites.getSprite(arg1_me269939c859a30ef);
      GuiSpriteScaling local12_2_me269939c859a30ef = this.sprites.getSpriteScaling(local11_1_me269939c859a30ef);
      if (local12_2_me269939c859a30ef instanceof GuiSpriteScaling.Stretch) {
         this.blitSprite(
            arg0_me269939c859a30ef,
            local11_1_me269939c859a30ef,
            arg2_me269939c859a30ef,
            arg3_me269939c859a30ef,
            arg4_me269939c859a30ef,
            arg5_me269939c859a30ef,
            arg6_me269939c859a30ef,
            arg7_me269939c859a30ef,
            arg8_me269939c859a30ef,
            arg9_me269939c859a30ef,
            -1
         );
      } else {
         this.enableScissor(
            arg6_me269939c859a30ef, arg7_me269939c859a30ef, arg6_me269939c859a30ef + arg8_me269939c859a30ef, arg7_me269939c859a30ef + arg9_me269939c859a30ef
         );
         this.blitSprite(
            arg0_me269939c859a30ef,
            arg1_me269939c859a30ef,
            arg6_me269939c859a30ef - arg4_me269939c859a30ef,
            arg7_me269939c859a30ef - arg5_me269939c859a30ef,
            arg2_me269939c859a30ef,
            arg3_me269939c859a30ef,
            -1
         );
         this.disableScissor();
      }
   }

   private void blitNineSlicedSprite(
      Function<ResourceLocation, RenderType> arg0_m729f62ea24a99837,
      TextureAtlasSprite arg1_m729f62ea24a99837,
      GuiSpriteScaling.NineSlice arg2_m729f62ea24a99837,
      int arg3_m729f62ea24a99837,
      int arg4_m729f62ea24a99837,
      int arg5_m729f62ea24a99837,
      int arg6_m729f62ea24a99837,
      int arg7_m729f62ea24a99837
   ) {
      GuiSpriteScaling.NineSlice.Border local9_1_m729f62ea24a99837 = arg2_m729f62ea24a99837.border();
      int local10_2_m729f62ea24a99837 = Math.min(local9_1_m729f62ea24a99837.left(), arg5_m729f62ea24a99837 / 2);
      int local11_3_m729f62ea24a99837 = Math.min(local9_1_m729f62ea24a99837.right(), arg5_m729f62ea24a99837 / 2);
      int local12_4_m729f62ea24a99837 = Math.min(local9_1_m729f62ea24a99837.top(), arg6_m729f62ea24a99837 / 2);
      int local13_5_m729f62ea24a99837 = Math.min(local9_1_m729f62ea24a99837.bottom(), arg6_m729f62ea24a99837 / 2);
      if (arg5_m729f62ea24a99837 == arg2_m729f62ea24a99837.width() && arg6_m729f62ea24a99837 == arg2_m729f62ea24a99837.height()) {
         this.blitSprite(
            arg0_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            0,
            0,
            arg3_m729f62ea24a99837,
            arg4_m729f62ea24a99837,
            arg5_m729f62ea24a99837,
            arg6_m729f62ea24a99837,
            arg7_m729f62ea24a99837
         );
      } else if (arg6_m729f62ea24a99837 == arg2_m729f62ea24a99837.height()) {
         this.blitSprite(
            arg0_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            0,
            0,
            arg3_m729f62ea24a99837,
            arg4_m729f62ea24a99837,
            local10_2_m729f62ea24a99837,
            arg6_m729f62ea24a99837,
            arg7_m729f62ea24a99837
         );
         this.blitNineSliceInnerSegment(
            arg0_m729f62ea24a99837,
            arg2_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg3_m729f62ea24a99837 + local10_2_m729f62ea24a99837,
            arg4_m729f62ea24a99837,
            arg5_m729f62ea24a99837 - local11_3_m729f62ea24a99837 - local10_2_m729f62ea24a99837,
            arg6_m729f62ea24a99837,
            local10_2_m729f62ea24a99837,
            0,
            arg2_m729f62ea24a99837.width() - local11_3_m729f62ea24a99837 - local10_2_m729f62ea24a99837,
            arg2_m729f62ea24a99837.height(),
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            arg7_m729f62ea24a99837
         );
         this.blitSprite(
            arg0_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            arg2_m729f62ea24a99837.width() - local11_3_m729f62ea24a99837,
            0,
            arg3_m729f62ea24a99837 + arg5_m729f62ea24a99837 - local11_3_m729f62ea24a99837,
            arg4_m729f62ea24a99837,
            local11_3_m729f62ea24a99837,
            arg6_m729f62ea24a99837,
            arg7_m729f62ea24a99837
         );
      } else if (arg5_m729f62ea24a99837 == arg2_m729f62ea24a99837.width()) {
         this.blitSprite(
            arg0_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            0,
            0,
            arg3_m729f62ea24a99837,
            arg4_m729f62ea24a99837,
            arg5_m729f62ea24a99837,
            local12_4_m729f62ea24a99837,
            arg7_m729f62ea24a99837
         );
         this.blitNineSliceInnerSegment(
            arg0_m729f62ea24a99837,
            arg2_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg3_m729f62ea24a99837,
            arg4_m729f62ea24a99837 + local12_4_m729f62ea24a99837,
            arg5_m729f62ea24a99837,
            arg6_m729f62ea24a99837 - local13_5_m729f62ea24a99837 - local12_4_m729f62ea24a99837,
            0,
            local12_4_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height() - local13_5_m729f62ea24a99837 - local12_4_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            arg7_m729f62ea24a99837
         );
         this.blitSprite(
            arg0_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            0,
            arg2_m729f62ea24a99837.height() - local13_5_m729f62ea24a99837,
            arg3_m729f62ea24a99837,
            arg4_m729f62ea24a99837 + arg6_m729f62ea24a99837 - local13_5_m729f62ea24a99837,
            arg5_m729f62ea24a99837,
            local13_5_m729f62ea24a99837,
            arg7_m729f62ea24a99837
         );
      } else {
         this.blitSprite(
            arg0_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            0,
            0,
            arg3_m729f62ea24a99837,
            arg4_m729f62ea24a99837,
            local10_2_m729f62ea24a99837,
            local12_4_m729f62ea24a99837,
            arg7_m729f62ea24a99837
         );
         this.blitNineSliceInnerSegment(
            arg0_m729f62ea24a99837,
            arg2_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg3_m729f62ea24a99837 + local10_2_m729f62ea24a99837,
            arg4_m729f62ea24a99837,
            arg5_m729f62ea24a99837 - local11_3_m729f62ea24a99837 - local10_2_m729f62ea24a99837,
            local12_4_m729f62ea24a99837,
            local10_2_m729f62ea24a99837,
            0,
            arg2_m729f62ea24a99837.width() - local11_3_m729f62ea24a99837 - local10_2_m729f62ea24a99837,
            local12_4_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            arg7_m729f62ea24a99837
         );
         this.blitSprite(
            arg0_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            arg2_m729f62ea24a99837.width() - local11_3_m729f62ea24a99837,
            0,
            arg3_m729f62ea24a99837 + arg5_m729f62ea24a99837 - local11_3_m729f62ea24a99837,
            arg4_m729f62ea24a99837,
            local11_3_m729f62ea24a99837,
            local12_4_m729f62ea24a99837,
            arg7_m729f62ea24a99837
         );
         this.blitSprite(
            arg0_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            0,
            arg2_m729f62ea24a99837.height() - local13_5_m729f62ea24a99837,
            arg3_m729f62ea24a99837,
            arg4_m729f62ea24a99837 + arg6_m729f62ea24a99837 - local13_5_m729f62ea24a99837,
            local10_2_m729f62ea24a99837,
            local13_5_m729f62ea24a99837,
            arg7_m729f62ea24a99837
         );
         this.blitNineSliceInnerSegment(
            arg0_m729f62ea24a99837,
            arg2_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg3_m729f62ea24a99837 + local10_2_m729f62ea24a99837,
            arg4_m729f62ea24a99837 + arg6_m729f62ea24a99837 - local13_5_m729f62ea24a99837,
            arg5_m729f62ea24a99837 - local11_3_m729f62ea24a99837 - local10_2_m729f62ea24a99837,
            local13_5_m729f62ea24a99837,
            local10_2_m729f62ea24a99837,
            arg2_m729f62ea24a99837.height() - local13_5_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width() - local11_3_m729f62ea24a99837 - local10_2_m729f62ea24a99837,
            local13_5_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            arg7_m729f62ea24a99837
         );
         this.blitSprite(
            arg0_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            arg2_m729f62ea24a99837.width() - local11_3_m729f62ea24a99837,
            arg2_m729f62ea24a99837.height() - local13_5_m729f62ea24a99837,
            arg3_m729f62ea24a99837 + arg5_m729f62ea24a99837 - local11_3_m729f62ea24a99837,
            arg4_m729f62ea24a99837 + arg6_m729f62ea24a99837 - local13_5_m729f62ea24a99837,
            local11_3_m729f62ea24a99837,
            local13_5_m729f62ea24a99837,
            arg7_m729f62ea24a99837
         );
         this.blitNineSliceInnerSegment(
            arg0_m729f62ea24a99837,
            arg2_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg3_m729f62ea24a99837,
            arg4_m729f62ea24a99837 + local12_4_m729f62ea24a99837,
            local10_2_m729f62ea24a99837,
            arg6_m729f62ea24a99837 - local13_5_m729f62ea24a99837 - local12_4_m729f62ea24a99837,
            0,
            local12_4_m729f62ea24a99837,
            local10_2_m729f62ea24a99837,
            arg2_m729f62ea24a99837.height() - local13_5_m729f62ea24a99837 - local12_4_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            arg7_m729f62ea24a99837
         );
         this.blitNineSliceInnerSegment(
            arg0_m729f62ea24a99837,
            arg2_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg3_m729f62ea24a99837 + local10_2_m729f62ea24a99837,
            arg4_m729f62ea24a99837 + local12_4_m729f62ea24a99837,
            arg5_m729f62ea24a99837 - local11_3_m729f62ea24a99837 - local10_2_m729f62ea24a99837,
            arg6_m729f62ea24a99837 - local13_5_m729f62ea24a99837 - local12_4_m729f62ea24a99837,
            local10_2_m729f62ea24a99837,
            local12_4_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width() - local11_3_m729f62ea24a99837 - local10_2_m729f62ea24a99837,
            arg2_m729f62ea24a99837.height() - local13_5_m729f62ea24a99837 - local12_4_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            arg7_m729f62ea24a99837
         );
         this.blitNineSliceInnerSegment(
            arg0_m729f62ea24a99837,
            arg2_m729f62ea24a99837,
            arg1_m729f62ea24a99837,
            arg3_m729f62ea24a99837 + arg5_m729f62ea24a99837 - local11_3_m729f62ea24a99837,
            arg4_m729f62ea24a99837 + local12_4_m729f62ea24a99837,
            local11_3_m729f62ea24a99837,
            arg6_m729f62ea24a99837 - local13_5_m729f62ea24a99837 - local12_4_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width() - local11_3_m729f62ea24a99837,
            local12_4_m729f62ea24a99837,
            local11_3_m729f62ea24a99837,
            arg2_m729f62ea24a99837.height() - local13_5_m729f62ea24a99837 - local12_4_m729f62ea24a99837,
            arg2_m729f62ea24a99837.width(),
            arg2_m729f62ea24a99837.height(),
            arg7_m729f62ea24a99837
         );
      }
   }

   public void enableScissor(int arg0_m53d6316cfb0f062f, int arg1_m53d6316cfb0f062f, int arg2_m53d6316cfb0f062f, int arg3_m53d6316cfb0f062f) {
      ScreenRectangle local5_1_m53d6316cfb0f062f = new ScreenRectangle(
            arg0_m53d6316cfb0f062f, arg1_m53d6316cfb0f062f, arg2_m53d6316cfb0f062f - arg0_m53d6316cfb0f062f, arg3_m53d6316cfb0f062f - arg1_m53d6316cfb0f062f
         )
         .transformAxisAligned(this.pose.last().pose());
      this.applyScissor(this.scissorStack.push(local5_1_m53d6316cfb0f062f));
   }

   public void renderTooltip(
      Font arg0_m236d2c40e3133c10,
      List<Component> arg1_m236d2c40e3133c10,
      Optional<TooltipComponent> arg2_m236d2c40e3133c10,
      int arg3_m236d2c40e3133c10,
      int arg4_m236d2c40e3133c10,
      @Nullable ResourceLocation arg5_m236d2c40e3133c10
   ) {
      List<ClientTooltipComponent> local7_1_m236d2c40e3133c10 = arg1_m236d2c40e3133c10.stream()
         .map(Component::getVisualOrderText)
         .map(ClientTooltipComponent::create)
         .collect(Util.toMutableList());
      arg2_m236d2c40e3133c10.ifPresent(
         arg1_mdc059925dafc49a9 -> local7_1_m236d2c40e3133c10.add(
            local7_1_m236d2c40e3133c10.isEmpty() ? 0 : 1, ClientTooltipComponent.create(arg1_mdc059925dafc49a9)
         )
      );
      this.renderTooltipInternal(
         arg0_m236d2c40e3133c10,
         local7_1_m236d2c40e3133c10,
         arg3_m236d2c40e3133c10,
         arg4_m236d2c40e3133c10,
         DefaultTooltipPositioner.INSTANCE,
         arg5_m236d2c40e3133c10
      );
   }

   public int drawString(
      Font arg0_m819c9f43d4cb8f2f,
      FormattedCharSequence arg1_m819c9f43d4cb8f2f,
      int arg2_m819c9f43d4cb8f2f,
      int arg3_m819c9f43d4cb8f2f,
      int arg4_m819c9f43d4cb8f2f,
      boolean arg5_m819c9f43d4cb8f2f
   ) {
      if (sg.VanillaUiSkinRenderer.isActive()) {
         int local7_1_m819c9f43d4cb8f2f = sg.VanillaUiSkinRenderer.drawVanillaText(
            this,
            arg0_m819c9f43d4cb8f2f,
            arg1_m819c9f43d4cb8f2f,
            arg2_m819c9f43d4cb8f2f,
            arg3_m819c9f43d4cb8f2f,
            arg4_m819c9f43d4cb8f2f,
            arg5_m819c9f43d4cb8f2f,
            false
         );
         if (local7_1_m819c9f43d4cb8f2f != Integer.MIN_VALUE) {
            return local7_1_m819c9f43d4cb8f2f;
         }
      }

      return arg0_m819c9f43d4cb8f2f.drawInBatch(
         arg1_m819c9f43d4cb8f2f,
         arg2_m819c9f43d4cb8f2f,
         arg3_m819c9f43d4cb8f2f,
         arg4_m819c9f43d4cb8f2f,
         arg5_m819c9f43d4cb8f2f,
         this.pose.last().pose(),
         this.bufferSource,
         Font.DisplayMode.NORMAL,
         0,
         15728880
      );
   }

   public int drawString(
      Font arg0_mc8921a688e4f1f04,
      FormattedCharSequence arg1_mc8921a688e4f1f04,
      int arg2_mc8921a688e4f1f04,
      int arg3_mc8921a688e4f1f04,
      int arg4_mc8921a688e4f1f04
   ) {
      return this.drawString(arg0_mc8921a688e4f1f04, arg1_mc8921a688e4f1f04, arg2_mc8921a688e4f1f04, arg3_mc8921a688e4f1f04, arg4_mc8921a688e4f1f04, true);
   }

   public void disableScissor() {
      this.applyScissor(this.scissorStack.pop());
   }

   private void renderItem(
      @Nullable LivingEntity arg0_m637b77993f0fe2c9,
      @Nullable Level arg1_m637b77993f0fe2c9,
      ItemStack arg2_m637b77993f0fe2c9,
      int arg3_m637b77993f0fe2c9,
      int arg4_m637b77993f0fe2c9,
      int arg5_m637b77993f0fe2c9
   ) {
      this.renderItem(
         arg0_m637b77993f0fe2c9, arg1_m637b77993f0fe2c9, arg2_m637b77993f0fe2c9, arg3_m637b77993f0fe2c9, arg4_m637b77993f0fe2c9, arg5_m637b77993f0fe2c9, -1
      );
   }

   public void fill(int arg0_m1e34bcf74820f428, int arg1_m1e34bcf74820f428, int arg2_m1e34bcf74820f428, int arg3_m1e34bcf74820f428, int arg4_m1e34bcf74820f428) {
      this.fill(arg0_m1e34bcf74820f428, arg1_m1e34bcf74820f428, arg2_m1e34bcf74820f428, arg3_m1e34bcf74820f428, 0, arg4_m1e34bcf74820f428);
   }

   public PoseStack pose() {
      return this.pose;
   }

   public void renderOutline(
      int arg0_mb535c1a3403e2fbc, int arg1_mb535c1a3403e2fbc, int arg2_mb535c1a3403e2fbc, int arg3_mb535c1a3403e2fbc, int arg4_mb535c1a3403e2fbc
   ) {
      this.fill(
         arg0_mb535c1a3403e2fbc, arg1_mb535c1a3403e2fbc, arg0_mb535c1a3403e2fbc + arg2_mb535c1a3403e2fbc, arg1_mb535c1a3403e2fbc + 1, arg4_mb535c1a3403e2fbc
      );
      this.fill(
         arg0_mb535c1a3403e2fbc,
         arg1_mb535c1a3403e2fbc + arg3_mb535c1a3403e2fbc - 1,
         arg0_mb535c1a3403e2fbc + arg2_mb535c1a3403e2fbc,
         arg1_mb535c1a3403e2fbc + arg3_mb535c1a3403e2fbc,
         arg4_mb535c1a3403e2fbc
      );
      this.fill(
         arg0_mb535c1a3403e2fbc,
         arg1_mb535c1a3403e2fbc + 1,
         arg0_mb535c1a3403e2fbc + 1,
         arg1_mb535c1a3403e2fbc + arg3_mb535c1a3403e2fbc - 1,
         arg4_mb535c1a3403e2fbc
      );
      this.fill(
         arg0_mb535c1a3403e2fbc + arg2_mb535c1a3403e2fbc - 1,
         arg1_mb535c1a3403e2fbc + 1,
         arg0_mb535c1a3403e2fbc + arg2_mb535c1a3403e2fbc,
         arg1_mb535c1a3403e2fbc + arg3_mb535c1a3403e2fbc - 1,
         arg4_mb535c1a3403e2fbc
      );
   }

   public void renderComponentTooltip(
      Font arg0_me177b4e5da550312, List<Component> arg1_me177b4e5da550312, int arg2_me177b4e5da550312, int arg3_me177b4e5da550312
   ) {
      this.renderComponentTooltip(arg0_me177b4e5da550312, arg1_me177b4e5da550312, arg2_me177b4e5da550312, arg3_me177b4e5da550312, null);
   }

   public void renderItem(
      LivingEntity arg0_m5c023e6964d2e75d, ItemStack arg1_m5c023e6964d2e75d, int arg2_m5c023e6964d2e75d, int arg3_m5c023e6964d2e75d, int arg4_m5c023e6964d2e75d
   ) {
      this.renderItem(
         arg0_m5c023e6964d2e75d, arg0_m5c023e6964d2e75d.level(), arg1_m5c023e6964d2e75d, arg2_m5c023e6964d2e75d, arg3_m5c023e6964d2e75d, arg4_m5c023e6964d2e75d
      );
   }

   public void blit(
      Function<ResourceLocation, RenderType> arg0_m3a4c6ea73af63ad9,
      ResourceLocation arg1_m3a4c6ea73af63ad9,
      int arg2_m3a4c6ea73af63ad9,
      int arg3_m3a4c6ea73af63ad9,
      float arg4_m3a4c6ea73af63ad9,
      float arg5_m3a4c6ea73af63ad9,
      int arg6_m3a4c6ea73af63ad9,
      int arg7_m3a4c6ea73af63ad9,
      int arg8_m3a4c6ea73af63ad9,
      int arg9_m3a4c6ea73af63ad9,
      int arg10_m3a4c6ea73af63ad9,
      int arg11_m3a4c6ea73af63ad9,
      int arg12_m3a4c6ea73af63ad9
   ) {
      this.innerBlit(
         arg0_m3a4c6ea73af63ad9,
         arg1_m3a4c6ea73af63ad9,
         arg2_m3a4c6ea73af63ad9,
         arg2_m3a4c6ea73af63ad9 + arg6_m3a4c6ea73af63ad9,
         arg3_m3a4c6ea73af63ad9,
         arg3_m3a4c6ea73af63ad9 + arg7_m3a4c6ea73af63ad9,
         (arg4_m3a4c6ea73af63ad9 + 0.0F) / arg10_m3a4c6ea73af63ad9,
         (arg4_m3a4c6ea73af63ad9 + arg8_m3a4c6ea73af63ad9) / arg10_m3a4c6ea73af63ad9,
         (arg5_m3a4c6ea73af63ad9 + 0.0F) / arg11_m3a4c6ea73af63ad9,
         (arg5_m3a4c6ea73af63ad9 + arg9_m3a4c6ea73af63ad9) / arg11_m3a4c6ea73af63ad9,
         arg12_m3a4c6ea73af63ad9
      );
   }

   private void renderItemBar(ItemStack arg0_m6759a5b5b5367fa7, int arg1_m6759a5b5b5367fa7, int arg2_m6759a5b5b5367fa7) {
      if (arg0_m6759a5b5b5367fa7.isBarVisible()) {
         int local4_1_m6759a5b5b5367fa7 = arg1_m6759a5b5b5367fa7 + 2;
         int local5_2_m6759a5b5b5367fa7 = arg2_m6759a5b5b5367fa7 + 13;
         this.fill(
            RenderType.gui(),
            local4_1_m6759a5b5b5367fa7,
            local5_2_m6759a5b5b5367fa7,
            local4_1_m6759a5b5b5367fa7 + 13,
            local5_2_m6759a5b5b5367fa7 + 2,
            200,
            -16777216
         );
         this.fill(
            RenderType.gui(),
            local4_1_m6759a5b5b5367fa7,
            local5_2_m6759a5b5b5367fa7,
            local4_1_m6759a5b5b5367fa7 + arg0_m6759a5b5b5367fa7.getBarWidth(),
            local5_2_m6759a5b5b5367fa7 + 1,
            200,
            ARGB.opaque(arg0_m6759a5b5b5367fa7.getBarColor())
         );
      }
   }

   private void blitSprite(
      Function<ResourceLocation, RenderType> arg0_m99b323eb55094ec5,
      TextureAtlasSprite arg1_m99b323eb55094ec5,
      int arg2_m99b323eb55094ec5,
      int arg3_m99b323eb55094ec5,
      int arg4_m99b323eb55094ec5,
      int arg5_m99b323eb55094ec5,
      int arg6_m99b323eb55094ec5,
      int arg7_m99b323eb55094ec5,
      int arg8_m99b323eb55094ec5,
      int arg9_m99b323eb55094ec5,
      int arg10_m99b323eb55094ec5
   ) {
      if (arg8_m99b323eb55094ec5 != 0 && arg9_m99b323eb55094ec5 != 0) {
         this.innerBlit(
            arg0_m99b323eb55094ec5,
            arg1_m99b323eb55094ec5.atlasLocation(),
            arg6_m99b323eb55094ec5,
            arg6_m99b323eb55094ec5 + arg8_m99b323eb55094ec5,
            arg7_m99b323eb55094ec5,
            arg7_m99b323eb55094ec5 + arg9_m99b323eb55094ec5,
            arg1_m99b323eb55094ec5.getU((float)arg4_m99b323eb55094ec5 / arg2_m99b323eb55094ec5),
            arg1_m99b323eb55094ec5.getU((float)(arg4_m99b323eb55094ec5 + arg8_m99b323eb55094ec5) / arg2_m99b323eb55094ec5),
            arg1_m99b323eb55094ec5.getV((float)arg5_m99b323eb55094ec5 / arg3_m99b323eb55094ec5),
            arg1_m99b323eb55094ec5.getV((float)(arg5_m99b323eb55094ec5 + arg9_m99b323eb55094ec5) / arg3_m99b323eb55094ec5),
            arg10_m99b323eb55094ec5
         );
      }
   }

   private void blitNineSliceInnerSegment(
      Function<ResourceLocation, RenderType> arg0_mdce7e83747ccba39,
      GuiSpriteScaling.NineSlice arg1_mdce7e83747ccba39,
      TextureAtlasSprite arg2_mdce7e83747ccba39,
      int arg3_mdce7e83747ccba39,
      int arg4_mdce7e83747ccba39,
      int arg5_mdce7e83747ccba39,
      int arg6_mdce7e83747ccba39,
      int arg7_mdce7e83747ccba39,
      int arg8_mdce7e83747ccba39,
      int arg9_mdce7e83747ccba39,
      int arg10_mdce7e83747ccba39,
      int arg11_mdce7e83747ccba39,
      int arg12_mdce7e83747ccba39,
      int arg13_mdce7e83747ccba39
   ) {
      if (arg5_mdce7e83747ccba39 > 0 && arg6_mdce7e83747ccba39 > 0) {
         if (arg1_mdce7e83747ccba39.stretchInner()) {
            this.innerBlit(
               arg0_mdce7e83747ccba39,
               arg2_mdce7e83747ccba39.atlasLocation(),
               arg3_mdce7e83747ccba39,
               arg3_mdce7e83747ccba39 + arg5_mdce7e83747ccba39,
               arg4_mdce7e83747ccba39,
               arg4_mdce7e83747ccba39 + arg6_mdce7e83747ccba39,
               arg2_mdce7e83747ccba39.getU((float)arg7_mdce7e83747ccba39 / arg11_mdce7e83747ccba39),
               arg2_mdce7e83747ccba39.getU((float)(arg7_mdce7e83747ccba39 + arg9_mdce7e83747ccba39) / arg11_mdce7e83747ccba39),
               arg2_mdce7e83747ccba39.getV((float)arg8_mdce7e83747ccba39 / arg12_mdce7e83747ccba39),
               arg2_mdce7e83747ccba39.getV((float)(arg8_mdce7e83747ccba39 + arg10_mdce7e83747ccba39) / arg12_mdce7e83747ccba39),
               arg13_mdce7e83747ccba39
            );
         } else {
            this.blitTiledSprite(
               arg0_mdce7e83747ccba39,
               arg2_mdce7e83747ccba39,
               arg3_mdce7e83747ccba39,
               arg4_mdce7e83747ccba39,
               arg5_mdce7e83747ccba39,
               arg6_mdce7e83747ccba39,
               arg7_mdce7e83747ccba39,
               arg8_mdce7e83747ccba39,
               arg9_mdce7e83747ccba39,
               arg10_mdce7e83747ccba39,
               arg11_mdce7e83747ccba39,
               arg12_mdce7e83747ccba39,
               arg13_mdce7e83747ccba39
            );
         }
      }
   }

   public void drawCenteredString(
      Font arg0_m8d68da6b9c7ffe49, Component arg1_m8d68da6b9c7ffe49, int arg2_m8d68da6b9c7ffe49, int arg3_m8d68da6b9c7ffe49, int arg4_m8d68da6b9c7ffe49
   ) {
      FormattedCharSequence local6_1_m8d68da6b9c7ffe49 = arg1_m8d68da6b9c7ffe49.getVisualOrderText();
      if (!sg.VanillaUiSkinRenderer.isActive()
         || sg.VanillaUiSkinRenderer.drawVanillaText(
               this,
               arg0_m8d68da6b9c7ffe49,
               local6_1_m8d68da6b9c7ffe49,
               arg2_m8d68da6b9c7ffe49 - arg0_m8d68da6b9c7ffe49.width(local6_1_m8d68da6b9c7ffe49) / 2,
               arg3_m8d68da6b9c7ffe49,
               arg4_m8d68da6b9c7ffe49,
               false,
               true
            )
            == Integer.MIN_VALUE) {
         this.drawString(
            arg0_m8d68da6b9c7ffe49,
            local6_1_m8d68da6b9c7ffe49,
            arg2_m8d68da6b9c7ffe49 - arg0_m8d68da6b9c7ffe49.width(local6_1_m8d68da6b9c7ffe49) / 2,
            arg3_m8d68da6b9c7ffe49,
            arg4_m8d68da6b9c7ffe49
         );
      }
   }

   public void drawCenteredString(
      Font arg0_mdc5a2b7d6f83a488, String arg1_mdc5a2b7d6f83a488, int arg2_mdc5a2b7d6f83a488, int arg3_mdc5a2b7d6f83a488, int arg4_mdc5a2b7d6f83a488
   ) {
      if (!sg.VanillaUiSkinRenderer.isActive()
         || arg1_mdc5a2b7d6f83a488 == null
         || sg.VanillaUiSkinRenderer.drawVanillaText(
               this,
               arg0_mdc5a2b7d6f83a488,
               FormattedCharSequence.forward(arg1_mdc5a2b7d6f83a488, Style.EMPTY),
               arg2_mdc5a2b7d6f83a488 - arg0_mdc5a2b7d6f83a488.width(arg1_mdc5a2b7d6f83a488) / 2,
               arg3_mdc5a2b7d6f83a488,
               arg4_mdc5a2b7d6f83a488,
               false,
               true
            )
            == Integer.MIN_VALUE) {
         this.drawString(
            arg0_mdc5a2b7d6f83a488,
            arg1_mdc5a2b7d6f83a488,
            arg2_mdc5a2b7d6f83a488 - arg0_mdc5a2b7d6f83a488.width(arg1_mdc5a2b7d6f83a488) / 2,
            arg3_mdc5a2b7d6f83a488,
            arg4_mdc5a2b7d6f83a488
         );
      }
   }

   public void fill(
      RenderType arg0_m49dbe90d9add140f,
      int arg1_m49dbe90d9add140f,
      int arg2_m49dbe90d9add140f,
      int arg3_m49dbe90d9add140f,
      int arg4_m49dbe90d9add140f,
      int arg5_m49dbe90d9add140f
   ) {
      this.fill(
         arg0_m49dbe90d9add140f, arg1_m49dbe90d9add140f, arg2_m49dbe90d9add140f, arg3_m49dbe90d9add140f, arg4_m49dbe90d9add140f, 0, arg5_m49dbe90d9add140f
      );
   }

   private void fillGradient(
      VertexConsumer arg0_m649bab1bbf3b3fbd,
      int arg1_m649bab1bbf3b3fbd,
      int arg2_m649bab1bbf3b3fbd,
      int arg3_m649bab1bbf3b3fbd,
      int arg4_m649bab1bbf3b3fbd,
      int arg5_m649bab1bbf3b3fbd,
      int arg6_m649bab1bbf3b3fbd,
      int arg7_m649bab1bbf3b3fbd
   ) {
      Matrix4f local9_1_m649bab1bbf3b3fbd = this.pose.last().pose();
      arg0_m649bab1bbf3b3fbd.addVertex(local9_1_m649bab1bbf3b3fbd, arg1_m649bab1bbf3b3fbd, arg2_m649bab1bbf3b3fbd, arg5_m649bab1bbf3b3fbd)
         .setColor(arg6_m649bab1bbf3b3fbd);
      arg0_m649bab1bbf3b3fbd.addVertex(local9_1_m649bab1bbf3b3fbd, arg1_m649bab1bbf3b3fbd, arg4_m649bab1bbf3b3fbd, arg5_m649bab1bbf3b3fbd)
         .setColor(arg7_m649bab1bbf3b3fbd);
      arg0_m649bab1bbf3b3fbd.addVertex(local9_1_m649bab1bbf3b3fbd, arg3_m649bab1bbf3b3fbd, arg4_m649bab1bbf3b3fbd, arg5_m649bab1bbf3b3fbd)
         .setColor(arg7_m649bab1bbf3b3fbd);
      arg0_m649bab1bbf3b3fbd.addVertex(local9_1_m649bab1bbf3b3fbd, arg3_m649bab1bbf3b3fbd, arg2_m649bab1bbf3b3fbd, arg5_m649bab1bbf3b3fbd)
         .setColor(arg6_m649bab1bbf3b3fbd);
   }

   public void blit(
      Function<ResourceLocation, RenderType> arg0_m76e67a5923a7e92a,
      ResourceLocation arg1_m76e67a5923a7e92a,
      int arg2_m76e67a5923a7e92a,
      int arg3_m76e67a5923a7e92a,
      float arg4_m76e67a5923a7e92a,
      float arg5_m76e67a5923a7e92a,
      int arg6_m76e67a5923a7e92a,
      int arg7_m76e67a5923a7e92a,
      int arg8_m76e67a5923a7e92a,
      int arg9_m76e67a5923a7e92a
   ) {
      this.blit(
         arg0_m76e67a5923a7e92a,
         arg1_m76e67a5923a7e92a,
         arg2_m76e67a5923a7e92a,
         arg3_m76e67a5923a7e92a,
         arg4_m76e67a5923a7e92a,
         arg5_m76e67a5923a7e92a,
         arg6_m76e67a5923a7e92a,
         arg7_m76e67a5923a7e92a,
         arg6_m76e67a5923a7e92a,
         arg7_m76e67a5923a7e92a,
         arg8_m76e67a5923a7e92a,
         arg9_m76e67a5923a7e92a
      );
   }

   public void hLine(
      RenderType arg0_md5ee79dc5f66e686, int arg1_md5ee79dc5f66e686, int arg2_md5ee79dc5f66e686, int arg3_md5ee79dc5f66e686, int arg4_md5ee79dc5f66e686
   ) {
      if (arg2_md5ee79dc5f66e686 < arg1_md5ee79dc5f66e686) {
         int local6_1_md5ee79dc5f66e686 = arg1_md5ee79dc5f66e686;
         arg1_md5ee79dc5f66e686 = arg2_md5ee79dc5f66e686;
         arg2_md5ee79dc5f66e686 = local6_1_md5ee79dc5f66e686;
      }

      this.fill(
         arg0_md5ee79dc5f66e686, arg1_md5ee79dc5f66e686, arg3_md5ee79dc5f66e686, arg2_md5ee79dc5f66e686 + 1, arg3_md5ee79dc5f66e686 + 1, arg4_md5ee79dc5f66e686
      );
   }

   public int drawString(
      Font arg0_me94ea855b3441c48,
      Component arg1_me94ea855b3441c48,
      int arg2_me94ea855b3441c48,
      int arg3_me94ea855b3441c48,
      int arg4_me94ea855b3441c48,
      boolean arg5_me94ea855b3441c48
   ) {
      return this.drawString(
         arg0_me94ea855b3441c48,
         arg1_me94ea855b3441c48.getVisualOrderText(),
         arg2_me94ea855b3441c48,
         arg3_me94ea855b3441c48,
         arg4_me94ea855b3441c48,
         arg5_me94ea855b3441c48
      );
   }

   public void renderItem(ItemStack arg0_m7407eddd7590ef90, int arg1_m7407eddd7590ef90, int arg2_m7407eddd7590ef90, int arg3_m7407eddd7590ef90) {
      this.renderItem(
         this.minecraft.player, this.minecraft.level, arg0_m7407eddd7590ef90, arg1_m7407eddd7590ef90, arg2_m7407eddd7590ef90, arg3_m7407eddd7590ef90
      );
   }

   public void renderItem(
      ItemStack arg0_m0ad38fd57617bb37, int arg1_m0ad38fd57617bb37, int arg2_m0ad38fd57617bb37, int arg3_m0ad38fd57617bb37, int arg4_m0ad38fd57617bb37
   ) {
      this.renderItem(
         this.minecraft.player,
         this.minecraft.level,
         arg0_m0ad38fd57617bb37,
         arg1_m0ad38fd57617bb37,
         arg2_m0ad38fd57617bb37,
         arg3_m0ad38fd57617bb37,
         arg4_m0ad38fd57617bb37
      );
   }

   public void fill(
      int arg0_mf8b5227982fe03d7,
      int arg1_mf8b5227982fe03d7,
      int arg2_mf8b5227982fe03d7,
      int arg3_mf8b5227982fe03d7,
      int arg4_mf8b5227982fe03d7,
      int arg5_mf8b5227982fe03d7
   ) {
      this.fill(
         RenderType.gui(),
         arg0_mf8b5227982fe03d7,
         arg1_mf8b5227982fe03d7,
         arg2_mf8b5227982fe03d7,
         arg3_mf8b5227982fe03d7,
         arg4_mf8b5227982fe03d7,
         arg5_mf8b5227982fe03d7
      );
   }

   public void renderItemStateAlpha(
      ItemStackRenderState arg0_m656e1b3e4795dcf4,
      ItemStack arg1_m656e1b3e4795dcf4,
      int arg2_m656e1b3e4795dcf4,
      int arg3_m656e1b3e4795dcf4,
      int arg4_m656e1b3e4795dcf4,
      int arg5_m656e1b3e4795dcf4,
      float arg6_m656e1b3e4795dcf4
   ) {
      int local8_1_m656e1b3e4795dcf4 = Mth.clamp((int)(arg6_m656e1b3e4795dcf4 * 255.0F), 0, 255);
      this.renderItemState(
         arg0_m656e1b3e4795dcf4,
         arg1_m656e1b3e4795dcf4,
         arg2_m656e1b3e4795dcf4,
         arg3_m656e1b3e4795dcf4,
         arg4_m656e1b3e4795dcf4,
         arg5_m656e1b3e4795dcf4,
         local8_1_m656e1b3e4795dcf4 >= 255 ? -1 : ARGB.color(local8_1_m656e1b3e4795dcf4, 255, 255, 255)
      );
   }

   public void hLine(int arg0_m84188cff8adf1c1b, int arg1_m84188cff8adf1c1b, int arg2_m84188cff8adf1c1b, int arg3_m84188cff8adf1c1b) {
      this.hLine(RenderType.gui(), arg0_m84188cff8adf1c1b, arg1_m84188cff8adf1c1b, arg2_m84188cff8adf1c1b, arg3_m84188cff8adf1c1b);
   }

   public int drawString(
      Font arg0_m23bd519a82fd4ebc,
      @Nullable String arg1_m23bd519a82fd4ebc,
      int arg2_m23bd519a82fd4ebc,
      int arg3_m23bd519a82fd4ebc,
      int arg4_m23bd519a82fd4ebc,
      boolean arg5_m23bd519a82fd4ebc
   ) {
      if (sg.VanillaUiSkinRenderer.isActive() && arg1_m23bd519a82fd4ebc != null) {
         int local7_1_m23bd519a82fd4ebc = sg.VanillaUiSkinRenderer.drawVanillaText(
            this,
            arg0_m23bd519a82fd4ebc,
            FormattedCharSequence.forward(arg1_m23bd519a82fd4ebc, Style.EMPTY),
            arg2_m23bd519a82fd4ebc,
            arg3_m23bd519a82fd4ebc,
            arg4_m23bd519a82fd4ebc,
            arg5_m23bd519a82fd4ebc,
            false
         );
         if (local7_1_m23bd519a82fd4ebc != Integer.MIN_VALUE) {
            return local7_1_m23bd519a82fd4ebc;
         }
      }

      return arg1_m23bd519a82fd4ebc == null
         ? 0
         : arg0_m23bd519a82fd4ebc.drawInBatch(
            arg1_m23bd519a82fd4ebc,
            arg2_m23bd519a82fd4ebc,
            arg3_m23bd519a82fd4ebc,
            arg4_m23bd519a82fd4ebc,
            arg5_m23bd519a82fd4ebc,
            this.pose.last().pose(),
            this.bufferSource,
            Font.DisplayMode.NORMAL,
            0,
            15728880
         );
   }

   public void renderFakeItem(ItemStack arg0_mfe4e55747b769b8d, int arg1_mfe4e55747b769b8d, int arg2_mfe4e55747b769b8d) {
      this.renderFakeItem(arg0_mfe4e55747b769b8d, arg1_mfe4e55747b769b8d, arg2_mfe4e55747b769b8d, -1);
   }

   private void applyScissor(@Nullable ScreenRectangle arg0_mbbac3ebf3574412c) {
      sg.UiRenderer.beforeVanillaDraw(this);
      this.flush();
      if (arg0_mbbac3ebf3574412c != null) {
         Window local2_1_mbbac3ebf3574412c = Minecraft.getInstance().getWindow();
         int local3_2_mbbac3ebf3574412c = local2_1_mbbac3ebf3574412c.getHeight();
         double local4_3_mbbac3ebf3574412c = local2_1_mbbac3ebf3574412c.getGuiScale();
         double local6_4_mbbac3ebf3574412c = arg0_mbbac3ebf3574412c.left() * local4_3_mbbac3ebf3574412c;
         double local8_5_mbbac3ebf3574412c = local3_2_mbbac3ebf3574412c - arg0_mbbac3ebf3574412c.bottom() * local4_3_mbbac3ebf3574412c;
         double local10_6_mbbac3ebf3574412c = arg0_mbbac3ebf3574412c.width() * local4_3_mbbac3ebf3574412c;
         double local12_7_mbbac3ebf3574412c = arg0_mbbac3ebf3574412c.height() * local4_3_mbbac3ebf3574412c;
         RenderSystem.enableScissor(
            (int)local6_4_mbbac3ebf3574412c,
            (int)local8_5_mbbac3ebf3574412c,
            Math.max(0, (int)local10_6_mbbac3ebf3574412c),
            Math.max(0, (int)local12_7_mbbac3ebf3574412c)
         );
      } else {
         RenderSystem.disableScissor();
      }
   }

   private void renderItem(
      @Nullable LivingEntity arg0_m4e1f5a7467ab0d87,
      @Nullable Level arg1_m4e1f5a7467ab0d87,
      ItemStack arg2_m4e1f5a7467ab0d87,
      int arg3_m4e1f5a7467ab0d87,
      int arg4_m4e1f5a7467ab0d87,
      int arg5_m4e1f5a7467ab0d87,
      int arg6_m4e1f5a7467ab0d87,
      float arg7_m4e1f5a7467ab0d87
   ) {
      int local9_1_m4e1f5a7467ab0d87 = Mth.clamp((int)(arg7_m4e1f5a7467ab0d87 * 255.0F), 0, 255);
      if (local9_1_m4e1f5a7467ab0d87 >= 255) {
         this.renderItemInternal(
            arg0_m4e1f5a7467ab0d87,
            arg1_m4e1f5a7467ab0d87,
            arg2_m4e1f5a7467ab0d87,
            arg3_m4e1f5a7467ab0d87,
            arg4_m4e1f5a7467ab0d87,
            arg5_m4e1f5a7467ab0d87,
            arg6_m4e1f5a7467ab0d87,
            -1
         );
      } else {
         int local10_3_m4e1f5a7467ab0d87 = ARGB.color(local9_1_m4e1f5a7467ab0d87, 255, 255, 255);
         this.renderItemInternal(
            arg0_m4e1f5a7467ab0d87,
            arg1_m4e1f5a7467ab0d87,
            arg2_m4e1f5a7467ab0d87,
            arg3_m4e1f5a7467ab0d87,
            arg4_m4e1f5a7467ab0d87,
            arg5_m4e1f5a7467ab0d87,
            arg6_m4e1f5a7467ab0d87,
            local10_3_m4e1f5a7467ab0d87
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   private void renderItemInternal(
      @Nullable LivingEntity arg0_md8a3567b3656941a,
      @Nullable Level arg1_md8a3567b3656941a,
      ItemStack arg2_md8a3567b3656941a,
      int arg3_md8a3567b3656941a,
      int arg4_md8a3567b3656941a,
      int arg5_md8a3567b3656941a,
      int arg6_md8a3567b3656941a,
      int arg7_md8a3567b3656941a
   ) {
      if (!arg2_md8a3567b3656941a.isEmpty()) {
         this.minecraft
            .getItemModelResolver()
            .updateForTopItem(
               this.scratchItemStackRenderState,
               arg2_md8a3567b3656941a,
               ItemDisplayContext.GUI,
               false,
               arg1_md8a3567b3656941a,
               arg0_md8a3567b3656941a,
               arg5_md8a3567b3656941a
            );
         this.pose.pushPose();
         this.pose
            .translate(arg3_md8a3567b3656941a + 8, arg4_md8a3567b3656941a + 8, 150 + (this.scratchItemStackRenderState.isGui3d() ? arg6_md8a3567b3656941a : 0));
         int local9_5_md8a3567b3656941a = arg7_md8a3567b3656941a == -1 ? -1 : arg7_md8a3567b3656941a;
         MultiBufferSource local10_6_md8a3567b3656941a = this.bufferSource;
         boolean local11_7_md8a3567b3656941a = false;
         if (local9_5_md8a3567b3656941a != -1) {
            local11_7_md8a3567b3656941a = ARGB.alpha(local9_5_md8a3567b3656941a) < 255;
            local10_6_md8a3567b3656941a = new GuiGraphics.TintMultiBufferSource(this.bufferSource, local9_5_md8a3567b3656941a, local11_7_md8a3567b3656941a);
         }

         ItemRenderer.setRenderItemGui(true);

         try {
            if (local11_7_md8a3567b3656941a) {
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
            }

            this.pose.scale(16.0F, -16.0F, 16.0F);
            boolean local12_15_md8a3567b3656941a = !this.scratchItemStackRenderState.usesBlockLight();
            if (local12_15_md8a3567b3656941a) {
               this.flush();
               com.mojang.blaze3d.platform.Lighting.setupForFlatItems();
            }

            this.scratchItemStackRenderState.render(this.pose, local10_6_md8a3567b3656941a, 15728880, OverlayTexture.NO_OVERLAY);
            this.flush();
            if (local12_15_md8a3567b3656941a) {
               com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
            }
         } catch (Throwable local12_20_md8a3567b3656941a) {
            CrashReport local13_21_md8a3567b3656941a = CrashReport.forThrowable(local12_20_md8a3567b3656941a, "Rendering item");
            CrashReportCategory local14_22_md8a3567b3656941a = local13_21_md8a3567b3656941a.addCategory("Item being rendered");
            local14_22_md8a3567b3656941a.setDetail("Item Type", () -> String.valueOf(arg2_md8a3567b3656941a.getItem()));
            local14_22_md8a3567b3656941a.setDetail("Item Components", () -> String.valueOf(arg2_md8a3567b3656941a.getComponents()));
            local14_22_md8a3567b3656941a.setDetail("Item Foil", () -> String.valueOf(arg2_md8a3567b3656941a.hasFoil()));
            throw new ReportedException(local13_21_md8a3567b3656941a);
         } finally {
            if (local11_7_md8a3567b3656941a) {
               RenderSystem.disableBlend();
            }

            ItemRenderer.setRenderItemGui(false);
         }

         this.pose.popPose();
      }
   }

   private void LoSientoWilson(
      @Nullable LivingEntity arg0_mbedd41da3af4a10d,
      @Nullable Level arg1_mbedd41da3af4a10d,
      ItemStack arg2_mbedd41da3af4a10d,
      int arg3_mbedd41da3af4a10d,
      int arg4_mbedd41da3af4a10d,
      int arg5_mbedd41da3af4a10d,
      float arg6_mbedd41da3af4a10d
   ) {
      this.LoSientoWilson(
         arg0_mbedd41da3af4a10d,
         arg1_mbedd41da3af4a10d,
         arg2_mbedd41da3af4a10d,
         arg3_mbedd41da3af4a10d,
         arg4_mbedd41da3af4a10d,
         arg5_mbedd41da3af4a10d,
         -1,
         arg6_mbedd41da3af4a10d
      );
   }

   public void renderTooltip(Font arg0_ma731f3db253ba31d, Component arg1_ma731f3db253ba31d, int arg2_ma731f3db253ba31d, int arg3_ma731f3db253ba31d) {
      this.renderTooltip(arg0_ma731f3db253ba31d, arg1_ma731f3db253ba31d, arg2_ma731f3db253ba31d, arg3_ma731f3db253ba31d, null);
   }

   public int drawString(
      Font arg0_mb942f8a7f8b6db51, Component arg1_mb942f8a7f8b6db51, int arg2_mb942f8a7f8b6db51, int arg3_mb942f8a7f8b6db51, int arg4_mb942f8a7f8b6db51
   ) {
      return this.drawString(arg0_mb942f8a7f8b6db51, arg1_mb942f8a7f8b6db51, arg2_mb942f8a7f8b6db51, arg3_mb942f8a7f8b6db51, arg4_mb942f8a7f8b6db51, true);
   }

   public void renderComponentHoverEffect(
      Font arg0_mca831d92b1eeb490, @Nullable Style arg1_mca831d92b1eeb490, int arg2_mca831d92b1eeb490, int arg3_mca831d92b1eeb490
   ) {
      if (arg1_mca831d92b1eeb490 != null && arg1_mca831d92b1eeb490.getHoverEvent() != null) {
         HoverEvent local5_1_mca831d92b1eeb490 = arg1_mca831d92b1eeb490.getHoverEvent();
         HoverEvent.ItemStackInfo local6_2_mca831d92b1eeb490 = local5_1_mca831d92b1eeb490.getValue(HoverEvent.Action.SHOW_ITEM);
         if (local6_2_mca831d92b1eeb490 != null) {
            this.renderTooltip(arg0_mca831d92b1eeb490, local6_2_mca831d92b1eeb490.getItemStack(), arg2_mca831d92b1eeb490, arg3_mca831d92b1eeb490);
         } else {
            HoverEvent.EntityTooltipInfo local7_4_mca831d92b1eeb490 = local5_1_mca831d92b1eeb490.getValue(HoverEvent.Action.SHOW_ENTITY);
            if (local7_4_mca831d92b1eeb490 != null) {
               if (this.minecraft.options.advancedItemTooltips) {
                  this.renderComponentTooltip(
                     arg0_mca831d92b1eeb490, local7_4_mca831d92b1eeb490.getTooltipLines(), arg2_mca831d92b1eeb490, arg3_mca831d92b1eeb490
                  );
               }
            } else {
               Component local8_6_mca831d92b1eeb490 = local5_1_mca831d92b1eeb490.getValue(HoverEvent.Action.SHOW_TEXT);
               if (local8_6_mca831d92b1eeb490 != null) {
                  this.renderTooltip(
                     arg0_mca831d92b1eeb490,
                     arg0_mca831d92b1eeb490.split(local8_6_mca831d92b1eeb490, Math.max(this.guiWidth() / 2, 200)),
                     arg2_mca831d92b1eeb490,
                     arg3_mca831d92b1eeb490
                  );
               }
            }
         }
      }
   }

   public void renderTooltip(
      Font arg0_mc411a98b868d2cfa, List<? extends FormattedCharSequence> arg1_mc411a98b868d2cfa, int arg2_mc411a98b868d2cfa, int arg3_mc411a98b868d2cfa
   ) {
      this.renderTooltip(arg0_mc411a98b868d2cfa, arg1_mc411a98b868d2cfa, arg2_mc411a98b868d2cfa, arg3_mc411a98b868d2cfa, null);
   }

   public void vLine(int arg0_m22b019abe8afc7c3, int arg1_m22b019abe8afc7c3, int arg2_m22b019abe8afc7c3, int arg3_m22b019abe8afc7c3) {
      this.vLine(RenderType.gui(), arg0_m22b019abe8afc7c3, arg1_m22b019abe8afc7c3, arg2_m22b019abe8afc7c3, arg3_m22b019abe8afc7c3);
   }

   public void beginFlatItems() {
      this.flush();
      ItemRenderer.setRenderItemGui(true);
      com.mojang.blaze3d.platform.Lighting.setupForFlatItems();
   }

   public void drawCenteredString(
      Font arg0_m7328f6acfe4f1b15,
      FormattedCharSequence arg1_m7328f6acfe4f1b15,
      int arg2_m7328f6acfe4f1b15,
      int arg3_m7328f6acfe4f1b15,
      int arg4_m7328f6acfe4f1b15
   ) {
      if (!sg.VanillaUiSkinRenderer.isActive()
         || sg.VanillaUiSkinRenderer.drawVanillaText(
               this,
               arg0_m7328f6acfe4f1b15,
               arg1_m7328f6acfe4f1b15,
               arg2_m7328f6acfe4f1b15 - arg0_m7328f6acfe4f1b15.width(arg1_m7328f6acfe4f1b15) / 2,
               arg3_m7328f6acfe4f1b15,
               arg4_m7328f6acfe4f1b15,
               false,
               true
            )
            == Integer.MIN_VALUE) {
         this.drawString(
            arg0_m7328f6acfe4f1b15,
            arg1_m7328f6acfe4f1b15,
            arg2_m7328f6acfe4f1b15 - arg0_m7328f6acfe4f1b15.width(arg1_m7328f6acfe4f1b15) / 2,
            arg3_m7328f6acfe4f1b15,
            arg4_m7328f6acfe4f1b15
         );
      }
   }

   public void drawWordWrap(
      Font arg0_mb430fd9944711d79,
      FormattedText arg1_mb430fd9944711d79,
      int arg2_mb430fd9944711d79,
      int arg3_mb430fd9944711d79,
      int arg4_mb430fd9944711d79,
      int arg5_mb430fd9944711d79
   ) {
      this.drawWordWrap(
         arg0_mb430fd9944711d79, arg1_mb430fd9944711d79, arg2_mb430fd9944711d79, arg3_mb430fd9944711d79, arg4_mb430fd9944711d79, arg5_mb430fd9944711d79, true
      );
   }

   public void blit(
      Function<ResourceLocation, RenderType> arg0_m22ac10c52c3742de,
      ResourceLocation arg1_m22ac10c52c3742de,
      int arg2_m22ac10c52c3742de,
      int arg3_m22ac10c52c3742de,
      float arg4_m22ac10c52c3742de,
      float arg5_m22ac10c52c3742de,
      int arg6_m22ac10c52c3742de,
      int arg7_m22ac10c52c3742de,
      int arg8_m22ac10c52c3742de,
      int arg9_m22ac10c52c3742de,
      int arg10_m22ac10c52c3742de
   ) {
      this.blit(
         arg0_m22ac10c52c3742de,
         arg1_m22ac10c52c3742de,
         arg2_m22ac10c52c3742de,
         arg3_m22ac10c52c3742de,
         arg4_m22ac10c52c3742de,
         arg5_m22ac10c52c3742de,
         arg6_m22ac10c52c3742de,
         arg7_m22ac10c52c3742de,
         arg6_m22ac10c52c3742de,
         arg7_m22ac10c52c3742de,
         arg8_m22ac10c52c3742de,
         arg9_m22ac10c52c3742de,
         arg10_m22ac10c52c3742de
      );
   }

   public void fillRenderType(
      RenderType arg0_m063b9e515408d70d,
      int arg1_m063b9e515408d70d,
      int arg2_m063b9e515408d70d,
      int arg3_m063b9e515408d70d,
      int arg4_m063b9e515408d70d,
      int arg5_m063b9e515408d70d
   ) {
      Matrix4f local7_1_m063b9e515408d70d = this.pose.last().pose();
      VertexConsumer local8_2_m063b9e515408d70d = this.britvaBuffer(arg0_m063b9e515408d70d);
      local8_2_m063b9e515408d70d.addVertex(local7_1_m063b9e515408d70d, arg1_m063b9e515408d70d, arg2_m063b9e515408d70d, arg5_m063b9e515408d70d);
      local8_2_m063b9e515408d70d.addVertex(local7_1_m063b9e515408d70d, arg1_m063b9e515408d70d, arg4_m063b9e515408d70d, arg5_m063b9e515408d70d);
      local8_2_m063b9e515408d70d.addVertex(local7_1_m063b9e515408d70d, arg3_m063b9e515408d70d, arg4_m063b9e515408d70d, arg5_m063b9e515408d70d);
      local8_2_m063b9e515408d70d.addVertex(local7_1_m063b9e515408d70d, arg3_m063b9e515408d70d, arg2_m063b9e515408d70d, arg5_m063b9e515408d70d);
   }

   public void fillGradient(
      int arg0_m25416c248c6acacb,
      int arg1_m25416c248c6acacb,
      int arg2_m25416c248c6acacb,
      int arg3_m25416c248c6acacb,
      int arg4_m25416c248c6acacb,
      int arg5_m25416c248c6acacb,
      int arg6_m25416c248c6acacb
   ) {
      this.fillGradient(
         RenderType.gui(),
         arg0_m25416c248c6acacb,
         arg1_m25416c248c6acacb,
         arg2_m25416c248c6acacb,
         arg3_m25416c248c6acacb,
         arg5_m25416c248c6acacb,
         arg6_m25416c248c6acacb,
         arg4_m25416c248c6acacb
      );
   }

   public void blitSprite(
      Function<ResourceLocation, RenderType> arg0_m674798aa3a2a2fd6,
      ResourceLocation arg1_m674798aa3a2a2fd6,
      int arg2_m674798aa3a2a2fd6,
      int arg3_m674798aa3a2a2fd6,
      int arg4_m674798aa3a2a2fd6,
      int arg5_m674798aa3a2a2fd6
   ) {
      this.blitSprite(
         arg0_m674798aa3a2a2fd6, arg1_m674798aa3a2a2fd6, arg2_m674798aa3a2a2fd6, arg3_m674798aa3a2a2fd6, arg4_m674798aa3a2a2fd6, arg5_m674798aa3a2a2fd6, -1
      );
   }

   public void renderItemStateFlat(
      ItemStackRenderState arg0_m4e158ab43b916ef7,
      ItemStack arg1_m4e158ab43b916ef7,
      int arg2_m4e158ab43b916ef7,
      int arg3_m4e158ab43b916ef7,
      int arg4_m4e158ab43b916ef7,
      int arg5_m4e158ab43b916ef7
   ) {
      if (arg0_m4e158ab43b916ef7 != null && !arg0_m4e158ab43b916ef7.isEmpty()) {
         this.pose.pushPose();
         this.pose.translate(arg2_m4e158ab43b916ef7 + 8, arg3_m4e158ab43b916ef7 + 8, 150 + (arg0_m4e158ab43b916ef7.isGui3d() ? arg4_m4e158ab43b916ef7 : 0));
         MultiBufferSource local7_5_m4e158ab43b916ef7 = this.bufferSource;
         boolean local8_6_m4e158ab43b916ef7 = false;
         if (arg5_m4e158ab43b916ef7 != -1) {
            local8_6_m4e158ab43b916ef7 = ARGB.alpha(arg5_m4e158ab43b916ef7) < 255;
            local7_5_m4e158ab43b916ef7 = new GuiGraphics.TintMultiBufferSource(this.bufferSource, arg5_m4e158ab43b916ef7, local8_6_m4e158ab43b916ef7);
         }

         try {
            if (local8_6_m4e158ab43b916ef7) {
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
            }

            this.pose.scale(16.0F, -16.0F, 16.0F);
            arg0_m4e158ab43b916ef7.render(this.pose, local7_5_m4e158ab43b916ef7, 15728880, OverlayTexture.NO_OVERLAY);
         } catch (Throwable local9_14_m4e158ab43b916ef7) {
            CrashReport local10_15_m4e158ab43b916ef7 = CrashReport.forThrowable(local9_14_m4e158ab43b916ef7, "Rendering cached item");
            CrashReportCategory local11_16_m4e158ab43b916ef7 = local10_15_m4e158ab43b916ef7.addCategory("Cached item being rendered");
            local11_16_m4e158ab43b916ef7.setDetail("Item Type", () -> String.valueOf(arg1_m4e158ab43b916ef7.getItem()));
            throw new ReportedException(local10_15_m4e158ab43b916ef7);
         } finally {
            if (local8_6_m4e158ab43b916ef7) {
               RenderSystem.disableBlend();
            }

            this.pose.popPose();
         }
      }
   }

   public void blitSprite(
      Function<ResourceLocation, RenderType> arg0_m9232504d81676d9b,
      TextureAtlasSprite arg1_m9232504d81676d9b,
      int arg2_m9232504d81676d9b,
      int arg3_m9232504d81676d9b,
      int arg4_m9232504d81676d9b,
      int arg5_m9232504d81676d9b
   ) {
      this.blitSprite(
         arg0_m9232504d81676d9b, arg1_m9232504d81676d9b, arg2_m9232504d81676d9b, arg3_m9232504d81676d9b, arg4_m9232504d81676d9b, arg5_m9232504d81676d9b, -1
      );
   }

   public int guiHeight() {
      return this.minecraft.getWindow().getGuiScaledHeight();
   }

   @OnlyIn(Dist.CLIENT)
   private static final class DiscardVertexConsumer implements VertexConsumer {
      private static final GuiGraphics.DiscardVertexConsumer INSTANCE = new GuiGraphics.DiscardVertexConsumer();

      @Override
      public VertexConsumer setUv(float arg0_m187b5421c0730af4, float arg1_m187b5421c0730af4) {
         return this;
      }

      @Override
      public VertexConsumer setUv2(int arg0_mdba5a211e8d7dd47, int arg1_mdba5a211e8d7dd47) {
         return this;
      }

      @Override
      public VertexConsumer setNormal(float arg0_me3dc3249452cc653, float arg1_me3dc3249452cc653, float arg2_me3dc3249452cc653) {
         return this;
      }

      @Override
      public VertexConsumer addVertex(float arg0_m12a422b29376778b, float arg1_m12a422b29376778b, float arg2_m12a422b29376778b) {
         return this;
      }

      @Override
      public VertexConsumer setUv1(int arg0_mbe43af181f1613b5, int arg1_mbe43af181f1613b5) {
         return this;
      }

      @Override
      public VertexConsumer setColor(int arg0_m9a490671b9f9889d, int arg1_m9a490671b9f9889d, int arg2_m9a490671b9f9889d, int arg3_m9a490671b9f9889d) {
         return this;
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class ScissorStack {
      private final Deque<ScreenRectangle> stack = new ArrayDeque<>();

      public ScreenRectangle push(ScreenRectangle arg0_m7834fe1af97608e0) {
         ScreenRectangle local2_1_m7834fe1af97608e0 = this.stack.peekLast();
         if (local2_1_m7834fe1af97608e0 != null) {
            ScreenRectangle local3_2_m7834fe1af97608e0 = Objects.requireNonNullElse(
               arg0_m7834fe1af97608e0.intersection(local2_1_m7834fe1af97608e0), ScreenRectangle.empty()
            );
            this.stack.addLast(local3_2_m7834fe1af97608e0);
            return local3_2_m7834fe1af97608e0;
         } else {
            this.stack.addLast(arg0_m7834fe1af97608e0);
            return arg0_m7834fe1af97608e0;
         }
      }

      public boolean containsPoint(int arg0_m5834bab7983ef965, int arg1_m5834bab7983ef965) {
         return this.stack.isEmpty() ? true : this.stack.peek().containsPoint(arg0_m5834bab7983ef965, arg1_m5834bab7983ef965);
      }

      @Nullable
      public ScreenRectangle pop() {
         if (this.stack.isEmpty()) {
            throw new IllegalStateException("Scissor stack underflow");
         }

         this.stack.removeLast();
         return this.stack.peekLast();
      }
   }

   @OnlyIn(Dist.CLIENT)
   private static class TintMultiBufferSource implements MultiBufferSource {
      private final MultiBufferSource delegate;
      private final int tint;
      private final boolean useTranslucent;

      private static boolean isGlintRenderType(RenderType arg0_m9230d7175273155a) {
         return arg0_m9230d7175273155a == RenderType.glint()
            || arg0_m9230d7175273155a == RenderType.glintTranslucent()
            || arg0_m9230d7175273155a == RenderType.entityGlint()
            || arg0_m9230d7175273155a == RenderType.armorEntityGlint();
      }

      private TintMultiBufferSource(MultiBufferSource arg0_me8e148970fcf27e8, int arg1_me8e148970fcf27e8, boolean arg2_me8e148970fcf27e8) {
         this.delegate = arg0_me8e148970fcf27e8;
         this.tint = arg1_me8e148970fcf27e8;
         this.useTranslucent = arg2_me8e148970fcf27e8;
      }

      @Override
      public VertexConsumer getBuffer(RenderType arg0_mcefa9fe2a114f1da) {
         RenderType local2_1_mcefa9fe2a114f1da = arg0_mcefa9fe2a114f1da;
         if (this.useTranslucent && isGlintRenderType(local2_1_mcefa9fe2a114f1da)) {
            return GuiGraphics.DiscardVertexConsumer.INSTANCE;
         }

         if (this.useTranslucent) {
            local2_1_mcefa9fe2a114f1da = RenderType.forceTranslucent(local2_1_mcefa9fe2a114f1da);
         }

         return new GuiGraphics.TintVertexConsumer(this.delegate.getBuffer(local2_1_mcefa9fe2a114f1da), this.tint);
      }
   }

   @OnlyIn(Dist.CLIENT)
   private static class TintVertexConsumer implements VertexConsumer {
      private final VertexConsumer delegate;
      private final int mulR;
      private final int mulG;
      private final int mulB;
      private final int mulA;

      @Override
      public VertexConsumer setUv(float arg0_m34f7036004b3c17a, float arg1_m34f7036004b3c17a) {
         this.delegate.setUv(arg0_m34f7036004b3c17a, arg1_m34f7036004b3c17a);
         return this;
      }

      @Override
      public VertexConsumer setUv2(int arg0_me8bb2f853e920e4d, int arg1_me8bb2f853e920e4d) {
         this.delegate.setUv2(arg0_me8bb2f853e920e4d, arg1_me8bb2f853e920e4d);
         return this;
      }

      @Override
      public VertexConsumer setColor(int arg0_mb6a963e02b386a8f, int arg1_mb6a963e02b386a8f, int arg2_mb6a963e02b386a8f, int arg3_mb6a963e02b386a8f) {
         int local5_1_mb6a963e02b386a8f = arg0_mb6a963e02b386a8f * this.mulR / 255;
         int local6_2_mb6a963e02b386a8f = arg1_mb6a963e02b386a8f * this.mulG / 255;
         int local7_3_mb6a963e02b386a8f = arg2_mb6a963e02b386a8f * this.mulB / 255;
         int local8_4_mb6a963e02b386a8f = arg3_mb6a963e02b386a8f * this.mulA / 255;
         this.delegate.setColor(local5_1_mb6a963e02b386a8f, local6_2_mb6a963e02b386a8f, local7_3_mb6a963e02b386a8f, local8_4_mb6a963e02b386a8f);
         return this;
      }

      @Override
      public VertexConsumer setNormal(float arg0_mf343258bac818478, float arg1_mf343258bac818478, float arg2_mf343258bac818478) {
         this.delegate.setNormal(arg0_mf343258bac818478, arg1_mf343258bac818478, arg2_mf343258bac818478);
         return this;
      }

      @Override
      public VertexConsumer setUv1(int arg0_mb9bd6053e6f45c4c, int arg1_mb9bd6053e6f45c4c) {
         this.delegate.setUv1(arg0_mb9bd6053e6f45c4c, arg1_mb9bd6053e6f45c4c);
         return this;
      }

      private TintVertexConsumer(VertexConsumer arg0_m338204facfc5f477, int arg1_m338204facfc5f477) {
         this.delegate = arg0_m338204facfc5f477;
         this.mulA = ARGB.alpha(arg1_m338204facfc5f477);
         this.mulR = ARGB.red(arg1_m338204facfc5f477);
         this.mulG = ARGB.green(arg1_m338204facfc5f477);
         this.mulB = ARGB.blue(arg1_m338204facfc5f477);
      }

      @Override
      public VertexConsumer addVertex(float arg0_m1f26e1c0d241d208, float arg1_m1f26e1c0d241d208, float arg2_m1f26e1c0d241d208) {
         this.delegate.addVertex(arg0_m1f26e1c0d241d208, arg1_m1f26e1c0d241d208, arg2_m1f26e1c0d241d208);
         return this;
      }
   }
}

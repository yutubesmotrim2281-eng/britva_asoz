package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.ReloadableTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.MenuWorldTransitionRenderer;
import sg.MenuWorldManager;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public class LoadingOverlay extends Overlay {
   public static final ResourceLocation MOJANG_STUDIOS_LOGO_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/title/mojangstudios.png");
   private static final int LOGO_BACKGROUND_COLOR = ARGB.color(255, 239, 50, 61);
   private static final int LOGO_BACKGROUND_COLOR_DARK = ARGB.color(255, 0, 0, 0);
   private static final IntSupplier BRAND_BACKGROUND = () -> Minecraft.getInstance().options.darkMojangStudiosBackground().get()
      ? LOGO_BACKGROUND_COLOR_DARK
      : LOGO_BACKGROUND_COLOR;
   private static final int LOGO_SCALE = 240;
   private static final float LOGO_QUARTER_FLOAT = 60.0F;
   private static final int LOGO_QUARTER = 60;
   private static final int LOGO_HALF = 120;
   private static final float LOGO_OVERLAP = 0.0625F;
   private static final float SMOOTHING = 0.95F;
   public static final long FADE_OUT_TIME = 1000L;
   public static final long FADE_IN_TIME = 500L;
   private final Minecraft minecraft;
   private final ReloadInstance reload;
   private final Consumer<Optional<Throwable>> onFinish;
   private final boolean fadeIn;
   private float currentProgress;
   private long fadeOutStart = -1L;
   private long fadeInStart = -1L;
   private static float britvaAlpha;
   private final StringBuilder britvaTrace = new StringBuilder();
   private int britvaTraceCount;

   private void drawProgressBar(
      GuiGraphics arg0_m3d1013a96b9db1d5,
      int arg1_m3d1013a96b9db1d5,
      int arg2_m3d1013a96b9db1d5,
      int arg3_m3d1013a96b9db1d5,
      int arg4_m3d1013a96b9db1d5,
      float arg5_m3d1013a96b9db1d5
   ) {
      int local7_1_m3d1013a96b9db1d5 = Mth.ceil((arg3_m3d1013a96b9db1d5 - arg1_m3d1013a96b9db1d5 - 2) * this.currentProgress);
      int local8_2_m3d1013a96b9db1d5 = Math.round(arg5_m3d1013a96b9db1d5 * 255.0F);
      int local9_3_m3d1013a96b9db1d5 = ARGB.color(local8_2_m3d1013a96b9db1d5, 255, 255, 255);
      arg0_m3d1013a96b9db1d5.fill(
         arg1_m3d1013a96b9db1d5 + 2,
         arg2_m3d1013a96b9db1d5 + 2,
         arg1_m3d1013a96b9db1d5 + local7_1_m3d1013a96b9db1d5,
         arg4_m3d1013a96b9db1d5 - 2,
         local9_3_m3d1013a96b9db1d5
      );
      arg0_m3d1013a96b9db1d5.fill(
         arg1_m3d1013a96b9db1d5 + 1, arg2_m3d1013a96b9db1d5, arg3_m3d1013a96b9db1d5 - 1, arg2_m3d1013a96b9db1d5 + 1, local9_3_m3d1013a96b9db1d5
      );
      arg0_m3d1013a96b9db1d5.fill(
         arg1_m3d1013a96b9db1d5 + 1, arg4_m3d1013a96b9db1d5, arg3_m3d1013a96b9db1d5 - 1, arg4_m3d1013a96b9db1d5 - 1, local9_3_m3d1013a96b9db1d5
      );
      arg0_m3d1013a96b9db1d5.fill(
         arg1_m3d1013a96b9db1d5, arg2_m3d1013a96b9db1d5, arg1_m3d1013a96b9db1d5 + 1, arg4_m3d1013a96b9db1d5, local9_3_m3d1013a96b9db1d5
      );
      arg0_m3d1013a96b9db1d5.fill(
         arg3_m3d1013a96b9db1d5, arg2_m3d1013a96b9db1d5, arg3_m3d1013a96b9db1d5 - 1, arg4_m3d1013a96b9db1d5, local9_3_m3d1013a96b9db1d5
      );
   }

   @Override
   public boolean isPauseScreen() {
      return true;
   }

   public static float britvaAlpha() {
      return britvaAlpha;
   }

   public LoadingOverlay(
      Minecraft arg0_m5627d5b5fd0f34b9,
      ReloadInstance arg1_m5627d5b5fd0f34b9,
      Consumer<Optional<Throwable>> arg2_m5627d5b5fd0f34b9,
      boolean arg3_m5627d5b5fd0f34b9
   ) {
      this.minecraft = arg0_m5627d5b5fd0f34b9;
      this.reload = arg1_m5627d5b5fd0f34b9;
      this.onFinish = arg2_m5627d5b5fd0f34b9;
      this.fadeIn = arg3_m5627d5b5fd0f34b9;
   }

   @Override
   public void render(GuiGraphics arg0_mbd521ab42c1e543d, int arg1_mbd521ab42c1e543d, int arg2_mbd521ab42c1e543d, float arg3_mbd521ab42c1e543d) {
      int local5_1_mbd521ab42c1e543d = arg0_mbd521ab42c1e543d.guiWidth();
      int local6_2_mbd521ab42c1e543d = arg0_mbd521ab42c1e543d.guiHeight();
      long local7_3_mbd521ab42c1e543d = Util.getMillis();
      boolean local9_6_mbd521ab42c1e543d = sg.MenuWorldTransitionRenderer.isTransitionArmed() && sg.MenuWorldManager.isIntroReleasedAndRevealed() && sg.MenuWorldManager.isReadyForRendering();
      if (this.fadeOutStart == -1L) {
         sg.MenuWorldManager.holdIntro();
      }

      if (this.fadeIn && this.fadeInStart == -1L) {
         this.fadeInStart = local7_3_mbd521ab42c1e543d;
      }

      float local10_11_mbd521ab42c1e543d = this.fadeOutStart > -1L ? (float)(local7_3_mbd521ab42c1e543d - this.fadeOutStart) / 1000.0F : -1.0F;
      if (this.fadeOutStart > -1L && sg.MenuWorldManager.shouldHoldLoadingOverlay()) {
         this.fadeOutStart = local7_3_mbd521ab42c1e543d;
         local10_11_mbd521ab42c1e543d = 0.0F;
      } else if (local9_6_mbd521ab42c1e543d && local10_11_mbd521ab42c1e543d > -1.0F && local10_11_mbd521ab42c1e543d < 2.0F) {
         this.fadeOutStart = local7_3_mbd521ab42c1e543d - 2000L;
         local10_11_mbd521ab42c1e543d = 2.0F;
      }

      float local11_16_mbd521ab42c1e543d = this.fadeInStart > -1L ? (float)(local7_3_mbd521ab42c1e543d - this.fadeInStart) / 500.0F : -1.0F;
      float local12_19_mbd521ab42c1e543d;
      if (local10_11_mbd521ab42c1e543d >= 1.0F) {
         if (this.minecraft.screen != null) {
            sg.VanillaUiSkinRenderer.beginScreen(arg0_mbd521ab42c1e543d, this.minecraft.screen);
            this.minecraft.screen.render(arg0_mbd521ab42c1e543d, 0, 0, arg3_mbd521ab42c1e543d);
            sg.VanillaUiSkinRenderer.endScreen(arg0_mbd521ab42c1e543d);
         }

         int local13_18_mbd521ab42c1e543d = Mth.ceil((1.0F - Mth.clamp(local10_11_mbd521ab42c1e543d - 1.0F, 0.0F, 1.0F)) * 255.0F);
         arg0_mbd521ab42c1e543d.fill(
            RenderType.guiOverlay(),
            0,
            0,
            local5_1_mbd521ab42c1e543d,
            local6_2_mbd521ab42c1e543d,
            replaceAlpha(BRAND_BACKGROUND.getAsInt(), local13_18_mbd521ab42c1e543d)
         );
         local12_19_mbd521ab42c1e543d = 1.0F - Mth.clamp(local10_11_mbd521ab42c1e543d - 1.0F, 0.0F, 1.0F);
      } else if (this.fadeIn) {
         if (this.minecraft.screen != null && local11_16_mbd521ab42c1e543d < 1.0F) {
            sg.VanillaUiSkinRenderer.beginScreen(arg0_mbd521ab42c1e543d, this.minecraft.screen);
            this.minecraft.screen.render(arg0_mbd521ab42c1e543d, arg1_mbd521ab42c1e543d, arg2_mbd521ab42c1e543d, arg3_mbd521ab42c1e543d);
            sg.VanillaUiSkinRenderer.endScreen(arg0_mbd521ab42c1e543d);
         }

         int local13_22_mbd521ab42c1e543d = Mth.ceil(Mth.clamp(local11_16_mbd521ab42c1e543d, 0.15, 1.0) * 255.0);
         arg0_mbd521ab42c1e543d.fill(
            RenderType.guiOverlay(),
            0,
            0,
            local5_1_mbd521ab42c1e543d,
            local6_2_mbd521ab42c1e543d,
            replaceAlpha(BRAND_BACKGROUND.getAsInt(), local13_22_mbd521ab42c1e543d)
         );
         local12_19_mbd521ab42c1e543d = Mth.clamp(local11_16_mbd521ab42c1e543d, 0.0F, 1.0F);
      } else {
         int local13_25_mbd521ab42c1e543d = BRAND_BACKGROUND.getAsInt();
         float local14_26_mbd521ab42c1e543d = (local13_25_mbd521ab42c1e543d >> 16 & 0xFF) / 255.0F;
         float local15_27_mbd521ab42c1e543d = (local13_25_mbd521ab42c1e543d >> 8 & 0xFF) / 255.0F;
         float local16_28_mbd521ab42c1e543d = (local13_25_mbd521ab42c1e543d & 0xFF) / 255.0F;
         GlStateManager._clearColor(local14_26_mbd521ab42c1e543d, local15_27_mbd521ab42c1e543d, local16_28_mbd521ab42c1e543d, 1.0F);
         GlStateManager._clear(16384);
         local12_19_mbd521ab42c1e543d = 1.0F;
      }

      britvaAlpha = local12_19_mbd521ab42c1e543d;
      if (local10_11_mbd521ab42c1e543d > -1.0F) {
         if (this.britvaTraceCount >= 120) {
            this.britvaTrace.delete(0, this.britvaTrace.indexOf(" ") + 1);
            this.britvaTraceCount--;
         }

         this.britvaTrace
            .append(
               String.format(
                  Locale.ROOT,
                  "%.2f/%.2f%s%s ",
                  local10_11_mbd521ab42c1e543d,
                  local12_19_mbd521ab42c1e543d,
                  local9_6_mbd521ab42c1e543d ? "F" : "",
                  sg.MenuWorldManager.isReadyForRendering() ? "V" : ""
               )
            );
         this.britvaTraceCount++;
      }

      int local13_36_mbd521ab42c1e543d = (int)(arg0_mbd521ab42c1e543d.guiWidth() * 0.5);
      int local14_37_mbd521ab42c1e543d = (int)(arg0_mbd521ab42c1e543d.guiHeight() * 0.5);
      double local15_38_mbd521ab42c1e543d = Math.min(arg0_mbd521ab42c1e543d.guiWidth() * 0.75, arg0_mbd521ab42c1e543d.guiHeight()) * 0.25;
      int local17_39_mbd521ab42c1e543d = (int)(local15_38_mbd521ab42c1e543d * 0.5);
      double local18_40_mbd521ab42c1e543d = local15_38_mbd521ab42c1e543d * 4.0;
      int local20_41_mbd521ab42c1e543d = (int)(local18_40_mbd521ab42c1e543d * 0.5);
      int local21_42_mbd521ab42c1e543d = ARGB.white(local12_19_mbd521ab42c1e543d);
      arg0_mbd521ab42c1e543d.blit(
         arg0_m9983d56b690f24ba -> RenderType.mojangLogo(),
         MOJANG_STUDIOS_LOGO_LOCATION,
         local13_36_mbd521ab42c1e543d - local20_41_mbd521ab42c1e543d,
         local14_37_mbd521ab42c1e543d - local17_39_mbd521ab42c1e543d,
         -0.0625F,
         0.0F,
         local20_41_mbd521ab42c1e543d,
         (int)local15_38_mbd521ab42c1e543d,
         120,
         60,
         120,
         120,
         local21_42_mbd521ab42c1e543d
      );
      arg0_mbd521ab42c1e543d.blit(
         arg0_m2cbe9d2fa3ccf0bc -> RenderType.mojangLogo(),
         MOJANG_STUDIOS_LOGO_LOCATION,
         local13_36_mbd521ab42c1e543d,
         local14_37_mbd521ab42c1e543d - local17_39_mbd521ab42c1e543d,
         0.0625F,
         60.0F,
         local20_41_mbd521ab42c1e543d,
         (int)local15_38_mbd521ab42c1e543d,
         120,
         60,
         120,
         120,
         local21_42_mbd521ab42c1e543d
      );
      int local22_43_mbd521ab42c1e543d = (int)(arg0_mbd521ab42c1e543d.guiHeight() * 0.8325);
      float local23_44_mbd521ab42c1e543d = this.reload.getActualProgress();
      this.currentProgress = Mth.clamp(this.currentProgress * 0.95F + local23_44_mbd521ab42c1e543d * 0.050000012F, 0.0F, 1.0F);
      if (local10_11_mbd521ab42c1e543d < 1.0F) {
         this.drawProgressBar(
            arg0_mbd521ab42c1e543d,
            local5_1_mbd521ab42c1e543d / 2 - local20_41_mbd521ab42c1e543d,
            local22_43_mbd521ab42c1e543d - 5,
            local5_1_mbd521ab42c1e543d / 2 + local20_41_mbd521ab42c1e543d,
            local22_43_mbd521ab42c1e543d + 5,
            1.0F - Mth.clamp(local10_11_mbd521ab42c1e543d, 0.0F, 1.0F)
         );
      }

      if (local10_11_mbd521ab42c1e543d >= 2.0F) {
         if (this.britvaTraceCount > 0) {
            LogUtils.getLogger().info("britva alpha: {}", this.britvaTrace.toString().trim());
            this.britvaTraceCount = 0;
         }

         this.minecraft.setOverlay(null);
      }

      if (this.fadeOutStart == -1L && this.reload.isDone() && (!this.fadeIn || local11_16_mbd521ab42c1e543d >= 2.0F)) {
         try {
            this.reload.checkExceptions();
            this.onFinish.accept(Optional.empty());
         } catch (Throwable local24_51_mbd521ab42c1e543d) {
            this.onFinish.accept(Optional.of(local24_51_mbd521ab42c1e543d));
         }

         this.fadeOutStart = Util.getMillis();
         sg.MenuWorldManager.releaseIntro();
         if (this.minecraft.screen != null) {
            this.minecraft.screen.init(this.minecraft, arg0_mbd521ab42c1e543d.guiWidth(), arg0_mbd521ab42c1e543d.guiHeight());
         }
      }
   }

   public static void registerTextures(TextureManager arg0_m9d2e306e2b2ec630) {
      arg0_m9d2e306e2b2ec630.registerAndLoad(MOJANG_STUDIOS_LOGO_LOCATION, new LoadingOverlay.LogoTexture());
   }

   private static int replaceAlpha(int arg0_m38512021d9551eec, int arg1_m38512021d9551eec) {
      return arg0_m38512021d9551eec & 16777215 | arg1_m38512021d9551eec << 24;
   }

   @OnlyIn(Dist.CLIENT)
   static class LogoTexture extends ReloadableTexture {
      @Override
      public TextureContents loadContents(ResourceManager var1) throws IOException {
         ResourceProvider var2 = Minecraft.getInstance().getVanillaPackResources().asProvider();

         try (InputStream var4 = var2.open(LoadingOverlay.MOJANG_STUDIOS_LOGO_LOCATION)) {
            return new TextureContents(NativeImage.read(var4), new TextureMetadataSection(true, true));
         }
      }

      public LogoTexture() {
         super(LoadingOverlay.MOJANG_STUDIOS_LOGO_LOCATION);
      }
   }
}

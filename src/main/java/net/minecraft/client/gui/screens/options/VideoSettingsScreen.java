package net.minecraft.client.gui.screens.options;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.VideoMode;
import com.mojang.blaze3d.platform.Window;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GpuWarnlistManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.blaze3d.platform.Monitor;

@OnlyIn(Dist.CLIENT)
public class VideoSettingsScreen extends OptionsSubScreen {
   private static final Component TITLE = Component.translatable("options.videoTitle");
   private static final Component FABULOUS = Component.translatable("options.graphics.fabulous").withStyle(ChatFormatting.ITALIC);
   private static final Component WARNING_MESSAGE = Component.translatable("options.graphics.warning.message", FABULOUS, FABULOUS);
   private static final Component WARNING_TITLE = Component.translatable("options.graphics.warning.title").withStyle(ChatFormatting.RED);
   private static final Component BUTTON_ACCEPT = Component.translatable("options.graphics.warning.accept");
   private static final Component BUTTON_CANCEL = Component.translatable("options.graphics.warning.cancel");
   private final GpuWarnlistManager gpuWarnlistManager;
   private final int oldMipmaps;

   public VideoSettingsScreen(Screen arg0_m023ed24c1d1a8d53, Minecraft arg1_m023ed24c1d1a8d53, Options arg2_m023ed24c1d1a8d53) {
      super(arg0_m023ed24c1d1a8d53, arg2_m023ed24c1d1a8d53, TITLE);
      this.gpuWarnlistManager = arg1_m023ed24c1d1a8d53.getGpuWarnlistManager();
      this.gpuWarnlistManager.resetWarnings();
      if (arg2_m023ed24c1d1a8d53.graphicsMode().get() == GraphicsStatus.FABULOUS) {
         this.gpuWarnlistManager.dismissWarning();
      }

      this.oldMipmaps = arg2_m023ed24c1d1a8d53.mipmapLevels().get();
   }

   @Override
   public boolean mouseClicked(double arg0_m60e481c769b11ab7, double arg1_m60e481c769b11ab7, int arg2_m60e481c769b11ab7) {
      if (super.mouseClicked(arg0_m60e481c769b11ab7, arg1_m60e481c769b11ab7, arg2_m60e481c769b11ab7)) {
         if (this.gpuWarnlistManager.isShowingWarning()) {
            List<Component> local6_1_m60e481c769b11ab7 = Lists.newArrayList(WARNING_MESSAGE, CommonComponents.NEW_LINE);
            String local7_2_m60e481c769b11ab7 = this.gpuWarnlistManager.getRendererWarnings();
            if (local7_2_m60e481c769b11ab7 != null) {
               local6_1_m60e481c769b11ab7.add(CommonComponents.NEW_LINE);
               local6_1_m60e481c769b11ab7.add(
                  Component.translatable("options.graphics.warning.renderer", local7_2_m60e481c769b11ab7).withStyle(ChatFormatting.GRAY)
               );
            }

            String local8_4_m60e481c769b11ab7 = this.gpuWarnlistManager.getVendorWarnings();
            if (local8_4_m60e481c769b11ab7 != null) {
               local6_1_m60e481c769b11ab7.add(CommonComponents.NEW_LINE);
               local6_1_m60e481c769b11ab7.add(
                  Component.translatable("options.graphics.warning.vendor", local8_4_m60e481c769b11ab7).withStyle(ChatFormatting.GRAY)
               );
            }

            String local9_6_m60e481c769b11ab7 = this.gpuWarnlistManager.getVersionWarnings();
            if (local9_6_m60e481c769b11ab7 != null) {
               local6_1_m60e481c769b11ab7.add(CommonComponents.NEW_LINE);
               local6_1_m60e481c769b11ab7.add(
                  Component.translatable("options.graphics.warning.version", local9_6_m60e481c769b11ab7).withStyle(ChatFormatting.GRAY)
               );
            }

            this.minecraft
               .setScreen(
                  new UnsupportedGraphicsWarningScreen(
                     WARNING_TITLE,
                     local6_1_m60e481c769b11ab7,
                     ImmutableList.of(new UnsupportedGraphicsWarningScreen.ButtonOption(BUTTON_ACCEPT, arg0_mc41c1a60069665b2 -> {
                        this.options.graphicsMode().set(GraphicsStatus.FABULOUS);
                        Minecraft.getInstance().levelRenderer.allChanged();
                        this.gpuWarnlistManager.dismissWarning();
                        this.minecraft.setScreen(this);
                     }), new UnsupportedGraphicsWarningScreen.ButtonOption(BUTTON_CANCEL, arg0_m6072606338e6decf -> {
                        this.gpuWarnlistManager.dismissWarningAndSkipFabulous();
                        this.minecraft.setScreen(this);
                     }))
                  )
               );
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void onClose() {
      this.minecraft.getWindow().changeFullscreenVideoMode();
      super.onClose();
   }

   @Override
   protected void addOptions() {
      int local1_1_m840e86552d92d1b9 = -1;
      Window local2_2_m840e86552d92d1b9 = this.minecraft.getWindow();
      com.mojang.blaze3d.platform.Monitor local3_3_m840e86552d92d1b9 = local2_2_m840e86552d92d1b9.findBestMonitor();
      int local4_4_m840e86552d92d1b9;
      if (local3_3_m840e86552d92d1b9 == null) {
         local4_4_m840e86552d92d1b9 = -1;
      } else {
         Optional<VideoMode> local5_6_m840e86552d92d1b9 = local2_2_m840e86552d92d1b9.getPreferredFullscreenVideoMode();
         local4_4_m840e86552d92d1b9 = local5_6_m840e86552d92d1b9.<Integer>map(local3_3_m840e86552d92d1b9::getVideoModeIndex).orElse(-1);
      }

      OptionInstance<Integer> local5_11_m840e86552d92d1b9 = new OptionInstance<>(
         "options.fullscreen.resolution",
         OptionInstance.noTooltip(),
         (arg1_m117306a2a9b10b8d, arg2_m117306a2a9b10b8d) -> {
            if (local3_3_m840e86552d92d1b9 == null) {
               return Component.translatable("options.fullscreen.unavailable");
            }

            if (arg2_m117306a2a9b10b8d == -1) {
               return Options.genericValueLabel(arg1_m117306a2a9b10b8d, Component.translatable("options.fullscreen.current"));
            }

            VideoMode local3_3_m117306a2a9b10b8d = local3_3_m840e86552d92d1b9.getMode(arg2_m117306a2a9b10b8d);
            return Options.genericValueLabel(
               arg1_m117306a2a9b10b8d,
               Component.translatable(
                  "options.fullscreen.entry",
                  local3_3_m117306a2a9b10b8d.getWidth(),
                  local3_3_m117306a2a9b10b8d.getHeight(),
                  local3_3_m117306a2a9b10b8d.getRefreshRate(),
                  local3_3_m117306a2a9b10b8d.getRedBits() + local3_3_m117306a2a9b10b8d.getGreenBits() + local3_3_m117306a2a9b10b8d.getBlueBits()
               )
            );
         },
         new OptionInstance.IntRange(-1, local3_3_m840e86552d92d1b9 != null ? local3_3_m840e86552d92d1b9.getModeCount() - 1 : -1),
         local4_4_m840e86552d92d1b9,
         arg2_m50be0be6b7aa6799 -> {
            if (local3_3_m840e86552d92d1b9 != null) {
               local2_2_m840e86552d92d1b9.setPreferredFullscreenVideoMode(
                  arg2_m50be0be6b7aa6799 == -1 ? Optional.empty() : Optional.of(local3_3_m840e86552d92d1b9.getMode(arg2_m50be0be6b7aa6799))
               );
            }
         }
      );
      this.list.addBig(local5_11_m840e86552d92d1b9);
      this.list.addBig(this.options.biomeBlendRadius());
      this.list.addSmall(options(this.options));
   }

   public static OptionInstance<?>[] options(Options arg0_mc2b4d1a3e05be5ab) {
      return new OptionInstance[]{
         arg0_mc2b4d1a3e05be5ab.graphicsMode(),
         arg0_mc2b4d1a3e05be5ab.renderDistance(),
         arg0_mc2b4d1a3e05be5ab.prioritizeChunkUpdates(),
         arg0_mc2b4d1a3e05be5ab.simulationDistance(),
         arg0_mc2b4d1a3e05be5ab.ambientOcclusion(),
         arg0_mc2b4d1a3e05be5ab.framerateLimit(),
         arg0_mc2b4d1a3e05be5ab.enableVsync(),
         arg0_mc2b4d1a3e05be5ab.inactivityFpsLimit(),
         arg0_mc2b4d1a3e05be5ab.guiScale(),
         arg0_mc2b4d1a3e05be5ab.attackIndicator(),
         arg0_mc2b4d1a3e05be5ab.gamma(),
         arg0_mc2b4d1a3e05be5ab.cloudStatus(),
         arg0_mc2b4d1a3e05be5ab.fullscreen(),
         arg0_mc2b4d1a3e05be5ab.particles(),
         arg0_mc2b4d1a3e05be5ab.mipmapLevels(),
         arg0_mc2b4d1a3e05be5ab.entityShadows(),
         arg0_mc2b4d1a3e05be5ab.screenEffectScale(),
         arg0_mc2b4d1a3e05be5ab.entityDistanceScaling(),
         arg0_mc2b4d1a3e05be5ab.fovEffectScale(),
         arg0_mc2b4d1a3e05be5ab.showAutosaveIndicator(),
         arg0_mc2b4d1a3e05be5ab.glintSpeed(),
         arg0_mc2b4d1a3e05be5ab.glintStrength(),
         arg0_mc2b4d1a3e05be5ab.menuBackgroundBlurriness(),
         arg0_mc2b4d1a3e05be5ab.bobView()
      };
   }

   @Override
   public boolean mouseScrolled(double arg0_mc916d4b7492e4d88, double arg1_mc916d4b7492e4d88, double arg2_mc916d4b7492e4d88, double arg3_mc916d4b7492e4d88) {
      if (Screen.hasControlDown()) {
         OptionInstance<Integer> local9_1_mc916d4b7492e4d88 = this.options.guiScale();
         if (local9_1_mc916d4b7492e4d88.values() instanceof OptionInstance.ClampingLazyMaxIntRange local10_2_mc916d4b7492e4d88) {
            int local11_3_mc916d4b7492e4d88 = local9_1_mc916d4b7492e4d88.get();
            int local12_6_mc916d4b7492e4d88 = local11_3_mc916d4b7492e4d88 == 0 ? local10_2_mc916d4b7492e4d88.maxInclusive() + 1 : local11_3_mc916d4b7492e4d88;
            int local13_7_mc916d4b7492e4d88 = local12_6_mc916d4b7492e4d88 + (int)Math.signum(arg3_mc916d4b7492e4d88);
            if (local13_7_mc916d4b7492e4d88 != 0
               && local13_7_mc916d4b7492e4d88 <= local10_2_mc916d4b7492e4d88.maxInclusive()
               && local13_7_mc916d4b7492e4d88 >= local10_2_mc916d4b7492e4d88.minInclusive()) {
               CycleButton<Integer> local14_8_mc916d4b7492e4d88 = (CycleButton<Integer>)this.list.findOption(local9_1_mc916d4b7492e4d88);
               if (local14_8_mc916d4b7492e4d88 != null) {
                  local9_1_mc916d4b7492e4d88.set(local13_7_mc916d4b7492e4d88);
                  local14_8_mc916d4b7492e4d88.setValue(local13_7_mc916d4b7492e4d88);
                  this.list.setScrollAmount(0.0);
                  return true;
               }
            }
         }

         return false;
      } else {
         return super.mouseScrolled(arg0_mc916d4b7492e4d88, arg1_mc916d4b7492e4d88, arg2_mc916d4b7492e4d88, arg3_mc916d4b7492e4d88);
      }
   }

   @Override
   public void removed() {
      if (this.options.mipmapLevels().get() != this.oldMipmaps) {
         this.minecraft.updateMaxMipLevel(this.options.mipmapLevels().get());
         this.minecraft.delayTextureReload();
      }

      super.removed();
   }
}

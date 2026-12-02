package sg;

import britva.client.render.font.FontPrewarmService;

import britva.client.module.impl.utils.Bots;
import britva.client.render.font.Fonts;
import britva.client.screen.basefinder.BaseFinderGui;
import britva.client.screen.gui.ClickGui;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayDeque;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;

public final class FontPrewarmCoordinator {
   private static final int Дъ = 8;
   private static final int Дя = 1;
   private static final float[] TEXT_SIZES = new float[]{
      sg.FontPrewarmCoordinator.TEXT_SIZE_4,
      sg.FontPrewarmCoordinator.TEXT_SIZE_4_5,
      sg.FontPrewarmCoordinator.TEXT_SIZE_5,
      sg.FontPrewarmCoordinator.TEXT_SIZE_5_5,
      sg.FontPrewarmCoordinator.TEXT_SIZE_6,
      sg.FontPrewarmCoordinator.TEXT_SIZE_6_5,
      sg.FontPrewarmCoordinator.TEXT_SIZE_7,
      sg.FontPrewarmCoordinator.TEXT_SIZE_7_5,
      sg.FontPrewarmCoordinator.TEXT_SIZE_8,
      sg.FontPrewarmCoordinator.TEXT_SIZE_9,
      sg.FontPrewarmCoordinator.TEXT_SIZE_10,
      sg.FontPrewarmCoordinator.TEXT_SIZE_11
   };
   private static final float[] ICON_SIZES = new float[]{
      sg.FontPrewarmCoordinator.ICON_SIZE_4,
      sg.FontPrewarmCoordinator.ICON_SIZE_5,
      sg.FontPrewarmCoordinator.ICON_SIZE_6,
      sg.FontPrewarmCoordinator.ICON_SIZE_6_5,
      sg.FontPrewarmCoordinator.ICON_SIZE_7,
      sg.FontPrewarmCoordinator.ICON_SIZE_8,
      sg.FontPrewarmCoordinator.ICON_SIZE_10,
      sg.FontPrewarmCoordinator.ICON_SIZE_11
   };
   private static final float[] SIM_SIZES = new float[]{sg.FontPrewarmCoordinator.SIM_SIZE_5, sg.FontPrewarmCoordinator.SIM_SIZE_6, sg.FontPrewarmCoordinator.SIM_SIZE_7};
   private static final float[] V8_SIZES = new float[]{sg.FontPrewarmCoordinator.V8_SIZE_10, sg.FontPrewarmCoordinator.V8_SIZE_14};
   private static final long Iк = 2000L;
   private static final ArrayDeque<float[]> pendingFonts = new ArrayDeque<>();
   private static boolean initialized;
   private static String scaleSignature = "";
   private static long lastScaleCheckAt;
   private static final int ДЭ = 12;
   private static final Set<String> queuedFontKeys = new LinkedHashSet<>();
   private static final long SCALE_CHECK_INTERVAL_MS = 2000L;
   private static final float RANGE_MIN_TENTHS_SCALE = 10.0F;
   private static final float RANGE_MAX_TENTHS_SCALE = 10.0F;
   private static final float RANGE_TENTHS_DIVISOR = 10.0F;
   private static final float ROUND_TENTHS_MULTIPLIER = 10.0F;
   private static final float ROUND_TENTHS_DIVISOR = 10.0F;
   private static final float TEXT_SIZE_4 = 4.0F;
   private static final float TEXT_SIZE_4_5 = 4.5F;
   private static final float TEXT_SIZE_5 = 5.0F;
   private static final float TEXT_SIZE_5_5 = 5.5F;
   private static final float TEXT_SIZE_6 = 6.0F;
   private static final float TEXT_SIZE_6_5 = 6.5F;
   private static final float TEXT_SIZE_7 = 7.0F;
   private static final float TEXT_SIZE_7_5 = 7.5F;
   private static final float TEXT_SIZE_8 = 8.0F;
   private static final float TEXT_SIZE_9 = 9.0F;
   private static final float TEXT_SIZE_10 = 10.0F;
   private static final float TEXT_SIZE_11 = 11.0F;
   private static final float ICON_SIZE_4 = 4.0F;
   private static final float ICON_SIZE_5 = 5.0F;
   private static final float ICON_SIZE_6 = 6.0F;
   private static final float ICON_SIZE_6_5 = 6.5F;
   private static final float ICON_SIZE_7 = 7.0F;
   private static final float ICON_SIZE_8 = 8.0F;
   private static final float ICON_SIZE_10 = 10.0F;
   private static final float ICON_SIZE_11 = 11.0F;
   private static final float SIM_SIZE_5 = 5.0F;
   private static final float SIM_SIZE_6 = 6.0F;
   private static final float SIM_SIZE_7 = 7.0F;
   private static final float V8_SIZE_10 = 10.0F;
   private static final float V8_SIZE_14 = 14.0F;

   private static void requestUpcomingFonts(float guiScale) {
      int requestedCount = 0;

      for (float[] request : pendingFonts) {
         if (requestedCount++ >= 12) {
            break;
         }

         FontPrewarmService.prewarm(Fonts.values()[(int)request[0]].resourceName, request[1], guiScale);
      }
   }

   private static float getHudScale() {
      try {
         return sg.HudEditor.readLocalHudScale();
      } catch (Throwable hudScaleFailure) {
         return 1.0F;
      }
   }

   private static void rebuildQueue(String signature) {
      pendingFonts.clear();
      queuedFontKeys.clear();
      FontPrewarmService.clear();
      initialized = true;
      scaleSignature = signature;
      float hudScale = getHudScale();
      float clickGuiScale = getClickGuiScale();
      float botsScale = getBotsScale();
      float baseFinderScale = getBaseFinderScale();
      enqueueScaledSizes(Fonts.SUS_MEDIUM, TEXT_SIZES, hudScale);
      enqueueScaledSizes(Fonts.ICONS_NEW, ICON_SIZES, hudScale);
      enqueueScaledSizes(Fonts.SIM, SIM_SIZES, clickGuiScale);
      enqueueScaledSizes(Fonts.SUS_MEDIUM, TEXT_SIZES, clickGuiScale);
      enqueueScaledSizes(Fonts.ICONS_NEW, ICON_SIZES, clickGuiScale);
      enqueueScaledSizes(Fonts.ICONS, ICON_SIZES, clickGuiScale);
      enqueueScaledSizes(Fonts.SUS_MEDIUM, TEXT_SIZES, botsScale);
      enqueueScaledSizes(Fonts.ICONS_NEW, ICON_SIZES, botsScale);
      enqueueScaledSizes(Fonts.SUS_MEDIUM, TEXT_SIZES, baseFinderScale);
      enqueueScaledSizes(Fonts.ICONS_NEW, ICON_SIZES, baseFinderScale);
      enqueueScaledSizes(Fonts.SUS_REGULAR, TEXT_SIZES, baseFinderScale);
      enqueueScaledSizes(Fonts.SUS_MEDIUM, TEXT_SIZES, 1.0F);
      enqueueScaledSizes(Fonts.ICONS_NEW, ICON_SIZES, 1.0F);
      enqueueScaledSizes(Fonts.ICONS, ICON_SIZES, 1.0F);
      enqueueScaledSizes(Fonts.SUS_REGULAR, TEXT_SIZES, 1.0F);
      enqueueScaledSizes(Fonts.V8, V8_SIZES, 1.0F);
      enqueueRange(Fonts.SUS_MEDIUM, sg.DiscordPresenceSettingsScreen.getTextFontRange());
      enqueueRange(Fonts.ICONS_NEW, sg.DiscordPresenceSettingsScreen.getIconFontRange());
   }

   private static boolean isAtMainMenu() {
      try {
         return Minecraft.getInstance().level == null;
      } catch (Throwable mainMenuStateFailure) {
         return true;
      }
   }

   public static void tick() {
      if (RenderSystem.isOnRenderThread()) {
         long nowMillis = System.currentTimeMillis();
         if (!initialized || nowMillis - lastScaleCheckAt > SCALE_CHECK_INTERVAL_MS) {
            lastScaleCheckAt = nowMillis;
            String signature = getScaleSignature();
            if (!initialized || !signature.equals(scaleSignature)) {
               rebuildQueue(signature);
               return;
            }
         }

         if (!pendingFonts.isEmpty()) {
            float guiScale = Fonts.getGuiScale();
            requestUpcomingFonts(guiScale);
            int uploadBudget = isAtMainMenu() ? 8 : 1;

            for (int uploadedCount = 0;
               uploadedCount < uploadBudget && !pendingFonts.isEmpty();
               uploadedCount++
            ) {
               float[] request = pendingFonts.peekFirst();
               Fonts font = Fonts.values()[(int)request[0]];
               if (!FontPrewarmService.isPreparedOrFailed(
                  font.resourceName, request[1], guiScale
               )) {
                  break;
               }

               pendingFonts.pollFirst();

               try {
                  font.get(request[1]);
               } catch (Throwable fontUploadFailure) {
               }

               FontPrewarmService.discardPrepared(font.resourceName, request[1], guiScale);
            }
         }
      }
   }

   private static String getScaleSignature() {
      return getWindowScale() + "|" + getHudScale() + "|" + getClickGuiScale() + "|" + getBotsScale() + "|" + getBaseFinderScale();
   }

   private static void enqueueScaledSizes(Fonts font, float[] sizes, float scale) {
      for (float size : sizes) {
         enqueue(font, size * scale);
      }
   }

   private static float getBaseFinderScale() {
      try {
         return BaseFinderGui.loadScale();
      } catch (Throwable baseFinderScaleFailure) {
         return 1.0F;
      }
   }

   private static float getBotsScale() {
      try {
         return Bots.getOverlayScale();
      } catch (Throwable botsScaleFailure) {
         return 1.0F;
      }
   }

   private static void enqueueRange(Fonts font, float[] range) {
      int minimumTenths = (int)Math.floor(range[0] * RANGE_MIN_TENTHS_SCALE);
      int maximumTenths = (int)Math.ceil(range[1] * RANGE_MAX_TENTHS_SCALE);

      for (int sizeTenths = minimumTenths; sizeTenths <= maximumTenths; sizeTenths++) {
         enqueue(font, sizeTenths / RANGE_TENTHS_DIVISOR);
      }
   }

   private static float getWindowScale() {
      try {
         return (float)Minecraft.getInstance().getWindow().getGuiScale();
      } catch (Throwable windowScaleFailure) {
         return 2.0F;
      }
   }

   private FontPrewarmCoordinator() {
   }

   private static float getClickGuiScale() {
      try {
         return ClickGui.readSavedScale();
      } catch (Throwable clickGuiScaleFailure) {
         return 1.0F;
      }
   }

   private static void enqueue(Fonts font, float size) {
      float roundedSize = Math.round(size * ROUND_TENTHS_MULTIPLIER) / ROUND_TENTHS_DIVISOR;
      if (queuedFontKeys.add(font.ordinal() + ":" + roundedSize)) {
         pendingFonts.addLast(new float[]{font.ordinal(), roundedSize});
      }
   }
}

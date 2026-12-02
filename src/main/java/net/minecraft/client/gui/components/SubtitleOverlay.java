package net.minecraft.client.gui.components;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.audio.ListenerTransform;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEventListener;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SubtitleOverlay implements SoundEventListener {
   private static final long DISPLAY_TIME = 3000L;
   private final Minecraft minecraft;
   private final List<SubtitleOverlay.Subtitle> subtitles = Lists.newArrayList();
   private boolean isListening;
   private final List<SubtitleOverlay.Subtitle> audibleSubtitles = new ArrayList<>();

   public void render(GuiGraphics arg0_m59455cfd16e0fa70) {
      SoundManager local2_1_m59455cfd16e0fa70 = this.minecraft.getSoundManager();
      if (!this.isListening && this.minecraft.options.showSubtitles().get()) {
         local2_1_m59455cfd16e0fa70.addListener(this);
         this.isListening = true;
      } else if (this.isListening && !this.minecraft.options.showSubtitles().get()) {
         local2_1_m59455cfd16e0fa70.removeListener(this);
         this.isListening = false;
      }

      if (this.isListening) {
         ListenerTransform local3_4_m59455cfd16e0fa70 = local2_1_m59455cfd16e0fa70.getListenerTransform();
         Vec3 local4_5_m59455cfd16e0fa70 = local3_4_m59455cfd16e0fa70.position();
         Vec3 local5_6_m59455cfd16e0fa70 = local3_4_m59455cfd16e0fa70.forward();
         Vec3 local6_7_m59455cfd16e0fa70 = local3_4_m59455cfd16e0fa70.right();
         this.audibleSubtitles.clear();

         for (SubtitleOverlay.Subtitle local8_9_m59455cfd16e0fa70 : this.subtitles) {
            if (local8_9_m59455cfd16e0fa70.isAudibleFrom(local4_5_m59455cfd16e0fa70)) {
               this.audibleSubtitles.add(local8_9_m59455cfd16e0fa70);
            }
         }

         if (!this.audibleSubtitles.isEmpty()) {
            int local7_12_m59455cfd16e0fa70 = 0;
            int local8_13_m59455cfd16e0fa70 = 0;
            double local9_14_m59455cfd16e0fa70 = this.minecraft.options.notificationDisplayTime().get();
            Iterator<SubtitleOverlay.Subtitle> local11_15_m59455cfd16e0fa70 = this.audibleSubtitles.iterator();

            while (local11_15_m59455cfd16e0fa70.hasNext()) {
               SubtitleOverlay.Subtitle local12_16_m59455cfd16e0fa70 = local11_15_m59455cfd16e0fa70.next();
               local12_16_m59455cfd16e0fa70.purgeOldInstances(3000.0 * local9_14_m59455cfd16e0fa70);
               if (!local12_16_m59455cfd16e0fa70.isStillActive()) {
                  local11_15_m59455cfd16e0fa70.remove();
               } else {
                  local8_13_m59455cfd16e0fa70 = Math.max(local8_13_m59455cfd16e0fa70, this.minecraft.font.width(local12_16_m59455cfd16e0fa70.getText()));
               }
            }

            local8_13_m59455cfd16e0fa70 += this.minecraft.font.width("<")
               + this.minecraft.font.width(" ")
               + this.minecraft.font.width(">")
               + this.minecraft.font.width(" ");

            for (SubtitleOverlay.Subtitle local13_21_m59455cfd16e0fa70 : this.audibleSubtitles) {
               int local14_22_m59455cfd16e0fa70 = 255;
               Component local15_23_m59455cfd16e0fa70 = local13_21_m59455cfd16e0fa70.getText();
               SubtitleOverlay.SoundPlayedAt local16_24_m59455cfd16e0fa70 = local13_21_m59455cfd16e0fa70.getClosest(local4_5_m59455cfd16e0fa70);
               if (local16_24_m59455cfd16e0fa70 != null) {
                  Vec3 local17_25_m59455cfd16e0fa70 = local16_24_m59455cfd16e0fa70.location.subtract(local4_5_m59455cfd16e0fa70).normalize();
                  double local18_26_m59455cfd16e0fa70 = local6_7_m59455cfd16e0fa70.dot(local17_25_m59455cfd16e0fa70);
                  double local20_27_m59455cfd16e0fa70 = local5_6_m59455cfd16e0fa70.dot(local17_25_m59455cfd16e0fa70);
                  boolean local22_30_m59455cfd16e0fa70 = local20_27_m59455cfd16e0fa70 > 0.5;
                  int local23_31_m59455cfd16e0fa70 = local8_13_m59455cfd16e0fa70 / 2;
                  int local24_32_m59455cfd16e0fa70 = 9;
                  int local25_33_m59455cfd16e0fa70 = local24_32_m59455cfd16e0fa70 / 2;
                  float local26_34_m59455cfd16e0fa70 = 1.0F;
                  int local27_35_m59455cfd16e0fa70 = this.minecraft.font.width(local15_23_m59455cfd16e0fa70);
                  int local28_36_m59455cfd16e0fa70 = Mth.floor(
                     Mth.clampedLerp(
                        255.0F, 75.0F, (float)(Util.getMillis() - local16_24_m59455cfd16e0fa70.time) / (float)(3000.0 * local9_14_m59455cfd16e0fa70)
                     )
                  );
                  arg0_m59455cfd16e0fa70.pose().pushPose();
                  arg0_m59455cfd16e0fa70.pose()
                     .translate(
                        arg0_m59455cfd16e0fa70.guiWidth() - local23_31_m59455cfd16e0fa70 * 1.0F - 2.0F,
                        arg0_m59455cfd16e0fa70.guiHeight() - 35 - local7_12_m59455cfd16e0fa70 * (local24_32_m59455cfd16e0fa70 + 1) * 1.0F,
                        0.0F
                     );
                  arg0_m59455cfd16e0fa70.pose().scale(1.0F, 1.0F, 1.0F);
                  arg0_m59455cfd16e0fa70.fill(
                     -local23_31_m59455cfd16e0fa70 - 1,
                     -local25_33_m59455cfd16e0fa70 - 1,
                     local23_31_m59455cfd16e0fa70 + 1,
                     local25_33_m59455cfd16e0fa70 + 1,
                     this.minecraft.options.getBackgroundColor(0.8F)
                  );
                  int local29_37_m59455cfd16e0fa70 = ARGB.color(255, local28_36_m59455cfd16e0fa70, local28_36_m59455cfd16e0fa70, local28_36_m59455cfd16e0fa70);
                  if (!local22_30_m59455cfd16e0fa70) {
                     if (local18_26_m59455cfd16e0fa70 > 0.0) {
                        arg0_m59455cfd16e0fa70.drawString(
                           this.minecraft.font,
                           ">",
                           local23_31_m59455cfd16e0fa70 - this.minecraft.font.width(">"),
                           -local25_33_m59455cfd16e0fa70,
                           local29_37_m59455cfd16e0fa70
                        );
                     } else if (local18_26_m59455cfd16e0fa70 < 0.0) {
                        arg0_m59455cfd16e0fa70.drawString(
                           this.minecraft.font, "<", -local23_31_m59455cfd16e0fa70, -local25_33_m59455cfd16e0fa70, local29_37_m59455cfd16e0fa70
                        );
                     }
                  }

                  arg0_m59455cfd16e0fa70.drawString(
                     this.minecraft.font,
                     local15_23_m59455cfd16e0fa70,
                     -local27_35_m59455cfd16e0fa70 / 2,
                     -local25_33_m59455cfd16e0fa70,
                     local29_37_m59455cfd16e0fa70
                  );
                  arg0_m59455cfd16e0fa70.pose().popPose();
                  local7_12_m59455cfd16e0fa70++;
               }
            }
         }
      }
   }

   public SubtitleOverlay(Minecraft arg0_md3e00ddca0b65990) {
      this.minecraft = arg0_md3e00ddca0b65990;
   }

   @Override
   public void onPlaySound(SoundInstance arg0_me44a0caee181ca88, WeighedSoundEvents arg1_me44a0caee181ca88, float arg2_me44a0caee181ca88) {
      if (arg1_me44a0caee181ca88.getSubtitle() != null) {
         Component local4_1_me44a0caee181ca88 = arg1_me44a0caee181ca88.getSubtitle();
         if (!this.subtitles.isEmpty()) {
            for (SubtitleOverlay.Subtitle local6_3_me44a0caee181ca88 : this.subtitles) {
               if (local6_3_me44a0caee181ca88.getText().equals(local4_1_me44a0caee181ca88)) {
                  local6_3_me44a0caee181ca88.refresh(new Vec3(arg0_me44a0caee181ca88.getX(), arg0_me44a0caee181ca88.getY(), arg0_me44a0caee181ca88.getZ()));
                  return;
               }
            }
         }

         this.subtitles
            .add(
               new SubtitleOverlay.Subtitle(
                  local4_1_me44a0caee181ca88,
                  arg2_me44a0caee181ca88,
                  new Vec3(arg0_me44a0caee181ca88.getX(), arg0_me44a0caee181ca88.getY(), arg0_me44a0caee181ca88.getZ())
               )
            );
      }
   }

   @OnlyIn(Dist.CLIENT)
   record SoundPlayedAt(Vec3 location, long time) {
   }

   @OnlyIn(Dist.CLIENT)
   static class Subtitle {
      private final Component text;
      private final float range;
      private final List<SubtitleOverlay.SoundPlayedAt> playedAt = new ArrayList<>();

      public boolean isAudibleFrom(Vec3 arg0_m045b5c0b76e71dda) {
         if (Float.isInfinite(this.range)) {
            return true;
         }

         if (this.playedAt.isEmpty()) {
            return false;
         }

         SubtitleOverlay.SoundPlayedAt local2_3_m045b5c0b76e71dda = this.getClosest(arg0_m045b5c0b76e71dda);
         return local2_3_m045b5c0b76e71dda == null ? false : arg0_m045b5c0b76e71dda.closerThan(local2_3_m045b5c0b76e71dda.location, this.range);
      }

      public boolean isStillActive() {
         return !this.playedAt.isEmpty();
      }

      public Subtitle(Component arg0_mb32ab54549397152, float arg1_mb32ab54549397152, Vec3 arg2_mb32ab54549397152) {
         this.text = arg0_mb32ab54549397152;
         this.range = arg1_mb32ab54549397152;
         this.playedAt.add(new SubtitleOverlay.SoundPlayedAt(arg2_mb32ab54549397152, Util.getMillis()));
      }

      public Component getText() {
         return this.text;
      }

      public void refresh(Vec3 arg0_mea1a02f9b0da894e) {
         this.playedAt.removeIf(arg1_m560ac27033b305aa -> arg0_mea1a02f9b0da894e.equals(arg1_m560ac27033b305aa.location()));
         this.playedAt.add(new SubtitleOverlay.SoundPlayedAt(arg0_mea1a02f9b0da894e, Util.getMillis()));
      }

      public void purgeOldInstances(double arg0_m7a3bcfcd2cb73148) {
         long local3_1_m7a3bcfcd2cb73148 = Util.getMillis();
         this.playedAt.removeIf(arg2_mce369522f3a130e2 -> local3_1_m7a3bcfcd2cb73148 - arg2_mce369522f3a130e2.time() > arg0_m7a3bcfcd2cb73148);
      }

      @Nullable
      public SubtitleOverlay.SoundPlayedAt getClosest(Vec3 arg0_m5521c03f972894eb) {
         if (this.playedAt.isEmpty()) {
            return null;
         } else {
            return this.playedAt.size() == 1
               ? this.playedAt.getFirst()
               : this.playedAt
                  .stream()
                  .min(Comparator.comparingDouble(arg1_m8f05d8d1e5eea68b -> arg1_m8f05d8d1e5eea68b.location().distanceTo(arg0_m5521c03f972894eb)))
                  .orElse(null);
         }
      }
   }
}

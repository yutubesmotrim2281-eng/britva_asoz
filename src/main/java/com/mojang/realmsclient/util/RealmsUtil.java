package com.mojang.realmsclient.util;

import com.mojang.authlib.yggdrasil.ProfileResult;
import java.util.Date;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsUtil {
   private static final Component RIGHT_NOW = Component.translatable("mco.util.time.now");
   private static final int MINUTES = 60;
   private static final int HOURS = 3600;
   private static final int DAYS = 86400;

   public static void renderPlayerFace(
      GuiGraphics arg0_m2f2df2461348c9fd, int arg1_m2f2df2461348c9fd, int arg2_m2f2df2461348c9fd, int arg3_m2f2df2461348c9fd, UUID arg4_m2f2df2461348c9fd
   ) {
      Minecraft local5_1_m2f2df2461348c9fd = Minecraft.getInstance();
      ProfileResult local6_2_m2f2df2461348c9fd = local5_1_m2f2df2461348c9fd.getMinecraftSessionService().fetchProfile(arg4_m2f2df2461348c9fd, false);
      PlayerSkin local7_5_m2f2df2461348c9fd = local6_2_m2f2df2461348c9fd != null
         ? local5_1_m2f2df2461348c9fd.getSkinManager().getInsecureSkin(local6_2_m2f2df2461348c9fd.profile())
         : DefaultPlayerSkin.get(arg4_m2f2df2461348c9fd);
      PlayerFaceRenderer.draw(arg0_m2f2df2461348c9fd, local7_5_m2f2df2461348c9fd, arg1_m2f2df2461348c9fd, arg2_m2f2df2461348c9fd, arg3_m2f2df2461348c9fd);
   }

   public static Component convertToAgePresentation(long arg0_mb4254bcb065b752d) {
      if (arg0_mb4254bcb065b752d < 0L) {
         return RIGHT_NOW;
      } else {
         long local2_2_mb4254bcb065b752d = arg0_mb4254bcb065b752d / 1000L;
         if (local2_2_mb4254bcb065b752d < 60L) {
            return Component.translatable("mco.time.secondsAgo", local2_2_mb4254bcb065b752d);
         } else if (local2_2_mb4254bcb065b752d < 3600L) {
            long local4_4_mb4254bcb065b752d = local2_2_mb4254bcb065b752d / 60L;
            return Component.translatable("mco.time.minutesAgo", local4_4_mb4254bcb065b752d);
         } else if (local2_2_mb4254bcb065b752d < 86400L) {
            long local4_6_mb4254bcb065b752d = local2_2_mb4254bcb065b752d / 3600L;
            return Component.translatable("mco.time.hoursAgo", local4_6_mb4254bcb065b752d);
         } else {
            long local4_8_mb4254bcb065b752d = local2_2_mb4254bcb065b752d / 86400L;
            return Component.translatable("mco.time.daysAgo", local4_8_mb4254bcb065b752d);
         }
      }
   }

   public static Component convertToAgePresentationFromInstant(Date arg0_m2dc113b3f6e2d75f) {
      return convertToAgePresentation(System.currentTimeMillis() - arg0_m2dc113b3f6e2d75f.getTime());
   }
}

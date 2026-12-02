package net.minecraft.server.network;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ClientInformation;

public record CommonListenerCookie(GameProfile gameProfile, int latency, ClientInformation clientInformation, boolean transferred) {
   public static CommonListenerCookie createInitial(GameProfile arg0_m2026e84049e4de2d, boolean arg1_m2026e84049e4de2d) {
      return new CommonListenerCookie(arg0_m2026e84049e4de2d, 0, ClientInformation.createDefault(), arg1_m2026e84049e4de2d);
   }
}

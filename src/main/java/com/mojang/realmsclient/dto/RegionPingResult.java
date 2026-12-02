package com.mojang.realmsclient.dto;

import com.google.gson.annotations.SerializedName;
import com.mojang.realmsclient.dto.ValueObject;
import java.util.Locale;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RegionPingResult extends ValueObject implements com.mojang.realmsclient.dto.ReflectionBasedSerialization {
   @SerializedName("regionName")
   private final String regionName;
   @SerializedName("ping")
   private final int ping;

   public int ping() {
      return this.ping;
   }

   public RegionPingResult(String arg0_m46d988c3d750a9ba, int arg1_m46d988c3d750a9ba) {
      this.regionName = arg0_m46d988c3d750a9ba;
      this.ping = arg1_m46d988c3d750a9ba;
   }

   @Override
   public String toString() {
      return String.format(Locale.ROOT, "%s --> %.2f ms", this.regionName, (float)this.ping);
   }
}

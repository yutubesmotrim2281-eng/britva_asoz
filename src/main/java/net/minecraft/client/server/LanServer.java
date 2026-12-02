package net.minecraft.client.server;

import net.minecraft.Util;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LanServer {
   private final String motd;
   private final String address;
   private long pingTime;

   public String getAddress() {
      return this.address;
   }

   public String getMotd() {
      return this.motd;
   }

   public LanServer(String var1, String var2) {
      this.motd = var1;
      this.address = var2;
      this.pingTime = Util.getMillis();
   }

   public void updatePingTime() {
      this.pingTime = Util.getMillis();
   }
}

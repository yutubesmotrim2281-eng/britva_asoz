package net.minecraft.client.multiplayer.resolver;

import com.google.common.net.HostAndPort;
import com.mojang.logging.LogUtils;
import java.net.IDN;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public final class ServerAddress {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final HostAndPort hostAndPort;
   private static final ServerAddress INVALID = new ServerAddress(HostAndPort.fromParts("server.invalid", 25565));

   @Override
   public int hashCode() {
      return this.hostAndPort.hashCode();
   }

   public String getHost() {
      try {
         return IDN.toASCII(this.hostAndPort.getHost());
      } catch (IllegalArgumentException local1_3_m837898a185a1ae9d) {
         return "";
      }
   }

   private ServerAddress(HostAndPort arg0_m738e32fc9a33d966) {
      this.hostAndPort = arg0_m738e32fc9a33d966;
   }

   static int parsePort(String arg0_m7ab68241e577dc21) {
      try {
         return Integer.parseInt(arg0_m7ab68241e577dc21.trim());
      } catch (Exception local1_3_m7ab68241e577dc21) {
         return 25565;
      }
   }

   @Override
   public String toString() {
      return this.hostAndPort.toString();
   }

   @Override
   public boolean equals(Object arg0_m7552362ce3b5af31) {
      if (this == arg0_m7552362ce3b5af31) {
         return true;
      } else {
         return arg0_m7552362ce3b5af31 instanceof ServerAddress ? this.hostAndPort.equals(((ServerAddress)arg0_m7552362ce3b5af31).hostAndPort) : false;
      }
   }

   public ServerAddress(String arg0_md86c3739be2337cc, int arg1_md86c3739be2337cc) {
      this(HostAndPort.fromParts(arg0_md86c3739be2337cc, arg1_md86c3739be2337cc));
   }

   public static ServerAddress parseString(String arg0_ma84b62379975d598) {
      if (arg0_ma84b62379975d598 == null) {
         return INVALID;
      }

      try {
         HostAndPort local1_2_ma84b62379975d598 = HostAndPort.fromString(arg0_ma84b62379975d598).withDefaultPort(25565);
         return local1_2_ma84b62379975d598.getHost().isEmpty() ? INVALID : new ServerAddress(local1_2_ma84b62379975d598);
      } catch (IllegalArgumentException local1_6_ma84b62379975d598) {
         LOGGER.info("Failed to parse URL {}", arg0_ma84b62379975d598, local1_6_ma84b62379975d598);
         return INVALID;
      }
   }

   public int getPort() {
      return this.hostAndPort.getPort();
   }

   public static boolean isValidAddress(String arg0_mb9dd328cc4f10fac) {
      try {
         HostAndPort local1_1_mb9dd328cc4f10fac = HostAndPort.fromString(arg0_mb9dd328cc4f10fac);
         String local2_2_mb9dd328cc4f10fac = local1_1_mb9dd328cc4f10fac.getHost();
         if (!local2_2_mb9dd328cc4f10fac.isEmpty()) {
            IDN.toASCII(local2_2_mb9dd328cc4f10fac);
            return true;
         }
      } catch (IllegalArgumentException var3) {
      }

      return false;
   }
}

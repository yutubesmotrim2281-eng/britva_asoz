package net.minecraft.client.multiplayer.resolver;

import java.net.InetSocketAddress;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface ResolvedServerAddress {
   String getHostName();

   int getPort();

   String getHostIp();

   static ResolvedServerAddress from(final InetSocketAddress var0) {
      return new ResolvedServerAddress() {
         @Override
         public int getPort() {
            return var0.getPort();
         }

         @Override
         public InetSocketAddress asInetSocketAddress() {
            return var0;
         }

         @Override
         public String getHostName() {
            return var0.getAddress().getHostName();
         }

         @Override
         public String getHostIp() {
            return var0.getAddress().getHostAddress();
         }
      };
   }

   InetSocketAddress asInetSocketAddress();
}

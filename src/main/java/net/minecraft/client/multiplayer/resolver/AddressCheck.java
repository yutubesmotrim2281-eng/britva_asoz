package net.minecraft.client.multiplayer.resolver;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Streams;
import com.mojang.blocklist.BlockListSupplier;
import java.util.Objects;
import java.util.ServiceLoader;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface AddressCheck {
   boolean isAllowed(ResolvedServerAddress var1);

   static AddressCheck createFromService() {
      final com.google.common.collect.ImmutableList<java.util.function.Predicate<java.lang.String>> var0 = Streams.stream(ServiceLoader.load(BlockListSupplier.class))
         .map(BlockListSupplier::createBlockList)
         .filter(Objects::nonNull)
         .collect(ImmutableList.toImmutableList());
      return new AddressCheck() {
         @Override
         public boolean isAllowed(ResolvedServerAddress var1) {
            String var2 = var1.getHostName();
            String var3 = var1.getHostIp();
            return var0.stream().noneMatch(var2x -> var2x.test(var2) || var2x.test(var3));
         }

         @Override
         public boolean isAllowed(ServerAddress var1) {
            String var2 = var1.getHost();
            return var0.stream().noneMatch(var1x -> var1x.test(var2));
         }
      };
   }

   boolean isAllowed(ServerAddress var1);
}

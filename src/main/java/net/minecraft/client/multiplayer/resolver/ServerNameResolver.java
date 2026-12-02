package net.minecraft.client.multiplayer.resolver;

import com.google.common.annotations.VisibleForTesting;
import java.util.Optional;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ServerNameResolver {
   public static final ServerNameResolver DEFAULT = new ServerNameResolver(
      ServerAddressResolver.SYSTEM, ServerRedirectHandler.createDnsSrvRedirectHandler(), AddressCheck.createFromService()
   );
   private final ServerAddressResolver resolver;
   private final ServerRedirectHandler redirectHandler;
   private final AddressCheck addressCheck;

   @VisibleForTesting
   ServerNameResolver(ServerAddressResolver var1, ServerRedirectHandler var2, AddressCheck var3) {
      this.resolver = var1;
      this.redirectHandler = var2;
      this.addressCheck = var3;
   }

   public Optional<ResolvedServerAddress> resolveAddress(ServerAddress var1) {
      java.util.Optional<net.minecraft.client.multiplayer.resolver.ResolvedServerAddress> var2 = this.resolver.resolve(var1);
      if ((!var2.isPresent() || this.addressCheck.isAllowed((ResolvedServerAddress)var2.get())) && this.addressCheck.isAllowed(var1)) {
         java.util.Optional<net.minecraft.client.multiplayer.resolver.ServerAddress> var3 = this.redirectHandler.lookupRedirect(var1);
         if (var3.isPresent()) {
            var2 = this.resolver.resolve((ServerAddress)var3.get()).filter(this.addressCheck::isAllowed);
         }

         return var2;
      } else {
         return Optional.empty();
      }
   }
}

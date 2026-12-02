package net.minecraft.network;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.network.protocol.Packet;

public interface PacketSendListener {
   static PacketSendListener thenRun(final Runnable var0) {
      return new PacketSendListener() {
         @Nullable
         @Override
         public Packet<?> onFailure() {
            var0.run();
            return null;
         }

         @Override
         public void onSuccess() {
            var0.run();
         }
      };
   }

   static PacketSendListener exceptionallySend(final Supplier<Packet<?>> var0) {
      return new PacketSendListener() {
         @Nullable
         @Override
         public Packet<?> onFailure() {
            return (Packet<?>)var0.get();
         }
      };
   }

   @Nullable
   default Packet<?> onFailure() {
      return null;
   }

   default void onSuccess() {
   }
}

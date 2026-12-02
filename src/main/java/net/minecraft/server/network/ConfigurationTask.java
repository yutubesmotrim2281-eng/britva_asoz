package net.minecraft.server.network;

import java.util.function.Consumer;
import net.minecraft.network.protocol.Packet;

public interface ConfigurationTask {
   ConfigurationTask.Type type();

   void start(Consumer<Packet<?>> var1);

   record Type(String id) {
      @Override
      public String toString() {
         return this.id;
      }
   }
}

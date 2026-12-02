package net.minecraft.server.dedicated;

import java.nio.file.Path;
import java.util.function.UnaryOperator;

public class DedicatedServerSettings {
   private final Path source;
   private DedicatedServerProperties properties;

   public DedicatedServerSettings(Path var1) {
      this.source = var1;
      this.properties = DedicatedServerProperties.fromFile(var1);
   }

   public DedicatedServerSettings update(UnaryOperator<DedicatedServerProperties> var1) {
      (this.properties = var1.apply(this.properties)).store(this.source);
      return this;
   }

   public void forceSave() {
      this.properties.store(this.source);
   }

   public DedicatedServerProperties getProperties() {
      return this.properties;
   }
}

package net.minecraft.server.packs;

import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import javax.annotation.Nullable;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.util.GsonHelper;
import org.slf4j.Logger;

public abstract class AbstractPackResources implements PackResources {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final PackLocationInfo location;

   @Nullable
   public static <T> T getMetadataFromStream(MetadataSectionType<T> var0, InputStream var1) {
      JsonObject var2;
      try (BufferedReader var3 = new BufferedReader(new InputStreamReader(var1, StandardCharsets.UTF_8))) {
         var2 = GsonHelper.parse(var3);
      } catch (Exception var8) {
         LOGGER.error("Couldn't load {} metadata", var0.name(), var8);
         return null;
      }

      return !var2.has(var0.name())
         ? null
         : var0.codec()
            .parse(JsonOps.INSTANCE, var2.get(var0.name()))
            .ifError(var1x -> LOGGER.error("Couldn't load {} metadata: {}", var0.name(), var1x))
            .result()
            .orElse(null);
   }

   protected AbstractPackResources(PackLocationInfo var1) {
      this.location = var1;
   }

   @Override
   public PackLocationInfo location() {
      return this.location;
   }

   @Nullable
   @Override
   public <T> T getMetadataSection(MetadataSectionType<T> var1) throws IOException {
      net.minecraft.server.packs.resources.IoSupplier<java.io.InputStream> var2 = this.getRootResource("pack.mcmeta");
      if (var2 == null) {
         return null;
      }

      try (InputStream var4 = (InputStream)var2.get()) {
         return getMetadataFromStream(var1, var4);
      }
   }
}

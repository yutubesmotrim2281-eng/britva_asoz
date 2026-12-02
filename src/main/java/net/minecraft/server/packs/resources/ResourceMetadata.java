package net.minecraft.server.packs.resources;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.util.GsonHelper;

public interface ResourceMetadata {
   ResourceMetadata EMPTY = new ResourceMetadata() {
      @Override
      public <T> Optional<T> getSection(MetadataSectionType<T> var1) {
         return Optional.empty();
      }
   };
   IoSupplier<ResourceMetadata> EMPTY_SUPPLIER = () -> EMPTY;

   default ResourceMetadata copySections(Collection<MetadataSectionType<?>> var1) {
      ResourceMetadata.Builder var2 = new ResourceMetadata.Builder();

      for (net.minecraft.server.packs.metadata.MetadataSectionType<?> var4 : var1) {
         this.copySection(var2, var4);
      }

      return var2.build();
   }

   static ResourceMetadata fromJsonStream(InputStream var0) throws IOException {
      try (BufferedReader var2 = new BufferedReader(new InputStreamReader(var0, StandardCharsets.UTF_8))) {
         final JsonObject var3 = GsonHelper.parse(var2);
         return new ResourceMetadata() {
            @Override
            public <T> Optional<T> getSection(MetadataSectionType<T> var1) {
               String var2x = var1.name();
               if (var3.has(var2x)) {
                  T var3x = var1.codec().parse(JsonOps.INSTANCE, var3.get(var2x)).getOrThrow(JsonParseException::new);
                  return Optional.of((T)var3x);
               } else {
                  return Optional.empty();
               }
            }
         };
      }
   }

   private <T> void copySection(ResourceMetadata.Builder var1, MetadataSectionType<T> var2) {
      this.<T>getSection(var2).ifPresent(var2x -> var1.put(var2, var2x));
   }

   <T> Optional<T> getSection(MetadataSectionType<T> var1);

   class Builder {
      private final ImmutableMap.Builder<MetadataSectionType<?>, Object> map = ImmutableMap.builder();

      public ResourceMetadata build() {
         final ImmutableMap var1 = this.map.build();
         return var1.isEmpty() ? ResourceMetadata.EMPTY : new ResourceMetadata() {
            @Override
            public <T> Optional<T> getSection(MetadataSectionType<T> var1x) {
               return Optional.ofNullable((T)var1.get(var1x));
            }
         };
      }

      public <T> ResourceMetadata.Builder put(MetadataSectionType<T> var1, T var2) {
         this.map.put(var1, var2);
         return this;
      }
   }
}

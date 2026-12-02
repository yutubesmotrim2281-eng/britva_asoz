package net.minecraft.server.packs.resources;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

public abstract class SimpleJsonResourceReloadListener<T> extends SimplePreparableReloadListener<Map<ResourceLocation, T>> {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final DynamicOps<JsonElement> ops;
   private final Codec<T> codec;
   private final FileToIdConverter lister;

   protected SimpleJsonResourceReloadListener(HolderLookup.Provider var1, Codec<T> var2, ResourceKey<? extends Registry<T>> var3) {
      this(var1.createSerializationContext(JsonOps.INSTANCE), var2, FileToIdConverter.registry(var3));
   }

   private SimpleJsonResourceReloadListener(DynamicOps<JsonElement> var1, Codec<T> var2, FileToIdConverter var3) {
      this.ops = var1;
      this.codec = var2;
      this.lister = var3;
   }

   public static <T> void scanDirectory(
      ResourceManager var0, ResourceKey<? extends Registry<T>> var1, DynamicOps<JsonElement> var2, Codec<T> var3, Map<ResourceLocation, T> var4
   ) {
      scanDirectory(var0, FileToIdConverter.registry(var1), var2, var3, var4);
   }

   protected SimpleJsonResourceReloadListener(Codec<T> var1, FileToIdConverter var2) {
      this(JsonOps.INSTANCE, var1, var2);
   }

   public static <T> void scanDirectory(
      ResourceManager var0, FileToIdConverter var1, DynamicOps<JsonElement> var2, Codec<T> var3, Map<ResourceLocation, T> var4
   ) {
      for (java.util.Map.Entry<net.minecraft.resources.ResourceLocation,net.minecraft.server.packs.resources.Resource> var6 : var1.listMatchingResources(var0).entrySet()) {
         ResourceLocation var7 = (ResourceLocation)var6.getKey();
         ResourceLocation var8 = var1.fileToId(var7);

         try (BufferedReader var9 = ((Resource)var6.getValue()).openAsReader()) {
            var3.parse(var2, JsonParser.parseReader(var9)).ifSuccess(var2x -> {
               if (var4.putIfAbsent(var8, var2x) != null) {
                  throw new IllegalStateException("Duplicate data file ignored with ID " + var8);
               }
            }).ifError(var2x -> LOGGER.error("Couldn't parse data file '{}' from '{}': {}", var8, var7, var2x));
         } catch (IllegalArgumentException | IOException | JsonParseException var14) {
            LOGGER.error("Couldn't parse data file '{}' from '{}'", var8, var7, var14);
         }
      }
   }

   protected Map<ResourceLocation, T> prepare(ResourceManager var1, ProfilerFiller var2) {
      HashMap var3 = new HashMap();
      scanDirectory(var1, this.lister, this.ops, this.codec, var3);
      return var3;
   }
}

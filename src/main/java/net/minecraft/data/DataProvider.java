package net.minecraft.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.JsonElement;
import com.google.gson.stream.JsonWriter;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import org.slf4j.Logger;

public interface DataProvider {
   ToIntFunction<String> FIXED_ORDER_FIELDS = Util.make(new Object2IntOpenHashMap<>(), arg0_m14f25cfaa8c15ecb -> {
      arg0_m14f25cfaa8c15ecb.put("type", 0);
      arg0_m14f25cfaa8c15ecb.put("parent", 1);
      arg0_m14f25cfaa8c15ecb.defaultReturnValue(2);
   });
   Comparator<String> KEY_COMPARATOR = Comparator.comparingInt(FIXED_ORDER_FIELDS).thenComparing(arg0_m99bf3e42e5e1b182 -> (String)arg0_m99bf3e42e5e1b182);
   Logger LOGGER = LogUtils.getLogger();

   static <T, E> CompletableFuture<?> saveAll(
      CachedOutput arg0_mc54ca7962659baa0, Codec<E> arg1_mc54ca7962659baa0, Function<T, Path> arg2_mc54ca7962659baa0, Map<T, E> arg3_mc54ca7962659baa0
   ) {
      return saveAll(
         arg0_mc54ca7962659baa0,
         arg1_m5676999aec904400 -> arg1_mc54ca7962659baa0.encodeStart(JsonOps.INSTANCE, (E)arg1_m5676999aec904400).getOrThrow(),
         arg2_mc54ca7962659baa0,
         arg3_mc54ca7962659baa0
      );
   }

   CompletableFuture<?> run(CachedOutput var1);

   static <T> CompletableFuture<?> saveAll(
      CachedOutput arg0_ma2746ae506b9e94f,
      Codec<T> arg1_ma2746ae506b9e94f,
      PackOutput.PathProvider arg2_ma2746ae506b9e94f,
      Map<ResourceLocation, T> arg3_ma2746ae506b9e94f
   ) {
      return saveAll(arg0_ma2746ae506b9e94f, arg1_ma2746ae506b9e94f, arg2_ma2746ae506b9e94f::json, arg3_ma2746ae506b9e94f);
   }

   String getName();

   static CompletableFuture<?> saveStable(CachedOutput arg0_ma810f7b3a39cac55, JsonElement arg1_ma810f7b3a39cac55, Path arg2_ma810f7b3a39cac55) {
      return CompletableFuture.runAsync(() -> {
         try {
            ByteArrayOutputStream local3_1_m226eea934290ac52 = new ByteArrayOutputStream();
            HashingOutputStream local4_2_m226eea934290ac52 = new HashingOutputStream(Hashing.sha1(), local3_1_m226eea934290ac52);

            try (JsonWriter local5_3_m226eea934290ac52 = new JsonWriter(new OutputStreamWriter(local4_2_m226eea934290ac52, StandardCharsets.UTF_8))) {
               local5_3_m226eea934290ac52.setSerializeNulls(false);
               local5_3_m226eea934290ac52.setIndent("  ");
               GsonHelper.writeValue(local5_3_m226eea934290ac52, arg1_ma810f7b3a39cac55, KEY_COMPARATOR);
            }

            arg0_ma810f7b3a39cac55.writeIfNeeded(arg2_ma810f7b3a39cac55, local3_1_m226eea934290ac52.toByteArray(), local4_2_m226eea934290ac52.hash());
         } catch (IOException local3_13_m226eea934290ac52) {
            LOGGER.error("Failed to save file to {}", arg2_ma810f7b3a39cac55, local3_13_m226eea934290ac52);
         }
      }, Util.backgroundExecutor().forName("saveStable"));
   }

   static <T> CompletableFuture<?> saveStable(
      CachedOutput arg0_mc9cd01b4eebc8a5d,
      HolderLookup.Provider arg1_mc9cd01b4eebc8a5d,
      Codec<T> arg2_mc9cd01b4eebc8a5d,
      T arg3_mc9cd01b4eebc8a5d,
      Path arg4_mc9cd01b4eebc8a5d
   ) {
      RegistryOps<JsonElement> local5_1_mc9cd01b4eebc8a5d = arg1_mc9cd01b4eebc8a5d.createSerializationContext(JsonOps.INSTANCE);
      return saveStable(arg0_mc9cd01b4eebc8a5d, local5_1_mc9cd01b4eebc8a5d, arg2_mc9cd01b4eebc8a5d, arg3_mc9cd01b4eebc8a5d, arg4_mc9cd01b4eebc8a5d);
   }

   static <T, E> CompletableFuture<?> saveAll(
      CachedOutput arg0_m1c7ca6404d848a1e,
      Function<E, JsonElement> arg1_m1c7ca6404d848a1e,
      Function<T, Path> arg2_m1c7ca6404d848a1e,
      Map<T, E> arg3_m1c7ca6404d848a1e
   ) {
      return CompletableFuture.allOf(arg3_m1c7ca6404d848a1e.entrySet().stream().map(arg3_m84b959af950846d2 -> {
         Path local4_1_m84b959af950846d2 = arg2_m1c7ca6404d848a1e.apply(arg3_m84b959af950846d2.getKey());
         JsonElement local5_2_m84b959af950846d2 = arg1_m1c7ca6404d848a1e.apply(arg3_m84b959af950846d2.getValue());
         return saveStable(arg0_m1c7ca6404d848a1e, local5_2_m84b959af950846d2, local4_1_m84b959af950846d2);
      }).toArray(CompletableFuture[]::new));
   }

   static <T> CompletableFuture<?> saveStable(
      CachedOutput arg0_m9e9df6f4ee2cd042, Codec<T> arg1_m9e9df6f4ee2cd042, T arg2_m9e9df6f4ee2cd042, Path arg3_m9e9df6f4ee2cd042
   ) {
      return saveStable(arg0_m9e9df6f4ee2cd042, JsonOps.INSTANCE, arg1_m9e9df6f4ee2cd042, arg2_m9e9df6f4ee2cd042, arg3_m9e9df6f4ee2cd042);
   }

   private static <T> CompletableFuture<?> saveStable(
      CachedOutput arg0_mc5d85b207835c604,
      DynamicOps<JsonElement> arg1_mc5d85b207835c604,
      Codec<T> arg2_mc5d85b207835c604,
      T arg3_mc5d85b207835c604,
      Path arg4_mc5d85b207835c604
   ) {
      JsonElement local5_1_mc5d85b207835c604 = arg2_mc5d85b207835c604.encodeStart(arg1_mc5d85b207835c604, arg3_mc5d85b207835c604).getOrThrow();
      return saveStable(arg0_mc5d85b207835c604, local5_1_mc5d85b207835c604, arg4_mc5d85b207835c604);
   }

   @FunctionalInterface
   interface Factory<T extends DataProvider> {
      T create(PackOutput var1);
   }
}

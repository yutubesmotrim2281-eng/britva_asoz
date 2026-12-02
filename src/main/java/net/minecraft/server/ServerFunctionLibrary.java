package net.minecraft.server;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class ServerFunctionLibrary implements PreparableReloadListener {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final ResourceKey<Registry<CommandFunction<CommandSourceStack>>> TYPE_KEY = ResourceKey.createRegistryKey(
      ResourceLocation.withDefaultNamespace("function")
   );
   private static final FileToIdConverter LISTER = new FileToIdConverter(Registries.elementsDirPath(TYPE_KEY), ".mcfunction");
   private volatile Map<ResourceLocation, CommandFunction<CommandSourceStack>> functions = ImmutableMap.of();
   private final TagLoader<CommandFunction<CommandSourceStack>> tagsLoader = new TagLoader<>(
      (arg0_m44014e1fe2a80f4d, arg1_m44014e1fe2a80f4d) -> this.getFunction(arg0_m44014e1fe2a80f4d), Registries.tagsDirPath(TYPE_KEY)
   );
   private volatile Map<ResourceLocation, List<CommandFunction<CommandSourceStack>>> tags = Map.of();
   private final int functionCompilationLevel;
   private final CommandDispatcher<CommandSourceStack> dispatcher;

   public Map<ResourceLocation, CommandFunction<CommandSourceStack>> getFunctions() {
      return this.functions;
   }

   public ServerFunctionLibrary(int arg0_m0a2d686be72d7009, CommandDispatcher<CommandSourceStack> arg1_m0a2d686be72d7009) {
      this.functionCompilationLevel = arg0_m0a2d686be72d7009;
      this.dispatcher = arg1_m0a2d686be72d7009;
   }

   @Override
   public CompletableFuture<Void> reload(
      PreparableReloadListener.PreparationBarrier arg0_m09386bae9d9df378,
      ResourceManager arg1_m09386bae9d9df378,
      Executor arg2_m09386bae9d9df378,
      Executor arg3_m09386bae9d9df378
   ) {
      CompletableFuture<Map<ResourceLocation, List<TagLoader.EntryWithSource>>> local5_1_m09386bae9d9df378 = CompletableFuture.supplyAsync(
         () -> this.tagsLoader.load(arg1_m09386bae9d9df378), arg2_m09386bae9d9df378
      );
      CompletableFuture<Map<ResourceLocation, CompletableFuture<CommandFunction<CommandSourceStack>>>> local6_2_m09386bae9d9df378 = CompletableFuture.<Map<ResourceLocation, Resource>>supplyAsync(
            () -> LISTER.listMatchingResources(arg1_m09386bae9d9df378), arg2_m09386bae9d9df378
         )
         .thenCompose(
            arg1_md7155ee87e32cca1 -> {
               Map<ResourceLocation, CompletableFuture<CommandFunction<CommandSourceStack>>> local3_1_md7155ee87e32cca1 = Maps.newHashMap();
               CommandSourceStack local4_2_md7155ee87e32cca1 = new CommandSourceStack(
                  CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null, this.functionCompilationLevel, "", CommonComponents.EMPTY, null, null
               );

               for (Entry<ResourceLocation, Resource> local6_4_md7155ee87e32cca1 : arg1_md7155ee87e32cca1.entrySet()) {
                  ResourceLocation local7_5_md7155ee87e32cca1 = local6_4_md7155ee87e32cca1.getKey();
                  ResourceLocation local8_6_md7155ee87e32cca1 = LISTER.fileToId(local7_5_md7155ee87e32cca1);
                  local3_1_md7155ee87e32cca1.put(local8_6_md7155ee87e32cca1, CompletableFuture.supplyAsync(() -> {
                     List<String> local4_1_md0ff379865c23c32 = readLines(local6_4_md7155ee87e32cca1.getValue());
                     return CommandFunction.fromLines(local8_6_md7155ee87e32cca1, this.dispatcher, local4_2_md7155ee87e32cca1, local4_1_md0ff379865c23c32);
                  }, arg2_m09386bae9d9df378));
               }

               CompletableFuture<?>[] local5_9_md7155ee87e32cca1 = local3_1_md7155ee87e32cca1.values().toArray(new CompletableFuture[0]);
               return CompletableFuture.allOf(local5_9_md7155ee87e32cca1)
                  .handle((arg1_mc0419c8b7be7f3f5, arg2_mc0419c8b7be7f3f5) -> local3_1_md7155ee87e32cca1);
            }
         );
      return local5_1_m09386bae9d9df378.thenCombine(local6_2_m09386bae9d9df378, Pair::of)
         .thenCompose(arg0_m09386bae9d9df378::wait)
         .thenAcceptAsync(
            arg0_m58df270fada2affd -> {
               Map<ResourceLocation, CompletableFuture<CommandFunction<CommandSourceStack>>> local2_1_m58df270fada2affd = (Map<ResourceLocation, CompletableFuture<CommandFunction<CommandSourceStack>>>)arg0_m58df270fada2affd.getSecond();
               Builder<ResourceLocation, CommandFunction<CommandSourceStack>> local3_2_m58df270fada2affd = ImmutableMap.builder();
               local2_1_m58df270fada2affd.forEach(
                  (arg1_m052a106a2f4cc421, arg2_m052a106a2f4cc421) -> arg2_m052a106a2f4cc421.handle((arg2_mf999c6640a0b81f0, arg3_mf999c6640a0b81f0) -> {
                     if (arg3_mf999c6640a0b81f0 != null) {
                        LOGGER.error("Failed to load function {}", arg1_m052a106a2f4cc421, arg3_mf999c6640a0b81f0);
                     } else {
                        local3_2_m58df270fada2affd.put(arg1_m052a106a2f4cc421, arg2_mf999c6640a0b81f0);
                     }

                     return null;
                  }).join()
               );
               this.functions = local3_2_m58df270fada2affd.build();
               this.tags = this.tagsLoader.build((Map<ResourceLocation, List<TagLoader.EntryWithSource>>)arg0_m58df270fada2affd.getFirst());
            },
            arg3_m09386bae9d9df378
         );
   }

   public Iterable<ResourceLocation> getAvailableTags() {
      return this.tags.keySet();
   }

   private static List<String> readLines(Resource arg0_m55b68ecce6e54f24) {
      try (BufferedReader local2_1_m55b68ecce6e54f24 = arg0_m55b68ecce6e54f24.openAsReader()) {
         return local2_1_m55b68ecce6e54f24.lines().toList();
      } catch (IOException local1_11_m55b68ecce6e54f24) {
         throw new CompletionException(local1_11_m55b68ecce6e54f24);
      }
   }

   public List<CommandFunction<CommandSourceStack>> getTag(ResourceLocation arg0_md4adf719d91d30d7) {
      return this.tags.getOrDefault(arg0_md4adf719d91d30d7, List.of());
   }

   public Optional<CommandFunction<CommandSourceStack>> getFunction(ResourceLocation arg0_m75dfd9ede8d5d86c) {
      return Optional.ofNullable(this.functions.get(arg0_m75dfd9ede8d5d86c));
   }
}

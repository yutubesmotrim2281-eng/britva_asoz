package net.minecraft.server;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Stream;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.level.WorldDataConfiguration;
import org.slf4j.Logger;

public class WorldLoader {
   private static final Logger LOGGER = LogUtils.getLogger();

   public static <D, R> CompletableFuture<R> load(
      WorldLoader.InitConfig var0, WorldLoader.WorldDataSupplier<D> var1, WorldLoader.ResultFactory<D, R> var2, Executor var3, Executor var4
   ) {
      try {
         com.mojang.datafixers.util.Pair<net.minecraft.world.level.WorldDataConfiguration,net.minecraft.server.packs.resources.CloseableResourceManager> var5 = var0.packConfig.createResourceManager();
         CloseableResourceManager var6 = (CloseableResourceManager)var5.getSecond();
         net.minecraft.core.LayeredRegistryAccess<net.minecraft.server.RegistryLayer> var7 = RegistryLayer.createRegistryAccess();
         java.util.List<net.minecraft.core.Registry.PendingTags<?>> var8 = TagLoader.loadTagsForExistingRegistries(var6, var7.getLayer(RegistryLayer.STATIC));
         RegistryAccess.Frozen var9 = var7.getAccessForLoading(RegistryLayer.WORLDGEN);
         List var10 = TagLoader.buildUpdatedLookups(var9, var8);
         RegistryAccess.Frozen var11 = RegistryDataLoader.load(var6, var10, RegistryDataLoader.WORLDGEN_REGISTRIES);
         List var12 = Stream.concat(var10.stream(), var11.listRegistries()).toList();
         RegistryAccess.Frozen var13 = RegistryDataLoader.load(var6, var12, RegistryDataLoader.DIMENSION_REGISTRIES);
         WorldDataConfiguration var14 = (WorldDataConfiguration)var5.getFirst();
         HolderLookup.Provider var15 = HolderLookup.Provider.create(var12.stream());
         net.minecraft.server.WorldLoader.DataLoadOutput<D> var16 = var1.get(new WorldLoader.DataLoadContext(var6, var14, var15, var13));
         LayeredRegistryAccess<RegistryLayer> var17 = var7.replaceFrom(RegistryLayer.WORLDGEN, var11, var16.finalDimensions);
         return ReloadableServerResources.loadResources(
               var6, var17, var8, var14.enabledFeatures(), var0.commandSelection(), var0.functionCompilationLevel(), var3, var4
            )
            .whenComplete((var1x, var2x) -> {
               if (var2x != null) {
                  var6.close();
               }
            })
            .thenApplyAsync(var4x -> {
               var4x.updateStaticRegistryTags();
               return (R)var2.create(var6, var4x, var17, var16.cookie);
            }, var4);
      } catch (Exception var18) {
         return CompletableFuture.failedFuture(var18);
      }
   }

   public record DataLoadContext(
      ResourceManager resources, WorldDataConfiguration dataConfiguration, HolderLookup.Provider datapackWorldgen, RegistryAccess.Frozen datapackDimensions
   ) {
   }

   public record DataLoadOutput<D>(D cookie, RegistryAccess.Frozen finalDimensions) {
   }

   public record InitConfig(WorldLoader.PackConfig packConfig, Commands.CommandSelection commandSelection, int functionCompilationLevel) {
   }

   public record PackConfig(PackRepository packRepository, WorldDataConfiguration initialDataConfig, boolean safeMode, boolean initMode) {
      public Pair<WorldDataConfiguration, CloseableResourceManager> createResourceManager() {
         WorldDataConfiguration local1_1_m40b72dff14901e80 = MinecraftServer.configurePackRepository(
            this.packRepository, this.initialDataConfig, this.initMode, this.safeMode
         );
         List<PackResources> local2_2_m40b72dff14901e80 = this.packRepository.openAllSelected();
         CloseableResourceManager local3_3_m40b72dff14901e80 = new MultiPackResourceManager(PackType.SERVER_DATA, local2_2_m40b72dff14901e80);
         return Pair.of(local1_1_m40b72dff14901e80, local3_3_m40b72dff14901e80);
      }
   }

   @FunctionalInterface
   public interface ResultFactory<D, R> {
      R create(CloseableResourceManager var1, ReloadableServerResources var2, LayeredRegistryAccess<RegistryLayer> var3, D var4);
   }

   @FunctionalInterface
   public interface WorldDataSupplier<D> {
      WorldLoader.DataLoadOutput<D> get(WorldLoader.DataLoadContext var1);
   }
}

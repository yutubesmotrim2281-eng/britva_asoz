package sg;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.WorldDataConfiguration;

final class MenuWorldRegistryCache {
   private static volatile sg.MenuWorldRegistryCache.Loaded loadedRegistries;

   private MenuWorldRegistryCache() {
   }

   static sg.MenuWorldRegistryCache.Loaded getIfLoaded() {
      return loadedRegistries;
   }

   static sg.MenuWorldRegistryCache.Loaded load() {
      sg.MenuWorldRegistryCache.Loaded cachedRegistries = loadedRegistries;
      if (cachedRegistries != null) {
         return cachedRegistries;
      }

      PackRepository packRepository = ServerPacksSource.createVanillaTrustedRepository();
      Pair<WorldDataConfiguration, CloseableResourceManager> configuredResources = new WorldLoader.PackConfig(
            packRepository, WorldDataConfiguration.DEFAULT, false, true
         )
         .createResourceManager();

      try (CloseableResourceManager resourceManager = configuredResources.getSecond()) {
         LayeredRegistryAccess<RegistryLayer> layeredRegistries = RegistryLayer.createRegistryAccess();
         List<Registry.PendingTags<?>> pendingStaticTags = TagLoader.loadTagsForExistingRegistries(
            resourceManager, layeredRegistries.getLayer(RegistryLayer.STATIC)
         );
         RegistryAccess.Frozen baseWorldgenAccess = layeredRegistries.getAccessForLoading(RegistryLayer.WORLDGEN);
         List<HolderLookup.RegistryLookup<?>> updatedStaticLookups = TagLoader.buildUpdatedLookups(baseWorldgenAccess, pendingStaticTags);
         RegistryAccess.Frozen worldgenRegistries = RegistryDataLoader.load(
            resourceManager, updatedStaticLookups, RegistryDataLoader.WORLDGEN_REGISTRIES
         );
         List<HolderLookup.RegistryLookup<?>> dimensionLookups = Stream.concat(
               updatedStaticLookups.stream(), worldgenRegistries.listRegistries()
            )
            .toList();
         RegistryAccess.Frozen dimensionRegistries = RegistryDataLoader.load(
            resourceManager, dimensionLookups, RegistryDataLoader.DIMENSION_REGISTRIES
         );
         RegistryAccess.Frozen combinedRegistries = layeredRegistries.replaceFrom(
               RegistryLayer.WORLDGEN, worldgenRegistries, dimensionRegistries
            )
            .compositeAccess();
         sg.MenuWorldRegistryCache.Loaded newlyLoadedRegistries = new sg.MenuWorldRegistryCache.Loaded(
            combinedRegistries, pendingStaticTags, configuredResources.getFirst().enabledFeatures()
         );
         loadedRegistries = newlyLoadedRegistries;
         return newlyLoadedRegistries;
      }
   }

   record Loaded(RegistryAccess.Frozen registries, List<Registry.PendingTags<?>> staticTags, FeatureFlagSet enabledFeatures) {
   }
}

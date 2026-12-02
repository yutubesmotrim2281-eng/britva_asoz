package net.minecraft.server.packs.resources;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import org.slf4j.Logger;

public class MultiPackResourceManager implements CloseableResourceManager {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Map<String, FallbackResourceManager> namespacedManagers;
   private final List<PackResources> packs;

   @Override
   public Stream<PackResources> listPacks() {
      return this.packs.stream();
   }

   @Override
   public Optional<Resource> getResource(ResourceLocation arg0_m11c47bab76389c71) {
      ResourceManager local2_1_m11c47bab76389c71 = this.namespacedManagers.get(arg0_m11c47bab76389c71.getNamespace());
      return local2_1_m11c47bab76389c71 != null ? local2_1_m11c47bab76389c71.getResource(arg0_m11c47bab76389c71) : Optional.empty();
   }

   @Override
   public Map<ResourceLocation, List<Resource>> listResourceStacks(String arg0_m43a1a2e5efd4a4eb, Predicate<ResourceLocation> arg1_m43a1a2e5efd4a4eb) {
      checkTrailingDirectoryPath(arg0_m43a1a2e5efd4a4eb);
      Map<ResourceLocation, List<Resource>> local3_1_m43a1a2e5efd4a4eb = new TreeMap<>();

      for (FallbackResourceManager local5_3_m43a1a2e5efd4a4eb : this.namespacedManagers.values()) {
         local3_1_m43a1a2e5efd4a4eb.putAll(local5_3_m43a1a2e5efd4a4eb.listResourceStacks(arg0_m43a1a2e5efd4a4eb, arg1_m43a1a2e5efd4a4eb));
      }

      return local3_1_m43a1a2e5efd4a4eb;
   }

   @Override
   public Set<String> getNamespaces() {
      return this.namespacedManagers.keySet();
   }

   @Override
   public List<Resource> getResourceStack(ResourceLocation arg0_m8f431a5a413ac1d4) {
      ResourceManager local2_1_m8f431a5a413ac1d4 = this.namespacedManagers.get(arg0_m8f431a5a413ac1d4.getNamespace());
      return local2_1_m8f431a5a413ac1d4 != null ? local2_1_m8f431a5a413ac1d4.getResourceStack(arg0_m8f431a5a413ac1d4) : List.of();
   }

   @Override
   public Map<ResourceLocation, Resource> listResources(String arg0_m5a0568c511407a4a, Predicate<ResourceLocation> arg1_m5a0568c511407a4a) {
      checkTrailingDirectoryPath(arg0_m5a0568c511407a4a);
      Map<ResourceLocation, Resource> local3_1_m5a0568c511407a4a = new TreeMap<>();

      for (FallbackResourceManager local5_3_m5a0568c511407a4a : this.namespacedManagers.values()) {
         local3_1_m5a0568c511407a4a.putAll(local5_3_m5a0568c511407a4a.listResources(arg0_m5a0568c511407a4a, arg1_m5a0568c511407a4a));
      }

      return local3_1_m5a0568c511407a4a;
   }

   @Override
   public void close() {
      this.packs.forEach(PackResources::close);
   }

   @Nullable
   private ResourceFilterSection getPackFilterSection(PackResources arg0_m3278147fe8b4d69b) {
      try {
         return arg0_m3278147fe8b4d69b.getMetadataSection(ResourceFilterSection.TYPE);
      } catch (IOException local2_3_m3278147fe8b4d69b) {
         LOGGER.error("Failed to get filter section from pack {}", arg0_m3278147fe8b4d69b.packId());
         return null;
      }
   }

   public MultiPackResourceManager(PackType arg0_mcb8c27f190ecf0b2, List<PackResources> arg1_mcb8c27f190ecf0b2) {
      this.packs = List.copyOf(arg1_mcb8c27f190ecf0b2);
      Map<String, FallbackResourceManager> local3_1_mcb8c27f190ecf0b2 = new HashMap<>();
      List<String> local4_2_mcb8c27f190ecf0b2 = arg1_mcb8c27f190ecf0b2.stream()
         .flatMap(arg1_mf37298f8810eeab3 -> arg1_mf37298f8810eeab3.getNamespaces(arg0_mcb8c27f190ecf0b2).stream())
         .distinct()
         .toList();

      for (PackResources local6_4_mcb8c27f190ecf0b2 : arg1_mcb8c27f190ecf0b2) {
         ResourceFilterSection local7_5_mcb8c27f190ecf0b2 = this.getPackFilterSection(local6_4_mcb8c27f190ecf0b2);
         Set<String> local8_6_mcb8c27f190ecf0b2 = local6_4_mcb8c27f190ecf0b2.getNamespaces(arg0_mcb8c27f190ecf0b2);
         Predicate<ResourceLocation> local9_9_mcb8c27f190ecf0b2 = local7_5_mcb8c27f190ecf0b2 != null
            ? arg1_mb56978d3a1a5399e -> local7_5_mcb8c27f190ecf0b2.isPathFiltered(arg1_mb56978d3a1a5399e.getPath())
            : null;

         for (String local11_11_mcb8c27f190ecf0b2 : local4_2_mcb8c27f190ecf0b2) {
            boolean local12_12_mcb8c27f190ecf0b2 = local8_6_mcb8c27f190ecf0b2.contains(local11_11_mcb8c27f190ecf0b2);
            boolean local13_15_mcb8c27f190ecf0b2 = local7_5_mcb8c27f190ecf0b2 != null
               && local7_5_mcb8c27f190ecf0b2.isNamespaceFiltered(local11_11_mcb8c27f190ecf0b2);
            if (local12_12_mcb8c27f190ecf0b2 || local13_15_mcb8c27f190ecf0b2) {
               FallbackResourceManager local14_17_mcb8c27f190ecf0b2 = local3_1_mcb8c27f190ecf0b2.get(local11_11_mcb8c27f190ecf0b2);
               if (local14_17_mcb8c27f190ecf0b2 == null) {
                  local14_17_mcb8c27f190ecf0b2 = new FallbackResourceManager(arg0_mcb8c27f190ecf0b2, local11_11_mcb8c27f190ecf0b2);
                  local3_1_mcb8c27f190ecf0b2.put(local11_11_mcb8c27f190ecf0b2, local14_17_mcb8c27f190ecf0b2);
               }

               if (local12_12_mcb8c27f190ecf0b2 && local13_15_mcb8c27f190ecf0b2) {
                  local14_17_mcb8c27f190ecf0b2.push(local6_4_mcb8c27f190ecf0b2, local9_9_mcb8c27f190ecf0b2);
               } else if (local12_12_mcb8c27f190ecf0b2) {
                  local14_17_mcb8c27f190ecf0b2.push(local6_4_mcb8c27f190ecf0b2);
               } else {
                  local14_17_mcb8c27f190ecf0b2.pushFilterOnly(local6_4_mcb8c27f190ecf0b2.packId(), local9_9_mcb8c27f190ecf0b2);
               }
            }
         }
      }

      this.namespacedManagers = local3_1_mcb8c27f190ecf0b2;
   }

   private static void checkTrailingDirectoryPath(String arg0_m2fd3426bcaa6f01c) {
      if (arg0_m2fd3426bcaa6f01c.endsWith("/")) {
         throw new IllegalArgumentException("Trailing slash in path " + arg0_m2fd3426bcaa6f01c);
      }
   }
}

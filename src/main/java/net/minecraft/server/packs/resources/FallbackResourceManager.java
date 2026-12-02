package net.minecraft.server.packs.resources;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import org.slf4j.Logger;

public class FallbackResourceManager implements ResourceManager {
   static final Logger LOGGER = LogUtils.getLogger();
   protected final List<FallbackResourceManager.PackEntry> fallbacks = Lists.newArrayList();
   private final PackType type;
   private final String namespace;

   public void pushFilterOnly(String arg0_m84c65545a1ee2cbc, Predicate<ResourceLocation> arg1_m84c65545a1ee2cbc) {
      this.pushInternal(arg0_m84c65545a1ee2cbc, null, arg1_m84c65545a1ee2cbc);
   }

   @Override
   public Stream<PackResources> listPacks() {
      return this.fallbacks.stream().map(arg0_mce012fbf299e460a -> arg0_mce012fbf299e460a.resources).filter(Objects::nonNull);
   }

   private IoSupplier<ResourceMetadata> createStackMetadataFinder(ResourceLocation arg0_mb823bab5057030df, int arg1_mb823bab5057030df) {
      return () -> {
         ResourceLocation local3_1_m13c5747e95104c73 = getMetadataLocation(arg0_mb823bab5057030df);

         for (int local4_2_m13c5747e95104c73 = this.fallbacks.size() - 1; local4_2_m13c5747e95104c73 >= arg1_mb823bab5057030df; local4_2_m13c5747e95104c73--) {
            FallbackResourceManager.PackEntry local5_3_m13c5747e95104c73 = this.fallbacks.get(local4_2_m13c5747e95104c73);
            PackResources local6_4_m13c5747e95104c73 = local5_3_m13c5747e95104c73.resources;
            if (local6_4_m13c5747e95104c73 != null) {
               IoSupplier<InputStream> local7_5_m13c5747e95104c73 = local6_4_m13c5747e95104c73.getResource(this.type, local3_1_m13c5747e95104c73);
               if (local7_5_m13c5747e95104c73 != null) {
                  return parseMetadata(local7_5_m13c5747e95104c73);
               }
            }

            if (local5_3_m13c5747e95104c73.isFiltered(local3_1_m13c5747e95104c73)) {
               break;
            }
         }

         return ResourceMetadata.EMPTY;
      };
   }

   private static void applyPackFiltersToExistingResources(
      FallbackResourceManager.PackEntry arg0_m5c7c310970483219, Map<ResourceLocation, FallbackResourceManager.EntryStack> arg1_m5c7c310970483219
   ) {
      for (FallbackResourceManager.EntryStack local3_2_m5c7c310970483219 : arg1_m5c7c310970483219.values()) {
         if (arg0_m5c7c310970483219.isFiltered(local3_2_m5c7c310970483219.fileLocation)) {
            local3_2_m5c7c310970483219.fileSources.clear();
         } else if (arg0_m5c7c310970483219.isFiltered(local3_2_m5c7c310970483219.metadataLocation())) {
            local3_2_m5c7c310970483219.metaSources.clear();
         }
      }
   }

   private static boolean isMetadata(ResourceLocation arg0_mde850efbd314f37f) {
      return arg0_mde850efbd314f37f.getPath().endsWith(".mcmeta");
   }

   private void listPackResources(
      FallbackResourceManager.PackEntry arg0_mf6ef03e1ca65f69a,
      String arg1_mf6ef03e1ca65f69a,
      Predicate<ResourceLocation> arg2_mf6ef03e1ca65f69a,
      Map<ResourceLocation, FallbackResourceManager.EntryStack> arg3_mf6ef03e1ca65f69a
   ) {
      PackResources local5_1_mf6ef03e1ca65f69a = arg0_mf6ef03e1ca65f69a.resources;
      if (local5_1_mf6ef03e1ca65f69a != null) {
         local5_1_mf6ef03e1ca65f69a.listResources(
            this.type,
            this.namespace,
            arg1_mf6ef03e1ca65f69a,
            (arg3_m5305eef2d59ef6d9, arg4_m5305eef2d59ef6d9) -> {
               if (isMetadata(arg3_m5305eef2d59ef6d9)) {
                  ResourceLocation local5_1_m5305eef2d59ef6d9 = getResourceLocationFromMetadata(arg3_m5305eef2d59ef6d9);
                  if (!arg2_mf6ef03e1ca65f69a.test(local5_1_m5305eef2d59ef6d9)) {
                     return;
                  }

                  arg3_mf6ef03e1ca65f69a.computeIfAbsent(local5_1_m5305eef2d59ef6d9, FallbackResourceManager.EntryStack::new)
                     .metaSources
                     .put(local5_1_mf6ef03e1ca65f69a, arg4_m5305eef2d59ef6d9);
               } else {
                  if (!arg2_mf6ef03e1ca65f69a.test(arg3_m5305eef2d59ef6d9)) {
                     return;
                  }

                  arg3_mf6ef03e1ca65f69a.computeIfAbsent(arg3_m5305eef2d59ef6d9, FallbackResourceManager.EntryStack::new)
                     .fileSources
                     .add(new FallbackResourceManager.ResourceWithSource(local5_1_mf6ef03e1ca65f69a, arg4_m5305eef2d59ef6d9));
               }
            }
         );
      }
   }

   private static ResourceLocation getResourceLocationFromMetadata(ResourceLocation arg0_mc3d362529aa8d204) {
      String local1_1_mc3d362529aa8d204 = arg0_mc3d362529aa8d204.getPath().substring(0, arg0_mc3d362529aa8d204.getPath().length() - ".mcmeta".length());
      return arg0_mc3d362529aa8d204.withPath(local1_1_mc3d362529aa8d204);
   }

   public void push(PackResources arg0_m9abebfade0c18aa7, Predicate<ResourceLocation> arg1_m9abebfade0c18aa7) {
      this.pushInternal(arg0_m9abebfade0c18aa7.packId(), arg0_m9abebfade0c18aa7, arg1_m9abebfade0c18aa7);
   }

   @Override
   public Optional<Resource> getResource(ResourceLocation arg0_me893e0eaa468fbdd) {
      for (int local2_1_me893e0eaa468fbdd = this.fallbacks.size() - 1; local2_1_me893e0eaa468fbdd >= 0; local2_1_me893e0eaa468fbdd--) {
         FallbackResourceManager.PackEntry local3_2_me893e0eaa468fbdd = this.fallbacks.get(local2_1_me893e0eaa468fbdd);
         PackResources local4_3_me893e0eaa468fbdd = local3_2_me893e0eaa468fbdd.resources;
         if (local4_3_me893e0eaa468fbdd != null) {
            IoSupplier<InputStream> local5_4_me893e0eaa468fbdd = local4_3_me893e0eaa468fbdd.getResource(this.type, arg0_me893e0eaa468fbdd);
            if (local5_4_me893e0eaa468fbdd != null) {
               IoSupplier<ResourceMetadata> local6_5_me893e0eaa468fbdd = this.createStackMetadataFinder(arg0_me893e0eaa468fbdd, local2_1_me893e0eaa468fbdd);
               return Optional.of(createResource(local4_3_me893e0eaa468fbdd, arg0_me893e0eaa468fbdd, local5_4_me893e0eaa468fbdd, local6_5_me893e0eaa468fbdd));
            }
         }

         if (local3_2_me893e0eaa468fbdd.isFiltered(arg0_me893e0eaa468fbdd)) {
            LOGGER.warn("Resource {} not found, but was filtered by pack {}", arg0_me893e0eaa468fbdd, local3_2_me893e0eaa468fbdd.name);
            return Optional.empty();
         }
      }

      return Optional.empty();
   }

   @Override
   public Set<String> getNamespaces() {
      return ImmutableSet.of(this.namespace);
   }

   private static Resource createResource(
      PackResources arg0_m9cd5ed0e088b727a,
      ResourceLocation arg1_m9cd5ed0e088b727a,
      IoSupplier<InputStream> arg2_m9cd5ed0e088b727a,
      IoSupplier<ResourceMetadata> arg3_m9cd5ed0e088b727a
   ) {
      return new Resource(arg0_m9cd5ed0e088b727a, wrapForDebug(arg1_m9cd5ed0e088b727a, arg0_m9cd5ed0e088b727a, arg2_m9cd5ed0e088b727a), arg3_m9cd5ed0e088b727a);
   }

   public void push(PackResources arg0_m7598df6f594ab0b6) {
      this.pushInternal(arg0_m7598df6f594ab0b6.packId(), arg0_m7598df6f594ab0b6, null);
   }

   private static IoSupplier<InputStream> wrapForDebug(
      ResourceLocation arg0_m0be5e35d6b734d9d, PackResources arg1_m0be5e35d6b734d9d, IoSupplier<InputStream> arg2_m0be5e35d6b734d9d
   ) {
      return LOGGER.isDebugEnabled()
         ? () -> new FallbackResourceManager.LeakedResourceWarningInputStream(
            arg2_m0be5e35d6b734d9d.get(), arg0_m0be5e35d6b734d9d, arg1_m0be5e35d6b734d9d.packId()
         )
         : arg2_m0be5e35d6b734d9d;
   }

   @Override
   public Map<ResourceLocation, Resource> listResources(String arg0_mea5b3bb6d9d0052f, Predicate<ResourceLocation> arg1_mea5b3bb6d9d0052f) {
      record ResourceWithSourceAndIndex(PackResources packResources, IoSupplier<InputStream> resource, int packIndex) {
      }

      Map<ResourceLocation, ResourceWithSourceAndIndex> local3_1_mea5b3bb6d9d0052f = new HashMap<>();
      Map<ResourceLocation, ResourceWithSourceAndIndex> local4_2_mea5b3bb6d9d0052f = new HashMap<>();
      int local5_3_mea5b3bb6d9d0052f = this.fallbacks.size();

      for (int local6_4_mea5b3bb6d9d0052f = 0; local6_4_mea5b3bb6d9d0052f < local5_3_mea5b3bb6d9d0052f; local6_4_mea5b3bb6d9d0052f++) {
         FallbackResourceManager.PackEntry local7_5_mea5b3bb6d9d0052f = this.fallbacks.get(local6_4_mea5b3bb6d9d0052f);
         local7_5_mea5b3bb6d9d0052f.filterAll(local3_1_mea5b3bb6d9d0052f.keySet());
         local7_5_mea5b3bb6d9d0052f.filterAll(local4_2_mea5b3bb6d9d0052f.keySet());
         PackResources local8_6_mea5b3bb6d9d0052f = local7_5_mea5b3bb6d9d0052f.resources;
         if (local8_6_mea5b3bb6d9d0052f != null) {
            int local9_7_mea5b3bb6d9d0052f = local6_4_mea5b3bb6d9d0052f;
            local8_6_mea5b3bb6d9d0052f.listResources(
               this.type,
               this.namespace,
               arg0_mea5b3bb6d9d0052f,
               (arg5_md3dcde48c7acc951, arg6_md3dcde48c7acc951) -> {
                  if (isMetadata(arg5_md3dcde48c7acc951)) {
                     if (arg1_mea5b3bb6d9d0052f.test(getResourceLocationFromMetadata(arg5_md3dcde48c7acc951))) {
                        local4_2_mea5b3bb6d9d0052f.put(
                           arg5_md3dcde48c7acc951,
                           new ResourceWithSourceAndIndex(local8_6_mea5b3bb6d9d0052f, arg6_md3dcde48c7acc951, local9_7_mea5b3bb6d9d0052f)
                        );
                     }
                  } else if (arg1_mea5b3bb6d9d0052f.test(arg5_md3dcde48c7acc951)) {
                     local3_1_mea5b3bb6d9d0052f.put(
                        arg5_md3dcde48c7acc951, new ResourceWithSourceAndIndex(local8_6_mea5b3bb6d9d0052f, arg6_md3dcde48c7acc951, local9_7_mea5b3bb6d9d0052f)
                     );
                  }
               }
            );
         }
      }

      Map<ResourceLocation, Resource> local6_10_mea5b3bb6d9d0052f = Maps.newTreeMap();
      local3_1_mea5b3bb6d9d0052f.forEach(
         (arg2_ma295578e6507f2f5, arg3_ma295578e6507f2f5) -> {
            ResourceLocation local4_1_ma295578e6507f2f5 = getMetadataLocation(arg2_ma295578e6507f2f5);
            ResourceWithSourceAndIndex local5_2_ma295578e6507f2f5 = local4_2_mea5b3bb6d9d0052f.get(local4_1_ma295578e6507f2f5);
            IoSupplier<ResourceMetadata> local6_3_ma295578e6507f2f5;
            if (local5_2_ma295578e6507f2f5 != null && local5_2_ma295578e6507f2f5.packIndex >= arg3_ma295578e6507f2f5.packIndex) {
               local6_3_ma295578e6507f2f5 = convertToMetadata(local5_2_ma295578e6507f2f5.resource);
            } else {
               local6_3_ma295578e6507f2f5 = ResourceMetadata.EMPTY_SUPPLIER;
            }

            local6_10_mea5b3bb6d9d0052f.put(
               arg2_ma295578e6507f2f5,
               createResource(arg3_ma295578e6507f2f5.packResources, arg2_ma295578e6507f2f5, arg3_ma295578e6507f2f5.resource, local6_3_ma295578e6507f2f5)
            );
         }
      );
      return local6_10_mea5b3bb6d9d0052f;
   }

   public FallbackResourceManager(PackType arg0_m0ed7279de6d9d9b6, String arg1_m0ed7279de6d9d9b6) {
      this.type = arg0_m0ed7279de6d9d9b6;
      this.namespace = arg1_m0ed7279de6d9d9b6;
   }

   private void pushInternal(
      String arg0_mea80846034bf9497, @Nullable PackResources arg1_mea80846034bf9497, @Nullable Predicate<ResourceLocation> arg2_mea80846034bf9497
   ) {
      this.fallbacks.add(new FallbackResourceManager.PackEntry(arg0_mea80846034bf9497, arg1_mea80846034bf9497, arg2_mea80846034bf9497));
   }

   private static IoSupplier<ResourceMetadata> convertToMetadata(IoSupplier<InputStream> arg0_m0086d41406f0de8d) {
      return () -> parseMetadata(arg0_m0086d41406f0de8d);
   }

   private static ResourceMetadata parseMetadata(IoSupplier<InputStream> arg0_m53e95ba1c102f122) throws IOException {
      try (InputStream local2_1_m53e95ba1c102f122 = arg0_m53e95ba1c102f122.get()) {
         return ResourceMetadata.fromJsonStream(local2_1_m53e95ba1c102f122);
      }
   }

   @Override
   public List<Resource> getResourceStack(ResourceLocation arg0_m86b3ae0473d9f7c8) {
      ResourceLocation local2_1_m86b3ae0473d9f7c8 = getMetadataLocation(arg0_m86b3ae0473d9f7c8);
      List<Resource> local3_2_m86b3ae0473d9f7c8 = new ArrayList<>();
      boolean local4_3_m86b3ae0473d9f7c8 = false;
      String local5_4_m86b3ae0473d9f7c8 = null;

      for (int local6_5_m86b3ae0473d9f7c8 = this.fallbacks.size() - 1; local6_5_m86b3ae0473d9f7c8 >= 0; local6_5_m86b3ae0473d9f7c8--) {
         FallbackResourceManager.PackEntry local7_6_m86b3ae0473d9f7c8 = this.fallbacks.get(local6_5_m86b3ae0473d9f7c8);
         PackResources local8_7_m86b3ae0473d9f7c8 = local7_6_m86b3ae0473d9f7c8.resources;
         if (local8_7_m86b3ae0473d9f7c8 != null) {
            IoSupplier<InputStream> local9_8_m86b3ae0473d9f7c8 = local8_7_m86b3ae0473d9f7c8.getResource(this.type, arg0_m86b3ae0473d9f7c8);
            if (local9_8_m86b3ae0473d9f7c8 != null) {
               IoSupplier<ResourceMetadata> local10_9_m86b3ae0473d9f7c8;
               if (local4_3_m86b3ae0473d9f7c8) {
                  local10_9_m86b3ae0473d9f7c8 = ResourceMetadata.EMPTY_SUPPLIER;
               } else {
                  local10_9_m86b3ae0473d9f7c8 = () -> {
                     IoSupplier<InputStream> local3_1_m580957f111b5126f = local8_7_m86b3ae0473d9f7c8.getResource(this.type, local2_1_m86b3ae0473d9f7c8);
                     return local3_1_m580957f111b5126f != null ? parseMetadata(local3_1_m580957f111b5126f) : ResourceMetadata.EMPTY;
                  };
               }

               local3_2_m86b3ae0473d9f7c8.add(new Resource(local8_7_m86b3ae0473d9f7c8, local9_8_m86b3ae0473d9f7c8, local10_9_m86b3ae0473d9f7c8));
            }
         }

         if (local7_6_m86b3ae0473d9f7c8.isFiltered(arg0_m86b3ae0473d9f7c8)) {
            local5_4_m86b3ae0473d9f7c8 = local7_6_m86b3ae0473d9f7c8.name;
            break;
         }

         if (local7_6_m86b3ae0473d9f7c8.isFiltered(local2_1_m86b3ae0473d9f7c8)) {
            local4_3_m86b3ae0473d9f7c8 = true;
         }
      }

      if (local3_2_m86b3ae0473d9f7c8.isEmpty() && local5_4_m86b3ae0473d9f7c8 != null) {
         LOGGER.warn("Resource {} not found, but was filtered by pack {}", arg0_m86b3ae0473d9f7c8, local5_4_m86b3ae0473d9f7c8);
      }

      return Lists.reverse(local3_2_m86b3ae0473d9f7c8);
   }

   static ResourceLocation getMetadataLocation(ResourceLocation arg0_mbed5c62e1568dfd6) {
      return arg0_mbed5c62e1568dfd6.withPath(arg0_mbed5c62e1568dfd6.getPath() + ".mcmeta");
   }

   @Override
   public Map<ResourceLocation, List<Resource>> listResourceStacks(String arg0_m0e1031acdc143dcb, Predicate<ResourceLocation> arg1_m0e1031acdc143dcb) {
      Map<ResourceLocation, FallbackResourceManager.EntryStack> local3_1_m0e1031acdc143dcb = Maps.newHashMap();

      for (FallbackResourceManager.PackEntry local5_3_m0e1031acdc143dcb : this.fallbacks) {
         applyPackFiltersToExistingResources(local5_3_m0e1031acdc143dcb, local3_1_m0e1031acdc143dcb);
         this.listPackResources(local5_3_m0e1031acdc143dcb, arg0_m0e1031acdc143dcb, arg1_m0e1031acdc143dcb, local3_1_m0e1031acdc143dcb);
      }

      TreeMap<ResourceLocation, List<Resource>> local4_6_m0e1031acdc143dcb = Maps.newTreeMap();

      for (FallbackResourceManager.EntryStack local6_8_m0e1031acdc143dcb : local3_1_m0e1031acdc143dcb.values()) {
         if (!local6_8_m0e1031acdc143dcb.fileSources.isEmpty()) {
            List<Resource> local7_9_m0e1031acdc143dcb = new ArrayList<>();

            for (FallbackResourceManager.ResourceWithSource local9_11_m0e1031acdc143dcb : local6_8_m0e1031acdc143dcb.fileSources) {
               PackResources local10_12_m0e1031acdc143dcb = local9_11_m0e1031acdc143dcb.source;
               IoSupplier<InputStream> local11_13_m0e1031acdc143dcb = local6_8_m0e1031acdc143dcb.metaSources.get(local10_12_m0e1031acdc143dcb);
               IoSupplier<ResourceMetadata> local12_16_m0e1031acdc143dcb = local11_13_m0e1031acdc143dcb != null
                  ? convertToMetadata(local11_13_m0e1031acdc143dcb)
                  : ResourceMetadata.EMPTY_SUPPLIER;
               local7_9_m0e1031acdc143dcb.add(
                  createResource(
                     local10_12_m0e1031acdc143dcb, local6_8_m0e1031acdc143dcb.fileLocation, local9_11_m0e1031acdc143dcb.resource, local12_16_m0e1031acdc143dcb
                  )
               );
            }

            local4_6_m0e1031acdc143dcb.put(local6_8_m0e1031acdc143dcb.fileLocation, local7_9_m0e1031acdc143dcb);
         }
      }

      return local4_6_m0e1031acdc143dcb;
   }

   record EntryStack(
      ResourceLocation fileLocation,
      ResourceLocation metadataLocation,
      List<FallbackResourceManager.ResourceWithSource> fileSources,
      Map<PackResources, IoSupplier<InputStream>> metaSources
   ) {
      EntryStack(ResourceLocation var1) {
         this(var1, FallbackResourceManager.getMetadataLocation(var1), new ArrayList<>(), new Object2ObjectArrayMap<>());
      }
   }

   static class LeakedResourceWarningInputStream extends FilterInputStream {
      private final Supplier<String> message;
      private boolean closed;

      @Override
      public void close() throws IOException {
         super.close();
         this.closed = true;
      }

      public LeakedResourceWarningInputStream(InputStream var1, ResourceLocation var2, String var3) {
         super(var1);
         Exception var4 = new Exception("Stacktrace");
         this.message = () -> {
            StringWriter var3x = new StringWriter();
            var4.printStackTrace(new PrintWriter(var3x));
            return "Leaked resource: '" + var2 + "' loaded from pack: '" + var3 + "'\n" + var3x;
         };
      }

      @Override
      protected void finalize() throws Throwable {
         if (!this.closed) {
            FallbackResourceManager.LOGGER.warn("{}", this.message.get());
         }

         super.finalize();
      }
   }

   record PackEntry(String name, @Nullable PackResources resources, @Nullable Predicate<ResourceLocation> filter) {
      public void filterAll(Collection<ResourceLocation> var1) {
         if (this.filter != null) {
            var1.removeIf(this.filter);
         }
      }

      public boolean isFiltered(ResourceLocation var1) {
         return this.filter != null && this.filter.test(var1);
      }
   }

   record ResourceWithSource(PackResources source, IoSupplier<InputStream> resource) {
   }
}

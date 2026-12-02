package net.minecraft.tags;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.DependencySorter;
import org.slf4j.Logger;

public class TagLoader<T> {
   private static final Logger LOGGER = LogUtils.getLogger();
   final TagLoader.ElementLookup<T> elementLookup;
   private final String directory;

   public static List<HolderLookup.RegistryLookup<?>> buildUpdatedLookups(RegistryAccess.Frozen var0, List<Registry.PendingTags<?>> var1) {
      ArrayList var2 = new ArrayList();
      var0.registries().forEach(var2x -> {
         Registry.PendingTags var3 = findTagsForRegistry(var1, var2x.key());
         var2.add(var3 != null ? var3.lookup() : var2x.value());
      });
      return var2;
   }

   private Either<List<TagLoader.EntryWithSource>, List<T>> tryBuildTag(TagEntry.Lookup<T> var1, List<TagLoader.EntryWithSource> var2) {
      LinkedHashSet var3 = new LinkedHashSet();
      ArrayList var4 = new ArrayList();

      for (TagLoader.EntryWithSource var6 : var2) {
         if (!var6.entry().build(var1, var3::add)) {
            var4.add(var6);
         }
      }

      return var4.isEmpty() ? Either.right(List.copyOf(var3)) : Either.left(var4);
   }

   public static <T> void loadTagsForRegistry(ResourceManager var0, WritableRegistry<T> var1) {
      ResourceKey<? extends Registry<T>> var2 = var1.key();
      TagLoader<Holder<T>> var3 = new TagLoader<>(TagLoader.ElementLookup.fromWritableRegistry(var1), Registries.tagsDirPath(var2));
      var3.build(var3.load(var0)).forEach((var2x, var3x) -> var1.bindTag(TagKey.create(var2, var2x), (List<Holder<T>>)var3x));
   }

   public Map<ResourceLocation, List<T>> build(Map<ResourceLocation, List<TagLoader.EntryWithSource>> var1) {
      final HashMap var2 = new HashMap();
      net.minecraft.tags.TagEntry.Lookup<T> var3 = new TagEntry.Lookup<T>() {
         @Nullable
         @Override
         public Collection<T> tag(ResourceLocation arg0_m4082e20ace2ec6c5) {
            return (Collection<T>)var2.get(arg0_m4082e20ace2ec6c5);
         }

         @Nullable
         @Override
         public T element(ResourceLocation arg0_m314d08f9f818ca08, boolean arg1_m314d08f9f818ca08) {
            return (T)TagLoader.this.elementLookup.get(arg0_m314d08f9f818ca08, arg1_m314d08f9f818ca08).orElse(null);
         }
      };
      DependencySorter<ResourceLocation, TagLoader.SortingEntry> var4 = new DependencySorter<>();
      var1.forEach((var1x, var2x) -> var4.addEntry(var1x, new TagLoader.SortingEntry((List<TagLoader.EntryWithSource>)var2x)));
      var4.orderByDependencies(
         (var3x, var4x) -> this.tryBuildTag(var3, var4x.entries)
            .ifLeft(
               var1xx -> LOGGER.error(
                  "Couldn't load tag {} as it is missing following references: {}",
                  var3x,
                  var1xx.stream().map(Objects::toString).collect(Collectors.joining(", "))
               )
            )
            .ifRight(var2xx -> var2.put(var3x, var2xx))
      );
      return var2;
   }

   @Nullable
   private static Registry.PendingTags<?> findTagsForRegistry(List<Registry.PendingTags<?>> var0, ResourceKey<? extends Registry<?>> var1) {
      for (net.minecraft.core.Registry.PendingTags<?> var3 : var0) {
         if (var3.key() == var1) {
            return var3;
         }
      }

      return null;
   }

   public Map<ResourceLocation, List<TagLoader.EntryWithSource>> load(ResourceManager var1) {
      HashMap<ResourceLocation, List<TagLoader.EntryWithSource>> var2 = new HashMap<>();
      FileToIdConverter var3 = FileToIdConverter.json(this.directory);

      for (java.util.Map.Entry<net.minecraft.resources.ResourceLocation,java.util.List<net.minecraft.server.packs.resources.Resource>> var5 : var3.listMatchingResourceStacks(var1).entrySet()) {
         ResourceLocation var6 = (ResourceLocation)var5.getKey();
         ResourceLocation var7 = var3.fileToId(var6);

         for (Resource var9 : var5.getValue()) {
            try (BufferedReader var10 = var9.openAsReader()) {
               JsonElement var11 = JsonParser.parseReader(var10);
               List<TagLoader.EntryWithSource> var12 = var2.computeIfAbsent(var7, var0 -> new ArrayList<>());
               TagFile var13 = TagFile.CODEC.parse(new Dynamic<>(JsonOps.INSTANCE, var11)).getOrThrow();
               if (var13.replace()) {
                  var12.clear();
               }

               String var14 = var9.sourcePackId();
               var13.entries().forEach(var2x -> var12.add(new TagLoader.EntryWithSource(var2x, var14)));
            } catch (Exception var17) {
               LOGGER.error("Couldn't read tag list {} from {} in data pack {}", var7, var6, var9.sourcePackId(), var17);
            }
         }
      }

      return var2;
   }

   public TagLoader(TagLoader.ElementLookup<T> var1, String var2) {
      this.elementLookup = var1;
      this.directory = var2;
   }

   public static <T> void loadTagsFromNetwork(TagNetworkSerialization.NetworkPayload var0, WritableRegistry<T> var1) {
      var0.resolve(var1).tags.forEach(var1::bindTag);
   }

   private static <T> Optional<Registry.PendingTags<T>> loadPendingTags(ResourceManager var0, Registry<T> var1) {
      ResourceKey<? extends Registry<T>> var2 = var1.key();
      TagLoader var3 = new TagLoader(TagLoader.ElementLookup.fromFrozenRegistry(var1), Registries.tagsDirPath(var2));
      TagLoader.LoadResult var4 = new TagLoader.LoadResult(var2, wrapTags(var1.key(), var3.build(var3.load(var0))));
      return var4.tags().isEmpty() ? Optional.empty() : Optional.of(var1.prepareTagReload(var4));
   }

   private static <T> Map<TagKey<T>, List<Holder<T>>> wrapTags(ResourceKey<? extends Registry<T>> var0, Map<ResourceLocation, List<Holder<T>>> var1) {
      return var1.entrySet().stream().collect(Collectors.toUnmodifiableMap(var1x -> TagKey.create(var0, (ResourceLocation)var1x.getKey()), Entry::getValue));
   }

   public static List<Registry.PendingTags<?>> loadTagsForExistingRegistries(ResourceManager var0, RegistryAccess var1) {
      return var1.registries().map(var1x -> loadPendingTags(var0, var1x.value())).flatMap(Optional::stream).collect(Collectors.toUnmodifiableList());
   }

   public interface ElementLookup<T> {
      Optional<? extends T> get(ResourceLocation var1, boolean var2);

      static <T> TagLoader.ElementLookup<? extends Holder<T>> fromFrozenRegistry(Registry<T> arg0_mab5f1c5dd1896705) {
         return (arg1_mbd0906c79c5ad563, arg2_mbd0906c79c5ad563) -> arg0_mab5f1c5dd1896705.get(arg1_mbd0906c79c5ad563);
      }

      static <T> TagLoader.ElementLookup<Holder<T>> fromWritableRegistry(WritableRegistry<T> arg0_mc2ae821d483ffdd8) {
         HolderGetter<T> local1_1_mc2ae821d483ffdd8 = arg0_mc2ae821d483ffdd8.createRegistrationLookup();
         return (arg2_mc8a5a64dc65b5b22, arg3_mc8a5a64dc65b5b22) -> (arg3_mc8a5a64dc65b5b22 ? local1_1_mc2ae821d483ffdd8 : arg0_mc2ae821d483ffdd8)
            .get(ResourceKey.create(arg0_mc2ae821d483ffdd8.key(), arg2_mc8a5a64dc65b5b22));
      }
   }

   public record EntryWithSource(TagEntry entry, String source) {
      @Override
      public String toString() {
         return this.entry + " (from " + this.source + ")";
      }
   }

   public record LoadResult<T>(ResourceKey<? extends Registry<T>> key, Map<TagKey<T>, List<Holder<T>>> tags) {
   }

   record SortingEntry(List<TagLoader.EntryWithSource> entries) implements DependencySorter.Entry<ResourceLocation> {
      @Override
      public void visitRequiredDependencies(Consumer<ResourceLocation> var1) {
         this.entries.forEach(var1x -> var1x.entry.visitRequiredDependencies(var1));
      }

      @Override
      public void visitOptionalDependencies(Consumer<ResourceLocation> var1) {
         this.entries.forEach(var1x -> var1x.entry.visitOptionalDependencies(var1));
      }
   }
}

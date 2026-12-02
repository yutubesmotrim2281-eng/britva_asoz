package net.minecraft.core;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterators;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.serialization.Lifecycle;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.RandomSource;

public class MappedRegistry<T> implements WritableRegistry<T> {
   private final ResourceKey<? extends Registry<T>> key;
   private final ObjectList<Holder.Reference<T>> byId = new ObjectArrayList<>(256);
   private final Reference2IntMap<T> toId = Util.make(new Reference2IntOpenHashMap<>(), arg0_mdb823dff5b14297b -> arg0_mdb823dff5b14297b.defaultReturnValue(-1));
   private final Map<ResourceLocation, Holder.Reference<T>> byLocation = new HashMap<>();
   private final Map<ResourceKey<T>, Holder.Reference<T>> byKey = new HashMap<>();
   private final Map<T, Holder.Reference<T>> byValue = new IdentityHashMap<>();
   private final Map<ResourceKey<T>, RegistrationInfo> registrationInfos = new IdentityHashMap<>();
   private Lifecycle registryLifecycle;
   private final Map<TagKey<T>, HolderSet.Named<T>> frozenTags = new IdentityHashMap<>();
   MappedRegistry.TagSet<T> allTags = MappedRegistry.TagSet.unbound();
   private boolean frozen;
   @Nullable
   private Map<T, Holder.Reference<T>> unregisteredIntrusiveHolders;

   public MappedRegistry(ResourceKey<? extends Registry<T>> arg0_mb9389962af515669, Lifecycle arg1_mb9389962af515669, boolean arg2_mb9389962af515669) {
      this.key = arg0_mb9389962af515669;
      this.registryLifecycle = arg1_mb9389962af515669;
      if (arg2_mb9389962af515669) {
         this.unregisteredIntrusiveHolders = new IdentityHashMap<>();
      }
   }

   HolderSet.Named<T> getOrCreateTagForRegistration(TagKey<T> arg0_m2f5bcab57d2e47bf) {
      return this.frozenTags.computeIfAbsent(arg0_m2f5bcab57d2e47bf, this::createTag);
   }

   @Override
   public Optional<Holder.Reference<T>> get(ResourceLocation arg0_ma3dbea1065f6ab30) {
      return Optional.ofNullable(this.byLocation.get(arg0_ma3dbea1065f6ab30));
   }

   @Override
   public Iterator<T> iterator() {
      return Iterators.transform(this.byId.iterator(), Holder::value);
   }

   @Override
   public Optional<Holder.Reference<T>> get(ResourceKey<T> arg0_me2af4d7bc8672003) {
      return Optional.ofNullable(this.byKey.get(arg0_me2af4d7bc8672003));
   }

   @Override
   public ResourceKey<? extends Registry<T>> key() {
      return this.key;
   }

   @Override
   public boolean containsKey(ResourceLocation arg0_me0e08040eec29438) {
      return this.byLocation.containsKey(arg0_me0e08040eec29438);
   }

   @Override
   public Registry.PendingTags<T> prepareTagReload(TagLoader.LoadResult<T> arg0_m3bc4a39a0ee12290) {
      if (!this.frozen) {
         throw new IllegalStateException("Invalid method used for tag loading");
      }

      Builder<TagKey<T>, HolderSet.Named<T>> local2_2_m3bc4a39a0ee12290 = ImmutableMap.builder();
      final Map<TagKey<T>, List<Holder<T>>> local3_3_m3bc4a39a0ee12290 = new HashMap<>();
      arg0_m3bc4a39a0ee12290.tags().forEach((arg2_mc2a241ec4ae15a15, arg3_mc2a241ec4ae15a15) -> {
         HolderSet.Named<T> local5_1_mc2a241ec4ae15a15 = this.frozenTags.get(arg2_mc2a241ec4ae15a15);
         if (local5_1_mc2a241ec4ae15a15 == null) {
            local5_1_mc2a241ec4ae15a15 = this.createTag((TagKey<T>)arg2_mc2a241ec4ae15a15);
         }

         local2_2_m3bc4a39a0ee12290.put((TagKey<T>)arg2_mc2a241ec4ae15a15, local5_1_mc2a241ec4ae15a15);
         local3_3_m3bc4a39a0ee12290.put((TagKey<T>)arg2_mc2a241ec4ae15a15, List.copyOf(arg3_mc2a241ec4ae15a15));
      });
      final ImmutableMap<TagKey<T>, HolderSet.Named<T>> local4_4_m3bc4a39a0ee12290 = local2_2_m3bc4a39a0ee12290.build();
      final HolderLookup.RegistryLookup<T> local5_5_m3bc4a39a0ee12290 = new HolderLookup.RegistryLookup.Delegate<T>() {
         @Override
         public Optional<HolderSet.Named<T>> get(TagKey<T> var1) {
            return Optional.ofNullable(local4_4_m3bc4a39a0ee12290.get(var1));
         }

         @Override
         public HolderLookup.RegistryLookup<T> parent() {
            return MappedRegistry.this;
         }

         @Override
         public Stream<HolderSet.Named<T>> listTags() {
            return local4_4_m3bc4a39a0ee12290.values().stream();
         }
      };
      return new Registry.PendingTags<T>() {
         @Override
         public ResourceKey<? extends Registry<? extends T>> key() {
            return MappedRegistry.this.key();
         }

         @Override
         public int size() {
            return local3_3_m3bc4a39a0ee12290.size();
         }

         @Override
         public void apply() {
            local4_4_m3bc4a39a0ee12290.forEach((var1, var2) -> {
               java.util.List<net.minecraft.core.Holder<T>> var3 = local3_3_m3bc4a39a0ee12290.getOrDefault(var1, List.of());
               var2.bind(var3);
            });
            MappedRegistry.this.allTags = MappedRegistry.TagSet.fromMap(local4_4_m3bc4a39a0ee12290);
            MappedRegistry.this.refreshTagsInHolders();
         }

         @Override
         public HolderLookup.RegistryLookup<T> lookup() {
            return local5_5_m3bc4a39a0ee12290;
         }
      };
   }

   @Override
   public HolderGetter<T> createRegistrationLookup() {
      this.validateWrite();
      return new HolderGetter<T>() {
         @Override
         public HolderSet.Named<T> getOrThrow(TagKey<T> var1) {
            return MappedRegistry.this.getOrCreateTagForRegistration(var1);
         }

         @Override
         public Optional<Holder.Reference<T>> get(ResourceKey<T> var1) {
            return Optional.of(this.getOrThrow(var1));
         }

         @Override
         public Holder.Reference<T> getOrThrow(ResourceKey<T> var1) {
            return MappedRegistry.this.getOrCreateHolderOrThrow(var1);
         }

         @Override
         public Optional<HolderSet.Named<T>> get(TagKey<T> var1) {
            return Optional.of(this.getOrThrow(var1));
         }
      };
   }

   @Override
   public Stream<HolderSet.Named<T>> listTags() {
      return this.getTags();
   }

   public MappedRegistry(ResourceKey<? extends Registry<T>> arg0_m8f465967f8526e3e, Lifecycle arg1_m8f465967f8526e3e) {
      this(arg0_m8f465967f8526e3e, arg1_m8f465967f8526e3e, false);
   }

   private void validateWrite() {
      if (this.frozen) {
         throw new IllegalStateException("Registry is already frozen");
      }
   }

   @Override
   public Optional<Holder.Reference<T>> getAny() {
      return this.byId.isEmpty() ? Optional.empty() : Optional.of(this.byId.getFirst());
   }

   private Holder.Reference<T> validateAndUnwrapTagElement(TagKey<T> arg0_m5450a3b2300a2218, Holder<T> arg1_m5450a3b2300a2218) {
      if (!arg1_m5450a3b2300a2218.canSerializeIn(this)) {
         throw new IllegalStateException(
            "Can't create named set " + arg0_m5450a3b2300a2218 + " containing value " + arg1_m5450a3b2300a2218 + " from outside registry " + this
         );
      } else if (arg1_m5450a3b2300a2218 instanceof Holder.Reference) {
         return (Holder.Reference<T>)arg1_m5450a3b2300a2218;
      } else {
         throw new IllegalStateException("Found direct holder " + arg1_m5450a3b2300a2218 + " value in tag " + arg0_m5450a3b2300a2218);
      }
   }

   @Override
   public Optional<Holder.Reference<T>> getRandom(RandomSource arg0_m5186553897389574) {
      return Util.getRandomSafe(this.byId, arg0_m5186553897389574);
   }

   @Override
   public Optional<ResourceKey<T>> getResourceKey(T arg0_md4752e3a3e4646a9) {
      return Optional.ofNullable(this.byValue.get(arg0_md4752e3a3e4646a9)).map(Holder.Reference::key);
   }

   @Override
   public boolean isEmpty() {
      return this.byKey.isEmpty();
   }

   @Nullable
   @Override
   public T getValue(@Nullable ResourceKey<T> arg0_m81a3b86bbfdeedb0) {
      return getValueFromNullable(this.byKey.get(arg0_m81a3b86bbfdeedb0));
   }

   @Override
   public Lifecycle registryLifecycle() {
      return this.registryLifecycle;
   }

   @Nullable
   private static <T> T getValueFromNullable(@Nullable Holder.Reference<T> arg0_m2853d3428ae688aa) {
      return arg0_m2853d3428ae688aa != null ? arg0_m2853d3428ae688aa.value() : null;
   }

   @Override
   public Set<ResourceKey<T>> registryKeySet() {
      return Collections.unmodifiableSet(this.byKey.keySet());
   }

   @Override
   public Stream<HolderSet.Named<T>> getTags() {
      return this.allTags.getTags();
   }

   @Override
   public Holder.Reference<T> createIntrusiveHolder(T arg0_me58917203005ca7f) {
      if (this.unregisteredIntrusiveHolders == null) {
         throw new IllegalStateException("This registry can't create intrusive holders");
      }

      this.validateWrite();
      return this.unregisteredIntrusiveHolders
         .computeIfAbsent(arg0_me58917203005ca7f, arg0_m7169f20a5eaacbfb -> Holder.Reference.createIntrusive(this, (T)arg0_m7169f20a5eaacbfb));
   }

   @Override
   public Optional<RegistrationInfo> registrationInfo(ResourceKey<T> arg0_me21b07b0cb34a1b4) {
      return Optional.ofNullable(this.registrationInfos.get(arg0_me21b07b0cb34a1b4));
   }

   Holder.Reference<T> getOrCreateHolderOrThrow(ResourceKey<T> arg0_m4338b7b497e012ef) {
      return this.byKey.computeIfAbsent(arg0_m4338b7b497e012ef, arg0_m8a88b49fe7bb68f6 -> {
         if (this.unregisteredIntrusiveHolders != null) {
            throw new IllegalStateException("This registry can't create new holders without value");
         }

         this.validateWrite((ResourceKey<T>)arg0_m8a88b49fe7bb68f6);
         return Holder.Reference.createStandAlone(this, (ResourceKey<T>)arg0_m8a88b49fe7bb68f6);
      });
   }

   @Override
   public int size() {
      return this.byKey.size();
   }

   void refreshTagsInHolders() {
      Map<Holder.Reference<T>, List<TagKey<T>>> local1_1_m166ead2ddc634ddc = new IdentityHashMap<>();
      this.byKey.values().forEach(arg1_mb2a5ddc5a826b71a -> local1_1_m166ead2ddc634ddc.put((Holder.Reference<T>)arg1_mb2a5ddc5a826b71a, new ArrayList<>()));
      this.allTags.forEach((arg1_m8bc1a05f6280ad29, arg2_m8bc1a05f6280ad29) -> {
         for (Holder<T> local5_2_m8bc1a05f6280ad29 : arg2_m8bc1a05f6280ad29) {
            Holder.Reference<T> local6_3_m8bc1a05f6280ad29 = this.validateAndUnwrapTagElement((TagKey<T>)arg1_m8bc1a05f6280ad29, local5_2_m8bc1a05f6280ad29);
            local1_1_m166ead2ddc634ddc.get(local6_3_m8bc1a05f6280ad29).add((TagKey<T>)arg1_m8bc1a05f6280ad29);
         }
      });
      local1_1_m166ead2ddc634ddc.forEach(Holder.Reference::bindTags);
   }

   @Nullable
   @Override
   public T byId(int arg0_m53624d2279ad4e51) {
      return arg0_m53624d2279ad4e51 >= 0 && arg0_m53624d2279ad4e51 < this.byId.size() ? this.byId.get(arg0_m53624d2279ad4e51).value() : null;
   }

   @Override
   public boolean containsKey(ResourceKey<T> arg0_mf32b0fc473ef2f31) {
      return this.byKey.containsKey(arg0_mf32b0fc473ef2f31);
   }

   @Override
   public Holder.Reference<T> register(ResourceKey<T> arg0_ma6707bb01e9780c5, T arg1_ma6707bb01e9780c5, RegistrationInfo arg2_ma6707bb01e9780c5) {
      this.validateWrite(arg0_ma6707bb01e9780c5);
      Objects.requireNonNull(arg0_ma6707bb01e9780c5);
      Objects.requireNonNull(arg1_ma6707bb01e9780c5);
      if (this.byLocation.containsKey(arg0_ma6707bb01e9780c5.location())) {
         throw (IllegalStateException)Util.pauseInIde(new IllegalStateException("Adding duplicate key '" + arg0_ma6707bb01e9780c5 + "' to registry"));
      }

      if (this.byValue.containsKey(arg1_ma6707bb01e9780c5)) {
         throw (IllegalStateException)Util.pauseInIde(new IllegalStateException("Adding duplicate value '" + arg1_ma6707bb01e9780c5 + "' to registry"));
      }

      Holder.Reference<T> local4_3_ma6707bb01e9780c5;
      if (this.unregisteredIntrusiveHolders != null) {
         local4_3_ma6707bb01e9780c5 = this.unregisteredIntrusiveHolders.remove(arg1_ma6707bb01e9780c5);
         if (local4_3_ma6707bb01e9780c5 == null) {
            throw new AssertionError("Missing intrusive holder for " + arg0_ma6707bb01e9780c5 + ":" + arg1_ma6707bb01e9780c5);
         }

         local4_3_ma6707bb01e9780c5.bindKey(arg0_ma6707bb01e9780c5);
      } else {
         local4_3_ma6707bb01e9780c5 = this.byKey
            .computeIfAbsent(arg0_ma6707bb01e9780c5, arg0_mdbb09afce94fd863 -> Holder.Reference.createStandAlone(this, (ResourceKey<T>)arg0_mdbb09afce94fd863));
      }

      this.byKey.put(arg0_ma6707bb01e9780c5, local4_3_ma6707bb01e9780c5);
      this.byLocation.put(arg0_ma6707bb01e9780c5.location(), local4_3_ma6707bb01e9780c5);
      this.byValue.put(arg1_ma6707bb01e9780c5, local4_3_ma6707bb01e9780c5);
      int local5_7_ma6707bb01e9780c5 = this.byId.size();
      this.byId.add(local4_3_ma6707bb01e9780c5);
      this.toId.put(arg1_ma6707bb01e9780c5, local5_7_ma6707bb01e9780c5);
      this.registrationInfos.put(arg0_ma6707bb01e9780c5, arg2_ma6707bb01e9780c5);
      this.registryLifecycle = this.registryLifecycle.add(arg2_ma6707bb01e9780c5.lifecycle());
      return local4_3_ma6707bb01e9780c5;
   }

   @Override
   public Optional<HolderSet.Named<T>> get(TagKey<T> arg0_m39021315941b8034) {
      return this.allTags.get(arg0_m39021315941b8034);
   }

   @Override
   public Holder<T> wrapAsHolder(T arg0_md23cddce61dde5ec) {
      Holder.Reference<T> local2_1_md23cddce61dde5ec = this.byValue.get(arg0_md23cddce61dde5ec);
      return local2_1_md23cddce61dde5ec != null ? local2_1_md23cddce61dde5ec : Holder.direct(arg0_md23cddce61dde5ec);
   }

   private HolderSet.Named<T> createTag(TagKey<T> arg0_m7ec86e42f13abd02) {
      return new HolderSet.Named<>(this, arg0_m7ec86e42f13abd02);
   }

   @Override
   public Stream<Holder.Reference<T>> listElements() {
      return this.byId.stream();
   }

   @Nullable
   @Override
   public ResourceLocation getKey(T arg0_m58ed0f5fe4adda8a) {
      Holder.Reference<T> local2_1_m58ed0f5fe4adda8a = this.byValue.get(arg0_m58ed0f5fe4adda8a);
      return local2_1_m58ed0f5fe4adda8a != null ? local2_1_m58ed0f5fe4adda8a.key().location() : null;
   }

   @Nullable
   @Override
   public T getValue(@Nullable ResourceLocation arg0_m897414510b6bf79b) {
      Holder.Reference<T> local2_1_m897414510b6bf79b = this.byLocation.get(arg0_m897414510b6bf79b);
      return getValueFromNullable(local2_1_m897414510b6bf79b);
   }

   @Override
   public int getId(@Nullable T arg0_m062a85b872e46f3b) {
      return this.toId.getInt(arg0_m062a85b872e46f3b);
   }

   @Override
   public Optional<Holder.Reference<T>> get(int arg0_ma6a186c612446e29) {
      return arg0_ma6a186c612446e29 >= 0 && arg0_ma6a186c612446e29 < this.byId.size()
         ? Optional.ofNullable(this.byId.get(arg0_ma6a186c612446e29))
         : Optional.empty();
   }

   public void bindAllTagsToEmpty() {
      this.validateWrite();
      this.frozenTags.values().forEach(arg0_mebec75efcce5d65a -> arg0_mebec75efcce5d65a.bind(List.of()));
   }

   @Override
   public void bindTag(TagKey<T> arg0_m92bb61475c32ee00, List<Holder<T>> arg1_m92bb61475c32ee00) {
      this.validateWrite();
      this.getOrCreateTagForRegistration(arg0_m92bb61475c32ee00).bind(arg1_m92bb61475c32ee00);
   }

   @Override
   public String toString() {
      return "Registry[" + this.key + " (" + this.registryLifecycle + ")]";
   }

   @Override
   public Set<Entry<ResourceKey<T>, T>> entrySet() {
      return Collections.unmodifiableSet(Maps.transformValues(this.byKey, Holder::value).entrySet());
   }

   @Override
   public Registry<T> freeze() {
      if (this.frozen) {
         return this;
      }

      this.frozen = true;
      this.byValue.forEach((arg0_m173590bf87f778b4, arg1_m173590bf87f778b4) -> arg1_m173590bf87f778b4.bindValue((T)arg0_m173590bf87f778b4));
      List<ResourceLocation> local1_2_m52e49a210a96c45c = this.byKey
         .entrySet()
         .stream()
         .filter(arg0_m48ca1f200214f155 -> !arg0_m48ca1f200214f155.getValue().isBound())
         .map(arg0_mb920e864d079c627 -> arg0_mb920e864d079c627.getKey().location())
         .sorted()
         .toList();
      if (!local1_2_m52e49a210a96c45c.isEmpty()) {
         throw new IllegalStateException("Unbound values in registry " + this.key() + ": " + local1_2_m52e49a210a96c45c);
      }

      if (this.unregisteredIntrusiveHolders != null) {
         if (!this.unregisteredIntrusiveHolders.isEmpty()) {
            throw new IllegalStateException("Some intrusive holders were not registered: " + this.unregisteredIntrusiveHolders.values());
         }

         this.unregisteredIntrusiveHolders = null;
      }

      if (this.allTags.isBound()) {
         throw new IllegalStateException("Tags already present before freezing");
      }

      List<ResourceLocation> local2_7_m52e49a210a96c45c = this.frozenTags
         .entrySet()
         .stream()
         .filter(arg0_m51d7b4dab241002f -> !arg0_m51d7b4dab241002f.getValue().isBound())
         .map(arg0_m981737e49206651e -> arg0_m981737e49206651e.getKey().location())
         .sorted()
         .toList();
      if (!local2_7_m52e49a210a96c45c.isEmpty()) {
         throw new IllegalStateException("Unbound tags in registry " + this.key() + ": " + local2_7_m52e49a210a96c45c);
      }

      this.allTags = MappedRegistry.TagSet.fromMap(this.frozenTags);
      this.refreshTagsInHolders();
      return this;
   }

   private void validateWrite(ResourceKey<T> arg0_m01f81207dd0986b4) {
      if (this.frozen) {
         throw new IllegalStateException("Registry is already frozen (trying to add key " + arg0_m01f81207dd0986b4 + ")");
      }
   }

   @Override
   public Set<ResourceLocation> keySet() {
      return Collections.unmodifiableSet(this.byLocation.keySet());
   }

   interface TagSet<T> {
      Stream<HolderSet.Named<T>> getTags();

      boolean isBound();

      Optional<HolderSet.Named<T>> get(TagKey<T> var1);

      static <T> MappedRegistry.TagSet<T> unbound() {
         return new MappedRegistry.TagSet<T>() {
            @Override
            public boolean isBound() {
               return false;
            }

            @Override
            public Stream<HolderSet.Named<T>> getTags() {
               throw new IllegalStateException("Tags not bound");
            }

            @Override
            public void forEach(BiConsumer<? super TagKey<T>, ? super HolderSet.Named<T>> var1) {
               throw new IllegalStateException("Tags not bound");
            }

            @Override
            public Optional<HolderSet.Named<T>> get(TagKey<T> var1) {
               throw new IllegalStateException("Tags not bound, trying to access " + var1);
            }
         };
      }

      void forEach(BiConsumer<? super TagKey<T>, ? super HolderSet.Named<T>> var1);

      static <T> MappedRegistry.TagSet<T> fromMap(final Map<TagKey<T>, HolderSet.Named<T>> var0) {
         return new MappedRegistry.TagSet<T>() {
            @Override
            public Optional<HolderSet.Named<T>> get(TagKey<T> var1) {
               return Optional.ofNullable((HolderSet.Named<T>)var0.get(var1));
            }

            @Override
            public void forEach(BiConsumer<? super TagKey<T>, ? super HolderSet.Named<T>> var1) {
               var0.forEach(var1);
            }

            @Override
            public boolean isBound() {
               return true;
            }

            @Override
            public Stream<HolderSet.Named<T>> getTags() {
               return var0.values().stream();
            }
         };
      }
   }
}

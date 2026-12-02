package net.minecraft.core.component;

import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import javax.annotation.Nullable;

public final class PatchedDataComponentMap implements DataComponentMap {
   private final DataComponentMap prototype;
   private Reference2ObjectMap<DataComponentType<?>, Optional<?>> patch;
   private boolean copyOnWrite;

   public PatchedDataComponentMap copy() {
      this.copyOnWrite = true;
      return new PatchedDataComponentMap(this.prototype, this.patch, true);
   }

   public DataComponentPatch asPatch() {
      if (this.patch.isEmpty()) {
         return DataComponentPatch.EMPTY;
      }

      this.copyOnWrite = true;
      return new DataComponentPatch(this.patch);
   }

   public void applyPatch(DataComponentPatch arg0_m6849d8c375556401) {
      this.ensureMapOwnership();

      for (Entry<DataComponentType<?>, Optional<?>> local3_2_m6849d8c375556401 : Reference2ObjectMaps.fastIterable(arg0_m6849d8c375556401.map)) {
         this.applyPatch(local3_2_m6849d8c375556401.getKey(), local3_2_m6849d8c375556401.getValue());
      }
   }

   public static PatchedDataComponentMap fromPatch(DataComponentMap arg0_mde6696fa4d4d0819, DataComponentPatch arg1_mde6696fa4d4d0819) {
      if (isPatchSanitized(arg0_mde6696fa4d4d0819, arg1_mde6696fa4d4d0819.map)) {
         return new PatchedDataComponentMap(arg0_mde6696fa4d4d0819, arg1_mde6696fa4d4d0819.map, true);
      }

      PatchedDataComponentMap local2_2_mde6696fa4d4d0819 = new PatchedDataComponentMap(arg0_mde6696fa4d4d0819);
      local2_2_mde6696fa4d4d0819.applyPatch(arg1_mde6696fa4d4d0819);
      return local2_2_mde6696fa4d4d0819;
   }

   public void restorePatch(DataComponentPatch arg0_m2732030b3b5ea162) {
      this.ensureMapOwnership();
      this.patch.clear();
      this.patch.putAll(arg0_m2732030b3b5ea162.map);
   }

   public DataComponentMap toImmutableMap() {
      return this.patch.isEmpty() ? this.prototype : this.copy();
   }

   @Override
   public String toString() {
      return "{" + this.stream().map(TypedDataComponent::toString).collect(Collectors.joining(", ")) + "}";
   }

   public boolean hasNonDefault(DataComponentType<?> arg0_mcd74aa7c0c929336) {
      return this.patch.containsKey(arg0_mcd74aa7c0c929336);
   }

   @Override
   public Iterator<TypedDataComponent<?>> iterator() {
      if (this.patch.isEmpty()) {
         return this.prototype.iterator();
      }

      List<TypedDataComponent<?>> local1_2_mf144ad570a0240c4 = new ArrayList<>(this.patch.size() + this.prototype.size());

      for (it.unimi.dsi.fastutil.objects.Reference2ObjectMap.Entry<DataComponentType<?>, Optional<?>> local3_4_mf144ad570a0240c4 : Reference2ObjectMaps.fastIterable(
         this.patch
      )) {
         if (local3_4_mf144ad570a0240c4.getValue().isPresent()) {
            local1_2_mf144ad570a0240c4.add(TypedDataComponent.createUnchecked(local3_4_mf144ad570a0240c4.getKey(), local3_4_mf144ad570a0240c4.getValue().get()));
         }
      }

      for (TypedDataComponent<?> local3_8_mf144ad570a0240c4 : this.prototype) {
         if (!this.patch.containsKey(local3_8_mf144ad570a0240c4.type())) {
            local1_2_mf144ad570a0240c4.add(local3_8_mf144ad570a0240c4);
         }
      }

      return local1_2_mf144ad570a0240c4.iterator();
   }

   @Nullable
   @Override
   public <T> T get(DataComponentType<? extends T> arg0_md219eb4ea893426f) {
      Optional<? extends T> local2_1_md219eb4ea893426f = (Optional<? extends T>)this.patch.get(arg0_md219eb4ea893426f);
      return (T)(local2_1_md219eb4ea893426f != null ? local2_1_md219eb4ea893426f.orElse(null) : this.prototype.get(arg0_md219eb4ea893426f));
   }

   public PatchedDataComponentMap(DataComponentMap arg0_m2c29a1c2f304d6b9) {
      this(arg0_m2c29a1c2f304d6b9, Reference2ObjectMaps.emptyMap(), true);
   }

   @Override
   public Set<DataComponentType<?>> keySet() {
      if (this.patch.isEmpty()) {
         return this.prototype.keySet();
      }

      Set<DataComponentType<?>> local1_2_m2dd06d341776cbf8 = new ReferenceArraySet<>(this.prototype.keySet());

      for (it.unimi.dsi.fastutil.objects.Reference2ObjectMap.Entry<DataComponentType<?>, Optional<?>> local3_4_m2dd06d341776cbf8 : Reference2ObjectMaps.fastIterable(
         this.patch
      )) {
         Optional<?> local4_5_m2dd06d341776cbf8 = local3_4_m2dd06d341776cbf8.getValue();
         if (local4_5_m2dd06d341776cbf8.isPresent()) {
            local1_2_m2dd06d341776cbf8.add(local3_4_m2dd06d341776cbf8.getKey());
         } else {
            local1_2_m2dd06d341776cbf8.remove(local3_4_m2dd06d341776cbf8.getKey());
         }
      }

      return local1_2_m2dd06d341776cbf8;
   }

   @Override
   public int hashCode() {
      return this.prototype.hashCode() + this.patch.hashCode() * 31;
   }

   private PatchedDataComponentMap(
      DataComponentMap arg0_m2dbf505d48212ddc, Reference2ObjectMap<DataComponentType<?>, Optional<?>> arg1_m2dbf505d48212ddc, boolean arg2_m2dbf505d48212ddc
   ) {
      this.prototype = arg0_m2dbf505d48212ddc;
      this.patch = arg1_m2dbf505d48212ddc;
      this.copyOnWrite = arg2_m2dbf505d48212ddc;
   }

   @Override
   public int size() {
      int local1_1_ma57f1d4cfa75e438 = this.prototype.size();

      for (it.unimi.dsi.fastutil.objects.Reference2ObjectMap.Entry<DataComponentType<?>, Optional<?>> local3_3_ma57f1d4cfa75e438 : Reference2ObjectMaps.fastIterable(
         this.patch
      )) {
         boolean local4_4_ma57f1d4cfa75e438 = local3_3_ma57f1d4cfa75e438.getValue().isPresent();
         boolean local5_5_ma57f1d4cfa75e438 = this.prototype.has(local3_3_ma57f1d4cfa75e438.getKey());
         if (local4_4_ma57f1d4cfa75e438 != local5_5_ma57f1d4cfa75e438) {
            local1_1_ma57f1d4cfa75e438 += local4_4_ma57f1d4cfa75e438 ? 1 : -1;
         }
      }

      return local1_1_ma57f1d4cfa75e438;
   }

   private void applyPatch(DataComponentType<?> arg0_m9a62ec6aa971d58a, Optional<?> arg1_m9a62ec6aa971d58a) {
      Object local3_1_m9a62ec6aa971d58a = this.prototype.get(arg0_m9a62ec6aa971d58a);
      if (arg1_m9a62ec6aa971d58a.isPresent()) {
         if (arg1_m9a62ec6aa971d58a.get().equals(local3_1_m9a62ec6aa971d58a)) {
            this.patch.remove(arg0_m9a62ec6aa971d58a);
         } else {
            this.patch.put(arg0_m9a62ec6aa971d58a, arg1_m9a62ec6aa971d58a);
         }
      } else if (local3_1_m9a62ec6aa971d58a != null) {
         this.patch.put(arg0_m9a62ec6aa971d58a, Optional.empty());
      } else {
         this.patch.remove(arg0_m9a62ec6aa971d58a);
      }
   }

   private static boolean isPatchSanitized(
      DataComponentMap arg0_m3b1103716a2357fd, Reference2ObjectMap<DataComponentType<?>, Optional<?>> arg1_m3b1103716a2357fd
   ) {
      for (Entry<DataComponentType<?>, Optional<?>> local3_2_m3b1103716a2357fd : Reference2ObjectMaps.fastIterable(arg1_m3b1103716a2357fd)) {
         Object local4_3_m3b1103716a2357fd = arg0_m3b1103716a2357fd.get(local3_2_m3b1103716a2357fd.getKey());
         Optional<?> local5_4_m3b1103716a2357fd = local3_2_m3b1103716a2357fd.getValue();
         if (local5_4_m3b1103716a2357fd.isPresent() && local5_4_m3b1103716a2357fd.get().equals(local4_3_m3b1103716a2357fd)) {
            return false;
         }

         if (local5_4_m3b1103716a2357fd.isEmpty() && local4_3_m3b1103716a2357fd == null) {
            return false;
         }
      }

      return true;
   }

   @Nullable
   public <T> T set(DataComponentType<? super T> arg0_m3d6f1581743867f6, @Nullable T arg1_m3d6f1581743867f6) {
      this.ensureMapOwnership();
      T local3_1_m3d6f1581743867f6 = this.prototype.get((DataComponentType<? extends T>)arg0_m3d6f1581743867f6);
      Optional<T> local4_2_m3d6f1581743867f6;
      if (Objects.equals(arg1_m3d6f1581743867f6, local3_1_m3d6f1581743867f6)) {
         local4_2_m3d6f1581743867f6 = (Optional<T>)this.patch.remove(arg0_m3d6f1581743867f6);
      } else {
         local4_2_m3d6f1581743867f6 = (Optional<T>)this.patch.put(arg0_m3d6f1581743867f6, Optional.ofNullable(arg1_m3d6f1581743867f6));
      }

      return local4_2_m3d6f1581743867f6 != null ? local4_2_m3d6f1581743867f6.orElse(local3_1_m3d6f1581743867f6) : local3_1_m3d6f1581743867f6;
   }

   public void clearPatch() {
      this.ensureMapOwnership();
      this.patch.clear();
   }

   public void setAll(DataComponentMap arg0_m7d83e0d57806b01b) {
      for (TypedDataComponent<?> local3_2_m7d83e0d57806b01b : arg0_m7d83e0d57806b01b) {
         local3_2_m7d83e0d57806b01b.applyTo(this);
      }
   }

   @Nullable
   public <T> T remove(DataComponentType<? extends T> arg0_md58993b6c3e681a7) {
      this.ensureMapOwnership();
      T local2_1_md58993b6c3e681a7 = this.prototype.get(arg0_md58993b6c3e681a7);
      Optional<? extends T> local3_2_md58993b6c3e681a7;
      if (local2_1_md58993b6c3e681a7 != null) {
         local3_2_md58993b6c3e681a7 = (Optional<? extends T>)this.patch.put(arg0_md58993b6c3e681a7, Optional.empty());
      } else {
         local3_2_md58993b6c3e681a7 = (Optional<? extends T>)this.patch.remove(arg0_md58993b6c3e681a7);
      }

      return (T)(local3_2_md58993b6c3e681a7 != null ? local3_2_md58993b6c3e681a7.orElse(null) : local2_1_md58993b6c3e681a7);
   }

   @Override
   public boolean equals(Object arg0_m1a26eacbd3df3a6a) {
      return this == arg0_m1a26eacbd3df3a6a
         ? true
         : arg0_m1a26eacbd3df3a6a instanceof PatchedDataComponentMap local2_2_m1a26eacbd3df3a6a
            && this.prototype.equals(local2_2_m1a26eacbd3df3a6a.prototype)
            && this.patch.equals(local2_2_m1a26eacbd3df3a6a.patch);
   }

   private void ensureMapOwnership() {
      if (this.copyOnWrite) {
         this.patch = new Reference2ObjectArrayMap<>(this.patch);
         this.copyOnWrite = false;
      }
   }
}

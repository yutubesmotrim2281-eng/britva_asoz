package net.minecraft.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.resources.ResourceKey;

public class LayeredRegistryAccess<T> {
   private final List<T> keys;
   private final List<RegistryAccess.Frozen> values;
   private final RegistryAccess.Frozen composite;

   private RegistryAccess.Frozen getCompositeAccessForLayers(int arg0_md5da323dd4d9a6ca, int arg1_md5da323dd4d9a6ca) {
      return new RegistryAccess.ImmutableRegistryAccess(collectRegistries(this.values.subList(arg0_md5da323dd4d9a6ca, arg1_md5da323dd4d9a6ca).stream()))
         .freeze();
   }

   public LayeredRegistryAccess(List<T> arg0_mb118b463a619e3f0) {
      this(arg0_mb118b463a619e3f0, Util.make(() -> {
         RegistryAccess.Frozen[] local1_1_m2aacac36e5c114b3 = new RegistryAccess.Frozen[arg0_mb118b463a619e3f0.size()];
         Arrays.fill(local1_1_m2aacac36e5c114b3, RegistryAccess.EMPTY);
         return Arrays.asList(local1_1_m2aacac36e5c114b3);
      }));
   }

   public RegistryAccess.Frozen getAccessForLoading(T arg0_m4a617d54ddef37c8) {
      int local2_1_m4a617d54ddef37c8 = this.getLayerIndexOrThrow(arg0_m4a617d54ddef37c8);
      return this.getCompositeAccessForLayers(0, local2_1_m4a617d54ddef37c8);
   }

   private int getLayerIndexOrThrow(T arg0_m55e4590307dd575f) {
      int local2_1_m55e4590307dd575f = this.keys.indexOf(arg0_m55e4590307dd575f);
      if (local2_1_m55e4590307dd575f == -1) {
         throw new IllegalStateException("Can't find " + arg0_m55e4590307dd575f + " inside " + this.keys);
      } else {
         return local2_1_m55e4590307dd575f;
      }
   }

   public RegistryAccess.Frozen compositeAccess() {
      return this.composite;
   }

   public LayeredRegistryAccess<T> replaceFrom(T arg0_m2cb58e7623b60a82, List<RegistryAccess.Frozen> arg1_m2cb58e7623b60a82) {
      int local3_1_m2cb58e7623b60a82 = this.getLayerIndexOrThrow(arg0_m2cb58e7623b60a82);
      if (arg1_m2cb58e7623b60a82.size() > this.values.size() - local3_1_m2cb58e7623b60a82) {
         throw new IllegalStateException("Too many values to replace");
      }

      List<RegistryAccess.Frozen> local4_3_m2cb58e7623b60a82 = new ArrayList<>();

      for (int local5_4_m2cb58e7623b60a82 = 0; local5_4_m2cb58e7623b60a82 < local3_1_m2cb58e7623b60a82; local5_4_m2cb58e7623b60a82++) {
         local4_3_m2cb58e7623b60a82.add(this.values.get(local5_4_m2cb58e7623b60a82));
      }

      local4_3_m2cb58e7623b60a82.addAll(arg1_m2cb58e7623b60a82);

      while (local4_3_m2cb58e7623b60a82.size() < this.values.size()) {
         local4_3_m2cb58e7623b60a82.add(RegistryAccess.EMPTY);
      }

      return new LayeredRegistryAccess<>(this.keys, local4_3_m2cb58e7623b60a82);
   }

   private static Map<ResourceKey<? extends Registry<?>>, Registry<?>> collectRegistries(Stream<? extends RegistryAccess> arg0_mce88f262f5c752ea) {
      Map<ResourceKey<? extends Registry<?>>, Registry<?>> local1_1_mce88f262f5c752ea = new HashMap<>();
      arg0_mce88f262f5c752ea.forEach(arg1_mf8e1a6e64f328505 -> arg1_mf8e1a6e64f328505.registries().forEach(arg1_m92f01fff1121095a -> {
         if (local1_1_mce88f262f5c752ea.put(arg1_m92f01fff1121095a.key(), arg1_m92f01fff1121095a.value()) != null) {
            throw new IllegalStateException("Duplicated registry " + arg1_m92f01fff1121095a.key());
         }
      }));
      return local1_1_mce88f262f5c752ea;
   }

   public LayeredRegistryAccess<T> replaceFrom(T arg0_mdfd6e61e881b4b20, RegistryAccess.Frozen... arg1_mdfd6e61e881b4b20) {
      return this.replaceFrom(arg0_mdfd6e61e881b4b20, Arrays.asList(arg1_mdfd6e61e881b4b20));
   }

   public RegistryAccess.Frozen getAccessFrom(T arg0_me569ea48827f39e7) {
      int local2_1_me569ea48827f39e7 = this.getLayerIndexOrThrow(arg0_me569ea48827f39e7);
      return this.getCompositeAccessForLayers(local2_1_me569ea48827f39e7, this.values.size());
   }

   private LayeredRegistryAccess(List<T> arg0_mde6f12478837509f, List<RegistryAccess.Frozen> arg1_mde6f12478837509f) {
      this.keys = List.copyOf(arg0_mde6f12478837509f);
      this.values = List.copyOf(arg1_mde6f12478837509f);
      this.composite = new RegistryAccess.ImmutableRegistryAccess(collectRegistries(arg1_mde6f12478837509f.stream())).freeze();
   }

   public RegistryAccess.Frozen getLayer(T arg0_mf0e1d0fcb021ea9d) {
      int local2_1_mf0e1d0fcb021ea9d = this.getLayerIndexOrThrow(arg0_mf0e1d0fcb021ea9d);
      return this.values.get(local2_1_mf0e1d0fcb021ea9d);
   }
}

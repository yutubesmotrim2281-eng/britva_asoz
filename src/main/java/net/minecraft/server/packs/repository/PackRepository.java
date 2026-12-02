package net.minecraft.server.packs.repository;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.server.packs.PackResources;
import net.minecraft.world.flag.FeatureFlagSet;

public class PackRepository {
   private final Set<RepositorySource> sources;
   private Map<String, Pack> available = ImmutableMap.of();
   private List<Pack> selected = ImmutableList.of();

   public FeatureFlagSet getRequestedFeatureFlags() {
      return this.getSelectedPacks().stream().map(Pack::getRequestedFeatures).reduce(FeatureFlagSet::join).orElse(FeatureFlagSet.of());
   }

   public boolean isAvailable(String var1) {
      return this.available.containsKey(var1);
   }

   public void reload() {
      java.util.List<java.lang.String> var1 = this.selected.stream().map(Pack::getId).collect(ImmutableList.toImmutableList());
      this.available = this.discoverAvailable();
      this.selected = this.rebuildSelected(var1);
   }

   public static String displayPackList(Collection<Pack> var0) {
      return var0.stream().map(var0x -> var0x.getId() + (var0x.getCompatibility().isCompatible() ? "" : " (incompatible)")).collect(Collectors.joining(", "));
   }

   public Collection<String> getSelectedIds() {
      return this.selected.stream().map(Pack::getId).collect(ImmutableSet.toImmutableSet());
   }

   public void setSelected(Collection<String> var1) {
      this.selected = this.rebuildSelected(var1);
   }

   public List<PackResources> openAllSelected() {
      return this.selected.stream().map(Pack::open).collect(ImmutableList.toImmutableList());
   }

   public boolean removePack(String var1) {
      Pack var2 = this.available.get(var1);
      if (var2 != null && this.selected.contains(var2)) {
         java.util.ArrayList<net.minecraft.server.packs.repository.Pack> var3 = Lists.newArrayList(this.selected);
         var3.remove(var2);
         this.selected = var3;
         return true;
      } else {
         return false;
      }
   }

   public Collection<Pack> getSelectedPacks() {
      return this.selected;
   }

   public boolean addPack(String var1) {
      Pack var2 = this.available.get(var1);
      if (var2 != null && !this.selected.contains(var2)) {
         java.util.ArrayList<net.minecraft.server.packs.repository.Pack> var3 = Lists.newArrayList(this.selected);
         var3.add(var2);
         this.selected = var3;
         return true;
      } else {
         return false;
      }
   }

   @Nullable
   public Pack getPack(String var1) {
      return this.available.get(var1);
   }

   public Collection<Pack> getAvailablePacks() {
      return this.available.values();
   }

   private List<Pack> rebuildSelected(Collection<String> var1) {
      java.util.List<net.minecraft.server.packs.repository.Pack> var2 = this.getAvailablePacks(var1).collect(Util.toMutableList());

      for (Pack var4 : this.available.values()) {
         if (var4.isRequired() && !var2.contains(var4)) {
            var4.getDefaultPosition().insert(var2, var4, Pack::selectionConfig, false);
         }
      }

      return ImmutableList.copyOf(var2);
   }

   private Stream<Pack> getAvailablePacks(Collection<String> var1) {
      return var1.stream().map(this.available::get).filter(Objects::nonNull);
   }

   public Collection<String> getAvailableIds() {
      return this.available.keySet();
   }

   private Map<String, Pack> discoverAvailable() {
      TreeMap var1 = Maps.newTreeMap();

      for (RepositorySource var3 : this.sources) {
         var3.loadPacks(var1x -> var1.put(var1x.getId(), var1x));
      }

      return ImmutableMap.copyOf(var1);
   }

   public boolean isAbleToClearAnyPack() {
      java.util.List<net.minecraft.server.packs.repository.Pack> var1 = this.rebuildSelected(List.of());
      return !this.selected.equals(var1);
   }

   public PackRepository(RepositorySource... var1) {
      this.sources = ImmutableSet.copyOf(var1);
   }
}

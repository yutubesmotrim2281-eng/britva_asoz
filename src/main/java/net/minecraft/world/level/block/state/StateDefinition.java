package net.minecraft.world.level.block.state;

import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSortedMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.Encoder;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.state.properties.Property;

public class StateDefinition<O, S extends StateHolder<O, S>> {
   static final Pattern NAME_PATTERN = Pattern.compile("^[a-z0-9_]+$");
   private final O owner;
   private final ImmutableSortedMap<String, Property<?>> propertiesByName;
   private final ImmutableList<S> states;

   protected StateDefinition(Function<O, S> var1, O var2, StateDefinition.Factory<O, S> var3, Map<String, Property<?>> var4) {
      this.owner = (O)var2;
      this.propertiesByName = ImmutableSortedMap.copyOf(var4);
      Supplier<S> var5 = () -> var1.apply(var2);
      MapCodec<S> var6 = MapCodec.of(Encoder.empty(), Decoder.unit(var5));

      for (java.util.Map.Entry<java.lang.String,net.minecraft.world.level.block.state.properties.Property<?>> var8 : this.propertiesByName.entrySet()) {
         var6 = appendPropertyCodec(var6, var5, (String)var8.getKey(), (Property)var8.getValue());
      }

      MapCodec<S> var13 = var6;
      LinkedHashMap<Map<Property<?>, Comparable<?>>, S> var14 = Maps.newLinkedHashMap();
      ArrayList<S> var9 = Lists.newArrayList();
      Stream<List<Pair<Property<?>, Comparable<?>>>> var10 = Stream.of(Collections.emptyList());

      for (net.minecraft.world.level.block.state.properties.Property<?> var12 : this.propertiesByName.values()) {
         var10 = var10.flatMap(var1x -> var12.getPossibleValues().stream().map(var2x -> {
            ArrayList<Pair<Property<?>, Comparable<?>>> var3x = Lists.newArrayList(var1x);
            var3x.add(Pair.of(var12, var2x));
            return var3x;
         }));
      }

      var10.forEach(var5x -> {
         Reference2ObjectArrayMap<Property<?>, Comparable<?>> var6x = new Reference2ObjectArrayMap(var5x.size());

         for (Pair<Property<?>, Comparable<?>> var8x : var5x) {
            var6x.put((Property)var8x.getFirst(), (Comparable)var8x.getSecond());
         }

         S var9x = var3.create(var2, var6x, var13);
         var14.put(var6x, var9x);
         var9.add(var9x);
      });

      for (S var16 : var9) {
         var16.populateNeighbours(var14);
      }

      this.states = ImmutableList.copyOf(var9);
   }

   public S any() {
      return this.states.get(0);
   }

   private static <S extends StateHolder<?, S>, T extends Comparable<T>> MapCodec<S> appendPropertyCodec(
      MapCodec<S> var0, Supplier<S> var1, String var2, Property<T> var3
   ) {
      return Codec.mapPair(var0, var3.valueCodec().fieldOf(var2).orElseGet(var0x -> {}, () -> var3.value((StateHolder<?, ?>)var1.get())))
         .xmap(
            var1x -> (S)((StateHolder)var1x.getFirst()).setValue(var3, ((Property.Value)var1x.getSecond()).value()), var1x -> Pair.of(var1x, var3.value(var1x))
         );
   }

   public ImmutableList<S> getPossibleStates() {
      return this.states;
   }

   public O getOwner() {
      return this.owner;
   }

   @Nullable
   public Property<?> getProperty(String var1) {
      return this.propertiesByName.get(var1);
   }

   @Override
   public String toString() {
      return MoreObjects.toStringHelper(this)
         .add("block", this.owner)
         .add("properties", this.propertiesByName.values().stream().map(Property::getName).collect(Collectors.toList()))
         .toString();
   }

   public Collection<Property<?>> getProperties() {
      return this.propertiesByName.values();
   }

   public static class Builder<O, S extends StateHolder<O, S>> {
      private final O owner;
      private final Map<String, Property<?>> properties = Maps.newHashMap();

      public Builder(O var1) {
         this.owner = (O)var1;
      }

      private <T extends Comparable<T>> void validateProperty(Property<T> var1) {
         String var2 = var1.getName();
         if (!StateDefinition.NAME_PATTERN.matcher(var2).matches()) {
            throw new IllegalArgumentException(this.owner + " has invalidly named property: " + var2);
         }

         java.util.List<T> var3 = var1.getPossibleValues();
         if (var3.size() <= 1) {
            throw new IllegalArgumentException(this.owner + " attempted use property " + var2 + " with <= 1 possible values");
         }

         for (Comparable var5 : var3) {
            String var6 = var1.getName((T)var5);
            if (!StateDefinition.NAME_PATTERN.matcher(var6).matches()) {
               throw new IllegalArgumentException(this.owner + " has property: " + var2 + " with invalidly named value: " + var6);
            }
         }

         if (this.properties.containsKey(var2)) {
            throw new IllegalArgumentException(this.owner + " has duplicate property: " + var2);
         }
      }

      public StateDefinition<O, S> create(Function<O, S> var1, StateDefinition.Factory<O, S> var2) {
         return new StateDefinition<>(var1, this.owner, var2, this.properties);
      }

      public StateDefinition.Builder<O, S> add(Property<?>... var1) {
         for (net.minecraft.world.level.block.state.properties.Property<?> var5 : var1) {
            this.validateProperty(var5);
            this.properties.put(var5.getName(), var5);
         }

         return this;
      }
   }

   public interface Factory<O, S> {
      S create(O var1, Reference2ObjectArrayMap<Property<?>, Comparable<?>> var2, MapCodec<S> var3);
   }
}

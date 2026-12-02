package net.minecraft.world.level.block.state;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.state.properties.Property;

public abstract class StateHolder<O, S> {
   public static final String NAME_TAG = "Name";
   public static final String PROPERTIES_TAG = "Properties";
   private static final Function<Entry<Property<?>, Comparable<?>>, String> PROPERTY_ENTRY_TO_STRING_FUNCTION = new Function<Entry<Property<?>, Comparable<?>>, String>() {
      public String apply(@Nullable Entry<Property<?>, Comparable<?>> var1) {
         if (var1 == null) {
            return "<NULL>";
         }

         Property var2 = (Property)var1.getKey();
         return var2.getName() + "=" + this.getName(var2, (Comparable<?>)var1.getValue());
      }

      private <T extends Comparable<T>> String getName(Property<T> var1, Comparable<?> var2) {
         return var1.getName((T)var2);
      }
   };
   protected final O owner;
   private final Reference2ObjectArrayMap<Property<?>, Comparable<?>> values;
   private Map<Property<?>, S[]> neighbours;
   protected final MapCodec<S> propertiesCodec;

   public <T extends Comparable<T>, V extends T> S setValue(Property<T> arg0_m9673429acb326b18, V arg1_m9673429acb326b18) {
      Comparable<?> local3_1_m9673429acb326b18 = this.values.get(arg0_m9673429acb326b18);
      if (local3_1_m9673429acb326b18 == null) {
         throw new IllegalArgumentException("Cannot set property " + arg0_m9673429acb326b18 + " as it does not exist in " + this.owner);
      } else {
         return this.setValueInternal(arg0_m9673429acb326b18, arg1_m9673429acb326b18, local3_1_m9673429acb326b18);
      }
   }

   public <T extends Comparable<T>> S cycle(Property<T> arg0_m44d0fd7cfa90c94f) {
      return this.setValue(arg0_m44d0fd7cfa90c94f, findNextInCollection(arg0_m44d0fd7cfa90c94f.getPossibleValues(), this.getValue(arg0_m44d0fd7cfa90c94f)));
   }

   protected StateHolder(
      O arg0_m72642e76d31037ab, Reference2ObjectArrayMap<Property<?>, Comparable<?>> arg1_m72642e76d31037ab, MapCodec<S> arg2_m72642e76d31037ab
   ) {
      this.owner = arg0_m72642e76d31037ab;
      this.values = arg1_m72642e76d31037ab;
      this.propertiesCodec = arg2_m72642e76d31037ab;
   }

   public <T extends Comparable<T>> Optional<T> getOptionalValue(Property<T> arg0_m81de25994a8b6b03) {
      return Optional.ofNullable(this.getNullableValue(arg0_m81de25994a8b6b03));
   }

   public <T extends Comparable<T>> boolean hasProperty(Property<T> arg0_mdb8c77d87a5f493f) {
      return this.values.containsKey(arg0_mdb8c77d87a5f493f);
   }

   private <T extends Comparable<T>, V extends T> S setValueInternal(
      Property<T> arg0_m3d3745029afc5f28, V arg1_m3d3745029afc5f28, Comparable<?> arg2_m3d3745029afc5f28
   ) {
      if (arg2_m3d3745029afc5f28.equals(arg1_m3d3745029afc5f28)) {
         return (S)this;
      } else {
         int local4_2_m3d3745029afc5f28 = arg0_m3d3745029afc5f28.getInternalIndex((T)arg1_m3d3745029afc5f28);
         if (local4_2_m3d3745029afc5f28 < 0) {
            throw new IllegalArgumentException(
               "Cannot set property " + arg0_m3d3745029afc5f28 + " to " + arg1_m3d3745029afc5f28 + " on " + this.owner + ", it is not an allowed value"
            );
         } else {
            return (S)this.neighbours.get(arg0_m3d3745029afc5f28)[local4_2_m3d3745029afc5f28];
         }
      }
   }

   public Map<Property<?>, Comparable<?>> getValues() {
      return this.values;
   }

   @Override
   public String toString() {
      StringBuilder local1_1_m45b3db4690658614 = new StringBuilder();
      local1_1_m45b3db4690658614.append(this.owner);
      if (!this.getValues().isEmpty()) {
         local1_1_m45b3db4690658614.append('[');
         local1_1_m45b3db4690658614.append(this.getValues().entrySet().stream().map(PROPERTY_ENTRY_TO_STRING_FUNCTION).collect(Collectors.joining(",")));
         local1_1_m45b3db4690658614.append(']');
      }

      return local1_1_m45b3db4690658614.toString();
   }

   public void populateNeighbours(Map<Map<Property<?>, Comparable<?>>, S> arg0_m556d0c440e79ccc2) {
      if (this.neighbours != null) {
         throw new IllegalStateException();
      }

      Map<Property<?>, S[]> local2_2_m556d0c440e79ccc2 = new Reference2ObjectArrayMap<>(this.values.size());

      for (Entry<Property<?>, Comparable<?>> local4_4_m556d0c440e79ccc2 : this.values.entrySet()) {
         Property<?> local5_5_m556d0c440e79ccc2 = local4_4_m556d0c440e79ccc2.getKey();
         local2_2_m556d0c440e79ccc2.put(
            local5_5_m556d0c440e79ccc2,
            (S[])local5_5_m556d0c440e79ccc2.getPossibleValues()
               .stream()
               .map(arg2_me6cfcb98a3ae6059 -> arg0_m556d0c440e79ccc2.get(this.makeNeighbourValues(local5_5_m556d0c440e79ccc2, arg2_me6cfcb98a3ae6059)))
               .toArray()
         );
      }

      this.neighbours = local2_2_m556d0c440e79ccc2;
   }

   public <T extends Comparable<T>> T getValue(Property<T> arg0_m5eeb52dfe591754c) {
      Comparable<?> local2_1_m5eeb52dfe591754c = this.values.get(arg0_m5eeb52dfe591754c);
      if (local2_1_m5eeb52dfe591754c == null) {
         throw new IllegalArgumentException("Cannot get property " + arg0_m5eeb52dfe591754c + " as it does not exist in " + this.owner);
      } else {
         return arg0_m5eeb52dfe591754c.getValueClass().cast(local2_1_m5eeb52dfe591754c);
      }
   }

   protected static <O, S extends StateHolder<O, S>> Codec<S> codec(Codec<O> arg0_m3f264caf855362ac, Function<O, S> arg1_m3f264caf855362ac) {
      return arg0_m3f264caf855362ac.dispatch(
         "Name",
         arg0_mee58fd933f0b5e5a -> arg0_mee58fd933f0b5e5a.owner,
         arg1_mf4bb4298f1b9f10d -> {
            S local2_1_mf4bb4298f1b9f10d = arg1_m3f264caf855362ac.apply((O)arg1_mf4bb4298f1b9f10d);
            return local2_1_mf4bb4298f1b9f10d.getValues().isEmpty()
               ? MapCodec.unit(local2_1_mf4bb4298f1b9f10d)
               : local2_1_mf4bb4298f1b9f10d.propertiesCodec
                  .codec()
                  .lenientOptionalFieldOf("Properties")
                  .xmap(arg1_m66a79c895b78d176 -> arg1_m66a79c895b78d176.orElse(local2_1_mf4bb4298f1b9f10d), Optional::of);
         }
      );
   }

   public <T extends Comparable<T>, V extends T> S trySetValue(Property<T> arg0_mba72f5c715193a2e, V arg1_mba72f5c715193a2e) {
      Comparable<?> local3_1_mba72f5c715193a2e = this.values.get(arg0_mba72f5c715193a2e);
      return (S)(local3_1_mba72f5c715193a2e == null ? this : this.setValueInternal(arg0_mba72f5c715193a2e, arg1_mba72f5c715193a2e, local3_1_mba72f5c715193a2e));
   }

   protected static <T> T findNextInCollection(List<T> arg0_m1ed650303fa8a9be, T arg1_m1ed650303fa8a9be) {
      int local2_1_m1ed650303fa8a9be = arg0_m1ed650303fa8a9be.indexOf(arg1_m1ed650303fa8a9be) + 1;
      return local2_1_m1ed650303fa8a9be == arg0_m1ed650303fa8a9be.size()
         ? arg0_m1ed650303fa8a9be.getFirst()
         : arg0_m1ed650303fa8a9be.get(local2_1_m1ed650303fa8a9be);
   }

   public Collection<Property<?>> getProperties() {
      return Collections.unmodifiableCollection(this.values.keySet());
   }

   public <T extends Comparable<T>> T getValueOrElse(Property<T> arg0_mc5e6423058f3f70c, T arg1_mc5e6423058f3f70c) {
      return Objects.requireNonNullElse(this.getNullableValue(arg0_mc5e6423058f3f70c), arg1_mc5e6423058f3f70c);
   }

   private Map<Property<?>, Comparable<?>> makeNeighbourValues(Property<?> arg0_mc9ff5360055d042e, Comparable<?> arg1_mc9ff5360055d042e) {
      Map<Property<?>, Comparable<?>> local3_1_mc9ff5360055d042e = new Reference2ObjectArrayMap<>(this.values);
      local3_1_mc9ff5360055d042e.put(arg0_mc9ff5360055d042e, arg1_mc9ff5360055d042e);
      return local3_1_mc9ff5360055d042e;
   }

   @Nullable
   public <T extends Comparable<T>> T getNullableValue(Property<T> arg0_mc8474a64f01969b7) {
      Comparable<?> local2_1_mc8474a64f01969b7 = this.values.get(arg0_mc8474a64f01969b7);
      return local2_1_mc8474a64f01969b7 == null ? null : arg0_mc8474a64f01969b7.getValueClass().cast(local2_1_mc8474a64f01969b7);
   }
}

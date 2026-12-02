package net.minecraft.world.level.block.state.properties;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.util.StringRepresentable;

public final class EnumProperty<T extends Enum<T> & StringRepresentable> extends Property<T> {
   private final List<T> values;
   private final Map<String, T> names;
   private final int[] ordinalToIndex;

   public String getName(T arg0_m70917e4ea099374a) {
      return arg0_m70917e4ea099374a.getSerializedName();
   }

   @Override
   public Optional<T> getValue(String arg0_md43004697d55c857) {
      return Optional.ofNullable(this.names.get(arg0_md43004697d55c857));
   }

   @Override
   public List<T> getPossibleValues() {
      return this.values;
   }

   public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(
      String arg0_m2034702c5b554150, Class<T> arg1_m2034702c5b554150, Predicate<T> arg2_m2034702c5b554150
   ) {
      return create(
         arg0_m2034702c5b554150,
         arg1_m2034702c5b554150,
         Arrays.<T>stream(arg1_m2034702c5b554150.getEnumConstants()).filter(arg2_m2034702c5b554150).collect(Collectors.toList())
      );
   }

   @SafeVarargs
   public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(
      String arg0_m8ddb1e329e109950, Class<T> arg1_m8ddb1e329e109950, T... arg2_m8ddb1e329e109950
   ) {
      return create(arg0_m8ddb1e329e109950, arg1_m8ddb1e329e109950, List.of(arg2_m8ddb1e329e109950));
   }

   private EnumProperty(String arg0_m14e6540891819968, Class<T> arg1_m14e6540891819968, List<T> arg2_m14e6540891819968) {
      super(arg0_m14e6540891819968, arg1_m14e6540891819968);
      if (arg2_m14e6540891819968.isEmpty()) {
         throw new IllegalArgumentException("Trying to make empty EnumProperty '" + arg0_m14e6540891819968 + "'");
      }

      this.values = List.copyOf(arg2_m14e6540891819968);
      T[] local4_2_m14e6540891819968 = arg1_m14e6540891819968.getEnumConstants();
      this.ordinalToIndex = new int[local4_2_m14e6540891819968.length];

      for (T local8_4_m14e6540891819968 : local4_2_m14e6540891819968) {
         this.ordinalToIndex[local8_4_m14e6540891819968.ordinal()] = arg2_m14e6540891819968.indexOf(local8_4_m14e6540891819968);
      }

      Builder<String, T> local5_7_m14e6540891819968 = ImmutableMap.builder();

      for (T local7_9_m14e6540891819968 : arg2_m14e6540891819968) {
         String local8_10_m14e6540891819968 = local7_9_m14e6540891819968.getSerializedName();
         local5_7_m14e6540891819968.put(local8_10_m14e6540891819968, local7_9_m14e6540891819968);
      }

      this.names = local5_7_m14e6540891819968.buildOrThrow();
   }

   public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(
      String arg0_m9e5f2b67f42ed854, Class<T> arg1_m9e5f2b67f42ed854, List<T> arg2_m9e5f2b67f42ed854
   ) {
      return new EnumProperty<>(arg0_m9e5f2b67f42ed854, arg1_m9e5f2b67f42ed854, arg2_m9e5f2b67f42ed854);
   }

   @Override
   public int generateHashCode() {
      int local1_1_mafa767715c930f7e = super.generateHashCode();
      return 31 * local1_1_mafa767715c930f7e + this.values.hashCode();
   }

   public int getInternalIndex(T arg0_m708d264b8796f7ec) {
      return this.ordinalToIndex[arg0_m708d264b8796f7ec.ordinal()];
   }

   public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(String arg0_m308f94f4667ca3c9, Class<T> arg1_m308f94f4667ca3c9) {
      return create(arg0_m308f94f4667ca3c9, arg1_m308f94f4667ca3c9, arg0_mcf03c70220825abe -> true);
   }

   @Override
   public boolean equals(Object arg0_mef064f3382eb07e3) {
      if (this == arg0_mef064f3382eb07e3) {
         return true;
      } else {
         return arg0_mef064f3382eb07e3 instanceof EnumProperty<?> local2_2_mef064f3382eb07e3 && super.equals(arg0_mef064f3382eb07e3)
            ? this.values.equals(local2_2_mef064f3382eb07e3.values)
            : false;
      }
   }
}

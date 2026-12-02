package net.minecraft.world.level.block.state.properties;

import it.unimi.dsi.fastutil.ints.IntImmutableList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public final class IntegerProperty extends Property<Integer> {
   private final IntImmutableList values;
   private final int min;
   private final int max;

   public String getName(Integer arg0_m09a32453f0b9ad5e) {
      return arg0_m09a32453f0b9ad5e.toString();
   }

   public static IntegerProperty create(String arg0_me93c67c7bb7f3a52, int arg1_me93c67c7bb7f3a52, int arg2_me93c67c7bb7f3a52) {
      return new IntegerProperty(arg0_me93c67c7bb7f3a52, arg1_me93c67c7bb7f3a52, arg2_me93c67c7bb7f3a52);
   }

   @Override
   public int generateHashCode() {
      return 31 * super.generateHashCode() + this.values.hashCode();
   }

   @Override
   public List<Integer> getPossibleValues() {
      return this.values;
   }

   @Override
   public boolean equals(Object arg0_m84e27f91530fb847) {
      if (this == arg0_m84e27f91530fb847) {
         return true;
      } else {
         return arg0_m84e27f91530fb847 instanceof IntegerProperty local2_2_m84e27f91530fb847 && super.equals(arg0_m84e27f91530fb847)
            ? this.values.equals(local2_2_m84e27f91530fb847.values)
            : false;
      }
   }

   private IntegerProperty(String arg0_ma50846c6d2de6d24, int arg1_ma50846c6d2de6d24, int arg2_ma50846c6d2de6d24) {
      super(arg0_ma50846c6d2de6d24, Integer.class);
      if (arg1_ma50846c6d2de6d24 < 0) {
         throw new IllegalArgumentException("Min value of " + arg0_ma50846c6d2de6d24 + " must be 0 or greater");
      }

      if (arg2_ma50846c6d2de6d24 <= arg1_ma50846c6d2de6d24) {
         throw new IllegalArgumentException("Max value of " + arg0_ma50846c6d2de6d24 + " must be greater than min (" + arg1_ma50846c6d2de6d24 + ")");
      }

      this.min = arg1_ma50846c6d2de6d24;
      this.max = arg2_ma50846c6d2de6d24;
      this.values = IntImmutableList.toList(IntStream.range(arg1_ma50846c6d2de6d24, arg2_ma50846c6d2de6d24 + 1));
   }

   public int getInternalIndex(Integer arg0_m5dd089bed7d5191b) {
      return arg0_m5dd089bed7d5191b <= this.max ? arg0_m5dd089bed7d5191b - this.min : -1;
   }

   @Override
   public Optional<Integer> getValue(String arg0_m3e46a46317dd1d16) {
      try {
         int local2_1_m3e46a46317dd1d16 = Integer.parseInt(arg0_m3e46a46317dd1d16);
         return local2_1_m3e46a46317dd1d16 >= this.min && local2_1_m3e46a46317dd1d16 <= this.max ? Optional.of(local2_1_m3e46a46317dd1d16) : Optional.empty();
      } catch (NumberFormatException local2_5_m3e46a46317dd1d16) {
         return Optional.empty();
      }
   }
}

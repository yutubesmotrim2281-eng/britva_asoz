package net.minecraft.world.ticks;

import it.unimi.dsi.fastutil.Hash.Strategy;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.ChunkPos;

public record SavedTick<T>(T type, BlockPos pos, int delay, TickPriority priority) {
   private static final String TAG_ID = "i";
   private static final String TAG_X = "x";
   private static final String TAG_Y = "y";
   private static final String TAG_Z = "z";
   private static final String TAG_DELAY = "t";
   private static final String TAG_PRIORITY = "p";
   public static final Strategy<SavedTick<?>> UNIQUE_TICK_HASH = new Strategy<SavedTick<?>>() {
      public boolean equals(@Nullable SavedTick<?> var1, @Nullable SavedTick<?> var2) {
         if (var1 == var2) {
            return true;
         } else {
            return var1 != null && var2 != null ? var1.type() == var2.type() && var1.pos().equals(var2.pos()) : false;
         }
      }

      public int hashCode(SavedTick<?> var1) {
         return 31 * var1.pos().hashCode() + var1.type().hashCode();
      }
   };

   public static <T> SavedTick<T> probe(T arg0_m30704c69cbbf8016, BlockPos arg1_m30704c69cbbf8016) {
      return new SavedTick<>(arg0_m30704c69cbbf8016, arg1_m30704c69cbbf8016, 0, TickPriority.NORMAL);
   }

   public CompoundTag save(Function<T, String> arg0_m1e98a441a5bb483d) {
      return saveTick(arg0_m1e98a441a5bb483d.apply(this.type), this.pos, this.delay, this.priority);
   }

   public static <T> List<SavedTick<T>> loadTickList(
      ListTag arg0_mcb86405018734716, Function<String, Optional<T>> arg1_mcb86405018734716, ChunkPos arg2_mcb86405018734716
   ) {
      List<SavedTick<T>> local3_1_mcb86405018734716 = new ArrayList<>(arg0_mcb86405018734716.size());
      long local4_2_mcb86405018734716 = arg2_mcb86405018734716.toLong();

      for (int local6_3_mcb86405018734716 = 0; local6_3_mcb86405018734716 < arg0_mcb86405018734716.size(); local6_3_mcb86405018734716++) {
         CompoundTag local7_4_mcb86405018734716 = arg0_mcb86405018734716.getCompound(local6_3_mcb86405018734716);
         loadTick(local7_4_mcb86405018734716, arg1_mcb86405018734716).ifPresent(arg2_mf8e30037d81cc91f -> {
            if (ChunkPos.asLong(arg2_mf8e30037d81cc91f.pos()) == local4_2_mcb86405018734716) {
               local3_1_mcb86405018734716.add((SavedTick<T>)arg2_mf8e30037d81cc91f);
            }
         });
      }

      return local3_1_mcb86405018734716;
   }

   public ScheduledTick<T> unpack(long arg0_me18d80703921e516, long arg1_me18d80703921e516) {
      return new ScheduledTick<>(this.type, this.pos, arg0_me18d80703921e516 + this.delay, this.priority, arg1_me18d80703921e516);
   }

   public static <T> Optional<SavedTick<T>> loadTick(CompoundTag arg0_m2827467bc8a243df, Function<String, Optional<T>> arg1_m2827467bc8a243df) {
      return arg1_m2827467bc8a243df.apply(arg0_m2827467bc8a243df.getString("i"))
         .map(
            arg1_m08872fa356ac56ec -> {
               BlockPos local2_1_m08872fa356ac56ec = new BlockPos(
                  arg0_m2827467bc8a243df.getInt("x"), arg0_m2827467bc8a243df.getInt("y"), arg0_m2827467bc8a243df.getInt("z")
               );
               return new SavedTick<>(
                  (T)arg1_m08872fa356ac56ec,
                  local2_1_m08872fa356ac56ec,
                  arg0_m2827467bc8a243df.getInt("t"),
                  TickPriority.byValue(arg0_m2827467bc8a243df.getInt("p"))
               );
            }
         );
   }

   private static CompoundTag saveTick(
      String arg0_mc0996bd06ae24231, BlockPos arg1_mc0996bd06ae24231, int arg2_mc0996bd06ae24231, TickPriority arg3_mc0996bd06ae24231
   ) {
      CompoundTag local4_1_mc0996bd06ae24231 = new CompoundTag();
      local4_1_mc0996bd06ae24231.putString("i", arg0_mc0996bd06ae24231);
      local4_1_mc0996bd06ae24231.putInt("x", arg1_mc0996bd06ae24231.getX());
      local4_1_mc0996bd06ae24231.putInt("y", arg1_mc0996bd06ae24231.getY());
      local4_1_mc0996bd06ae24231.putInt("z", arg1_mc0996bd06ae24231.getZ());
      local4_1_mc0996bd06ae24231.putInt("t", arg2_mc0996bd06ae24231);
      local4_1_mc0996bd06ae24231.putInt("p", arg3_mc0996bd06ae24231.getValue());
      return local4_1_mc0996bd06ae24231;
   }
}

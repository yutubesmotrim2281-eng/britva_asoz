package net.minecraft.world.ticks;

import it.unimi.dsi.fastutil.Hash.Strategy;
import java.util.Comparator;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;

public record ScheduledTick<T>(T type, BlockPos pos, long triggerTick, TickPriority priority, long subTickOrder) {
   public static final Comparator<ScheduledTick<?>> DRAIN_ORDER = (arg0_mc695a1abff9cce9d, arg1_mc695a1abff9cce9d) -> {
      int local2_1_mc695a1abff9cce9d = Long.compare(arg0_mc695a1abff9cce9d.triggerTick, arg1_mc695a1abff9cce9d.triggerTick);
      if (local2_1_mc695a1abff9cce9d != 0) {
         return local2_1_mc695a1abff9cce9d;
      }

      local2_1_mc695a1abff9cce9d = arg0_mc695a1abff9cce9d.priority.compareTo(arg1_mc695a1abff9cce9d.priority);
      return local2_1_mc695a1abff9cce9d != 0
         ? local2_1_mc695a1abff9cce9d
         : Long.compare(arg0_mc695a1abff9cce9d.subTickOrder, arg1_mc695a1abff9cce9d.subTickOrder);
   };
   public static final Comparator<ScheduledTick<?>> INTRA_TICK_DRAIN_ORDER = (arg0_mb59028cdf499b87e, arg1_mb59028cdf499b87e) -> {
      int local2_1_mb59028cdf499b87e = arg0_mb59028cdf499b87e.priority.compareTo(arg1_mb59028cdf499b87e.priority);
      return local2_1_mb59028cdf499b87e != 0
         ? local2_1_mb59028cdf499b87e
         : Long.compare(arg0_mb59028cdf499b87e.subTickOrder, arg1_mb59028cdf499b87e.subTickOrder);
   };
   public static final Strategy<ScheduledTick<?>> UNIQUE_TICK_HASH = new Strategy<ScheduledTick<?>>() {
      public boolean equals(@Nullable ScheduledTick<?> var1, @Nullable ScheduledTick<?> var2) {
         if (var1 == var2) {
            return true;
         } else {
            return var1 != null && var2 != null ? var1.type() == var2.type() && var1.pos().equals(var2.pos()) : false;
         }
      }

      public int hashCode(ScheduledTick<?> var1) {
         return 31 * var1.pos().hashCode() + var1.type().hashCode();
      }
   };

   public SavedTick<T> toSavedTick(long arg0_mab2a5e8cf3a8462a) {
      return new SavedTick<>(this.type, this.pos, (int)(this.triggerTick - arg0_mab2a5e8cf3a8462a), this.priority);
   }

   public ScheduledTick(T arg0_meec0a34082e944f2, BlockPos arg1_meec0a34082e944f2, long arg2_meec0a34082e944f2, long arg3_meec0a34082e944f2) {
      this(arg0_meec0a34082e944f2, arg1_meec0a34082e944f2, arg2_meec0a34082e944f2, TickPriority.NORMAL, arg3_meec0a34082e944f2);
   }

   public ScheduledTick {
      pos = pos.immutable();
   }

   public static <T> ScheduledTick<T> probe(T arg0_me1419acf1946e9d6, BlockPos arg1_me1419acf1946e9d6) {
      return new ScheduledTick<>(arg0_me1419acf1946e9d6, arg1_me1419acf1946e9d6, 0L, TickPriority.NORMAL, 0L);
   }
}

package net.minecraft.stats;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.world.entity.player.Player;

public class StatsCounter {
   protected final Object2IntMap<Stat<?>> stats = Object2IntMaps.synchronize(new Object2IntOpenHashMap<>());

   public <T> int getValue(StatType<T> arg0_mc1959137fc439139, T arg1_mc1959137fc439139) {
      return arg0_mc1959137fc439139.contains(arg1_mc1959137fc439139) ? this.getValue(arg0_mc1959137fc439139.get(arg1_mc1959137fc439139)) : 0;
   }

   public void setValue(Player arg0_m38efec9d14b20252, Stat<?> arg1_m38efec9d14b20252, int arg2_m38efec9d14b20252) {
      this.stats.put(arg1_m38efec9d14b20252, arg2_m38efec9d14b20252);
   }

   public void increment(Player arg0_m5c52cce22a0c6b0e, Stat<?> arg1_m5c52cce22a0c6b0e, int arg2_m5c52cce22a0c6b0e) {
      int local4_1_m5c52cce22a0c6b0e = (int)Math.min((long)this.getValue(arg1_m5c52cce22a0c6b0e) + arg2_m5c52cce22a0c6b0e, 2147483647L);
      this.setValue(arg0_m5c52cce22a0c6b0e, arg1_m5c52cce22a0c6b0e, local4_1_m5c52cce22a0c6b0e);
   }

   public StatsCounter() {
      this.stats.defaultReturnValue(0);
   }

   public int getValue(Stat<?> arg0_md7c818b24578a29c) {
      return this.stats.getInt(arg0_md7c818b24578a29c);
   }
}

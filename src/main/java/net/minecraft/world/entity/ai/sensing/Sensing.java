package net.minecraft.world.entity.ai.sensing;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

public class Sensing {
   private final Mob mob;
   private final IntSet seen = new IntOpenHashSet();
   private final IntSet unseen = new IntOpenHashSet();

   public Sensing(Mob arg0_mcd50ad14f0433c71) {
      this.mob = arg0_mcd50ad14f0433c71;
   }

   public boolean hasLineOfSight(Entity arg0_m973130d1a15d9988) {
      int local2_1_m973130d1a15d9988 = arg0_m973130d1a15d9988.getId();
      if (this.seen.contains(local2_1_m973130d1a15d9988)) {
         return true;
      }

      if (this.unseen.contains(local2_1_m973130d1a15d9988)) {
         return false;
      }

      ProfilerFiller local3_4_m973130d1a15d9988 = Profiler.get();
      local3_4_m973130d1a15d9988.push("hasLineOfSight");
      boolean local4_5_m973130d1a15d9988 = this.mob.hasLineOfSight(arg0_m973130d1a15d9988);
      local3_4_m973130d1a15d9988.pop();
      if (local4_5_m973130d1a15d9988) {
         this.seen.add(local2_1_m973130d1a15d9988);
      } else {
         this.unseen.add(local2_1_m973130d1a15d9988);
      }

      return local4_5_m973130d1a15d9988;
   }

   public void tick() {
      this.seen.clear();
      this.unseen.clear();
   }
}

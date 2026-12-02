package net.minecraft.world;

import net.minecraft.util.TimeUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class TickRateManager {
   public static final float MIN_TICKRATE = 1.0F;
   protected float tickrate = 20.0F;
   protected long nanosecondsPerTick = TimeUtil.NANOSECONDS_PER_SECOND / 20L;
   protected int frozenTicksToRun = 0;
   protected boolean runGameElements = true;
   protected boolean isFrozen = false;

   public boolean isFrozen() {
      return this.isFrozen;
   }

   public boolean isEntityFrozen(Entity arg0_m6ebbee2b29dba34b) {
      return !this.runsNormally() && !(arg0_m6ebbee2b29dba34b instanceof Player) && arg0_m6ebbee2b29dba34b.countPlayerPassengers() <= 0;
   }

   public void setTickRate(float arg0_mf6e9d52b3b193578) {
      this.tickrate = Math.max(arg0_mf6e9d52b3b193578, 1.0F);
      this.nanosecondsPerTick = (long)((double)TimeUtil.NANOSECONDS_PER_SECOND / this.tickrate);
   }

   public boolean isSteppingForward() {
      return this.frozenTicksToRun > 0;
   }

   public void setFrozenTicksToRun(int arg0_md94e4bb04ab18965) {
      this.frozenTicksToRun = arg0_md94e4bb04ab18965;
   }

   public void tick() {
      this.runGameElements = !this.isFrozen || this.frozenTicksToRun > 0;
      if (this.frozenTicksToRun > 0) {
         this.frozenTicksToRun--;
      }
   }

   public void setFrozen(boolean arg0_m52eecfbd42de6bcd) {
      this.isFrozen = arg0_m52eecfbd42de6bcd;
   }

   public boolean runsNormally() {
      return this.runGameElements;
   }

   public int frozenTicksToRun() {
      return this.frozenTicksToRun;
   }

   public float tickrate() {
      return this.tickrate;
   }

   public float millisecondsPerTick() {
      return (float)this.nanosecondsPerTick / (float)TimeUtil.NANOSECONDS_PER_MILLISECOND;
   }

   public long nanosecondsPerTick() {
      return this.nanosecondsPerTick;
   }
}

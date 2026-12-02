package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public abstract class Goal {
   private final EnumSet<Goal.Flag> flags = EnumSet.noneOf(Goal.Flag.class);

   public abstract boolean canUse();

   public boolean requiresUpdateEveryTick() {
      return false;
   }

   protected int adjustedTickDelay(int arg0_mbd22c83a1bdead38) {
      return this.requiresUpdateEveryTick() ? arg0_mbd22c83a1bdead38 : reducedTickDelay(arg0_mbd22c83a1bdead38);
   }

   protected static ServerLevel getServerLevel(Entity arg0_m9a0c60b9be7e5c08) {
      return (ServerLevel)arg0_m9a0c60b9be7e5c08.level();
   }

   public void setFlags(EnumSet<Goal.Flag> arg0_m451c5ab76a63dc50) {
      this.flags.clear();
      this.flags.addAll(arg0_m451c5ab76a63dc50);
   }

   public void start() {
   }

   protected static int reducedTickDelay(int arg0_m2babb2cc959e5d86) {
      return Mth.positiveCeilDiv(arg0_m2babb2cc959e5d86, 2);
   }

   public void stop() {
   }

   @Override
   public String toString() {
      return this.getClass().getSimpleName();
   }

   public boolean isInterruptable() {
      return true;
   }

   public void tick() {
   }

   public EnumSet<Goal.Flag> getFlags() {
      return this.flags;
   }

   public boolean canContinueToUse() {
      return this.canUse();
   }

   protected static ServerLevel getServerLevel(Level arg0_mcc3cf62dce946562) {
      return (ServerLevel)arg0_mcc3cf62dce946562;
   }

   public enum Flag {
      MOVE,
      LOOK,
      JUMP,
      TARGET;
   }
}

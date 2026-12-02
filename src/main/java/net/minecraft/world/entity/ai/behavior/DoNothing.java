package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

public class DoNothing implements BehaviorControl<LivingEntity> {
   private final int minDuration;
   private final int maxDuration;
   private Behavior.Status status = Behavior.Status.STOPPED;
   private long endTimestamp;

   @Override
   public String debugString() {
      return this.getClass().getSimpleName();
   }

   public DoNothing(int arg0_mad90395971a946ae, int arg1_mad90395971a946ae) {
      this.minDuration = arg0_mad90395971a946ae;
      this.maxDuration = arg1_mad90395971a946ae;
   }

   @Override
   public final void tickOrStop(ServerLevel arg0_mf68c886c90804aca, LivingEntity arg1_mf68c886c90804aca, long arg2_mf68c886c90804aca) {
      if (arg2_mf68c886c90804aca > this.endTimestamp) {
         this.doStop(arg0_mf68c886c90804aca, arg1_mf68c886c90804aca, arg2_mf68c886c90804aca);
      }
   }

   @Override
   public Behavior.Status getStatus() {
      return this.status;
   }

   @Override
   public final boolean tryStart(ServerLevel arg0_m081ea4d80548eee9, LivingEntity arg1_m081ea4d80548eee9, long arg2_m081ea4d80548eee9) {
      this.status = Behavior.Status.RUNNING;
      int local5_1_m081ea4d80548eee9 = this.minDuration + arg0_m081ea4d80548eee9.getRandom().nextInt(this.maxDuration + 1 - this.minDuration);
      this.endTimestamp = arg2_m081ea4d80548eee9 + local5_1_m081ea4d80548eee9;
      return true;
   }

   @Override
   public final void doStop(ServerLevel arg0_m754c868294a77bd1, LivingEntity arg1_m754c868294a77bd1, long arg2_m754c868294a77bd1) {
      this.status = Behavior.Status.STOPPED;
   }
}

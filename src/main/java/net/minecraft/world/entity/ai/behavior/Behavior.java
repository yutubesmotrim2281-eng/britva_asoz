package net.minecraft.world.entity.ai.behavior;

import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public abstract class Behavior<E extends LivingEntity> implements BehaviorControl<E> {
   public static final int DEFAULT_DURATION = 60;
   protected final Map<MemoryModuleType<?>, MemoryStatus> entryCondition;
   private Behavior.Status status = Behavior.Status.STOPPED;
   private long endTimestamp;
   private final int minDuration;
   private final int maxDuration;

   public Behavior(Map<MemoryModuleType<?>, MemoryStatus> arg0_m4440bb784a5644c8, int arg1_m4440bb784a5644c8, int arg2_m4440bb784a5644c8) {
      this.minDuration = arg1_m4440bb784a5644c8;
      this.maxDuration = arg2_m4440bb784a5644c8;
      this.entryCondition = arg0_m4440bb784a5644c8;
   }

   protected void stop(ServerLevel arg0_m306129c715191621, E arg1_m306129c715191621, long arg2_m306129c715191621) {
   }

   protected boolean canStillUse(ServerLevel arg0_m5cad07a7f21e2dfa, E arg1_m5cad07a7f21e2dfa, long arg2_m5cad07a7f21e2dfa) {
      return false;
   }

   @Override
   public String debugString() {
      return this.getClass().getSimpleName();
   }

   @Override
   public final void doStop(ServerLevel arg0_m17636c7faf031b80, E arg1_m17636c7faf031b80, long arg2_m17636c7faf031b80) {
      this.status = Behavior.Status.STOPPED;
      this.stop(arg0_m17636c7faf031b80, arg1_m17636c7faf031b80, arg2_m17636c7faf031b80);
   }

   public Behavior(Map<MemoryModuleType<?>, MemoryStatus> arg0_m001d17791aeac45e, int arg1_m001d17791aeac45e) {
      this(arg0_m001d17791aeac45e, arg1_m001d17791aeac45e, arg1_m001d17791aeac45e);
   }

   public Behavior(Map<MemoryModuleType<?>, MemoryStatus> arg0_m9afd972c8cff71bf) {
      this(arg0_m9afd972c8cff71bf, 60);
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m2ea86d290561ad33, E arg1_m2ea86d290561ad33) {
      return true;
   }

   protected boolean timedOut(long arg0_mea7237cd2aa4b7f3) {
      return arg0_mea7237cd2aa4b7f3 > this.endTimestamp;
   }

   protected void tick(ServerLevel arg0_m79a2cc5007d90a30, E arg1_m79a2cc5007d90a30, long arg2_m79a2cc5007d90a30) {
   }

   protected boolean hasRequiredMemories(E arg0_m2cda667e6242e047) {
      for (Entry<MemoryModuleType<?>, MemoryStatus> local3_2_m2cda667e6242e047 : this.entryCondition.entrySet()) {
         MemoryModuleType<?> local4_3_m2cda667e6242e047 = local3_2_m2cda667e6242e047.getKey();
         MemoryStatus local5_4_m2cda667e6242e047 = local3_2_m2cda667e6242e047.getValue();
         if (!arg0_m2cda667e6242e047.getBrain().checkMemory(local4_3_m2cda667e6242e047, local5_4_m2cda667e6242e047)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public final boolean tryStart(ServerLevel arg0_m15fb5f81208b73be, E arg1_m15fb5f81208b73be, long arg2_m15fb5f81208b73be) {
      if (this.hasRequiredMemories(arg1_m15fb5f81208b73be) && this.checkExtraStartConditions(arg0_m15fb5f81208b73be, arg1_m15fb5f81208b73be)) {
         this.status = Behavior.Status.RUNNING;
         int local5_1_m15fb5f81208b73be = this.minDuration + arg0_m15fb5f81208b73be.getRandom().nextInt(this.maxDuration + 1 - this.minDuration);
         this.endTimestamp = arg2_m15fb5f81208b73be + local5_1_m15fb5f81208b73be;
         this.start(arg0_m15fb5f81208b73be, arg1_m15fb5f81208b73be, arg2_m15fb5f81208b73be);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public Behavior.Status getStatus() {
      return this.status;
   }

   protected void start(ServerLevel arg0_m32302f5df389fe7e, E arg1_m32302f5df389fe7e, long arg2_m32302f5df389fe7e) {
   }

   @Override
   public final void tickOrStop(ServerLevel arg0_m4ebf957b0ffdda04, E arg1_m4ebf957b0ffdda04, long arg2_m4ebf957b0ffdda04) {
      if (!this.timedOut(arg2_m4ebf957b0ffdda04) && this.canStillUse(arg0_m4ebf957b0ffdda04, arg1_m4ebf957b0ffdda04, arg2_m4ebf957b0ffdda04)) {
         this.tick(arg0_m4ebf957b0ffdda04, arg1_m4ebf957b0ffdda04, arg2_m4ebf957b0ffdda04);
      } else {
         this.doStop(arg0_m4ebf957b0ffdda04, arg1_m4ebf957b0ffdda04, arg2_m4ebf957b0ffdda04);
      }
   }

   public enum Status {
      STOPPED,
      RUNNING;
   }
}

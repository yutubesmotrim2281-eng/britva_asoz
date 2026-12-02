package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;

public abstract class OneShot<E extends LivingEntity> implements Trigger<E>, BehaviorControl<E> {
   private Behavior.Status status = Behavior.Status.STOPPED;

   @Override
   public final Behavior.Status getStatus() {
      return this.status;
   }

   @Override
   public final void tickOrStop(ServerLevel arg0_mfcbbce3843b97e8e, E arg1_mfcbbce3843b97e8e, long arg2_mfcbbce3843b97e8e) {
      this.doStop(arg0_mfcbbce3843b97e8e, arg1_mfcbbce3843b97e8e, arg2_mfcbbce3843b97e8e);
   }

   @Override
   public String debugString() {
      return this.getClass().getSimpleName();
   }

   @Override
   public final boolean tryStart(ServerLevel arg0_mefdbd9d3a1c5ebc1, E arg1_mefdbd9d3a1c5ebc1, long arg2_mefdbd9d3a1c5ebc1) {
      if (this.trigger(arg0_mefdbd9d3a1c5ebc1, arg1_mefdbd9d3a1c5ebc1, arg2_mefdbd9d3a1c5ebc1)) {
         this.status = Behavior.Status.RUNNING;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public final void doStop(ServerLevel arg0_meaf2ca82f8eae225, E arg1_meaf2ca82f8eae225, long arg2_meaf2ca82f8eae225) {
      this.status = Behavior.Status.STOPPED;
   }
}

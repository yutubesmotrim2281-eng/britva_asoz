package net.minecraft.world.entity.ai.behavior;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class GateBehavior<E extends LivingEntity> implements BehaviorControl<E> {
   private final Map<MemoryModuleType<?>, MemoryStatus> entryCondition;
   private final Set<MemoryModuleType<?>> exitErasedMemories;
   private final GateBehavior.OrderPolicy orderPolicy;
   private final GateBehavior.RunningPolicy runningPolicy;
   private final ShufflingList<BehaviorControl<? super E>> behaviors = new ShufflingList<>();
   private Behavior.Status status = Behavior.Status.STOPPED;

   @Override
   public final boolean tryStart(ServerLevel arg0_m07436a26ef98b4d8, E arg1_m07436a26ef98b4d8, long arg2_m07436a26ef98b4d8) {
      if (this.hasRequiredMemories(arg1_m07436a26ef98b4d8)) {
         this.status = Behavior.Status.RUNNING;
         this.orderPolicy.apply(this.behaviors);
         this.runningPolicy.apply(this.behaviors.stream(), arg0_m07436a26ef98b4d8, arg1_m07436a26ef98b4d8, arg2_m07436a26ef98b4d8);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public Behavior.Status getStatus() {
      return this.status;
   }

   @Override
   public String toString() {
      Set<? extends BehaviorControl<? super E>> local1_1_m1abef32214835a0e = this.behaviors
         .stream()
         .filter(arg0_mf066baa1bcfcc0b6 -> arg0_mf066baa1bcfcc0b6.getStatus() == Behavior.Status.RUNNING)
         .collect(Collectors.toSet());
      return "(" + this.getClass().getSimpleName() + "): " + local1_1_m1abef32214835a0e;
   }

   public GateBehavior(
      Map<MemoryModuleType<?>, MemoryStatus> arg0_m68ca8ce5a5daa598,
      Set<MemoryModuleType<?>> arg1_m68ca8ce5a5daa598,
      GateBehavior.OrderPolicy arg2_m68ca8ce5a5daa598,
      GateBehavior.RunningPolicy arg3_m68ca8ce5a5daa598,
      List<Pair<? extends BehaviorControl<? super E>, Integer>> arg4_m68ca8ce5a5daa598
   ) {
      this.entryCondition = arg0_m68ca8ce5a5daa598;
      this.exitErasedMemories = arg1_m68ca8ce5a5daa598;
      this.orderPolicy = arg2_m68ca8ce5a5daa598;
      this.runningPolicy = arg3_m68ca8ce5a5daa598;
      arg4_m68ca8ce5a5daa598.forEach(arg0_mb38fb117a4abb7cf -> this.behaviors.add(arg0_mb38fb117a4abb7cf.getFirst(), arg0_mb38fb117a4abb7cf.getSecond()));
   }

   @Override
   public final void doStop(ServerLevel arg0_m08ecd6c4aa8c0974, E arg1_m08ecd6c4aa8c0974, long arg2_m08ecd6c4aa8c0974) {
      this.status = Behavior.Status.STOPPED;
      this.behaviors
         .stream()
         .filter(arg0_mf770eb96c5e85096 -> arg0_mf770eb96c5e85096.getStatus() == Behavior.Status.RUNNING)
         .forEach(arg3_m468bd88ecfe809be -> arg3_m468bd88ecfe809be.doStop(arg0_m08ecd6c4aa8c0974, arg1_m08ecd6c4aa8c0974, arg2_m08ecd6c4aa8c0974));
      this.exitErasedMemories.forEach(arg1_m08ecd6c4aa8c0974.getBrain()::eraseMemory);
   }

   private boolean hasRequiredMemories(E arg0_m722043bac0981134) {
      for (Entry<MemoryModuleType<?>, MemoryStatus> local3_2_m722043bac0981134 : this.entryCondition.entrySet()) {
         MemoryModuleType<?> local4_3_m722043bac0981134 = local3_2_m722043bac0981134.getKey();
         MemoryStatus local5_4_m722043bac0981134 = local3_2_m722043bac0981134.getValue();
         if (!arg0_m722043bac0981134.getBrain().checkMemory(local4_3_m722043bac0981134, local5_4_m722043bac0981134)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public String debugString() {
      return this.getClass().getSimpleName();
   }

   @Override
   public final void tickOrStop(ServerLevel arg0_m8936c0ef5c97435b, E arg1_m8936c0ef5c97435b, long arg2_m8936c0ef5c97435b) {
      this.behaviors
         .stream()
         .filter(arg0_mae885c856d589d19 -> arg0_mae885c856d589d19.getStatus() == Behavior.Status.RUNNING)
         .forEach(arg3_me1f6a03b30bb6d7c -> arg3_me1f6a03b30bb6d7c.tickOrStop(arg0_m8936c0ef5c97435b, arg1_m8936c0ef5c97435b, arg2_m8936c0ef5c97435b));
      if (this.behaviors.stream().noneMatch(arg0_m6d788d50ff88443c -> arg0_m6d788d50ff88443c.getStatus() == Behavior.Status.RUNNING)) {
         this.doStop(arg0_m8936c0ef5c97435b, arg1_m8936c0ef5c97435b, arg2_m8936c0ef5c97435b);
      }
   }

   public enum OrderPolicy {
      ORDERED(var0 -> {}),
      SHUFFLED(ShufflingList::shuffle);

      private final Consumer<ShufflingList<?>> consumer;

      OrderPolicy(Consumer<ShufflingList<?>> var3) {
         this.consumer = var3;
      }

      public void apply(ShufflingList<?> var1) {
         this.consumer.accept(var1);
      }
   }

   public enum RunningPolicy {
      RUN_ONE {
         @Override
         public <E extends LivingEntity> void apply(
            Stream<BehaviorControl<? super E>> arg0_m5a7994516bb11f05,
            ServerLevel arg1_m5a7994516bb11f05,
            E arg2_m5a7994516bb11f05,
            long arg3_m5a7994516bb11f05
         ) {
            arg0_m5a7994516bb11f05.filter(arg0_m869c147ecaf881a3 -> arg0_m869c147ecaf881a3.getStatus() == Behavior.Status.STOPPED)
               .filter(arg3_m4ea4e84dc2f6caa2 -> arg3_m4ea4e84dc2f6caa2.tryStart(arg1_m5a7994516bb11f05, arg2_m5a7994516bb11f05, arg3_m5a7994516bb11f05))
               .findFirst();
         }
      },
      TRY_ALL {
         @Override
         public <E extends LivingEntity> void apply(
            Stream<BehaviorControl<? super E>> arg0_m49b0dae5a40e1e04,
            ServerLevel arg1_m49b0dae5a40e1e04,
            E arg2_m49b0dae5a40e1e04,
            long arg3_m49b0dae5a40e1e04
         ) {
            arg0_m49b0dae5a40e1e04.filter(arg0_m86e7562ea73747a3 -> arg0_m86e7562ea73747a3.getStatus() == Behavior.Status.STOPPED)
               .forEach(arg3_m87352f1d115096fe -> arg3_m87352f1d115096fe.tryStart(arg1_m49b0dae5a40e1e04, arg2_m49b0dae5a40e1e04, arg3_m49b0dae5a40e1e04));
         }
      };

      public abstract <E extends LivingEntity> void apply(Stream<BehaviorControl<? super E>> var1, ServerLevel var2, E var3, long var4);
   }
}

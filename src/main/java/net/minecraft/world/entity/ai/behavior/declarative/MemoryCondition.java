package net.minecraft.world.entity.ai.behavior.declarative;

import com.mojang.datafixers.kinds.Const;
import com.mojang.datafixers.kinds.IdF;
import com.mojang.datafixers.kinds.K1;
import com.mojang.datafixers.kinds.OptionalBox;
import com.mojang.datafixers.kinds.Const.Mu;
import com.mojang.datafixers.util.Unit;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public interface MemoryCondition<F extends K1, Value> {
   @Nullable
   MemoryAccessor<F, Value> createAccessor(Brain<?> var1, Optional<Value> var2);

   MemoryModuleType<Value> memory();

   MemoryStatus condition();

   record Absent<Value>(MemoryModuleType<Value> memory) implements MemoryCondition<Mu<Unit>, Value> {
      @Override
      public MemoryStatus condition() {
         return MemoryStatus.VALUE_ABSENT;
      }

      @Override
      public MemoryAccessor<Mu<Unit>, Value> createAccessor(Brain<?> var1, Optional<Value> var2) {
         return var2.isPresent() ? null : new MemoryAccessor<>(var1, this.memory, Const.create(Unit.INSTANCE));
      }
   }

   record Present<Value>(MemoryModuleType<Value> memory) implements MemoryCondition<com.mojang.datafixers.kinds.IdF.Mu, Value> {
      @Override
      public MemoryAccessor<com.mojang.datafixers.kinds.IdF.Mu, Value> createAccessor(Brain<?> var1, Optional<Value> var2) {
         return var2.isEmpty() ? null : new MemoryAccessor<>(var1, this.memory, IdF.create((Value)var2.get()));
      }

      @Override
      public MemoryStatus condition() {
         return MemoryStatus.VALUE_PRESENT;
      }
   }

   record Registered<Value>(MemoryModuleType<Value> memory) implements MemoryCondition<com.mojang.datafixers.kinds.OptionalBox.Mu, Value> {
      @Override
      public MemoryStatus condition() {
         return MemoryStatus.REGISTERED;
      }

      @Override
      public MemoryAccessor<com.mojang.datafixers.kinds.OptionalBox.Mu, Value> createAccessor(Brain<?> var1, Optional<Value> var2) {
         return new MemoryAccessor<>(var1, this.memory, OptionalBox.create(var2));
      }
   }
}

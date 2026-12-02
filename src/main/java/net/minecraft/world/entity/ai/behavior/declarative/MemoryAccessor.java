package net.minecraft.world.entity.ai.behavior.declarative;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.K1;
import java.util.Optional;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public final class MemoryAccessor<F extends K1, Value> {
   private final Brain<?> brain;
   private final MemoryModuleType<Value> memoryType;
   private final App<F, Value> value;

   public MemoryAccessor(Brain<?> arg0_meaf27981610a5699, MemoryModuleType<Value> arg1_meaf27981610a5699, App<F, Value> arg2_meaf27981610a5699) {
      this.brain = arg0_meaf27981610a5699;
      this.memoryType = arg1_meaf27981610a5699;
      this.value = arg2_meaf27981610a5699;
   }

   public App<F, Value> value() {
      return this.value;
   }

   public void set(Value arg0_ma3a45b12b56af4d4) {
      this.brain.setMemory(this.memoryType, Optional.of(arg0_ma3a45b12b56af4d4));
   }

   public void setWithExpiry(Value arg0_m88d03f43574304a5, long arg1_m88d03f43574304a5) {
      this.brain.setMemoryWithExpiry(this.memoryType, arg0_m88d03f43574304a5, arg1_m88d03f43574304a5);
   }

   public void setOrErase(Optional<Value> arg0_m39a9b8fc11976976) {
      this.brain.setMemory(this.memoryType, arg0_m39a9b8fc11976976);
   }

   public void erase() {
      this.brain.eraseMemory(this.memoryType);
   }
}

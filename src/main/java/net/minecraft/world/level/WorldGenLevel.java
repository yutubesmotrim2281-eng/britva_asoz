package net.minecraft.world.level;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;

public interface WorldGenLevel extends ServerLevelAccessor {
   default boolean ensureCanWrite(BlockPos var1) {
      return true;
   }

   default void setCurrentlyGenerating(@Nullable Supplier<String> var1) {
   }

   long getSeed();
}

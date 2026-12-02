package net.minecraft.world.scores;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.NumberFormat;

public interface ReadOnlyScoreInfo {
   static MutableComponent safeFormatValue(@Nullable ReadOnlyScoreInfo var0, NumberFormat var1) {
      return var0 != null ? var0.formatValue(var1) : var1.format(0);
   }

   int value();

   default MutableComponent formatValue(NumberFormat var1) {
      return Objects.requireNonNullElse(this.numberFormat(), var1).format(this.value());
   }

   boolean isLocked();

   @Nullable
   NumberFormat numberFormat();
}

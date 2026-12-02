package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.dimension.DimensionType;

public record NoiseSettings(int minY, int height, int noiseSizeHorizontal, int noiseSizeVertical) {
   public static final Codec<NoiseSettings> CODEC = RecordCodecBuilder.<NoiseSettings>create(
         arg0_m06720cb9c88a22c8 -> arg0_m06720cb9c88a22c8.group(
               Codec.intRange(DimensionType.MIN_Y, DimensionType.MAX_Y).fieldOf("min_y").forGetter(NoiseSettings::minY),
               Codec.intRange(0, DimensionType.Y_SIZE).fieldOf("height").forGetter(NoiseSettings::height),
               Codec.intRange(1, 4).fieldOf("size_horizontal").forGetter(NoiseSettings::noiseSizeHorizontal),
               Codec.intRange(1, 4).fieldOf("size_vertical").forGetter(NoiseSettings::noiseSizeVertical)
            )
            .apply(arg0_m06720cb9c88a22c8, NoiseSettings::new)
      )
      .comapFlatMap(NoiseSettings::guardY, Function.identity());
   protected static final NoiseSettings OVERWORLD_NOISE_SETTINGS = create(-64, 384, 1, 2);
   protected static final NoiseSettings NETHER_NOISE_SETTINGS = create(0, 128, 1, 2);
   protected static final NoiseSettings END_NOISE_SETTINGS = create(0, 128, 2, 1);
   protected static final NoiseSettings CAVES_NOISE_SETTINGS = create(-64, 192, 1, 2);
   protected static final NoiseSettings FLOATING_ISLANDS_NOISE_SETTINGS = create(0, 256, 2, 1);

   public static NoiseSettings create(int arg0_mc329c8d411d75fb4, int arg1_mc329c8d411d75fb4, int arg2_mc329c8d411d75fb4, int arg3_mc329c8d411d75fb4) {
      NoiseSettings local4_1_mc329c8d411d75fb4 = new NoiseSettings(
         arg0_mc329c8d411d75fb4, arg1_mc329c8d411d75fb4, arg2_mc329c8d411d75fb4, arg3_mc329c8d411d75fb4
      );
      guardY(local4_1_mc329c8d411d75fb4).error().ifPresent(arg0_m9f435a6882ebcf45 -> {
         throw new IllegalStateException(arg0_m9f435a6882ebcf45.message());
      });
      return local4_1_mc329c8d411d75fb4;
   }

   private static DataResult<NoiseSettings> guardY(NoiseSettings arg0_m93a80f56a57e263b) {
      if (arg0_m93a80f56a57e263b.minY() + arg0_m93a80f56a57e263b.height() > DimensionType.MAX_Y + 1) {
         return DataResult.error(() -> "min_y + height cannot be higher than: " + (DimensionType.MAX_Y + 1));
      } else if (arg0_m93a80f56a57e263b.height() % 16 != 0) {
         return DataResult.error(() -> "height has to be a multiple of 16");
      } else {
         return arg0_m93a80f56a57e263b.minY() % 16 != 0
            ? DataResult.error(() -> "min_y has to be a multiple of 16")
            : DataResult.success(arg0_m93a80f56a57e263b);
      }
   }

   public int getCellWidth() {
      return QuartPos.toBlock(this.noiseSizeHorizontal());
   }

   public NoiseSettings clampToHeightAccessor(LevelHeightAccessor arg0_ma81756eb724aa0ce) {
      int local2_1_ma81756eb724aa0ce = Math.max(this.minY, arg0_ma81756eb724aa0ce.getMinY());
      int local3_2_ma81756eb724aa0ce = Math.min(this.minY + this.height, arg0_ma81756eb724aa0ce.getMaxY() + 1) - local2_1_ma81756eb724aa0ce;
      return new NoiseSettings(local2_1_ma81756eb724aa0ce, local3_2_ma81756eb724aa0ce, this.noiseSizeHorizontal, this.noiseSizeVertical);
   }

   public int getCellHeight() {
      return QuartPos.toBlock(this.noiseSizeVertical());
   }
}

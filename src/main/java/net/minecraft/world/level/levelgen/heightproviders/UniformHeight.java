package net.minecraft.world.level.levelgen.heightproviders;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import org.slf4j.Logger;

public class UniformHeight extends HeightProvider {
   public static final MapCodec<UniformHeight> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m31bcfbbd97a642b1 -> arg0_m31bcfbbd97a642b1.group(
            VerticalAnchor.CODEC.fieldOf("min_inclusive").forGetter(arg0_me96f630e77cb9ddf -> arg0_me96f630e77cb9ddf.minInclusive),
            VerticalAnchor.CODEC.fieldOf("max_inclusive").forGetter(arg0_mf70f883218c1d924 -> arg0_mf70f883218c1d924.maxInclusive)
         )
         .apply(arg0_m31bcfbbd97a642b1, UniformHeight::new)
   );
   private static final Logger LOGGER = LogUtils.getLogger();
   private final VerticalAnchor minInclusive;
   private final VerticalAnchor maxInclusive;
   private final LongSet warnedFor = new LongOpenHashSet();

   public static UniformHeight of(VerticalAnchor arg0_m82f51da0a4a39fd4, VerticalAnchor arg1_m82f51da0a4a39fd4) {
      return new UniformHeight(arg0_m82f51da0a4a39fd4, arg1_m82f51da0a4a39fd4);
   }

   private UniformHeight(VerticalAnchor arg0_ma74c5ee07e106855, VerticalAnchor arg1_ma74c5ee07e106855) {
      this.minInclusive = arg0_ma74c5ee07e106855;
      this.maxInclusive = arg1_ma74c5ee07e106855;
   }

   @Override
   public HeightProviderType<?> getType() {
      return HeightProviderType.UNIFORM;
   }

   @Override
   public String toString() {
      return "[" + this.minInclusive + "-" + this.maxInclusive + "]";
   }

   @Override
   public int sample(RandomSource arg0_m576291029174a0c5, WorldGenerationContext arg1_m576291029174a0c5) {
      int local3_1_m576291029174a0c5 = this.minInclusive.resolveY(arg1_m576291029174a0c5);
      int local4_2_m576291029174a0c5 = this.maxInclusive.resolveY(arg1_m576291029174a0c5);
      if (local3_1_m576291029174a0c5 > local4_2_m576291029174a0c5) {
         if (this.warnedFor.add((long)local3_1_m576291029174a0c5 << 32 | local4_2_m576291029174a0c5)) {
            LOGGER.warn("Empty height range: {}", this);
         }

         return local3_1_m576291029174a0c5;
      } else {
         return Mth.randomBetweenInclusive(arg0_m576291029174a0c5, local3_1_m576291029174a0c5, local4_2_m576291029174a0c5);
      }
   }
}

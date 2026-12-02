package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record SimpleBlockConfiguration(BlockStateProvider toPlace, boolean scheduleTick) implements FeatureConfiguration {
   public static final Codec<SimpleBlockConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_m4bdb2cfb27f0758f -> arg0_m4bdb2cfb27f0758f.group(
            BlockStateProvider.CODEC.fieldOf("to_place").forGetter(arg0_mc6bd776d93a2fdb4 -> arg0_mc6bd776d93a2fdb4.toPlace),
            Codec.BOOL.optionalFieldOf("schedule_tick", false).forGetter(arg0_m5d6bd55d19e2d5d2 -> arg0_m5d6bd55d19e2d5d2.scheduleTick)
         )
         .apply(arg0_m4bdb2cfb27f0758f, SimpleBlockConfiguration::new)
   );

   public SimpleBlockConfiguration(BlockStateProvider arg0_m8b6d49256fb96a77) {
      this(arg0_m8b6d49256fb96a77, false);
   }
}

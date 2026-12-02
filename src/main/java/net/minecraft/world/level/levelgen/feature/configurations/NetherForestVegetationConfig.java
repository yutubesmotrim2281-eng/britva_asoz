package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class NetherForestVegetationConfig extends BlockPileConfiguration {
   public static final Codec<NetherForestVegetationConfig> CODEC = RecordCodecBuilder.create(
      arg0_m55699fab90260b97 -> arg0_m55699fab90260b97.group(
            BlockStateProvider.CODEC.fieldOf("state_provider").forGetter(arg0_m6577f6403d8c6b65 -> arg0_m6577f6403d8c6b65.stateProvider),
            ExtraCodecs.POSITIVE_INT.fieldOf("spread_width").forGetter(arg0_md77cebd42d084878 -> arg0_md77cebd42d084878.spreadWidth),
            ExtraCodecs.POSITIVE_INT.fieldOf("spread_height").forGetter(arg0_m9a63573574878577 -> arg0_m9a63573574878577.spreadHeight)
         )
         .apply(arg0_m55699fab90260b97, NetherForestVegetationConfig::new)
   );
   public final int spreadWidth;
   public final int spreadHeight;

   public NetherForestVegetationConfig(BlockStateProvider arg0_m293f8459481b9915, int arg1_m293f8459481b9915, int arg2_m293f8459481b9915) {
      super(arg0_m293f8459481b9915);
      this.spreadWidth = arg1_m293f8459481b9915;
      this.spreadHeight = arg2_m293f8459481b9915;
   }
}

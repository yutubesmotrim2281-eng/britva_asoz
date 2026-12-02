package net.minecraft.world.level.levelgen.feature.configurations;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;

public class OreConfiguration implements FeatureConfiguration {
   public static final Codec<OreConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_m0b8e3430fc1660d1 -> arg0_m0b8e3430fc1660d1.group(
            Codec.list(OreConfiguration.TargetBlockState.CODEC).fieldOf("targets").forGetter(arg0_m90e0ac744709d097 -> arg0_m90e0ac744709d097.targetStates),
            Codec.intRange(0, 64).fieldOf("size").forGetter(arg0_m2be81ab4c7283811 -> arg0_m2be81ab4c7283811.size),
            Codec.floatRange(0.0F, 1.0F)
               .fieldOf("discard_chance_on_air_exposure")
               .forGetter(arg0_mf3a18b907ce218a4 -> arg0_mf3a18b907ce218a4.discardChanceOnAirExposure)
         )
         .apply(arg0_m0b8e3430fc1660d1, OreConfiguration::new)
   );
   public final List<OreConfiguration.TargetBlockState> targetStates;
   public final int size;
   public final float discardChanceOnAirExposure;

   public static OreConfiguration.TargetBlockState target(RuleTest arg0_mdca8d976cd608f5a, BlockState arg1_mdca8d976cd608f5a) {
      return new OreConfiguration.TargetBlockState(arg0_mdca8d976cd608f5a, arg1_mdca8d976cd608f5a);
   }

   public OreConfiguration(List<OreConfiguration.TargetBlockState> arg0_m2a19442689b9cfd4, int arg1_m2a19442689b9cfd4) {
      this(arg0_m2a19442689b9cfd4, arg1_m2a19442689b9cfd4, 0.0F);
   }

   public OreConfiguration(RuleTest arg0_madcfd46f5f66937c, BlockState arg1_madcfd46f5f66937c, int arg2_madcfd46f5f66937c) {
      this(ImmutableList.of(new OreConfiguration.TargetBlockState(arg0_madcfd46f5f66937c, arg1_madcfd46f5f66937c)), arg2_madcfd46f5f66937c, 0.0F);
   }

   public OreConfiguration(List<OreConfiguration.TargetBlockState> arg0_m9ca36ab988328a4c, int arg1_m9ca36ab988328a4c, float arg2_m9ca36ab988328a4c) {
      this.size = arg1_m9ca36ab988328a4c;
      this.targetStates = arg0_m9ca36ab988328a4c;
      this.discardChanceOnAirExposure = arg2_m9ca36ab988328a4c;
   }

   public OreConfiguration(RuleTest arg0_mde946184b177e6ae, BlockState arg1_mde946184b177e6ae, int arg2_mde946184b177e6ae, float arg3_mde946184b177e6ae) {
      this(
         ImmutableList.of(new OreConfiguration.TargetBlockState(arg0_mde946184b177e6ae, arg1_mde946184b177e6ae)),
         arg2_mde946184b177e6ae,
         arg3_mde946184b177e6ae
      );
   }

   public static class TargetBlockState {
      public static final Codec<OreConfiguration.TargetBlockState> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(
               RuleTest.CODEC.fieldOf("target").forGetter(var0x -> var0x.target), BlockState.CODEC.fieldOf("state").forGetter(var0x -> var0x.state)
            )
            .apply(var0, OreConfiguration.TargetBlockState::new)
      );
      public final RuleTest target;
      public final BlockState state;

      TargetBlockState(RuleTest var1, BlockState var2) {
         this.target = var1;
         this.state = var2;
      }
   }
}

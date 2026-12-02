package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class LinearPosTest extends PosRuleTest {
   public static final MapCodec<LinearPosTest> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m38d36bb8e4b063a5 -> arg0_m38d36bb8e4b063a5.group(
            Codec.FLOAT.fieldOf("min_chance").orElse(0.0F).forGetter(arg0_m463fb6c9e80ac0c7 -> arg0_m463fb6c9e80ac0c7.minChance),
            Codec.FLOAT.fieldOf("max_chance").orElse(0.0F).forGetter(arg0_m56e2046a042f6e89 -> arg0_m56e2046a042f6e89.maxChance),
            Codec.INT.fieldOf("min_dist").orElse(0).forGetter(arg0_m6f682d5e3924cbb1 -> arg0_m6f682d5e3924cbb1.minDist),
            Codec.INT.fieldOf("max_dist").orElse(0).forGetter(arg0_m112558c7b1361351 -> arg0_m112558c7b1361351.maxDist)
         )
         .apply(arg0_m38d36bb8e4b063a5, LinearPosTest::new)
   );
   private final float minChance;
   private final float maxChance;
   private final int minDist;
   private final int maxDist;

   public LinearPosTest(float arg0_m5a7067080beedffa, float arg1_m5a7067080beedffa, int arg2_m5a7067080beedffa, int arg3_m5a7067080beedffa) {
      if (arg2_m5a7067080beedffa >= arg3_m5a7067080beedffa) {
         throw new IllegalArgumentException("Invalid range: [" + arg2_m5a7067080beedffa + "," + arg3_m5a7067080beedffa + "]");
      }

      this.minChance = arg0_m5a7067080beedffa;
      this.maxChance = arg1_m5a7067080beedffa;
      this.minDist = arg2_m5a7067080beedffa;
      this.maxDist = arg3_m5a7067080beedffa;
   }

   @Override
   public boolean test(BlockPos arg0_mdf729dfc9bfe1b74, BlockPos arg1_mdf729dfc9bfe1b74, BlockPos arg2_mdf729dfc9bfe1b74, RandomSource arg3_mdf729dfc9bfe1b74) {
      int local5_1_mdf729dfc9bfe1b74 = arg1_mdf729dfc9bfe1b74.distManhattan(arg2_mdf729dfc9bfe1b74);
      float local6_2_mdf729dfc9bfe1b74 = arg3_mdf729dfc9bfe1b74.nextFloat();
      return local6_2_mdf729dfc9bfe1b74
         <= Mth.clampedLerp(this.minChance, this.maxChance, Mth.inverseLerp(local5_1_mdf729dfc9bfe1b74, this.minDist, this.maxDist));
   }

   @Override
   protected PosRuleTestType<?> getType() {
      return PosRuleTestType.LINEAR_POS_TEST;
   }
}

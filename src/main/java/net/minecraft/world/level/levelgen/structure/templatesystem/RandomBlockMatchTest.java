package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class RandomBlockMatchTest extends RuleTest {
   public static final MapCodec<RandomBlockMatchTest> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m1767806702b95d48 -> arg0_m1767806702b95d48.group(
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").forGetter(arg0_m69d8791b48cc0c38 -> arg0_m69d8791b48cc0c38.block),
            Codec.FLOAT.fieldOf("probability").forGetter(arg0_m9d5baa4f66092dca -> arg0_m9d5baa4f66092dca.probability)
         )
         .apply(arg0_m1767806702b95d48, RandomBlockMatchTest::new)
   );
   private final Block block;
   private final float probability;

   public RandomBlockMatchTest(Block arg0_m342f9d73cdf4a688, float arg1_m342f9d73cdf4a688) {
      this.block = arg0_m342f9d73cdf4a688;
      this.probability = arg1_m342f9d73cdf4a688;
   }

   @Override
   protected RuleTestType<?> getType() {
      return RuleTestType.RANDOM_BLOCK_TEST;
   }

   @Override
   public boolean test(BlockState arg0_m2a49377762463cff, RandomSource arg1_m2a49377762463cff) {
      return arg0_m2a49377762463cff.is(this.block) && arg1_m2a49377762463cff.nextFloat() < this.probability;
   }
}

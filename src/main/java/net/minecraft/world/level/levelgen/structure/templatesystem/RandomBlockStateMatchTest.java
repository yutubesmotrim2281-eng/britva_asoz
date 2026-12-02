package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class RandomBlockStateMatchTest extends RuleTest {
   public static final MapCodec<RandomBlockStateMatchTest> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m01ba01c2ce48b4db -> arg0_m01ba01c2ce48b4db.group(
            BlockState.CODEC.fieldOf("block_state").forGetter(arg0_m8a62873784ecb26a -> arg0_m8a62873784ecb26a.blockState),
            Codec.FLOAT.fieldOf("probability").forGetter(arg0_m86b29d2a613dfea7 -> arg0_m86b29d2a613dfea7.probability)
         )
         .apply(arg0_m01ba01c2ce48b4db, RandomBlockStateMatchTest::new)
   );
   private final BlockState blockState;
   private final float probability;

   public RandomBlockStateMatchTest(BlockState arg0_me496d7ff89e8443d, float arg1_me496d7ff89e8443d) {
      this.blockState = arg0_me496d7ff89e8443d;
      this.probability = arg1_me496d7ff89e8443d;
   }

   @Override
   protected RuleTestType<?> getType() {
      return RuleTestType.RANDOM_BLOCKSTATE_TEST;
   }

   @Override
   public boolean test(BlockState arg0_m903d6dc7c6ab48d3, RandomSource arg1_m903d6dc7c6ab48d3) {
      return arg0_m903d6dc7c6ab48d3 == this.blockState && arg1_m903d6dc7c6ab48d3.nextFloat() < this.probability;
   }
}

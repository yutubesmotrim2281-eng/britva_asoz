package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class AlwaysTrueTest extends RuleTest {
   public static final MapCodec<AlwaysTrueTest> CODEC = MapCodec.unit(() -> AlwaysTrueTest.INSTANCE);
   public static final AlwaysTrueTest INSTANCE = new AlwaysTrueTest();

   @Override
   public boolean test(BlockState var1, RandomSource var2) {
      return true;
   }

   private AlwaysTrueTest() {
   }

   @Override
   protected RuleTestType<?> getType() {
      return RuleTestType.ALWAYS_TRUE_TEST;
   }
}

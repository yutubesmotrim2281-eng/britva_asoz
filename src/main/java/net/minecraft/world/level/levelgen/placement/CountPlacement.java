package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;

public class CountPlacement extends RepeatingPlacement {
   public static final MapCodec<CountPlacement> CODEC = IntProvider.codec(0, 256)
      .fieldOf("count")
      .xmap(CountPlacement::new, arg0_md431ed30685486f0 -> arg0_md431ed30685486f0.count);
   private final IntProvider count;

   public static CountPlacement of(int arg0_mc67042c358bef580) {
      return of(ConstantInt.of(arg0_mc67042c358bef580));
   }

   public static CountPlacement of(IntProvider arg0_m2921b3eb6d2afd4e) {
      return new CountPlacement(arg0_m2921b3eb6d2afd4e);
   }

   @Override
   public PlacementModifierType<?> type() {
      return PlacementModifierType.COUNT;
   }

   @Override
   protected int count(RandomSource arg0_mebac4c56c444749e, BlockPos arg1_mebac4c56c444749e) {
      return this.count.sample(arg0_mebac4c56c444749e);
   }

   private CountPlacement(IntProvider arg0_m4b6efb156e220274) {
      this.count = arg0_m4b6efb156e220274;
   }
}

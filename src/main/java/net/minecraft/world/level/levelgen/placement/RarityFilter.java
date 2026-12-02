package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;

public class RarityFilter extends PlacementFilter {
   public static final MapCodec<RarityFilter> CODEC = ExtraCodecs.POSITIVE_INT
      .fieldOf("chance")
      .xmap(RarityFilter::new, arg0_m9dd60d41966fc22b -> arg0_m9dd60d41966fc22b.chance);
   private final int chance;

   @Override
   protected boolean shouldPlace(PlacementContext arg0_m4f3279c06e59787e, RandomSource arg1_m4f3279c06e59787e, BlockPos arg2_m4f3279c06e59787e) {
      return arg1_m4f3279c06e59787e.nextFloat() < 1.0F / this.chance;
   }

   @Override
   public PlacementModifierType<?> type() {
      return PlacementModifierType.RARITY_FILTER;
   }

   public static RarityFilter onAverageOnceEvery(int arg0_mb467b86848f1862b) {
      return new RarityFilter(arg0_mb467b86848f1862b);
   }

   private RarityFilter(int arg0_m7e3ca54f52e42f17) {
      this.chance = arg0_m7e3ca54f52e42f17;
   }
}

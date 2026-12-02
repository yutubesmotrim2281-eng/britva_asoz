package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.trunkplacers.ForkingTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.DarkOakTrunkPlacer;

public class TrunkPlacerType<P extends TrunkPlacer> {
   public static final TrunkPlacerType<net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer> STRAIGHT_TRUNK_PLACER = register("straight_trunk_placer", net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer.CODEC);
   public static final TrunkPlacerType<net.minecraft.world.level.levelgen.feature.trunkplacers.ForkingTrunkPlacer> FORKING_TRUNK_PLACER = register("forking_trunk_placer", net.minecraft.world.level.levelgen.feature.trunkplacers.ForkingTrunkPlacer.CODEC);
   public static final TrunkPlacerType<GiantTrunkPlacer> GIANT_TRUNK_PLACER = register("giant_trunk_placer", GiantTrunkPlacer.CODEC);
   public static final TrunkPlacerType<MegaJungleTrunkPlacer> MEGA_JUNGLE_TRUNK_PLACER = register("mega_jungle_trunk_placer", MegaJungleTrunkPlacer.CODEC);
   public static final TrunkPlacerType<net.minecraft.world.level.levelgen.feature.trunkplacers.DarkOakTrunkPlacer> DARK_OAK_TRUNK_PLACER = register("dark_oak_trunk_placer", net.minecraft.world.level.levelgen.feature.trunkplacers.DarkOakTrunkPlacer.CODEC);
   public static final TrunkPlacerType<FancyTrunkPlacer> FANCY_TRUNK_PLACER = register("fancy_trunk_placer", FancyTrunkPlacer.CODEC);
   public static final TrunkPlacerType<BendingTrunkPlacer> BENDING_TRUNK_PLACER = register("bending_trunk_placer", BendingTrunkPlacer.CODEC);
   public static final TrunkPlacerType<UpwardsBranchingTrunkPlacer> UPWARDS_BRANCHING_TRUNK_PLACER = register(
      "upwards_branching_trunk_placer", UpwardsBranchingTrunkPlacer.CODEC
   );
   public static final TrunkPlacerType<CherryTrunkPlacer> CHERRY_TRUNK_PLACER = register("cherry_trunk_placer", CherryTrunkPlacer.CODEC);
   private final MapCodec<P> codec;

   private TrunkPlacerType(MapCodec<P> var1) {
      this.codec = var1;
   }

   private static <P extends TrunkPlacer> TrunkPlacerType<P> register(String var0, MapCodec<P> var1) {
      return Registry.register(BuiltInRegistries.TRUNK_PLACER_TYPE, var0, new TrunkPlacerType<>(var1));
   }

   public MapCodec<P> codec() {
      return this.codec;
   }
}

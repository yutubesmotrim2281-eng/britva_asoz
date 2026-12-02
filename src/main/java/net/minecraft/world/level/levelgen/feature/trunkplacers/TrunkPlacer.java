package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.datafixers.Products.P3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import com.mojang.serialization.codecs.RecordCodecBuilder.Mu;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

public abstract class TrunkPlacer {
   public static final Codec<TrunkPlacer> CODEC = BuiltInRegistries.TRUNK_PLACER_TYPE.byNameCodec().dispatch(TrunkPlacer::type, TrunkPlacerType::codec);
   private static final int MAX_BASE_HEIGHT = 32;
   private static final int MAX_RAND = 24;
   public static final int MAX_HEIGHT = 80;
   protected final int baseHeight;
   protected final int heightRandA;
   protected final int heightRandB;

   protected static void setDirtAt(
      LevelSimulatedReader arg0_m07251624453dc972,
      BiConsumer<BlockPos, BlockState> arg1_m07251624453dc972,
      RandomSource arg2_m07251624453dc972,
      BlockPos arg3_m07251624453dc972,
      TreeConfiguration arg4_m07251624453dc972
   ) {
      if (arg4_m07251624453dc972.forceDirt || !isDirt(arg0_m07251624453dc972, arg3_m07251624453dc972)) {
         arg1_m07251624453dc972.accept(arg3_m07251624453dc972, arg4_m07251624453dc972.dirtProvider.getState(arg2_m07251624453dc972, arg3_m07251624453dc972));
      }
   }

   protected static <P extends TrunkPlacer> P3<Mu<P>, Integer, Integer, Integer> trunkPlacerParts(Instance<P> arg0_mcd6b4ae7e9aaa7bf) {
      return arg0_mcd6b4ae7e9aaa7bf.group(
         Codec.intRange(0, 32).fieldOf("base_height").forGetter(arg0_mfabae39d06ccedab -> arg0_mfabae39d06ccedab.baseHeight),
         Codec.intRange(0, 24).fieldOf("height_rand_a").forGetter(arg0_m9d2e911ae9013e64 -> arg0_m9d2e911ae9013e64.heightRandA),
         Codec.intRange(0, 24).fieldOf("height_rand_b").forGetter(arg0_m6a90970bc044209f -> arg0_m6a90970bc044209f.heightRandB)
      );
   }

   protected abstract TrunkPlacerType<?> type();

   protected void placeLogIfFree(
      LevelSimulatedReader arg0_mc3e84050969eda7f,
      BiConsumer<BlockPos, BlockState> arg1_mc3e84050969eda7f,
      RandomSource arg2_mc3e84050969eda7f,
      BlockPos.MutableBlockPos arg3_mc3e84050969eda7f,
      TreeConfiguration arg4_mc3e84050969eda7f
   ) {
      if (this.isFree(arg0_mc3e84050969eda7f, arg3_mc3e84050969eda7f)) {
         this.placeLog(arg0_mc3e84050969eda7f, arg1_mc3e84050969eda7f, arg2_mc3e84050969eda7f, arg3_mc3e84050969eda7f, arg4_mc3e84050969eda7f);
      }
   }

   protected boolean placeLog(
      LevelSimulatedReader arg0_m482cfe3d91bb3a01,
      BiConsumer<BlockPos, BlockState> arg1_m482cfe3d91bb3a01,
      RandomSource arg2_m482cfe3d91bb3a01,
      BlockPos arg3_m482cfe3d91bb3a01,
      TreeConfiguration arg4_m482cfe3d91bb3a01
   ) {
      return this.placeLog(
         arg0_m482cfe3d91bb3a01, arg1_m482cfe3d91bb3a01, arg2_m482cfe3d91bb3a01, arg3_m482cfe3d91bb3a01, arg4_m482cfe3d91bb3a01, Function.identity()
      );
   }

   protected boolean validTreePos(LevelSimulatedReader arg0_m3257f4c0befd894c, BlockPos arg1_m3257f4c0befd894c) {
      return TreeFeature.validTreePos(arg0_m3257f4c0befd894c, arg1_m3257f4c0befd894c);
   }

   public abstract List<FoliagePlacer.FoliageAttachment> placeTrunk(
      LevelSimulatedReader var1, BiConsumer<BlockPos, BlockState> var2, RandomSource var3, int var4, BlockPos var5, TreeConfiguration var6
   );

   protected boolean placeLog(
      LevelSimulatedReader arg0_m87d4c5bfaf3c4b86,
      BiConsumer<BlockPos, BlockState> arg1_m87d4c5bfaf3c4b86,
      RandomSource arg2_m87d4c5bfaf3c4b86,
      BlockPos arg3_m87d4c5bfaf3c4b86,
      TreeConfiguration arg4_m87d4c5bfaf3c4b86,
      Function<BlockState, BlockState> arg5_m87d4c5bfaf3c4b86
   ) {
      if (this.validTreePos(arg0_m87d4c5bfaf3c4b86, arg3_m87d4c5bfaf3c4b86)) {
         arg1_m87d4c5bfaf3c4b86.accept(
            arg3_m87d4c5bfaf3c4b86, arg5_m87d4c5bfaf3c4b86.apply(arg4_m87d4c5bfaf3c4b86.trunkProvider.getState(arg2_m87d4c5bfaf3c4b86, arg3_m87d4c5bfaf3c4b86))
         );
         return true;
      } else {
         return false;
      }
   }

   private static boolean isDirt(LevelSimulatedReader arg0_m8f42fb91a3586f7e, BlockPos arg1_m8f42fb91a3586f7e) {
      return arg0_m8f42fb91a3586f7e.isStateAtPosition(
         arg1_m8f42fb91a3586f7e,
         arg0_mbb3d61c4c3f31bb5 -> Feature.isDirt(arg0_mbb3d61c4c3f31bb5)
            && !arg0_mbb3d61c4c3f31bb5.is(Blocks.GRASS_BLOCK)
            && !arg0_mbb3d61c4c3f31bb5.is(Blocks.MYCELIUM)
      );
   }

   public TrunkPlacer(int arg0_mff0438a01bc65480, int arg1_mff0438a01bc65480, int arg2_mff0438a01bc65480) {
      this.baseHeight = arg0_mff0438a01bc65480;
      this.heightRandA = arg1_mff0438a01bc65480;
      this.heightRandB = arg2_mff0438a01bc65480;
   }

   public int getTreeHeight(RandomSource arg0_m77409128d2387eae) {
      return this.baseHeight + arg0_m77409128d2387eae.nextInt(this.heightRandA + 1) + arg0_m77409128d2387eae.nextInt(this.heightRandB + 1);
   }

   public boolean isFree(LevelSimulatedReader arg0_ma1ea3297f59f05ea, BlockPos arg1_ma1ea3297f59f05ea) {
      return this.validTreePos(arg0_ma1ea3297f59f05ea, arg1_ma1ea3297f59f05ea)
         || arg0_ma1ea3297f59f05ea.isStateAtPosition(arg1_ma1ea3297f59f05ea, arg0_m91e2eda8bc051d9f -> arg0_m91e2eda8bc051d9f.is(BlockTags.LOGS));
   }
}

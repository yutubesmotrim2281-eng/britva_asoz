package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.NetherFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.lighting.LightEngine;

public class NyliumBlock extends Block implements BonemealableBlock {
   public static final MapCodec<NyliumBlock> CODEC = simpleCodec(NyliumBlock::new);

   @Override
   public boolean isBonemealSuccess(
      Level arg0_m2b76ed7abf83ebeb, RandomSource arg1_m2b76ed7abf83ebeb, BlockPos arg2_m2b76ed7abf83ebeb, BlockState arg3_m2b76ed7abf83ebeb
   ) {
      return true;
   }

   protected NyliumBlock(BlockBehaviour.Properties arg0_m4a298cbdd037d5bd) {
      super(arg0_m4a298cbdd037d5bd);
   }

   private static boolean canBeNylium(BlockState arg0_m6f7306608aa41dc3, LevelReader arg1_m6f7306608aa41dc3, BlockPos arg2_m6f7306608aa41dc3) {
      BlockPos local3_1_m6f7306608aa41dc3 = arg2_m6f7306608aa41dc3.above();
      BlockState local4_2_m6f7306608aa41dc3 = arg1_m6f7306608aa41dc3.getBlockState(local3_1_m6f7306608aa41dc3);
      int local5_3_m6f7306608aa41dc3 = LightEngine.getLightBlockInto(
         arg0_m6f7306608aa41dc3, local4_2_m6f7306608aa41dc3, Direction.UP, local4_2_m6f7306608aa41dc3.getLightBlock()
      );
      return local5_3_m6f7306608aa41dc3 < 15;
   }

   @Override
   protected void randomTick(
      BlockState arg0_m05a58f8da9951757, ServerLevel arg1_m05a58f8da9951757, BlockPos arg2_m05a58f8da9951757, RandomSource arg3_m05a58f8da9951757
   ) {
      if (!canBeNylium(arg0_m05a58f8da9951757, arg1_m05a58f8da9951757, arg2_m05a58f8da9951757)) {
         arg1_m05a58f8da9951757.setBlockAndUpdate(arg2_m05a58f8da9951757, Blocks.NETHERRACK.defaultBlockState());
      }
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_mc9cbb5aa786059cf, RandomSource arg1_mc9cbb5aa786059cf, BlockPos arg2_mc9cbb5aa786059cf, BlockState arg3_mc9cbb5aa786059cf
   ) {
      BlockState local5_1_mc9cbb5aa786059cf = arg0_mc9cbb5aa786059cf.getBlockState(arg2_mc9cbb5aa786059cf);
      BlockPos local6_2_mc9cbb5aa786059cf = arg2_mc9cbb5aa786059cf.above();
      ChunkGenerator local7_3_mc9cbb5aa786059cf = arg0_mc9cbb5aa786059cf.getChunkSource().getGenerator();
      Registry<ConfiguredFeature<?, ?>> local8_4_mc9cbb5aa786059cf = arg0_mc9cbb5aa786059cf.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE);
      if (local5_1_mc9cbb5aa786059cf.is(Blocks.CRIMSON_NYLIUM)) {
         this.place(
            local8_4_mc9cbb5aa786059cf,
            NetherFeatures.CRIMSON_FOREST_VEGETATION_BONEMEAL,
            arg0_mc9cbb5aa786059cf,
            local7_3_mc9cbb5aa786059cf,
            arg1_mc9cbb5aa786059cf,
            local6_2_mc9cbb5aa786059cf
         );
      } else if (local5_1_mc9cbb5aa786059cf.is(Blocks.WARPED_NYLIUM)) {
         this.place(
            local8_4_mc9cbb5aa786059cf,
            NetherFeatures.WARPED_FOREST_VEGETATION_BONEMEAL,
            arg0_mc9cbb5aa786059cf,
            local7_3_mc9cbb5aa786059cf,
            arg1_mc9cbb5aa786059cf,
            local6_2_mc9cbb5aa786059cf
         );
         this.place(
            local8_4_mc9cbb5aa786059cf,
            NetherFeatures.NETHER_SPROUTS_BONEMEAL,
            arg0_mc9cbb5aa786059cf,
            local7_3_mc9cbb5aa786059cf,
            arg1_mc9cbb5aa786059cf,
            local6_2_mc9cbb5aa786059cf
         );
         if (arg1_mc9cbb5aa786059cf.nextInt(8) == 0) {
            this.place(
               local8_4_mc9cbb5aa786059cf,
               NetherFeatures.TWISTING_VINES_BONEMEAL,
               arg0_mc9cbb5aa786059cf,
               local7_3_mc9cbb5aa786059cf,
               arg1_mc9cbb5aa786059cf,
               local6_2_mc9cbb5aa786059cf
            );
         }
      }
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m57f4cae825e55e8f, BlockPos arg1_m57f4cae825e55e8f, BlockState arg2_m57f4cae825e55e8f) {
      return arg0_m57f4cae825e55e8f.getBlockState(arg1_m57f4cae825e55e8f.above()).isAir();
   }

   @Override
   public MapCodec<NyliumBlock> codec() {
      return CODEC;
   }

   @Override
   public BonemealableBlock.Type getType() {
      return BonemealableBlock.Type.NEIGHBOR_SPREADER;
   }

   private void place(
      Registry<ConfiguredFeature<?, ?>> arg0_m1df66053e289ca1f,
      ResourceKey<ConfiguredFeature<?, ?>> arg1_m1df66053e289ca1f,
      ServerLevel arg2_m1df66053e289ca1f,
      ChunkGenerator arg3_m1df66053e289ca1f,
      RandomSource arg4_m1df66053e289ca1f,
      BlockPos arg5_m1df66053e289ca1f
   ) {
      arg0_m1df66053e289ca1f.get(arg1_m1df66053e289ca1f)
         .ifPresent(
            arg4_m62029d205e775148 -> arg4_m62029d205e775148.value()
               .place(arg2_m1df66053e289ca1f, arg3_m1df66053e289ca1f, arg4_m1df66053e289ca1f, arg5_m1df66053e289ca1f)
         );
   }
}

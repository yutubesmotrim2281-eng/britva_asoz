package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class GrassBlock extends SpreadingSnowyDirtBlock implements BonemealableBlock {
   public static final MapCodec<GrassBlock> CODEC = simpleCodec(GrassBlock::new);

   @Override
   public BonemealableBlock.Type getType() {
      return BonemealableBlock.Type.NEIGHBOR_SPREADER;
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_m8ed1d260eab325c3, RandomSource arg1_m8ed1d260eab325c3, BlockPos arg2_m8ed1d260eab325c3, BlockState arg3_m8ed1d260eab325c3
   ) {
      BlockPos local5_1_m8ed1d260eab325c3 = arg2_m8ed1d260eab325c3.above();
      BlockState local6_2_m8ed1d260eab325c3 = Blocks.SHORT_GRASS.defaultBlockState();
      Optional<Holder.Reference<PlacedFeature>> local7_3_m8ed1d260eab325c3 = arg0_m8ed1d260eab325c3.registryAccess()
         .lookupOrThrow(Registries.PLACED_FEATURE)
         .get(VegetationPlacements.GRASS_BONEMEAL);

      label51:
      for (int local8_4_m8ed1d260eab325c3 = 0; local8_4_m8ed1d260eab325c3 < 128; local8_4_m8ed1d260eab325c3++) {
         BlockPos local9_5_m8ed1d260eab325c3 = local5_1_m8ed1d260eab325c3;

         for (int local10_6_m8ed1d260eab325c3 = 0; local10_6_m8ed1d260eab325c3 < local8_4_m8ed1d260eab325c3 / 16; local10_6_m8ed1d260eab325c3++) {
            local9_5_m8ed1d260eab325c3 = local9_5_m8ed1d260eab325c3.offset(
               arg1_m8ed1d260eab325c3.nextInt(3) - 1,
               (arg1_m8ed1d260eab325c3.nextInt(3) - 1) * arg1_m8ed1d260eab325c3.nextInt(3) / 2,
               arg1_m8ed1d260eab325c3.nextInt(3) - 1
            );
            if (!arg0_m8ed1d260eab325c3.getBlockState(local9_5_m8ed1d260eab325c3.below()).is(this)
               || arg0_m8ed1d260eab325c3.getBlockState(local9_5_m8ed1d260eab325c3)
                  .isCollisionShapeFullBlock(arg0_m8ed1d260eab325c3, local9_5_m8ed1d260eab325c3)) {
               continue label51;
            }
         }

         BlockState local10_9_m8ed1d260eab325c3 = arg0_m8ed1d260eab325c3.getBlockState(local9_5_m8ed1d260eab325c3);
         if (local10_9_m8ed1d260eab325c3.is(local6_2_m8ed1d260eab325c3.getBlock()) && arg1_m8ed1d260eab325c3.nextInt(10) == 0) {
            BonemealableBlock local11_10_m8ed1d260eab325c3 = (BonemealableBlock)local6_2_m8ed1d260eab325c3.getBlock();
            if (local11_10_m8ed1d260eab325c3.isValidBonemealTarget(arg0_m8ed1d260eab325c3, local9_5_m8ed1d260eab325c3, local10_9_m8ed1d260eab325c3)) {
               local11_10_m8ed1d260eab325c3.performBonemeal(
                  arg0_m8ed1d260eab325c3, arg1_m8ed1d260eab325c3, local9_5_m8ed1d260eab325c3, local10_9_m8ed1d260eab325c3
               );
            }
         }

         if (local10_9_m8ed1d260eab325c3.isAir()) {
            Holder<PlacedFeature> local11_14_m8ed1d260eab325c3;
            if (arg1_m8ed1d260eab325c3.nextInt(8) == 0) {
               List<ConfiguredFeature<?, ?>> local12_12_m8ed1d260eab325c3 = arg0_m8ed1d260eab325c3.getBiome(local9_5_m8ed1d260eab325c3)
                  .value()
                  .getGenerationSettings()
                  .getFlowerFeatures();
               if (local12_12_m8ed1d260eab325c3.isEmpty()) {
                  continue;
               }

               local11_14_m8ed1d260eab325c3 = ((RandomPatchConfiguration)local12_12_m8ed1d260eab325c3.get(0).config()).feature();
            } else {
               if (!local7_3_m8ed1d260eab325c3.isPresent()) {
                  continue;
               }

               local11_14_m8ed1d260eab325c3 = local7_3_m8ed1d260eab325c3.get();
            }

            local11_14_m8ed1d260eab325c3.value()
               .place(arg0_m8ed1d260eab325c3, arg0_m8ed1d260eab325c3.getChunkSource().getGenerator(), arg1_m8ed1d260eab325c3, local9_5_m8ed1d260eab325c3);
         }
      }
   }

   @Override
   public MapCodec<GrassBlock> codec() {
      return CODEC;
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_mf9b07af326eafa42, RandomSource arg1_mf9b07af326eafa42, BlockPos arg2_mf9b07af326eafa42, BlockState arg3_mf9b07af326eafa42
   ) {
      return true;
   }

   public GrassBlock(BlockBehaviour.Properties arg0_m87735fe7e671099d) {
      super(arg0_m87735fe7e671099d);
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m192ef9ddfd1ff764, BlockPos arg1_m192ef9ddfd1ff764, BlockState arg2_m192ef9ddfd1ff764) {
      return arg0_m192ef9ddfd1ff764.getBlockState(arg1_m192ef9ddfd1ff764.above()).isAir();
   }
}

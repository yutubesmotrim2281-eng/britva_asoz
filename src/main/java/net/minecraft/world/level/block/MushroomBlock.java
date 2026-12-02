package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MushroomBlock extends BushBlock implements BonemealableBlock {
   public static final MapCodec<MushroomBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mbdb491ec386d7940 -> arg0_mbdb491ec386d7940.group(
            ResourceKey.codec(Registries.CONFIGURED_FEATURE).fieldOf("feature").forGetter(arg0_m64ba464f6c74c249 -> arg0_m64ba464f6c74c249.feature),
            propertiesCodec()
         )
         .apply(arg0_mbdb491ec386d7940, MushroomBlock::new)
   );
   protected static final float AABB_OFFSET = 3.0F;
   protected static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);
   private final ResourceKey<ConfiguredFeature<?, ?>> feature;

   @Override
   public boolean isBonemealSuccess(
      Level arg0_m1a65fbe6c1deae37, RandomSource arg1_m1a65fbe6c1deae37, BlockPos arg2_m1a65fbe6c1deae37, BlockState arg3_m1a65fbe6c1deae37
   ) {
      return arg1_m1a65fbe6c1deae37.nextFloat() < 0.4;
   }

   public MushroomBlock(ResourceKey<ConfiguredFeature<?, ?>> arg0_m47b12bdbfa7ae4c7, BlockBehaviour.Properties arg1_m47b12bdbfa7ae4c7) {
      super(arg1_m47b12bdbfa7ae4c7);
      this.feature = arg0_m47b12bdbfa7ae4c7;
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m296a212c7a360e05, LevelReader arg1_m296a212c7a360e05, BlockPos arg2_m296a212c7a360e05) {
      BlockPos local4_1_m296a212c7a360e05 = arg2_m296a212c7a360e05.below();
      BlockState local5_2_m296a212c7a360e05 = arg1_m296a212c7a360e05.getBlockState(local4_1_m296a212c7a360e05);
      return local5_2_m296a212c7a360e05.is(BlockTags.MUSHROOM_GROW_BLOCK)
         ? true
         : arg1_m296a212c7a360e05.getRawBrightness(arg2_m296a212c7a360e05, 0) < 13
            && this.mayPlaceOn(local5_2_m296a212c7a360e05, arg1_m296a212c7a360e05, local4_1_m296a212c7a360e05);
   }

   @Override
   public MapCodec<MushroomBlock> codec() {
      return CODEC;
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m9bd176c85ddf62ac, BlockPos arg1_m9bd176c85ddf62ac, BlockState arg2_m9bd176c85ddf62ac) {
      return true;
   }

   @Override
   protected boolean mayPlaceOn(BlockState arg0_m66d4e37d2cd6d155, BlockGetter arg1_m66d4e37d2cd6d155, BlockPos arg2_m66d4e37d2cd6d155) {
      return arg0_m66d4e37d2cd6d155.isSolidRender();
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m3e4914888224f374, BlockGetter arg1_m3e4914888224f374, BlockPos arg2_m3e4914888224f374, CollisionContext arg3_m3e4914888224f374
   ) {
      return SHAPE;
   }

   @Override
   protected void randomTick(
      BlockState arg0_m4f1f507269950bde, ServerLevel arg1_m4f1f507269950bde, BlockPos arg2_m4f1f507269950bde, RandomSource arg3_m4f1f507269950bde
   ) {
      if (arg3_m4f1f507269950bde.nextInt(25) == 0) {
         int local5_1_m4f1f507269950bde = 5;
         int local6_2_m4f1f507269950bde = 4;

         for (BlockPos local8_4_m4f1f507269950bde : BlockPos.betweenClosed(arg2_m4f1f507269950bde.offset(-4, -1, -4), arg2_m4f1f507269950bde.offset(4, 1, 4))) {
            if (arg1_m4f1f507269950bde.getBlockState(local8_4_m4f1f507269950bde).is(this)) {
               if (--local5_1_m4f1f507269950bde <= 0) {
                  return;
               }
            }
         }

         BlockPos local7_7_m4f1f507269950bde = arg2_m4f1f507269950bde.offset(
            arg3_m4f1f507269950bde.nextInt(3) - 1, arg3_m4f1f507269950bde.nextInt(2) - arg3_m4f1f507269950bde.nextInt(2), arg3_m4f1f507269950bde.nextInt(3) - 1
         );

         for (int local8_8_m4f1f507269950bde = 0; local8_8_m4f1f507269950bde < 4; local8_8_m4f1f507269950bde++) {
            if (arg1_m4f1f507269950bde.isEmptyBlock(local7_7_m4f1f507269950bde)
               && arg0_m4f1f507269950bde.canSurvive(arg1_m4f1f507269950bde, local7_7_m4f1f507269950bde)) {
               arg2_m4f1f507269950bde = local7_7_m4f1f507269950bde;
            }

            local7_7_m4f1f507269950bde = arg2_m4f1f507269950bde.offset(
               arg3_m4f1f507269950bde.nextInt(3) - 1,
               arg3_m4f1f507269950bde.nextInt(2) - arg3_m4f1f507269950bde.nextInt(2),
               arg3_m4f1f507269950bde.nextInt(3) - 1
            );
         }

         if (arg1_m4f1f507269950bde.isEmptyBlock(local7_7_m4f1f507269950bde)
            && arg0_m4f1f507269950bde.canSurvive(arg1_m4f1f507269950bde, local7_7_m4f1f507269950bde)) {
            arg1_m4f1f507269950bde.setBlock(local7_7_m4f1f507269950bde, arg0_m4f1f507269950bde, 2);
         }
      }
   }

   public boolean growMushroom(
      ServerLevel arg0_mffc3e59db10981ea, BlockPos arg1_mffc3e59db10981ea, BlockState arg2_mffc3e59db10981ea, RandomSource arg3_mffc3e59db10981ea
   ) {
      Optional<? extends Holder<ConfiguredFeature<?, ?>>> local5_1_mffc3e59db10981ea = arg0_mffc3e59db10981ea.registryAccess()
         .lookupOrThrow(Registries.CONFIGURED_FEATURE)
         .get(this.feature);
      if (local5_1_mffc3e59db10981ea.isEmpty()) {
         return false;
      }

      arg0_mffc3e59db10981ea.removeBlock(arg1_mffc3e59db10981ea, false);
      if (local5_1_mffc3e59db10981ea.get()
         .value()
         .place(arg0_mffc3e59db10981ea, arg0_mffc3e59db10981ea.getChunkSource().getGenerator(), arg3_mffc3e59db10981ea, arg1_mffc3e59db10981ea)) {
         return true;
      }

      arg0_mffc3e59db10981ea.setBlock(arg1_mffc3e59db10981ea, arg2_mffc3e59db10981ea, 3);
      return false;
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_m831335da99ea92b3, RandomSource arg1_m831335da99ea92b3, BlockPos arg2_m831335da99ea92b3, BlockState arg3_m831335da99ea92b3
   ) {
      this.growMushroom(arg0_m831335da99ea92b3, arg2_m831335da99ea92b3, arg3_m831335da99ea92b3, arg1_m831335da99ea92b3);
   }
}

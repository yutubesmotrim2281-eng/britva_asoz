package net.minecraft.world.level.block;

import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class StemBlock extends BushBlock implements BonemealableBlock {
   public static final MapCodec<StemBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mdd615463e5ea11da -> arg0_mdd615463e5ea11da.group(
            ResourceKey.codec(Registries.BLOCK).fieldOf("fruit").forGetter(arg0_m3641dc7fff579d4a -> arg0_m3641dc7fff579d4a.fruit),
            ResourceKey.codec(Registries.BLOCK).fieldOf("attached_stem").forGetter(arg0_m079dd907aab03b80 -> arg0_m079dd907aab03b80.attachedStem),
            ResourceKey.codec(Registries.ITEM).fieldOf("seed").forGetter(arg0_m403159f49708f172 -> arg0_m403159f49708f172.seed),
            propertiesCodec()
         )
         .apply(arg0_mdd615463e5ea11da, StemBlock::new)
   );
   public static final int MAX_AGE = 7;
   public static final IntegerProperty AGE = BlockStateProperties.AGE_7;
   protected static final float AABB_OFFSET = 1.0F;
   protected static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[]{
      Block.box(7.0, 0.0, 7.0, 9.0, 2.0, 9.0),
      Block.box(7.0, 0.0, 7.0, 9.0, 4.0, 9.0),
      Block.box(7.0, 0.0, 7.0, 9.0, 6.0, 9.0),
      Block.box(7.0, 0.0, 7.0, 9.0, 8.0, 9.0),
      Block.box(7.0, 0.0, 7.0, 9.0, 10.0, 9.0),
      Block.box(7.0, 0.0, 7.0, 9.0, 12.0, 9.0),
      Block.box(7.0, 0.0, 7.0, 9.0, 14.0, 9.0),
      Block.box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)
   };
   private final ResourceKey<Block> fruit;
   private final ResourceKey<Block> attachedStem;
   private final ResourceKey<Item> seed;

   @Override
   protected boolean mayPlaceOn(BlockState arg0_m5ef2cecfbd2dac84, BlockGetter arg1_m5ef2cecfbd2dac84, BlockPos arg2_m5ef2cecfbd2dac84) {
      return arg0_m5ef2cecfbd2dac84.is(Blocks.FARMLAND);
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m56ab495a86794397, BlockPos arg1_m56ab495a86794397, BlockState arg2_m56ab495a86794397) {
      return arg2_m56ab495a86794397.getValue(AGE) != 7;
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_m9b45c6ddf7ccfe81, RandomSource arg1_m9b45c6ddf7ccfe81, BlockPos arg2_m9b45c6ddf7ccfe81, BlockState arg3_m9b45c6ddf7ccfe81
   ) {
      return true;
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_mdfec372684305c71, BlockPos arg1_mdfec372684305c71, BlockState arg2_mdfec372684305c71, boolean arg3_mdfec372684305c71
   ) {
      return new ItemStack(DataFixUtils.orElse(arg0_mdfec372684305c71.registryAccess().lookupOrThrow(Registries.ITEM).getOptional(this.seed), this));
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_md3171f1b433dfd1c, BlockGetter arg1_md3171f1b433dfd1c, BlockPos arg2_md3171f1b433dfd1c, CollisionContext arg3_md3171f1b433dfd1c
   ) {
      return SHAPE_BY_AGE[arg0_md3171f1b433dfd1c.getValue(AGE)];
   }

   protected StemBlock(
      ResourceKey<Block> arg0_m908449dd206e4bae,
      ResourceKey<Block> arg1_m908449dd206e4bae,
      ResourceKey<Item> arg2_m908449dd206e4bae,
      BlockBehaviour.Properties arg3_m908449dd206e4bae
   ) {
      super(arg3_m908449dd206e4bae);
      this.fruit = arg0_m908449dd206e4bae;
      this.attachedStem = arg1_m908449dd206e4bae;
      this.seed = arg2_m908449dd206e4bae;
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_m9934b4950ba2a733, RandomSource arg1_m9934b4950ba2a733, BlockPos arg2_m9934b4950ba2a733, BlockState arg3_m9934b4950ba2a733
   ) {
      int local5_1_m9934b4950ba2a733 = Math.min(7, arg3_m9934b4950ba2a733.getValue(AGE) + Mth.nextInt(arg0_m9934b4950ba2a733.random, 2, 5));
      BlockState local6_2_m9934b4950ba2a733 = arg3_m9934b4950ba2a733.setValue(AGE, local5_1_m9934b4950ba2a733);
      arg0_m9934b4950ba2a733.setBlock(arg2_m9934b4950ba2a733, local6_2_m9934b4950ba2a733, 2);
      if (local5_1_m9934b4950ba2a733 == 7) {
         local6_2_m9934b4950ba2a733.randomTick(arg0_m9934b4950ba2a733, arg2_m9934b4950ba2a733, arg0_m9934b4950ba2a733.random);
      }
   }

   @Override
   public MapCodec<StemBlock> codec() {
      return CODEC;
   }

   @Override
   protected void randomTick(
      BlockState arg0_m5293ede0901f3529, ServerLevel arg1_m5293ede0901f3529, BlockPos arg2_m5293ede0901f3529, RandomSource arg3_m5293ede0901f3529
   ) {
      if (arg1_m5293ede0901f3529.getRawBrightness(arg2_m5293ede0901f3529, 0) >= 9) {
         float local5_1_m5293ede0901f3529 = CropBlock.getGrowthSpeed(this, arg1_m5293ede0901f3529, arg2_m5293ede0901f3529);
         if (arg3_m5293ede0901f3529.nextInt((int)(25.0F / local5_1_m5293ede0901f3529) + 1) == 0) {
            int local6_2_m5293ede0901f3529 = arg0_m5293ede0901f3529.getValue(AGE);
            if (local6_2_m5293ede0901f3529 < 7) {
               arg0_m5293ede0901f3529 = arg0_m5293ede0901f3529.setValue(AGE, local6_2_m5293ede0901f3529 + 1);
               arg1_m5293ede0901f3529.setBlock(arg2_m5293ede0901f3529, arg0_m5293ede0901f3529, 2);
            } else {
               Direction local7_4_m5293ede0901f3529 = Direction.Plane.HORIZONTAL.getRandomDirection(arg3_m5293ede0901f3529);
               BlockPos local8_5_m5293ede0901f3529 = arg2_m5293ede0901f3529.relative(local7_4_m5293ede0901f3529);
               BlockState local9_6_m5293ede0901f3529 = arg1_m5293ede0901f3529.getBlockState(local8_5_m5293ede0901f3529.below());
               if (arg1_m5293ede0901f3529.getBlockState(local8_5_m5293ede0901f3529).isAir()
                  && (local9_6_m5293ede0901f3529.is(Blocks.FARMLAND) || local9_6_m5293ede0901f3529.is(BlockTags.DIRT))) {
                  Registry<Block> local10_8_m5293ede0901f3529 = arg1_m5293ede0901f3529.registryAccess().lookupOrThrow(Registries.BLOCK);
                  Optional<Block> local11_9_m5293ede0901f3529 = local10_8_m5293ede0901f3529.getOptional(this.fruit);
                  Optional<Block> local12_10_m5293ede0901f3529 = local10_8_m5293ede0901f3529.getOptional(this.attachedStem);
                  if (local11_9_m5293ede0901f3529.isPresent() && local12_10_m5293ede0901f3529.isPresent()) {
                     arg1_m5293ede0901f3529.setBlockAndUpdate(local8_5_m5293ede0901f3529, local11_9_m5293ede0901f3529.get().defaultBlockState());
                     arg1_m5293ede0901f3529.setBlockAndUpdate(
                        arg2_m5293ede0901f3529,
                        local12_10_m5293ede0901f3529.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, local7_4_m5293ede0901f3529)
                     );
                  }
               }
            }
         }
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m69396264c181e7a3) {
      arg0_m69396264c181e7a3.add(AGE);
   }
}

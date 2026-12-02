package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CropBlock extends BushBlock implements BonemealableBlock {
   public static final MapCodec<CropBlock> CODEC = simpleCodec(CropBlock::new);
   public static final int MAX_AGE = 7;
   public static final IntegerProperty AGE = BlockStateProperties.AGE_7;
   private static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[]{
      Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)
   };

   public int getMaxAge() {
      return 7;
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m103944e18a668e55, LevelReader arg1_m103944e18a668e55, BlockPos arg2_m103944e18a668e55) {
      return hasSufficientLight(arg1_m103944e18a668e55, arg2_m103944e18a668e55)
         && super.canSurvive(arg0_m103944e18a668e55, arg1_m103944e18a668e55, arg2_m103944e18a668e55);
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_ma3555dbf7ee02d02, BlockPos arg1_ma3555dbf7ee02d02, BlockState arg2_ma3555dbf7ee02d02, boolean arg3_ma3555dbf7ee02d02
   ) {
      return new ItemStack(this.getBaseSeedId());
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_m03ba689fd2d3fb3f, RandomSource arg1_m03ba689fd2d3fb3f, BlockPos arg2_m03ba689fd2d3fb3f, BlockState arg3_m03ba689fd2d3fb3f
   ) {
      this.growCrops(arg0_m03ba689fd2d3fb3f, arg2_m03ba689fd2d3fb3f, arg3_m03ba689fd2d3fb3f);
   }

   @Override
   public MapCodec<? extends CropBlock> codec() {
      return CODEC;
   }

   protected int getBonemealAgeIncrease(Level arg0_m7fe65c7394796ffa) {
      return Mth.nextInt(arg0_m7fe65c7394796ffa.random, 2, 5);
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_mea18707a9bb49c3c, BlockPos arg1_mea18707a9bb49c3c, BlockState arg2_mea18707a9bb49c3c) {
      return !this.isMaxAge(arg2_mea18707a9bb49c3c);
   }

   public final boolean isMaxAge(BlockState arg0_m95314869a06d60ae) {
      return this.getAge(arg0_m95314869a06d60ae) >= this.getMaxAge();
   }

   protected IntegerProperty getAgeProperty() {
      return AGE;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m84c84c956f4be32b, BlockGetter arg1_m84c84c956f4be32b, BlockPos arg2_m84c84c956f4be32b, CollisionContext arg3_m84c84c956f4be32b
   ) {
      return SHAPE_BY_AGE[this.getAge(arg0_m84c84c956f4be32b)];
   }

   protected CropBlock(BlockBehaviour.Properties arg0_m08415de3587ae0d2) {
      super(arg0_m08415de3587ae0d2);
      this.registerDefaultState(this.stateDefinition.any().setValue(this.getAgeProperty(), 0));
   }

   protected static float getGrowthSpeed(Block arg0_meeed2d986f24bb78, BlockGetter arg1_meeed2d986f24bb78, BlockPos arg2_meeed2d986f24bb78) {
      float local3_1_meeed2d986f24bb78 = 1.0F;
      BlockPos local4_2_meeed2d986f24bb78 = arg2_meeed2d986f24bb78.below();

      for (int local5_3_meeed2d986f24bb78 = -1; local5_3_meeed2d986f24bb78 <= 1; local5_3_meeed2d986f24bb78++) {
         for (int local6_4_meeed2d986f24bb78 = -1; local6_4_meeed2d986f24bb78 <= 1; local6_4_meeed2d986f24bb78++) {
            float local7_5_meeed2d986f24bb78 = 0.0F;
            BlockState local8_6_meeed2d986f24bb78 = arg1_meeed2d986f24bb78.getBlockState(
               local4_2_meeed2d986f24bb78.offset(local5_3_meeed2d986f24bb78, 0, local6_4_meeed2d986f24bb78)
            );
            if (local8_6_meeed2d986f24bb78.is(Blocks.FARMLAND)) {
               local7_5_meeed2d986f24bb78 = 1.0F;
               if (local8_6_meeed2d986f24bb78.getValue(FarmBlock.MOISTURE) > 0) {
                  local7_5_meeed2d986f24bb78 = 3.0F;
               }
            }

            if (local5_3_meeed2d986f24bb78 != 0 || local6_4_meeed2d986f24bb78 != 0) {
               local7_5_meeed2d986f24bb78 /= 4.0F;
            }

            local3_1_meeed2d986f24bb78 += local7_5_meeed2d986f24bb78;
         }
      }

      BlockPos local5_13_meeed2d986f24bb78 = arg2_meeed2d986f24bb78.north();
      BlockPos local6_14_meeed2d986f24bb78 = arg2_meeed2d986f24bb78.south();
      BlockPos local7_15_meeed2d986f24bb78 = arg2_meeed2d986f24bb78.west();
      BlockPos local8_16_meeed2d986f24bb78 = arg2_meeed2d986f24bb78.east();
      boolean local9_20_meeed2d986f24bb78 = arg1_meeed2d986f24bb78.getBlockState(local7_15_meeed2d986f24bb78).is(arg0_meeed2d986f24bb78)
         || arg1_meeed2d986f24bb78.getBlockState(local8_16_meeed2d986f24bb78).is(arg0_meeed2d986f24bb78);
      boolean local10_24_meeed2d986f24bb78 = arg1_meeed2d986f24bb78.getBlockState(local5_13_meeed2d986f24bb78).is(arg0_meeed2d986f24bb78)
         || arg1_meeed2d986f24bb78.getBlockState(local6_14_meeed2d986f24bb78).is(arg0_meeed2d986f24bb78);
      if (local9_20_meeed2d986f24bb78 && local10_24_meeed2d986f24bb78) {
         local3_1_meeed2d986f24bb78 /= 2.0F;
      } else {
         boolean local11_29_meeed2d986f24bb78 = arg1_meeed2d986f24bb78.getBlockState(local7_15_meeed2d986f24bb78.north()).is(arg0_meeed2d986f24bb78)
            || arg1_meeed2d986f24bb78.getBlockState(local8_16_meeed2d986f24bb78.north()).is(arg0_meeed2d986f24bb78)
            || arg1_meeed2d986f24bb78.getBlockState(local8_16_meeed2d986f24bb78.south()).is(arg0_meeed2d986f24bb78)
            || arg1_meeed2d986f24bb78.getBlockState(local7_15_meeed2d986f24bb78.south()).is(arg0_meeed2d986f24bb78);
         if (local11_29_meeed2d986f24bb78) {
            local3_1_meeed2d986f24bb78 /= 2.0F;
         }
      }

      return local3_1_meeed2d986f24bb78;
   }

   @Override
   protected void randomTick(
      BlockState arg0_m7ca00b9985c0866a, ServerLevel arg1_m7ca00b9985c0866a, BlockPos arg2_m7ca00b9985c0866a, RandomSource arg3_m7ca00b9985c0866a
   ) {
      if (arg1_m7ca00b9985c0866a.getRawBrightness(arg2_m7ca00b9985c0866a, 0) >= 9) {
         int local5_1_m7ca00b9985c0866a = this.getAge(arg0_m7ca00b9985c0866a);
         if (local5_1_m7ca00b9985c0866a < this.getMaxAge()) {
            float local6_2_m7ca00b9985c0866a = getGrowthSpeed(this, arg1_m7ca00b9985c0866a, arg2_m7ca00b9985c0866a);
            if (arg3_m7ca00b9985c0866a.nextInt((int)(25.0F / local6_2_m7ca00b9985c0866a) + 1) == 0) {
               arg1_m7ca00b9985c0866a.setBlock(arg2_m7ca00b9985c0866a, this.getStateForAge(local5_1_m7ca00b9985c0866a + 1), 2);
            }
         }
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m5cb1a56b8070b9b2) {
      arg0_m5cb1a56b8070b9b2.add(AGE);
   }

   public BlockState getStateForAge(int arg0_m4e07262ceabdc798) {
      return this.defaultBlockState().setValue(this.getAgeProperty(), arg0_m4e07262ceabdc798);
   }

   public void growCrops(Level arg0_m49175fe2e7f9eec3, BlockPos arg1_m49175fe2e7f9eec3, BlockState arg2_m49175fe2e7f9eec3) {
      int local4_1_m49175fe2e7f9eec3 = this.getAge(arg2_m49175fe2e7f9eec3) + this.getBonemealAgeIncrease(arg0_m49175fe2e7f9eec3);
      int local5_2_m49175fe2e7f9eec3 = this.getMaxAge();
      if (local4_1_m49175fe2e7f9eec3 > local5_2_m49175fe2e7f9eec3) {
         local4_1_m49175fe2e7f9eec3 = local5_2_m49175fe2e7f9eec3;
      }

      arg0_m49175fe2e7f9eec3.setBlock(arg1_m49175fe2e7f9eec3, this.getStateForAge(local4_1_m49175fe2e7f9eec3), 2);
   }

   @Override
   protected void entityInside(BlockState arg0_md5446bad3a5800af, Level arg1_md5446bad3a5800af, BlockPos arg2_md5446bad3a5800af, Entity arg3_md5446bad3a5800af) {
      if (arg1_md5446bad3a5800af instanceof ServerLevel local5_1_md5446bad3a5800af
         && arg3_md5446bad3a5800af instanceof Ravager
         && local5_1_md5446bad3a5800af.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
         local5_1_md5446bad3a5800af.destroyBlock(arg2_md5446bad3a5800af, true, arg3_md5446bad3a5800af);
      }

      super.entityInside(arg0_md5446bad3a5800af, arg1_md5446bad3a5800af, arg2_md5446bad3a5800af, arg3_md5446bad3a5800af);
   }

   @Override
   protected boolean mayPlaceOn(BlockState arg0_md582c7a6cc54ae13, BlockGetter arg1_md582c7a6cc54ae13, BlockPos arg2_md582c7a6cc54ae13) {
      return arg0_md582c7a6cc54ae13.is(Blocks.FARMLAND);
   }

   @Override
   protected boolean isRandomlyTicking(BlockState arg0_m3f1c27cf2b0452c9) {
      return !this.isMaxAge(arg0_m3f1c27cf2b0452c9);
   }

   protected static boolean hasSufficientLight(LevelReader arg0_m7bd9df83a1916242, BlockPos arg1_m7bd9df83a1916242) {
      return arg0_m7bd9df83a1916242.getRawBrightness(arg1_m7bd9df83a1916242, 0) >= 8;
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_m8aca880a919f029a, RandomSource arg1_m8aca880a919f029a, BlockPos arg2_m8aca880a919f029a, BlockState arg3_m8aca880a919f029a
   ) {
      return true;
   }

   protected ItemLike getBaseSeedId() {
      return Items.WHEAT_SEEDS;
   }

   public int getAge(BlockState arg0_m721d4c5cdb3329b8) {
      return arg0_m721d4c5cdb3329b8.getValue(this.getAgeProperty());
   }
}

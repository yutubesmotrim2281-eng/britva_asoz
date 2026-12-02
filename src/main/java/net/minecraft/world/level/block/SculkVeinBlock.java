package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Collection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class SculkVeinBlock extends MultifaceSpreadeableBlock implements SculkBehaviour {
   public static final MapCodec<SculkVeinBlock> CODEC = simpleCodec(SculkVeinBlock::new);
   private final MultifaceSpreader veinSpreader = new MultifaceSpreader(new SculkVeinBlock.SculkVeinSpreaderConfig(MultifaceSpreader.DEFAULT_SPREAD_ORDER));
   private final MultifaceSpreader sameSpaceSpreader = new MultifaceSpreader(
      new SculkVeinBlock.SculkVeinSpreaderConfig(MultifaceSpreader.SpreadType.SAME_POSITION)
   );

   @Override
   public MapCodec<SculkVeinBlock> codec() {
      return CODEC;
   }

   public SculkVeinBlock(BlockBehaviour.Properties arg0_m39a55822501466b0) {
      super(arg0_m39a55822501466b0);
   }

   @Override
   public int attemptUseCharge(
      SculkSpreader.ChargeCursor arg0_mfcd3b594b408da83,
      LevelAccessor arg1_mfcd3b594b408da83,
      BlockPos arg2_mfcd3b594b408da83,
      RandomSource arg3_mfcd3b594b408da83,
      SculkSpreader arg4_mfcd3b594b408da83,
      boolean arg5_mfcd3b594b408da83
   ) {
      if (arg5_mfcd3b594b408da83
         && this.attemptPlaceSculk(arg4_mfcd3b594b408da83, arg1_mfcd3b594b408da83, arg0_mfcd3b594b408da83.getPos(), arg3_mfcd3b594b408da83)) {
         return arg0_mfcd3b594b408da83.getCharge() - 1;
      } else {
         return arg3_mfcd3b594b408da83.nextInt(arg4_mfcd3b594b408da83.chargeDecayRate()) == 0
            ? Mth.floor(arg0_mfcd3b594b408da83.getCharge() * 0.5F)
            : arg0_mfcd3b594b408da83.getCharge();
      }
   }

   @Override
   public void onDischarged(
      LevelAccessor arg0_m05258b2780f85ba7, BlockState arg1_m05258b2780f85ba7, BlockPos arg2_m05258b2780f85ba7, RandomSource arg3_m05258b2780f85ba7
   ) {
      if (arg1_m05258b2780f85ba7.is(this)) {
         for (Direction local8_2_m05258b2780f85ba7 : DIRECTIONS) {
            BooleanProperty local9_3_m05258b2780f85ba7 = getFaceProperty(local8_2_m05258b2780f85ba7);
            if (arg1_m05258b2780f85ba7.getValue(local9_3_m05258b2780f85ba7)
               && arg0_m05258b2780f85ba7.getBlockState(arg2_m05258b2780f85ba7.relative(local8_2_m05258b2780f85ba7)).is(Blocks.SCULK)) {
               arg1_m05258b2780f85ba7 = arg1_m05258b2780f85ba7.setValue(local9_3_m05258b2780f85ba7, false);
            }
         }

         if (!hasAnyFace(arg1_m05258b2780f85ba7)) {
            FluidState local5_6_m05258b2780f85ba7 = arg0_m05258b2780f85ba7.getFluidState(arg2_m05258b2780f85ba7);
            arg1_m05258b2780f85ba7 = (local5_6_m05258b2780f85ba7.isEmpty() ? Blocks.AIR : Blocks.WATER).defaultBlockState();
         }

         arg0_m05258b2780f85ba7.setBlock(arg2_m05258b2780f85ba7, arg1_m05258b2780f85ba7, 3);
         SculkBehaviour.super.onDischarged(arg0_m05258b2780f85ba7, arg1_m05258b2780f85ba7, arg2_m05258b2780f85ba7, arg3_m05258b2780f85ba7);
      }
   }

   public static boolean regrow(
      LevelAccessor arg0_m3747bf75fd2040ee, BlockPos arg1_m3747bf75fd2040ee, BlockState arg2_m3747bf75fd2040ee, Collection<Direction> arg3_m3747bf75fd2040ee
   ) {
      boolean local4_1_m3747bf75fd2040ee = false;
      BlockState local5_2_m3747bf75fd2040ee = Blocks.SCULK_VEIN.defaultBlockState();

      for (Direction local7_4_m3747bf75fd2040ee : arg3_m3747bf75fd2040ee) {
         if (canAttachTo(arg0_m3747bf75fd2040ee, arg1_m3747bf75fd2040ee, local7_4_m3747bf75fd2040ee)) {
            local5_2_m3747bf75fd2040ee = local5_2_m3747bf75fd2040ee.setValue(getFaceProperty(local7_4_m3747bf75fd2040ee), true);
            local4_1_m3747bf75fd2040ee = true;
         }
      }

      if (!local4_1_m3747bf75fd2040ee) {
         return false;
      }

      if (!arg2_m3747bf75fd2040ee.getFluidState().isEmpty()) {
         local5_2_m3747bf75fd2040ee = local5_2_m3747bf75fd2040ee.setValue(MultifaceBlock.WATERLOGGED, true);
      }

      arg0_m3747bf75fd2040ee.setBlock(arg1_m3747bf75fd2040ee, local5_2_m3747bf75fd2040ee, 3);
      return true;
   }

   public MultifaceSpreader getSameSpaceSpreader() {
      return this.sameSpaceSpreader;
   }

   public static boolean hasSubstrateAccess(LevelAccessor arg0_m786e9b7b45a4ff70, BlockState arg1_m786e9b7b45a4ff70, BlockPos arg2_m786e9b7b45a4ff70) {
      if (!arg1_m786e9b7b45a4ff70.is(Blocks.SCULK_VEIN)) {
         return false;
      }

      for (Direction local6_3_m786e9b7b45a4ff70 : DIRECTIONS) {
         if (hasFace(arg1_m786e9b7b45a4ff70, local6_3_m786e9b7b45a4ff70)
            && arg0_m786e9b7b45a4ff70.getBlockState(arg2_m786e9b7b45a4ff70.relative(local6_3_m786e9b7b45a4ff70)).is(BlockTags.SCULK_REPLACEABLE)) {
            return true;
         }
      }

      return false;
   }

   private boolean attemptPlaceSculk(
      SculkSpreader arg0_m78eca77b7d84f360, LevelAccessor arg1_m78eca77b7d84f360, BlockPos arg2_m78eca77b7d84f360, RandomSource arg3_m78eca77b7d84f360
   ) {
      BlockState local5_1_m78eca77b7d84f360 = arg1_m78eca77b7d84f360.getBlockState(arg2_m78eca77b7d84f360);
      TagKey<Block> local6_2_m78eca77b7d84f360 = arg0_m78eca77b7d84f360.replaceableBlocks();

      for (Direction local8_4_m78eca77b7d84f360 : Direction.allShuffled(arg3_m78eca77b7d84f360)) {
         if (hasFace(local5_1_m78eca77b7d84f360, local8_4_m78eca77b7d84f360)) {
            BlockPos local9_5_m78eca77b7d84f360 = arg2_m78eca77b7d84f360.relative(local8_4_m78eca77b7d84f360);
            BlockState local10_6_m78eca77b7d84f360 = arg1_m78eca77b7d84f360.getBlockState(local9_5_m78eca77b7d84f360);
            if (local10_6_m78eca77b7d84f360.is(local6_2_m78eca77b7d84f360)) {
               BlockState local11_7_m78eca77b7d84f360 = Blocks.SCULK.defaultBlockState();
               arg1_m78eca77b7d84f360.setBlock(local9_5_m78eca77b7d84f360, local11_7_m78eca77b7d84f360, 3);
               Block.pushEntitiesUp(local10_6_m78eca77b7d84f360, local11_7_m78eca77b7d84f360, arg1_m78eca77b7d84f360, local9_5_m78eca77b7d84f360);
               arg1_m78eca77b7d84f360.playSound(null, local9_5_m78eca77b7d84f360, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 1.0F, 1.0F);
               this.veinSpreader
                  .spreadAll(local11_7_m78eca77b7d84f360, arg1_m78eca77b7d84f360, local9_5_m78eca77b7d84f360, arg0_m78eca77b7d84f360.isWorldGeneration());
               Direction local12_8_m78eca77b7d84f360 = local8_4_m78eca77b7d84f360.getOpposite();

               for (Direction local16_10_m78eca77b7d84f360 : DIRECTIONS) {
                  if (local16_10_m78eca77b7d84f360 != local12_8_m78eca77b7d84f360) {
                     BlockPos local17_11_m78eca77b7d84f360 = local9_5_m78eca77b7d84f360.relative(local16_10_m78eca77b7d84f360);
                     BlockState local18_12_m78eca77b7d84f360 = arg1_m78eca77b7d84f360.getBlockState(local17_11_m78eca77b7d84f360);
                     if (local18_12_m78eca77b7d84f360.is(this)) {
                        this.onDischarged(arg1_m78eca77b7d84f360, local18_12_m78eca77b7d84f360, local17_11_m78eca77b7d84f360, arg3_m78eca77b7d84f360);
                     }
                  }
               }

               return true;
            }
         }
      }

      return false;
   }

   @Override
   public MultifaceSpreader getSpreader() {
      return this.veinSpreader;
   }

   class SculkVeinSpreaderConfig extends MultifaceSpreader.DefaultSpreaderConfig {
      private final MultifaceSpreader.SpreadType[] spreadTypes;

      public SculkVeinSpreaderConfig(MultifaceSpreader.SpreadType... var2) {
         super(SculkVeinBlock.this);
         this.spreadTypes = var2;
      }

      @Override
      public boolean stateCanBeReplaced(BlockGetter var1, BlockPos var2, BlockPos var3, Direction var4, BlockState var5) {
         BlockState var6 = var1.getBlockState(var3.relative(var4));
         if (!var6.is(Blocks.SCULK) && !var6.is(Blocks.SCULK_CATALYST) && !var6.is(Blocks.MOVING_PISTON)) {
            if (var2.distManhattan(var3) == 2) {
               BlockPos var7 = var2.relative(var4.getOpposite());
               if (var1.getBlockState(var7).isFaceSturdy(var1, var7, var4)) {
                  return false;
               }
            }

            FluidState var8 = var5.getFluidState();
            if (!var8.isEmpty() && !var8.is(Fluids.WATER)) {
               return false;
            } else {
               return var5.is(BlockTags.FIRE) ? false : var5.canBeReplaced() || super.stateCanBeReplaced(var1, var2, var3, var4, var5);
            }
         } else {
            return false;
         }
      }

      @Override
      public boolean isOtherBlockValidAsSource(BlockState var1) {
         return !var1.is(Blocks.SCULK_VEIN);
      }

      @Override
      public MultifaceSpreader.SpreadType[] getSpreadTypes() {
         return this.spreadTypes;
      }
   }
}

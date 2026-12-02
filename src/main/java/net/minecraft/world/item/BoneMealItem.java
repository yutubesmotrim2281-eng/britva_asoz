package net.minecraft.world.item;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class BoneMealItem extends Item {
   public static final int GRASS_SPREAD_WIDTH = 3;
   public static final int GRASS_SPREAD_HEIGHT = 1;
   public static final int GRASS_COUNT_MULTIPLIER = 3;

   public static boolean growCrop(ItemStack arg0_m86f62a1a4ee79dbd, Level arg1_m86f62a1a4ee79dbd, BlockPos arg2_m86f62a1a4ee79dbd) {
      BlockState local3_1_m86f62a1a4ee79dbd = arg1_m86f62a1a4ee79dbd.getBlockState(arg2_m86f62a1a4ee79dbd);
      if (local3_1_m86f62a1a4ee79dbd.getBlock() instanceof BonemealableBlock local4_2_m86f62a1a4ee79dbd
         && local4_2_m86f62a1a4ee79dbd.isValidBonemealTarget(arg1_m86f62a1a4ee79dbd, arg2_m86f62a1a4ee79dbd, local3_1_m86f62a1a4ee79dbd)) {
         if (arg1_m86f62a1a4ee79dbd instanceof ServerLevel) {
            if (local4_2_m86f62a1a4ee79dbd.isBonemealSuccess(
               arg1_m86f62a1a4ee79dbd, arg1_m86f62a1a4ee79dbd.random, arg2_m86f62a1a4ee79dbd, local3_1_m86f62a1a4ee79dbd
            )) {
               local4_2_m86f62a1a4ee79dbd.performBonemeal(
                  (ServerLevel)arg1_m86f62a1a4ee79dbd, arg1_m86f62a1a4ee79dbd.random, arg2_m86f62a1a4ee79dbd, local3_1_m86f62a1a4ee79dbd
               );
            }

            arg0_m86f62a1a4ee79dbd.shrink(1);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public InteractionResult useOn(UseOnContext arg0_m8e7fd9dff03b1ec1) {
      Level local2_1_m8e7fd9dff03b1ec1 = arg0_m8e7fd9dff03b1ec1.getLevel();
      BlockPos local3_2_m8e7fd9dff03b1ec1 = arg0_m8e7fd9dff03b1ec1.getClickedPos();
      BlockPos local4_3_m8e7fd9dff03b1ec1 = local3_2_m8e7fd9dff03b1ec1.relative(arg0_m8e7fd9dff03b1ec1.getClickedFace());
      if (growCrop(arg0_m8e7fd9dff03b1ec1.getItemInHand(), local2_1_m8e7fd9dff03b1ec1, local3_2_m8e7fd9dff03b1ec1)) {
         if (!local2_1_m8e7fd9dff03b1ec1.isClientSide) {
            arg0_m8e7fd9dff03b1ec1.getPlayer().gameEvent(GameEvent.ITEM_INTERACT_FINISH);
            local2_1_m8e7fd9dff03b1ec1.levelEvent(1505, local3_2_m8e7fd9dff03b1ec1, 15);
         }

         return InteractionResult.SUCCESS;
      } else {
         BlockState local5_6_m8e7fd9dff03b1ec1 = local2_1_m8e7fd9dff03b1ec1.getBlockState(local3_2_m8e7fd9dff03b1ec1);
         boolean local6_7_m8e7fd9dff03b1ec1 = local5_6_m8e7fd9dff03b1ec1.isFaceSturdy(
            local2_1_m8e7fd9dff03b1ec1, local3_2_m8e7fd9dff03b1ec1, arg0_m8e7fd9dff03b1ec1.getClickedFace()
         );
         if (local6_7_m8e7fd9dff03b1ec1
            && growWaterPlant(
               arg0_m8e7fd9dff03b1ec1.getItemInHand(), local2_1_m8e7fd9dff03b1ec1, local4_3_m8e7fd9dff03b1ec1, arg0_m8e7fd9dff03b1ec1.getClickedFace()
            )) {
            if (!local2_1_m8e7fd9dff03b1ec1.isClientSide) {
               arg0_m8e7fd9dff03b1ec1.getPlayer().gameEvent(GameEvent.ITEM_INTERACT_FINISH);
               local2_1_m8e7fd9dff03b1ec1.levelEvent(1505, local4_3_m8e7fd9dff03b1ec1, 15);
            }

            return InteractionResult.SUCCESS;
         } else {
            return InteractionResult.PASS;
         }
      }
   }

   public static void addGrowthParticles(LevelAccessor arg0_m9527d05ab4857619, BlockPos arg1_m9527d05ab4857619, int arg2_m9527d05ab4857619) {
      BlockState local3_1_m9527d05ab4857619 = arg0_m9527d05ab4857619.getBlockState(arg1_m9527d05ab4857619);
      if (local3_1_m9527d05ab4857619.getBlock() instanceof BonemealableBlock local4_2_m9527d05ab4857619) {
         BlockPos local5_3_m9527d05ab4857619 = local4_2_m9527d05ab4857619.getParticlePos(arg1_m9527d05ab4857619);
         switch (local4_2_m9527d05ab4857619.getType()) {
            case NEIGHBOR_SPREADER:
               ParticleUtils.spawnParticles(
                  arg0_m9527d05ab4857619, local5_3_m9527d05ab4857619, arg2_m9527d05ab4857619 * 3, 3.0, 1.0, false, ParticleTypes.HAPPY_VILLAGER
               );
               break;
            case GROWER:
               ParticleUtils.spawnParticleInBlock(arg0_m9527d05ab4857619, local5_3_m9527d05ab4857619, arg2_m9527d05ab4857619, ParticleTypes.HAPPY_VILLAGER);
         }
      } else if (local3_1_m9527d05ab4857619.is(Blocks.WATER)) {
         ParticleUtils.spawnParticles(arg0_m9527d05ab4857619, arg1_m9527d05ab4857619, arg2_m9527d05ab4857619 * 3, 3.0, 1.0, false, ParticleTypes.HAPPY_VILLAGER);
      }
   }

   public static boolean growWaterPlant(
      ItemStack arg0_m6b208ad05bc1b9df, Level arg1_m6b208ad05bc1b9df, BlockPos arg2_m6b208ad05bc1b9df, @Nullable Direction arg3_m6b208ad05bc1b9df
   ) {
      if (arg1_m6b208ad05bc1b9df.getBlockState(arg2_m6b208ad05bc1b9df).is(Blocks.WATER)
         && arg1_m6b208ad05bc1b9df.getFluidState(arg2_m6b208ad05bc1b9df).getAmount() == 8) {
         if (!(arg1_m6b208ad05bc1b9df instanceof ServerLevel)) {
            return true;
         }

         RandomSource local4_2_m6b208ad05bc1b9df = arg1_m6b208ad05bc1b9df.getRandom();

         label79:
         for (int local5_3_m6b208ad05bc1b9df = 0; local5_3_m6b208ad05bc1b9df < 128; local5_3_m6b208ad05bc1b9df++) {
            BlockPos local6_4_m6b208ad05bc1b9df = arg2_m6b208ad05bc1b9df;
            BlockState local7_5_m6b208ad05bc1b9df = Blocks.SEAGRASS.defaultBlockState();

            for (int local8_6_m6b208ad05bc1b9df = 0; local8_6_m6b208ad05bc1b9df < local5_3_m6b208ad05bc1b9df / 16; local8_6_m6b208ad05bc1b9df++) {
               local6_4_m6b208ad05bc1b9df = local6_4_m6b208ad05bc1b9df.offset(
                  local4_2_m6b208ad05bc1b9df.nextInt(3) - 1,
                  (local4_2_m6b208ad05bc1b9df.nextInt(3) - 1) * local4_2_m6b208ad05bc1b9df.nextInt(3) / 2,
                  local4_2_m6b208ad05bc1b9df.nextInt(3) - 1
               );
               if (arg1_m6b208ad05bc1b9df.getBlockState(local6_4_m6b208ad05bc1b9df)
                  .isCollisionShapeFullBlock(arg1_m6b208ad05bc1b9df, local6_4_m6b208ad05bc1b9df)) {
                  continue label79;
               }
            }

            Holder<Biome> local8_9_m6b208ad05bc1b9df = arg1_m6b208ad05bc1b9df.getBiome(local6_4_m6b208ad05bc1b9df);
            if (local8_9_m6b208ad05bc1b9df.is(BiomeTags.PRODUCES_CORALS_FROM_BONEMEAL)) {
               if (local5_3_m6b208ad05bc1b9df == 0 && arg3_m6b208ad05bc1b9df != null && arg3_m6b208ad05bc1b9df.getAxis().isHorizontal()) {
                  local7_5_m6b208ad05bc1b9df = BuiltInRegistries.BLOCK
                     .getRandomElementOf(BlockTags.WALL_CORALS, arg1_m6b208ad05bc1b9df.random)
                     .map(arg0_m41e2d0a984331c11 -> arg0_m41e2d0a984331c11.value().defaultBlockState())
                     .orElse(local7_5_m6b208ad05bc1b9df);
                  if (local7_5_m6b208ad05bc1b9df.hasProperty(BaseCoralWallFanBlock.FACING)) {
                     local7_5_m6b208ad05bc1b9df = local7_5_m6b208ad05bc1b9df.setValue(BaseCoralWallFanBlock.FACING, arg3_m6b208ad05bc1b9df);
                  }
               } else if (local4_2_m6b208ad05bc1b9df.nextInt(4) == 0) {
                  local7_5_m6b208ad05bc1b9df = BuiltInRegistries.BLOCK
                     .getRandomElementOf(BlockTags.UNDERWATER_BONEMEALS, arg1_m6b208ad05bc1b9df.random)
                     .map(arg0_m06aece341fdff052 -> arg0_m06aece341fdff052.value().defaultBlockState())
                     .orElse(local7_5_m6b208ad05bc1b9df);
               }
            }

            if (local7_5_m6b208ad05bc1b9df.is(BlockTags.WALL_CORALS, arg0_m4773cb0a19d11a6f -> arg0_m4773cb0a19d11a6f.hasProperty(BaseCoralWallFanBlock.FACING))
               )
             {
               for (int local9_12_m6b208ad05bc1b9df = 0;
                  !local7_5_m6b208ad05bc1b9df.canSurvive(arg1_m6b208ad05bc1b9df, local6_4_m6b208ad05bc1b9df) && local9_12_m6b208ad05bc1b9df < 4;
                  local9_12_m6b208ad05bc1b9df++
               ) {
                  local7_5_m6b208ad05bc1b9df = local7_5_m6b208ad05bc1b9df.setValue(
                     BaseCoralWallFanBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(local4_2_m6b208ad05bc1b9df)
                  );
               }
            }

            if (local7_5_m6b208ad05bc1b9df.canSurvive(arg1_m6b208ad05bc1b9df, local6_4_m6b208ad05bc1b9df)) {
               BlockState local9_14_m6b208ad05bc1b9df = arg1_m6b208ad05bc1b9df.getBlockState(local6_4_m6b208ad05bc1b9df);
               if (local9_14_m6b208ad05bc1b9df.is(Blocks.WATER) && arg1_m6b208ad05bc1b9df.getFluidState(local6_4_m6b208ad05bc1b9df).getAmount() == 8) {
                  arg1_m6b208ad05bc1b9df.setBlock(local6_4_m6b208ad05bc1b9df, local7_5_m6b208ad05bc1b9df, 3);
               } else if (local9_14_m6b208ad05bc1b9df.is(Blocks.SEAGRASS)
                  && ((BonemealableBlock)Blocks.SEAGRASS)
                     .isValidBonemealTarget(arg1_m6b208ad05bc1b9df, local6_4_m6b208ad05bc1b9df, local9_14_m6b208ad05bc1b9df)
                  && local4_2_m6b208ad05bc1b9df.nextInt(10) == 0) {
                  ((BonemealableBlock)Blocks.SEAGRASS)
                     .performBonemeal((ServerLevel)arg1_m6b208ad05bc1b9df, local4_2_m6b208ad05bc1b9df, local6_4_m6b208ad05bc1b9df, local9_14_m6b208ad05bc1b9df);
               }
            }
         }

         arg0_m6b208ad05bc1b9df.shrink(1);
         return true;
      } else {
         return false;
      }
   }

   public BoneMealItem(Item.Properties arg0_m28928171b433ddf8) {
      super(arg0_m28928171b433ddf8);
   }
}

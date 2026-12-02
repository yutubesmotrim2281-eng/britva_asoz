package net.minecraft.world.level.levelgen.feature;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import org.slf4j.Logger;

public class MonsterRoomFeature extends Feature<NoneFeatureConfiguration> {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final EntityType<?>[] MOBS = new EntityType[]{EntityType.SKELETON, EntityType.ZOMBIE, EntityType.ZOMBIE, EntityType.SPIDER};
   private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();

   private EntityType<?> randomEntityId(RandomSource arg0_mcff5aaa7efce5c68) {
      return Util.getRandom(MOBS, arg0_mcff5aaa7efce5c68);
   }

   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> arg0_m27830c2c906395a4) {
      Predicate<BlockState> local2_1_m27830c2c906395a4 = Feature.isReplaceable(BlockTags.FEATURES_CANNOT_REPLACE);
      BlockPos local3_2_m27830c2c906395a4 = arg0_m27830c2c906395a4.origin();
      RandomSource local4_3_m27830c2c906395a4 = arg0_m27830c2c906395a4.random();
      WorldGenLevel local5_4_m27830c2c906395a4 = arg0_m27830c2c906395a4.level();
      int local6_5_m27830c2c906395a4 = 3;
      int local7_6_m27830c2c906395a4 = local4_3_m27830c2c906395a4.nextInt(2) + 2;
      int local8_7_m27830c2c906395a4 = -local7_6_m27830c2c906395a4 - 1;
      int local9_8_m27830c2c906395a4 = local7_6_m27830c2c906395a4 + 1;
      int local10_9_m27830c2c906395a4 = -1;
      int local11_10_m27830c2c906395a4 = 4;
      int local12_11_m27830c2c906395a4 = local4_3_m27830c2c906395a4.nextInt(2) + 2;
      int local13_12_m27830c2c906395a4 = -local12_11_m27830c2c906395a4 - 1;
      int local14_13_m27830c2c906395a4 = local12_11_m27830c2c906395a4 + 1;
      int local15_14_m27830c2c906395a4 = 0;

      for (int local16_15_m27830c2c906395a4 = local8_7_m27830c2c906395a4;
         local16_15_m27830c2c906395a4 <= local9_8_m27830c2c906395a4;
         local16_15_m27830c2c906395a4++
      ) {
         for (int local17_16_m27830c2c906395a4 = -1; local17_16_m27830c2c906395a4 <= 4; local17_16_m27830c2c906395a4++) {
            for (int local18_17_m27830c2c906395a4 = local13_12_m27830c2c906395a4;
               local18_17_m27830c2c906395a4 <= local14_13_m27830c2c906395a4;
               local18_17_m27830c2c906395a4++
            ) {
               BlockPos local19_18_m27830c2c906395a4 = local3_2_m27830c2c906395a4.offset(
                  local16_15_m27830c2c906395a4, local17_16_m27830c2c906395a4, local18_17_m27830c2c906395a4
               );
               boolean local20_19_m27830c2c906395a4 = local5_4_m27830c2c906395a4.getBlockState(local19_18_m27830c2c906395a4).isSolid();
               if (local17_16_m27830c2c906395a4 == -1 && !local20_19_m27830c2c906395a4) {
                  return false;
               }

               if (local17_16_m27830c2c906395a4 == 4 && !local20_19_m27830c2c906395a4) {
                  return false;
               }

               if ((
                     local16_15_m27830c2c906395a4 == local8_7_m27830c2c906395a4
                        || local16_15_m27830c2c906395a4 == local9_8_m27830c2c906395a4
                        || local18_17_m27830c2c906395a4 == local13_12_m27830c2c906395a4
                        || local18_17_m27830c2c906395a4 == local14_13_m27830c2c906395a4
                  )
                  && local17_16_m27830c2c906395a4 == 0
                  && local5_4_m27830c2c906395a4.isEmptyBlock(local19_18_m27830c2c906395a4)
                  && local5_4_m27830c2c906395a4.isEmptyBlock(local19_18_m27830c2c906395a4.above())) {
                  local15_14_m27830c2c906395a4++;
               }
            }
         }
      }

      if (local15_14_m27830c2c906395a4 >= 1 && local15_14_m27830c2c906395a4 <= 5) {
         for (int local16_27_m27830c2c906395a4 = local8_7_m27830c2c906395a4;
            local16_27_m27830c2c906395a4 <= local9_8_m27830c2c906395a4;
            local16_27_m27830c2c906395a4++
         ) {
            for (int local17_28_m27830c2c906395a4 = 3; local17_28_m27830c2c906395a4 >= -1; local17_28_m27830c2c906395a4--) {
               for (int local18_29_m27830c2c906395a4 = local13_12_m27830c2c906395a4;
                  local18_29_m27830c2c906395a4 <= local14_13_m27830c2c906395a4;
                  local18_29_m27830c2c906395a4++
               ) {
                  BlockPos local19_30_m27830c2c906395a4 = local3_2_m27830c2c906395a4.offset(
                     local16_27_m27830c2c906395a4, local17_28_m27830c2c906395a4, local18_29_m27830c2c906395a4
                  );
                  BlockState local20_31_m27830c2c906395a4 = local5_4_m27830c2c906395a4.getBlockState(local19_30_m27830c2c906395a4);
                  if (local16_27_m27830c2c906395a4 == local8_7_m27830c2c906395a4
                     || local17_28_m27830c2c906395a4 == -1
                     || local18_29_m27830c2c906395a4 == local13_12_m27830c2c906395a4
                     || local16_27_m27830c2c906395a4 == local9_8_m27830c2c906395a4
                     || local17_28_m27830c2c906395a4 == 4
                     || local18_29_m27830c2c906395a4 == local14_13_m27830c2c906395a4) {
                     if (local19_30_m27830c2c906395a4.getY() >= local5_4_m27830c2c906395a4.getMinY()
                        && !local5_4_m27830c2c906395a4.getBlockState(local19_30_m27830c2c906395a4.below()).isSolid()) {
                        local5_4_m27830c2c906395a4.setBlock(local19_30_m27830c2c906395a4, AIR, 2);
                     } else if (local20_31_m27830c2c906395a4.isSolid() && !local20_31_m27830c2c906395a4.is(Blocks.CHEST)) {
                        if (local17_28_m27830c2c906395a4 == -1 && local4_3_m27830c2c906395a4.nextInt(4) != 0) {
                           this.safeSetBlock(
                              local5_4_m27830c2c906395a4,
                              local19_30_m27830c2c906395a4,
                              Blocks.MOSSY_COBBLESTONE.defaultBlockState(),
                              local2_1_m27830c2c906395a4
                           );
                        } else {
                           this.safeSetBlock(
                              local5_4_m27830c2c906395a4, local19_30_m27830c2c906395a4, Blocks.COBBLESTONE.defaultBlockState(), local2_1_m27830c2c906395a4
                           );
                        }
                     }
                  } else if (!local20_31_m27830c2c906395a4.is(Blocks.CHEST) && !local20_31_m27830c2c906395a4.is(Blocks.SPAWNER)) {
                     this.safeSetBlock(local5_4_m27830c2c906395a4, local19_30_m27830c2c906395a4, AIR, local2_1_m27830c2c906395a4);
                  }
               }
            }
         }

         for (int local16_40_m27830c2c906395a4 = 0; local16_40_m27830c2c906395a4 < 2; local16_40_m27830c2c906395a4++) {
            for (int local17_41_m27830c2c906395a4 = 0; local17_41_m27830c2c906395a4 < 3; local17_41_m27830c2c906395a4++) {
               int local18_42_m27830c2c906395a4 = local3_2_m27830c2c906395a4.getX()
                  + local4_3_m27830c2c906395a4.nextInt(local7_6_m27830c2c906395a4 * 2 + 1)
                  - local7_6_m27830c2c906395a4;
               int local19_43_m27830c2c906395a4 = local3_2_m27830c2c906395a4.getY();
               int local20_44_m27830c2c906395a4 = local3_2_m27830c2c906395a4.getZ()
                  + local4_3_m27830c2c906395a4.nextInt(local12_11_m27830c2c906395a4 * 2 + 1)
                  - local12_11_m27830c2c906395a4;
               BlockPos local21_45_m27830c2c906395a4 = new BlockPos(local18_42_m27830c2c906395a4, local19_43_m27830c2c906395a4, local20_44_m27830c2c906395a4);
               if (local5_4_m27830c2c906395a4.isEmptyBlock(local21_45_m27830c2c906395a4)) {
                  int local22_46_m27830c2c906395a4 = 0;

                  for (Direction local24_48_m27830c2c906395a4 : Direction.Plane.HORIZONTAL) {
                     if (local5_4_m27830c2c906395a4.getBlockState(local21_45_m27830c2c906395a4.relative(local24_48_m27830c2c906395a4)).isSolid()) {
                        local22_46_m27830c2c906395a4++;
                     }
                  }

                  if (local22_46_m27830c2c906395a4 == 1) {
                     this.safeSetBlock(
                        local5_4_m27830c2c906395a4,
                        local21_45_m27830c2c906395a4,
                        StructurePiece.reorient(local5_4_m27830c2c906395a4, local21_45_m27830c2c906395a4, Blocks.CHEST.defaultBlockState()),
                        local2_1_m27830c2c906395a4
                     );
                     RandomizableContainer.setBlockEntityLootTable(
                        local5_4_m27830c2c906395a4, local4_3_m27830c2c906395a4, local21_45_m27830c2c906395a4, BuiltInLootTables.SIMPLE_DUNGEON
                     );
                     break;
                  }
               }
            }
         }

         this.safeSetBlock(local5_4_m27830c2c906395a4, local3_2_m27830c2c906395a4, Blocks.SPAWNER.defaultBlockState(), local2_1_m27830c2c906395a4);
         if (local5_4_m27830c2c906395a4.getBlockEntity(local3_2_m27830c2c906395a4) instanceof SpawnerBlockEntity local16_54_m27830c2c906395a4) {
            local16_54_m27830c2c906395a4.setEntityId(this.randomEntityId(local4_3_m27830c2c906395a4), local4_3_m27830c2c906395a4);
         } else {
            LOGGER.error(
               "Failed to fetch mob spawner entity at ({}, {}, {})",
               local3_2_m27830c2c906395a4.getX(),
               local3_2_m27830c2c906395a4.getY(),
               local3_2_m27830c2c906395a4.getZ()
            );
         }

         return true;
      } else {
         return false;
      }
   }

   public MonsterRoomFeature(Codec<NoneFeatureConfiguration> arg0_m41d027d451778450) {
      super(arg0_m41d027d451778450);
   }
}

package net.minecraft.world.level.levelgen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class PhantomSpawner implements CustomSpawner {
   private int nextTick;

   @Override
   public int tick(ServerLevel arg0_m582c7a123add7334, boolean arg1_m582c7a123add7334, boolean arg2_m582c7a123add7334) {
      if (!arg1_m582c7a123add7334) {
         return 0;
      }

      if (!arg0_m582c7a123add7334.getGameRules().getBoolean(GameRules.RULE_DOINSOMNIA)) {
         return 0;
      }

      RandomSource local4_3_m582c7a123add7334 = arg0_m582c7a123add7334.random;
      this.nextTick--;
      if (this.nextTick > 0) {
         return 0;
      }

      this.nextTick = this.nextTick + (60 + local4_3_m582c7a123add7334.nextInt(60)) * 20;
      if (arg0_m582c7a123add7334.getSkyDarken() < 5 && arg0_m582c7a123add7334.dimensionType().hasSkyLight()) {
         return 0;
      }

      int local5_6_m582c7a123add7334 = 0;

      for (ServerPlayer local7_8_m582c7a123add7334 : arg0_m582c7a123add7334.players()) {
         if (!local7_8_m582c7a123add7334.isSpectator()) {
            BlockPos local8_9_m582c7a123add7334 = local7_8_m582c7a123add7334.blockPosition();
            if (!arg0_m582c7a123add7334.dimensionType().hasSkyLight()
               || local8_9_m582c7a123add7334.getY() >= arg0_m582c7a123add7334.getSeaLevel() && arg0_m582c7a123add7334.canSeeSky(local8_9_m582c7a123add7334)) {
               DifficultyInstance local9_11_m582c7a123add7334 = arg0_m582c7a123add7334.getCurrentDifficultyAt(local8_9_m582c7a123add7334);
               if (local9_11_m582c7a123add7334.isHarderThan(local4_3_m582c7a123add7334.nextFloat() * 3.0F)) {
                  ServerStatsCounter local10_12_m582c7a123add7334 = local7_8_m582c7a123add7334.getStats();
                  int local11_13_m582c7a123add7334 = Mth.clamp(
                     local10_12_m582c7a123add7334.getValue(Stats.CUSTOM.get(Stats.TIME_SINCE_REST)), 1, Integer.MAX_VALUE
                  );
                  int local12_14_m582c7a123add7334 = 24000;
                  if (local4_3_m582c7a123add7334.nextInt(local11_13_m582c7a123add7334) >= 72000) {
                     BlockPos local13_15_m582c7a123add7334 = local8_9_m582c7a123add7334.above(20 + local4_3_m582c7a123add7334.nextInt(15))
                        .east(-10 + local4_3_m582c7a123add7334.nextInt(21))
                        .south(-10 + local4_3_m582c7a123add7334.nextInt(21));
                     BlockState local14_16_m582c7a123add7334 = arg0_m582c7a123add7334.getBlockState(local13_15_m582c7a123add7334);
                     FluidState local15_17_m582c7a123add7334 = arg0_m582c7a123add7334.getFluidState(local13_15_m582c7a123add7334);
                     if (NaturalSpawner.isValidEmptySpawnBlock(
                        arg0_m582c7a123add7334, local13_15_m582c7a123add7334, local14_16_m582c7a123add7334, local15_17_m582c7a123add7334, EntityType.PHANTOM
                     )) {
                        SpawnGroupData local16_18_m582c7a123add7334 = null;
                        int local17_19_m582c7a123add7334 = 1 + local4_3_m582c7a123add7334.nextInt(local9_11_m582c7a123add7334.getDifficulty().getId() + 1);

                        for (int local18_20_m582c7a123add7334 = 0; local18_20_m582c7a123add7334 < local17_19_m582c7a123add7334; local18_20_m582c7a123add7334++) {
                           Phantom local19_21_m582c7a123add7334 = EntityType.PHANTOM.create(arg0_m582c7a123add7334, EntitySpawnReason.NATURAL);
                           if (local19_21_m582c7a123add7334 != null) {
                              local19_21_m582c7a123add7334.moveTo(local13_15_m582c7a123add7334, 0.0F, 0.0F);
                              local16_18_m582c7a123add7334 = local19_21_m582c7a123add7334.finalizeSpawn(
                                 arg0_m582c7a123add7334, local9_11_m582c7a123add7334, EntitySpawnReason.NATURAL, local16_18_m582c7a123add7334
                              );
                              arg0_m582c7a123add7334.addFreshEntityWithPassengers(local19_21_m582c7a123add7334);
                              local5_6_m582c7a123add7334++;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return local5_6_m582c7a123add7334;
   }
}

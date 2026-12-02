package net.minecraft.world.level.dimension.end;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.SpikeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.SpikeConfiguration;

public enum DragonRespawnAnimation {
   START {
      @Override
      public void tick(
         ServerLevel arg0_mc6e52a09e6b7ce03,
         EndDragonFight arg1_mc6e52a09e6b7ce03,
         List<EndCrystal> arg2_mc6e52a09e6b7ce03,
         int arg3_mc6e52a09e6b7ce03,
         BlockPos arg4_mc6e52a09e6b7ce03
      ) {
         BlockPos local6_1_mc6e52a09e6b7ce03 = new BlockPos(0, 128, 0);

         for (EndCrystal local8_3_mc6e52a09e6b7ce03 : arg2_mc6e52a09e6b7ce03) {
            local8_3_mc6e52a09e6b7ce03.setBeamTarget(local6_1_mc6e52a09e6b7ce03);
         }

         arg1_mc6e52a09e6b7ce03.setRespawnStage(PREPARING_TO_SUMMON_PILLARS);
      }
   },
   PREPARING_TO_SUMMON_PILLARS {
      @Override
      public void tick(
         ServerLevel arg0_m68ddcc13a05462ea,
         EndDragonFight arg1_m68ddcc13a05462ea,
         List<EndCrystal> arg2_m68ddcc13a05462ea,
         int arg3_m68ddcc13a05462ea,
         BlockPos arg4_m68ddcc13a05462ea
      ) {
         if (arg3_m68ddcc13a05462ea < 100) {
            if (arg3_m68ddcc13a05462ea == 0
               || arg3_m68ddcc13a05462ea == 50
               || arg3_m68ddcc13a05462ea == 51
               || arg3_m68ddcc13a05462ea == 52
               || arg3_m68ddcc13a05462ea >= 95) {
               arg0_m68ddcc13a05462ea.levelEvent(3001, new BlockPos(0, 128, 0), 0);
            }
         } else {
            arg1_m68ddcc13a05462ea.setRespawnStage(SUMMONING_PILLARS);
         }
      }
   },
   SUMMONING_PILLARS {
      @Override
      public void tick(
         ServerLevel arg0_m4f949236b3e61134,
         EndDragonFight arg1_m4f949236b3e61134,
         List<EndCrystal> arg2_m4f949236b3e61134,
         int arg3_m4f949236b3e61134,
         BlockPos arg4_m4f949236b3e61134
      ) {
         int local6_1_m4f949236b3e61134 = 40;
         boolean local7_4_m4f949236b3e61134 = arg3_m4f949236b3e61134 % 40 == 0;
         boolean local8_7_m4f949236b3e61134 = arg3_m4f949236b3e61134 % 40 == 39;
         if (local7_4_m4f949236b3e61134 || local8_7_m4f949236b3e61134) {
            List<SpikeFeature.EndSpike> local9_9_m4f949236b3e61134 = SpikeFeature.getSpikesForLevel(arg0_m4f949236b3e61134);
            int local10_10_m4f949236b3e61134 = arg3_m4f949236b3e61134 / 40;
            if (local10_10_m4f949236b3e61134 < local9_9_m4f949236b3e61134.size()) {
               SpikeFeature.EndSpike local11_11_m4f949236b3e61134 = local9_9_m4f949236b3e61134.get(local10_10_m4f949236b3e61134);
               if (local7_4_m4f949236b3e61134) {
                  for (EndCrystal local13_13_m4f949236b3e61134 : arg2_m4f949236b3e61134) {
                     local13_13_m4f949236b3e61134.setBeamTarget(
                        new BlockPos(
                           local11_11_m4f949236b3e61134.getCenterX(), local11_11_m4f949236b3e61134.getHeight() + 1, local11_11_m4f949236b3e61134.getCenterZ()
                        )
                     );
                  }
               } else {
                  int local12_17_m4f949236b3e61134 = 10;

                  for (BlockPos local14_19_m4f949236b3e61134 : BlockPos.betweenClosed(
                     new BlockPos(
                        local11_11_m4f949236b3e61134.getCenterX() - 10,
                        local11_11_m4f949236b3e61134.getHeight() - 10,
                        local11_11_m4f949236b3e61134.getCenterZ() - 10
                     ),
                     new BlockPos(
                        local11_11_m4f949236b3e61134.getCenterX() + 10,
                        local11_11_m4f949236b3e61134.getHeight() + 10,
                        local11_11_m4f949236b3e61134.getCenterZ() + 10
                     )
                  )) {
                     arg0_m4f949236b3e61134.removeBlock(local14_19_m4f949236b3e61134, false);
                  }

                  arg0_m4f949236b3e61134.explode(
                     null,
                     local11_11_m4f949236b3e61134.getCenterX() + 0.5F,
                     local11_11_m4f949236b3e61134.getHeight(),
                     local11_11_m4f949236b3e61134.getCenterZ() + 0.5F,
                     5.0F,
                     Level.ExplosionInteraction.BLOCK
                  );
                  SpikeConfiguration local13_22_m4f949236b3e61134 = new SpikeConfiguration(
                     true, ImmutableList.of(local11_11_m4f949236b3e61134), new BlockPos(0, 128, 0)
                  );
                  Feature.END_SPIKE
                     .place(
                        local13_22_m4f949236b3e61134,
                        arg0_m4f949236b3e61134,
                        arg0_m4f949236b3e61134.getChunkSource().getGenerator(),
                        RandomSource.create(),
                        new BlockPos(local11_11_m4f949236b3e61134.getCenterX(), 45, local11_11_m4f949236b3e61134.getCenterZ())
                     );
               }
            } else if (local7_4_m4f949236b3e61134) {
               arg1_m4f949236b3e61134.setRespawnStage(SUMMONING_DRAGON);
            }
         }
      }
   },
   SUMMONING_DRAGON {
      @Override
      public void tick(
         ServerLevel arg0_maceb8a7e9fa3aba4,
         EndDragonFight arg1_maceb8a7e9fa3aba4,
         List<EndCrystal> arg2_maceb8a7e9fa3aba4,
         int arg3_maceb8a7e9fa3aba4,
         BlockPos arg4_maceb8a7e9fa3aba4
      ) {
         if (arg3_maceb8a7e9fa3aba4 >= 100) {
            arg1_maceb8a7e9fa3aba4.setRespawnStage(END);
            arg1_maceb8a7e9fa3aba4.resetSpikeCrystals();

            for (EndCrystal local7_2_maceb8a7e9fa3aba4 : arg2_maceb8a7e9fa3aba4) {
               local7_2_maceb8a7e9fa3aba4.setBeamTarget(null);
               arg0_maceb8a7e9fa3aba4.explode(
                  local7_2_maceb8a7e9fa3aba4,
                  local7_2_maceb8a7e9fa3aba4.getX(),
                  local7_2_maceb8a7e9fa3aba4.getY(),
                  local7_2_maceb8a7e9fa3aba4.getZ(),
                  6.0F,
                  Level.ExplosionInteraction.NONE
               );
               local7_2_maceb8a7e9fa3aba4.discard();
            }
         } else if (arg3_maceb8a7e9fa3aba4 >= 80) {
            arg0_maceb8a7e9fa3aba4.levelEvent(3001, new BlockPos(0, 128, 0), 0);
         } else if (arg3_maceb8a7e9fa3aba4 == 0) {
            for (EndCrystal local7_8_maceb8a7e9fa3aba4 : arg2_maceb8a7e9fa3aba4) {
               local7_8_maceb8a7e9fa3aba4.setBeamTarget(new BlockPos(0, 128, 0));
            }
         } else if (arg3_maceb8a7e9fa3aba4 < 5) {
            arg0_maceb8a7e9fa3aba4.levelEvent(3001, new BlockPos(0, 128, 0), 0);
         }
      }
   },
   END {
      @Override
      public void tick(
         ServerLevel arg0_ma7366c6d1587b803,
         EndDragonFight arg1_ma7366c6d1587b803,
         List<EndCrystal> arg2_ma7366c6d1587b803,
         int arg3_ma7366c6d1587b803,
         BlockPos arg4_ma7366c6d1587b803
      ) {
      }
   };

   public abstract void tick(ServerLevel var1, EndDragonFight var2, List<EndCrystal> var3, int var4, BlockPos var5);
}

package net.minecraft.world.level.levelgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;

public class PatrolSpawner implements CustomSpawner {
   private int nextTick;

   @Override
   public int tick(ServerLevel arg0_m70f252e777f89cb2, boolean arg1_m70f252e777f89cb2, boolean arg2_m70f252e777f89cb2) {
      if (!arg1_m70f252e777f89cb2) {
         return 0;
      }

      if (!arg0_m70f252e777f89cb2.getGameRules().getBoolean(GameRules.RULE_DO_PATROL_SPAWNING)) {
         return 0;
      }

      RandomSource local4_3_m70f252e777f89cb2 = arg0_m70f252e777f89cb2.random;
      this.nextTick--;
      if (this.nextTick > 0) {
         return 0;
      }

      this.nextTick = this.nextTick + 12000 + local4_3_m70f252e777f89cb2.nextInt(1200);
      long local5_5_m70f252e777f89cb2 = arg0_m70f252e777f89cb2.getDayTime() / 24000L;
      if (local5_5_m70f252e777f89cb2 < 5L || !arg0_m70f252e777f89cb2.isDay()) {
         return 0;
      }

      if (local4_3_m70f252e777f89cb2.nextInt(5) != 0) {
         return 0;
      }

      int local7_9_m70f252e777f89cb2 = arg0_m70f252e777f89cb2.players().size();
      if (local7_9_m70f252e777f89cb2 < 1) {
         return 0;
      }

      Player local8_11_m70f252e777f89cb2 = arg0_m70f252e777f89cb2.players().get(local4_3_m70f252e777f89cb2.nextInt(local7_9_m70f252e777f89cb2));
      if (local8_11_m70f252e777f89cb2.isSpectator()) {
         return 0;
      }

      if (arg0_m70f252e777f89cb2.isCloseToVillage(local8_11_m70f252e777f89cb2.blockPosition(), 2)) {
         return 0;
      }

      int local9_16_m70f252e777f89cb2 = (24 + local4_3_m70f252e777f89cb2.nextInt(24)) * (local4_3_m70f252e777f89cb2.nextBoolean() ? -1 : 1);
      int local10_19_m70f252e777f89cb2 = (24 + local4_3_m70f252e777f89cb2.nextInt(24)) * (local4_3_m70f252e777f89cb2.nextBoolean() ? -1 : 1);
      BlockPos.MutableBlockPos local11_20_m70f252e777f89cb2 = local8_11_m70f252e777f89cb2.blockPosition()
         .mutable()
         .move(local9_16_m70f252e777f89cb2, 0, local10_19_m70f252e777f89cb2);
      int local12_21_m70f252e777f89cb2 = 10;
      if (!arg0_m70f252e777f89cb2.hasChunksAt(
         local11_20_m70f252e777f89cb2.getX() - 10,
         local11_20_m70f252e777f89cb2.getZ() - 10,
         local11_20_m70f252e777f89cb2.getX() + 10,
         local11_20_m70f252e777f89cb2.getZ() + 10
      )) {
         return 0;
      }

      Holder<Biome> local13_23_m70f252e777f89cb2 = arg0_m70f252e777f89cb2.getBiome(local11_20_m70f252e777f89cb2);
      if (local13_23_m70f252e777f89cb2.is(BiomeTags.WITHOUT_PATROL_SPAWNS)) {
         return 0;
      }

      int local14_25_m70f252e777f89cb2 = 0;
      int local15_26_m70f252e777f89cb2 = (int)Math.ceil(arg0_m70f252e777f89cb2.getCurrentDifficultyAt(local11_20_m70f252e777f89cb2).getEffectiveDifficulty())
         + 1;

      for (int local16_27_m70f252e777f89cb2 = 0; local16_27_m70f252e777f89cb2 < local15_26_m70f252e777f89cb2; local16_27_m70f252e777f89cb2++) {
         local14_25_m70f252e777f89cb2++;
         local11_20_m70f252e777f89cb2.setY(
            arg0_m70f252e777f89cb2.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, local11_20_m70f252e777f89cb2).getY()
         );
         if (local16_27_m70f252e777f89cb2 == 0) {
            if (!this.spawnPatrolMember(arg0_m70f252e777f89cb2, local11_20_m70f252e777f89cb2, local4_3_m70f252e777f89cb2, true)) {
               break;
            }
         } else {
            this.spawnPatrolMember(arg0_m70f252e777f89cb2, local11_20_m70f252e777f89cb2, local4_3_m70f252e777f89cb2, false);
         }

         local11_20_m70f252e777f89cb2.setX(local11_20_m70f252e777f89cb2.getX() + local4_3_m70f252e777f89cb2.nextInt(5) - local4_3_m70f252e777f89cb2.nextInt(5));
         local11_20_m70f252e777f89cb2.setZ(local11_20_m70f252e777f89cb2.getZ() + local4_3_m70f252e777f89cb2.nextInt(5) - local4_3_m70f252e777f89cb2.nextInt(5));
      }

      return local14_25_m70f252e777f89cb2;
   }

   private boolean spawnPatrolMember(
      ServerLevel arg0_m1ecb459eb1c3ba14, BlockPos arg1_m1ecb459eb1c3ba14, RandomSource arg2_m1ecb459eb1c3ba14, boolean arg3_m1ecb459eb1c3ba14
   ) {
      BlockState local5_1_m1ecb459eb1c3ba14 = arg0_m1ecb459eb1c3ba14.getBlockState(arg1_m1ecb459eb1c3ba14);
      if (!NaturalSpawner.isValidEmptySpawnBlock(
         arg0_m1ecb459eb1c3ba14, arg1_m1ecb459eb1c3ba14, local5_1_m1ecb459eb1c3ba14, local5_1_m1ecb459eb1c3ba14.getFluidState(), EntityType.PILLAGER
      )) {
         return false;
      }

      if (!PatrollingMonster.checkPatrollingMonsterSpawnRules(
         EntityType.PILLAGER, arg0_m1ecb459eb1c3ba14, EntitySpawnReason.PATROL, arg1_m1ecb459eb1c3ba14, arg2_m1ecb459eb1c3ba14
      )) {
         return false;
      }

      PatrollingMonster local6_4_m1ecb459eb1c3ba14 = EntityType.PILLAGER.create(arg0_m1ecb459eb1c3ba14, EntitySpawnReason.PATROL);
      if (local6_4_m1ecb459eb1c3ba14 != null) {
         if (arg3_m1ecb459eb1c3ba14) {
            local6_4_m1ecb459eb1c3ba14.setPatrolLeader(true);
            local6_4_m1ecb459eb1c3ba14.findPatrolTarget();
         }

         local6_4_m1ecb459eb1c3ba14.setPos(arg1_m1ecb459eb1c3ba14.getX(), arg1_m1ecb459eb1c3ba14.getY(), arg1_m1ecb459eb1c3ba14.getZ());
         local6_4_m1ecb459eb1c3ba14.finalizeSpawn(
            arg0_m1ecb459eb1c3ba14, arg0_m1ecb459eb1c3ba14.getCurrentDifficultyAt(arg1_m1ecb459eb1c3ba14), EntitySpawnReason.PATROL, null
         );
         arg0_m1ecb459eb1c3ba14.addFreshEntityWithPassengers(local6_4_m1ecb459eb1c3ba14);
         return true;
      } else {
         return false;
      }
   }
}

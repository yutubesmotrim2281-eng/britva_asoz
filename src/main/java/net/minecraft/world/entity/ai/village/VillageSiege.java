package net.minecraft.world.entity.ai.village;

import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class VillageSiege implements CustomSpawner {
   private static final Logger LOGGER = LogUtils.getLogger();
   private boolean hasSetupSiege;
   private VillageSiege.State siegeState = VillageSiege.State.SIEGE_DONE;
   private int zombiesToSpawn;
   private int nextSpawnTime;
   private int spawnX;
   private int spawnY;
   private int spawnZ;

   private boolean tryToSetupSiege(ServerLevel arg0_m5a7112f984553fab) {
      for (Player local3_2_m5a7112f984553fab : arg0_m5a7112f984553fab.players()) {
         if (!local3_2_m5a7112f984553fab.isSpectator()) {
            BlockPos local4_3_m5a7112f984553fab = local3_2_m5a7112f984553fab.blockPosition();
            if (arg0_m5a7112f984553fab.isVillage(local4_3_m5a7112f984553fab)
               && !arg0_m5a7112f984553fab.getBiome(local4_3_m5a7112f984553fab).is(BiomeTags.WITHOUT_ZOMBIE_SIEGES)) {
               for (int local5_4_m5a7112f984553fab = 0; local5_4_m5a7112f984553fab < 10; local5_4_m5a7112f984553fab++) {
                  float local6_5_m5a7112f984553fab = arg0_m5a7112f984553fab.random.nextFloat() * (float) (Math.PI * 2);
                  this.spawnX = local4_3_m5a7112f984553fab.getX() + Mth.floor(Mth.cos(local6_5_m5a7112f984553fab) * 32.0F);
                  this.spawnY = local4_3_m5a7112f984553fab.getY();
                  this.spawnZ = local4_3_m5a7112f984553fab.getZ() + Mth.floor(Mth.sin(local6_5_m5a7112f984553fab) * 32.0F);
                  if (this.findRandomSpawnPos(arg0_m5a7112f984553fab, new BlockPos(this.spawnX, this.spawnY, this.spawnZ)) != null) {
                     this.nextSpawnTime = 0;
                     this.zombiesToSpawn = 20;
                     break;
                  }
               }

               return true;
            }
         }
      }

      return false;
   }

   private void trySpawn(ServerLevel arg0_ma959c0514e8d7f69) {
      Vec3 local2_1_ma959c0514e8d7f69 = this.findRandomSpawnPos(arg0_ma959c0514e8d7f69, new BlockPos(this.spawnX, this.spawnY, this.spawnZ));
      if (local2_1_ma959c0514e8d7f69 != null) {
         Zombie local3_3_ma959c0514e8d7f69;
         try {
            local3_3_ma959c0514e8d7f69 = new Zombie(arg0_ma959c0514e8d7f69);
            local3_3_ma959c0514e8d7f69.finalizeSpawn(
               arg0_ma959c0514e8d7f69, arg0_ma959c0514e8d7f69.getCurrentDifficultyAt(local3_3_ma959c0514e8d7f69.blockPosition()), EntitySpawnReason.EVENT, null
            );
         } catch (Exception local4_6_ma959c0514e8d7f69) {
            LOGGER.warn("Failed to create zombie for village siege at {}", local2_1_ma959c0514e8d7f69, local4_6_ma959c0514e8d7f69);
            return;
         }

         local3_3_ma959c0514e8d7f69.moveTo(
            local2_1_ma959c0514e8d7f69.x, local2_1_ma959c0514e8d7f69.y, local2_1_ma959c0514e8d7f69.z, arg0_ma959c0514e8d7f69.random.nextFloat() * 360.0F, 0.0F
         );
         arg0_ma959c0514e8d7f69.addFreshEntityWithPassengers(local3_3_ma959c0514e8d7f69);
      }
   }

   @Nullable
   private Vec3 findRandomSpawnPos(ServerLevel arg0_m9ad7112f8a2a325c, BlockPos arg1_m9ad7112f8a2a325c) {
      for (int local3_1_m9ad7112f8a2a325c = 0; local3_1_m9ad7112f8a2a325c < 10; local3_1_m9ad7112f8a2a325c++) {
         int local4_2_m9ad7112f8a2a325c = arg1_m9ad7112f8a2a325c.getX() + arg0_m9ad7112f8a2a325c.random.nextInt(16) - 8;
         int local5_3_m9ad7112f8a2a325c = arg1_m9ad7112f8a2a325c.getZ() + arg0_m9ad7112f8a2a325c.random.nextInt(16) - 8;
         int local6_4_m9ad7112f8a2a325c = arg0_m9ad7112f8a2a325c.getHeight(
            Heightmap.Types.WORLD_SURFACE, local4_2_m9ad7112f8a2a325c, local5_3_m9ad7112f8a2a325c
         );
         BlockPos local7_5_m9ad7112f8a2a325c = new BlockPos(local4_2_m9ad7112f8a2a325c, local6_4_m9ad7112f8a2a325c, local5_3_m9ad7112f8a2a325c);
         if (arg0_m9ad7112f8a2a325c.isVillage(local7_5_m9ad7112f8a2a325c)
            && Monster.checkMonsterSpawnRules(
               EntityType.ZOMBIE, arg0_m9ad7112f8a2a325c, EntitySpawnReason.EVENT, local7_5_m9ad7112f8a2a325c, arg0_m9ad7112f8a2a325c.random
            )) {
            return Vec3.atBottomCenterOf(local7_5_m9ad7112f8a2a325c);
         }
      }

      return null;
   }

   @Override
   public int tick(ServerLevel arg0_ma029d74f4be6aa07, boolean arg1_ma029d74f4be6aa07, boolean arg2_ma029d74f4be6aa07) {
      if (!arg0_ma029d74f4be6aa07.isDay() && arg1_ma029d74f4be6aa07) {
         float local4_1_ma029d74f4be6aa07 = arg0_ma029d74f4be6aa07.getTimeOfDay(0.0F);
         if (local4_1_ma029d74f4be6aa07 == 0.5) {
            this.siegeState = arg0_ma029d74f4be6aa07.random.nextInt(10) == 0 ? VillageSiege.State.SIEGE_TONIGHT : VillageSiege.State.SIEGE_DONE;
         }

         if (this.siegeState == VillageSiege.State.SIEGE_DONE) {
            return 0;
         }

         if (!this.hasSetupSiege) {
            if (!this.tryToSetupSiege(arg0_ma029d74f4be6aa07)) {
               return 0;
            }

            this.hasSetupSiege = true;
         }

         if (this.nextSpawnTime > 0) {
            this.nextSpawnTime--;
            return 0;
         }

         this.nextSpawnTime = 2;
         if (this.zombiesToSpawn > 0) {
            this.trySpawn(arg0_ma029d74f4be6aa07);
            this.zombiesToSpawn--;
         } else {
            this.siegeState = VillageSiege.State.SIEGE_DONE;
         }

         return 1;
      } else {
         this.siegeState = VillageSiege.State.SIEGE_DONE;
         this.hasSetupSiege = false;
         return 0;
      }
   }

   enum State {
      SIEGE_CAN_ACTIVATE,
      SIEGE_TONIGHT,
      SIEGE_DONE;
   }
}

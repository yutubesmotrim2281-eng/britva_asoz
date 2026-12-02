package net.minecraft.world.entity.npc;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;

public class CatSpawner implements CustomSpawner {
   private static final int TICK_DELAY = 1200;
   private int nextTick;

   @Override
   public int tick(ServerLevel arg0_m7d5407a96e37e51c, boolean arg1_m7d5407a96e37e51c, boolean arg2_m7d5407a96e37e51c) {
      if (arg2_m7d5407a96e37e51c && arg0_m7d5407a96e37e51c.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
         this.nextTick--;
         if (this.nextTick > 0) {
            return 0;
         }

         this.nextTick = 1200;
         Player local4_2_m7d5407a96e37e51c = arg0_m7d5407a96e37e51c.getRandomPlayer();
         if (local4_2_m7d5407a96e37e51c == null) {
            return 0;
         }

         RandomSource local5_4_m7d5407a96e37e51c = arg0_m7d5407a96e37e51c.random;
         int local6_7_m7d5407a96e37e51c = (8 + local5_4_m7d5407a96e37e51c.nextInt(24)) * (local5_4_m7d5407a96e37e51c.nextBoolean() ? -1 : 1);
         int local7_10_m7d5407a96e37e51c = (8 + local5_4_m7d5407a96e37e51c.nextInt(24)) * (local5_4_m7d5407a96e37e51c.nextBoolean() ? -1 : 1);
         BlockPos local8_11_m7d5407a96e37e51c = local4_2_m7d5407a96e37e51c.blockPosition().offset(local6_7_m7d5407a96e37e51c, 0, local7_10_m7d5407a96e37e51c);
         int local9_12_m7d5407a96e37e51c = 10;
         if (!arg0_m7d5407a96e37e51c.hasChunksAt(
            local8_11_m7d5407a96e37e51c.getX() - 10,
            local8_11_m7d5407a96e37e51c.getZ() - 10,
            local8_11_m7d5407a96e37e51c.getX() + 10,
            local8_11_m7d5407a96e37e51c.getZ() + 10
         )) {
            return 0;
         }

         if (SpawnPlacements.isSpawnPositionOk(EntityType.CAT, arg0_m7d5407a96e37e51c, local8_11_m7d5407a96e37e51c)) {
            if (arg0_m7d5407a96e37e51c.isCloseToVillage(local8_11_m7d5407a96e37e51c, 2)) {
               return this.spawnInVillage(arg0_m7d5407a96e37e51c, local8_11_m7d5407a96e37e51c);
            }

            if (arg0_m7d5407a96e37e51c.structureManager().getStructureWithPieceAt(local8_11_m7d5407a96e37e51c, StructureTags.CATS_SPAWN_IN).isValid()) {
               return this.spawnInHut(arg0_m7d5407a96e37e51c, local8_11_m7d5407a96e37e51c);
            }
         }

         return 0;
      } else {
         return 0;
      }
   }

   private int spawnInHut(ServerLevel arg0_m2059fc1aa3fcb3e7, BlockPos arg1_m2059fc1aa3fcb3e7) {
      int local3_1_m2059fc1aa3fcb3e7 = 16;
      List<Cat> local4_2_m2059fc1aa3fcb3e7 = arg0_m2059fc1aa3fcb3e7.getEntitiesOfClass(Cat.class, new AABB(arg1_m2059fc1aa3fcb3e7).inflate(16.0, 8.0, 16.0));
      return local4_2_m2059fc1aa3fcb3e7.size() < 1 ? this.spawnCat(arg1_m2059fc1aa3fcb3e7, arg0_m2059fc1aa3fcb3e7) : 0;
   }

   private int spawnInVillage(ServerLevel arg0_mc4d6c58c2a617966, BlockPos arg1_mc4d6c58c2a617966) {
      int local3_1_mc4d6c58c2a617966 = 48;
      if (arg0_mc4d6c58c2a617966.getPoiManager()
            .getCountInRange(arg0_mbc9414970edb24e1 -> arg0_mbc9414970edb24e1.is(PoiTypes.HOME), arg1_mc4d6c58c2a617966, 48, PoiManager.Occupancy.IS_OCCUPIED)
         > 4L) {
         List<Cat> local4_2_mc4d6c58c2a617966 = arg0_mc4d6c58c2a617966.getEntitiesOfClass(Cat.class, new AABB(arg1_mc4d6c58c2a617966).inflate(48.0, 8.0, 48.0));
         if (local4_2_mc4d6c58c2a617966.size() < 5) {
            return this.spawnCat(arg1_mc4d6c58c2a617966, arg0_mc4d6c58c2a617966);
         }
      }

      return 0;
   }

   private int spawnCat(BlockPos arg0_m28b87d5b106eedbd, ServerLevel arg1_m28b87d5b106eedbd) {
      Cat local3_1_m28b87d5b106eedbd = EntityType.CAT.create(arg1_m28b87d5b106eedbd, EntitySpawnReason.NATURAL);
      if (local3_1_m28b87d5b106eedbd == null) {
         return 0;
      }

      local3_1_m28b87d5b106eedbd.finalizeSpawn(
         arg1_m28b87d5b106eedbd, arg1_m28b87d5b106eedbd.getCurrentDifficultyAt(arg0_m28b87d5b106eedbd), EntitySpawnReason.NATURAL, null
      );
      local3_1_m28b87d5b106eedbd.moveTo(arg0_m28b87d5b106eedbd, 0.0F, 0.0F);
      arg1_m28b87d5b106eedbd.addFreshEntityWithPassengers(local3_1_m28b87d5b106eedbd);
      return 1;
   }
}

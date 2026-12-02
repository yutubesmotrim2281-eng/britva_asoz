package net.minecraft.world.entity.npc;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.animal.horse.TraderLlama;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ServerLevelData;

public class WanderingTraderSpawner implements CustomSpawner {
   private static final int DEFAULT_TICK_DELAY = 1200;
   public static final int DEFAULT_SPAWN_DELAY = 24000;
   private static final int MIN_SPAWN_CHANCE = 25;
   private static final int MAX_SPAWN_CHANCE = 75;
   private static final int SPAWN_CHANCE_INCREASE = 25;
   private static final int SPAWN_ONE_IN_X_CHANCE = 10;
   private static final int NUMBER_OF_SPAWN_ATTEMPTS = 10;
   private final RandomSource random = RandomSource.create();
   private final ServerLevelData serverLevelData;
   private int tickDelay;
   private int spawnDelay;
   private int spawnChance;

   public WanderingTraderSpawner(ServerLevelData arg0_m26ba7d6f293f281c) {
      this.serverLevelData = arg0_m26ba7d6f293f281c;
      this.tickDelay = 1200;
      this.spawnDelay = arg0_m26ba7d6f293f281c.getWanderingTraderSpawnDelay();
      this.spawnChance = arg0_m26ba7d6f293f281c.getWanderingTraderSpawnChance();
      if (this.spawnDelay == 0 && this.spawnChance == 0) {
         this.spawnDelay = 24000;
         arg0_m26ba7d6f293f281c.setWanderingTraderSpawnDelay(this.spawnDelay);
         this.spawnChance = 25;
         arg0_m26ba7d6f293f281c.setWanderingTraderSpawnChance(this.spawnChance);
      }
   }

   private boolean spawn(ServerLevel arg0_mcdd24ad1d5b4d9bd) {
      Player local2_1_mcdd24ad1d5b4d9bd = arg0_mcdd24ad1d5b4d9bd.getRandomPlayer();
      if (local2_1_mcdd24ad1d5b4d9bd == null) {
         return true;
      }

      if (this.random.nextInt(10) != 0) {
         return false;
      }

      BlockPos local3_4_mcdd24ad1d5b4d9bd = local2_1_mcdd24ad1d5b4d9bd.blockPosition();
      int local4_5_mcdd24ad1d5b4d9bd = 48;
      PoiManager local5_6_mcdd24ad1d5b4d9bd = arg0_mcdd24ad1d5b4d9bd.getPoiManager();
      Optional<BlockPos> local6_7_mcdd24ad1d5b4d9bd = local5_6_mcdd24ad1d5b4d9bd.find(
         arg0_m7df4bf8f02b40d36 -> arg0_m7df4bf8f02b40d36.is(PoiTypes.MEETING),
         arg0_mb08fee2e5dd05a29 -> true,
         local3_4_mcdd24ad1d5b4d9bd,
         48,
         PoiManager.Occupancy.ANY
      );
      BlockPos local7_8_mcdd24ad1d5b4d9bd = local6_7_mcdd24ad1d5b4d9bd.orElse(local3_4_mcdd24ad1d5b4d9bd);
      BlockPos local8_9_mcdd24ad1d5b4d9bd = this.findSpawnPositionNear(arg0_mcdd24ad1d5b4d9bd, local7_8_mcdd24ad1d5b4d9bd, 48);
      if (local8_9_mcdd24ad1d5b4d9bd != null && this.hasEnoughSpace(arg0_mcdd24ad1d5b4d9bd, local8_9_mcdd24ad1d5b4d9bd)) {
         if (arg0_mcdd24ad1d5b4d9bd.getBiome(local8_9_mcdd24ad1d5b4d9bd).is(BiomeTags.WITHOUT_WANDERING_TRADER_SPAWNS)) {
            return false;
         }

         WanderingTrader local9_11_mcdd24ad1d5b4d9bd = EntityType.WANDERING_TRADER
            .spawn(arg0_mcdd24ad1d5b4d9bd, local8_9_mcdd24ad1d5b4d9bd, EntitySpawnReason.EVENT);
         if (local9_11_mcdd24ad1d5b4d9bd != null) {
            for (int local10_12_mcdd24ad1d5b4d9bd = 0; local10_12_mcdd24ad1d5b4d9bd < 2; local10_12_mcdd24ad1d5b4d9bd++) {
               this.tryToSpawnLlamaFor(arg0_mcdd24ad1d5b4d9bd, local9_11_mcdd24ad1d5b4d9bd, 4);
            }

            this.serverLevelData.setWanderingTraderId(local9_11_mcdd24ad1d5b4d9bd.getUUID());
            local9_11_mcdd24ad1d5b4d9bd.setDespawnDelay(48000);
            local9_11_mcdd24ad1d5b4d9bd.setWanderTarget(local7_8_mcdd24ad1d5b4d9bd);
            local9_11_mcdd24ad1d5b4d9bd.restrictTo(local7_8_mcdd24ad1d5b4d9bd, 16);
            return true;
         }
      }

      return false;
   }

   private void tryToSpawnLlamaFor(ServerLevel arg0_m86757ec412520714, WanderingTrader arg1_m86757ec412520714, int arg2_m86757ec412520714) {
      BlockPos local4_1_m86757ec412520714 = this.findSpawnPositionNear(arg0_m86757ec412520714, arg1_m86757ec412520714.blockPosition(), arg2_m86757ec412520714);
      if (local4_1_m86757ec412520714 != null) {
         TraderLlama local5_2_m86757ec412520714 = EntityType.TRADER_LLAMA.spawn(arg0_m86757ec412520714, local4_1_m86757ec412520714, EntitySpawnReason.EVENT);
         if (local5_2_m86757ec412520714 != null) {
            local5_2_m86757ec412520714.setLeashedTo(arg1_m86757ec412520714, true);
         }
      }
   }

   @Override
   public int tick(ServerLevel arg0_mb91373632e8c1757, boolean arg1_mb91373632e8c1757, boolean arg2_mb91373632e8c1757) {
      if (!arg0_mb91373632e8c1757.getGameRules().getBoolean(GameRules.RULE_DO_TRADER_SPAWNING)) {
         return 0;
      } else if (--this.tickDelay > 0) {
         return 0;
      } else {
         this.tickDelay = 1200;
         this.spawnDelay -= 1200;
         this.serverLevelData.setWanderingTraderSpawnDelay(this.spawnDelay);
         if (this.spawnDelay > 0) {
            return 0;
         } else {
            this.spawnDelay = 24000;
            if (!arg0_mb91373632e8c1757.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
               return 0;
            } else {
               int local4_5_mb91373632e8c1757 = this.spawnChance;
               this.spawnChance = Mth.clamp(this.spawnChance + 25, 25, 75);
               this.serverLevelData.setWanderingTraderSpawnChance(this.spawnChance);
               if (this.random.nextInt(100) > local4_5_mb91373632e8c1757) {
                  return 0;
               } else if (this.spawn(arg0_mb91373632e8c1757)) {
                  this.spawnChance = 25;
                  return 1;
               } else {
                  return 0;
               }
            }
         }
      }
   }

   private boolean hasEnoughSpace(BlockGetter arg0_mc54c789c8d098945, BlockPos arg1_mc54c789c8d098945) {
      for (BlockPos local4_2_mc54c789c8d098945 : BlockPos.betweenClosed(arg1_mc54c789c8d098945, arg1_mc54c789c8d098945.offset(1, 2, 1))) {
         if (!arg0_mc54c789c8d098945.getBlockState(local4_2_mc54c789c8d098945).getCollisionShape(arg0_mc54c789c8d098945, local4_2_mc54c789c8d098945).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   @Nullable
   private BlockPos findSpawnPositionNear(LevelReader arg0_mb9645e01306274a3, BlockPos arg1_mb9645e01306274a3, int arg2_mb9645e01306274a3) {
      BlockPos local4_1_mb9645e01306274a3 = null;
      SpawnPlacementType local5_2_mb9645e01306274a3 = SpawnPlacements.getPlacementType(EntityType.WANDERING_TRADER);

      for (int local6_3_mb9645e01306274a3 = 0; local6_3_mb9645e01306274a3 < 10; local6_3_mb9645e01306274a3++) {
         int local7_4_mb9645e01306274a3 = arg1_mb9645e01306274a3.getX() + this.random.nextInt(arg2_mb9645e01306274a3 * 2) - arg2_mb9645e01306274a3;
         int local8_5_mb9645e01306274a3 = arg1_mb9645e01306274a3.getZ() + this.random.nextInt(arg2_mb9645e01306274a3 * 2) - arg2_mb9645e01306274a3;
         int local9_6_mb9645e01306274a3 = arg0_mb9645e01306274a3.getHeight(
            Heightmap.Types.WORLD_SURFACE, local7_4_mb9645e01306274a3, local8_5_mb9645e01306274a3
         );
         BlockPos local10_7_mb9645e01306274a3 = new BlockPos(local7_4_mb9645e01306274a3, local9_6_mb9645e01306274a3, local8_5_mb9645e01306274a3);
         if (local5_2_mb9645e01306274a3.isSpawnPositionOk(arg0_mb9645e01306274a3, local10_7_mb9645e01306274a3, EntityType.WANDERING_TRADER)) {
            local4_1_mb9645e01306274a3 = local10_7_mb9645e01306274a3;
            break;
         }
      }

      return local4_1_mb9645e01306274a3;
   }
}

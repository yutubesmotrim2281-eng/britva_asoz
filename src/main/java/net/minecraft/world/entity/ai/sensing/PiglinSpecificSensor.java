package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

public class PiglinSpecificSensor extends Sensor<LivingEntity> {
   private static Optional<BlockPos> findNearestRepellent(ServerLevel arg0_m6ec865aca1960fc2, LivingEntity arg1_m6ec865aca1960fc2) {
      return BlockPos.findClosestMatch(
         arg1_m6ec865aca1960fc2.blockPosition(), 8, 4, arg1_m4063c3b9aeca39fb -> isValidRepellent(arg0_m6ec865aca1960fc2, arg1_m4063c3b9aeca39fb)
      );
   }

   private static boolean isValidRepellent(ServerLevel arg0_ma0ef55410407141d, BlockPos arg1_ma0ef55410407141d) {
      BlockState local2_1_ma0ef55410407141d = arg0_ma0ef55410407141d.getBlockState(arg1_ma0ef55410407141d);
      boolean local3_2_ma0ef55410407141d = local2_1_ma0ef55410407141d.is(BlockTags.PIGLIN_REPELLENTS);
      return local3_2_ma0ef55410407141d && local2_1_ma0ef55410407141d.is(Blocks.SOUL_CAMPFIRE)
         ? CampfireBlock.isLitCampfire(local2_1_ma0ef55410407141d)
         : local3_2_ma0ef55410407141d;
   }

   @Override
   protected void doTick(ServerLevel arg0_ma6cd33ae2970f69d, LivingEntity arg1_ma6cd33ae2970f69d) {
      Brain<?> local3_1_ma6cd33ae2970f69d = arg1_ma6cd33ae2970f69d.getBrain();
      local3_1_ma6cd33ae2970f69d.setMemory(MemoryModuleType.NEAREST_REPELLENT, findNearestRepellent(arg0_ma6cd33ae2970f69d, arg1_ma6cd33ae2970f69d));
      Optional<Mob> local4_2_ma6cd33ae2970f69d = Optional.empty();
      Optional<Hoglin> local5_3_ma6cd33ae2970f69d = Optional.empty();
      Optional<Hoglin> local6_4_ma6cd33ae2970f69d = Optional.empty();
      Optional<Piglin> local7_5_ma6cd33ae2970f69d = Optional.empty();
      Optional<LivingEntity> local8_6_ma6cd33ae2970f69d = Optional.empty();
      Optional<Player> local9_7_ma6cd33ae2970f69d = Optional.empty();
      Optional<Player> local10_8_ma6cd33ae2970f69d = Optional.empty();
      int local11_9_ma6cd33ae2970f69d = 0;
      List<AbstractPiglin> local12_10_ma6cd33ae2970f69d = Lists.newArrayList();
      List<AbstractPiglin> local13_11_ma6cd33ae2970f69d = Lists.newArrayList();
      NearestVisibleLivingEntities local14_12_ma6cd33ae2970f69d = local3_1_ma6cd33ae2970f69d.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
         .orElse(NearestVisibleLivingEntities.empty());

      for (LivingEntity local16_14_ma6cd33ae2970f69d : local14_12_ma6cd33ae2970f69d.findAll(arg0_mea4f5f493a9ad8a0 -> true)) {
         if (local16_14_ma6cd33ae2970f69d instanceof Hoglin local18_15_ma6cd33ae2970f69d) {
            if (local18_15_ma6cd33ae2970f69d.isBaby() && local6_4_ma6cd33ae2970f69d.isEmpty()) {
               local6_4_ma6cd33ae2970f69d = Optional.of(local18_15_ma6cd33ae2970f69d);
            } else if (local18_15_ma6cd33ae2970f69d.isAdult()) {
               local11_9_ma6cd33ae2970f69d++;
               if (local5_3_ma6cd33ae2970f69d.isEmpty() && local18_15_ma6cd33ae2970f69d.canBeHunted()) {
                  local5_3_ma6cd33ae2970f69d = Optional.of(local18_15_ma6cd33ae2970f69d);
               }
            }
         } else if (local16_14_ma6cd33ae2970f69d instanceof PiglinBrute local17_19_ma6cd33ae2970f69d) {
            local12_10_ma6cd33ae2970f69d.add(local17_19_ma6cd33ae2970f69d);
         } else if (local16_14_ma6cd33ae2970f69d instanceof Piglin local18_21_ma6cd33ae2970f69d) {
            if (local18_21_ma6cd33ae2970f69d.isBaby() && local7_5_ma6cd33ae2970f69d.isEmpty()) {
               local7_5_ma6cd33ae2970f69d = Optional.of(local18_21_ma6cd33ae2970f69d);
            } else if (local18_21_ma6cd33ae2970f69d.isAdult()) {
               local12_10_ma6cd33ae2970f69d.add(local18_21_ma6cd33ae2970f69d);
            }
         } else if (local16_14_ma6cd33ae2970f69d instanceof Player local18_25_ma6cd33ae2970f69d) {
            if (local9_7_ma6cd33ae2970f69d.isEmpty()
               && !PiglinAi.isWearingSafeArmor(local18_25_ma6cd33ae2970f69d)
               && arg1_ma6cd33ae2970f69d.canAttack(local16_14_ma6cd33ae2970f69d)) {
               local9_7_ma6cd33ae2970f69d = Optional.of(local18_25_ma6cd33ae2970f69d);
            }

            if (local10_8_ma6cd33ae2970f69d.isEmpty()
               && !local18_25_ma6cd33ae2970f69d.isSpectator()
               && PiglinAi.isPlayerHoldingLovedItem(local18_25_ma6cd33ae2970f69d)) {
               local10_8_ma6cd33ae2970f69d = Optional.of(local18_25_ma6cd33ae2970f69d);
            }
         } else if (!local4_2_ma6cd33ae2970f69d.isEmpty()
            || !(local16_14_ma6cd33ae2970f69d instanceof WitherSkeleton) && !(local16_14_ma6cd33ae2970f69d instanceof WitherBoss)) {
            if (local8_6_ma6cd33ae2970f69d.isEmpty() && PiglinAi.isZombified(local16_14_ma6cd33ae2970f69d.getType())) {
               local8_6_ma6cd33ae2970f69d = Optional.of(local16_14_ma6cd33ae2970f69d);
            }
         } else {
            local4_2_ma6cd33ae2970f69d = Optional.of((Mob)local16_14_ma6cd33ae2970f69d);
         }
      }

      for (LivingEntity local16_34_ma6cd33ae2970f69d : local3_1_ma6cd33ae2970f69d.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES)
         .orElse(ImmutableList.of())) {
         if (local16_34_ma6cd33ae2970f69d instanceof AbstractPiglin local17_35_ma6cd33ae2970f69d && local17_35_ma6cd33ae2970f69d.isAdult()) {
            local13_11_ma6cd33ae2970f69d.add(local17_35_ma6cd33ae2970f69d);
         }
      }

      local3_1_ma6cd33ae2970f69d.setMemory(MemoryModuleType.NEAREST_VISIBLE_NEMESIS, local4_2_ma6cd33ae2970f69d);
      local3_1_ma6cd33ae2970f69d.setMemory(MemoryModuleType.NEAREST_VISIBLE_HUNTABLE_HOGLIN, local5_3_ma6cd33ae2970f69d);
      local3_1_ma6cd33ae2970f69d.setMemory(MemoryModuleType.NEAREST_VISIBLE_BABY_HOGLIN, local6_4_ma6cd33ae2970f69d);
      local3_1_ma6cd33ae2970f69d.setMemory(MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED, local8_6_ma6cd33ae2970f69d);
      local3_1_ma6cd33ae2970f69d.setMemory(MemoryModuleType.NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD, local9_7_ma6cd33ae2970f69d);
      local3_1_ma6cd33ae2970f69d.setMemory(MemoryModuleType.NEAREST_PLAYER_HOLDING_WANTED_ITEM, local10_8_ma6cd33ae2970f69d);
      local3_1_ma6cd33ae2970f69d.setMemory(MemoryModuleType.NEARBY_ADULT_PIGLINS, local13_11_ma6cd33ae2970f69d);
      local3_1_ma6cd33ae2970f69d.setMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS, local12_10_ma6cd33ae2970f69d);
      local3_1_ma6cd33ae2970f69d.setMemory(MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT, local12_10_ma6cd33ae2970f69d.size());
      local3_1_ma6cd33ae2970f69d.setMemory(MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT, local11_9_ma6cd33ae2970f69d);
   }

   @Override
   public Set<MemoryModuleType<?>> requires() {
      return ImmutableSet.of(
         MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
         MemoryModuleType.NEAREST_LIVING_ENTITIES,
         MemoryModuleType.NEAREST_VISIBLE_NEMESIS,
         MemoryModuleType.NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD,
         MemoryModuleType.NEAREST_PLAYER_HOLDING_WANTED_ITEM,
         MemoryModuleType.NEAREST_VISIBLE_HUNTABLE_HOGLIN,
         MemoryModuleType.NEAREST_VISIBLE_BABY_HOGLIN,
         MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS,
         MemoryModuleType.NEARBY_ADULT_PIGLINS,
         MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT,
         MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT,
         MemoryModuleType.NEAREST_REPELLENT
      );
   }
}

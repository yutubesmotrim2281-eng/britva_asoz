package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class HarvestFarmland extends Behavior<Villager> {
   private static final int HARVEST_DURATION = 200;
   public static final float SPEED_MODIFIER = 0.5F;
   @Nullable
   private BlockPos aboveFarmlandPos;
   private long nextOkStartTime;
   private int timeWorkedSoFar;
   private final List<BlockPos> validFarmlandAroundVillager = Lists.newArrayList();

   protected void tick(ServerLevel arg0_mdc067461e6b3139f, Villager arg1_mdc067461e6b3139f, long arg2_mdc067461e6b3139f) {
      if (this.aboveFarmlandPos == null || this.aboveFarmlandPos.closerToCenterThan(arg1_mdc067461e6b3139f.position(), 1.0)) {
         if (this.aboveFarmlandPos != null && arg2_mdc067461e6b3139f > this.nextOkStartTime) {
            BlockState local5_2_mdc067461e6b3139f = arg0_mdc067461e6b3139f.getBlockState(this.aboveFarmlandPos);
            Block local6_3_mdc067461e6b3139f = local5_2_mdc067461e6b3139f.getBlock();
            Block local7_4_mdc067461e6b3139f = arg0_mdc067461e6b3139f.getBlockState(this.aboveFarmlandPos.below()).getBlock();
            if (local6_3_mdc067461e6b3139f instanceof CropBlock && ((CropBlock)local6_3_mdc067461e6b3139f).isMaxAge(local5_2_mdc067461e6b3139f)) {
               arg0_mdc067461e6b3139f.destroyBlock(this.aboveFarmlandPos, true, arg1_mdc067461e6b3139f);
            }

            if (local5_2_mdc067461e6b3139f.isAir() && local7_4_mdc067461e6b3139f instanceof FarmBlock && arg1_mdc067461e6b3139f.hasFarmSeeds()) {
               SimpleContainer local8_6_mdc067461e6b3139f = arg1_mdc067461e6b3139f.getInventory();

               for (int local9_7_mdc067461e6b3139f = 0;
                  local9_7_mdc067461e6b3139f < local8_6_mdc067461e6b3139f.getContainerSize();
                  local9_7_mdc067461e6b3139f++
               ) {
                  ItemStack local10_8_mdc067461e6b3139f = local8_6_mdc067461e6b3139f.getItem(local9_7_mdc067461e6b3139f);
                  boolean local11_9_mdc067461e6b3139f = false;
                  if (!local10_8_mdc067461e6b3139f.isEmpty()
                     && local10_8_mdc067461e6b3139f.is(ItemTags.VILLAGER_PLANTABLE_SEEDS)
                     && local10_8_mdc067461e6b3139f.getItem() instanceof BlockItem local12_10_mdc067461e6b3139f) {
                     BlockState local13_11_mdc067461e6b3139f = local12_10_mdc067461e6b3139f.getBlock().defaultBlockState();
                     arg0_mdc067461e6b3139f.setBlockAndUpdate(this.aboveFarmlandPos, local13_11_mdc067461e6b3139f);
                     arg0_mdc067461e6b3139f.gameEvent(
                        GameEvent.BLOCK_PLACE, this.aboveFarmlandPos, GameEvent.Context.of(arg1_mdc067461e6b3139f, local13_11_mdc067461e6b3139f)
                     );
                     local11_9_mdc067461e6b3139f = true;
                  }

                  if (local11_9_mdc067461e6b3139f) {
                     arg0_mdc067461e6b3139f.playSound(
                        null,
                        this.aboveFarmlandPos.getX(),
                        this.aboveFarmlandPos.getY(),
                        this.aboveFarmlandPos.getZ(),
                        SoundEvents.CROP_PLANTED,
                        SoundSource.BLOCKS,
                        1.0F,
                        1.0F
                     );
                     local10_8_mdc067461e6b3139f.shrink(1);
                     if (local10_8_mdc067461e6b3139f.isEmpty()) {
                        local8_6_mdc067461e6b3139f.setItem(local9_7_mdc067461e6b3139f, ItemStack.EMPTY);
                     }
                     break;
                  }
               }
            }

            if (local6_3_mdc067461e6b3139f instanceof CropBlock && !((CropBlock)local6_3_mdc067461e6b3139f).isMaxAge(local5_2_mdc067461e6b3139f)) {
               this.validFarmlandAroundVillager.remove(this.aboveFarmlandPos);
               this.aboveFarmlandPos = this.getValidFarmland(arg0_mdc067461e6b3139f);
               if (this.aboveFarmlandPos != null) {
                  this.nextOkStartTime = arg2_mdc067461e6b3139f + 20L;
                  arg1_mdc067461e6b3139f.getBrain()
                     .setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(new BlockPosTracker(this.aboveFarmlandPos), 0.5F, 1));
                  arg1_mdc067461e6b3139f.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(this.aboveFarmlandPos));
               }
            }
         }

         this.timeWorkedSoFar++;
      }
   }

   protected boolean canStillUse(ServerLevel arg0_md0e01ef7445139fe, Villager arg1_md0e01ef7445139fe, long arg2_md0e01ef7445139fe) {
      return this.timeWorkedSoFar < 200;
   }

   protected void start(ServerLevel arg0_m1b9b7a915ad79915, Villager arg1_m1b9b7a915ad79915, long arg2_m1b9b7a915ad79915) {
      if (arg2_m1b9b7a915ad79915 > this.nextOkStartTime && this.aboveFarmlandPos != null) {
         arg1_m1b9b7a915ad79915.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(this.aboveFarmlandPos));
         arg1_m1b9b7a915ad79915.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(new BlockPosTracker(this.aboveFarmlandPos), 0.5F, 1));
      }
   }

   private boolean validPos(BlockPos arg0_m2312c5a44afc0fb6, ServerLevel arg1_m2312c5a44afc0fb6) {
      BlockState local3_1_m2312c5a44afc0fb6 = arg1_m2312c5a44afc0fb6.getBlockState(arg0_m2312c5a44afc0fb6);
      Block local4_2_m2312c5a44afc0fb6 = local3_1_m2312c5a44afc0fb6.getBlock();
      Block local5_3_m2312c5a44afc0fb6 = arg1_m2312c5a44afc0fb6.getBlockState(arg0_m2312c5a44afc0fb6.below()).getBlock();
      return local4_2_m2312c5a44afc0fb6 instanceof CropBlock && ((CropBlock)local4_2_m2312c5a44afc0fb6).isMaxAge(local3_1_m2312c5a44afc0fb6)
         || local3_1_m2312c5a44afc0fb6.isAir() && local5_3_m2312c5a44afc0fb6 instanceof FarmBlock;
   }

   protected void stop(ServerLevel arg0_m80d9b7d396bc0d11, Villager arg1_m80d9b7d396bc0d11, long arg2_m80d9b7d396bc0d11) {
      arg1_m80d9b7d396bc0d11.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
      arg1_m80d9b7d396bc0d11.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
      this.timeWorkedSoFar = 0;
      this.nextOkStartTime = arg2_m80d9b7d396bc0d11 + 40L;
   }

   @Nullable
   private BlockPos getValidFarmland(ServerLevel arg0_m857ee23b15105b77) {
      return this.validFarmlandAroundVillager.isEmpty()
         ? null
         : this.validFarmlandAroundVillager.get(arg0_m857ee23b15105b77.getRandom().nextInt(this.validFarmlandAroundVillager.size()));
   }

   public HarvestFarmland() {
      super(
         ImmutableMap.of(
            MemoryModuleType.LOOK_TARGET,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.WALK_TARGET,
            MemoryStatus.VALUE_ABSENT,
            MemoryModuleType.SECONDARY_JOB_SITE,
            MemoryStatus.VALUE_PRESENT
         )
      );
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m8f4c055d33da88ec, Villager arg1_m8f4c055d33da88ec) {
      if (!arg0_m8f4c055d33da88ec.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
         return false;
      }

      if (arg1_m8f4c055d33da88ec.getVillagerData().getProfession() != VillagerProfession.FARMER) {
         return false;
      }

      BlockPos.MutableBlockPos local3_3_m8f4c055d33da88ec = arg1_m8f4c055d33da88ec.blockPosition().mutable();
      this.validFarmlandAroundVillager.clear();

      for (int local4_4_m8f4c055d33da88ec = -1; local4_4_m8f4c055d33da88ec <= 1; local4_4_m8f4c055d33da88ec++) {
         for (int local5_5_m8f4c055d33da88ec = -1; local5_5_m8f4c055d33da88ec <= 1; local5_5_m8f4c055d33da88ec++) {
            for (int local6_6_m8f4c055d33da88ec = -1; local6_6_m8f4c055d33da88ec <= 1; local6_6_m8f4c055d33da88ec++) {
               local3_3_m8f4c055d33da88ec.set(
                  arg1_m8f4c055d33da88ec.getX() + local4_4_m8f4c055d33da88ec,
                  arg1_m8f4c055d33da88ec.getY() + local5_5_m8f4c055d33da88ec,
                  arg1_m8f4c055d33da88ec.getZ() + local6_6_m8f4c055d33da88ec
               );
               if (this.validPos(local3_3_m8f4c055d33da88ec, arg0_m8f4c055d33da88ec)) {
                  this.validFarmlandAroundVillager.add(new BlockPos(local3_3_m8f4c055d33da88ec));
               }
            }
         }
      }

      this.aboveFarmlandPos = this.getValidFarmland(arg0_m8f4c055d33da88ec);
      return this.aboveFarmlandPos != null;
   }
}

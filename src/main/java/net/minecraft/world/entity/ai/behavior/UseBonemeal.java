package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

public class UseBonemeal extends Behavior<Villager> {
   private static final int BONEMEALING_DURATION = 80;
   private long nextWorkCycleTime;
   private long lastBonemealingSession;
   private int timeWorkedSoFar;
   private Optional<BlockPos> cropPos = Optional.empty();

   public UseBonemeal() {
      super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
   }

   protected void stop(ServerLevel arg0_m73965e115b2b06ca, Villager arg1_m73965e115b2b06ca, long arg2_m73965e115b2b06ca) {
      arg1_m73965e115b2b06ca.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
      this.lastBonemealingSession = arg1_m73965e115b2b06ca.tickCount;
   }

   private boolean validPos(BlockPos arg0_m705f353b4a80058e, ServerLevel arg1_m705f353b4a80058e) {
      BlockState local3_1_m705f353b4a80058e = arg1_m705f353b4a80058e.getBlockState(arg0_m705f353b4a80058e);
      Block local4_2_m705f353b4a80058e = local3_1_m705f353b4a80058e.getBlock();
      return local4_2_m705f353b4a80058e instanceof CropBlock && !((CropBlock)local4_2_m705f353b4a80058e).isMaxAge(local3_1_m705f353b4a80058e);
   }

   protected void start(ServerLevel arg0_m2aa248af88f88928, Villager arg1_m2aa248af88f88928, long arg2_m2aa248af88f88928) {
      this.setCurrentCropAsTarget(arg1_m2aa248af88f88928);
      arg1_m2aa248af88f88928.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BONE_MEAL));
      this.nextWorkCycleTime = arg2_m2aa248af88f88928;
      this.timeWorkedSoFar = 0;
   }

   private Optional<BlockPos> pickNextTarget(ServerLevel arg0_mef81e981df2c88ab, Villager arg1_mef81e981df2c88ab) {
      BlockPos.MutableBlockPos local3_1_mef81e981df2c88ab = new BlockPos.MutableBlockPos();
      Optional<BlockPos> local4_2_mef81e981df2c88ab = Optional.empty();
      int local5_3_mef81e981df2c88ab = 0;

      for (int local6_4_mef81e981df2c88ab = -1; local6_4_mef81e981df2c88ab <= 1; local6_4_mef81e981df2c88ab++) {
         for (int local7_5_mef81e981df2c88ab = -1; local7_5_mef81e981df2c88ab <= 1; local7_5_mef81e981df2c88ab++) {
            for (int local8_6_mef81e981df2c88ab = -1; local8_6_mef81e981df2c88ab <= 1; local8_6_mef81e981df2c88ab++) {
               local3_1_mef81e981df2c88ab.setWithOffset(
                  arg1_mef81e981df2c88ab.blockPosition(), local6_4_mef81e981df2c88ab, local7_5_mef81e981df2c88ab, local8_6_mef81e981df2c88ab
               );
               if (this.validPos(local3_1_mef81e981df2c88ab, arg0_mef81e981df2c88ab)) {
                  if (arg0_mef81e981df2c88ab.random.nextInt(++local5_3_mef81e981df2c88ab) == 0) {
                     local4_2_mef81e981df2c88ab = Optional.of(local3_1_mef81e981df2c88ab.immutable());
                  }
               }
            }
         }
      }

      return local4_2_mef81e981df2c88ab;
   }

   private void setCurrentCropAsTarget(Villager arg0_mdc6d5d8733d3f60e) {
      this.cropPos.ifPresent(arg1_m020f50991c68b58b -> {
         BlockPosTracker local2_1_m020f50991c68b58b = new BlockPosTracker(arg1_m020f50991c68b58b);
         arg0_mdc6d5d8733d3f60e.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, local2_1_m020f50991c68b58b);
         arg0_mdc6d5d8733d3f60e.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(local2_1_m020f50991c68b58b, 0.5F, 1));
      });
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m6d1df2f0d71de33b, Villager arg1_m6d1df2f0d71de33b) {
      if (arg1_m6d1df2f0d71de33b.tickCount % 10 == 0
         && (this.lastBonemealingSession == 0L || this.lastBonemealingSession + 160L <= arg1_m6d1df2f0d71de33b.tickCount)) {
         if (arg1_m6d1df2f0d71de33b.getInventory().countItem(Items.BONE_MEAL) <= 0) {
            return false;
         }

         this.cropPos = this.pickNextTarget(arg0_m6d1df2f0d71de33b, arg1_m6d1df2f0d71de33b);
         return this.cropPos.isPresent();
      } else {
         return false;
      }
   }

   protected void tick(ServerLevel arg0_md6623957c8b1b2ba, Villager arg1_md6623957c8b1b2ba, long arg2_md6623957c8b1b2ba) {
      BlockPos local5_1_md6623957c8b1b2ba = this.cropPos.get();
      if (arg2_md6623957c8b1b2ba >= this.nextWorkCycleTime && local5_1_md6623957c8b1b2ba.closerToCenterThan(arg1_md6623957c8b1b2ba.position(), 1.0)) {
         ItemStack local6_2_md6623957c8b1b2ba = ItemStack.EMPTY;
         SimpleContainer local7_3_md6623957c8b1b2ba = arg1_md6623957c8b1b2ba.getInventory();
         int local8_4_md6623957c8b1b2ba = local7_3_md6623957c8b1b2ba.getContainerSize();

         for (int local9_5_md6623957c8b1b2ba = 0; local9_5_md6623957c8b1b2ba < local8_4_md6623957c8b1b2ba; local9_5_md6623957c8b1b2ba++) {
            ItemStack local10_6_md6623957c8b1b2ba = local7_3_md6623957c8b1b2ba.getItem(local9_5_md6623957c8b1b2ba);
            if (local10_6_md6623957c8b1b2ba.is(Items.BONE_MEAL)) {
               local6_2_md6623957c8b1b2ba = local10_6_md6623957c8b1b2ba;
               break;
            }
         }

         if (!local6_2_md6623957c8b1b2ba.isEmpty() && BoneMealItem.growCrop(local6_2_md6623957c8b1b2ba, arg0_md6623957c8b1b2ba, local5_1_md6623957c8b1b2ba)) {
            arg0_md6623957c8b1b2ba.levelEvent(1505, local5_1_md6623957c8b1b2ba, 15);
            this.cropPos = this.pickNextTarget(arg0_md6623957c8b1b2ba, arg1_md6623957c8b1b2ba);
            this.setCurrentCropAsTarget(arg1_md6623957c8b1b2ba);
            this.nextWorkCycleTime = arg2_md6623957c8b1b2ba + 40L;
         }

         this.timeWorkedSoFar++;
      }
   }

   protected boolean canStillUse(ServerLevel arg0_m67ac296ca2bc7d72, Villager arg1_m67ac296ca2bc7d72, long arg2_m67ac296ca2bc7d72) {
      return this.timeWorkedSoFar < 80 && this.cropPos.isPresent();
   }
}

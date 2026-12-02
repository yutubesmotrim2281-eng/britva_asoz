package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;

public class ShowTradesToPlayer extends Behavior<Villager> {
   private static final int MAX_LOOK_TIME = 900;
   private static final int STARTING_LOOK_TIME = 40;
   @Nullable
   private ItemStack playerItemStack;
   private final List<ItemStack> displayItems = Lists.newArrayList();
   private int cycleCounter;
   private int displayIndex;
   private int lookTime;

   private void displayFirstItem(Villager arg0_madebb6a610a376ff) {
      displayAsHeldItem(arg0_madebb6a610a376ff, this.displayItems.get(0));
   }

   private boolean playerItemStackMatchesCostOfOffer(MerchantOffer arg0_m616fbad017a0b05c) {
      return ItemStack.isSameItem(this.playerItemStack, arg0_m616fbad017a0b05c.getCostA())
         || ItemStack.isSameItem(this.playerItemStack, arg0_m616fbad017a0b05c.getCostB());
   }

   public void start(ServerLevel arg0_m856c4be2e68cb16f, Villager arg1_m856c4be2e68cb16f, long arg2_m856c4be2e68cb16f) {
      super.start(arg0_m856c4be2e68cb16f, arg1_m856c4be2e68cb16f, arg2_m856c4be2e68cb16f);
      this.lookAtTarget(arg1_m856c4be2e68cb16f);
      this.cycleCounter = 0;
      this.displayIndex = 0;
      this.lookTime = 40;
   }

   private LivingEntity lookAtTarget(Villager arg0_m56e4f7f532367115) {
      Brain<?> local2_1_m56e4f7f532367115 = arg0_m56e4f7f532367115.getBrain();
      LivingEntity local3_2_m56e4f7f532367115 = local2_1_m56e4f7f532367115.getMemory(MemoryModuleType.INTERACTION_TARGET).get();
      local2_1_m56e4f7f532367115.setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(local3_2_m56e4f7f532367115, true));
      return local3_2_m56e4f7f532367115;
   }

   private void updateDisplayItems(Villager arg0_m0889ffc30b51792c) {
      for (MerchantOffer local3_2_m0889ffc30b51792c : arg0_m0889ffc30b51792c.getOffers()) {
         if (!local3_2_m0889ffc30b51792c.isOutOfStock() && this.playerItemStackMatchesCostOfOffer(local3_2_m0889ffc30b51792c)) {
            this.displayItems.add(local3_2_m0889ffc30b51792c.assemble());
         }
      }
   }

   public void stop(ServerLevel arg0_m8860c15150636d3c, Villager arg1_m8860c15150636d3c, long arg2_m8860c15150636d3c) {
      super.stop(arg0_m8860c15150636d3c, arg1_m8860c15150636d3c, arg2_m8860c15150636d3c);
      arg1_m8860c15150636d3c.getBrain().eraseMemory(MemoryModuleType.INTERACTION_TARGET);
      clearHeldItem(arg1_m8860c15150636d3c);
      this.playerItemStack = null;
   }

   private void findItemsToDisplay(LivingEntity arg0_m51edc7e753647f91, Villager arg1_m51edc7e753647f91) {
      boolean local3_1_m51edc7e753647f91 = false;
      ItemStack local4_2_m51edc7e753647f91 = arg0_m51edc7e753647f91.getMainHandItem();
      if (this.playerItemStack == null || !ItemStack.isSameItem(this.playerItemStack, local4_2_m51edc7e753647f91)) {
         this.playerItemStack = local4_2_m51edc7e753647f91;
         local3_1_m51edc7e753647f91 = true;
         this.displayItems.clear();
      }

      if (local3_1_m51edc7e753647f91 && !this.playerItemStack.isEmpty()) {
         this.updateDisplayItems(arg1_m51edc7e753647f91);
         if (!this.displayItems.isEmpty()) {
            this.lookTime = 900;
            this.displayFirstItem(arg1_m51edc7e753647f91);
         }
      }
   }

   public void tick(ServerLevel arg0_ma2de3e2bfd0c01a5, Villager arg1_ma2de3e2bfd0c01a5, long arg2_ma2de3e2bfd0c01a5) {
      LivingEntity local5_1_ma2de3e2bfd0c01a5 = this.lookAtTarget(arg1_ma2de3e2bfd0c01a5);
      this.findItemsToDisplay(local5_1_ma2de3e2bfd0c01a5, arg1_ma2de3e2bfd0c01a5);
      if (!this.displayItems.isEmpty()) {
         this.displayCyclingItems(arg1_ma2de3e2bfd0c01a5);
      } else {
         clearHeldItem(arg1_ma2de3e2bfd0c01a5);
         this.lookTime = Math.min(this.lookTime, 40);
      }

      this.lookTime--;
   }

   public boolean canStillUse(ServerLevel arg0_m5bfcc351d09e5d77, Villager arg1_m5bfcc351d09e5d77, long arg2_m5bfcc351d09e5d77) {
      return this.checkExtraStartConditions(arg0_m5bfcc351d09e5d77, arg1_m5bfcc351d09e5d77)
         && this.lookTime > 0
         && arg1_m5bfcc351d09e5d77.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).isPresent();
   }

   private static void displayAsHeldItem(Villager arg0_m770ccd712c9638e3, ItemStack arg1_m770ccd712c9638e3) {
      arg0_m770ccd712c9638e3.setItemSlot(EquipmentSlot.MAINHAND, arg1_m770ccd712c9638e3);
      arg0_m770ccd712c9638e3.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
   }

   private void displayCyclingItems(Villager arg0_ma9c1c143c0819306) {
      if (this.displayItems.size() >= 2 && ++this.cycleCounter >= 40) {
         this.displayIndex++;
         this.cycleCounter = 0;
         if (this.displayIndex > this.displayItems.size() - 1) {
            this.displayIndex = 0;
         }

         displayAsHeldItem(arg0_ma9c1c143c0819306, this.displayItems.get(this.displayIndex));
      }
   }

   public ShowTradesToPlayer(int arg0_m23a652b9b03269fa, int arg1_m23a652b9b03269fa) {
      super(ImmutableMap.of(MemoryModuleType.INTERACTION_TARGET, MemoryStatus.VALUE_PRESENT), arg0_m23a652b9b03269fa, arg1_m23a652b9b03269fa);
   }

   public boolean checkExtraStartConditions(ServerLevel arg0_mf59f7e16d582ea62, Villager arg1_mf59f7e16d582ea62) {
      Brain<?> local3_1_mf59f7e16d582ea62 = arg1_mf59f7e16d582ea62.getBrain();
      if (local3_1_mf59f7e16d582ea62.getMemory(MemoryModuleType.INTERACTION_TARGET).isEmpty()) {
         return false;
      }

      LivingEntity local4_3_mf59f7e16d582ea62 = local3_1_mf59f7e16d582ea62.getMemory(MemoryModuleType.INTERACTION_TARGET).get();
      return local4_3_mf59f7e16d582ea62.getType() == EntityType.PLAYER
         && arg1_mf59f7e16d582ea62.isAlive()
         && local4_3_mf59f7e16d582ea62.isAlive()
         && !arg1_mf59f7e16d582ea62.isBaby()
         && arg1_mf59f7e16d582ea62.distanceToSqr(local4_3_mf59f7e16d582ea62) <= 17.0;
   }

   private static void clearHeldItem(Villager arg0_m1db561aa61ca422f) {
      arg0_m1db561aa61ca422f.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
      arg0_m1db561aa61ca422f.setDropChance(EquipmentSlot.MAINHAND, 0.085F);
   }
}

package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TradeWithVillager extends Behavior<Villager> {
   private Set<Item> trades = ImmutableSet.of();

   protected void tick(ServerLevel arg0_m775fd367406d9cb5, Villager arg1_m775fd367406d9cb5, long arg2_m775fd367406d9cb5) {
      Villager local5_1_m775fd367406d9cb5 = (Villager)arg1_m775fd367406d9cb5.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).get();
      if (!(arg1_m775fd367406d9cb5.distanceToSqr(local5_1_m775fd367406d9cb5) > 5.0)) {
         BehaviorUtils.lockGazeAndWalkToEachOther(arg1_m775fd367406d9cb5, local5_1_m775fd367406d9cb5, 0.5F, 2);
         arg1_m775fd367406d9cb5.gossip(arg0_m775fd367406d9cb5, local5_1_m775fd367406d9cb5, arg2_m775fd367406d9cb5);
         if (arg1_m775fd367406d9cb5.hasExcessFood()
            && (arg1_m775fd367406d9cb5.getVillagerData().getProfession() == VillagerProfession.FARMER || local5_1_m775fd367406d9cb5.wantsMoreFood())) {
            throwHalfStack(arg1_m775fd367406d9cb5, Villager.FOOD_POINTS.keySet(), local5_1_m775fd367406d9cb5);
         }

         if (local5_1_m775fd367406d9cb5.getVillagerData().getProfession() == VillagerProfession.FARMER
            && arg1_m775fd367406d9cb5.getInventory().countItem(Items.WHEAT) > Items.WHEAT.getDefaultMaxStackSize() / 2) {
            throwHalfStack(arg1_m775fd367406d9cb5, ImmutableSet.of(Items.WHEAT), local5_1_m775fd367406d9cb5);
         }

         if (!this.trades.isEmpty() && arg1_m775fd367406d9cb5.getInventory().hasAnyOf(this.trades)) {
            throwHalfStack(arg1_m775fd367406d9cb5, this.trades, local5_1_m775fd367406d9cb5);
         }
      }
   }

   protected void start(ServerLevel arg0_m944624f069fd6535, Villager arg1_m944624f069fd6535, long arg2_m944624f069fd6535) {
      Villager local5_1_m944624f069fd6535 = (Villager)arg1_m944624f069fd6535.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).get();
      BehaviorUtils.lockGazeAndWalkToEachOther(arg1_m944624f069fd6535, local5_1_m944624f069fd6535, 0.5F, 2);
      this.trades = figureOutWhatIAmWillingToTrade(arg1_m944624f069fd6535, local5_1_m944624f069fd6535);
   }

   private static void throwHalfStack(Villager arg0_ma3c92631d8b74ef5, Set<Item> arg1_ma3c92631d8b74ef5, LivingEntity arg2_ma3c92631d8b74ef5) {
      SimpleContainer local3_1_ma3c92631d8b74ef5 = arg0_ma3c92631d8b74ef5.getInventory();
      ItemStack local4_2_ma3c92631d8b74ef5 = ItemStack.EMPTY;

      for (int local5_3_ma3c92631d8b74ef5 = 0; local5_3_ma3c92631d8b74ef5 < local3_1_ma3c92631d8b74ef5.getContainerSize(); local5_3_ma3c92631d8b74ef5++) {
         ItemStack local6_4_ma3c92631d8b74ef5 = local3_1_ma3c92631d8b74ef5.getItem(local5_3_ma3c92631d8b74ef5);
         if (!local6_4_ma3c92631d8b74ef5.isEmpty()) {
            Item local7_5_ma3c92631d8b74ef5 = local6_4_ma3c92631d8b74ef5.getItem();
            if (arg1_ma3c92631d8b74ef5.contains(local7_5_ma3c92631d8b74ef5)) {
               int local8_6_ma3c92631d8b74ef5;
               if (local6_4_ma3c92631d8b74ef5.getCount() > local6_4_ma3c92631d8b74ef5.getMaxStackSize() / 2) {
                  local8_6_ma3c92631d8b74ef5 = local6_4_ma3c92631d8b74ef5.getCount() / 2;
               } else {
                  if (local6_4_ma3c92631d8b74ef5.getCount() <= 24) {
                     continue;
                  }

                  local8_6_ma3c92631d8b74ef5 = local6_4_ma3c92631d8b74ef5.getCount() - 24;
               }

               local6_4_ma3c92631d8b74ef5.shrink(local8_6_ma3c92631d8b74ef5);
               local4_2_ma3c92631d8b74ef5 = new ItemStack(local7_5_ma3c92631d8b74ef5, local8_6_ma3c92631d8b74ef5);
               break;
            }
         }
      }

      if (!local4_2_ma3c92631d8b74ef5.isEmpty()) {
         BehaviorUtils.throwItem(arg0_ma3c92631d8b74ef5, local4_2_ma3c92631d8b74ef5, arg2_ma3c92631d8b74ef5.position());
      }
   }

   protected void stop(ServerLevel arg0_mfed51e004b5af3a4, Villager arg1_mfed51e004b5af3a4, long arg2_mfed51e004b5af3a4) {
      arg1_mfed51e004b5af3a4.getBrain().eraseMemory(MemoryModuleType.INTERACTION_TARGET);
   }

   public TradeWithVillager() {
      super(
         ImmutableMap.of(
            MemoryModuleType.INTERACTION_TARGET, MemoryStatus.VALUE_PRESENT, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT
         )
      );
   }

   protected boolean canStillUse(ServerLevel arg0_mbb8e521c5cf3a5ec, Villager arg1_mbb8e521c5cf3a5ec, long arg2_mbb8e521c5cf3a5ec) {
      return this.checkExtraStartConditions(arg0_mbb8e521c5cf3a5ec, arg1_mbb8e521c5cf3a5ec);
   }

   protected boolean checkExtraStartConditions(ServerLevel arg0_m35e5db08aa3c066b, Villager arg1_m35e5db08aa3c066b) {
      return BehaviorUtils.targetIsValid(arg1_m35e5db08aa3c066b.getBrain(), MemoryModuleType.INTERACTION_TARGET, EntityType.VILLAGER);
   }

   private static Set<Item> figureOutWhatIAmWillingToTrade(Villager arg0_mad5e10d4ba245a1c, Villager arg1_mad5e10d4ba245a1c) {
      ImmutableSet<Item> local2_1_mad5e10d4ba245a1c = arg1_mad5e10d4ba245a1c.getVillagerData().getProfession().requestedItems();
      ImmutableSet<Item> local3_2_mad5e10d4ba245a1c = arg0_mad5e10d4ba245a1c.getVillagerData().getProfession().requestedItems();
      return local2_1_mad5e10d4ba245a1c.stream()
         .filter(arg1_maa87cdb0d7779fbf -> !local3_2_mad5e10d4ba245a1c.contains(arg1_maa87cdb0d7779fbf))
         .collect(Collectors.toSet());
   }
}

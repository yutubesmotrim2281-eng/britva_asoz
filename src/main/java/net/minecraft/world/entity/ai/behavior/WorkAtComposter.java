package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.state.BlockState;

public class WorkAtComposter extends WorkAtPoi {
   private static final List<Item> COMPOSTABLE_ITEMS = ImmutableList.of(Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS);

   private void spawnComposterFillEffects(
      ServerLevel arg0_m9d0d28cc49b9e331, BlockState arg1_m9d0d28cc49b9e331, BlockPos arg2_m9d0d28cc49b9e331, BlockState arg3_m9d0d28cc49b9e331
   ) {
      arg0_m9d0d28cc49b9e331.levelEvent(1500, arg2_m9d0d28cc49b9e331, arg3_m9d0d28cc49b9e331 != arg1_m9d0d28cc49b9e331 ? 1 : 0);
   }

   private void compostItems(
      ServerLevel arg0_m4b8d94faf28fe058, Villager arg1_m4b8d94faf28fe058, GlobalPos arg2_m4b8d94faf28fe058, BlockState arg3_m4b8d94faf28fe058
   ) {
      BlockPos local5_1_m4b8d94faf28fe058 = arg2_m4b8d94faf28fe058.pos();
      if (arg3_m4b8d94faf28fe058.getValue(ComposterBlock.LEVEL) == 8) {
         arg3_m4b8d94faf28fe058 = ComposterBlock.extractProduce(
            arg1_m4b8d94faf28fe058, arg3_m4b8d94faf28fe058, arg0_m4b8d94faf28fe058, local5_1_m4b8d94faf28fe058
         );
      }

      int local6_3_m4b8d94faf28fe058 = 20;
      int local7_4_m4b8d94faf28fe058 = 10;
      int[] local8_5_m4b8d94faf28fe058 = new int[COMPOSTABLE_ITEMS.size()];
      SimpleContainer local9_6_m4b8d94faf28fe058 = arg1_m4b8d94faf28fe058.getInventory();
      int local10_7_m4b8d94faf28fe058 = local9_6_m4b8d94faf28fe058.getContainerSize();
      BlockState local11_8_m4b8d94faf28fe058 = arg3_m4b8d94faf28fe058;

      for (int local12_9_m4b8d94faf28fe058 = local10_7_m4b8d94faf28fe058 - 1;
         local12_9_m4b8d94faf28fe058 >= 0 && local6_3_m4b8d94faf28fe058 > 0;
         local12_9_m4b8d94faf28fe058--
      ) {
         ItemStack local13_10_m4b8d94faf28fe058 = local9_6_m4b8d94faf28fe058.getItem(local12_9_m4b8d94faf28fe058);
         int local14_11_m4b8d94faf28fe058 = COMPOSTABLE_ITEMS.indexOf(local13_10_m4b8d94faf28fe058.getItem());
         if (local14_11_m4b8d94faf28fe058 != -1) {
            int local15_12_m4b8d94faf28fe058 = local13_10_m4b8d94faf28fe058.getCount();
            int local16_13_m4b8d94faf28fe058 = local8_5_m4b8d94faf28fe058[local14_11_m4b8d94faf28fe058] + local15_12_m4b8d94faf28fe058;
            local8_5_m4b8d94faf28fe058[local14_11_m4b8d94faf28fe058] = local16_13_m4b8d94faf28fe058;
            int local17_14_m4b8d94faf28fe058 = Math.min(Math.min(local16_13_m4b8d94faf28fe058 - 10, local6_3_m4b8d94faf28fe058), local15_12_m4b8d94faf28fe058);
            if (local17_14_m4b8d94faf28fe058 > 0) {
               local6_3_m4b8d94faf28fe058 -= local17_14_m4b8d94faf28fe058;

               for (int local18_15_m4b8d94faf28fe058 = 0; local18_15_m4b8d94faf28fe058 < local17_14_m4b8d94faf28fe058; local18_15_m4b8d94faf28fe058++) {
                  local11_8_m4b8d94faf28fe058 = ComposterBlock.insertItem(
                     arg1_m4b8d94faf28fe058, local11_8_m4b8d94faf28fe058, arg0_m4b8d94faf28fe058, local13_10_m4b8d94faf28fe058, local5_1_m4b8d94faf28fe058
                  );
                  if (local11_8_m4b8d94faf28fe058.getValue(ComposterBlock.LEVEL) == 7) {
                     this.spawnComposterFillEffects(arg0_m4b8d94faf28fe058, arg3_m4b8d94faf28fe058, local5_1_m4b8d94faf28fe058, local11_8_m4b8d94faf28fe058);
                     return;
                  }
               }
            }
         }
      }

      this.spawnComposterFillEffects(arg0_m4b8d94faf28fe058, arg3_m4b8d94faf28fe058, local5_1_m4b8d94faf28fe058, local11_8_m4b8d94faf28fe058);
   }

   private void makeBread(ServerLevel arg0_ma647a09b8dff056c, Villager arg1_ma647a09b8dff056c) {
      SimpleContainer local3_1_ma647a09b8dff056c = arg1_ma647a09b8dff056c.getInventory();
      if (local3_1_ma647a09b8dff056c.countItem(Items.BREAD) <= 36) {
         int local4_2_ma647a09b8dff056c = local3_1_ma647a09b8dff056c.countItem(Items.WHEAT);
         int local5_3_ma647a09b8dff056c = 3;
         int local6_4_ma647a09b8dff056c = 3;
         int local7_5_ma647a09b8dff056c = Math.min(3, local4_2_ma647a09b8dff056c / 3);
         if (local7_5_ma647a09b8dff056c != 0) {
            int local8_6_ma647a09b8dff056c = local7_5_ma647a09b8dff056c * 3;
            local3_1_ma647a09b8dff056c.removeItemType(Items.WHEAT, local8_6_ma647a09b8dff056c);
            ItemStack local9_7_ma647a09b8dff056c = local3_1_ma647a09b8dff056c.addItem(new ItemStack(Items.BREAD, local7_5_ma647a09b8dff056c));
            if (!local9_7_ma647a09b8dff056c.isEmpty()) {
               arg1_ma647a09b8dff056c.spawnAtLocation(arg0_ma647a09b8dff056c, local9_7_ma647a09b8dff056c, (float)0.5F);
            }
         }
      }
   }

   @Override
   protected void useWorkstation(ServerLevel arg0_m4f5c62fce89fe628, Villager arg1_m4f5c62fce89fe628) {
      Optional<GlobalPos> local3_1_m4f5c62fce89fe628 = arg1_m4f5c62fce89fe628.getBrain().getMemory(MemoryModuleType.JOB_SITE);
      if (!local3_1_m4f5c62fce89fe628.isEmpty()) {
         GlobalPos local4_2_m4f5c62fce89fe628 = local3_1_m4f5c62fce89fe628.get();
         BlockState local5_3_m4f5c62fce89fe628 = arg0_m4f5c62fce89fe628.getBlockState(local4_2_m4f5c62fce89fe628.pos());
         if (local5_3_m4f5c62fce89fe628.is(Blocks.COMPOSTER)) {
            this.makeBread(arg0_m4f5c62fce89fe628, arg1_m4f5c62fce89fe628);
            this.compostItems(arg0_m4f5c62fce89fe628, arg1_m4f5c62fce89fe628, local4_2_m4f5c62fce89fe628, local5_3_m4f5c62fce89fe628);
         }
      }
   }
}

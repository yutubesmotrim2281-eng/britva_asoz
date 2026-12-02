package net.minecraft.world.inventory;

import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;

public class CraftingMenu extends AbstractCraftingMenu {
   private static final int CRAFTING_GRID_WIDTH = 3;
   private static final int CRAFTING_GRID_HEIGHT = 3;
   public static final int RESULT_SLOT = 0;
   private static final int CRAFT_SLOT_START = 1;
   private static final int CRAFT_SLOT_COUNT = 9;
   private static final int CRAFT_SLOT_END = 10;
   private static final int INV_SLOT_START = 10;
   private static final int INV_SLOT_END = 37;
   private static final int USE_ROW_SLOT_START = 37;
   private static final int USE_ROW_SLOT_END = 46;
   private final ContainerLevelAccess access;
   private final Player player;
   private boolean placingRecipe;

   @Override
   public RecipeBookType getRecipeBookType() {
      return RecipeBookType.CRAFTING;
   }

   @Override
   public Slot getResultSlot() {
      return this.slots.get(0);
   }

   @Override
   public void finishPlacingRecipe(ServerLevel arg0_ma06d3e1bece82cec, RecipeHolder<CraftingRecipe> arg1_ma06d3e1bece82cec) {
      this.placingRecipe = false;
      slotChangedCraftingGrid(this, arg0_ma06d3e1bece82cec, this.player, this.craftSlots, this.resultSlots, arg1_ma06d3e1bece82cec);
   }

   @Override
   public boolean stillValid(Player arg0_m9e5f4360b487bbe6) {
      return stillValid(this.access, arg0_m9e5f4360b487bbe6, Blocks.CRAFTING_TABLE);
   }

   @Override
   public void beginPlacingRecipe() {
      this.placingRecipe = true;
   }

   public CraftingMenu(int arg0_mc90c223a559676c8, Inventory arg1_mc90c223a559676c8) {
      this(arg0_mc90c223a559676c8, arg1_mc90c223a559676c8, ContainerLevelAccess.NULL);
   }

   public CraftingMenu(int arg0_m3e1b88c52e48227d, Inventory arg1_m3e1b88c52e48227d, ContainerLevelAccess arg2_m3e1b88c52e48227d) {
      super(MenuType.CRAFTING, arg0_m3e1b88c52e48227d, 3, 3);
      this.access = arg2_m3e1b88c52e48227d;
      this.player = arg1_m3e1b88c52e48227d.player;
      this.addResultSlot(this.player, 124, 35);
      this.addCraftingGridSlots(30, 17);
      this.addStandardInventorySlots(arg1_m3e1b88c52e48227d, 8, 84);
   }

   @Override
   public List<Slot> getInputGridSlots() {
      return this.slots.subList(1, 10);
   }

   @Override
   public void removed(Player arg0_me41282add7547b93) {
      super.removed(arg0_me41282add7547b93);
      this.access.execute((arg1_m1b60118f221a45c0, arg2_m1b60118f221a45c0) -> this.clearContainer(arg0_me41282add7547b93, this.craftSlots));
   }

   @Override
   public boolean canTakeItemForPickAll(ItemStack arg0_m9d7217591ab2ffcb, Slot arg1_m9d7217591ab2ffcb) {
      return arg1_m9d7217591ab2ffcb.container != this.resultSlots && super.canTakeItemForPickAll(arg0_m9d7217591ab2ffcb, arg1_m9d7217591ab2ffcb);
   }

   @Override
   protected Player owner() {
      return this.player;
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_mf5e1c7d8249de2f0, int arg1_mf5e1c7d8249de2f0) {
      ItemStack local3_1_mf5e1c7d8249de2f0 = ItemStack.EMPTY;
      Slot local4_2_mf5e1c7d8249de2f0 = this.slots.get(arg1_mf5e1c7d8249de2f0);
      if (local4_2_mf5e1c7d8249de2f0 != null && local4_2_mf5e1c7d8249de2f0.hasItem()) {
         ItemStack local5_3_mf5e1c7d8249de2f0 = local4_2_mf5e1c7d8249de2f0.getItem();
         local3_1_mf5e1c7d8249de2f0 = local5_3_mf5e1c7d8249de2f0.copy();
         if (arg1_mf5e1c7d8249de2f0 == 0) {
            this.access
               .execute(
                  (arg2_m46da0007fd7aac00, arg3_m46da0007fd7aac00) -> local5_3_mf5e1c7d8249de2f0.getItem()
                     .onCraftedBy(local5_3_mf5e1c7d8249de2f0, arg2_m46da0007fd7aac00, arg0_mf5e1c7d8249de2f0)
               );
            if (!this.moveItemStackTo(local5_3_mf5e1c7d8249de2f0, 10, 46, true)) {
               return ItemStack.EMPTY;
            }

            local4_2_mf5e1c7d8249de2f0.onQuickCraft(local5_3_mf5e1c7d8249de2f0, local3_1_mf5e1c7d8249de2f0);
         } else if (arg1_mf5e1c7d8249de2f0 >= 10 && arg1_mf5e1c7d8249de2f0 < 46) {
            if (!this.moveItemStackTo(local5_3_mf5e1c7d8249de2f0, 1, 10, false)) {
               if (arg1_mf5e1c7d8249de2f0 < 37) {
                  if (!this.moveItemStackTo(local5_3_mf5e1c7d8249de2f0, 37, 46, false)) {
                     return ItemStack.EMPTY;
                  }
               } else if (!this.moveItemStackTo(local5_3_mf5e1c7d8249de2f0, 10, 37, false)) {
                  return ItemStack.EMPTY;
               }
            }
         } else if (!this.moveItemStackTo(local5_3_mf5e1c7d8249de2f0, 10, 46, false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_mf5e1c7d8249de2f0.isEmpty()) {
            local4_2_mf5e1c7d8249de2f0.setByPlayer(ItemStack.EMPTY);
         } else {
            local4_2_mf5e1c7d8249de2f0.setChanged();
         }

         if (local5_3_mf5e1c7d8249de2f0.getCount() == local3_1_mf5e1c7d8249de2f0.getCount()) {
            return ItemStack.EMPTY;
         }

         local4_2_mf5e1c7d8249de2f0.onTake(arg0_mf5e1c7d8249de2f0, local5_3_mf5e1c7d8249de2f0);
         if (arg1_mf5e1c7d8249de2f0 == 0) {
            arg0_mf5e1c7d8249de2f0.drop(local5_3_mf5e1c7d8249de2f0, false);
         }
      }

      return local3_1_mf5e1c7d8249de2f0;
   }

   @Override
   public void slotsChanged(Container arg0_me55b52e7172bed39) {
      if (!this.placingRecipe) {
         this.access.execute((arg0_medefb151d291dd13, arg1_medefb151d291dd13) -> {
            if (arg0_medefb151d291dd13 instanceof ServerLevel local3_1_medefb151d291dd13) {
               slotChangedCraftingGrid(this, local3_1_medefb151d291dd13, this.player, this.craftSlots, this.resultSlots, null);
            }
         });
      }
   }

   protected static void slotChangedCraftingGrid(
      AbstractContainerMenu arg0_m520dcc6a06eb7af2,
      ServerLevel arg1_m520dcc6a06eb7af2,
      Player arg2_m520dcc6a06eb7af2,
      CraftingContainer arg3_m520dcc6a06eb7af2,
      ResultContainer arg4_m520dcc6a06eb7af2,
      @Nullable RecipeHolder<CraftingRecipe> arg5_m520dcc6a06eb7af2
   ) {
      CraftingInput local6_1_m520dcc6a06eb7af2 = arg3_m520dcc6a06eb7af2.asCraftInput();
      ServerPlayer local7_2_m520dcc6a06eb7af2 = (ServerPlayer)arg2_m520dcc6a06eb7af2;
      ItemStack local8_3_m520dcc6a06eb7af2 = ItemStack.EMPTY;
      Optional<RecipeHolder<CraftingRecipe>> local9_4_m520dcc6a06eb7af2 = arg1_m520dcc6a06eb7af2.getServer()
         .getRecipeManager()
         .getRecipeFor(RecipeType.CRAFTING, local6_1_m520dcc6a06eb7af2, arg1_m520dcc6a06eb7af2, arg5_m520dcc6a06eb7af2);
      if (local9_4_m520dcc6a06eb7af2.isPresent()) {
         RecipeHolder<CraftingRecipe> local10_5_m520dcc6a06eb7af2 = local9_4_m520dcc6a06eb7af2.get();
         CraftingRecipe local11_6_m520dcc6a06eb7af2 = local10_5_m520dcc6a06eb7af2.value();
         if (arg4_m520dcc6a06eb7af2.setRecipeUsed(local7_2_m520dcc6a06eb7af2, local10_5_m520dcc6a06eb7af2)) {
            ItemStack local12_7_m520dcc6a06eb7af2 = local11_6_m520dcc6a06eb7af2.assemble(local6_1_m520dcc6a06eb7af2, arg1_m520dcc6a06eb7af2.registryAccess());
            if (local12_7_m520dcc6a06eb7af2.isItemEnabled(arg1_m520dcc6a06eb7af2.enabledFeatures())) {
               local8_3_m520dcc6a06eb7af2 = local12_7_m520dcc6a06eb7af2;
            }
         }
      }

      arg4_m520dcc6a06eb7af2.setItem(0, local8_3_m520dcc6a06eb7af2);
      arg0_m520dcc6a06eb7af2.setRemoteSlot(0, local8_3_m520dcc6a06eb7af2);
      local7_2_m520dcc6a06eb7af2.connection
         .send(
            new ClientboundContainerSetSlotPacket(arg0_m520dcc6a06eb7af2.containerId, arg0_m520dcc6a06eb7af2.incrementStateId(), 0, local8_3_m520dcc6a06eb7af2)
         );
   }
}

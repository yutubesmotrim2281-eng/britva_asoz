package net.minecraft.world.level.block.entity;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.state.BlockState;

public class BrewingStandBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
   private static final int INGREDIENT_SLOT = 3;
   private static final int FUEL_SLOT = 4;
   private static final int[] SLOTS_FOR_UP = new int[]{3};
   private static final int[] SLOTS_FOR_DOWN = new int[]{0, 1, 2, 3};
   private static final int[] SLOTS_FOR_SIDES = new int[]{0, 1, 2, 4};
   public static final int FUEL_USES = 20;
   public static final int DATA_BREW_TIME = 0;
   public static final int DATA_FUEL_USES = 1;
   public static final int NUM_DATA_VALUES = 2;
   private NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);
   public int brewTime;
   private boolean[] lastPotionCount;
   private Item ingredient;
   public int fuel;
   protected final ContainerData dataAccess = new ContainerData() {
      @Override
      public void set(int arg0_ma8a89bf58dca7801, int arg1_ma8a89bf58dca7801) {
         switch (arg0_ma8a89bf58dca7801) {
            case 0:
               BrewingStandBlockEntity.this.brewTime = arg1_ma8a89bf58dca7801;
               break;
            case 1:
               BrewingStandBlockEntity.this.fuel = arg1_ma8a89bf58dca7801;
         }
      }

      @Override
      public int get(int arg0_me138ab19e25a7395) {
         return switch (arg0_me138ab19e25a7395) {
            case 0 -> BrewingStandBlockEntity.this.brewTime;
            case 1 -> BrewingStandBlockEntity.this.fuel;
            default -> 0;
         };
      }

      @Override
      public int getCount() {
         return 2;
      }
   };

   public BrewingStandBlockEntity(BlockPos arg0_mf2ce5d1d08ccfd80, BlockState arg1_mf2ce5d1d08ccfd80) {
      super(BlockEntityType.BREWING_STAND, arg0_mf2ce5d1d08ccfd80, arg1_mf2ce5d1d08ccfd80);
   }

   private boolean[] getPotionBits() {
      boolean[] local1_1_m71e6b1c31d586b67 = new boolean[3];

      for (int local2_2_m71e6b1c31d586b67 = 0; local2_2_m71e6b1c31d586b67 < 3; local2_2_m71e6b1c31d586b67++) {
         if (!this.items.get(local2_2_m71e6b1c31d586b67).isEmpty()) {
            local1_1_m71e6b1c31d586b67[local2_2_m71e6b1c31d586b67] = true;
         }
      }

      return local1_1_m71e6b1c31d586b67;
   }

   private static void doBrew(Level arg0_m57c5a5e600097c35, BlockPos arg1_m57c5a5e600097c35, NonNullList<ItemStack> arg2_m57c5a5e600097c35) {
      ItemStack local3_1_m57c5a5e600097c35 = arg2_m57c5a5e600097c35.get(3);
      PotionBrewing local4_2_m57c5a5e600097c35 = arg0_m57c5a5e600097c35.potionBrewing();

      for (int local5_3_m57c5a5e600097c35 = 0; local5_3_m57c5a5e600097c35 < 3; local5_3_m57c5a5e600097c35++) {
         arg2_m57c5a5e600097c35.set(
            local5_3_m57c5a5e600097c35, local4_2_m57c5a5e600097c35.mix(local3_1_m57c5a5e600097c35, arg2_m57c5a5e600097c35.get(local5_3_m57c5a5e600097c35))
         );
      }

      local3_1_m57c5a5e600097c35.shrink(1);
      ItemStack local5_5_m57c5a5e600097c35 = local3_1_m57c5a5e600097c35.getItem().getCraftingRemainder();
      if (!local5_5_m57c5a5e600097c35.isEmpty()) {
         if (local3_1_m57c5a5e600097c35.isEmpty()) {
            local3_1_m57c5a5e600097c35 = local5_5_m57c5a5e600097c35;
         } else {
            Containers.dropItemStack(
               arg0_m57c5a5e600097c35, arg1_m57c5a5e600097c35.getX(), arg1_m57c5a5e600097c35.getY(), arg1_m57c5a5e600097c35.getZ(), local5_5_m57c5a5e600097c35
            );
         }
      }

      arg2_m57c5a5e600097c35.set(3, local3_1_m57c5a5e600097c35);
      arg0_m57c5a5e600097c35.levelEvent(1035, arg1_m57c5a5e600097c35, 0);
   }

   @Override
   protected void setItems(NonNullList<ItemStack> arg0_m1ff6aeb6a7f8880e) {
      this.items = arg0_m1ff6aeb6a7f8880e;
   }

   @Override
   protected AbstractContainerMenu createMenu(int arg0_mc51a83e3e856bb9d, Inventory arg1_mc51a83e3e856bb9d) {
      return new BrewingStandMenu(arg0_mc51a83e3e856bb9d, arg1_mc51a83e3e856bb9d, this, this.dataAccess);
   }

   public static void serverTick(
      Level arg0_m518aec7da7d70ce4, BlockPos arg1_m518aec7da7d70ce4, BlockState arg2_m518aec7da7d70ce4, BrewingStandBlockEntity arg3_m518aec7da7d70ce4
   ) {
      ItemStack local4_1_m518aec7da7d70ce4 = arg3_m518aec7da7d70ce4.items.get(4);
      if (arg3_m518aec7da7d70ce4.fuel <= 0 && local4_1_m518aec7da7d70ce4.is(ItemTags.BREWING_FUEL)) {
         arg3_m518aec7da7d70ce4.fuel = 20;
         local4_1_m518aec7da7d70ce4.shrink(1);
         setChanged(arg0_m518aec7da7d70ce4, arg1_m518aec7da7d70ce4, arg2_m518aec7da7d70ce4);
      }

      boolean local5_3_m518aec7da7d70ce4 = isBrewable(arg0_m518aec7da7d70ce4.potionBrewing(), arg3_m518aec7da7d70ce4.items);
      boolean local6_6_m518aec7da7d70ce4 = arg3_m518aec7da7d70ce4.brewTime > 0;
      ItemStack local7_7_m518aec7da7d70ce4 = arg3_m518aec7da7d70ce4.items.get(3);
      if (local6_6_m518aec7da7d70ce4) {
         arg3_m518aec7da7d70ce4.brewTime--;
         boolean local8_10_m518aec7da7d70ce4 = arg3_m518aec7da7d70ce4.brewTime == 0;
         if (local8_10_m518aec7da7d70ce4 && local5_3_m518aec7da7d70ce4) {
            doBrew(arg0_m518aec7da7d70ce4, arg1_m518aec7da7d70ce4, arg3_m518aec7da7d70ce4.items);
         } else if (!local5_3_m518aec7da7d70ce4 || !local7_7_m518aec7da7d70ce4.is(arg3_m518aec7da7d70ce4.ingredient)) {
            arg3_m518aec7da7d70ce4.brewTime = 0;
         }

         setChanged(arg0_m518aec7da7d70ce4, arg1_m518aec7da7d70ce4, arg2_m518aec7da7d70ce4);
      } else if (local5_3_m518aec7da7d70ce4 && arg3_m518aec7da7d70ce4.fuel > 0) {
         arg3_m518aec7da7d70ce4.fuel--;
         arg3_m518aec7da7d70ce4.brewTime = 400;
         arg3_m518aec7da7d70ce4.ingredient = local7_7_m518aec7da7d70ce4.getItem();
         setChanged(arg0_m518aec7da7d70ce4, arg1_m518aec7da7d70ce4, arg2_m518aec7da7d70ce4);
      }

      boolean[] local8_17_m518aec7da7d70ce4 = arg3_m518aec7da7d70ce4.getPotionBits();
      if (!Arrays.equals(local8_17_m518aec7da7d70ce4, arg3_m518aec7da7d70ce4.lastPotionCount)) {
         arg3_m518aec7da7d70ce4.lastPotionCount = local8_17_m518aec7da7d70ce4;
         BlockState local9_18_m518aec7da7d70ce4 = arg2_m518aec7da7d70ce4;
         if (!(arg2_m518aec7da7d70ce4.getBlock() instanceof BrewingStandBlock)) {
            return;
         }

         for (int local10_20_m518aec7da7d70ce4 = 0; local10_20_m518aec7da7d70ce4 < BrewingStandBlock.HAS_BOTTLE.length; local10_20_m518aec7da7d70ce4++) {
            local9_18_m518aec7da7d70ce4 = local9_18_m518aec7da7d70ce4.setValue(
               BrewingStandBlock.HAS_BOTTLE[local10_20_m518aec7da7d70ce4], local8_17_m518aec7da7d70ce4[local10_20_m518aec7da7d70ce4]
            );
         }

         arg0_m518aec7da7d70ce4.setBlock(arg1_m518aec7da7d70ce4, local9_18_m518aec7da7d70ce4, 2);
      }
   }

   @Override
   public boolean canPlaceItemThroughFace(int arg0_m6c98b13e9ef7310e, ItemStack arg1_m6c98b13e9ef7310e, @Nullable Direction arg2_m6c98b13e9ef7310e) {
      return this.canPlaceItem(arg0_m6c98b13e9ef7310e, arg1_m6c98b13e9ef7310e);
   }

   @Override
   public boolean canTakeItemThroughFace(int arg0_m39e8bfee3cc4f983, ItemStack arg1_m39e8bfee3cc4f983, Direction arg2_m39e8bfee3cc4f983) {
      return arg0_m39e8bfee3cc4f983 == 3 ? arg1_m39e8bfee3cc4f983.is(Items.GLASS_BOTTLE) : true;
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_ma4ae5bfab5e6b187, HolderLookup.Provider arg1_ma4ae5bfab5e6b187) {
      super.saveAdditional(arg0_ma4ae5bfab5e6b187, arg1_ma4ae5bfab5e6b187);
      arg0_ma4ae5bfab5e6b187.putShort("BrewTime", (short)this.brewTime);
      ContainerHelper.saveAllItems(arg0_ma4ae5bfab5e6b187, this.items, arg1_ma4ae5bfab5e6b187);
      arg0_ma4ae5bfab5e6b187.putByte("Fuel", (byte)this.fuel);
   }

   private static boolean isBrewable(PotionBrewing arg0_me97ae75d2d91addf, NonNullList<ItemStack> arg1_me97ae75d2d91addf) {
      ItemStack local2_1_me97ae75d2d91addf = arg1_me97ae75d2d91addf.get(3);
      if (local2_1_me97ae75d2d91addf.isEmpty()) {
         return false;
      }

      if (!arg0_me97ae75d2d91addf.isIngredient(local2_1_me97ae75d2d91addf)) {
         return false;
      }

      for (int local3_4_me97ae75d2d91addf = 0; local3_4_me97ae75d2d91addf < 3; local3_4_me97ae75d2d91addf++) {
         ItemStack local4_5_me97ae75d2d91addf = arg1_me97ae75d2d91addf.get(local3_4_me97ae75d2d91addf);
         if (!local4_5_me97ae75d2d91addf.isEmpty() && arg0_me97ae75d2d91addf.hasMix(local4_5_me97ae75d2d91addf, local2_1_me97ae75d2d91addf)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public int getContainerSize() {
      return this.items.size();
   }

   @Override
   public int[] getSlotsForFace(Direction arg0_m1045e53ed481529c) {
      if (arg0_m1045e53ed481529c == Direction.UP) {
         return SLOTS_FOR_UP;
      } else {
         return arg0_m1045e53ed481529c == Direction.DOWN ? SLOTS_FOR_DOWN : SLOTS_FOR_SIDES;
      }
   }

   @Override
   public boolean canPlaceItem(int arg0_m17afaeb4dc9037b0, ItemStack arg1_m17afaeb4dc9037b0) {
      if (arg0_m17afaeb4dc9037b0 == 3) {
         PotionBrewing local3_3_m17afaeb4dc9037b0 = this.level != null ? this.level.potionBrewing() : PotionBrewing.EMPTY;
         return local3_3_m17afaeb4dc9037b0.isIngredient(arg1_m17afaeb4dc9037b0);
      } else {
         return arg0_m17afaeb4dc9037b0 == 4
            ? arg1_m17afaeb4dc9037b0.is(ItemTags.BREWING_FUEL)
            : (
                  arg1_m17afaeb4dc9037b0.is(Items.POTION)
                     || arg1_m17afaeb4dc9037b0.is(Items.SPLASH_POTION)
                     || arg1_m17afaeb4dc9037b0.is(Items.LINGERING_POTION)
                     || arg1_m17afaeb4dc9037b0.is(Items.GLASS_BOTTLE)
               )
               && this.getItem(arg0_m17afaeb4dc9037b0).isEmpty();
      }
   }

   @Override
   protected NonNullList<ItemStack> getItems() {
      return this.items;
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m42047959fa07489e, HolderLookup.Provider arg1_m42047959fa07489e) {
      super.loadAdditional(arg0_m42047959fa07489e, arg1_m42047959fa07489e);
      this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      ContainerHelper.loadAllItems(arg0_m42047959fa07489e, this.items, arg1_m42047959fa07489e);
      this.brewTime = arg0_m42047959fa07489e.getShort("BrewTime");
      if (this.brewTime > 0) {
         this.ingredient = this.items.get(3).getItem();
      }

      this.fuel = arg0_m42047959fa07489e.getByte("Fuel");
   }

   @Override
   protected Component getDefaultName() {
      return Component.translatable("container.brewing");
   }
}

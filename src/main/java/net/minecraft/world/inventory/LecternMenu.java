package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class LecternMenu extends AbstractContainerMenu {
   private static final int DATA_COUNT = 1;
   private static final int SLOT_COUNT = 1;
   public static final int BUTTON_PREV_PAGE = 1;
   public static final int BUTTON_NEXT_PAGE = 2;
   public static final int BUTTON_TAKE_BOOK = 3;
   public static final int BUTTON_PAGE_JUMP_RANGE_START = 100;
   private final Container lectern;
   private final ContainerData lecternData;

   @Override
   public boolean stillValid(Player arg0_m3f06e609274b9d2c) {
      return this.lectern.stillValid(arg0_m3f06e609274b9d2c);
   }

   public LecternMenu(int arg0_m06e179c841e49b94, Container arg1_m06e179c841e49b94, ContainerData arg2_m06e179c841e49b94) {
      super(MenuType.LECTERN, arg0_m06e179c841e49b94);
      checkContainerSize(arg1_m06e179c841e49b94, 1);
      checkContainerDataCount(arg2_m06e179c841e49b94, 1);
      this.lectern = arg1_m06e179c841e49b94;
      this.lecternData = arg2_m06e179c841e49b94;
      this.addSlot(new Slot(arg1_m06e179c841e49b94, 0, 0, 0) {
         @Override
         public void setChanged() {
            super.setChanged();
            LecternMenu.this.slotsChanged(this.container);
         }
      });
      this.addDataSlots(arg2_m06e179c841e49b94);
   }

   @Override
   public void setData(int arg0_mf1e77ae487efff7b, int arg1_mf1e77ae487efff7b) {
      super.setData(arg0_mf1e77ae487efff7b, arg1_mf1e77ae487efff7b);
      this.broadcastChanges();
   }

   public ItemStack getBook() {
      return this.lectern.getItem(0);
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_m66b7ab0cf2b3daa2, int arg1_m66b7ab0cf2b3daa2) {
      return ItemStack.EMPTY;
   }

   @Override
   public boolean clickMenuButton(Player arg0_m8d94d7df61d23307, int arg1_m8d94d7df61d23307) {
      if (arg1_m8d94d7df61d23307 >= 100) {
         int local3_1_m8d94d7df61d23307 = arg1_m8d94d7df61d23307 - 100;
         this.setData(0, local3_1_m8d94d7df61d23307);
         return true;
      }

      switch (arg1_m8d94d7df61d23307) {
         case 1:
            int local3_4_m8d94d7df61d23307 = this.lecternData.get(0);
            this.setData(0, local3_4_m8d94d7df61d23307 - 1);
            return true;
         case 2:
            int local4_6_m8d94d7df61d23307 = this.lecternData.get(0);
            this.setData(0, local4_6_m8d94d7df61d23307 + 1);
            return true;
         case 3:
            if (!arg0_m8d94d7df61d23307.mayBuild()) {
               return false;
            }

            ItemStack local5_9_m8d94d7df61d23307 = this.lectern.removeItemNoUpdate(0);
            this.lectern.setChanged();
            if (!arg0_m8d94d7df61d23307.getInventory().add(local5_9_m8d94d7df61d23307)) {
               arg0_m8d94d7df61d23307.drop(local5_9_m8d94d7df61d23307, false);
            }

            return true;
         default:
            return false;
      }
   }

   public LecternMenu(int arg0_md047e4f483bf243b) {
      this(arg0_md047e4f483bf243b, new SimpleContainer(1), new SimpleContainerData(1));
   }

   public int getPage() {
      return this.lecternData.get(0);
   }
}

package net.minecraft.world.inventory;

import com.google.common.base.Suppliers;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.collect.Table;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.slf4j.Logger;

public abstract class AbstractContainerMenu {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final int SLOT_CLICKED_OUTSIDE = -999;
   public static final int QUICKCRAFT_TYPE_CHARITABLE = 0;
   public static final int QUICKCRAFT_TYPE_GREEDY = 1;
   public static final int QUICKCRAFT_TYPE_CLONE = 2;
   public static final int QUICKCRAFT_HEADER_START = 0;
   public static final int QUICKCRAFT_HEADER_CONTINUE = 1;
   public static final int QUICKCRAFT_HEADER_END = 2;
   public static final int CARRIED_SLOT_SIZE = Integer.MAX_VALUE;
   public static final int SLOTS_PER_ROW = 9;
   public static final int SLOT_SIZE = 18;
   private final NonNullList<ItemStack> lastSlots = NonNullList.create();
   public final NonNullList<Slot> slots = NonNullList.create();
   private final List<DataSlot> dataSlots = Lists.newArrayList();
   private ItemStack carried = ItemStack.EMPTY;
   private final NonNullList<ItemStack> remoteSlots = NonNullList.create();
   private final IntList remoteDataSlots = new IntArrayList();
   private ItemStack remoteCarried = ItemStack.EMPTY;
   private int stateId;
   @Nullable
   private final MenuType<?> menuType;
   public final int containerId;
   private int quickcraftType = -1;
   private int quickcraftStatus;
   private final Set<Slot> quickcraftSlots = Sets.newHashSet();
   private final List<ContainerListener> containerListeners = Lists.newArrayList();
   @Nullable
   private ContainerSynchronizer synchronizer;
   private boolean suppressRemoteUpdates;

   public void suppressRemoteUpdates() {
      this.suppressRemoteUpdates = true;
   }

   public abstract boolean stillValid(Player var1);

   private SlotAccess createCarriedSlotAccess() {
      return new SlotAccess() {
         @Override
         public boolean set(ItemStack var1) {
            AbstractContainerMenu.this.setCarried(var1);
            return true;
         }

         @Override
         public ItemStack get() {
            return AbstractContainerMenu.this.getCarried();
         }
      };
   }

   public void setRemoteCarried(ItemStack arg0_mc82e43a6cd225e4d) {
      this.remoteCarried = arg0_mc82e43a6cd225e4d.copy();
   }

   private void doClick(int arg0_m8a81fa1922f142a7, int arg1_m8a81fa1922f142a7, ClickType arg2_m8a81fa1922f142a7, Player arg3_m8a81fa1922f142a7) {
      Inventory local5_1_m8a81fa1922f142a7 = arg3_m8a81fa1922f142a7.getInventory();
      if (arg2_m8a81fa1922f142a7 == ClickType.QUICK_CRAFT) {
         int local6_2_m8a81fa1922f142a7 = this.quickcraftStatus;
         this.quickcraftStatus = getQuickcraftHeader(arg1_m8a81fa1922f142a7);
         if ((local6_2_m8a81fa1922f142a7 != 1 || this.quickcraftStatus != 2) && local6_2_m8a81fa1922f142a7 != this.quickcraftStatus) {
            this.resetQuickCraft();
         } else if (this.getCarried().isEmpty()) {
            this.resetQuickCraft();
         } else if (this.quickcraftStatus == 0) {
            this.quickcraftType = getQuickcraftType(arg1_m8a81fa1922f142a7);
            if (isValidQuickcraftType(this.quickcraftType, arg3_m8a81fa1922f142a7)) {
               this.quickcraftStatus = 1;
               this.quickcraftSlots.clear();
            } else {
               this.resetQuickCraft();
            }
         } else if (this.quickcraftStatus == 1) {
            Slot local7_8_m8a81fa1922f142a7 = this.slots.get(arg0_m8a81fa1922f142a7);
            ItemStack local8_9_m8a81fa1922f142a7 = this.getCarried();
            if (canItemQuickReplace(local7_8_m8a81fa1922f142a7, local8_9_m8a81fa1922f142a7, true)
               && local7_8_m8a81fa1922f142a7.mayPlace(local8_9_m8a81fa1922f142a7)
               && (this.quickcraftType == 2 || local8_9_m8a81fa1922f142a7.getCount() > this.quickcraftSlots.size())
               && this.canDragTo(local7_8_m8a81fa1922f142a7)) {
               this.quickcraftSlots.add(local7_8_m8a81fa1922f142a7);
            }
         } else if (this.quickcraftStatus == 2) {
            if (!this.quickcraftSlots.isEmpty()) {
               if (this.quickcraftSlots.size() == 1) {
                  int local7_13_m8a81fa1922f142a7 = this.quickcraftSlots.iterator().next().index;
                  this.resetQuickCraft();
                  this.doClick(local7_13_m8a81fa1922f142a7, this.quickcraftType, ClickType.PICKUP, arg3_m8a81fa1922f142a7);
                  return;
               }

               ItemStack local7_15_m8a81fa1922f142a7 = this.getCarried().copy();
               if (local7_15_m8a81fa1922f142a7.isEmpty()) {
                  this.resetQuickCraft();
                  return;
               }

               int local8_17_m8a81fa1922f142a7 = this.getCarried().getCount();

               for (Slot local10_19_m8a81fa1922f142a7 : this.quickcraftSlots) {
                  ItemStack local11_20_m8a81fa1922f142a7 = this.getCarried();
                  if (local10_19_m8a81fa1922f142a7 != null
                     && canItemQuickReplace(local10_19_m8a81fa1922f142a7, local11_20_m8a81fa1922f142a7, true)
                     && local10_19_m8a81fa1922f142a7.mayPlace(local11_20_m8a81fa1922f142a7)
                     && (this.quickcraftType == 2 || local11_20_m8a81fa1922f142a7.getCount() >= this.quickcraftSlots.size())
                     && this.canDragTo(local10_19_m8a81fa1922f142a7)) {
                     int local12_24_m8a81fa1922f142a7 = local10_19_m8a81fa1922f142a7.hasItem() ? local10_19_m8a81fa1922f142a7.getItem().getCount() : 0;
                     int local13_25_m8a81fa1922f142a7 = Math.min(
                        local7_15_m8a81fa1922f142a7.getMaxStackSize(), local10_19_m8a81fa1922f142a7.getMaxStackSize(local7_15_m8a81fa1922f142a7)
                     );
                     int local14_26_m8a81fa1922f142a7 = Math.min(
                        getQuickCraftPlaceCount(this.quickcraftSlots, this.quickcraftType, local7_15_m8a81fa1922f142a7) + local12_24_m8a81fa1922f142a7,
                        local13_25_m8a81fa1922f142a7
                     );
                     local8_17_m8a81fa1922f142a7 -= local14_26_m8a81fa1922f142a7 - local12_24_m8a81fa1922f142a7;
                     local10_19_m8a81fa1922f142a7.setByPlayer(local7_15_m8a81fa1922f142a7.copyWithCount(local14_26_m8a81fa1922f142a7));
                  }
               }

               local7_15_m8a81fa1922f142a7.setCount(local8_17_m8a81fa1922f142a7);
               this.setCarried(local7_15_m8a81fa1922f142a7);
            }

            this.resetQuickCraft();
         } else {
            this.resetQuickCraft();
         }
      } else if (this.quickcraftStatus != 0) {
         this.resetQuickCraft();
      } else if ((arg2_m8a81fa1922f142a7 == ClickType.PICKUP || arg2_m8a81fa1922f142a7 == ClickType.QUICK_MOVE)
         && (arg1_m8a81fa1922f142a7 == 0 || arg1_m8a81fa1922f142a7 == 1)) {
         ClickAction local6_38_m8a81fa1922f142a7 = arg1_m8a81fa1922f142a7 == 0 ? ClickAction.PRIMARY : ClickAction.SECONDARY;
         if (arg0_m8a81fa1922f142a7 == -999) {
            if (!this.getCarried().isEmpty()) {
               if (local6_38_m8a81fa1922f142a7 == ClickAction.PRIMARY) {
                  arg3_m8a81fa1922f142a7.drop(this.getCarried(), true);
                  this.setCarried(ItemStack.EMPTY);
               } else {
                  arg3_m8a81fa1922f142a7.drop(this.getCarried().split(1), true);
               }
            }
         } else if (arg2_m8a81fa1922f142a7 == ClickType.QUICK_MOVE) {
            if (arg0_m8a81fa1922f142a7 < 0) {
               return;
            }

            Slot local7_42_m8a81fa1922f142a7 = this.slots.get(arg0_m8a81fa1922f142a7);
            if (!local7_42_m8a81fa1922f142a7.mayPickup(arg3_m8a81fa1922f142a7)) {
               return;
            }

            ItemStack local8_44_m8a81fa1922f142a7 = this.quickMoveStack(arg3_m8a81fa1922f142a7, arg0_m8a81fa1922f142a7);

            while (!local8_44_m8a81fa1922f142a7.isEmpty() && ItemStack.isSameItem(local7_42_m8a81fa1922f142a7.getItem(), local8_44_m8a81fa1922f142a7)) {
               local8_44_m8a81fa1922f142a7 = this.quickMoveStack(arg3_m8a81fa1922f142a7, arg0_m8a81fa1922f142a7);
            }
         } else {
            if (arg0_m8a81fa1922f142a7 < 0) {
               return;
            }

            Slot local7_48_m8a81fa1922f142a7 = this.slots.get(arg0_m8a81fa1922f142a7);
            ItemStack local8_49_m8a81fa1922f142a7 = local7_48_m8a81fa1922f142a7.getItem();
            ItemStack local9_50_m8a81fa1922f142a7 = this.getCarried();
            arg3_m8a81fa1922f142a7.updateTutorialInventoryAction(
               local9_50_m8a81fa1922f142a7, local7_48_m8a81fa1922f142a7.getItem(), local6_38_m8a81fa1922f142a7
            );
            if (!this.tryItemClickBehaviourOverride(
               arg3_m8a81fa1922f142a7, local6_38_m8a81fa1922f142a7, local7_48_m8a81fa1922f142a7, local8_49_m8a81fa1922f142a7, local9_50_m8a81fa1922f142a7
            )) {
               if (local8_49_m8a81fa1922f142a7.isEmpty()) {
                  if (!local9_50_m8a81fa1922f142a7.isEmpty()) {
                     int local10_53_m8a81fa1922f142a7 = local6_38_m8a81fa1922f142a7 == ClickAction.PRIMARY ? local9_50_m8a81fa1922f142a7.getCount() : 1;
                     this.setCarried(local7_48_m8a81fa1922f142a7.safeInsert(local9_50_m8a81fa1922f142a7, local10_53_m8a81fa1922f142a7));
                  }
               } else if (local7_48_m8a81fa1922f142a7.mayPickup(arg3_m8a81fa1922f142a7)) {
                  if (local9_50_m8a81fa1922f142a7.isEmpty()) {
                     int local10_58_m8a81fa1922f142a7 = local6_38_m8a81fa1922f142a7 == ClickAction.PRIMARY
                        ? local8_49_m8a81fa1922f142a7.getCount()
                        : (local8_49_m8a81fa1922f142a7.getCount() + 1) / 2;
                     Optional<ItemStack> local11_59_m8a81fa1922f142a7 = local7_48_m8a81fa1922f142a7.tryRemove(
                        local10_58_m8a81fa1922f142a7, Integer.MAX_VALUE, arg3_m8a81fa1922f142a7
                     );
                     local11_59_m8a81fa1922f142a7.ifPresent(arg2_m4de25cecb4e91554 -> {
                        this.setCarried(arg2_m4de25cecb4e91554);
                        local7_48_m8a81fa1922f142a7.onTake(arg3_m8a81fa1922f142a7, arg2_m4de25cecb4e91554);
                     });
                  } else if (local7_48_m8a81fa1922f142a7.mayPlace(local9_50_m8a81fa1922f142a7)) {
                     if (ItemStack.isSameItemSameComponents(local8_49_m8a81fa1922f142a7, local9_50_m8a81fa1922f142a7)) {
                        int local10_64_m8a81fa1922f142a7 = local6_38_m8a81fa1922f142a7 == ClickAction.PRIMARY ? local9_50_m8a81fa1922f142a7.getCount() : 1;
                        this.setCarried(local7_48_m8a81fa1922f142a7.safeInsert(local9_50_m8a81fa1922f142a7, local10_64_m8a81fa1922f142a7));
                     } else if (local9_50_m8a81fa1922f142a7.getCount() <= local7_48_m8a81fa1922f142a7.getMaxStackSize(local9_50_m8a81fa1922f142a7)) {
                        this.setCarried(local8_49_m8a81fa1922f142a7);
                        local7_48_m8a81fa1922f142a7.setByPlayer(local9_50_m8a81fa1922f142a7);
                     }
                  } else if (ItemStack.isSameItemSameComponents(local8_49_m8a81fa1922f142a7, local9_50_m8a81fa1922f142a7)) {
                     Optional<ItemStack> local10_68_m8a81fa1922f142a7 = local7_48_m8a81fa1922f142a7.tryRemove(
                        local8_49_m8a81fa1922f142a7.getCount(),
                        local9_50_m8a81fa1922f142a7.getMaxStackSize() - local9_50_m8a81fa1922f142a7.getCount(),
                        arg3_m8a81fa1922f142a7
                     );
                     local10_68_m8a81fa1922f142a7.ifPresent(arg3_maef74df95ffdc97f -> {
                        local9_50_m8a81fa1922f142a7.grow(arg3_maef74df95ffdc97f.getCount());
                        local7_48_m8a81fa1922f142a7.onTake(arg3_m8a81fa1922f142a7, arg3_maef74df95ffdc97f);
                     });
                  }
               }
            }

            local7_48_m8a81fa1922f142a7.setChanged();
         }
      } else if (arg2_m8a81fa1922f142a7 == ClickType.SWAP && (arg1_m8a81fa1922f142a7 >= 0 && arg1_m8a81fa1922f142a7 < 9 || arg1_m8a81fa1922f142a7 == 40)) {
         ItemStack local6_74_m8a81fa1922f142a7 = local5_1_m8a81fa1922f142a7.getItem(arg1_m8a81fa1922f142a7);
         Slot local7_75_m8a81fa1922f142a7 = this.slots.get(arg0_m8a81fa1922f142a7);
         ItemStack local8_76_m8a81fa1922f142a7 = local7_75_m8a81fa1922f142a7.getItem();
         if (!local6_74_m8a81fa1922f142a7.isEmpty() || !local8_76_m8a81fa1922f142a7.isEmpty()) {
            if (local6_74_m8a81fa1922f142a7.isEmpty()) {
               if (local7_75_m8a81fa1922f142a7.mayPickup(arg3_m8a81fa1922f142a7)) {
                  local5_1_m8a81fa1922f142a7.setItem(arg1_m8a81fa1922f142a7, local8_76_m8a81fa1922f142a7);
                  local7_75_m8a81fa1922f142a7.onSwapCraft(local8_76_m8a81fa1922f142a7.getCount());
                  local7_75_m8a81fa1922f142a7.setByPlayer(ItemStack.EMPTY);
                  local7_75_m8a81fa1922f142a7.onTake(arg3_m8a81fa1922f142a7, local8_76_m8a81fa1922f142a7);
               }
            } else if (local8_76_m8a81fa1922f142a7.isEmpty()) {
               if (local7_75_m8a81fa1922f142a7.mayPlace(local6_74_m8a81fa1922f142a7)) {
                  int local9_79_m8a81fa1922f142a7 = local7_75_m8a81fa1922f142a7.getMaxStackSize(local6_74_m8a81fa1922f142a7);
                  if (local6_74_m8a81fa1922f142a7.getCount() > local9_79_m8a81fa1922f142a7) {
                     local7_75_m8a81fa1922f142a7.setByPlayer(local6_74_m8a81fa1922f142a7.split(local9_79_m8a81fa1922f142a7));
                  } else {
                     local5_1_m8a81fa1922f142a7.setItem(arg1_m8a81fa1922f142a7, ItemStack.EMPTY);
                     local7_75_m8a81fa1922f142a7.setByPlayer(local6_74_m8a81fa1922f142a7);
                  }
               }
            } else if (local7_75_m8a81fa1922f142a7.mayPickup(arg3_m8a81fa1922f142a7) && local7_75_m8a81fa1922f142a7.mayPlace(local6_74_m8a81fa1922f142a7)) {
               int local9_83_m8a81fa1922f142a7 = local7_75_m8a81fa1922f142a7.getMaxStackSize(local6_74_m8a81fa1922f142a7);
               if (local6_74_m8a81fa1922f142a7.getCount() > local9_83_m8a81fa1922f142a7) {
                  local7_75_m8a81fa1922f142a7.setByPlayer(local6_74_m8a81fa1922f142a7.split(local9_83_m8a81fa1922f142a7));
                  local7_75_m8a81fa1922f142a7.onTake(arg3_m8a81fa1922f142a7, local8_76_m8a81fa1922f142a7);
                  if (!local5_1_m8a81fa1922f142a7.add(local8_76_m8a81fa1922f142a7)) {
                     arg3_m8a81fa1922f142a7.drop(local8_76_m8a81fa1922f142a7, true);
                  }
               } else {
                  local5_1_m8a81fa1922f142a7.setItem(arg1_m8a81fa1922f142a7, local8_76_m8a81fa1922f142a7);
                  local7_75_m8a81fa1922f142a7.setByPlayer(local6_74_m8a81fa1922f142a7);
                  local7_75_m8a81fa1922f142a7.onTake(arg3_m8a81fa1922f142a7, local8_76_m8a81fa1922f142a7);
               }
            }
         }
      } else if (arg2_m8a81fa1922f142a7 == ClickType.CLONE
         && arg3_m8a81fa1922f142a7.hasInfiniteMaterials()
         && this.getCarried().isEmpty()
         && arg0_m8a81fa1922f142a7 >= 0) {
         Slot local6_87_m8a81fa1922f142a7 = this.slots.get(arg0_m8a81fa1922f142a7);
         if (local6_87_m8a81fa1922f142a7.hasItem()) {
            ItemStack local7_88_m8a81fa1922f142a7 = local6_87_m8a81fa1922f142a7.getItem();
            this.setCarried(local7_88_m8a81fa1922f142a7.copyWithCount(local7_88_m8a81fa1922f142a7.getMaxStackSize()));
         }
      } else if (arg2_m8a81fa1922f142a7 == ClickType.THROW && this.getCarried().isEmpty() && arg0_m8a81fa1922f142a7 >= 0) {
         Slot local6_91_m8a81fa1922f142a7 = this.slots.get(arg0_m8a81fa1922f142a7);
         int local7_94_m8a81fa1922f142a7 = arg1_m8a81fa1922f142a7 == 0 ? 1 : local6_91_m8a81fa1922f142a7.getItem().getCount();
         if (!arg3_m8a81fa1922f142a7.canDropItems()) {
            return;
         }

         ItemStack local8_96_m8a81fa1922f142a7 = local6_91_m8a81fa1922f142a7.safeTake(local7_94_m8a81fa1922f142a7, Integer.MAX_VALUE, arg3_m8a81fa1922f142a7);
         arg3_m8a81fa1922f142a7.drop(local8_96_m8a81fa1922f142a7, true);
         arg3_m8a81fa1922f142a7.handleCreativeModeItemDrop(local8_96_m8a81fa1922f142a7);
         if (arg1_m8a81fa1922f142a7 == 1) {
            while (!local8_96_m8a81fa1922f142a7.isEmpty() && ItemStack.isSameItem(local6_91_m8a81fa1922f142a7.getItem(), local8_96_m8a81fa1922f142a7)) {
               if (!arg3_m8a81fa1922f142a7.canDropItems()) {
                  return;
               }

               local8_96_m8a81fa1922f142a7 = local6_91_m8a81fa1922f142a7.safeTake(local7_94_m8a81fa1922f142a7, Integer.MAX_VALUE, arg3_m8a81fa1922f142a7);
               arg3_m8a81fa1922f142a7.drop(local8_96_m8a81fa1922f142a7, true);
               arg3_m8a81fa1922f142a7.handleCreativeModeItemDrop(local8_96_m8a81fa1922f142a7);
            }
         }
      } else if (arg2_m8a81fa1922f142a7 == ClickType.PICKUP_ALL && arg0_m8a81fa1922f142a7 >= 0) {
         Slot local6_101_m8a81fa1922f142a7 = this.slots.get(arg0_m8a81fa1922f142a7);
         ItemStack local7_102_m8a81fa1922f142a7 = this.getCarried();
         if (!local7_102_m8a81fa1922f142a7.isEmpty()
            && (!local6_101_m8a81fa1922f142a7.hasItem() || !local6_101_m8a81fa1922f142a7.mayPickup(arg3_m8a81fa1922f142a7))) {
            int local8_106_m8a81fa1922f142a7 = arg1_m8a81fa1922f142a7 == 0 ? 0 : this.slots.size() - 1;
            int local9_109_m8a81fa1922f142a7 = arg1_m8a81fa1922f142a7 == 0 ? 1 : -1;

            for (int local10_110_m8a81fa1922f142a7 = 0; local10_110_m8a81fa1922f142a7 < 2; local10_110_m8a81fa1922f142a7++) {
               for (int local11_111_m8a81fa1922f142a7 = local8_106_m8a81fa1922f142a7;
                  local11_111_m8a81fa1922f142a7 >= 0
                     && local11_111_m8a81fa1922f142a7 < this.slots.size()
                     && local7_102_m8a81fa1922f142a7.getCount() < local7_102_m8a81fa1922f142a7.getMaxStackSize();
                  local11_111_m8a81fa1922f142a7 += local9_109_m8a81fa1922f142a7
               ) {
                  Slot local12_112_m8a81fa1922f142a7 = this.slots.get(local11_111_m8a81fa1922f142a7);
                  if (local12_112_m8a81fa1922f142a7.hasItem()
                     && canItemQuickReplace(local12_112_m8a81fa1922f142a7, local7_102_m8a81fa1922f142a7, true)
                     && local12_112_m8a81fa1922f142a7.mayPickup(arg3_m8a81fa1922f142a7)
                     && this.canTakeItemForPickAll(local7_102_m8a81fa1922f142a7, local12_112_m8a81fa1922f142a7)) {
                     ItemStack local13_113_m8a81fa1922f142a7 = local12_112_m8a81fa1922f142a7.getItem();
                     if (local10_110_m8a81fa1922f142a7 != 0 || local13_113_m8a81fa1922f142a7.getCount() != local13_113_m8a81fa1922f142a7.getMaxStackSize()) {
                        ItemStack local14_115_m8a81fa1922f142a7 = local12_112_m8a81fa1922f142a7.safeTake(
                           local13_113_m8a81fa1922f142a7.getCount(),
                           local7_102_m8a81fa1922f142a7.getMaxStackSize() - local7_102_m8a81fa1922f142a7.getCount(),
                           arg3_m8a81fa1922f142a7
                        );
                        local7_102_m8a81fa1922f142a7.grow(local14_115_m8a81fa1922f142a7.getCount());
                     }
                  }
               }
            }
         }
      }
   }

   protected void resetQuickCraft() {
      this.quickcraftStatus = 0;
      this.quickcraftSlots.clear();
   }

   public static int getQuickcraftHeader(int arg0_m1ad6eddd11311309) {
      return arg0_m1ad6eddd11311309 & 3;
   }

   public void setData(int arg0_m144ea9680b955067, int arg1_m144ea9680b955067) {
      this.dataSlots.get(arg0_m144ea9680b955067).set(arg1_m144ea9680b955067);
   }

   protected AbstractContainerMenu(@Nullable MenuType<?> arg0_m493bdc2270b97b9f, int arg1_m493bdc2270b97b9f) {
      this.menuType = arg0_m493bdc2270b97b9f;
      this.containerId = arg1_m493bdc2270b97b9f;
   }

   public void setRemoteSlot(int arg0_m1d43cbb4f96dee11, ItemStack arg1_m1d43cbb4f96dee11) {
      this.remoteSlots.set(arg0_m1d43cbb4f96dee11, arg1_m1d43cbb4f96dee11.copy());
   }

   public boolean clickMenuButton(Player arg0_mabbab18c13a7aa2b, int arg1_mabbab18c13a7aa2b) {
      return false;
   }

   public boolean canDragTo(Slot arg0_me2e917de8bcd0100) {
      return true;
   }

   protected void addInventoryExtendedSlots(Container arg0_m7e323c3868663985, int arg1_m7e323c3868663985, int arg2_m7e323c3868663985) {
      for (int local4_1_m7e323c3868663985 = 0; local4_1_m7e323c3868663985 < 3; local4_1_m7e323c3868663985++) {
         for (int local5_2_m7e323c3868663985 = 0; local5_2_m7e323c3868663985 < 9; local5_2_m7e323c3868663985++) {
            this.addSlot(
               new Slot(
                  arg0_m7e323c3868663985,
                  local5_2_m7e323c3868663985 + (local4_1_m7e323c3868663985 + 1) * 9,
                  arg1_m7e323c3868663985 + local5_2_m7e323c3868663985 * 18,
                  arg2_m7e323c3868663985 + local4_1_m7e323c3868663985 * 18
               )
            );
         }
      }
   }

   private void synchronizeSlotToRemote(int arg0_m16d3a55f490de7e6, ItemStack arg1_m16d3a55f490de7e6, Supplier<ItemStack> arg2_m16d3a55f490de7e6) {
      if (!this.suppressRemoteUpdates) {
         ItemStack local4_1_m16d3a55f490de7e6 = this.remoteSlots.get(arg0_m16d3a55f490de7e6);
         if (!ItemStack.matches(local4_1_m16d3a55f490de7e6, arg1_m16d3a55f490de7e6)) {
            ItemStack local5_2_m16d3a55f490de7e6 = arg2_m16d3a55f490de7e6.get();
            this.remoteSlots.set(arg0_m16d3a55f490de7e6, local5_2_m16d3a55f490de7e6);
            if (this.synchronizer != null) {
               this.synchronizer.sendSlotChange(this, arg0_m16d3a55f490de7e6, local5_2_m16d3a55f490de7e6);
            }
         }
      }
   }

   public abstract ItemStack quickMoveStack(Player var1, int var2);

   public void transferState(AbstractContainerMenu arg0_mb7d8f379ea46a432) {
      Table<Container, Integer, Integer> local2_1_mb7d8f379ea46a432 = HashBasedTable.create();

      for (int local3_2_mb7d8f379ea46a432 = 0; local3_2_mb7d8f379ea46a432 < arg0_mb7d8f379ea46a432.slots.size(); local3_2_mb7d8f379ea46a432++) {
         Slot local4_3_mb7d8f379ea46a432 = arg0_mb7d8f379ea46a432.slots.get(local3_2_mb7d8f379ea46a432);
         local2_1_mb7d8f379ea46a432.put(local4_3_mb7d8f379ea46a432.container, local4_3_mb7d8f379ea46a432.getContainerSlot(), local3_2_mb7d8f379ea46a432);
      }

      for (int local3_6_mb7d8f379ea46a432 = 0; local3_6_mb7d8f379ea46a432 < this.slots.size(); local3_6_mb7d8f379ea46a432++) {
         Slot local4_7_mb7d8f379ea46a432 = this.slots.get(local3_6_mb7d8f379ea46a432);
         Integer local5_8_mb7d8f379ea46a432 = local2_1_mb7d8f379ea46a432.get(
            local4_7_mb7d8f379ea46a432.container, local4_7_mb7d8f379ea46a432.getContainerSlot()
         );
         if (local5_8_mb7d8f379ea46a432 != null) {
            this.lastSlots.set(local3_6_mb7d8f379ea46a432, arg0_mb7d8f379ea46a432.lastSlots.get(local5_8_mb7d8f379ea46a432));
            this.remoteSlots.set(local3_6_mb7d8f379ea46a432, arg0_mb7d8f379ea46a432.remoteSlots.get(local5_8_mb7d8f379ea46a432));
         }
      }
   }

   private void triggerSlotListeners(int arg0_mc02f17111f895108, ItemStack arg1_mc02f17111f895108, Supplier<ItemStack> arg2_mc02f17111f895108) {
      ItemStack local4_1_mc02f17111f895108 = this.lastSlots.get(arg0_mc02f17111f895108);
      if (!ItemStack.matches(local4_1_mc02f17111f895108, arg1_mc02f17111f895108)) {
         ItemStack local5_2_mc02f17111f895108 = arg2_mc02f17111f895108.get();
         this.lastSlots.set(arg0_mc02f17111f895108, local5_2_mc02f17111f895108);

         for (ContainerListener local7_4_mc02f17111f895108 : this.containerListeners) {
            local7_4_mc02f17111f895108.slotChanged(this, arg0_mc02f17111f895108, local5_2_mc02f17111f895108);
         }
      }
   }

   public void initializeContents(int arg0_m40bc4531bdd2b981, List<ItemStack> arg1_m40bc4531bdd2b981, ItemStack arg2_m40bc4531bdd2b981) {
      for (int local4_1_m40bc4531bdd2b981 = 0; local4_1_m40bc4531bdd2b981 < arg1_m40bc4531bdd2b981.size(); local4_1_m40bc4531bdd2b981++) {
         this.getSlot(local4_1_m40bc4531bdd2b981).set(arg1_m40bc4531bdd2b981.get(local4_1_m40bc4531bdd2b981));
      }

      this.carried = arg2_m40bc4531bdd2b981;
      this.stateId = arg0_m40bc4531bdd2b981;
   }

   private void updateDataSlotListeners(int arg0_m486563a8908c4ab3, int arg1_m486563a8908c4ab3) {
      for (ContainerListener local4_2_m486563a8908c4ab3 : this.containerListeners) {
         local4_2_m486563a8908c4ab3.dataChanged(this, arg0_m486563a8908c4ab3, arg1_m486563a8908c4ab3);
      }
   }

   public void resumeRemoteUpdates() {
      this.suppressRemoteUpdates = false;
   }

   private static void dropOrPlaceInInventory(Player arg0_m9cda2a08cf404462, ItemStack arg1_m9cda2a08cf404462) {
      boolean local2_3_m9cda2a08cf404462 = arg0_m9cda2a08cf404462.isRemoved()
         && arg0_m9cda2a08cf404462.getRemovalReason() != Entity.RemovalReason.CHANGED_DIMENSION;
      boolean local3_5_m9cda2a08cf404462;
      if (arg0_m9cda2a08cf404462 instanceof ServerPlayer local4_4_m9cda2a08cf404462 && local4_4_m9cda2a08cf404462.hasDisconnected()) {
         local3_5_m9cda2a08cf404462 = true;
      } else {
         local3_5_m9cda2a08cf404462 = false;
      }

      boolean local4_8_m9cda2a08cf404462 = local3_5_m9cda2a08cf404462;
      if (local2_3_m9cda2a08cf404462 || local4_8_m9cda2a08cf404462) {
         arg0_m9cda2a08cf404462.drop(arg1_m9cda2a08cf404462, false);
      } else if (arg0_m9cda2a08cf404462 instanceof ServerPlayer) {
         arg0_m9cda2a08cf404462.getInventory().placeItemBackInInventory(arg1_m9cda2a08cf404462);
      }
   }

   public static boolean canItemQuickReplace(@Nullable Slot arg0_m7939e3b06edac2d6, ItemStack arg1_m7939e3b06edac2d6, boolean arg2_m7939e3b06edac2d6) {
      boolean local3_4_m7939e3b06edac2d6 = arg0_m7939e3b06edac2d6 == null || !arg0_m7939e3b06edac2d6.hasItem();
      return !local3_4_m7939e3b06edac2d6 && ItemStack.isSameItemSameComponents(arg1_m7939e3b06edac2d6, arg0_m7939e3b06edac2d6.getItem())
         ? arg0_m7939e3b06edac2d6.getItem().getCount() + (arg2_m7939e3b06edac2d6 ? 0 : arg1_m7939e3b06edac2d6.getCount())
            <= arg1_m7939e3b06edac2d6.getMaxStackSize()
         : local3_4_m7939e3b06edac2d6;
   }

   public static int getQuickcraftMask(int arg0_m0d0ac664c8735117, int arg1_m0d0ac664c8735117) {
      return arg0_m0d0ac664c8735117 & 3 | (arg1_m0d0ac664c8735117 & 3) << 2;
   }

   public void setCarried(ItemStack arg0_m3d14be19e7bfe229) {
      this.carried = arg0_m3d14be19e7bfe229;
   }

   public void clicked(int arg0_mf5e0b07579249b21, int arg1_mf5e0b07579249b21, ClickType arg2_mf5e0b07579249b21, Player arg3_mf5e0b07579249b21) {
      try {
         this.doClick(arg0_mf5e0b07579249b21, arg1_mf5e0b07579249b21, arg2_mf5e0b07579249b21, arg3_mf5e0b07579249b21);
      } catch (Exception local5_3_mf5e0b07579249b21) {
         CrashReport local6_4_mf5e0b07579249b21 = CrashReport.forThrowable(local5_3_mf5e0b07579249b21, "Container click");
         CrashReportCategory local7_5_mf5e0b07579249b21 = local6_4_mf5e0b07579249b21.addCategory("Click info");
         local7_5_mf5e0b07579249b21.setDetail("Menu Type", () -> this.menuType != null ? BuiltInRegistries.MENU.getKey(this.menuType).toString() : "<no type>");
         local7_5_mf5e0b07579249b21.setDetail("Menu Class", () -> this.getClass().getCanonicalName());
         local7_5_mf5e0b07579249b21.setDetail("Slot Count", this.slots.size());
         local7_5_mf5e0b07579249b21.setDetail("Slot", arg0_mf5e0b07579249b21);
         local7_5_mf5e0b07579249b21.setDetail("Button", arg1_mf5e0b07579249b21);
         local7_5_mf5e0b07579249b21.setDetail("Type", arg2_mf5e0b07579249b21);
         throw new ReportedException(local6_4_mf5e0b07579249b21);
      }
   }

   protected static void checkContainerDataCount(ContainerData arg0_m884de0add94794f1, int arg1_m884de0add94794f1) {
      int local2_1_m884de0add94794f1 = arg0_m884de0add94794f1.getCount();
      if (local2_1_m884de0add94794f1 < arg1_m884de0add94794f1) {
         throw new IllegalArgumentException("Container data count " + local2_1_m884de0add94794f1 + " is smaller than expected " + arg1_m884de0add94794f1);
      }
   }

   public static int getQuickcraftType(int arg0_mca7cef4b6c56eb29) {
      return arg0_mca7cef4b6c56eb29 >> 2 & 3;
   }

   public int getStateId() {
      return this.stateId;
   }

   public static int getRedstoneSignalFromContainer(@Nullable Container arg0_mb6d7c3933cf6a381) {
      if (arg0_mb6d7c3933cf6a381 == null) {
         return 0;
      }

      float local1_2_mb6d7c3933cf6a381 = 0.0F;

      for (int local2_3_mb6d7c3933cf6a381 = 0; local2_3_mb6d7c3933cf6a381 < arg0_mb6d7c3933cf6a381.getContainerSize(); local2_3_mb6d7c3933cf6a381++) {
         ItemStack local3_4_mb6d7c3933cf6a381 = arg0_mb6d7c3933cf6a381.getItem(local2_3_mb6d7c3933cf6a381);
         if (!local3_4_mb6d7c3933cf6a381.isEmpty()) {
            local1_2_mb6d7c3933cf6a381 += (float)local3_4_mb6d7c3933cf6a381.getCount() / arg0_mb6d7c3933cf6a381.getMaxStackSize(local3_4_mb6d7c3933cf6a381);
         }
      }

      local1_2_mb6d7c3933cf6a381 /= arg0_mb6d7c3933cf6a381.getContainerSize();
      return Mth.lerpDiscrete(local1_2_mb6d7c3933cf6a381, 0, 15);
   }

   public ItemStack getCarried() {
      return this.carried;
   }

   protected void addStandardInventorySlots(Container arg0_m617db9367451a602, int arg1_m617db9367451a602, int arg2_m617db9367451a602) {
      this.addInventoryExtendedSlots(arg0_m617db9367451a602, arg1_m617db9367451a602, arg2_m617db9367451a602);
      int local4_1_m617db9367451a602 = 4;
      int local5_2_m617db9367451a602 = 58;
      this.addInventoryHotbarSlots(arg0_m617db9367451a602, arg1_m617db9367451a602, arg2_m617db9367451a602 + 58);
   }

   public void broadcastFullState() {
      for (int local1_1_m96e07eefd95841b0 = 0; local1_1_m96e07eefd95841b0 < this.slots.size(); local1_1_m96e07eefd95841b0++) {
         ItemStack local2_2_m96e07eefd95841b0 = this.slots.get(local1_1_m96e07eefd95841b0).getItem();
         this.triggerSlotListeners(local1_1_m96e07eefd95841b0, local2_2_m96e07eefd95841b0, local2_2_m96e07eefd95841b0::copy);
      }

      for (int local1_5_m96e07eefd95841b0 = 0; local1_5_m96e07eefd95841b0 < this.dataSlots.size(); local1_5_m96e07eefd95841b0++) {
         DataSlot local2_6_m96e07eefd95841b0 = this.dataSlots.get(local1_5_m96e07eefd95841b0);
         if (local2_6_m96e07eefd95841b0.checkAndClearUpdateFlag()) {
            this.updateDataSlotListeners(local1_5_m96e07eefd95841b0, local2_6_m96e07eefd95841b0.get());
         }
      }

      this.sendAllDataToRemote();
   }

   protected void clearContainer(Player arg0_m2d7e4a07bfef066b, Container arg1_m2d7e4a07bfef066b) {
      for (int local3_1_m2d7e4a07bfef066b = 0; local3_1_m2d7e4a07bfef066b < arg1_m2d7e4a07bfef066b.getContainerSize(); local3_1_m2d7e4a07bfef066b++) {
         dropOrPlaceInInventory(arg0_m2d7e4a07bfef066b, arg1_m2d7e4a07bfef066b.removeItemNoUpdate(local3_1_m2d7e4a07bfef066b));
      }
   }

   private void synchronizeCarriedToRemote() {
      if (!this.suppressRemoteUpdates && !ItemStack.matches(this.getCarried(), this.remoteCarried)) {
         this.remoteCarried = this.getCarried().copy();
         if (this.synchronizer != null) {
            this.synchronizer.sendCarriedChange(this, this.remoteCarried);
         }
      }
   }

   public void removed(Player arg0_m9d0bf12c1ed3398d) {
      if (arg0_m9d0bf12c1ed3398d instanceof ServerPlayer) {
         ItemStack local2_1_m9d0bf12c1ed3398d = this.getCarried();
         if (!local2_1_m9d0bf12c1ed3398d.isEmpty()) {
            dropOrPlaceInInventory(arg0_m9d0bf12c1ed3398d, local2_1_m9d0bf12c1ed3398d);
            this.setCarried(ItemStack.EMPTY);
         }
      }
   }

   protected static void checkContainerSize(Container arg0_m0b5b8b83e26a1dc7, int arg1_m0b5b8b83e26a1dc7) {
      int local2_1_m0b5b8b83e26a1dc7 = arg0_m0b5b8b83e26a1dc7.getContainerSize();
      if (local2_1_m0b5b8b83e26a1dc7 < arg1_m0b5b8b83e26a1dc7) {
         throw new IllegalArgumentException("Container size " + local2_1_m0b5b8b83e26a1dc7 + " is smaller than expected " + arg1_m0b5b8b83e26a1dc7);
      }
   }

   public MenuType<?> getType() {
      if (this.menuType == null) {
         throw new UnsupportedOperationException("Unable to construct this menu by type");
      } else {
         return this.menuType;
      }
   }

   public boolean isValidSlotIndex(int arg0_mda55f713dde7bd16) {
      return arg0_mda55f713dde7bd16 == -1 || arg0_mda55f713dde7bd16 == -999 || arg0_mda55f713dde7bd16 < this.slots.size();
   }

   protected DataSlot addDataSlot(DataSlot arg0_m362ea16129d96a74) {
      this.dataSlots.add(arg0_m362ea16129d96a74);
      this.remoteDataSlots.add(0);
      return arg0_m362ea16129d96a74;
   }

   public static int getQuickCraftPlaceCount(Set<Slot> arg0_m3a98aff0cf907d0d, int arg1_m3a98aff0cf907d0d, ItemStack arg2_m3a98aff0cf907d0d) {
      return switch (arg1_m3a98aff0cf907d0d) {
         case 0 -> Mth.floor((float)arg2_m3a98aff0cf907d0d.getCount() / arg0_m3a98aff0cf907d0d.size());
         case 1 -> 1;
         case 2 -> arg2_m3a98aff0cf907d0d.getMaxStackSize();
         default -> arg2_m3a98aff0cf907d0d.getCount();
      };
   }

   public static boolean isValidQuickcraftType(int arg0_mdcdd1036e9ae8d58, Player arg1_mdcdd1036e9ae8d58) {
      if (arg0_mdcdd1036e9ae8d58 == 0) {
         return true;
      } else {
         return arg0_mdcdd1036e9ae8d58 == 1 ? true : arg0_mdcdd1036e9ae8d58 == 2 && arg1_mdcdd1036e9ae8d58.hasInfiniteMaterials();
      }
   }

   public NonNullList<ItemStack> getItems() {
      NonNullList<ItemStack> local1_1_mbf0bfb0963f89dbe = NonNullList.create();

      for (Slot local3_3_mbf0bfb0963f89dbe : this.slots) {
         local1_1_mbf0bfb0963f89dbe.add(local3_3_mbf0bfb0963f89dbe.getItem());
      }

      return local1_1_mbf0bfb0963f89dbe;
   }

   public void setItem(int arg0_mc5cca51c3fc2e01d, int arg1_mc5cca51c3fc2e01d, ItemStack arg2_mc5cca51c3fc2e01d) {
      this.getSlot(arg0_mc5cca51c3fc2e01d).set(arg2_mc5cca51c3fc2e01d);
      this.stateId = arg1_mc5cca51c3fc2e01d;
   }

   public void slotsChanged(Container arg0_md0360f9464dd7c34) {
      this.broadcastChanges();
   }

   protected boolean moveItemStackTo(ItemStack arg0_m7f44d78847538a01, int arg1_m7f44d78847538a01, int arg2_m7f44d78847538a01, boolean arg3_m7f44d78847538a01) {
      boolean local5_1_m7f44d78847538a01 = false;
      int local6_2_m7f44d78847538a01 = arg1_m7f44d78847538a01;
      if (arg3_m7f44d78847538a01) {
         local6_2_m7f44d78847538a01 = arg2_m7f44d78847538a01 - 1;
      }

      if (arg0_m7f44d78847538a01.isStackable()) {
         while (
            !arg0_m7f44d78847538a01.isEmpty()
               && (arg3_m7f44d78847538a01 ? local6_2_m7f44d78847538a01 >= arg1_m7f44d78847538a01 : local6_2_m7f44d78847538a01 < arg2_m7f44d78847538a01)
         ) {
            Slot local7_7_m7f44d78847538a01 = this.slots.get(local6_2_m7f44d78847538a01);
            ItemStack local8_8_m7f44d78847538a01 = local7_7_m7f44d78847538a01.getItem();
            if (!local8_8_m7f44d78847538a01.isEmpty() && ItemStack.isSameItemSameComponents(arg0_m7f44d78847538a01, local8_8_m7f44d78847538a01)) {
               int local9_9_m7f44d78847538a01 = local8_8_m7f44d78847538a01.getCount() + arg0_m7f44d78847538a01.getCount();
               int local10_10_m7f44d78847538a01 = local7_7_m7f44d78847538a01.getMaxStackSize(local8_8_m7f44d78847538a01);
               if (local9_9_m7f44d78847538a01 <= local10_10_m7f44d78847538a01) {
                  arg0_m7f44d78847538a01.setCount(0);
                  local8_8_m7f44d78847538a01.setCount(local9_9_m7f44d78847538a01);
                  local7_7_m7f44d78847538a01.setChanged();
                  local5_1_m7f44d78847538a01 = true;
               } else if (local8_8_m7f44d78847538a01.getCount() < local10_10_m7f44d78847538a01) {
                  arg0_m7f44d78847538a01.shrink(local10_10_m7f44d78847538a01 - local8_8_m7f44d78847538a01.getCount());
                  local8_8_m7f44d78847538a01.setCount(local10_10_m7f44d78847538a01);
                  local7_7_m7f44d78847538a01.setChanged();
                  local5_1_m7f44d78847538a01 = true;
               }
            }

            if (arg3_m7f44d78847538a01) {
               local6_2_m7f44d78847538a01--;
            } else {
               local6_2_m7f44d78847538a01++;
            }
         }
      }

      if (!arg0_m7f44d78847538a01.isEmpty()) {
         if (arg3_m7f44d78847538a01) {
            local6_2_m7f44d78847538a01 = arg2_m7f44d78847538a01 - 1;
         } else {
            local6_2_m7f44d78847538a01 = arg1_m7f44d78847538a01;
         }

         while (arg3_m7f44d78847538a01 ? local6_2_m7f44d78847538a01 >= arg1_m7f44d78847538a01 : local6_2_m7f44d78847538a01 < arg2_m7f44d78847538a01) {
            Slot local7_20_m7f44d78847538a01 = this.slots.get(local6_2_m7f44d78847538a01);
            ItemStack local8_21_m7f44d78847538a01 = local7_20_m7f44d78847538a01.getItem();
            if (local8_21_m7f44d78847538a01.isEmpty() && local7_20_m7f44d78847538a01.mayPlace(arg0_m7f44d78847538a01)) {
               int local9_22_m7f44d78847538a01 = local7_20_m7f44d78847538a01.getMaxStackSize(arg0_m7f44d78847538a01);
               local7_20_m7f44d78847538a01.setByPlayer(arg0_m7f44d78847538a01.split(Math.min(arg0_m7f44d78847538a01.getCount(), local9_22_m7f44d78847538a01)));
               local7_20_m7f44d78847538a01.setChanged();
               local5_1_m7f44d78847538a01 = true;
               break;
            }

            if (arg3_m7f44d78847538a01) {
               local6_2_m7f44d78847538a01--;
            } else {
               local6_2_m7f44d78847538a01++;
            }
         }
      }

      return local5_1_m7f44d78847538a01;
   }

   public void setSynchronizer(ContainerSynchronizer arg0_m51eff64452301448) {
      this.synchronizer = arg0_m51eff64452301448;
      this.sendAllDataToRemote();
   }

   public void broadcastChanges() {
      for (int local1_1_mf257027d36a70829 = 0; local1_1_mf257027d36a70829 < this.slots.size(); local1_1_mf257027d36a70829++) {
         ItemStack local2_2_mf257027d36a70829 = this.slots.get(local1_1_mf257027d36a70829).getItem();
         Supplier<ItemStack> local3_3_mf257027d36a70829 = Suppliers.memoize(local2_2_mf257027d36a70829::copy);
         this.triggerSlotListeners(local1_1_mf257027d36a70829, local2_2_mf257027d36a70829, local3_3_mf257027d36a70829);
         this.synchronizeSlotToRemote(local1_1_mf257027d36a70829, local2_2_mf257027d36a70829, local3_3_mf257027d36a70829);
      }

      this.synchronizeCarriedToRemote();

      for (int local1_6_mf257027d36a70829 = 0; local1_6_mf257027d36a70829 < this.dataSlots.size(); local1_6_mf257027d36a70829++) {
         DataSlot local2_7_mf257027d36a70829 = this.dataSlots.get(local1_6_mf257027d36a70829);
         int local3_8_mf257027d36a70829 = local2_7_mf257027d36a70829.get();
         if (local2_7_mf257027d36a70829.checkAndClearUpdateFlag()) {
            this.updateDataSlotListeners(local1_6_mf257027d36a70829, local3_8_mf257027d36a70829);
         }

         this.synchronizeDataSlotToRemote(local1_6_mf257027d36a70829, local3_8_mf257027d36a70829);
      }
   }

   public OptionalInt findSlot(Container arg0_m3336c12f6f341813, int arg1_m3336c12f6f341813) {
      for (int local3_1_m3336c12f6f341813 = 0; local3_1_m3336c12f6f341813 < this.slots.size(); local3_1_m3336c12f6f341813++) {
         Slot local4_2_m3336c12f6f341813 = this.slots.get(local3_1_m3336c12f6f341813);
         if (local4_2_m3336c12f6f341813.container == arg0_m3336c12f6f341813 && arg1_m3336c12f6f341813 == local4_2_m3336c12f6f341813.getContainerSlot()) {
            return OptionalInt.of(local3_1_m3336c12f6f341813);
         }
      }

      return OptionalInt.empty();
   }

   private void synchronizeDataSlotToRemote(int arg0_m6c78f0d66535d1d7, int arg1_m6c78f0d66535d1d7) {
      if (!this.suppressRemoteUpdates) {
         int local3_1_m6c78f0d66535d1d7 = this.remoteDataSlots.getInt(arg0_m6c78f0d66535d1d7);
         if (local3_1_m6c78f0d66535d1d7 != arg1_m6c78f0d66535d1d7) {
            this.remoteDataSlots.set(arg0_m6c78f0d66535d1d7, arg1_m6c78f0d66535d1d7);
            if (this.synchronizer != null) {
               this.synchronizer.sendDataChange(this, arg0_m6c78f0d66535d1d7, arg1_m6c78f0d66535d1d7);
            }
         }
      }
   }

   public Slot getSlot(int arg0_md1a950e99cc0bbd7) {
      return this.slots.get(arg0_md1a950e99cc0bbd7);
   }

   protected static boolean stillValid(ContainerLevelAccess arg0_m7cb24c3b0ea5d5fa, Player arg1_m7cb24c3b0ea5d5fa, Block arg2_m7cb24c3b0ea5d5fa) {
      return arg0_m7cb24c3b0ea5d5fa.evaluate(
         (arg2_m7759e3583c06b6c7, arg3_m7759e3583c06b6c7) -> !arg2_m7759e3583c06b6c7.getBlockState(arg3_m7759e3583c06b6c7).is(arg2_m7cb24c3b0ea5d5fa)
            ? false
            : arg1_m7cb24c3b0ea5d5fa.canInteractWithBlock(arg3_m7759e3583c06b6c7, 4.0),
         true
      );
   }

   public void setSelectedBundleItemIndex(int arg0_m208e23d1d1729272, int arg1_m208e23d1d1729272) {
      if (arg0_m208e23d1d1729272 >= 0 && arg0_m208e23d1d1729272 < this.slots.size()) {
         ItemStack local3_1_m208e23d1d1729272 = this.slots.get(arg0_m208e23d1d1729272).getItem();
         BundleItem.toggleSelectedItem(local3_1_m208e23d1d1729272, arg1_m208e23d1d1729272);
      }
   }

   public int incrementStateId() {
      this.stateId = this.stateId + 1 & 32767;
      return this.stateId;
   }

   private boolean tryItemClickBehaviourOverride(
      Player arg0_m74b6ee3697d866b1,
      ClickAction arg1_m74b6ee3697d866b1,
      Slot arg2_m74b6ee3697d866b1,
      ItemStack arg3_m74b6ee3697d866b1,
      ItemStack arg4_m74b6ee3697d866b1
   ) {
      FeatureFlagSet local6_1_m74b6ee3697d866b1 = arg0_m74b6ee3697d866b1.level().enabledFeatures();
      return arg4_m74b6ee3697d866b1.isItemEnabled(local6_1_m74b6ee3697d866b1)
            && arg4_m74b6ee3697d866b1.overrideStackedOnOther(arg2_m74b6ee3697d866b1, arg1_m74b6ee3697d866b1, arg0_m74b6ee3697d866b1)
         ? true
         : arg3_m74b6ee3697d866b1.isItemEnabled(local6_1_m74b6ee3697d866b1)
            && arg3_m74b6ee3697d866b1.overrideOtherStackedOnMe(
               arg4_m74b6ee3697d866b1, arg2_m74b6ee3697d866b1, arg1_m74b6ee3697d866b1, arg0_m74b6ee3697d866b1, this.createCarriedSlotAccess()
            );
   }

   public void sendAllDataToRemote() {
      int local1_1_mbba6628f462eb937 = 0;

      for (int local2_2_mbba6628f462eb937 = this.slots.size(); local1_1_mbba6628f462eb937 < local2_2_mbba6628f462eb937; local1_1_mbba6628f462eb937++) {
         this.remoteSlots.set(local1_1_mbba6628f462eb937, this.slots.get(local1_1_mbba6628f462eb937).getItem().copy());
      }

      this.remoteCarried = this.getCarried().copy();
      local1_1_mbba6628f462eb937 = 0;

      for (int local2_4_mbba6628f462eb937 = this.dataSlots.size(); local1_1_mbba6628f462eb937 < local2_4_mbba6628f462eb937; local1_1_mbba6628f462eb937++) {
         this.remoteDataSlots.set(local1_1_mbba6628f462eb937, this.dataSlots.get(local1_1_mbba6628f462eb937).get());
      }

      if (this.synchronizer != null) {
         this.synchronizer.sendInitialData(this, this.remoteSlots, this.remoteCarried, this.remoteDataSlots.toIntArray());
      }
   }

   protected void addInventoryHotbarSlots(Container arg0_m27bf40653516a726, int arg1_m27bf40653516a726, int arg2_m27bf40653516a726) {
      for (int local4_1_m27bf40653516a726 = 0; local4_1_m27bf40653516a726 < 9; local4_1_m27bf40653516a726++) {
         this.addSlot(
            new Slot(arg0_m27bf40653516a726, local4_1_m27bf40653516a726, arg1_m27bf40653516a726 + local4_1_m27bf40653516a726 * 18, arg2_m27bf40653516a726)
         );
      }
   }

   protected Slot addSlot(Slot arg0_m4359334adb725d34) {
      arg0_m4359334adb725d34.index = this.slots.size();
      this.slots.add(arg0_m4359334adb725d34);
      this.lastSlots.add(ItemStack.EMPTY);
      this.remoteSlots.add(ItemStack.EMPTY);
      return arg0_m4359334adb725d34;
   }

   public static int getRedstoneSignalFromBlockEntity(@Nullable BlockEntity arg0_m391ac19b22a4d8fd) {
      return arg0_m391ac19b22a4d8fd instanceof Container ? getRedstoneSignalFromContainer((Container)arg0_m391ac19b22a4d8fd) : 0;
   }

   public void addSlotListener(ContainerListener arg0_m0105c5759d77ad14) {
      if (!this.containerListeners.contains(arg0_m0105c5759d77ad14)) {
         this.containerListeners.add(arg0_m0105c5759d77ad14);
         this.broadcastChanges();
      }
   }

   public void setRemoteSlotNoCopy(int arg0_m25884313b82c1277, ItemStack arg1_m25884313b82c1277) {
      if (arg0_m25884313b82c1277 >= 0 && arg0_m25884313b82c1277 < this.remoteSlots.size()) {
         this.remoteSlots.set(arg0_m25884313b82c1277, arg1_m25884313b82c1277);
      } else {
         LOGGER.debug("Incorrect slot index: {} available slots: {}", arg0_m25884313b82c1277, this.remoteSlots.size());
      }
   }

   public void removeSlotListener(ContainerListener arg0_mc9f39e9e1ac99bdc) {
      this.containerListeners.remove(arg0_mc9f39e9e1ac99bdc);
   }

   protected void addDataSlots(ContainerData arg0_m13db59ae842f1fb8) {
      for (int local2_1_m13db59ae842f1fb8 = 0; local2_1_m13db59ae842f1fb8 < arg0_m13db59ae842f1fb8.getCount(); local2_1_m13db59ae842f1fb8++) {
         this.addDataSlot(DataSlot.forContainer(arg0_m13db59ae842f1fb8, local2_1_m13db59ae842f1fb8));
      }
   }

   public boolean canTakeItemForPickAll(ItemStack arg0_md5382ed5a9484bfc, Slot arg1_md5382ed5a9484bfc) {
      return true;
   }
}

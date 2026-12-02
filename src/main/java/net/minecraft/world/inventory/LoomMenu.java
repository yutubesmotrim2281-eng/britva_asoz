package net.minecraft.world.inventory;

import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BannerPatternTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.BannerPatternItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

public class LoomMenu extends AbstractContainerMenu {
   private static final int PATTERN_NOT_SET = -1;
   private static final int INV_SLOT_START = 4;
   private static final int INV_SLOT_END = 31;
   private static final int USE_ROW_SLOT_START = 31;
   private static final int USE_ROW_SLOT_END = 40;
   private final ContainerLevelAccess access;
   final DataSlot selectedBannerPatternIndex = DataSlot.standalone();
   private List<Holder<BannerPattern>> selectablePatterns = List.of();
   Runnable slotUpdateListener = () -> {};
   private final HolderGetter<BannerPattern> patternGetter;
   final Slot bannerSlot;
   final Slot dyeSlot;
   private final Slot patternSlot;
   private final Slot resultSlot;
   long lastSoundTime;
   private final Container inputContainer = new SimpleContainer(3) {
      @Override
      public void setChanged() {
         super.setChanged();
         LoomMenu.this.slotsChanged(this);
         LoomMenu.this.slotUpdateListener.run();
      }
   };
   private final Container outputContainer = new SimpleContainer(1) {
      @Override
      public void setChanged() {
         super.setChanged();
         LoomMenu.this.slotUpdateListener.run();
      }
   };

   public Slot getResultSlot() {
      return this.resultSlot;
   }

   @Override
   public void slotsChanged(Container arg0_mf69dc43149e8643c) {
      ItemStack local2_1_mf69dc43149e8643c = this.bannerSlot.getItem();
      ItemStack local3_2_mf69dc43149e8643c = this.dyeSlot.getItem();
      ItemStack local4_3_mf69dc43149e8643c = this.patternSlot.getItem();
      if (!local2_1_mf69dc43149e8643c.isEmpty() && !local3_2_mf69dc43149e8643c.isEmpty()) {
         int local5_4_mf69dc43149e8643c = this.selectedBannerPatternIndex.get();
         boolean local6_5_mf69dc43149e8643c = this.isValidPatternIndex(local5_4_mf69dc43149e8643c);
         List<Holder<BannerPattern>> local7_6_mf69dc43149e8643c = this.selectablePatterns;
         this.selectablePatterns = this.getSelectablePatterns(local4_3_mf69dc43149e8643c);
         Holder<BannerPattern> local8_7_mf69dc43149e8643c;
         if (this.selectablePatterns.size() == 1) {
            this.selectedBannerPatternIndex.set(0);
            local8_7_mf69dc43149e8643c = this.selectablePatterns.get(0);
         } else if (!local6_5_mf69dc43149e8643c) {
            this.selectedBannerPatternIndex.set(-1);
            local8_7_mf69dc43149e8643c = null;
         } else {
            Holder<BannerPattern> local9_11_mf69dc43149e8643c = local7_6_mf69dc43149e8643c.get(local5_4_mf69dc43149e8643c);
            int local10_12_mf69dc43149e8643c = this.selectablePatterns.indexOf(local9_11_mf69dc43149e8643c);
            if (local10_12_mf69dc43149e8643c != -1) {
               local8_7_mf69dc43149e8643c = local9_11_mf69dc43149e8643c;
               this.selectedBannerPatternIndex.set(local10_12_mf69dc43149e8643c);
            } else {
               local8_7_mf69dc43149e8643c = null;
               this.selectedBannerPatternIndex.set(-1);
            }
         }

         if (local8_7_mf69dc43149e8643c != null) {
            BannerPatternLayers local9_17_mf69dc43149e8643c = local2_1_mf69dc43149e8643c.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
            boolean local10_20_mf69dc43149e8643c = local9_17_mf69dc43149e8643c.layers().size() >= 6;
            if (local10_20_mf69dc43149e8643c) {
               this.selectedBannerPatternIndex.set(-1);
               this.resultSlot.set(ItemStack.EMPTY);
            } else {
               this.setupResultSlot(local8_7_mf69dc43149e8643c);
            }
         } else {
            this.resultSlot.set(ItemStack.EMPTY);
         }

         this.broadcastChanges();
      } else {
         this.resultSlot.set(ItemStack.EMPTY);
         this.selectablePatterns = List.of();
         this.selectedBannerPatternIndex.set(-1);
      }
   }

   public int getSelectedBannerPatternIndex() {
      return this.selectedBannerPatternIndex.get();
   }

   public LoomMenu(int arg0_mf0baad895d65bb17, Inventory arg1_mf0baad895d65bb17, final ContainerLevelAccess arg2_mf0baad895d65bb17) {
      super(MenuType.LOOM, arg0_mf0baad895d65bb17);
      this.access = arg2_mf0baad895d65bb17;
      this.bannerSlot = this.addSlot(new Slot(this.inputContainer, 0, 13, 26) {
         @Override
         public boolean mayPlace(ItemStack arg0_m375c2723df95ce8a) {
            return arg0_m375c2723df95ce8a.getItem() instanceof BannerItem;
         }
      });
      this.dyeSlot = this.addSlot(new Slot(this.inputContainer, 1, 33, 26) {
         @Override
         public boolean mayPlace(ItemStack arg0_m4dd79554fd6259b9) {
            return arg0_m4dd79554fd6259b9.getItem() instanceof DyeItem;
         }
      });
      this.patternSlot = this.addSlot(new Slot(this.inputContainer, 2, 23, 45) {
         @Override
         public boolean mayPlace(ItemStack arg0_mcd9d59a6ef3fbbc9) {
            return arg0_mcd9d59a6ef3fbbc9.getItem() instanceof BannerPatternItem;
         }
      });
      this.resultSlot = this.addSlot(new Slot(this.outputContainer, 0, 143, 57) {
         @Override
         public boolean mayPlace(ItemStack arg0_m94936cdf3dbe24bd) {
            return false;
         }

         @Override
         public void onTake(Player arg0_m6f502aa3d1c3ca5e, ItemStack arg1_m6f502aa3d1c3ca5e) {
            LoomMenu.this.bannerSlot.remove(1);
            LoomMenu.this.dyeSlot.remove(1);
            if (!LoomMenu.this.bannerSlot.hasItem() || !LoomMenu.this.dyeSlot.hasItem()) {
               LoomMenu.this.selectedBannerPatternIndex.set(-1);
            }

            arg2_mf0baad895d65bb17.execute((arg0_m7dcef4eed0dc14ee, arg1_m7dcef4eed0dc14ee) -> {
               long local3_1_m7dcef4eed0dc14ee = arg0_m7dcef4eed0dc14ee.getGameTime();
               if (LoomMenu.this.lastSoundTime != local3_1_m7dcef4eed0dc14ee) {
                  arg0_m7dcef4eed0dc14ee.playSound((Player)null, arg1_m7dcef4eed0dc14ee, SoundEvents.UI_LOOM_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 1.0F);
                  LoomMenu.this.lastSoundTime = local3_1_m7dcef4eed0dc14ee;
               }
            });
            super.onTake(arg0_m6f502aa3d1c3ca5e, arg1_m6f502aa3d1c3ca5e);
         }
      });
      this.addStandardInventorySlots(arg1_mf0baad895d65bb17, 8, 84);
      this.addDataSlot(this.selectedBannerPatternIndex);
      this.patternGetter = arg1_mf0baad895d65bb17.player.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN);
   }

   public Slot getBannerSlot() {
      return this.bannerSlot;
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_mf7e9e089ad3da04b, int arg1_mf7e9e089ad3da04b) {
      ItemStack local3_1_mf7e9e089ad3da04b = ItemStack.EMPTY;
      Slot local4_2_mf7e9e089ad3da04b = this.slots.get(arg1_mf7e9e089ad3da04b);
      if (local4_2_mf7e9e089ad3da04b != null && local4_2_mf7e9e089ad3da04b.hasItem()) {
         ItemStack local5_3_mf7e9e089ad3da04b = local4_2_mf7e9e089ad3da04b.getItem();
         local3_1_mf7e9e089ad3da04b = local5_3_mf7e9e089ad3da04b.copy();
         if (arg1_mf7e9e089ad3da04b == this.resultSlot.index) {
            if (!this.moveItemStackTo(local5_3_mf7e9e089ad3da04b, 4, 40, true)) {
               return ItemStack.EMPTY;
            }

            local4_2_mf7e9e089ad3da04b.onQuickCraft(local5_3_mf7e9e089ad3da04b, local3_1_mf7e9e089ad3da04b);
         } else if (arg1_mf7e9e089ad3da04b != this.dyeSlot.index
            && arg1_mf7e9e089ad3da04b != this.bannerSlot.index
            && arg1_mf7e9e089ad3da04b != this.patternSlot.index) {
            if (local5_3_mf7e9e089ad3da04b.getItem() instanceof BannerItem) {
               if (!this.moveItemStackTo(local5_3_mf7e9e089ad3da04b, this.bannerSlot.index, this.bannerSlot.index + 1, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (local5_3_mf7e9e089ad3da04b.getItem() instanceof DyeItem) {
               if (!this.moveItemStackTo(local5_3_mf7e9e089ad3da04b, this.dyeSlot.index, this.dyeSlot.index + 1, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (local5_3_mf7e9e089ad3da04b.getItem() instanceof BannerPatternItem) {
               if (!this.moveItemStackTo(local5_3_mf7e9e089ad3da04b, this.patternSlot.index, this.patternSlot.index + 1, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (arg1_mf7e9e089ad3da04b >= 4 && arg1_mf7e9e089ad3da04b < 31) {
               if (!this.moveItemStackTo(local5_3_mf7e9e089ad3da04b, 31, 40, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (arg1_mf7e9e089ad3da04b >= 31 && arg1_mf7e9e089ad3da04b < 40 && !this.moveItemStackTo(local5_3_mf7e9e089ad3da04b, 4, 31, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(local5_3_mf7e9e089ad3da04b, 4, 40, false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_mf7e9e089ad3da04b.isEmpty()) {
            local4_2_mf7e9e089ad3da04b.setByPlayer(ItemStack.EMPTY);
         } else {
            local4_2_mf7e9e089ad3da04b.setChanged();
         }

         if (local5_3_mf7e9e089ad3da04b.getCount() == local3_1_mf7e9e089ad3da04b.getCount()) {
            return ItemStack.EMPTY;
         }

         local4_2_mf7e9e089ad3da04b.onTake(arg0_mf7e9e089ad3da04b, local5_3_mf7e9e089ad3da04b);
      }

      return local3_1_mf7e9e089ad3da04b;
   }

   public LoomMenu(int arg0_m3befb43207f560e8, Inventory arg1_m3befb43207f560e8) {
      this(arg0_m3befb43207f560e8, arg1_m3befb43207f560e8, ContainerLevelAccess.NULL);
   }

   @Override
   public boolean clickMenuButton(Player arg0_m0228f1ae9eebfab4, int arg1_m0228f1ae9eebfab4) {
      if (arg1_m0228f1ae9eebfab4 >= 0 && arg1_m0228f1ae9eebfab4 < this.selectablePatterns.size()) {
         this.selectedBannerPatternIndex.set(arg1_m0228f1ae9eebfab4);
         this.setupResultSlot(this.selectablePatterns.get(arg1_m0228f1ae9eebfab4));
         return true;
      } else {
         return false;
      }
   }

   private boolean isValidPatternIndex(int arg0_mfe219f53308c0e7f) {
      return arg0_mfe219f53308c0e7f >= 0 && arg0_mfe219f53308c0e7f < this.selectablePatterns.size();
   }

   private void setupResultSlot(Holder<BannerPattern> arg0_m7ae1e36a25202b4a) {
      ItemStack local2_1_m7ae1e36a25202b4a = this.bannerSlot.getItem();
      ItemStack local3_2_m7ae1e36a25202b4a = this.dyeSlot.getItem();
      ItemStack local4_3_m7ae1e36a25202b4a = ItemStack.EMPTY;
      if (!local2_1_m7ae1e36a25202b4a.isEmpty() && !local3_2_m7ae1e36a25202b4a.isEmpty()) {
         local4_3_m7ae1e36a25202b4a = local2_1_m7ae1e36a25202b4a.copyWithCount(1);
         DyeColor local5_4_m7ae1e36a25202b4a = ((DyeItem)local3_2_m7ae1e36a25202b4a.getItem()).getDyeColor();
         local4_3_m7ae1e36a25202b4a.update(
            DataComponents.BANNER_PATTERNS,
            BannerPatternLayers.EMPTY,
            arg2_m837b842ba79dc34f -> new BannerPatternLayers.Builder()
               .addAll(arg2_m837b842ba79dc34f)
               .add(arg0_m7ae1e36a25202b4a, local5_4_m7ae1e36a25202b4a)
               .build()
         );
      }

      if (!ItemStack.matches(local4_3_m7ae1e36a25202b4a, this.resultSlot.getItem())) {
         this.resultSlot.set(local4_3_m7ae1e36a25202b4a);
      }
   }

   @Override
   public void removed(Player arg0_mf3cfa0b2c6af59b6) {
      super.removed(arg0_mf3cfa0b2c6af59b6);
      this.access.execute((arg1_me3a26bb29de36c29, arg2_me3a26bb29de36c29) -> this.clearContainer(arg0_mf3cfa0b2c6af59b6, this.inputContainer));
   }

   public Slot getDyeSlot() {
      return this.dyeSlot;
   }

   public void registerUpdateListener(Runnable arg0_m1bc1908e931324e3) {
      this.slotUpdateListener = arg0_m1bc1908e931324e3;
   }

   @Override
   public boolean stillValid(Player arg0_mb821161a3b86c59c) {
      return stillValid(this.access, arg0_mb821161a3b86c59c, Blocks.LOOM);
   }

   public List<Holder<BannerPattern>> getSelectablePatterns() {
      return this.selectablePatterns;
   }

   public Slot getPatternSlot() {
      return this.patternSlot;
   }

   private List<Holder<BannerPattern>> getSelectablePatterns(ItemStack arg0_mf2c17eb30a90459f) {
      if (arg0_mf2c17eb30a90459f.isEmpty()) {
         return this.patternGetter.get(BannerPatternTags.NO_ITEM_REQUIRED).map(ImmutableList::copyOf).orElse(ImmutableList.of());
      } else {
         return arg0_mf2c17eb30a90459f.getItem() instanceof BannerPatternItem local2_2_mf2c17eb30a90459f
            ? this.patternGetter.get(local2_2_mf2c17eb30a90459f.getBannerPattern()).map(ImmutableList::copyOf).orElse(ImmutableList.of())
            : List.of();
      }
   }
}

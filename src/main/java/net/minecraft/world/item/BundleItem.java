package net.minecraft.world.item;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.math.Fraction;

public class BundleItem extends Item {
   public static final int MAX_SHOWN_GRID_ITEMS_X = 4;
   public static final int MAX_SHOWN_GRID_ITEMS_Y = 3;
   public static final int MAX_SHOWN_GRID_ITEMS = 12;
   public static final int OVERFLOWING_MAX_SHOWN_GRID_ITEMS = 11;
   private static final int FULL_BAR_COLOR = ARGB.colorFromFloat(1.0F, 1.0F, 0.33F, 0.33F);
   private static final int BAR_COLOR = ARGB.colorFromFloat(1.0F, 0.44F, 0.53F, 1.0F);
   private static final int TICKS_AFTER_FIRST_THROW = 10;
   private static final int TICKS_BETWEEN_THROWS = 2;
   private static final int TICKS_MAX_THROW_DURATION = 200;

   private boolean dropContent(ItemStack arg0_m07f69fe8d6737aff, Player arg1_m07f69fe8d6737aff) {
      BundleContents local3_1_m07f69fe8d6737aff = arg0_m07f69fe8d6737aff.get(DataComponents.BUNDLE_CONTENTS);
      if (local3_1_m07f69fe8d6737aff != null && !local3_1_m07f69fe8d6737aff.isEmpty()) {
         Optional<ItemStack> local4_2_m07f69fe8d6737aff = removeOneItemFromBundle(arg0_m07f69fe8d6737aff, arg1_m07f69fe8d6737aff, local3_1_m07f69fe8d6737aff);
         if (local4_2_m07f69fe8d6737aff.isPresent()) {
            arg1_m07f69fe8d6737aff.drop(local4_2_m07f69fe8d6737aff.get(), true);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public BundleItem(Item.Properties arg0_ma76a7dc9c2d8450b) {
      super(arg0_ma76a7dc9c2d8450b);
   }

   private static void playRemoveOneSound(Entity arg0_m65c5fb951a155808) {
      arg0_m65c5fb951a155808.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + arg0_m65c5fb951a155808.level().getRandom().nextFloat() * 0.4F);
   }

   public static int getNumberOfItemsToShow(ItemStack arg0_m9f091cea14953b98) {
      BundleContents local1_1_m9f091cea14953b98 = arg0_m9f091cea14953b98.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
      return local1_1_m9f091cea14953b98.getNumberOfItemsToShow();
   }

   @Override
   public boolean overrideStackedOnOther(
      ItemStack arg0_m803213251a814ca3, Slot arg1_m803213251a814ca3, ClickAction arg2_m803213251a814ca3, Player arg3_m803213251a814ca3
   ) {
      BundleContents local5_1_m803213251a814ca3 = arg0_m803213251a814ca3.get(DataComponents.BUNDLE_CONTENTS);
      if (local5_1_m803213251a814ca3 == null) {
         return false;
      }

      ItemStack local6_3_m803213251a814ca3 = arg1_m803213251a814ca3.getItem();
      BundleContents.Mutable local7_4_m803213251a814ca3 = new BundleContents.Mutable(local5_1_m803213251a814ca3);
      if (arg2_m803213251a814ca3 == ClickAction.PRIMARY && !local6_3_m803213251a814ca3.isEmpty()) {
         if (local7_4_m803213251a814ca3.tryTransfer(arg1_m803213251a814ca3, arg3_m803213251a814ca3) > 0) {
            playInsertSound(arg3_m803213251a814ca3);
         } else {
            playInsertFailSound(arg3_m803213251a814ca3);
         }

         arg0_m803213251a814ca3.set(DataComponents.BUNDLE_CONTENTS, local7_4_m803213251a814ca3.toImmutable());
         this.broadcastChangesOnContainerMenu(arg3_m803213251a814ca3);
         return true;
      } else if (arg2_m803213251a814ca3 == ClickAction.SECONDARY && local6_3_m803213251a814ca3.isEmpty()) {
         ItemStack local8_8_m803213251a814ca3 = local7_4_m803213251a814ca3.removeOne();
         if (local8_8_m803213251a814ca3 != null) {
            ItemStack local9_9_m803213251a814ca3 = arg1_m803213251a814ca3.safeInsert(local8_8_m803213251a814ca3);
            if (local9_9_m803213251a814ca3.getCount() > 0) {
               local7_4_m803213251a814ca3.tryInsert(local9_9_m803213251a814ca3);
            } else {
               playRemoveOneSound(arg3_m803213251a814ca3);
            }
         }

         arg0_m803213251a814ca3.set(DataComponents.BUNDLE_CONTENTS, local7_4_m803213251a814ca3.toImmutable());
         this.broadcastChangesOnContainerMenu(arg3_m803213251a814ca3);
         return true;
      } else {
         return false;
      }
   }

   public static int getSelectedItem(ItemStack arg0_me4ef6252db4c83ce) {
      BundleContents local1_1_me4ef6252db4c83ce = arg0_me4ef6252db4c83ce.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
      return local1_1_me4ef6252db4c83ce.getSelectedItem();
   }

   private void dropContent(Level arg0_m88d030bf65f36a03, Player arg1_m88d030bf65f36a03, ItemStack arg2_m88d030bf65f36a03) {
      if (this.dropContent(arg2_m88d030bf65f36a03, arg1_m88d030bf65f36a03)) {
         playDropContentsSound(arg0_m88d030bf65f36a03, arg1_m88d030bf65f36a03);
         arg1_m88d030bf65f36a03.awardStat(Stats.ITEM_USED.get(this));
      }
   }

   public static Item getByColor(DyeColor arg0_mf53a55d805cd3e54) {
      return switch (arg0_mf53a55d805cd3e54) {
         case WHITE -> Items.WHITE_BUNDLE;
         case ORANGE -> Items.ORANGE_BUNDLE;
         case MAGENTA -> Items.MAGENTA_BUNDLE;
         case LIGHT_BLUE -> Items.LIGHT_BLUE_BUNDLE;
         case YELLOW -> Items.YELLOW_BUNDLE;
         case LIME -> Items.LIME_BUNDLE;
         case PINK -> Items.PINK_BUNDLE;
         case GRAY -> Items.GRAY_BUNDLE;
         case LIGHT_GRAY -> Items.LIGHT_GRAY_BUNDLE;
         case CYAN -> Items.CYAN_BUNDLE;
         case BLUE -> Items.BLUE_BUNDLE;
         case BROWN -> Items.BROWN_BUNDLE;
         case GREEN -> Items.GREEN_BUNDLE;
         case RED -> Items.RED_BUNDLE;
         case BLACK -> Items.BLACK_BUNDLE;
         case PURPLE -> Items.PURPLE_BUNDLE;
      };
   }

   @Override
   public int getUseDuration(ItemStack arg0_m7e1a704fdd298468, LivingEntity arg1_m7e1a704fdd298468) {
      return 200;
   }

   @Override
   public Optional<TooltipComponent> getTooltipImage(ItemStack arg0_mec64d462865bd718) {
      return !arg0_mec64d462865bd718.has(DataComponents.HIDE_TOOLTIP) && !arg0_mec64d462865bd718.has(DataComponents.HIDE_ADDITIONAL_TOOLTIP)
         ? Optional.ofNullable(arg0_mec64d462865bd718.get(DataComponents.BUNDLE_CONTENTS)).map(BundleTooltip::new)
         : Optional.empty();
   }

   public static List<BundleItem> getAllBundleItemColors() {
      return Stream.of(
            Items.BUNDLE,
            Items.WHITE_BUNDLE,
            Items.ORANGE_BUNDLE,
            Items.MAGENTA_BUNDLE,
            Items.LIGHT_BLUE_BUNDLE,
            Items.YELLOW_BUNDLE,
            Items.LIME_BUNDLE,
            Items.PINK_BUNDLE,
            Items.GRAY_BUNDLE,
            Items.LIGHT_GRAY_BUNDLE,
            Items.CYAN_BUNDLE,
            Items.BLACK_BUNDLE,
            Items.BROWN_BUNDLE,
            Items.GREEN_BUNDLE,
            Items.RED_BUNDLE,
            Items.BLUE_BUNDLE,
            Items.PURPLE_BUNDLE
         )
         .map(arg0_m70fa9c7e1756c55b -> (BundleItem)arg0_m70fa9c7e1756c55b)
         .toList();
   }

   @Override
   public void onDestroyed(ItemEntity arg0_mfd8d241c26341da0) {
      BundleContents local2_1_mfd8d241c26341da0 = arg0_mfd8d241c26341da0.getItem().get(DataComponents.BUNDLE_CONTENTS);
      if (local2_1_mfd8d241c26341da0 != null) {
         arg0_mfd8d241c26341da0.getItem().set(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
         ItemUtils.onContainerDestroyed(arg0_mfd8d241c26341da0, local2_1_mfd8d241c26341da0.itemsCopy());
      }
   }

   private void broadcastChangesOnContainerMenu(Player arg0_mb4bc28135f5ac041) {
      AbstractContainerMenu local2_1_mb4bc28135f5ac041 = arg0_mb4bc28135f5ac041.containerMenu;
      if (local2_1_mb4bc28135f5ac041 != null) {
         local2_1_mb4bc28135f5ac041.slotsChanged(arg0_mb4bc28135f5ac041.getInventory());
      }
   }

   private static void playInsertSound(Entity arg0_m1665c5cbc0b984be) {
      arg0_m1665c5cbc0b984be.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + arg0_m1665c5cbc0b984be.level().getRandom().nextFloat() * 0.4F);
   }

   @Override
   public boolean overrideOtherStackedOnMe(
      ItemStack arg0_m13d8a8443560718c,
      ItemStack arg1_m13d8a8443560718c,
      Slot arg2_m13d8a8443560718c,
      ClickAction arg3_m13d8a8443560718c,
      Player arg4_m13d8a8443560718c,
      SlotAccess arg5_m13d8a8443560718c
   ) {
      if (arg3_m13d8a8443560718c == ClickAction.PRIMARY && arg1_m13d8a8443560718c.isEmpty()) {
         toggleSelectedItem(arg0_m13d8a8443560718c, -1);
         return false;
      }

      BundleContents local7_2_m13d8a8443560718c = arg0_m13d8a8443560718c.get(DataComponents.BUNDLE_CONTENTS);
      if (local7_2_m13d8a8443560718c == null) {
         return false;
      }

      BundleContents.Mutable local8_4_m13d8a8443560718c = new BundleContents.Mutable(local7_2_m13d8a8443560718c);
      if (arg3_m13d8a8443560718c == ClickAction.PRIMARY && !arg1_m13d8a8443560718c.isEmpty()) {
         if (arg2_m13d8a8443560718c.allowModification(arg4_m13d8a8443560718c) && local8_4_m13d8a8443560718c.tryInsert(arg1_m13d8a8443560718c) > 0) {
            playInsertSound(arg4_m13d8a8443560718c);
         } else {
            playInsertFailSound(arg4_m13d8a8443560718c);
         }

         arg0_m13d8a8443560718c.set(DataComponents.BUNDLE_CONTENTS, local8_4_m13d8a8443560718c.toImmutable());
         this.broadcastChangesOnContainerMenu(arg4_m13d8a8443560718c);
         return true;
      } else if (arg3_m13d8a8443560718c == ClickAction.SECONDARY && arg1_m13d8a8443560718c.isEmpty()) {
         if (arg2_m13d8a8443560718c.allowModification(arg4_m13d8a8443560718c)) {
            ItemStack local9_8_m13d8a8443560718c = local8_4_m13d8a8443560718c.removeOne();
            if (local9_8_m13d8a8443560718c != null) {
               playRemoveOneSound(arg4_m13d8a8443560718c);
               arg5_m13d8a8443560718c.set(local9_8_m13d8a8443560718c);
            }
         }

         arg0_m13d8a8443560718c.set(DataComponents.BUNDLE_CONTENTS, local8_4_m13d8a8443560718c.toImmutable());
         this.broadcastChangesOnContainerMenu(arg4_m13d8a8443560718c);
         return true;
      } else {
         toggleSelectedItem(arg0_m13d8a8443560718c, -1);
         return false;
      }
   }

   private static void playDropContentsSound(Level arg0_m3a88aec8b995bf92, Entity arg1_m3a88aec8b995bf92) {
      arg0_m3a88aec8b995bf92.playSound(
         (Player)null,
         arg1_m3a88aec8b995bf92.blockPosition(),
         SoundEvents.BUNDLE_DROP_CONTENTS,
         SoundSource.PLAYERS,
         0.8F,
         0.8F + arg1_m3a88aec8b995bf92.level().getRandom().nextFloat() * 0.4F
      );
   }

   @Override
   public void onUseTick(Level arg0_m0fb3927455d5913b, LivingEntity arg1_m0fb3927455d5913b, ItemStack arg2_m0fb3927455d5913b, int arg3_m0fb3927455d5913b) {
      if (arg1_m0fb3927455d5913b instanceof Player local5_1_m0fb3927455d5913b) {
         int local6_2_m0fb3927455d5913b = this.getUseDuration(arg2_m0fb3927455d5913b, arg1_m0fb3927455d5913b);
         boolean local7_5_m0fb3927455d5913b = arg3_m0fb3927455d5913b == local6_2_m0fb3927455d5913b;
         if (local7_5_m0fb3927455d5913b || arg3_m0fb3927455d5913b < local6_2_m0fb3927455d5913b - 10 && arg3_m0fb3927455d5913b % 2 == 0) {
            this.dropContent(arg0_m0fb3927455d5913b, local5_1_m0fb3927455d5913b, arg2_m0fb3927455d5913b);
         }
      }
   }

   private static Optional<ItemStack> removeOneItemFromBundle(
      ItemStack arg0_m748d6bfb35f4ea7d, Player arg1_m748d6bfb35f4ea7d, BundleContents arg2_m748d6bfb35f4ea7d
   ) {
      BundleContents.Mutable local3_1_m748d6bfb35f4ea7d = new BundleContents.Mutable(arg2_m748d6bfb35f4ea7d);
      ItemStack local4_2_m748d6bfb35f4ea7d = local3_1_m748d6bfb35f4ea7d.removeOne();
      if (local4_2_m748d6bfb35f4ea7d != null) {
         playRemoveOneSound(arg1_m748d6bfb35f4ea7d);
         arg0_m748d6bfb35f4ea7d.set(DataComponents.BUNDLE_CONTENTS, local3_1_m748d6bfb35f4ea7d.toImmutable());
         return Optional.of(local4_2_m748d6bfb35f4ea7d);
      } else {
         return Optional.empty();
      }
   }

   public static boolean hasSelectedItem(ItemStack arg0_m88fbe35d43131ecf) {
      BundleContents local1_1_m88fbe35d43131ecf = arg0_m88fbe35d43131ecf.get(DataComponents.BUNDLE_CONTENTS);
      return local1_1_m88fbe35d43131ecf != null && local1_1_m88fbe35d43131ecf.getSelectedItem() != -1;
   }

   @Override
   public InteractionResult use(Level arg0_m7cac7f4fecf3a80b, Player arg1_m7cac7f4fecf3a80b, InteractionHand arg2_m7cac7f4fecf3a80b) {
      arg1_m7cac7f4fecf3a80b.startUsingItem(arg2_m7cac7f4fecf3a80b);
      return InteractionResult.SUCCESS;
   }

   public static void toggleSelectedItem(ItemStack arg0_ma01ccd0814e6cd51, int arg1_ma01ccd0814e6cd51) {
      BundleContents local2_1_ma01ccd0814e6cd51 = arg0_ma01ccd0814e6cd51.get(DataComponents.BUNDLE_CONTENTS);
      if (local2_1_ma01ccd0814e6cd51 != null) {
         BundleContents.Mutable local3_2_ma01ccd0814e6cd51 = new BundleContents.Mutable(local2_1_ma01ccd0814e6cd51);
         local3_2_ma01ccd0814e6cd51.toggleSelectedItem(arg1_ma01ccd0814e6cd51);
         arg0_ma01ccd0814e6cd51.set(DataComponents.BUNDLE_CONTENTS, local3_2_ma01ccd0814e6cd51.toImmutable());
      }
   }

   public static float getFullnessDisplay(ItemStack arg0_m09fc694404f5650b) {
      BundleContents local1_1_m09fc694404f5650b = arg0_m09fc694404f5650b.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
      return local1_1_m09fc694404f5650b.weight().floatValue();
   }

   public static ItemStack getSelectedItemStack(ItemStack arg0_m6a2dedf6f8e4fd32) {
      BundleContents local1_1_m6a2dedf6f8e4fd32 = arg0_m6a2dedf6f8e4fd32.get(DataComponents.BUNDLE_CONTENTS);
      return local1_1_m6a2dedf6f8e4fd32 != null && local1_1_m6a2dedf6f8e4fd32.getSelectedItem() != -1
         ? local1_1_m6a2dedf6f8e4fd32.getItemUnsafe(local1_1_m6a2dedf6f8e4fd32.getSelectedItem())
         : ItemStack.EMPTY;
   }

   @Override
   public ItemUseAnimation getUseAnimation(ItemStack arg0_m836f3dd51551629a) {
      return ItemUseAnimation.BUNDLE;
   }

   @Override
   public boolean isBarVisible(ItemStack arg0_me5e41c10100820ed) {
      BundleContents local2_1_me5e41c10100820ed = arg0_me5e41c10100820ed.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
      return local2_1_me5e41c10100820ed.weight().compareTo(Fraction.ZERO) > 0;
   }

   @Override
   public int getBarColor(ItemStack arg0_m55beeab91d3369f1) {
      BundleContents local2_1_m55beeab91d3369f1 = arg0_m55beeab91d3369f1.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
      return local2_1_m55beeab91d3369f1.weight().compareTo(Fraction.ONE) >= 0 ? FULL_BAR_COLOR : BAR_COLOR;
   }

   private static void playInsertFailSound(Entity arg0_m512d5939d2c8c868) {
      arg0_m512d5939d2c8c868.playSound(SoundEvents.BUNDLE_INSERT_FAIL, 1.0F, 1.0F);
   }

   @Override
   public int getBarWidth(ItemStack arg0_m73ca1ad9c01fb3fc) {
      BundleContents local2_1_m73ca1ad9c01fb3fc = arg0_m73ca1ad9c01fb3fc.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
      return Math.min(1 + Mth.mulAndTruncate(local2_1_m73ca1ad9c01fb3fc.weight(), 12), 13);
   }
}

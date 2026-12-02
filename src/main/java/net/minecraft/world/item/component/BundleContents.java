package net.minecraft.world.item.component;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import org.apache.commons.lang3.math.Fraction;

public final class BundleContents implements TooltipComponent {
   public static final BundleContents EMPTY = new BundleContents(List.of());
   public static final Codec<BundleContents> CODEC = ItemStack.CODEC
      .listOf()
      .flatXmap(BundleContents::checkAndCreate, arg0_m4163f39f750d3748 -> DataResult.success(arg0_m4163f39f750d3748.items));
   public static final StreamCodec<RegistryFriendlyByteBuf, BundleContents> STREAM_CODEC = ItemStack.STREAM_CODEC
      .apply(ByteBufCodecs.list())
      .map(BundleContents::new, arg0_m425429b7320736e3 -> arg0_m425429b7320736e3.items);
   private static final Fraction BUNDLE_IN_BUNDLE_WEIGHT = Fraction.getFraction(1, 16);
   private static final int NO_STACK_INDEX = -1;
   public static final int NO_SELECTED_ITEM_INDEX = -1;
   final List<ItemStack> items;
   final Fraction weight;
   final int selectedItem;

   static Fraction getWeight(ItemStack arg0_m98b45e64bba96eae) {
      BundleContents local1_1_m98b45e64bba96eae = arg0_m98b45e64bba96eae.get(DataComponents.BUNDLE_CONTENTS);
      if (local1_1_m98b45e64bba96eae != null) {
         return BUNDLE_IN_BUNDLE_WEIGHT.add(local1_1_m98b45e64bba96eae.weight());
      }

      List<BeehiveBlockEntity.Occupant> local2_3_m98b45e64bba96eae = arg0_m98b45e64bba96eae.getOrDefault(DataComponents.BEES, List.of());
      return !local2_3_m98b45e64bba96eae.isEmpty() ? Fraction.ONE : Fraction.getFraction(1, arg0_m98b45e64bba96eae.getMaxStackSize());
   }

   public ItemStack getItemUnsafe(int arg0_m77b897ac49cf8ecf) {
      return this.items.get(arg0_m77b897ac49cf8ecf);
   }

   public int getNumberOfItemsToShow() {
      int local1_1_mf77dc4eda3d25055 = this.size();
      int local2_4_mf77dc4eda3d25055 = local1_1_mf77dc4eda3d25055 > 12 ? 11 : 12;
      int local3_5_mf77dc4eda3d25055 = local1_1_mf77dc4eda3d25055 % 4;
      int local4_8_mf77dc4eda3d25055 = local3_5_mf77dc4eda3d25055 == 0 ? 0 : 4 - local3_5_mf77dc4eda3d25055;
      return Math.min(local1_1_mf77dc4eda3d25055, local2_4_mf77dc4eda3d25055 - local4_8_mf77dc4eda3d25055);
   }

   public boolean isEmpty() {
      return this.items.isEmpty();
   }

   public Stream<ItemStack> itemCopyStream() {
      return this.items.stream().map(ItemStack::copy);
   }

   @Override
   public int hashCode() {
      return ItemStack.hashStackList(this.items);
   }

   public Fraction weight() {
      return this.weight;
   }

   public BundleContents(List<ItemStack> arg0_mdd934ffda00ec732) {
      this(arg0_mdd934ffda00ec732, computeContentWeight(arg0_mdd934ffda00ec732), -1);
   }

   @Override
   public boolean equals(Object arg0_m5ef8fd7af570f067) {
      if (this == arg0_m5ef8fd7af570f067) {
         return true;
      } else {
         return arg0_m5ef8fd7af570f067 instanceof BundleContents local2_2_m5ef8fd7af570f067
            ? this.weight.equals(local2_2_m5ef8fd7af570f067.weight) && ItemStack.listMatches(this.items, local2_2_m5ef8fd7af570f067.items)
            : false;
      }
   }

   private static Fraction computeContentWeight(List<ItemStack> arg0_m48b0f39399faa50f) {
      Fraction local1_1_m48b0f39399faa50f = Fraction.ZERO;

      for (ItemStack local3_3_m48b0f39399faa50f : arg0_m48b0f39399faa50f) {
         local1_1_m48b0f39399faa50f = local1_1_m48b0f39399faa50f.add(
            getWeight(local3_3_m48b0f39399faa50f).multiplyBy(Fraction.getFraction(local3_3_m48b0f39399faa50f.getCount(), 1))
         );
      }

      return local1_1_m48b0f39399faa50f;
   }

   public Iterable<ItemStack> items() {
      return this.items;
   }

   @Override
   public String toString() {
      return "BundleContents" + this.items;
   }

   public int size() {
      return this.items.size();
   }

   BundleContents(List<ItemStack> arg0_m18235c064c04efac, Fraction arg1_m18235c064c04efac, int arg2_m18235c064c04efac) {
      this.items = arg0_m18235c064c04efac;
      this.weight = arg1_m18235c064c04efac;
      this.selectedItem = arg2_m18235c064c04efac;
   }

   public static boolean canItemBeInBundle(ItemStack arg0_m117e123150a89195) {
      return !arg0_m117e123150a89195.isEmpty() && arg0_m117e123150a89195.getItem().canFitInsideContainerItems();
   }

   public Iterable<ItemStack> itemsCopy() {
      return Lists.transform(this.items, ItemStack::copy);
   }

   public int getSelectedItem() {
      return this.selectedItem;
   }

   public boolean hasSelectedItem() {
      return this.selectedItem != -1;
   }

   private static DataResult<BundleContents> checkAndCreate(List<ItemStack> arg0_mbbcaf7bcbc359eb1) {
      try {
         Fraction local1_1_mbbcaf7bcbc359eb1 = computeContentWeight(arg0_mbbcaf7bcbc359eb1);
         return DataResult.success(new BundleContents(arg0_mbbcaf7bcbc359eb1, local1_1_mbbcaf7bcbc359eb1, -1));
      } catch (ArithmeticException local1_4_mbbcaf7bcbc359eb1) {
         return DataResult.error(() -> "Excessive total bundle weight");
      }
   }

   public static class Mutable {
      private final List<ItemStack> items;
      private Fraction weight;
      private int selectedItem;

      public BundleContents toImmutable() {
         return new BundleContents(List.copyOf(this.items), this.weight, this.selectedItem);
      }

      public Mutable(BundleContents arg0_maa1eefafc24c60f3) {
         this.items = new ArrayList<>(arg0_maa1eefafc24c60f3.items);
         this.weight = arg0_maa1eefafc24c60f3.weight;
         this.selectedItem = arg0_maa1eefafc24c60f3.selectedItem;
      }

      private int findStackIndex(ItemStack arg0_mc15ddfb5553b14ae) {
         if (!arg0_mc15ddfb5553b14ae.isStackable()) {
            return -1;
         }

         for (int local2_2_mc15ddfb5553b14ae = 0; local2_2_mc15ddfb5553b14ae < this.items.size(); local2_2_mc15ddfb5553b14ae++) {
            if (ItemStack.isSameItemSameComponents(this.items.get(local2_2_mc15ddfb5553b14ae), arg0_mc15ddfb5553b14ae)) {
               return local2_2_mc15ddfb5553b14ae;
            }
         }

         return -1;
      }

      public int tryTransfer(Slot arg0_m64a61c1c4b40a87e, Player arg1_m64a61c1c4b40a87e) {
         ItemStack local3_1_m64a61c1c4b40a87e = arg0_m64a61c1c4b40a87e.getItem();
         int local4_2_m64a61c1c4b40a87e = this.getMaxAmountToAdd(local3_1_m64a61c1c4b40a87e);
         return BundleContents.canItemBeInBundle(local3_1_m64a61c1c4b40a87e)
            ? this.tryInsert(arg0_m64a61c1c4b40a87e.safeTake(local3_1_m64a61c1c4b40a87e.getCount(), local4_2_m64a61c1c4b40a87e, arg1_m64a61c1c4b40a87e))
            : 0;
      }

      public BundleContents.Mutable clearItems() {
         this.items.clear();
         this.weight = Fraction.ZERO;
         this.selectedItem = -1;
         return this;
      }

      @Nullable
      public ItemStack removeOne() {
         if (this.items.isEmpty()) {
            return null;
         }

         int local1_4_m3652cec5e5d0e69c = this.selectedItem != -1 && this.selectedItem < this.items.size() ? this.selectedItem : 0;
         ItemStack local2_5_m3652cec5e5d0e69c = this.items.remove(local1_4_m3652cec5e5d0e69c).copy();
         this.weight = this.weight
            .subtract(BundleContents.getWeight(local2_5_m3652cec5e5d0e69c).multiplyBy(Fraction.getFraction(local2_5_m3652cec5e5d0e69c.getCount(), 1)));
         this.toggleSelectedItem(-1);
         return local2_5_m3652cec5e5d0e69c;
      }

      public Fraction weight() {
         return this.weight;
      }

      public int tryInsert(ItemStack arg0_m60d3793048a139b2) {
         if (!BundleContents.canItemBeInBundle(arg0_m60d3793048a139b2)) {
            return 0;
         }

         int local2_2_m60d3793048a139b2 = Math.min(arg0_m60d3793048a139b2.getCount(), this.getMaxAmountToAdd(arg0_m60d3793048a139b2));
         if (local2_2_m60d3793048a139b2 == 0) {
            return 0;
         }

         this.weight = this.weight.add(BundleContents.getWeight(arg0_m60d3793048a139b2).multiplyBy(Fraction.getFraction(local2_2_m60d3793048a139b2, 1)));
         int local3_4_m60d3793048a139b2 = this.findStackIndex(arg0_m60d3793048a139b2);
         if (local3_4_m60d3793048a139b2 != -1) {
            ItemStack local4_5_m60d3793048a139b2 = this.items.remove(local3_4_m60d3793048a139b2);
            ItemStack local5_6_m60d3793048a139b2 = local4_5_m60d3793048a139b2.copyWithCount(local4_5_m60d3793048a139b2.getCount() + local2_2_m60d3793048a139b2);
            arg0_m60d3793048a139b2.shrink(local2_2_m60d3793048a139b2);
            this.items.add(0, local5_6_m60d3793048a139b2);
         } else {
            this.items.add(0, arg0_m60d3793048a139b2.split(local2_2_m60d3793048a139b2));
         }

         return local2_2_m60d3793048a139b2;
      }

      public void toggleSelectedItem(int arg0_m871e61a207bc4e68) {
         this.selectedItem = this.selectedItem != arg0_m871e61a207bc4e68 && arg0_m871e61a207bc4e68 < this.items.size() ? arg0_m871e61a207bc4e68 : -1;
      }

      private int getMaxAmountToAdd(ItemStack arg0_mf5018d26158f8a5a) {
         Fraction local2_1_mf5018d26158f8a5a = Fraction.ONE.subtract(this.weight);
         return Math.max(local2_1_mf5018d26158f8a5a.divideBy(BundleContents.getWeight(arg0_mf5018d26158f8a5a)).intValue(), 0);
      }
   }
}

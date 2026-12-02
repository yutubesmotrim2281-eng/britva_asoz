package net.minecraft.world.item.component;

import com.google.common.collect.Iterables;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.Stream;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public final class ItemContainerContents {
   private static final int NO_SLOT = -1;
   private static final int MAX_SIZE = 256;
   public static final ItemContainerContents EMPTY = new ItemContainerContents(NonNullList.create());
   public static final Codec<ItemContainerContents> CODEC = ItemContainerContents.Slot.CODEC
      .sizeLimitedListOf(256)
      .xmap(ItemContainerContents::fromSlots, ItemContainerContents::asSlots);
   public static final StreamCodec<RegistryFriendlyByteBuf, ItemContainerContents> STREAM_CODEC = ItemStack.OPTIONAL_STREAM_CODEC
      .apply(ByteBufCodecs.list(256))
      .map(ItemContainerContents::new, arg0_m415fffd3e342853e -> arg0_m415fffd3e342853e.items);
   private final NonNullList<ItemStack> items;
   private final int hashCode;

   public Stream<ItemStack> nonEmptyStream() {
      return this.items.stream().filter(arg0_mac5ab43a8be3c9e6 -> !arg0_mac5ab43a8be3c9e6.isEmpty()).map(ItemStack::copy);
   }

   private ItemContainerContents(List<ItemStack> arg0_mc73bbd96e29832a0) {
      this(arg0_mc73bbd96e29832a0.size());

      for (int local2_1_mc73bbd96e29832a0 = 0; local2_1_mc73bbd96e29832a0 < arg0_mc73bbd96e29832a0.size(); local2_1_mc73bbd96e29832a0++) {
         this.items.set(local2_1_mc73bbd96e29832a0, arg0_mc73bbd96e29832a0.get(local2_1_mc73bbd96e29832a0));
      }
   }

   public Iterable<ItemStack> nonEmptyItems() {
      return Iterables.filter(this.items, arg0_m2a1248d32d122161 -> !arg0_m2a1248d32d122161.isEmpty());
   }

   public Stream<ItemStack> stream() {
      return this.items.stream().map(ItemStack::copy);
   }

   @Override
   public boolean equals(Object arg0_m770e0893fc2bd814) {
      return this == arg0_m770e0893fc2bd814
         ? true
         : arg0_m770e0893fc2bd814 instanceof ItemContainerContents local2_2_m770e0893fc2bd814
            && ItemStack.listMatches(this.items, local2_2_m770e0893fc2bd814.items);
   }

   private static ItemContainerContents fromSlots(List<ItemContainerContents.Slot> arg0_m37088424d25874d7) {
      OptionalInt local1_1_m37088424d25874d7 = arg0_m37088424d25874d7.stream().mapToInt(ItemContainerContents.Slot::index).max();
      if (local1_1_m37088424d25874d7.isEmpty()) {
         return EMPTY;
      }

      ItemContainerContents local2_3_m37088424d25874d7 = new ItemContainerContents(local1_1_m37088424d25874d7.getAsInt() + 1);

      for (ItemContainerContents.Slot local4_5_m37088424d25874d7 : arg0_m37088424d25874d7) {
         local2_3_m37088424d25874d7.items.set(local4_5_m37088424d25874d7.index(), local4_5_m37088424d25874d7.item());
      }

      return local2_3_m37088424d25874d7;
   }

   private List<ItemContainerContents.Slot> asSlots() {
      List<ItemContainerContents.Slot> local1_1_m78dc2de20922a57f = new ArrayList<>();

      for (int local2_2_m78dc2de20922a57f = 0; local2_2_m78dc2de20922a57f < this.items.size(); local2_2_m78dc2de20922a57f++) {
         ItemStack local3_3_m78dc2de20922a57f = this.items.get(local2_2_m78dc2de20922a57f);
         if (!local3_3_m78dc2de20922a57f.isEmpty()) {
            local1_1_m78dc2de20922a57f.add(new ItemContainerContents.Slot(local2_2_m78dc2de20922a57f, local3_3_m78dc2de20922a57f));
         }
      }

      return local1_1_m78dc2de20922a57f;
   }

   public ItemStack copyOne() {
      return this.items.isEmpty() ? ItemStack.EMPTY : this.items.get(0).copy();
   }

   private ItemContainerContents(NonNullList<ItemStack> arg0_ma8a4d711b5adf3d6) {
      if (arg0_ma8a4d711b5adf3d6.size() > 256) {
         throw new IllegalArgumentException("Got " + arg0_ma8a4d711b5adf3d6.size() + " items, but maximum is 256");
      }

      this.items = arg0_ma8a4d711b5adf3d6;
      this.hashCode = ItemStack.hashStackList(arg0_ma8a4d711b5adf3d6);
   }

   public Iterable<ItemStack> nonEmptyItemsCopy() {
      return Iterables.transform(this.nonEmptyItems(), ItemStack::copy);
   }

   private static int findLastNonEmptySlot(List<ItemStack> arg0_m23518ff696987fa5) {
      for (int local1_1_m23518ff696987fa5 = arg0_m23518ff696987fa5.size() - 1; local1_1_m23518ff696987fa5 >= 0; local1_1_m23518ff696987fa5--) {
         if (!arg0_m23518ff696987fa5.get(local1_1_m23518ff696987fa5).isEmpty()) {
            return local1_1_m23518ff696987fa5;
         }
      }

      return -1;
   }

   @Override
   public int hashCode() {
      return this.hashCode;
   }

   public void copyInto(NonNullList<ItemStack> arg0_mfe8db9a3ae058d61) {
      for (int local2_1_mfe8db9a3ae058d61 = 0; local2_1_mfe8db9a3ae058d61 < arg0_mfe8db9a3ae058d61.size(); local2_1_mfe8db9a3ae058d61++) {
         ItemStack local3_4_mfe8db9a3ae058d61 = local2_1_mfe8db9a3ae058d61 < this.items.size() ? this.items.get(local2_1_mfe8db9a3ae058d61) : ItemStack.EMPTY;
         arg0_mfe8db9a3ae058d61.set(local2_1_mfe8db9a3ae058d61, local3_4_mfe8db9a3ae058d61.copy());
      }
   }

   public static ItemContainerContents fromItems(List<ItemStack> arg0_m96561e1e7e7547af) {
      int local1_1_m96561e1e7e7547af = findLastNonEmptySlot(arg0_m96561e1e7e7547af);
      if (local1_1_m96561e1e7e7547af == -1) {
         return EMPTY;
      }

      ItemContainerContents local2_3_m96561e1e7e7547af = new ItemContainerContents(local1_1_m96561e1e7e7547af + 1);

      for (int local3_4_m96561e1e7e7547af = 0; local3_4_m96561e1e7e7547af <= local1_1_m96561e1e7e7547af; local3_4_m96561e1e7e7547af++) {
         local2_3_m96561e1e7e7547af.items.set(local3_4_m96561e1e7e7547af, arg0_m96561e1e7e7547af.get(local3_4_m96561e1e7e7547af).copy());
      }

      return local2_3_m96561e1e7e7547af;
   }

   private ItemContainerContents(int arg0_m6d2f300e76847b6b) {
      this(NonNullList.withSize(arg0_m6d2f300e76847b6b, ItemStack.EMPTY));
   }

   record Slot(int index, ItemStack item) {
      public static final Codec<ItemContainerContents.Slot> CODEC = RecordCodecBuilder.create(
         arg0_m7b5202a9f5f1703c -> arg0_m7b5202a9f5f1703c.group(
               Codec.intRange(0, 255).fieldOf("slot").forGetter(ItemContainerContents.Slot::index),
               ItemStack.CODEC.fieldOf("item").forGetter(ItemContainerContents.Slot::item)
            )
            .apply(arg0_m7b5202a9f5f1703c, ItemContainerContents.Slot::new)
      );
   }
}

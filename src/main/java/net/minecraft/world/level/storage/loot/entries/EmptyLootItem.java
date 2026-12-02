package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class EmptyLootItem extends LootPoolSingletonContainer {
   public static final MapCodec<EmptyLootItem> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m27c469f654314bd1 -> singletonFields(arg0_m27c469f654314bd1).apply(arg0_m27c469f654314bd1, EmptyLootItem::new)
   );

   public static LootPoolSingletonContainer.Builder<?> emptyItem() {
      return simpleBuilder(EmptyLootItem::new);
   }

   @Override
   public void createItemStack(Consumer<ItemStack> arg0_md0de11ad947af16d, LootContext arg1_md0de11ad947af16d) {
   }

   private EmptyLootItem(
      int arg0_mb39e7ed5f9e93fd9, int arg1_mb39e7ed5f9e93fd9, List<LootItemCondition> arg2_mb39e7ed5f9e93fd9, List<LootItemFunction> arg3_mb39e7ed5f9e93fd9
   ) {
      super(arg0_mb39e7ed5f9e93fd9, arg1_mb39e7ed5f9e93fd9, arg2_mb39e7ed5f9e93fd9, arg3_mb39e7ed5f9e93fd9);
   }

   @Override
   public LootPoolEntryType getType() {
      return LootPoolEntries.EMPTY;
   }
}

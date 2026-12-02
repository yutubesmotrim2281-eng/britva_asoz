package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class LootItem extends LootPoolSingletonContainer {
   public static final MapCodec<LootItem> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m97925fba1d0085f1 -> arg0_m97925fba1d0085f1.group(Item.CODEC.fieldOf("name").forGetter(arg0_me2aa8b93c23457c3 -> arg0_me2aa8b93c23457c3.item))
         .and(singletonFields(arg0_m97925fba1d0085f1))
         .apply(arg0_m97925fba1d0085f1, LootItem::new)
   );
   private final Holder<Item> item;

   @Override
   public LootPoolEntryType getType() {
      return LootPoolEntries.ITEM;
   }

   @Override
   public void createItemStack(Consumer<ItemStack> arg0_m9c524c2e09eb1203, LootContext arg1_m9c524c2e09eb1203) {
      arg0_m9c524c2e09eb1203.accept(new ItemStack(this.item));
   }

   private LootItem(
      Holder<Item> arg0_m332fdad798135945,
      int arg1_m332fdad798135945,
      int arg2_m332fdad798135945,
      List<LootItemCondition> arg3_m332fdad798135945,
      List<LootItemFunction> arg4_m332fdad798135945
   ) {
      super(arg1_m332fdad798135945, arg2_m332fdad798135945, arg3_m332fdad798135945, arg4_m332fdad798135945);
      this.item = arg0_m332fdad798135945;
   }

   public static LootPoolSingletonContainer.Builder<?> lootTableItem(ItemLike arg0_mafa1157d74f31626) {
      return simpleBuilder(
         (arg1_m069af19f1af7e5b6, arg2_m069af19f1af7e5b6, arg3_m069af19f1af7e5b6, arg4_m069af19f1af7e5b6) -> new LootItem(
            arg0_mafa1157d74f31626.asItem().builtInRegistryHolder(),
            arg1_m069af19f1af7e5b6,
            arg2_m069af19f1af7e5b6,
            arg3_m069af19f1af7e5b6,
            arg4_m069af19f1af7e5b6
         )
      );
   }
}

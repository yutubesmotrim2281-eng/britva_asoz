package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulator;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulators;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SetContainerContents extends LootItemConditionalFunction {
   public static final MapCodec<SetContainerContents> CODEC = RecordCodecBuilder.mapCodec(
      arg0_meaa1b4ca3ad94c3b -> commonFields(arg0_meaa1b4ca3ad94c3b)
         .and(
            arg0_meaa1b4ca3ad94c3b.group(
               ContainerComponentManipulators.CODEC.fieldOf("component").forGetter(arg0_m7847a9fabd9c38aa -> arg0_m7847a9fabd9c38aa.component),
               LootPoolEntries.CODEC.listOf().fieldOf("entries").forGetter(arg0_m2c705d6d1a2241d5 -> arg0_m2c705d6d1a2241d5.entries)
            )
         )
         .apply(arg0_meaa1b4ca3ad94c3b, SetContainerContents::new)
   );
   private final ContainerComponentManipulator<?> component;
   private final List<LootPoolEntryContainer> entries;

   @Override
   public void validate(ValidationContext arg0_ma4ea7a2ba7f56559) {
      super.validate(arg0_ma4ea7a2ba7f56559);

      for (int local2_1_ma4ea7a2ba7f56559 = 0; local2_1_ma4ea7a2ba7f56559 < this.entries.size(); local2_1_ma4ea7a2ba7f56559++) {
         this.entries.get(local2_1_ma4ea7a2ba7f56559).validate(arg0_ma4ea7a2ba7f56559.forChild(".entry[" + local2_1_ma4ea7a2ba7f56559 + "]"));
      }
   }

   @Override
   public ItemStack run(ItemStack arg0_mef02e1dda939db9c, LootContext arg1_mef02e1dda939db9c) {
      if (arg0_mef02e1dda939db9c.isEmpty()) {
         return arg0_mef02e1dda939db9c;
      }

      Stream.Builder<ItemStack> local3_2_mef02e1dda939db9c = Stream.builder();
      this.entries
         .forEach(
            arg2_m39effb76eaed3d99 -> arg2_m39effb76eaed3d99.expand(
               arg1_mef02e1dda939db9c,
               arg2_me6d7d61ac78ed954 -> arg2_me6d7d61ac78ed954.createItemStack(
                  LootTable.createStackSplitter(arg1_mef02e1dda939db9c.getLevel(), local3_2_mef02e1dda939db9c::add), arg1_mef02e1dda939db9c
               )
            )
         );
      this.component.setContents(arg0_mef02e1dda939db9c, local3_2_mef02e1dda939db9c.build());
      return arg0_mef02e1dda939db9c;
   }

   public static SetContainerContents.Builder setContents(ContainerComponentManipulator<?> arg0_m7175c4b9ef3bf0dd) {
      return new SetContainerContents.Builder(arg0_m7175c4b9ef3bf0dd);
   }

   @Override
   public LootItemFunctionType<SetContainerContents> getType() {
      return LootItemFunctions.SET_CONTENTS;
   }

   SetContainerContents(
      List<LootItemCondition> arg0_maac91b74daae9865,
      ContainerComponentManipulator<?> arg1_maac91b74daae9865,
      List<LootPoolEntryContainer> arg2_maac91b74daae9865
   ) {
      super(arg0_maac91b74daae9865);
      this.component = arg1_maac91b74daae9865;
      this.entries = List.copyOf(arg2_maac91b74daae9865);
   }

   public static class Builder extends LootItemConditionalFunction.Builder<SetContainerContents.Builder> {
      private final ImmutableList.Builder<LootPoolEntryContainer> entries = ImmutableList.builder();
      private final ContainerComponentManipulator<?> component;

      public SetContainerContents.Builder withEntry(LootPoolEntryContainer.Builder<?> var1) {
         this.entries.add(var1.build());
         return this;
      }

      @Override
      public LootItemFunction build() {
         return new SetContainerContents(this.getConditions(), this.component, this.entries.build());
      }

      protected SetContainerContents.Builder getThis() {
         return this;
      }

      public Builder(ContainerComponentManipulator<?> var1) {
         this.component = var1;
      }
   }
}

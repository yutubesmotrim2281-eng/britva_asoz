package net.minecraft.world.level.storage.loot.entries;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class NestedLootTable extends LootPoolSingletonContainer {
   public static final MapCodec<NestedLootTable> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m084d616b83cf5daf -> arg0_m084d616b83cf5daf.group(
            Codec.either(ResourceKey.codec(Registries.LOOT_TABLE), LootTable.DIRECT_CODEC)
               .fieldOf("value")
               .forGetter(arg0_mda81ddf7e397362a -> arg0_mda81ddf7e397362a.contents)
         )
         .and(singletonFields(arg0_m084d616b83cf5daf))
         .apply(arg0_m084d616b83cf5daf, NestedLootTable::new)
   );
   private final Either<ResourceKey<LootTable>, LootTable> contents;

   @Override
   public void createItemStack(Consumer<ItemStack> arg0_m11d65ff07710bbed, LootContext arg1_m11d65ff07710bbed) {
      this.contents
         .map(
            arg1_m825af5a984257956 -> arg1_m11d65ff07710bbed.getResolver()
               .get((ResourceKey<LootTable>)arg1_m825af5a984257956)
               .map(Holder::value)
               .orElse(LootTable.EMPTY),
            arg0_m61ee76396456db32 -> (LootTable)arg0_m61ee76396456db32
         )
         .getRandomItemsRaw(arg1_m11d65ff07710bbed, arg0_m11d65ff07710bbed);
   }

   public static LootPoolSingletonContainer.Builder<?> lootTableReference(ResourceKey<LootTable> arg0_m36765f2cffcb3c3c) {
      return simpleBuilder(
         (arg1_me1971e54f0812daa, arg2_me1971e54f0812daa, arg3_me1971e54f0812daa, arg4_me1971e54f0812daa) -> new NestedLootTable(
            Either.left(arg0_m36765f2cffcb3c3c), arg1_me1971e54f0812daa, arg2_me1971e54f0812daa, arg3_me1971e54f0812daa, arg4_me1971e54f0812daa
         )
      );
   }

   @Override
   public void validate(ValidationContext arg0_m19a7d26230016314) {
      Optional<ResourceKey<LootTable>> local2_1_m19a7d26230016314 = this.contents.left();
      if (local2_1_m19a7d26230016314.isPresent()) {
         ResourceKey<LootTable> local3_2_m19a7d26230016314 = local2_1_m19a7d26230016314.get();
         if (!arg0_m19a7d26230016314.allowsReferences()) {
            arg0_m19a7d26230016314.reportProblem("Uses reference to " + local3_2_m19a7d26230016314.location() + ", but references are not allowed");
            return;
         }

         if (arg0_m19a7d26230016314.hasVisitedElement(local3_2_m19a7d26230016314)) {
            arg0_m19a7d26230016314.reportProblem("Table " + local3_2_m19a7d26230016314.location() + " is recursively called");
            return;
         }
      }

      super.validate(arg0_m19a7d26230016314);
      this.contents
         .ifLeft(
            arg1_m2413c261575561a4 -> arg0_m19a7d26230016314.resolver()
               .get((ResourceKey<LootTable>)arg1_m2413c261575561a4)
               .ifPresentOrElse(
                  arg2_mf801f554d72da8e5 -> arg2_mf801f554d72da8e5.value()
                     .validate(arg0_m19a7d26230016314.enterElement("->{" + arg1_m2413c261575561a4.location() + "}", (ResourceKey<?>)arg1_m2413c261575561a4)),
                  () -> arg0_m19a7d26230016314.reportProblem("Unknown loot table called " + arg1_m2413c261575561a4.location())
               )
         )
         .ifRight(arg1_m3c062c170ec36f4a -> arg1_m3c062c170ec36f4a.validate(arg0_m19a7d26230016314.forChild("->{inline}")));
   }

   public static LootPoolSingletonContainer.Builder<?> inlineLootTable(LootTable arg0_m42e251df7375c44a) {
      return simpleBuilder(
         (arg1_m0b57ac8c82fbb1d3, arg2_m0b57ac8c82fbb1d3, arg3_m0b57ac8c82fbb1d3, arg4_m0b57ac8c82fbb1d3) -> new NestedLootTable(
            Either.right(arg0_m42e251df7375c44a), arg1_m0b57ac8c82fbb1d3, arg2_m0b57ac8c82fbb1d3, arg3_m0b57ac8c82fbb1d3, arg4_m0b57ac8c82fbb1d3
         )
      );
   }

   private NestedLootTable(
      Either<ResourceKey<LootTable>, LootTable> arg0_m1f401a992b31082b,
      int arg1_m1f401a992b31082b,
      int arg2_m1f401a992b31082b,
      List<LootItemCondition> arg3_m1f401a992b31082b,
      List<LootItemFunction> arg4_m1f401a992b31082b
   ) {
      super(arg1_m1f401a992b31082b, arg2_m1f401a992b31082b, arg3_m1f401a992b31082b, arg4_m1f401a992b31082b);
      this.contents = arg0_m1f401a992b31082b;
   }

   @Override
   public LootPoolEntryType getType() {
      return LootPoolEntries.LOOT_TABLE;
   }
}

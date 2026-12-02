package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SeededContainerLoot;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SetContainerLootTable extends LootItemConditionalFunction {
   public static final MapCodec<SetContainerLootTable> CODEC = RecordCodecBuilder.mapCodec(
      arg0_me94c9705ca102774 -> commonFields(arg0_me94c9705ca102774)
         .and(
            arg0_me94c9705ca102774.group(
               ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("name").forGetter(arg0_m3cc9a8b3d011414f -> arg0_m3cc9a8b3d011414f.name),
               Codec.LONG.optionalFieldOf("seed", 0L).forGetter(arg0_m955b8cdf0e4713a0 -> arg0_m955b8cdf0e4713a0.seed),
               BuiltInRegistries.BLOCK_ENTITY_TYPE.holderByNameCodec().fieldOf("type").forGetter(arg0_m2f7868b4ec3e52de -> arg0_m2f7868b4ec3e52de.type)
            )
         )
         .apply(arg0_me94c9705ca102774, SetContainerLootTable::new)
   );
   private final ResourceKey<LootTable> name;
   private final long seed;
   private final Holder<BlockEntityType<?>> type;

   public static LootItemConditionalFunction.Builder<?> withLootTable(BlockEntityType<?> arg0_m2930dc9b6043fffb, ResourceKey<LootTable> arg1_m2930dc9b6043fffb) {
      return simpleBuilder(
         arg2_mfea33d48fc88bfe6 -> new SetContainerLootTable(arg2_mfea33d48fc88bfe6, arg1_m2930dc9b6043fffb, 0L, arg0_m2930dc9b6043fffb.builtInRegistryHolder())
      );
   }

   public static LootItemConditionalFunction.Builder<?> withLootTable(
      BlockEntityType<?> arg0_mad035811865ccb14, ResourceKey<LootTable> arg1_mad035811865ccb14, long arg2_mad035811865ccb14
   ) {
      return simpleBuilder(
         arg3_m4075914dcca22ab6 -> new SetContainerLootTable(
            arg3_m4075914dcca22ab6, arg1_mad035811865ccb14, arg2_mad035811865ccb14, arg0_mad035811865ccb14.builtInRegistryHolder()
         )
      );
   }

   @Override
   public LootItemFunctionType<SetContainerLootTable> getType() {
      return LootItemFunctions.SET_LOOT_TABLE;
   }

   private SetContainerLootTable(
      List<LootItemCondition> arg0_m0c4d5548b9d4c20a,
      ResourceKey<LootTable> arg1_m0c4d5548b9d4c20a,
      long arg2_m0c4d5548b9d4c20a,
      Holder<BlockEntityType<?>> arg3_m0c4d5548b9d4c20a
   ) {
      super(arg0_m0c4d5548b9d4c20a);
      this.name = arg1_m0c4d5548b9d4c20a;
      this.seed = arg2_m0c4d5548b9d4c20a;
      this.type = arg3_m0c4d5548b9d4c20a;
   }

   @Override
   public void validate(ValidationContext arg0_m007b28e887f22490) {
      super.validate(arg0_m007b28e887f22490);
      if (!arg0_m007b28e887f22490.allowsReferences()) {
         arg0_m007b28e887f22490.reportProblem("Uses reference to " + this.name.location() + ", but references are not allowed");
      } else if (arg0_m007b28e887f22490.resolver().get(this.name).isEmpty()) {
         arg0_m007b28e887f22490.reportProblem("Missing loot table used for container: " + this.name.location());
      }
   }

   @Override
   public ItemStack run(ItemStack arg0_m285a84ed9ed35a9a, LootContext arg1_m285a84ed9ed35a9a) {
      if (arg0_m285a84ed9ed35a9a.isEmpty()) {
         return arg0_m285a84ed9ed35a9a;
      }

      arg0_m285a84ed9ed35a9a.set(DataComponents.CONTAINER_LOOT, new SeededContainerLoot(this.name, this.seed));
      return arg0_m285a84ed9ed35a9a;
   }
}

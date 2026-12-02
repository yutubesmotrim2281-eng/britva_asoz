package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class DynamicLoot extends LootPoolSingletonContainer {
   public static final MapCodec<DynamicLoot> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m7326364881339830 -> arg0_m7326364881339830.group(
            ResourceLocation.CODEC.fieldOf("name").forGetter(arg0_mfd401e27b5be3be6 -> arg0_mfd401e27b5be3be6.name)
         )
         .and(singletonFields(arg0_m7326364881339830))
         .apply(arg0_m7326364881339830, DynamicLoot::new)
   );
   private final ResourceLocation name;

   public static LootPoolSingletonContainer.Builder<?> dynamicEntry(ResourceLocation arg0_m68c791e2d2445a7f) {
      return simpleBuilder(
         (arg1_m0e83d270a7180036, arg2_m0e83d270a7180036, arg3_m0e83d270a7180036, arg4_m0e83d270a7180036) -> new DynamicLoot(
            arg0_m68c791e2d2445a7f, arg1_m0e83d270a7180036, arg2_m0e83d270a7180036, arg3_m0e83d270a7180036, arg4_m0e83d270a7180036
         )
      );
   }

   private DynamicLoot(
      ResourceLocation arg0_m195d49c16487b5ed,
      int arg1_m195d49c16487b5ed,
      int arg2_m195d49c16487b5ed,
      List<LootItemCondition> arg3_m195d49c16487b5ed,
      List<LootItemFunction> arg4_m195d49c16487b5ed
   ) {
      super(arg1_m195d49c16487b5ed, arg2_m195d49c16487b5ed, arg3_m195d49c16487b5ed, arg4_m195d49c16487b5ed);
      this.name = arg0_m195d49c16487b5ed;
   }

   @Override
   public void createItemStack(Consumer<ItemStack> arg0_m8a596ea65bc99e37, LootContext arg1_m8a596ea65bc99e37) {
      arg1_m8a596ea65bc99e37.addDynamicDrops(this.name, arg0_m8a596ea65bc99e37);
   }

   @Override
   public LootPoolEntryType getType() {
      return LootPoolEntries.DYNAMIC;
   }
}

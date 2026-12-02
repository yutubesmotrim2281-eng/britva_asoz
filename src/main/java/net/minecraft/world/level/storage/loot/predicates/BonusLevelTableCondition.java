package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public record BonusLevelTableCondition(Holder<Enchantment> enchantment, List<Float> values) implements LootItemCondition {
   public static final MapCodec<BonusLevelTableCondition> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m39c98c136380540a -> arg0_m39c98c136380540a.group(
            Enchantment.CODEC.fieldOf("enchantment").forGetter(BonusLevelTableCondition::enchantment),
            ExtraCodecs.nonEmptyList(Codec.FLOAT.listOf()).fieldOf("chances").forGetter(BonusLevelTableCondition::values)
         )
         .apply(arg0_m39c98c136380540a, BonusLevelTableCondition::new)
   );

   @Override
   public LootItemConditionType getType() {
      return LootItemConditions.TABLE_BONUS;
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return Set.of(LootContextParams.TOOL);
   }

   public static LootItemCondition.Builder bonusLevelFlatChance(Holder<Enchantment> arg0_m13ac4d05f72f7b71, float... arg1_m13ac4d05f72f7b71) {
      List<Float> local2_1_m13ac4d05f72f7b71 = new ArrayList<>(arg1_m13ac4d05f72f7b71.length);

      for (float local6_3_m13ac4d05f72f7b71 : arg1_m13ac4d05f72f7b71) {
         local2_1_m13ac4d05f72f7b71.add(local6_3_m13ac4d05f72f7b71);
      }

      return () -> new BonusLevelTableCondition(arg0_m13ac4d05f72f7b71, local2_1_m13ac4d05f72f7b71);
   }

   public boolean test(LootContext arg0_m5a18c444a4a15587) {
      ItemStack local2_1_m5a18c444a4a15587 = arg0_m5a18c444a4a15587.getOptionalParameter(LootContextParams.TOOL);
      int local3_4_m5a18c444a4a15587 = local2_1_m5a18c444a4a15587 != null
         ? EnchantmentHelper.getItemEnchantmentLevel(this.enchantment, local2_1_m5a18c444a4a15587)
         : 0;
      float local4_5_m5a18c444a4a15587 = this.values.get(Math.min(local3_4_m5a18c444a4a15587, this.values.size() - 1));
      return arg0_m5a18c444a4a15587.getRandom().nextFloat() < local4_5_m5a18c444a4a15587;
   }
}

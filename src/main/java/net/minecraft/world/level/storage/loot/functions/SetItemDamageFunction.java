package net.minecraft.world.level.storage.loot.functions;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import org.slf4j.Logger;

public class SetItemDamageFunction extends LootItemConditionalFunction {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final MapCodec<SetItemDamageFunction> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mf3a9cbb5db253c18 -> commonFields(arg0_mf3a9cbb5db253c18)
         .and(
            arg0_mf3a9cbb5db253c18.group(
               NumberProviders.CODEC.fieldOf("damage").forGetter(arg0_mb2225b5394f0c7dd -> arg0_mb2225b5394f0c7dd.damage),
               Codec.BOOL.fieldOf("add").orElse(false).forGetter(arg0_m990a599e504a6890 -> arg0_m990a599e504a6890.add)
            )
         )
         .apply(arg0_mf3a9cbb5db253c18, SetItemDamageFunction::new)
   );
   private final NumberProvider damage;
   private final boolean add;

   @Override
   public LootItemFunctionType<SetItemDamageFunction> getType() {
      return LootItemFunctions.SET_DAMAGE;
   }

   public static LootItemConditionalFunction.Builder<?> setDamage(NumberProvider arg0_me40394b97445bf10) {
      return simpleBuilder(arg1_m4763b23c9d777950 -> new SetItemDamageFunction(arg1_m4763b23c9d777950, arg0_me40394b97445bf10, false));
   }

   @Override
   public ItemStack run(ItemStack arg0_me2643362acd79594, LootContext arg1_me2643362acd79594) {
      if (arg0_me2643362acd79594.isDamageableItem()) {
         int local3_1_me2643362acd79594 = arg0_me2643362acd79594.getMaxDamage();
         float local4_4_me2643362acd79594 = this.add ? 1.0F - (float)arg0_me2643362acd79594.getDamageValue() / local3_1_me2643362acd79594 : 0.0F;
         float local5_5_me2643362acd79594 = 1.0F - Mth.clamp(this.damage.getFloat(arg1_me2643362acd79594) + local4_4_me2643362acd79594, 0.0F, 1.0F);
         arg0_me2643362acd79594.setDamageValue(Mth.floor(local5_5_me2643362acd79594 * local3_1_me2643362acd79594));
      } else {
         LOGGER.warn("Couldn't set damage of loot item {}", arg0_me2643362acd79594);
      }

      return arg0_me2643362acd79594;
   }

   public static LootItemConditionalFunction.Builder<?> setDamage(NumberProvider arg0_md1bd1b1fde23fd01, boolean arg1_md1bd1b1fde23fd01) {
      return simpleBuilder(arg2_ma961ca43a6619ab1 -> new SetItemDamageFunction(arg2_ma961ca43a6619ab1, arg0_md1bd1b1fde23fd01, arg1_md1bd1b1fde23fd01));
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return this.damage.getReferencedContextParams();
   }

   private SetItemDamageFunction(List<LootItemCondition> arg0_m652aace8fc375f0c, NumberProvider arg1_m652aace8fc375f0c, boolean arg2_m652aace8fc375f0c) {
      super(arg0_m652aace8fc375f0c);
      this.damage = arg1_m652aace8fc375f0c;
      this.add = arg2_m652aace8fc375f0c;
   }
}

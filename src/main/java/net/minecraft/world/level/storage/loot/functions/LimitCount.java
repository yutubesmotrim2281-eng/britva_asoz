package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class LimitCount extends LootItemConditionalFunction {
   public static final MapCodec<LimitCount> CODEC = RecordCodecBuilder.mapCodec(
      arg0_ma4e534ea477041d4 -> commonFields(arg0_ma4e534ea477041d4)
         .and(IntRange.CODEC.fieldOf("limit").forGetter(arg0_mc55e93f7b9a8a155 -> arg0_mc55e93f7b9a8a155.limiter))
         .apply(arg0_ma4e534ea477041d4, LimitCount::new)
   );
   private final IntRange limiter;

   public static LootItemConditionalFunction.Builder<?> limitCount(IntRange arg0_m08a9c7bc34e296d4) {
      return simpleBuilder(arg1_mdc394057e483fa3f -> new LimitCount(arg1_mdc394057e483fa3f, arg0_m08a9c7bc34e296d4));
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return this.limiter.getReferencedContextParams();
   }

   @Override
   public ItemStack run(ItemStack arg0_mda6231a83a5af400, LootContext arg1_mda6231a83a5af400) {
      int local3_1_mda6231a83a5af400 = this.limiter.clamp(arg1_mda6231a83a5af400, arg0_mda6231a83a5af400.getCount());
      arg0_mda6231a83a5af400.setCount(local3_1_mda6231a83a5af400);
      return arg0_mda6231a83a5af400;
   }

   @Override
   public LootItemFunctionType<LimitCount> getType() {
      return LootItemFunctions.LIMIT_COUNT;
   }

   private LimitCount(List<LootItemCondition> arg0_m9a2f644716df1844, IntRange arg1_m9a2f644716df1844) {
      super(arg0_m9a2f644716df1844);
      this.limiter = arg1_m9a2f644716df1844;
   }
}

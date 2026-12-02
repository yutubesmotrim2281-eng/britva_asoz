package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Codec;
import com.mojang.serialization.OptionalDynamic;
import java.util.List;

public class EntityRedundantChanceTagsFix extends DataFix {
   private static final Codec<List<Float>> FLOAT_LIST_CODEC = Codec.FLOAT.listOf();

   private static boolean isZeroList(OptionalDynamic<?> arg0_m137bf6ac93d55d33, int arg1_m137bf6ac93d55d33) {
      return arg0_m137bf6ac93d55d33.flatMap(FLOAT_LIST_CODEC::parse)
         .map(
            arg1_m53eadc2af38e1162 -> arg1_m53eadc2af38e1162.size() == arg1_m137bf6ac93d55d33
               && arg1_m53eadc2af38e1162.stream().allMatch(arg0_m3a2af8cb564238b8 -> arg0_m3a2af8cb564238b8 == 0.0F)
         )
         .result()
         .orElse(false);
   }

   public EntityRedundantChanceTagsFix(Schema arg0_m023992a852b5ec4c, boolean arg1_m023992a852b5ec4c) {
      super(arg0_m023992a852b5ec4c, arg1_m023992a852b5ec4c);
   }

   @Override
   public TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "EntityRedundantChanceTagsFix",
         this.getInputSchema().getType(References.ENTITY),
         arg0_m242b6c8fc6510697 -> arg0_m242b6c8fc6510697.update(DSL.remainderFinder(), arg0_m1a0eb9e4c813920f -> {
            if (isZeroList(arg0_m1a0eb9e4c813920f.get("HandDropChances"), 2)) {
               arg0_m1a0eb9e4c813920f = arg0_m1a0eb9e4c813920f.remove("HandDropChances");
            }

            if (isZeroList(arg0_m1a0eb9e4c813920f.get("ArmorDropChances"), 4)) {
               arg0_m1a0eb9e4c813920f = arg0_m1a0eb9e4c813920f.remove("ArmorDropChances");
            }

            return arg0_m1a0eb9e4c813920f;
         })
      );
   }
}

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice.TaggedChoiceType;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import java.util.Map;
import net.minecraft.util.datafix.ComponentDataFixUtils;

public class BannerEntityCustomNameToOverrideComponentFix extends DataFix {
   public BannerEntityCustomNameToOverrideComponentFix(Schema arg0_m716d5d2576ee9dc5) {
      super(arg0_m716d5d2576ee9dc5, false);
   }

   private Typed<?> fix(Typed<?> arg0_ma390a7af6afb2916, OpticFinder<?> arg1_ma390a7af6afb2916) {
      Dynamic<?> local3_1_ma390a7af6afb2916 = arg0_ma390a7af6afb2916.getOptional(DSL.remainderFinder()).orElseThrow();
      OptionalDynamic<?> local4_2_ma390a7af6afb2916 = local3_1_ma390a7af6afb2916.get("CustomName");
      boolean local5_3_ma390a7af6afb2916 = local4_2_ma390a7af6afb2916.asString()
         .result()
         .flatMap(ComponentDataFixUtils::extractTranslationString)
         .filter(arg0_mba8af3bf91e00174 -> arg0_mba8af3bf91e00174.equals("block.minecraft.ominous_banner"))
         .isPresent();
      if (local5_3_ma390a7af6afb2916) {
         Typed<?> local6_4_ma390a7af6afb2916 = arg0_ma390a7af6afb2916.getOrCreateTyped(arg1_ma390a7af6afb2916)
            .update(
               DSL.remainderFinder(),
               arg1_me452947f223583e7 -> arg1_me452947f223583e7.set("minecraft:item_name", local4_2_ma390a7af6afb2916.result().get())
                  .set("minecraft:hide_additional_tooltip", arg1_me452947f223583e7.createMap(Map.of()))
            );
         return arg0_ma390a7af6afb2916.set(arg1_ma390a7af6afb2916, local6_4_ma390a7af6afb2916)
            .set(DSL.remainderFinder(), local3_1_ma390a7af6afb2916.remove("CustomName"));
      } else {
         return arg0_ma390a7af6afb2916;
      }
   }

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m265b40d7edd5580e = this.getInputSchema().getType(References.BLOCK_ENTITY);
      TaggedChoiceType<?> local2_2_m265b40d7edd5580e = this.getInputSchema().findChoiceType(References.BLOCK_ENTITY);
      OpticFinder<?> local3_3_m265b40d7edd5580e = local1_1_m265b40d7edd5580e.findField("components");
      return this.fixTypeEverywhereTyped("Banner entity custom_name to item_name component fix", local1_1_m265b40d7edd5580e, arg2_m678dc4f0a2dbc3f5 -> {
         Object local4_1_m678dc4f0a2dbc3f5 = arg2_m678dc4f0a2dbc3f5.get(local2_2_m265b40d7edd5580e.finder()).getFirst();
         return local4_1_m678dc4f0a2dbc3f5.equals("minecraft:banner") ? this.fix(arg2_m678dc4f0a2dbc3f5, local3_3_m265b40d7edd5580e) : arg2_m678dc4f0a2dbc3f5;
      });
   }
}

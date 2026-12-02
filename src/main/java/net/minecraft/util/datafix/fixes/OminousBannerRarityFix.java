package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice.TaggedChoiceType;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.datafix.ComponentDataFixUtils;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class OminousBannerRarityFix extends DataFix {
   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m04361f87d8b2c58b = this.getInputSchema().getType(References.BLOCK_ENTITY);
      Type<?> local2_2_m04361f87d8b2c58b = this.getInputSchema().getType(References.ITEM_STACK);
      TaggedChoiceType<?> local3_3_m04361f87d8b2c58b = this.getInputSchema().findChoiceType(References.BLOCK_ENTITY);
      OpticFinder<Pair<String, String>> local4_4_m04361f87d8b2c58b = DSL.fieldFinder(
         "id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString())
      );
      OpticFinder<?> local5_5_m04361f87d8b2c58b = local1_1_m04361f87d8b2c58b.findField("components");
      OpticFinder<?> local6_6_m04361f87d8b2c58b = local2_2_m04361f87d8b2c58b.findField("components");
      return TypeRewriteRule.seq(
         this.fixTypeEverywhereTyped(
            "Ominous Banner block entity common rarity to uncommon rarity fix", local1_1_m04361f87d8b2c58b, arg2_me18a00e9d9ddd934 -> {
               Object local4_1_me18a00e9d9ddd934 = arg2_me18a00e9d9ddd934.get(local3_3_m04361f87d8b2c58b.finder()).getFirst();
               return local4_1_me18a00e9d9ddd934.equals("minecraft:banner")
                  ? this.fix(arg2_me18a00e9d9ddd934, local5_5_m04361f87d8b2c58b)
                  : arg2_me18a00e9d9ddd934;
            }
         ),
         this.fixTypeEverywhereTyped(
            "Ominous Banner item stack common rarity to uncommon rarity fix",
            local2_2_m04361f87d8b2c58b,
            arg2_mf2286dbfa1c1f05e -> {
               String local4_1_mf2286dbfa1c1f05e = arg2_mf2286dbfa1c1f05e.getOptional(local4_4_m04361f87d8b2c58b).map(Pair::getSecond).orElse("");
               return local4_1_mf2286dbfa1c1f05e.equals("minecraft:white_banner")
                  ? this.fix(arg2_mf2286dbfa1c1f05e, local6_6_m04361f87d8b2c58b)
                  : arg2_mf2286dbfa1c1f05e;
            }
         )
      );
   }

   public OminousBannerRarityFix(Schema arg0_m555cfcb2546acbed) {
      super(arg0_m555cfcb2546acbed, false);
   }

   private Typed<?> fix(Typed<?> arg0_m35b8ce063d3b2961, OpticFinder<?> arg1_m35b8ce063d3b2961) {
      return arg0_m35b8ce063d3b2961.updateTyped(
         arg1_m35b8ce063d3b2961,
         arg0_ma23093fd26e37206 -> arg0_ma23093fd26e37206.update(
            DSL.remainderFinder(),
            arg0_me3d5e4d5a11ca25a -> {
               boolean local1_1_me3d5e4d5a11ca25a = arg0_me3d5e4d5a11ca25a.get("minecraft:item_name")
                  .asString()
                  .result()
                  .flatMap(ComponentDataFixUtils::extractTranslationString)
                  .filter(arg0_mf6a6366d8ff77860 -> arg0_mf6a6366d8ff77860.equals("block.minecraft.ominous_banner"))
                  .isPresent();
               return local1_1_me3d5e4d5a11ca25a
                  ? arg0_me3d5e4d5a11ca25a.set("minecraft:rarity", arg0_me3d5e4d5a11ca25a.createString("uncommon"))
                     .set(
                        "minecraft:item_name",
                        ComponentDataFixUtils.createTranslatableComponent(arg0_me3d5e4d5a11ca25a.getOps(), "block.minecraft.ominous_banner")
                     )
                  : arg0_me3d5e4d5a11ca25a;
            }
         )
      );
   }
}

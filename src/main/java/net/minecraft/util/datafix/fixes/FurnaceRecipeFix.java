package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.Optional;

public class FurnaceRecipeFix extends DataFix {
   private <R> Typed<?> updateFurnaceContents(
      Type<R> arg0_md5c2f8f4a8bef4f7,
      Type<Pair<Either<Pair<List<Pair<R, Integer>>, Dynamic<?>>, Unit>, Dynamic<?>>> arg1_md5c2f8f4a8bef4f7,
      Typed<?> arg2_md5c2f8f4a8bef4f7
   ) {
      Dynamic<?> local4_1_md5c2f8f4a8bef4f7 = arg2_md5c2f8f4a8bef4f7.getOrCreate(DSL.remainderFinder());
      int local5_2_md5c2f8f4a8bef4f7 = local4_1_md5c2f8f4a8bef4f7.get("RecipesUsedSize").asInt(0);
      local4_1_md5c2f8f4a8bef4f7 = local4_1_md5c2f8f4a8bef4f7.remove("RecipesUsedSize");
      List<Pair<R, Integer>> local6_3_md5c2f8f4a8bef4f7 = Lists.newArrayList();

      for (int local7_4_md5c2f8f4a8bef4f7 = 0; local7_4_md5c2f8f4a8bef4f7 < local5_2_md5c2f8f4a8bef4f7; local7_4_md5c2f8f4a8bef4f7++) {
         String local8_5_md5c2f8f4a8bef4f7 = "RecipeLocation" + local7_4_md5c2f8f4a8bef4f7;
         String local9_6_md5c2f8f4a8bef4f7 = "RecipeAmount" + local7_4_md5c2f8f4a8bef4f7;
         Optional<? extends Dynamic<?>> local10_7_md5c2f8f4a8bef4f7 = local4_1_md5c2f8f4a8bef4f7.get(local8_5_md5c2f8f4a8bef4f7).result();
         int local11_8_md5c2f8f4a8bef4f7 = local4_1_md5c2f8f4a8bef4f7.get(local9_6_md5c2f8f4a8bef4f7).asInt(0);
         if (local11_8_md5c2f8f4a8bef4f7 > 0) {
            local10_7_md5c2f8f4a8bef4f7.ifPresent(
               arg3_m655a442c9166b4a2 -> {
                  Optional<? extends Pair<R, ? extends Dynamic<?>>> local4_1_m655a442c9166b4a2 = arg0_md5c2f8f4a8bef4f7.read((Dynamic<?>)arg3_m655a442c9166b4a2)
                     .result();
                  local4_1_m655a442c9166b4a2.ifPresent(
                     arg2_mcba17567b0a28e65 -> local6_3_md5c2f8f4a8bef4f7.add(Pair.of(arg2_mcba17567b0a28e65.getFirst(), local11_8_md5c2f8f4a8bef4f7))
                  );
               }
            );
         }

         local4_1_md5c2f8f4a8bef4f7 = local4_1_md5c2f8f4a8bef4f7.remove(local8_5_md5c2f8f4a8bef4f7).remove(local9_6_md5c2f8f4a8bef4f7);
      }

      return arg2_md5c2f8f4a8bef4f7.set(
         DSL.remainderFinder(),
         arg1_md5c2f8f4a8bef4f7,
         Pair.of(Either.left(Pair.of(local6_3_md5c2f8f4a8bef4f7, local4_1_md5c2f8f4a8bef4f7.emptyMap())), local4_1_md5c2f8f4a8bef4f7)
      );
   }

   public FurnaceRecipeFix(Schema arg0_m0ef7673f195a5580, boolean arg1_m0ef7673f195a5580) {
      super(arg0_m0ef7673f195a5580, arg1_m0ef7673f195a5580);
   }

   private <R> TypeRewriteRule cap(Type<R> arg0_m6824202e9da824c2) {
      Type<Pair<Either<Pair<List<Pair<R, Integer>>, Dynamic<?>>, Unit>, Dynamic<?>>> local2_1_m6824202e9da824c2 = DSL.and(
         DSL.optional(DSL.field("RecipesUsed", DSL.and(DSL.compoundList(arg0_m6824202e9da824c2, DSL.intType()), DSL.remainderType()))), DSL.remainderType()
      );
      OpticFinder<?> local3_2_m6824202e9da824c2 = DSL.namedChoice(
         "minecraft:furnace", this.getInputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:furnace")
      );
      OpticFinder<?> local4_3_m6824202e9da824c2 = DSL.namedChoice(
         "minecraft:blast_furnace", this.getInputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:blast_furnace")
      );
      OpticFinder<?> local5_4_m6824202e9da824c2 = DSL.namedChoice(
         "minecraft:smoker", this.getInputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:smoker")
      );
      Type<?> local6_5_m6824202e9da824c2 = this.getOutputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:furnace");
      Type<?> local7_6_m6824202e9da824c2 = this.getOutputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:blast_furnace");
      Type<?> local8_7_m6824202e9da824c2 = this.getOutputSchema().getChoiceType(References.BLOCK_ENTITY, "minecraft:smoker");
      Type<?> local9_8_m6824202e9da824c2 = this.getInputSchema().getType(References.BLOCK_ENTITY);
      Type<?> local10_9_m6824202e9da824c2 = this.getOutputSchema().getType(References.BLOCK_ENTITY);
      return this.fixTypeEverywhereTyped(
         "FurnaceRecipesFix",
         local9_8_m6824202e9da824c2,
         local10_9_m6824202e9da824c2,
         arg8_m5fc425dd67a1b7f1 -> arg8_m5fc425dd67a1b7f1.updateTyped(
               local3_2_m6824202e9da824c2,
               local6_5_m6824202e9da824c2,
               arg2_m430052577ffe08ee -> this.updateFurnaceContents(arg0_m6824202e9da824c2, local2_1_m6824202e9da824c2, arg2_m430052577ffe08ee)
            )
            .updateTyped(
               local4_3_m6824202e9da824c2,
               local7_6_m6824202e9da824c2,
               arg2_m24c4c3fad3c93253 -> this.updateFurnaceContents(arg0_m6824202e9da824c2, local2_1_m6824202e9da824c2, arg2_m24c4c3fad3c93253)
            )
            .updateTyped(
               local5_4_m6824202e9da824c2,
               local8_7_m6824202e9da824c2,
               arg2_m67c3b55d3383c19a -> this.updateFurnaceContents(arg0_m6824202e9da824c2, local2_1_m6824202e9da824c2, arg2_m67c3b55d3383c19a)
            )
      );
   }

   @Override
   protected TypeRewriteRule makeRule() {
      return this.cap(this.getOutputSchema().getTypeRaw(References.RECIPE));
   }
}

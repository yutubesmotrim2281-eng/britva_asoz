package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Dynamic;
import java.util.Optional;

public class EmptyItemInHotbarFix extends DataFix {
   @Override
   public TypeRewriteRule makeRule() {
      OpticFinder<Pair<String, Pair<Either<Pair<String, String>, Unit>, Pair<Either<?, Unit>, Dynamic<?>>>>> local1_1_m6139f024114d7d96 = DSL.typeFinder(
         (Type<Pair<String, Pair<Either<Pair<String, String>, Unit>, Pair<Either<?, Unit>, Dynamic<?>>>>>)this.getInputSchema().getType(References.ITEM_STACK)
      );
      return this.fixTypeEverywhereTyped(
         "EmptyItemInHotbarFix",
         this.getInputSchema().getType(References.HOTBAR),
         arg1_m576fa9dc65312dd4 -> arg1_m576fa9dc65312dd4.update(
            local1_1_m6139f024114d7d96,
            arg0_m951389db314eeffa -> arg0_m951389db314eeffa.mapSecond(
               arg0_mabf4ec91f324d8c4 -> {
                  Optional<String> local1_1_mabf4ec91f324d8c4 = arg0_mabf4ec91f324d8c4.getFirst().left().map(Pair::getSecond);
                  Dynamic<?> local2_2_mabf4ec91f324d8c4 = arg0_mabf4ec91f324d8c4.getSecond().getSecond();
                  boolean local3_6_mabf4ec91f324d8c4 = local1_1_mabf4ec91f324d8c4.isEmpty() || local1_1_mabf4ec91f324d8c4.get().equals("minecraft:air");
                  boolean local4_9_mabf4ec91f324d8c4 = local2_2_mabf4ec91f324d8c4.get("Count").asInt(0) <= 0;
                  return !local3_6_mabf4ec91f324d8c4 && !local4_9_mabf4ec91f324d8c4
                     ? arg0_mabf4ec91f324d8c4
                     : Pair.of(Either.right(Unit.INSTANCE), Pair.of(Either.right(Unit.INSTANCE), local2_2_mabf4ec91f324d8c4.emptyMap()));
               }
            )
         )
      );
   }

   public EmptyItemInHotbarFix(Schema arg0_mcad555764cbf07b4) {
      super(arg0_mcad555764cbf07b4, false);
   }
}

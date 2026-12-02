package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.List;

public class SpawnerDataFix extends DataFix {
   public SpawnerDataFix(Schema arg0_m94ab0230ad336b59) {
      super(arg0_m94ab0230ad336b59, true);
   }

   private <T> Typed<T> wrapSpawnPotentialsToWeightedEntries(Type<T> arg0_m550df64f79c3b61a, Typed<?> arg1_m550df64f79c3b61a) {
      DynamicOps<?> local3_1_m550df64f79c3b61a = arg1_m550df64f79c3b61a.getOps();
      List<?> local4_2_m550df64f79c3b61a = (List<?>)arg1_m550df64f79c3b61a.getValue();
      List<?> local5_3_m550df64f79c3b61a = local4_2_m550df64f79c3b61a.stream().map(arg1_m2a658b38dbc8c70b -> {
         Pair<Object, Dynamic<?>> local2_1_m2a658b38dbc8c70b = (Pair<Object, Dynamic<?>>)arg1_m2a658b38dbc8c70b;
         int local3_2_m2a658b38dbc8c70b = local2_1_m2a658b38dbc8c70b.getSecond().get("Weight").asNumber().result().orElse(1).intValue();
         Dynamic<?> local4_3_m2a658b38dbc8c70b = new Dynamic<>(local3_1_m550df64f79c3b61a);
         local4_3_m2a658b38dbc8c70b = local4_3_m2a658b38dbc8c70b.set("weight", local4_3_m2a658b38dbc8c70b.createInt(local3_2_m2a658b38dbc8c70b));
         Dynamic<?> local5_4_m2a658b38dbc8c70b = local2_1_m2a658b38dbc8c70b.getSecond().remove("Weight").remove("Entity");
         return Pair.of(Pair.of(local2_1_m2a658b38dbc8c70b.getFirst(), local5_4_m2a658b38dbc8c70b), local4_3_m2a658b38dbc8c70b);
      }).toList();
      return new Typed<>(arg0_m550df64f79c3b61a, local3_1_m550df64f79c3b61a, (T)local5_3_m550df64f79c3b61a);
   }

   private <T> Typed<T> wrapEntityToSpawnData(Type<T> arg0_m62dfde377b79019d, Typed<?> arg1_m62dfde377b79019d) {
      DynamicOps<?> local3_1_m62dfde377b79019d = arg1_m62dfde377b79019d.getOps();
      return new Typed<>(
         arg0_m62dfde377b79019d,
         local3_1_m62dfde377b79019d,
         (T)Pair.<Object, Dynamic<?>>of(arg1_m62dfde377b79019d.getValue(), new Dynamic<>(local3_1_m62dfde377b79019d))
      );
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m6961d652d3fe8de5 = this.getInputSchema().getType(References.UNTAGGED_SPAWNER);
      Type<?> local2_2_m6961d652d3fe8de5 = this.getOutputSchema().getType(References.UNTAGGED_SPAWNER);
      OpticFinder<?> local3_3_m6961d652d3fe8de5 = local1_1_m6961d652d3fe8de5.findField("SpawnData");
      Type<?> local4_4_m6961d652d3fe8de5 = local2_2_m6961d652d3fe8de5.findField("SpawnData").type();
      OpticFinder<?> local5_5_m6961d652d3fe8de5 = local1_1_m6961d652d3fe8de5.findField("SpawnPotentials");
      Type<?> local6_6_m6961d652d3fe8de5 = local2_2_m6961d652d3fe8de5.findField("SpawnPotentials").type();
      return this.fixTypeEverywhereTyped(
         "Fix mob spawner data structure",
         local1_1_m6961d652d3fe8de5,
         local2_2_m6961d652d3fe8de5,
         arg4_m048c77c5dab55507 -> arg4_m048c77c5dab55507.updateTyped(
               local3_3_m6961d652d3fe8de5,
               local4_4_m6961d652d3fe8de5,
               arg1_m80c811c22556ed7d -> this.wrapEntityToSpawnData(local4_4_m6961d652d3fe8de5, arg1_m80c811c22556ed7d)
            )
            .updateTyped(
               local5_5_m6961d652d3fe8de5,
               local6_6_m6961d652d3fe8de5,
               arg1_m8e53542aa6dd343a -> this.wrapSpawnPotentialsToWeightedEntries(local6_6_m6961d652d3fe8de5, arg1_m8e53542aa6dd343a)
            )
      );
   }
}

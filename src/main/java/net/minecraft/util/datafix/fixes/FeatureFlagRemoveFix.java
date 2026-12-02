package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class FeatureFlagRemoveFix extends DataFix {
   private final String name;
   private final Set<String> flagsToRemove;

   private <T> Dynamic<T> fixTag(Dynamic<T> arg0_me68cd302a6b3cf4e) {
      List<Dynamic<T>> local2_1_me68cd302a6b3cf4e = arg0_me68cd302a6b3cf4e.get("removed_features").asStream().collect(Collectors.toCollection(ArrayList::new));
      Dynamic<T> local3_2_me68cd302a6b3cf4e = arg0_me68cd302a6b3cf4e.update(
         "enabled_features",
         arg2_m55c33c445fe794fb -> DataFixUtils.orElse(
            arg2_m55c33c445fe794fb.asStreamOpt().result().map(arg2_m6079a1596da1d35f -> arg2_m6079a1596da1d35f.filter(arg2_md1afbb74c128358d -> {
               Optional<String> local4_1_md1afbb74c128358d = arg2_md1afbb74c128358d.asString().result();
               if (local4_1_md1afbb74c128358d.isEmpty()) {
                  return true;
               }

               boolean local5_3_md1afbb74c128358d = this.flagsToRemove.contains(local4_1_md1afbb74c128358d.get());
               if (local5_3_md1afbb74c128358d) {
                  local2_1_me68cd302a6b3cf4e.add(arg0_me68cd302a6b3cf4e.createString(local4_1_md1afbb74c128358d.get()));
               }

               return !local5_3_md1afbb74c128358d;
            })).map(arg0_me68cd302a6b3cf4e::createList), arg2_m55c33c445fe794fb
         )
      );
      if (!local2_1_me68cd302a6b3cf4e.isEmpty()) {
         local3_2_me68cd302a6b3cf4e = local3_2_me68cd302a6b3cf4e.set("removed_features", arg0_me68cd302a6b3cf4e.createList(local2_1_me68cd302a6b3cf4e.stream()));
      }

      return local3_2_me68cd302a6b3cf4e;
   }

   @Override
   protected TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         this.name,
         this.getInputSchema().getType(References.LEVEL),
         arg0_m7a6f4352f8855b05 -> arg0_m7a6f4352f8855b05.update(DSL.remainderFinder(), this::fixTag)
      );
   }

   public FeatureFlagRemoveFix(Schema arg0_m82139c5eedf8e89b, String arg1_m82139c5eedf8e89b, Set<String> arg2_m82139c5eedf8e89b) {
      super(arg0_m82139c5eedf8e89b, false);
      this.name = arg1_m82139c5eedf8e89b;
      this.flagsToRemove = arg2_m82139c5eedf8e89b;
   }
}

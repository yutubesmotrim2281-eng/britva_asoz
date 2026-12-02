package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import java.util.stream.Stream;

public class MobSpawnerEntityIdentifiersFix extends DataFix {
   private Dynamic<?> fix(Dynamic<?> arg0_maf209d39d13b21e3) {
      if (!"MobSpawner".equals(arg0_maf209d39d13b21e3.get("id").asString(""))) {
         return arg0_maf209d39d13b21e3;
      }

      Optional<String> local2_2_maf209d39d13b21e3 = arg0_maf209d39d13b21e3.get("EntityId").asString().result();
      if (local2_2_maf209d39d13b21e3.isPresent()) {
         Dynamic<?> local3_3_maf209d39d13b21e3 = DataFixUtils.orElse(arg0_maf209d39d13b21e3.get("SpawnData").result(), arg0_maf209d39d13b21e3.emptyMap());
         local3_3_maf209d39d13b21e3 = local3_3_maf209d39d13b21e3.set(
            "id", local3_3_maf209d39d13b21e3.createString(local2_2_maf209d39d13b21e3.get().isEmpty() ? "Pig" : local2_2_maf209d39d13b21e3.get())
         );
         arg0_maf209d39d13b21e3 = arg0_maf209d39d13b21e3.set("SpawnData", local3_3_maf209d39d13b21e3);
         arg0_maf209d39d13b21e3 = arg0_maf209d39d13b21e3.remove("EntityId");
      }

      Optional<? extends Stream<? extends Dynamic<?>>> local3_7_maf209d39d13b21e3 = arg0_maf209d39d13b21e3.get("SpawnPotentials").asStreamOpt().result();
      if (local3_7_maf209d39d13b21e3.isPresent()) {
         arg0_maf209d39d13b21e3 = arg0_maf209d39d13b21e3.set(
            "SpawnPotentials",
            arg0_maf209d39d13b21e3.createList(
               local3_7_maf209d39d13b21e3.get()
                  .map(
                     arg0_m7bf501bbde06c9d4 -> {
                        Optional<String> local1_1_m7bf501bbde06c9d4 = arg0_m7bf501bbde06c9d4.get("Type").asString().result();
                        if (local1_1_m7bf501bbde06c9d4.isPresent()) {
                           Dynamic<?> local2_2_m7bf501bbde06c9d4 = DataFixUtils.orElse(
                                 arg0_m7bf501bbde06c9d4.get("Properties").result(), arg0_m7bf501bbde06c9d4.emptyMap()
                              )
                              .set("id", arg0_m7bf501bbde06c9d4.createString(local1_1_m7bf501bbde06c9d4.get()));
                           return arg0_m7bf501bbde06c9d4.set("Entity", local2_2_m7bf501bbde06c9d4).remove("Type").remove("Properties");
                        } else {
                           return arg0_m7bf501bbde06c9d4;
                        }
                     }
                  )
            )
         );
      }

      return arg0_maf209d39d13b21e3;
   }

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_mc9b52b9c1b2fa1fb = this.getOutputSchema().getType(References.UNTAGGED_SPAWNER);
      return this.fixTypeEverywhereTyped(
         "MobSpawnerEntityIdentifiersFix",
         this.getInputSchema().getType(References.UNTAGGED_SPAWNER),
         local1_1_mc9b52b9c1b2fa1fb,
         arg1_m7f95415cc5821019 -> {
            Dynamic<?> local3_1_m7f95415cc5821019 = arg1_m7f95415cc5821019.get(DSL.remainderFinder());
            local3_1_m7f95415cc5821019 = local3_1_m7f95415cc5821019.set("id", local3_1_m7f95415cc5821019.createString("MobSpawner"));
            DataResult<? extends Pair<? extends Typed<?>, ?>> local4_2_m7f95415cc5821019 = local1_1_mc9b52b9c1b2fa1fb.readTyped(
               this.fix(local3_1_m7f95415cc5821019)
            );
            return local4_2_m7f95415cc5821019.result().isEmpty() ? arg1_m7f95415cc5821019 : local4_2_m7f95415cc5821019.result().get().getFirst();
         }
      );
   }

   public MobSpawnerEntityIdentifiersFix(Schema arg0_m0fdf4d847cd978d8, boolean arg1_m0fdf4d847cd978d8) {
      super(arg0_m0fdf4d847cd978d8, arg1_m0fdf4d847cd978d8);
   }
}

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.CompoundList.CompoundListType;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class NewVillageFix extends DataFix {
   private <SF> TypeRewriteRule cap(CompoundListType<String, SF> arg0_mffad87834d49c052) {
      Type<?> local2_1_mffad87834d49c052 = this.getInputSchema().getType(References.CHUNK);
      Type<?> local3_2_mffad87834d49c052 = this.getInputSchema().getType(References.STRUCTURE_FEATURE);
      OpticFinder<?> local4_3_mffad87834d49c052 = local2_1_mffad87834d49c052.findField("Level");
      OpticFinder<?> local5_4_mffad87834d49c052 = local4_3_mffad87834d49c052.type().findField("Structures");
      OpticFinder<?> local6_5_mffad87834d49c052 = local5_4_mffad87834d49c052.type().findField("Starts");
      OpticFinder<List<Pair<String, SF>>> local7_6_mffad87834d49c052 = arg0_mffad87834d49c052.finder();
      return TypeRewriteRule.seq(
         this.fixTypeEverywhereTyped(
            "NewVillageFix",
            local2_1_mffad87834d49c052,
            arg4_m7cba4ea3e40a8bc4 -> arg4_m7cba4ea3e40a8bc4.updateTyped(
               local4_3_mffad87834d49c052,
               arg3_m51463439d1b3d633 -> arg3_m51463439d1b3d633.updateTyped(
                  local5_4_mffad87834d49c052,
                  arg2_mdf44e0c0228c2720 -> arg2_mdf44e0c0228c2720.updateTyped(
                        local6_5_mffad87834d49c052,
                        arg1_m78358edb7e0fda27 -> arg1_m78358edb7e0fda27.update(
                           local7_6_mffad87834d49c052,
                           arg0_md345bb10727411f9 -> arg0_md345bb10727411f9.stream()
                              .filter(arg0_m605c4c71e79b8154 -> !Objects.equals(arg0_m605c4c71e79b8154.getFirst(), "Village"))
                              .map(
                                 arg0_m5066fb0aef9f304c -> arg0_m5066fb0aef9f304c.mapFirst(
                                    arg0_m79630ed5921583ba -> arg0_m79630ed5921583ba.equals("New_Village") ? "Village" : arg0_m79630ed5921583ba
                                 )
                              )
                              .collect(Collectors.toList())
                        )
                     )
                     .update(
                        DSL.remainderFinder(),
                        arg0_m08d2b8cc779e0d01 -> arg0_m08d2b8cc779e0d01.update(
                           "References",
                           arg0_m5a40c2f67dfc0033 -> {
                              Optional<? extends Dynamic<?>> local1_1_m5a40c2f67dfc0033 = arg0_m5a40c2f67dfc0033.get("New_Village").result();
                              return DataFixUtils.orElse(
                                    local1_1_m5a40c2f67dfc0033.map(
                                       arg1_mbb8644529647c0cf -> arg0_m5a40c2f67dfc0033.remove("New_Village")
                                          .set("Village", (Dynamic<?>)arg1_mbb8644529647c0cf)
                                    ),
                                    arg0_m5a40c2f67dfc0033
                                 )
                                 .remove("Village");
                           }
                        )
                     )
               )
            )
         ),
         this.fixTypeEverywhereTyped(
            "NewVillageStartFix",
            local3_2_mffad87834d49c052,
            arg0_ma21c4c93cbc6b2cb -> arg0_ma21c4c93cbc6b2cb.update(
               DSL.remainderFinder(),
               arg0_m33d2da9add8b8255 -> arg0_m33d2da9add8b8255.update(
                  "id",
                  arg0_m6a0f8aabdc2ce39e -> Objects.equals(NamespacedSchema.ensureNamespaced(arg0_m6a0f8aabdc2ce39e.asString("")), "minecraft:new_village")
                     ? arg0_m6a0f8aabdc2ce39e.createString("minecraft:village")
                     : arg0_m6a0f8aabdc2ce39e
               )
            )
         )
      );
   }

   @Override
   protected TypeRewriteRule makeRule() {
      CompoundListType<String, ?> local1_1_m002b804f722d8afb = DSL.compoundList(DSL.string(), this.getInputSchema().getType(References.STRUCTURE_FEATURE));
      OpticFinder<? extends List<? extends Pair<String, ?>>> local2_2_m002b804f722d8afb = local1_1_m002b804f722d8afb.finder();
      return this.cap(local1_1_m002b804f722d8afb);
   }

   public NewVillageFix(Schema arg0_m66777049e221f437, boolean arg1_m66777049e221f437) {
      super(arg0_m66777049e221f437, arg1_m66777049e221f437);
   }
}

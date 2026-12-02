package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import java.util.Set;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class EffectDurationFix extends DataFix {
   private static final Set<String> POTION_ITEMS = Set.of("minecraft:potion", "minecraft:splash_potion", "minecraft:lingering_potion", "minecraft:tipped_arrow");

   public EffectDurationFix(Schema arg0_m5c12cf752d505fbd) {
      super(arg0_m5c12cf752d505fbd, false);
   }

   private Dynamic<?> fix(Dynamic<?> arg0_m322212a2dad43f71) {
      return arg0_m322212a2dad43f71.createList(arg0_m322212a2dad43f71.asStream().map(this::fixEffect));
   }

   private Dynamic<?> fixEffect(Dynamic<?> arg0_me3b78db647f9cebb) {
      return arg0_me3b78db647f9cebb.update("FactorCalculationData", arg1_m9bf438c5caf45b2b -> {
         int local2_1_m9bf438c5caf45b2b = arg1_m9bf438c5caf45b2b.get("effect_changed_timestamp").asInt(-1);
         arg1_m9bf438c5caf45b2b = arg1_m9bf438c5caf45b2b.remove("effect_changed_timestamp");
         int local3_2_m9bf438c5caf45b2b = arg0_me3b78db647f9cebb.get("Duration").asInt(-1);
         int local4_3_m9bf438c5caf45b2b = local2_1_m9bf438c5caf45b2b - local3_2_m9bf438c5caf45b2b;
         return arg1_m9bf438c5caf45b2b.set("ticks_active", arg1_m9bf438c5caf45b2b.createInt(local4_3_m9bf438c5caf45b2b));
      });
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Schema local1_1_m44637702c3d6b979 = this.getInputSchema();
      Type<?> local2_2_m44637702c3d6b979 = this.getInputSchema().getType(References.ITEM_STACK);
      OpticFinder<Pair<String, String>> local3_3_m44637702c3d6b979 = DSL.fieldFinder(
         "id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString())
      );
      OpticFinder<?> local4_4_m44637702c3d6b979 = local2_2_m44637702c3d6b979.findField("tag");
      return TypeRewriteRule.seq(
         this.fixTypeEverywhereTyped(
            "EffectDurationEntity",
            local1_1_m44637702c3d6b979.getType(References.ENTITY),
            arg0_m4bbccad4b62dfdb4 -> arg0_m4bbccad4b62dfdb4.update(DSL.remainderFinder(), this::updateEntity)
         ),
         this.fixTypeEverywhereTyped(
            "EffectDurationPlayer",
            local1_1_m44637702c3d6b979.getType(References.PLAYER),
            arg0_ma3803ebab9bb27ad -> arg0_ma3803ebab9bb27ad.update(DSL.remainderFinder(), this::updateEntity)
         ),
         this.fixTypeEverywhereTyped(
            "EffectDurationItem",
            local2_2_m44637702c3d6b979,
            arg2_mff8b2a1c52809f70 -> {
               if (arg2_mff8b2a1c52809f70.getOptional(local3_3_m44637702c3d6b979)
                  .filter(arg0_m167e57e2a536855a -> POTION_ITEMS.contains(arg0_m167e57e2a536855a.getSecond()))
                  .isPresent()) {
                  Optional<? extends Typed<?>> local4_1_mff8b2a1c52809f70 = arg2_mff8b2a1c52809f70.getOptionalTyped(local4_4_m44637702c3d6b979);
                  if (local4_1_mff8b2a1c52809f70.isPresent()) {
                     Dynamic<?> local5_2_mff8b2a1c52809f70 = local4_1_mff8b2a1c52809f70.get().get(DSL.remainderFinder());
                     Typed<?> local6_3_mff8b2a1c52809f70 = local4_1_mff8b2a1c52809f70.get()
                        .set(DSL.remainderFinder(), local5_2_mff8b2a1c52809f70.update("CustomPotionEffects", this::fix));
                     return arg2_mff8b2a1c52809f70.set(local4_4_m44637702c3d6b979, local6_3_mff8b2a1c52809f70);
                  }
               }

               return arg2_mff8b2a1c52809f70;
            }
         )
      );
   }

   private Dynamic<?> updateEntity(Dynamic<?> arg0_m1f5c0a3cf2c5d8fd) {
      arg0_m1f5c0a3cf2c5d8fd = arg0_m1f5c0a3cf2c5d8fd.update("Effects", this::fix);
      arg0_m1f5c0a3cf2c5d8fd = arg0_m1f5c0a3cf2c5d8fd.update("ActiveEffects", this::fix);
      return arg0_m1f5c0a3cf2c5d8fd.update("CustomPotionEffects", this::fix);
   }
}

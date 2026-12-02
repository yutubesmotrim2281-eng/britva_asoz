package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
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
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class EntityEquipmentToArmorAndHandFix extends DataFix {
   private <IS> TypeRewriteRule cap(Type<IS> arg0_mc30a34357262bcb6) {
      Type<Pair<Either<List<IS>, Unit>, Dynamic<?>>> local2_1_mc30a34357262bcb6 = DSL.and(
         DSL.optional(DSL.field("Equipment", DSL.list(arg0_mc30a34357262bcb6))), DSL.remainderType()
      );
      Type<Pair<Either<List<IS>, Unit>, Pair<Either<List<IS>, Unit>, Pair<Either<IS, Unit>, Dynamic<?>>>>> local3_2_mc30a34357262bcb6 = DSL.and(
         DSL.optional(DSL.field("ArmorItems", DSL.list(arg0_mc30a34357262bcb6))),
         DSL.optional(DSL.field("HandItems", DSL.list(arg0_mc30a34357262bcb6))),
         DSL.optional(DSL.field("body_armor_item", arg0_mc30a34357262bcb6)),
         DSL.remainderType()
      );
      OpticFinder<Pair<Either<List<IS>, Unit>, Dynamic<?>>> local4_3_mc30a34357262bcb6 = DSL.typeFinder(local2_1_mc30a34357262bcb6);
      OpticFinder<List<IS>> local5_4_mc30a34357262bcb6 = DSL.fieldFinder("Equipment", DSL.list(arg0_mc30a34357262bcb6));
      return this.fixTypeEverywhereTyped(
         "EntityEquipmentToArmorAndHandFix",
         this.getInputSchema().getType(References.ENTITY),
         this.getOutputSchema().getType(References.ENTITY),
         arg4_mdcefca590349e0c1 -> {
            Either<List<IS>, Unit> local5_1_mdcefca590349e0c1 = Either.right(DSL.unit());
            Either<List<IS>, Unit> local6_2_mdcefca590349e0c1 = Either.right(DSL.unit());
            Either<IS, Unit> local7_3_mdcefca590349e0c1 = Either.right(DSL.unit());
            Dynamic<?> local8_4_mdcefca590349e0c1 = arg4_mdcefca590349e0c1.getOrCreate(DSL.remainderFinder());
            Optional<List<IS>> local9_5_mdcefca590349e0c1 = arg4_mdcefca590349e0c1.getOptional(local5_4_mc30a34357262bcb6);
            if (local9_5_mdcefca590349e0c1.isPresent()) {
               List<IS> local10_6_mdcefca590349e0c1 = local9_5_mdcefca590349e0c1.get();
               IS local11_7_mdcefca590349e0c1 = arg0_mc30a34357262bcb6.read(local8_4_mdcefca590349e0c1.emptyMap())
                  .result()
                  .orElseThrow(() -> new IllegalStateException("Could not parse newly created empty itemstack."))
                  .getFirst();
               if (!local10_6_mdcefca590349e0c1.isEmpty()) {
                  local5_1_mdcefca590349e0c1 = Either.left(Lists.newArrayList(local10_6_mdcefca590349e0c1.get(0), local11_7_mdcefca590349e0c1));
               }

               if (local10_6_mdcefca590349e0c1.size() > 1) {
                  List<IS> local12_9_mdcefca590349e0c1 = Lists.newArrayList(
                     local11_7_mdcefca590349e0c1, local11_7_mdcefca590349e0c1, local11_7_mdcefca590349e0c1, local11_7_mdcefca590349e0c1
                  );

                  for (int local13_10_mdcefca590349e0c1 = 1;
                     local13_10_mdcefca590349e0c1 < Math.min(local10_6_mdcefca590349e0c1.size(), 5);
                     local13_10_mdcefca590349e0c1++
                  ) {
                     local12_9_mdcefca590349e0c1.set(local13_10_mdcefca590349e0c1 - 1, local10_6_mdcefca590349e0c1.get(local13_10_mdcefca590349e0c1));
                  }

                  local6_2_mdcefca590349e0c1 = Either.left(local12_9_mdcefca590349e0c1);
               }
            }

            Dynamic<?> local10_13_mdcefca590349e0c1 = local8_4_mdcefca590349e0c1;
            Optional<? extends Stream<? extends Dynamic<?>>> local11_14_mdcefca590349e0c1 = local8_4_mdcefca590349e0c1.get("DropChances")
               .asStreamOpt()
               .result();
            if (local11_14_mdcefca590349e0c1.isPresent()) {
               Iterator<? extends Dynamic<?>> local12_15_mdcefca590349e0c1 = Stream.concat(
                     (Stream<? extends Dynamic<?>>)local11_14_mdcefca590349e0c1.get(), Stream.generate(() -> local10_13_mdcefca590349e0c1.createInt(0))
                  )
                  .iterator();
               float local13_16_mdcefca590349e0c1 = local12_15_mdcefca590349e0c1.next().asFloat(0.0F);
               if (local8_4_mdcefca590349e0c1.get("HandDropChances").result().isEmpty()) {
                  Dynamic<?> local14_17_mdcefca590349e0c1 = local8_4_mdcefca590349e0c1.createList(
                     Stream.of(local13_16_mdcefca590349e0c1, 0.0F).map(local8_4_mdcefca590349e0c1::createFloat)
                  );
                  local8_4_mdcefca590349e0c1 = local8_4_mdcefca590349e0c1.set("HandDropChances", local14_17_mdcefca590349e0c1);
               }

               if (local8_4_mdcefca590349e0c1.get("ArmorDropChances").result().isEmpty()) {
                  Dynamic<?> local14_19_mdcefca590349e0c1 = local8_4_mdcefca590349e0c1.createList(
                     Stream.of(
                           local12_15_mdcefca590349e0c1.next().asFloat(0.0F),
                           local12_15_mdcefca590349e0c1.next().asFloat(0.0F),
                           local12_15_mdcefca590349e0c1.next().asFloat(0.0F),
                           local12_15_mdcefca590349e0c1.next().asFloat(0.0F)
                        )
                        .map(local8_4_mdcefca590349e0c1::createFloat)
                  );
                  local8_4_mdcefca590349e0c1 = local8_4_mdcefca590349e0c1.set("ArmorDropChances", local14_19_mdcefca590349e0c1);
               }

               local8_4_mdcefca590349e0c1 = local8_4_mdcefca590349e0c1.remove("DropChances");
            }

            return arg4_mdcefca590349e0c1.set(
               local4_3_mc30a34357262bcb6,
               local3_2_mc30a34357262bcb6,
               Pair.of(local5_1_mdcefca590349e0c1, Pair.of(local6_2_mdcefca590349e0c1, Pair.of(local7_3_mdcefca590349e0c1, local8_4_mdcefca590349e0c1)))
            );
         }
      );
   }

   public EntityEquipmentToArmorAndHandFix(Schema arg0_mab4a6df8ac02be59, boolean arg1_mab4a6df8ac02be59) {
      super(arg0_mab4a6df8ac02be59, arg1_mab4a6df8ac02be59);
   }

   @Override
   public TypeRewriteRule makeRule() {
      return this.cap(this.getInputSchema().getTypeRaw(References.ITEM_STACK));
   }
}

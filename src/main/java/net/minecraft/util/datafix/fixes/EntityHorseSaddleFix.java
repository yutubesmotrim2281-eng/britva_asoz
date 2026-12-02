package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class EntityHorseSaddleFix extends NamedEntityFix {
   public EntityHorseSaddleFix(Schema arg0_mc469495b20c218e3, boolean arg1_mc469495b20c218e3) {
      super(arg0_mc469495b20c218e3, arg1_mc469495b20c218e3, "EntityHorseSaddleFix", References.ENTITY, "EntityHorse");
   }

   @Override
   protected Typed<?> fix(Typed<?> arg0_m0c8cbbcdc776eef7) {
      OpticFinder<Pair<String, String>> local2_1_m0c8cbbcdc776eef7 = DSL.fieldFinder(
         "id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString())
      );
      Type<?> local3_2_m0c8cbbcdc776eef7 = this.getInputSchema().getTypeRaw(References.ITEM_STACK);
      OpticFinder<?> local4_3_m0c8cbbcdc776eef7 = DSL.fieldFinder("SaddleItem", local3_2_m0c8cbbcdc776eef7);
      Optional<? extends Typed<?>> local5_4_m0c8cbbcdc776eef7 = arg0_m0c8cbbcdc776eef7.getOptionalTyped(local4_3_m0c8cbbcdc776eef7);
      Dynamic<?> local6_5_m0c8cbbcdc776eef7 = arg0_m0c8cbbcdc776eef7.get(DSL.remainderFinder());
      if (local5_4_m0c8cbbcdc776eef7.isEmpty() && local6_5_m0c8cbbcdc776eef7.get("Saddle").asBoolean(false)) {
         Typed<?> local7_6_m0c8cbbcdc776eef7 = local3_2_m0c8cbbcdc776eef7.pointTyped(arg0_m0c8cbbcdc776eef7.getOps()).orElseThrow(IllegalStateException::new);
         local7_6_m0c8cbbcdc776eef7 = local7_6_m0c8cbbcdc776eef7.set(local2_1_m0c8cbbcdc776eef7, Pair.of(References.ITEM_NAME.typeName(), "minecraft:saddle"));
         Dynamic<?> local8_7_m0c8cbbcdc776eef7 = local6_5_m0c8cbbcdc776eef7.emptyMap();
         local8_7_m0c8cbbcdc776eef7 = local8_7_m0c8cbbcdc776eef7.set("Count", local8_7_m0c8cbbcdc776eef7.createByte((byte)1));
         local8_7_m0c8cbbcdc776eef7 = local8_7_m0c8cbbcdc776eef7.set("Damage", local8_7_m0c8cbbcdc776eef7.createShort((short)0));
         local7_6_m0c8cbbcdc776eef7 = local7_6_m0c8cbbcdc776eef7.set(DSL.remainderFinder(), local8_7_m0c8cbbcdc776eef7);
         local6_5_m0c8cbbcdc776eef7.remove("Saddle");
         return arg0_m0c8cbbcdc776eef7.set(local4_3_m0c8cbbcdc776eef7, local7_6_m0c8cbbcdc776eef7).set(DSL.remainderFinder(), local6_5_m0c8cbbcdc776eef7);
      } else {
         return arg0_m0c8cbbcdc776eef7;
      }
   }
}

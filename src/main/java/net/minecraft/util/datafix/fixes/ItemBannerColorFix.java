package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class ItemBannerColorFix extends DataFix {
   public ItemBannerColorFix(Schema arg0_macd39d634d39aa79, boolean arg1_macd39d634d39aa79) {
      super(arg0_macd39d634d39aa79, arg1_macd39d634d39aa79);
   }

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m6e634e714345ccbb = this.getInputSchema().getType(References.ITEM_STACK);
      OpticFinder<Pair<String, String>> local2_2_m6e634e714345ccbb = DSL.fieldFinder(
         "id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString())
      );
      OpticFinder<?> local3_3_m6e634e714345ccbb = local1_1_m6e634e714345ccbb.findField("tag");
      OpticFinder<?> local4_4_m6e634e714345ccbb = local3_3_m6e634e714345ccbb.type().findField("BlockEntityTag");
      return this.fixTypeEverywhereTyped(
         "ItemBannerColorFix",
         local1_1_m6e634e714345ccbb,
         arg3_m04830770b1456e88 -> {
            Optional<Pair<String, String>> local4_1_m04830770b1456e88 = arg3_m04830770b1456e88.getOptional(local2_2_m6e634e714345ccbb);
            if (local4_1_m04830770b1456e88.isPresent() && Objects.equals(local4_1_m04830770b1456e88.get().getSecond(), "minecraft:banner")) {
               Dynamic<?> local5_2_m04830770b1456e88 = arg3_m04830770b1456e88.get(DSL.remainderFinder());
               Optional<? extends Typed<?>> local6_3_m04830770b1456e88 = arg3_m04830770b1456e88.getOptionalTyped(local3_3_m6e634e714345ccbb);
               if (local6_3_m04830770b1456e88.isPresent()) {
                  Typed<?> local7_4_m04830770b1456e88 = (Typed<?>)local6_3_m04830770b1456e88.get();
                  Optional<? extends Typed<?>> local8_5_m04830770b1456e88 = local7_4_m04830770b1456e88.getOptionalTyped(local4_4_m6e634e714345ccbb);
                  if (local8_5_m04830770b1456e88.isPresent()) {
                     Typed<?> local9_6_m04830770b1456e88 = (Typed<?>)local8_5_m04830770b1456e88.get();
                     Dynamic<?> local10_7_m04830770b1456e88 = local7_4_m04830770b1456e88.get(DSL.remainderFinder());
                     Dynamic<?> local11_8_m04830770b1456e88 = local9_6_m04830770b1456e88.getOrCreate(DSL.remainderFinder());
                     if (local11_8_m04830770b1456e88.get("Base").asNumber().result().isPresent()) {
                        local5_2_m04830770b1456e88 = local5_2_m04830770b1456e88.set(
                           "Damage", local5_2_m04830770b1456e88.createShort((short)(local11_8_m04830770b1456e88.get("Base").asInt(0) & 15))
                        );
                        Optional<? extends Dynamic<?>> local12_9_m04830770b1456e88 = local10_7_m04830770b1456e88.get("display").result();
                        if (local12_9_m04830770b1456e88.isPresent()) {
                           Dynamic<?> local13_10_m04830770b1456e88 = (Dynamic<?>)local12_9_m04830770b1456e88.get();
                           Dynamic<?> local14_11_m04830770b1456e88 = local13_10_m04830770b1456e88.createMap(
                              ImmutableMap.of(
                                 local13_10_m04830770b1456e88.createString("Lore"),
                                 local13_10_m04830770b1456e88.createList(Stream.of(local13_10_m04830770b1456e88.createString("(+NBT")))
                              )
                           );
                           if (Objects.equals(local13_10_m04830770b1456e88, local14_11_m04830770b1456e88)) {
                              return arg3_m04830770b1456e88.set(DSL.remainderFinder(), local5_2_m04830770b1456e88);
                           }
                        }

                        local11_8_m04830770b1456e88.remove("Base");
                        return arg3_m04830770b1456e88.set(DSL.remainderFinder(), local5_2_m04830770b1456e88)
                           .set(
                              local3_3_m6e634e714345ccbb,
                              local7_4_m04830770b1456e88.set(
                                 local4_4_m6e634e714345ccbb, local9_6_m04830770b1456e88.set(DSL.remainderFinder(), local11_8_m04830770b1456e88)
                              )
                           );
                     }
                  }
               }

               return arg3_m04830770b1456e88.set(DSL.remainderFinder(), local5_2_m04830770b1456e88);
            } else {
               return arg3_m04830770b1456e88;
            }
         }
      );
   }
}

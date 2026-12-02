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
import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class ItemShulkerBoxColorFix extends DataFix {
   public static final String[] NAMES_BY_COLOR = new String[]{
      "minecraft:white_shulker_box",
      "minecraft:orange_shulker_box",
      "minecraft:magenta_shulker_box",
      "minecraft:light_blue_shulker_box",
      "minecraft:yellow_shulker_box",
      "minecraft:lime_shulker_box",
      "minecraft:pink_shulker_box",
      "minecraft:gray_shulker_box",
      "minecraft:silver_shulker_box",
      "minecraft:cyan_shulker_box",
      "minecraft:purple_shulker_box",
      "minecraft:blue_shulker_box",
      "minecraft:brown_shulker_box",
      "minecraft:green_shulker_box",
      "minecraft:red_shulker_box",
      "minecraft:black_shulker_box"
   };

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m10e4d0492e1de00d = this.getInputSchema().getType(References.ITEM_STACK);
      OpticFinder<Pair<String, String>> local2_2_m10e4d0492e1de00d = DSL.fieldFinder(
         "id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString())
      );
      OpticFinder<?> local3_3_m10e4d0492e1de00d = local1_1_m10e4d0492e1de00d.findField("tag");
      OpticFinder<?> local4_4_m10e4d0492e1de00d = local3_3_m10e4d0492e1de00d.type().findField("BlockEntityTag");
      return this.fixTypeEverywhereTyped(
         "ItemShulkerBoxColorFix",
         local1_1_m10e4d0492e1de00d,
         arg3_m21f24b6d6a8203c3 -> {
            Optional<Pair<String, String>> local4_1_m21f24b6d6a8203c3 = arg3_m21f24b6d6a8203c3.getOptional(local2_2_m10e4d0492e1de00d);
            if (local4_1_m21f24b6d6a8203c3.isPresent() && Objects.equals(local4_1_m21f24b6d6a8203c3.get().getSecond(), "minecraft:shulker_box")) {
               Optional<? extends Typed<?>> local5_2_m21f24b6d6a8203c3 = arg3_m21f24b6d6a8203c3.getOptionalTyped(local3_3_m10e4d0492e1de00d);
               if (local5_2_m21f24b6d6a8203c3.isPresent()) {
                  Typed<?> local6_3_m21f24b6d6a8203c3 = (Typed<?>)local5_2_m21f24b6d6a8203c3.get();
                  Optional<? extends Typed<?>> local7_4_m21f24b6d6a8203c3 = local6_3_m21f24b6d6a8203c3.getOptionalTyped(local4_4_m10e4d0492e1de00d);
                  if (local7_4_m21f24b6d6a8203c3.isPresent()) {
                     Typed<?> local8_5_m21f24b6d6a8203c3 = (Typed<?>)local7_4_m21f24b6d6a8203c3.get();
                     Dynamic<?> local9_6_m21f24b6d6a8203c3 = local8_5_m21f24b6d6a8203c3.get(DSL.remainderFinder());
                     int local10_7_m21f24b6d6a8203c3 = local9_6_m21f24b6d6a8203c3.get("Color").asInt(0);
                     local9_6_m21f24b6d6a8203c3.remove("Color");
                     return arg3_m21f24b6d6a8203c3.set(
                           local3_3_m10e4d0492e1de00d,
                           local6_3_m21f24b6d6a8203c3.set(
                              local4_4_m10e4d0492e1de00d, local8_5_m21f24b6d6a8203c3.set(DSL.remainderFinder(), local9_6_m21f24b6d6a8203c3)
                           )
                        )
                        .set(local2_2_m10e4d0492e1de00d, Pair.of(References.ITEM_NAME.typeName(), NAMES_BY_COLOR[local10_7_m21f24b6d6a8203c3 % 16]));
                  }
               }
            }

            return arg3_m21f24b6d6a8203c3;
         }
      );
   }

   public ItemShulkerBoxColorFix(Schema arg0_m621a8efae04a4943, boolean arg1_m621a8efae04a4943) {
      super(arg0_m621a8efae04a4943, arg1_m621a8efae04a4943);
   }
}

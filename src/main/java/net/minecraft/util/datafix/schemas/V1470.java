package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1470 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mb31cc04925e7de8b) {
      Map<String, Supplier<TypeTemplate>> local2_1_mb31cc04925e7de8b = super.registerEntities(arg0_mb31cc04925e7de8b);
      registerMob(arg0_mb31cc04925e7de8b, local2_1_mb31cc04925e7de8b, "minecraft:turtle");
      registerMob(arg0_mb31cc04925e7de8b, local2_1_mb31cc04925e7de8b, "minecraft:cod_mob");
      registerMob(arg0_mb31cc04925e7de8b, local2_1_mb31cc04925e7de8b, "minecraft:tropical_fish");
      registerMob(arg0_mb31cc04925e7de8b, local2_1_mb31cc04925e7de8b, "minecraft:salmon_mob");
      registerMob(arg0_mb31cc04925e7de8b, local2_1_mb31cc04925e7de8b, "minecraft:puffer_fish");
      registerMob(arg0_mb31cc04925e7de8b, local2_1_mb31cc04925e7de8b, "minecraft:phantom");
      registerMob(arg0_mb31cc04925e7de8b, local2_1_mb31cc04925e7de8b, "minecraft:dolphin");
      registerMob(arg0_mb31cc04925e7de8b, local2_1_mb31cc04925e7de8b, "minecraft:drowned");
      arg0_mb31cc04925e7de8b.register(
         local2_1_mb31cc04925e7de8b,
         "minecraft:trident",
         arg1_m10c3b163d7e3a470 -> DSL.optionalFields(
            "inBlockState", References.BLOCK_STATE.in(arg0_mb31cc04925e7de8b), "Trident", References.ITEM_STACK.in(arg0_mb31cc04925e7de8b)
         )
      );
      return local2_1_mb31cc04925e7de8b;
   }

   public V1470(int arg0_macd5121d8dadc0ed, Schema arg1_macd5121d8dadc0ed) {
      super(arg0_macd5121d8dadc0ed, arg1_macd5121d8dadc0ed);
   }

   protected static void registerMob(Schema arg0_m9f6debaa49a87c6a, Map<String, Supplier<TypeTemplate>> arg1_m9f6debaa49a87c6a, String arg2_m9f6debaa49a87c6a) {
      arg0_m9f6debaa49a87c6a.register(arg1_m9f6debaa49a87c6a, arg2_m9f6debaa49a87c6a, () -> V100.equipment(arg0_m9f6debaa49a87c6a));
   }
}

package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.SequencedMap;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V4059 extends NamespacedSchema {
   public V4059(int arg0_mb6ff1aef3100f335, Schema arg1_mb6ff1aef3100f335) {
      super(arg0_mb6ff1aef3100f335, arg1_mb6ff1aef3100f335);
   }

   @Override
   public void registerTypes(
      Schema arg0_m9bfb25f2ddee5d7d, Map<String, Supplier<TypeTemplate>> arg1_m9bfb25f2ddee5d7d, Map<String, Supplier<TypeTemplate>> arg2_m9bfb25f2ddee5d7d
   ) {
      super.registerTypes(arg0_m9bfb25f2ddee5d7d, arg1_m9bfb25f2ddee5d7d, arg2_m9bfb25f2ddee5d7d);
      arg0_m9bfb25f2ddee5d7d.registerType(true, References.DATA_COMPONENTS, () -> DSL.optionalFieldsLazy(components(arg0_m9bfb25f2ddee5d7d)));
   }

   public static SequencedMap<String, Supplier<TypeTemplate>> components(Schema arg0_m49959bd1f0615354) {
      SequencedMap<String, Supplier<TypeTemplate>> local1_1_m49959bd1f0615354 = V3818_3.components(arg0_m49959bd1f0615354);
      local1_1_m49959bd1f0615354.remove("minecraft:food");
      local1_1_m49959bd1f0615354.put("minecraft:use_remainder", () -> References.ITEM_STACK.in(arg0_m49959bd1f0615354));
      local1_1_m49959bd1f0615354.put(
         "minecraft:equippable",
         () -> DSL.optionalFields(
            "allowed_entities", DSL.or(References.ENTITY_NAME.in(arg0_m49959bd1f0615354), DSL.list(References.ENTITY_NAME.in(arg0_m49959bd1f0615354)))
         )
      );
      return local1_1_m49959bd1f0615354;
   }
}

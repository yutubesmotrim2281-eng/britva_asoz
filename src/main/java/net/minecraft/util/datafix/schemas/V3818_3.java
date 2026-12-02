package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SequencedMap;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3818_3 extends NamespacedSchema {
   @Override
   public void registerTypes(
      Schema arg0_mb9c3236e2742fe61, Map<String, Supplier<TypeTemplate>> arg1_mb9c3236e2742fe61, Map<String, Supplier<TypeTemplate>> arg2_mb9c3236e2742fe61
   ) {
      super.registerTypes(arg0_mb9c3236e2742fe61, arg1_mb9c3236e2742fe61, arg2_mb9c3236e2742fe61);
      arg0_mb9c3236e2742fe61.registerType(true, References.DATA_COMPONENTS, () -> DSL.optionalFieldsLazy(components(arg0_mb9c3236e2742fe61)));
   }

   public V3818_3(int arg0_meb9abd054b3e7a8c, Schema arg1_meb9abd054b3e7a8c) {
      super(arg0_meb9abd054b3e7a8c, arg1_meb9abd054b3e7a8c);
   }

   public static SequencedMap<String, Supplier<TypeTemplate>> components(Schema arg0_m3efadc8fb8ed9001) {
      SequencedMap<String, Supplier<TypeTemplate>> local1_1_m3efadc8fb8ed9001 = new LinkedHashMap<>();
      local1_1_m3efadc8fb8ed9001.put("minecraft:bees", () -> DSL.list(DSL.optionalFields("entity_data", References.ENTITY_TREE.in(arg0_m3efadc8fb8ed9001))));
      local1_1_m3efadc8fb8ed9001.put("minecraft:block_entity_data", () -> References.BLOCK_ENTITY.in(arg0_m3efadc8fb8ed9001));
      local1_1_m3efadc8fb8ed9001.put("minecraft:bundle_contents", () -> DSL.list(References.ITEM_STACK.in(arg0_m3efadc8fb8ed9001)));
      local1_1_m3efadc8fb8ed9001.put(
         "minecraft:can_break",
         () -> DSL.optionalFields(
            "predicates",
            DSL.list(
               DSL.optionalFields(
                  "blocks", DSL.or(References.BLOCK_NAME.in(arg0_m3efadc8fb8ed9001), DSL.list(References.BLOCK_NAME.in(arg0_m3efadc8fb8ed9001)))
               )
            )
         )
      );
      local1_1_m3efadc8fb8ed9001.put(
         "minecraft:can_place_on",
         () -> DSL.optionalFields(
            "predicates",
            DSL.list(
               DSL.optionalFields(
                  "blocks", DSL.or(References.BLOCK_NAME.in(arg0_m3efadc8fb8ed9001), DSL.list(References.BLOCK_NAME.in(arg0_m3efadc8fb8ed9001)))
               )
            )
         )
      );
      local1_1_m3efadc8fb8ed9001.put("minecraft:charged_projectiles", () -> DSL.list(References.ITEM_STACK.in(arg0_m3efadc8fb8ed9001)));
      local1_1_m3efadc8fb8ed9001.put("minecraft:container", () -> DSL.list(DSL.optionalFields("item", References.ITEM_STACK.in(arg0_m3efadc8fb8ed9001))));
      local1_1_m3efadc8fb8ed9001.put("minecraft:entity_data", () -> References.ENTITY_TREE.in(arg0_m3efadc8fb8ed9001));
      local1_1_m3efadc8fb8ed9001.put("minecraft:pot_decorations", () -> DSL.list(References.ITEM_NAME.in(arg0_m3efadc8fb8ed9001)));
      local1_1_m3efadc8fb8ed9001.put("minecraft:food", () -> DSL.optionalFields("using_converts_to", References.ITEM_STACK.in(arg0_m3efadc8fb8ed9001)));
      return local1_1_m3efadc8fb8ed9001;
   }
}

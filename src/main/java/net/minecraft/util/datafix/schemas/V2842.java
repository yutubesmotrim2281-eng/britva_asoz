package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class V2842 extends NamespacedSchema {
   @Override
   public void registerTypes(
      Schema arg0_m7bcc392ed5cb04e1, Map<String, Supplier<TypeTemplate>> arg1_m7bcc392ed5cb04e1, Map<String, Supplier<TypeTemplate>> arg2_m7bcc392ed5cb04e1
   ) {
      super.registerTypes(arg0_m7bcc392ed5cb04e1, arg1_m7bcc392ed5cb04e1, arg2_m7bcc392ed5cb04e1);
      arg0_m7bcc392ed5cb04e1.registerType(
         false,
         References.CHUNK,
         () -> DSL.optionalFields(
            "entities",
            DSL.list(References.ENTITY_TREE.in(arg0_m7bcc392ed5cb04e1)),
            "block_entities",
            DSL.list(DSL.or(References.BLOCK_ENTITY.in(arg0_m7bcc392ed5cb04e1), DSL.remainder())),
            "block_ticks",
            DSL.list(DSL.fields("i", References.BLOCK_NAME.in(arg0_m7bcc392ed5cb04e1))),
            "sections",
            DSL.list(
               DSL.optionalFields(
                  "biomes",
                  DSL.optionalFields("palette", DSL.list(References.BIOME.in(arg0_m7bcc392ed5cb04e1))),
                  "block_states",
                  DSL.optionalFields("palette", DSL.list(References.BLOCK_STATE.in(arg0_m7bcc392ed5cb04e1)))
               )
            ),
            "structures",
            DSL.optionalFields("starts", DSL.compoundList(References.STRUCTURE_FEATURE.in(arg0_m7bcc392ed5cb04e1)))
         )
      );
   }

   public V2842(int arg0_m28ea036e5ca69a7f, Schema arg1_m28ea036e5ca69a7f) {
      super(arg0_m28ea036e5ca69a7f, arg1_m28ea036e5ca69a7f);
   }
}

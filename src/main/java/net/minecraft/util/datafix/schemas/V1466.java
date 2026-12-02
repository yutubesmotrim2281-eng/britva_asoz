package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1466 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_mfc6a31ea8eb044e0) {
      Map<String, Supplier<TypeTemplate>> local2_1_mfc6a31ea8eb044e0 = super.registerBlockEntities(arg0_mfc6a31ea8eb044e0);
      local2_1_mfc6a31ea8eb044e0.put("DUMMY", DSL::remainder);
      return local2_1_mfc6a31ea8eb044e0;
   }

   @Override
   public void registerTypes(
      Schema arg0_mfcce9f301ec752f0, Map<String, Supplier<TypeTemplate>> arg1_mfcce9f301ec752f0, Map<String, Supplier<TypeTemplate>> arg2_mfcce9f301ec752f0
   ) {
      super.registerTypes(arg0_mfcce9f301ec752f0, arg1_mfcce9f301ec752f0, arg2_mfcce9f301ec752f0);
      arg0_mfcce9f301ec752f0.registerType(
         false,
         References.CHUNK,
         () -> DSL.fields(
            "Level",
            DSL.optionalFields(
               "Entities",
               DSL.list(References.ENTITY_TREE.in(arg0_mfcce9f301ec752f0)),
               "TileEntities",
               DSL.list(DSL.or(References.BLOCK_ENTITY.in(arg0_mfcce9f301ec752f0), DSL.remainder())),
               "TileTicks",
               DSL.list(DSL.fields("i", References.BLOCK_NAME.in(arg0_mfcce9f301ec752f0))),
               "Sections",
               DSL.list(DSL.optionalFields("Palette", DSL.list(References.BLOCK_STATE.in(arg0_mfcce9f301ec752f0)))),
               "Structures",
               DSL.optionalFields("Starts", DSL.compoundList(References.STRUCTURE_FEATURE.in(arg0_mfcce9f301ec752f0)))
            )
         )
      );
   }

   public V1466(int arg0_ma732391ba3e7bf83, Schema arg1_ma732391ba3e7bf83) {
      super(arg0_ma732391ba3e7bf83, arg1_ma732391ba3e7bf83);
   }
}

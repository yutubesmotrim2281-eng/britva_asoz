package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class V1451_1 extends NamespacedSchema {
   public V1451_1(int arg0_m75c82fa15ffb223e, Schema arg1_m75c82fa15ffb223e) {
      super(arg0_m75c82fa15ffb223e, arg1_m75c82fa15ffb223e);
   }

   @Override
   public void registerTypes(
      Schema arg0_m50185ab181fefa06, Map<String, Supplier<TypeTemplate>> arg1_m50185ab181fefa06, Map<String, Supplier<TypeTemplate>> arg2_m50185ab181fefa06
   ) {
      super.registerTypes(arg0_m50185ab181fefa06, arg1_m50185ab181fefa06, arg2_m50185ab181fefa06);
      arg0_m50185ab181fefa06.registerType(
         false,
         References.CHUNK,
         () -> DSL.fields(
            "Level",
            DSL.optionalFields(
               "Entities",
               DSL.list(References.ENTITY_TREE.in(arg0_m50185ab181fefa06)),
               "TileEntities",
               DSL.list(DSL.or(References.BLOCK_ENTITY.in(arg0_m50185ab181fefa06), DSL.remainder())),
               "TileTicks",
               DSL.list(DSL.fields("i", References.BLOCK_NAME.in(arg0_m50185ab181fefa06))),
               "Sections",
               DSL.list(DSL.optionalFields("Palette", DSL.list(References.BLOCK_STATE.in(arg0_m50185ab181fefa06))))
            )
         )
      );
   }
}

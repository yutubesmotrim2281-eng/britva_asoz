package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V2831 extends NamespacedSchema {
   public V2831(int arg0_m76b782edd5345448, Schema arg1_m76b782edd5345448) {
      super(arg0_m76b782edd5345448, arg1_m76b782edd5345448);
   }

   @Override
   public void registerTypes(
      Schema arg0_m530d25803e5d1459, Map<String, Supplier<TypeTemplate>> arg1_m530d25803e5d1459, Map<String, Supplier<TypeTemplate>> arg2_m530d25803e5d1459
   ) {
      super.registerTypes(arg0_m530d25803e5d1459, arg1_m530d25803e5d1459, arg2_m530d25803e5d1459);
      arg0_m530d25803e5d1459.registerType(
         true,
         References.UNTAGGED_SPAWNER,
         () -> DSL.optionalFields(
            "SpawnPotentials",
            DSL.list(DSL.fields("data", DSL.fields("entity", References.ENTITY_TREE.in(arg0_m530d25803e5d1459)))),
            "SpawnData",
            DSL.fields("entity", References.ENTITY_TREE.in(arg0_m530d25803e5d1459))
         )
      );
   }
}

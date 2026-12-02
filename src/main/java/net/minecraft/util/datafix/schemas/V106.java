package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V106 extends Schema {
   @Override
   public void registerTypes(
      Schema arg0_mf585b6b2f5920585, Map<String, Supplier<TypeTemplate>> arg1_mf585b6b2f5920585, Map<String, Supplier<TypeTemplate>> arg2_mf585b6b2f5920585
   ) {
      super.registerTypes(arg0_mf585b6b2f5920585, arg1_mf585b6b2f5920585, arg2_mf585b6b2f5920585);
      arg0_mf585b6b2f5920585.registerType(
         true,
         References.UNTAGGED_SPAWNER,
         () -> DSL.optionalFields(
            "SpawnPotentials",
            DSL.list(DSL.fields("Entity", References.ENTITY_TREE.in(arg0_mf585b6b2f5920585))),
            "SpawnData",
            References.ENTITY_TREE.in(arg0_mf585b6b2f5920585)
         )
      );
   }

   public V106(int arg0_m2f711cc1c4a7f759, Schema arg1_m2f711cc1c4a7f759) {
      super(arg0_m2f711cc1c4a7f759, arg1_m2f711cc1c4a7f759);
   }
}

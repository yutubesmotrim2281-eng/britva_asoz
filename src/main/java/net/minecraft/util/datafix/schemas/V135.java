package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V135 extends Schema {
   public V135(int arg0_ma8db6ec74552ff31, Schema arg1_ma8db6ec74552ff31) {
      super(arg0_ma8db6ec74552ff31, arg1_ma8db6ec74552ff31);
   }

   @Override
   public void registerTypes(
      Schema arg0_m461e81f9a653604f, Map<String, Supplier<TypeTemplate>> arg1_m461e81f9a653604f, Map<String, Supplier<TypeTemplate>> arg2_m461e81f9a653604f
   ) {
      super.registerTypes(arg0_m461e81f9a653604f, arg1_m461e81f9a653604f, arg2_m461e81f9a653604f);
      arg0_m461e81f9a653604f.registerType(
         false,
         References.PLAYER,
         () -> DSL.optionalFields(
            "RootVehicle",
            DSL.optionalFields("Entity", References.ENTITY_TREE.in(arg0_m461e81f9a653604f)),
            "ender_pearls",
            DSL.list(References.ENTITY_TREE.in(arg0_m461e81f9a653604f)),
            "Inventory",
            DSL.list(References.ITEM_STACK.in(arg0_m461e81f9a653604f)),
            "EnderItems",
            DSL.list(References.ITEM_STACK.in(arg0_m461e81f9a653604f))
         )
      );
      arg0_m461e81f9a653604f.registerType(
         true,
         References.ENTITY_TREE,
         () -> DSL.optionalFields("Passengers", DSL.list(References.ENTITY_TREE.in(arg0_m461e81f9a653604f)), References.ENTITY.in(arg0_m461e81f9a653604f))
      );
   }
}

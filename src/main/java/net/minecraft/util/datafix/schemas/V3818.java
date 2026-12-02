package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3818 extends NamespacedSchema {
   public V3818(int arg0_me3ca30fd61ea1a5c, Schema arg1_me3ca30fd61ea1a5c) {
      super(arg0_me3ca30fd61ea1a5c, arg1_me3ca30fd61ea1a5c);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_m40ecb490b9b257cf) {
      Map<String, Supplier<TypeTemplate>> local2_1_m40ecb490b9b257cf = super.registerBlockEntities(arg0_m40ecb490b9b257cf);
      arg0_m40ecb490b9b257cf.register(
         local2_1_m40ecb490b9b257cf,
         "minecraft:beehive",
         () -> DSL.optionalFields("bees", DSL.list(DSL.optionalFields("entity_data", References.ENTITY_TREE.in(arg0_m40ecb490b9b257cf))))
      );
      return local2_1_m40ecb490b9b257cf;
   }
}

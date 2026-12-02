package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V2100 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_md6c81758dd1826de) {
      Map<String, Supplier<TypeTemplate>> local2_1_md6c81758dd1826de = super.registerEntities(arg0_md6c81758dd1826de);
      registerMob(arg0_md6c81758dd1826de, local2_1_md6c81758dd1826de, "minecraft:bee");
      registerMob(arg0_md6c81758dd1826de, local2_1_md6c81758dd1826de, "minecraft:bee_stinger");
      return local2_1_md6c81758dd1826de;
   }

   public V2100(int arg0_m4dcceed5689d81e2, Schema arg1_m4dcceed5689d81e2) {
      super(arg0_m4dcceed5689d81e2, arg1_m4dcceed5689d81e2);
   }

   protected static void registerMob(Schema arg0_mb00ec68aed36cedf, Map<String, Supplier<TypeTemplate>> arg1_mb00ec68aed36cedf, String arg2_mb00ec68aed36cedf) {
      arg0_mb00ec68aed36cedf.register(arg1_mb00ec68aed36cedf, arg2_mb00ec68aed36cedf, () -> V100.equipment(arg0_mb00ec68aed36cedf));
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_m2a5bbb63df3b9a3a) {
      Map<String, Supplier<TypeTemplate>> local2_1_m2a5bbb63df3b9a3a = super.registerBlockEntities(arg0_m2a5bbb63df3b9a3a);
      arg0_m2a5bbb63df3b9a3a.register(
         local2_1_m2a5bbb63df3b9a3a,
         "minecraft:beehive",
         () -> DSL.optionalFields("Bees", DSL.list(DSL.optionalFields("EntityData", References.ENTITY_TREE.in(arg0_m2a5bbb63df3b9a3a))))
      );
      return local2_1_m2a5bbb63df3b9a3a;
   }
}

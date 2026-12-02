package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V3689 extends NamespacedSchema {
   public V3689(int arg0_m5d77f2e686acf884, Schema arg1_m5d77f2e686acf884) {
      super(arg0_m5d77f2e686acf884, arg1_m5d77f2e686acf884);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_me4f7bf7c3bc6cd99) {
      Map<String, Supplier<TypeTemplate>> local2_1_me4f7bf7c3bc6cd99 = super.registerBlockEntities(arg0_me4f7bf7c3bc6cd99);
      arg0_me4f7bf7c3bc6cd99.register(
         local2_1_me4f7bf7c3bc6cd99,
         "minecraft:trial_spawner",
         () -> DSL.optionalFields(
            "spawn_potentials",
            DSL.list(DSL.fields("data", DSL.fields("entity", References.ENTITY_TREE.in(arg0_me4f7bf7c3bc6cd99)))),
            "spawn_data",
            DSL.fields("entity", References.ENTITY_TREE.in(arg0_me4f7bf7c3bc6cd99))
         )
      );
      return local2_1_me4f7bf7c3bc6cd99;
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_mb883925f81106b53) {
      Map<String, Supplier<TypeTemplate>> local2_1_mb883925f81106b53 = super.registerEntities(arg0_mb883925f81106b53);
      arg0_mb883925f81106b53.register(local2_1_mb883925f81106b53, "minecraft:breeze", () -> V100.equipment(arg0_mb883925f81106b53));
      arg0_mb883925f81106b53.registerSimple(local2_1_mb883925f81106b53, "minecraft:wind_charge");
      arg0_mb883925f81106b53.registerSimple(local2_1_mb883925f81106b53, "minecraft:breeze_wind_charge");
      return local2_1_mb883925f81106b53;
   }
}

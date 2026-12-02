package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V2501 extends NamespacedSchema {
   private static void registerFurnace(Schema arg0_m9e64cba6264aeb60, Map<String, Supplier<TypeTemplate>> arg1_m9e64cba6264aeb60, String arg2_m9e64cba6264aeb60) {
      arg0_m9e64cba6264aeb60.register(
         arg1_m9e64cba6264aeb60,
         arg2_m9e64cba6264aeb60,
         () -> DSL.optionalFields(
            "Items",
            DSL.list(References.ITEM_STACK.in(arg0_m9e64cba6264aeb60)),
            "RecipesUsed",
            DSL.compoundList(References.RECIPE.in(arg0_m9e64cba6264aeb60), DSL.constType(DSL.intType()))
         )
      );
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema arg0_mcf21fdf40b44c683) {
      Map<String, Supplier<TypeTemplate>> local2_1_mcf21fdf40b44c683 = super.registerBlockEntities(arg0_mcf21fdf40b44c683);
      registerFurnace(arg0_mcf21fdf40b44c683, local2_1_mcf21fdf40b44c683, "minecraft:furnace");
      registerFurnace(arg0_mcf21fdf40b44c683, local2_1_mcf21fdf40b44c683, "minecraft:smoker");
      registerFurnace(arg0_mcf21fdf40b44c683, local2_1_mcf21fdf40b44c683, "minecraft:blast_furnace");
      return local2_1_mcf21fdf40b44c683;
   }

   public V2501(int arg0_m94bb5b8d418a8384, Schema arg1_m94bb5b8d418a8384) {
      super(arg0_m94bb5b8d418a8384, arg1_m94bb5b8d418a8384);
   }
}

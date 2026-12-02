package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1022 extends Schema {
   public V1022(int arg0_m9263c1011bd607f9, Schema arg1_m9263c1011bd607f9) {
      super(arg0_m9263c1011bd607f9, arg1_m9263c1011bd607f9);
   }

   @Override
   public void registerTypes(
      Schema arg0_m1d3626c6a5556ee7, Map<String, Supplier<TypeTemplate>> arg1_m1d3626c6a5556ee7, Map<String, Supplier<TypeTemplate>> arg2_m1d3626c6a5556ee7
   ) {
      super.registerTypes(arg0_m1d3626c6a5556ee7, arg1_m1d3626c6a5556ee7, arg2_m1d3626c6a5556ee7);
      arg0_m1d3626c6a5556ee7.registerType(false, References.RECIPE, () -> DSL.constType(NamespacedSchema.namespacedString()));
      arg0_m1d3626c6a5556ee7.registerType(
         false,
         References.PLAYER,
         () -> DSL.optionalFields(
            Pair.of("RootVehicle", DSL.optionalFields("Entity", References.ENTITY_TREE.in(arg0_m1d3626c6a5556ee7))),
            Pair.of("ender_pearls", DSL.list(References.ENTITY_TREE.in(arg0_m1d3626c6a5556ee7))),
            Pair.of("Inventory", DSL.list(References.ITEM_STACK.in(arg0_m1d3626c6a5556ee7))),
            Pair.of("EnderItems", DSL.list(References.ITEM_STACK.in(arg0_m1d3626c6a5556ee7))),
            Pair.of("ShoulderEntityLeft", References.ENTITY_TREE.in(arg0_m1d3626c6a5556ee7)),
            Pair.of("ShoulderEntityRight", References.ENTITY_TREE.in(arg0_m1d3626c6a5556ee7)),
            Pair.of(
               "recipeBook",
               DSL.optionalFields(
                  "recipes", DSL.list(References.RECIPE.in(arg0_m1d3626c6a5556ee7)), "toBeDisplayed", DSL.list(References.RECIPE.in(arg0_m1d3626c6a5556ee7))
               )
            )
         )
      );
      arg0_m1d3626c6a5556ee7.registerType(false, References.HOTBAR, () -> DSL.compoundList(DSL.list(References.ITEM_STACK.in(arg0_m1d3626c6a5556ee7))));
   }
}

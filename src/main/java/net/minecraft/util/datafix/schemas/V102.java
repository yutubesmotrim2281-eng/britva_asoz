package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.types.templates.Hook.HookFunction;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V102 extends Schema {
   public V102(int arg0_mfd540376d1fa878e, Schema arg1_mfd540376d1fa878e) {
      super(arg0_mfd540376d1fa878e, arg1_mfd540376d1fa878e);
   }

   @Override
   public void registerTypes(
      Schema arg0_m53d28d1920d56b6e, Map<String, Supplier<TypeTemplate>> arg1_m53d28d1920d56b6e, Map<String, Supplier<TypeTemplate>> arg2_m53d28d1920d56b6e
   ) {
      super.registerTypes(arg0_m53d28d1920d56b6e, arg1_m53d28d1920d56b6e, arg2_m53d28d1920d56b6e);
      arg0_m53d28d1920d56b6e.registerType(
         true,
         References.ITEM_STACK,
         () -> DSL.hook(
            DSL.optionalFields(
               "id",
               References.ITEM_NAME.in(arg0_m53d28d1920d56b6e),
               "tag",
               DSL.optionalFields(
                  Pair.of("EntityTag", References.ENTITY_TREE.in(arg0_m53d28d1920d56b6e)),
                  Pair.of("BlockEntityTag", References.BLOCK_ENTITY.in(arg0_m53d28d1920d56b6e)),
                  Pair.of("CanDestroy", DSL.list(References.BLOCK_NAME.in(arg0_m53d28d1920d56b6e))),
                  Pair.of("CanPlaceOn", DSL.list(References.BLOCK_NAME.in(arg0_m53d28d1920d56b6e))),
                  Pair.of("Items", DSL.list(References.ITEM_STACK.in(arg0_m53d28d1920d56b6e))),
                  Pair.of("ChargedProjectiles", DSL.list(References.ITEM_STACK.in(arg0_m53d28d1920d56b6e)))
               )
            ),
            V99.ADD_NAMES,
            HookFunction.IDENTITY
         )
      );
   }
}

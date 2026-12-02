package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1451_3 extends NamespacedSchema {
   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m2c19f12c6fe0f810) {
      Map<String, Supplier<TypeTemplate>> local2_1_m2c19f12c6fe0f810 = super.registerEntities(arg0_m2c19f12c6fe0f810);
      arg0_m2c19f12c6fe0f810.registerSimple(local2_1_m2c19f12c6fe0f810, "minecraft:egg");
      arg0_m2c19f12c6fe0f810.registerSimple(local2_1_m2c19f12c6fe0f810, "minecraft:ender_pearl");
      arg0_m2c19f12c6fe0f810.registerSimple(local2_1_m2c19f12c6fe0f810, "minecraft:fireball");
      arg0_m2c19f12c6fe0f810.register(
         local2_1_m2c19f12c6fe0f810,
         "minecraft:potion",
         arg1_m647ac7830e02f45f -> DSL.optionalFields("Potion", References.ITEM_STACK.in(arg0_m2c19f12c6fe0f810))
      );
      arg0_m2c19f12c6fe0f810.registerSimple(local2_1_m2c19f12c6fe0f810, "minecraft:small_fireball");
      arg0_m2c19f12c6fe0f810.registerSimple(local2_1_m2c19f12c6fe0f810, "minecraft:snowball");
      arg0_m2c19f12c6fe0f810.registerSimple(local2_1_m2c19f12c6fe0f810, "minecraft:wither_skull");
      arg0_m2c19f12c6fe0f810.registerSimple(local2_1_m2c19f12c6fe0f810, "minecraft:xp_bottle");
      arg0_m2c19f12c6fe0f810.register(
         local2_1_m2c19f12c6fe0f810, "minecraft:arrow", () -> DSL.optionalFields("inBlockState", References.BLOCK_STATE.in(arg0_m2c19f12c6fe0f810))
      );
      arg0_m2c19f12c6fe0f810.register(
         local2_1_m2c19f12c6fe0f810,
         "minecraft:enderman",
         () -> DSL.optionalFields("carriedBlockState", References.BLOCK_STATE.in(arg0_m2c19f12c6fe0f810), V100.equipment(arg0_m2c19f12c6fe0f810))
      );
      arg0_m2c19f12c6fe0f810.register(
         local2_1_m2c19f12c6fe0f810,
         "minecraft:falling_block",
         () -> DSL.optionalFields(
            "BlockState", References.BLOCK_STATE.in(arg0_m2c19f12c6fe0f810), "TileEntityData", References.BLOCK_ENTITY.in(arg0_m2c19f12c6fe0f810)
         )
      );
      arg0_m2c19f12c6fe0f810.register(
         local2_1_m2c19f12c6fe0f810, "minecraft:spectral_arrow", () -> DSL.optionalFields("inBlockState", References.BLOCK_STATE.in(arg0_m2c19f12c6fe0f810))
      );
      arg0_m2c19f12c6fe0f810.register(
         local2_1_m2c19f12c6fe0f810,
         "minecraft:chest_minecart",
         () -> DSL.optionalFields(
            "DisplayState", References.BLOCK_STATE.in(arg0_m2c19f12c6fe0f810), "Items", DSL.list(References.ITEM_STACK.in(arg0_m2c19f12c6fe0f810))
         )
      );
      arg0_m2c19f12c6fe0f810.register(
         local2_1_m2c19f12c6fe0f810,
         "minecraft:commandblock_minecart",
         () -> DSL.optionalFields("DisplayState", References.BLOCK_STATE.in(arg0_m2c19f12c6fe0f810))
      );
      arg0_m2c19f12c6fe0f810.register(
         local2_1_m2c19f12c6fe0f810, "minecraft:furnace_minecart", () -> DSL.optionalFields("DisplayState", References.BLOCK_STATE.in(arg0_m2c19f12c6fe0f810))
      );
      arg0_m2c19f12c6fe0f810.register(
         local2_1_m2c19f12c6fe0f810,
         "minecraft:hopper_minecart",
         () -> DSL.optionalFields(
            "DisplayState", References.BLOCK_STATE.in(arg0_m2c19f12c6fe0f810), "Items", DSL.list(References.ITEM_STACK.in(arg0_m2c19f12c6fe0f810))
         )
      );
      arg0_m2c19f12c6fe0f810.register(
         local2_1_m2c19f12c6fe0f810, "minecraft:minecart", () -> DSL.optionalFields("DisplayState", References.BLOCK_STATE.in(arg0_m2c19f12c6fe0f810))
      );
      arg0_m2c19f12c6fe0f810.register(
         local2_1_m2c19f12c6fe0f810,
         "minecraft:spawner_minecart",
         () -> DSL.optionalFields("DisplayState", References.BLOCK_STATE.in(arg0_m2c19f12c6fe0f810), References.UNTAGGED_SPAWNER.in(arg0_m2c19f12c6fe0f810))
      );
      arg0_m2c19f12c6fe0f810.register(
         local2_1_m2c19f12c6fe0f810, "minecraft:tnt_minecart", () -> DSL.optionalFields("DisplayState", References.BLOCK_STATE.in(arg0_m2c19f12c6fe0f810))
      );
      return local2_1_m2c19f12c6fe0f810;
   }

   public V1451_3(int arg0_m64e06f0953a4592c, Schema arg1_m64e06f0953a4592c) {
      super(arg0_m64e06f0953a4592c, arg1_m64e06f0953a4592c);
   }
}

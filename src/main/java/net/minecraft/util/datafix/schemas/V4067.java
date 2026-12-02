package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V4067 extends NamespacedSchema {
   public V4067(int arg0_mb6dffa2ab696310c, Schema arg1_mb6dffa2ab696310c) {
      super(arg0_mb6dffa2ab696310c, arg1_mb6dffa2ab696310c);
   }

   private void registerChestBoat(Map<String, Supplier<TypeTemplate>> arg0_m512644a53582461f, String arg1_m512644a53582461f) {
      this.register(
         arg0_m512644a53582461f, arg1_m512644a53582461f, arg0_mb09271d56b658fc8 -> DSL.optionalFields("Items", DSL.list(References.ITEM_STACK.in(this)))
      );
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m89a1c00b83556ecc) {
      Map<String, Supplier<TypeTemplate>> local2_1_m89a1c00b83556ecc = super.registerEntities(arg0_m89a1c00b83556ecc);
      local2_1_m89a1c00b83556ecc.remove("minecraft:boat");
      local2_1_m89a1c00b83556ecc.remove("minecraft:chest_boat");
      this.registerSimple(local2_1_m89a1c00b83556ecc, "minecraft:oak_boat");
      this.registerSimple(local2_1_m89a1c00b83556ecc, "minecraft:spruce_boat");
      this.registerSimple(local2_1_m89a1c00b83556ecc, "minecraft:birch_boat");
      this.registerSimple(local2_1_m89a1c00b83556ecc, "minecraft:jungle_boat");
      this.registerSimple(local2_1_m89a1c00b83556ecc, "minecraft:acacia_boat");
      this.registerSimple(local2_1_m89a1c00b83556ecc, "minecraft:cherry_boat");
      this.registerSimple(local2_1_m89a1c00b83556ecc, "minecraft:dark_oak_boat");
      this.registerSimple(local2_1_m89a1c00b83556ecc, "minecraft:mangrove_boat");
      this.registerSimple(local2_1_m89a1c00b83556ecc, "minecraft:bamboo_raft");
      this.registerChestBoat(local2_1_m89a1c00b83556ecc, "minecraft:oak_chest_boat");
      this.registerChestBoat(local2_1_m89a1c00b83556ecc, "minecraft:spruce_chest_boat");
      this.registerChestBoat(local2_1_m89a1c00b83556ecc, "minecraft:birch_chest_boat");
      this.registerChestBoat(local2_1_m89a1c00b83556ecc, "minecraft:jungle_chest_boat");
      this.registerChestBoat(local2_1_m89a1c00b83556ecc, "minecraft:acacia_chest_boat");
      this.registerChestBoat(local2_1_m89a1c00b83556ecc, "minecraft:cherry_chest_boat");
      this.registerChestBoat(local2_1_m89a1c00b83556ecc, "minecraft:dark_oak_chest_boat");
      this.registerChestBoat(local2_1_m89a1c00b83556ecc, "minecraft:mangrove_chest_boat");
      this.registerChestBoat(local2_1_m89a1c00b83556ecc, "minecraft:bamboo_chest_raft");
      return local2_1_m89a1c00b83556ecc;
   }
}

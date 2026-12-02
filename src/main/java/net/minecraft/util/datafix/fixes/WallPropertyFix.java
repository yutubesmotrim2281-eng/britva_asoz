package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Set;

public class WallPropertyFix extends DataFix {
   private static final Set<String> WALL_BLOCKS = ImmutableSet.of(
      "minecraft:andesite_wall",
      "minecraft:brick_wall",
      "minecraft:cobblestone_wall",
      "minecraft:diorite_wall",
      "minecraft:end_stone_brick_wall",
      "minecraft:granite_wall",
      "minecraft:mossy_cobblestone_wall",
      "minecraft:mossy_stone_brick_wall",
      "minecraft:nether_brick_wall",
      "minecraft:prismarine_wall",
      "minecraft:red_nether_brick_wall",
      "minecraft:red_sandstone_wall",
      "minecraft:sandstone_wall",
      "minecraft:stone_brick_wall"
   );

   public WallPropertyFix(Schema arg0_m1fa2205b46c6b0db, boolean arg1_m1fa2205b46c6b0db) {
      super(arg0_m1fa2205b46c6b0db, arg1_m1fa2205b46c6b0db);
   }

   private static <T> Dynamic<T> upgradeBlockStateTag(Dynamic<T> arg0_m15b7615e068bce83) {
      boolean local1_1_m15b7615e068bce83 = arg0_m15b7615e068bce83.get("Name").asString().result().filter(WALL_BLOCKS::contains).isPresent();
      return !local1_1_m15b7615e068bce83 ? arg0_m15b7615e068bce83 : arg0_m15b7615e068bce83.update("Properties", arg0_m7d680540fc79cbb8 -> {
         Dynamic<?> local1_1_m7d680540fc79cbb8 = fixWallProperty(arg0_m7d680540fc79cbb8, "east");
         local1_1_m7d680540fc79cbb8 = fixWallProperty(local1_1_m7d680540fc79cbb8, "west");
         local1_1_m7d680540fc79cbb8 = fixWallProperty(local1_1_m7d680540fc79cbb8, "north");
         return fixWallProperty(local1_1_m7d680540fc79cbb8, "south");
      });
   }

   @Override
   public TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "WallPropertyFix",
         this.getInputSchema().getType(References.BLOCK_STATE),
         arg0_mce4e589ff56edd62 -> arg0_mce4e589ff56edd62.update(DSL.remainderFinder(), WallPropertyFix::upgradeBlockStateTag)
      );
   }

   private static String mapProperty(String arg0_m2399358d38ccc33c) {
      return "true".equals(arg0_m2399358d38ccc33c) ? "low" : "none";
   }

   private static <T> Dynamic<T> fixWallProperty(Dynamic<T> arg0_me98d26e47ee5e308, String arg1_me98d26e47ee5e308) {
      return arg0_me98d26e47ee5e308.update(
         arg1_me98d26e47ee5e308,
         arg0_m9a25ef1e19149ddd -> DataFixUtils.orElse(
            arg0_m9a25ef1e19149ddd.asString().result().map(WallPropertyFix::mapProperty).map(arg0_m9a25ef1e19149ddd::createString), arg0_m9a25ef1e19149ddd
         )
      );
   }
}

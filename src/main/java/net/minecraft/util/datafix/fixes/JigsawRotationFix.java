package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.Optional;

public class JigsawRotationFix extends DataFix {
   private static final Map<String, String> RENAMES = ImmutableMap.<String, String>builder()
      .put("down", "down_south")
      .put("up", "up_north")
      .put("north", "north_up")
      .put("south", "south_up")
      .put("west", "west_up")
      .put("east", "east_up")
      .build();

   public JigsawRotationFix(Schema arg0_m2485e56214658b4a, boolean arg1_m2485e56214658b4a) {
      super(arg0_m2485e56214658b4a, arg1_m2485e56214658b4a);
   }

   private static Dynamic<?> fix(Dynamic<?> arg0_m183173fda7fcad86) {
      Optional<String> local1_1_m183173fda7fcad86 = arg0_m183173fda7fcad86.get("Name").asString().result();
      return local1_1_m183173fda7fcad86.equals(Optional.of("minecraft:jigsaw"))
         ? arg0_m183173fda7fcad86.update(
            "Properties",
            arg0_m52bdaed714c1d324 -> {
               String local1_1_m52bdaed714c1d324 = arg0_m52bdaed714c1d324.get("facing").asString("north");
               return arg0_m52bdaed714c1d324.remove("facing")
                  .set("orientation", arg0_m52bdaed714c1d324.createString(RENAMES.getOrDefault(local1_1_m52bdaed714c1d324, local1_1_m52bdaed714c1d324)));
            }
         )
         : arg0_m183173fda7fcad86;
   }

   @Override
   protected TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "jigsaw_rotation_fix",
         this.getInputSchema().getType(References.BLOCK_STATE),
         arg0_mecd60826327a7648 -> arg0_mecd60826327a7648.update(DSL.remainderFinder(), JigsawRotationFix::fix)
      );
   }
}

package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.Objects;

public class ChunkStatusFix2 extends DataFix {
   private static final Map<String, String> RENAMES_AND_DOWNGRADES = ImmutableMap.<String, String>builder()
      .put("structure_references", "empty")
      .put("biomes", "empty")
      .put("base", "surface")
      .put("carved", "carvers")
      .put("liquid_carved", "liquid_carvers")
      .put("decorated", "features")
      .put("lighted", "light")
      .put("mobs_spawned", "spawn")
      .put("finalized", "heightmaps")
      .put("fullchunk", "full")
      .build();

   public ChunkStatusFix2(Schema arg0_me1ce8e583212b7f9, boolean arg1_me1ce8e583212b7f9) {
      super(arg0_me1ce8e583212b7f9, arg1_me1ce8e583212b7f9);
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m8b4ea68232e5c678 = this.getInputSchema().getType(References.CHUNK);
      Type<?> local2_2_m8b4ea68232e5c678 = local1_1_m8b4ea68232e5c678.findFieldType("Level");
      OpticFinder<?> local3_3_m8b4ea68232e5c678 = DSL.fieldFinder("Level", local2_2_m8b4ea68232e5c678);
      return this.fixTypeEverywhereTyped(
         "ChunkStatusFix2",
         local1_1_m8b4ea68232e5c678,
         this.getOutputSchema().getType(References.CHUNK),
         arg1_m8910275266df7f4f -> arg1_m8910275266df7f4f.updateTyped(
            local3_3_m8b4ea68232e5c678,
            arg0_mcda019ea5fa8b5e0 -> {
               Dynamic<?> local1_1_mcda019ea5fa8b5e0 = arg0_mcda019ea5fa8b5e0.get(DSL.remainderFinder());
               String local2_2_mcda019ea5fa8b5e0 = local1_1_mcda019ea5fa8b5e0.get("Status").asString("empty");
               String local3_3_mcda019ea5fa8b5e0 = RENAMES_AND_DOWNGRADES.getOrDefault(local2_2_mcda019ea5fa8b5e0, "empty");
               return Objects.equals(local2_2_mcda019ea5fa8b5e0, local3_3_mcda019ea5fa8b5e0)
                  ? arg0_mcda019ea5fa8b5e0
                  : arg0_mcda019ea5fa8b5e0.set(
                     DSL.remainderFinder(), local1_1_mcda019ea5fa8b5e0.set("Status", local1_1_mcda019ea5fa8b5e0.createString(local3_3_mcda019ea5fa8b5e0))
                  );
            }
         )
      );
   }
}

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.SectionPos;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class BlendingDataFix extends DataFix {
   private final String name;
   private static final Set<String> STATUSES_TO_SKIP_BLENDING = Set.of(
      "minecraft:empty", "minecraft:structure_starts", "minecraft:structure_references", "minecraft:biomes"
   );

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m70366e71aafb8ede = this.getOutputSchema().getType(References.CHUNK);
      return this.fixTypeEverywhereTyped(
         this.name,
         local1_1_m70366e71aafb8ede,
         arg0_m01f7a1efe837b1d0 -> arg0_m01f7a1efe837b1d0.update(
            DSL.remainderFinder(), arg0_m8c325b7144045245 -> updateChunkTag(arg0_m8c325b7144045245, arg0_m8c325b7144045245.get("__context"))
         )
      );
   }

   private static Dynamic<?> updateChunkTag(Dynamic<?> arg0_m6e37a8469349e97d, OptionalDynamic<?> arg1_m6e37a8469349e97d) {
      arg0_m6e37a8469349e97d = arg0_m6e37a8469349e97d.remove("blending_data");
      boolean local2_1_m6e37a8469349e97d = "minecraft:overworld".equals(arg1_m6e37a8469349e97d.get("dimension").asString().result().orElse(""));
      Optional<? extends Dynamic<?>> local3_2_m6e37a8469349e97d = arg0_m6e37a8469349e97d.get("Status").result();
      if (local2_1_m6e37a8469349e97d && local3_2_m6e37a8469349e97d.isPresent()) {
         String local4_3_m6e37a8469349e97d = NamespacedSchema.ensureNamespaced(local3_2_m6e37a8469349e97d.get().asString("empty"));
         Optional<? extends Dynamic<?>> local5_4_m6e37a8469349e97d = arg0_m6e37a8469349e97d.get("below_zero_retrogen").result();
         if (!STATUSES_TO_SKIP_BLENDING.contains(local4_3_m6e37a8469349e97d)) {
            arg0_m6e37a8469349e97d = updateBlendingData(arg0_m6e37a8469349e97d, 384, -64);
         } else if (local5_4_m6e37a8469349e97d.isPresent()) {
            Dynamic<?> local6_6_m6e37a8469349e97d = (Dynamic<?>)local5_4_m6e37a8469349e97d.get();
            String local7_7_m6e37a8469349e97d = NamespacedSchema.ensureNamespaced(local6_6_m6e37a8469349e97d.get("target_status").asString("empty"));
            if (!STATUSES_TO_SKIP_BLENDING.contains(local7_7_m6e37a8469349e97d)) {
               arg0_m6e37a8469349e97d = updateBlendingData(arg0_m6e37a8469349e97d, 256, 0);
            }
         }
      }

      return arg0_m6e37a8469349e97d;
   }

   public BlendingDataFix(Schema arg0_m707deeba315f7e6d) {
      super(arg0_m707deeba315f7e6d, false);
      this.name = "Blending Data Fix v" + arg0_m707deeba315f7e6d.getVersionKey();
   }

   private static Dynamic<?> updateBlendingData(Dynamic<?> arg0_mdfb00ac16d1c129d, int arg1_mdfb00ac16d1c129d, int arg2_mdfb00ac16d1c129d) {
      return arg0_mdfb00ac16d1c129d.set(
         "blending_data",
         arg0_mdfb00ac16d1c129d.createMap(
            Map.of(
               arg0_mdfb00ac16d1c129d.createString("min_section"),
               arg0_mdfb00ac16d1c129d.createInt(SectionPos.blockToSectionCoord(arg2_mdfb00ac16d1c129d)),
               arg0_mdfb00ac16d1c129d.createString("max_section"),
               arg0_mdfb00ac16d1c129d.createInt(SectionPos.blockToSectionCoord(arg2_mdfb00ac16d1c129d + arg1_mdfb00ac16d1c129d))
            )
         )
      );
   }
}

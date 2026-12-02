package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;

public class ChunkStructuresTemplateRenameFix extends DataFix {
   private static final ImmutableMap<String, Pair<String, ImmutableMap<String, String>>> RENAMES = ImmutableMap.<String, Pair<String, ImmutableMap<String, String>>>builder()
      .put(
         "EndCity",
         Pair.of(
            "ECP",
            ImmutableMap.<String, String>builder()
               .put("second_floor", "second_floor_1")
               .put("third_floor", "third_floor_1")
               .put("third_floor_c", "third_floor_2")
               .build()
         )
      )
      .put(
         "Mansion",
         Pair.of(
            "WMP",
            ImmutableMap.<String, String>builder()
               .put("carpet_south", "carpet_south_1")
               .put("carpet_west", "carpet_west_1")
               .put("indoors_door", "indoors_door_1")
               .put("indoors_wall", "indoors_wall_1")
               .build()
         )
      )
      .put(
         "Igloo",
         Pair.of(
            "Iglu",
            ImmutableMap.<String, String>builder()
               .put("minecraft:igloo/igloo_bottom", "minecraft:igloo/bottom")
               .put("minecraft:igloo/igloo_middle", "minecraft:igloo/middle")
               .put("minecraft:igloo/igloo_top", "minecraft:igloo/top")
               .build()
         )
      )
      .put(
         "Ocean_Ruin",
         Pair.of(
            "ORP",
            ImmutableMap.<String, String>builder()
               .put("minecraft:ruin/big_ruin1_brick", "minecraft:underwater_ruin/big_brick_1")
               .put("minecraft:ruin/big_ruin2_brick", "minecraft:underwater_ruin/big_brick_2")
               .put("minecraft:ruin/big_ruin3_brick", "minecraft:underwater_ruin/big_brick_3")
               .put("minecraft:ruin/big_ruin8_brick", "minecraft:underwater_ruin/big_brick_8")
               .put("minecraft:ruin/big_ruin1_cracked", "minecraft:underwater_ruin/big_cracked_1")
               .put("minecraft:ruin/big_ruin2_cracked", "minecraft:underwater_ruin/big_cracked_2")
               .put("minecraft:ruin/big_ruin3_cracked", "minecraft:underwater_ruin/big_cracked_3")
               .put("minecraft:ruin/big_ruin8_cracked", "minecraft:underwater_ruin/big_cracked_8")
               .put("minecraft:ruin/big_ruin1_mossy", "minecraft:underwater_ruin/big_mossy_1")
               .put("minecraft:ruin/big_ruin2_mossy", "minecraft:underwater_ruin/big_mossy_2")
               .put("minecraft:ruin/big_ruin3_mossy", "minecraft:underwater_ruin/big_mossy_3")
               .put("minecraft:ruin/big_ruin8_mossy", "minecraft:underwater_ruin/big_mossy_8")
               .put("minecraft:ruin/big_ruin_warm4", "minecraft:underwater_ruin/big_warm_4")
               .put("minecraft:ruin/big_ruin_warm5", "minecraft:underwater_ruin/big_warm_5")
               .put("minecraft:ruin/big_ruin_warm6", "minecraft:underwater_ruin/big_warm_6")
               .put("minecraft:ruin/big_ruin_warm7", "minecraft:underwater_ruin/big_warm_7")
               .put("minecraft:ruin/ruin1_brick", "minecraft:underwater_ruin/brick_1")
               .put("minecraft:ruin/ruin2_brick", "minecraft:underwater_ruin/brick_2")
               .put("minecraft:ruin/ruin3_brick", "minecraft:underwater_ruin/brick_3")
               .put("minecraft:ruin/ruin4_brick", "minecraft:underwater_ruin/brick_4")
               .put("minecraft:ruin/ruin5_brick", "minecraft:underwater_ruin/brick_5")
               .put("minecraft:ruin/ruin6_brick", "minecraft:underwater_ruin/brick_6")
               .put("minecraft:ruin/ruin7_brick", "minecraft:underwater_ruin/brick_7")
               .put("minecraft:ruin/ruin8_brick", "minecraft:underwater_ruin/brick_8")
               .put("minecraft:ruin/ruin1_cracked", "minecraft:underwater_ruin/cracked_1")
               .put("minecraft:ruin/ruin2_cracked", "minecraft:underwater_ruin/cracked_2")
               .put("minecraft:ruin/ruin3_cracked", "minecraft:underwater_ruin/cracked_3")
               .put("minecraft:ruin/ruin4_cracked", "minecraft:underwater_ruin/cracked_4")
               .put("minecraft:ruin/ruin5_cracked", "minecraft:underwater_ruin/cracked_5")
               .put("minecraft:ruin/ruin6_cracked", "minecraft:underwater_ruin/cracked_6")
               .put("minecraft:ruin/ruin7_cracked", "minecraft:underwater_ruin/cracked_7")
               .put("minecraft:ruin/ruin8_cracked", "minecraft:underwater_ruin/cracked_8")
               .put("minecraft:ruin/ruin1_mossy", "minecraft:underwater_ruin/mossy_1")
               .put("minecraft:ruin/ruin2_mossy", "minecraft:underwater_ruin/mossy_2")
               .put("minecraft:ruin/ruin3_mossy", "minecraft:underwater_ruin/mossy_3")
               .put("minecraft:ruin/ruin4_mossy", "minecraft:underwater_ruin/mossy_4")
               .put("minecraft:ruin/ruin5_mossy", "minecraft:underwater_ruin/mossy_5")
               .put("minecraft:ruin/ruin6_mossy", "minecraft:underwater_ruin/mossy_6")
               .put("minecraft:ruin/ruin7_mossy", "minecraft:underwater_ruin/mossy_7")
               .put("minecraft:ruin/ruin8_mossy", "minecraft:underwater_ruin/mossy_8")
               .put("minecraft:ruin/ruin_warm1", "minecraft:underwater_ruin/warm_1")
               .put("minecraft:ruin/ruin_warm2", "minecraft:underwater_ruin/warm_2")
               .put("minecraft:ruin/ruin_warm3", "minecraft:underwater_ruin/warm_3")
               .put("minecraft:ruin/ruin_warm4", "minecraft:underwater_ruin/warm_4")
               .put("minecraft:ruin/ruin_warm5", "minecraft:underwater_ruin/warm_5")
               .put("minecraft:ruin/ruin_warm6", "minecraft:underwater_ruin/warm_6")
               .put("minecraft:ruin/ruin_warm7", "minecraft:underwater_ruin/warm_7")
               .put("minecraft:ruin/ruin_warm8", "minecraft:underwater_ruin/warm_8")
               .put("minecraft:ruin/big_brick_1", "minecraft:underwater_ruin/big_brick_1")
               .put("minecraft:ruin/big_brick_2", "minecraft:underwater_ruin/big_brick_2")
               .put("minecraft:ruin/big_brick_3", "minecraft:underwater_ruin/big_brick_3")
               .put("minecraft:ruin/big_brick_8", "minecraft:underwater_ruin/big_brick_8")
               .put("minecraft:ruin/big_mossy_1", "minecraft:underwater_ruin/big_mossy_1")
               .put("minecraft:ruin/big_mossy_2", "minecraft:underwater_ruin/big_mossy_2")
               .put("minecraft:ruin/big_mossy_3", "minecraft:underwater_ruin/big_mossy_3")
               .put("minecraft:ruin/big_mossy_8", "minecraft:underwater_ruin/big_mossy_8")
               .put("minecraft:ruin/big_cracked_1", "minecraft:underwater_ruin/big_cracked_1")
               .put("minecraft:ruin/big_cracked_2", "minecraft:underwater_ruin/big_cracked_2")
               .put("minecraft:ruin/big_cracked_3", "minecraft:underwater_ruin/big_cracked_3")
               .put("minecraft:ruin/big_cracked_8", "minecraft:underwater_ruin/big_cracked_8")
               .put("minecraft:ruin/big_warm_4", "minecraft:underwater_ruin/big_warm_4")
               .put("minecraft:ruin/big_warm_5", "minecraft:underwater_ruin/big_warm_5")
               .put("minecraft:ruin/big_warm_6", "minecraft:underwater_ruin/big_warm_6")
               .put("minecraft:ruin/big_warm_7", "minecraft:underwater_ruin/big_warm_7")
               .build()
         )
      )
      .build();

   private Dynamic<?> fixTag(Dynamic<?> arg0_m174c568e07432e1b, Dynamic<?> arg1_m174c568e07432e1b) {
      String local3_1_m174c568e07432e1b = arg0_m174c568e07432e1b.get("id").asString("");
      if (RENAMES.containsKey(local3_1_m174c568e07432e1b)) {
         Pair<String, ImmutableMap<String, String>> local4_2_m174c568e07432e1b = RENAMES.get(local3_1_m174c568e07432e1b);
         if (local4_2_m174c568e07432e1b.getFirst().equals(arg1_m174c568e07432e1b.get("id").asString(""))) {
            String local5_3_m174c568e07432e1b = arg1_m174c568e07432e1b.get("Template").asString("");
            arg1_m174c568e07432e1b = arg1_m174c568e07432e1b.set(
               "Template",
               arg1_m174c568e07432e1b.createString(local4_2_m174c568e07432e1b.getSecond().getOrDefault(local5_3_m174c568e07432e1b, local5_3_m174c568e07432e1b))
            );
         }
      }

      return arg1_m174c568e07432e1b;
   }

   public ChunkStructuresTemplateRenameFix(Schema arg0_m1ce1f6e368c57d4a, boolean arg1_m1ce1f6e368c57d4a) {
      super(arg0_m1ce1f6e368c57d4a, arg1_m1ce1f6e368c57d4a);
   }

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_mb50549e367ec9928 = this.getInputSchema().getType(References.STRUCTURE_FEATURE);
      return this.fixTypeEverywhereTyped(
         "ChunkStructuresTemplateRenameFix",
         local1_1_mb50549e367ec9928,
         arg0_m37918dbb1ff7884a -> arg0_m37918dbb1ff7884a.update(DSL.remainderFinder(), this::fixChildren)
      );
   }

   private Dynamic<?> fixChildren(Dynamic<?> arg0_md85140de4ab77160) {
      return arg0_md85140de4ab77160.update(
         "Children",
         arg1_md6161cfaf53b8480 -> arg0_md85140de4ab77160.createList(
            arg1_md6161cfaf53b8480.asStream().map(arg1_m52176efcda2f7f8d -> this.fixTag(arg0_md85140de4ab77160, (Dynamic<?>)arg1_m52176efcda2f7f8d))
         )
      );
   }
}

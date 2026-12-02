package net.minecraft.util.datafix.schemas;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V2832 extends NamespacedSchema {
   @Override
   public void registerTypes(
      Schema arg0_m2576ac19b7de25d5, Map<String, Supplier<TypeTemplate>> arg1_m2576ac19b7de25d5, Map<String, Supplier<TypeTemplate>> arg2_m2576ac19b7de25d5
   ) {
      super.registerTypes(arg0_m2576ac19b7de25d5, arg1_m2576ac19b7de25d5, arg2_m2576ac19b7de25d5);
      arg0_m2576ac19b7de25d5.registerType(
         false,
         References.CHUNK,
         () -> DSL.fields(
            "Level",
            DSL.optionalFields(
               "Entities",
               DSL.list(References.ENTITY_TREE.in(arg0_m2576ac19b7de25d5)),
               "TileEntities",
               DSL.list(DSL.or(References.BLOCK_ENTITY.in(arg0_m2576ac19b7de25d5), DSL.remainder())),
               "TileTicks",
               DSL.list(DSL.fields("i", References.BLOCK_NAME.in(arg0_m2576ac19b7de25d5))),
               "Sections",
               DSL.list(
                  DSL.optionalFields(
                     "biomes",
                     DSL.optionalFields("palette", DSL.list(References.BIOME.in(arg0_m2576ac19b7de25d5))),
                     "block_states",
                     DSL.optionalFields("palette", DSL.list(References.BLOCK_STATE.in(arg0_m2576ac19b7de25d5)))
                  )
               ),
               "Structures",
               DSL.optionalFields("Starts", DSL.compoundList(References.STRUCTURE_FEATURE.in(arg0_m2576ac19b7de25d5)))
            )
         )
      );
      arg0_m2576ac19b7de25d5.registerType(false, References.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST, () -> DSL.constType(namespacedString()));
      arg0_m2576ac19b7de25d5.registerType(
         false,
         References.WORLD_GEN_SETTINGS,
         () -> DSL.fields(
            "dimensions",
            DSL.compoundList(
               DSL.constType(namespacedString()),
               DSL.fields(
                  "generator",
                  DSL.taggedChoiceLazy(
                     "type",
                     DSL.string(),
                     ImmutableMap.of(
                        "minecraft:debug",
                        DSL::remainder,
                        "minecraft:flat",
                        () -> DSL.optionalFields(
                           "settings",
                           DSL.optionalFields(
                              "biome",
                              References.BIOME.in(arg0_m2576ac19b7de25d5),
                              "layers",
                              DSL.list(DSL.optionalFields("block", References.BLOCK_NAME.in(arg0_m2576ac19b7de25d5)))
                           )
                        ),
                        "minecraft:noise",
                        () -> DSL.optionalFields(
                           "biome_source",
                           DSL.taggedChoiceLazy(
                              "type",
                              DSL.string(),
                              ImmutableMap.of(
                                 "minecraft:fixed",
                                 () -> DSL.fields("biome", References.BIOME.in(arg0_m2576ac19b7de25d5)),
                                 "minecraft:multi_noise",
                                 () -> DSL.or(
                                    DSL.fields("preset", References.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST.in(arg0_m2576ac19b7de25d5)),
                                    DSL.list(DSL.fields("biome", References.BIOME.in(arg0_m2576ac19b7de25d5)))
                                 ),
                                 "minecraft:checkerboard",
                                 () -> DSL.fields("biomes", DSL.list(References.BIOME.in(arg0_m2576ac19b7de25d5))),
                                 "minecraft:the_end",
                                 DSL::remainder
                              )
                           ),
                           "settings",
                           DSL.or(
                              DSL.constType(DSL.string()),
                              DSL.optionalFields(
                                 "default_block",
                                 References.BLOCK_NAME.in(arg0_m2576ac19b7de25d5),
                                 "default_fluid",
                                 References.BLOCK_NAME.in(arg0_m2576ac19b7de25d5)
                              )
                           )
                        )
                     )
                  )
               )
            )
         )
      );
   }

   public V2832(int arg0_mf4269daba27b1d3f, Schema arg1_mf4269daba27b1d3f) {
      super(arg0_mf4269daba27b1d3f, arg1_mf4269daba27b1d3f);
   }
}

package net.minecraft.util.datafix.schemas;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V2551 extends NamespacedSchema {
   public V2551(int arg0_me3b7c62a8b1d2194, Schema arg1_me3b7c62a8b1d2194) {
      super(arg0_me3b7c62a8b1d2194, arg1_me3b7c62a8b1d2194);
   }

   @Override
   public void registerTypes(
      Schema arg0_m684c0833b18fbb7c, Map<String, Supplier<TypeTemplate>> arg1_m684c0833b18fbb7c, Map<String, Supplier<TypeTemplate>> arg2_m684c0833b18fbb7c
   ) {
      super.registerTypes(arg0_m684c0833b18fbb7c, arg1_m684c0833b18fbb7c, arg2_m684c0833b18fbb7c);
      arg0_m684c0833b18fbb7c.registerType(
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
                              References.BIOME.in(arg0_m684c0833b18fbb7c),
                              "layers",
                              DSL.list(DSL.optionalFields("block", References.BLOCK_NAME.in(arg0_m684c0833b18fbb7c)))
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
                                 () -> DSL.fields("biome", References.BIOME.in(arg0_m684c0833b18fbb7c)),
                                 "minecraft:multi_noise",
                                 () -> DSL.list(DSL.fields("biome", References.BIOME.in(arg0_m684c0833b18fbb7c))),
                                 "minecraft:checkerboard",
                                 () -> DSL.fields("biomes", DSL.list(References.BIOME.in(arg0_m684c0833b18fbb7c))),
                                 "minecraft:vanilla_layered",
                                 DSL::remainder,
                                 "minecraft:the_end",
                                 DSL::remainder
                              )
                           ),
                           "settings",
                           DSL.or(
                              DSL.constType(DSL.string()),
                              DSL.optionalFields(
                                 "default_block",
                                 References.BLOCK_NAME.in(arg0_m684c0833b18fbb7c),
                                 "default_fluid",
                                 References.BLOCK_NAME.in(arg0_m684c0833b18fbb7c)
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
}

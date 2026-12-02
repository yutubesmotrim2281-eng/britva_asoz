package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.FieldFinder;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.CompoundList.CompoundListType;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.Dynamic;
import java.util.List;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class MissingDimensionFix extends DataFix {
   @Override
   protected TypeRewriteRule makeRule() {
      Schema local1_1_m5a08329c439642e4 = this.getInputSchema();
      Type<?> local2_2_m5a08329c439642e4 = DSL.taggedChoiceType(
         "type",
         DSL.string(),
         ImmutableMap.of(
            "minecraft:debug",
            DSL.remainderType(),
            "minecraft:flat",
            flatType(local1_1_m5a08329c439642e4),
            "minecraft:noise",
            optionalFields(
               "biome_source",
               DSL.taggedChoiceType(
                  "type",
                  DSL.string(),
                  ImmutableMap.of(
                     "minecraft:fixed",
                     fields("biome", local1_1_m5a08329c439642e4.getType(References.BIOME)),
                     "minecraft:multi_noise",
                     DSL.list(fields("biome", local1_1_m5a08329c439642e4.getType(References.BIOME))),
                     "minecraft:checkerboard",
                     fields("biomes", DSL.list(local1_1_m5a08329c439642e4.getType(References.BIOME))),
                     "minecraft:vanilla_layered",
                     DSL.remainderType(),
                     "minecraft:the_end",
                     DSL.remainderType()
                  )
               ),
               "settings",
               DSL.or(
                  DSL.string(),
                  optionalFields(
                     "default_block",
                     local1_1_m5a08329c439642e4.getType(References.BLOCK_NAME),
                     "default_fluid",
                     local1_1_m5a08329c439642e4.getType(References.BLOCK_NAME)
                  )
               )
            )
         )
      );
      CompoundListType<String, ?> local3_3_m5a08329c439642e4 = DSL.compoundList(
         NamespacedSchema.namespacedString(), fields("generator", local2_2_m5a08329c439642e4)
      );
      Type<?> local4_4_m5a08329c439642e4 = DSL.and(local3_3_m5a08329c439642e4, DSL.remainderType());
      Type<?> local5_5_m5a08329c439642e4 = local1_1_m5a08329c439642e4.getType(References.WORLD_GEN_SETTINGS);
      FieldFinder<?> local6_6_m5a08329c439642e4 = new FieldFinder<>("dimensions", local4_4_m5a08329c439642e4);
      if (!local5_5_m5a08329c439642e4.findFieldType("dimensions").equals(local4_4_m5a08329c439642e4)) {
         throw new IllegalStateException();
      }

      OpticFinder<? extends List<? extends Pair<String, ?>>> local7_8_m5a08329c439642e4 = local3_3_m5a08329c439642e4.finder();
      return this.fixTypeEverywhereTyped(
         "MissingDimensionFix",
         local5_5_m5a08329c439642e4,
         arg3_mdfc46b7278007071 -> arg3_mdfc46b7278007071.updateTyped(
            local6_6_m5a08329c439642e4, arg3_m12f6081887ac7348 -> arg3_m12f6081887ac7348.updateTyped(local7_8_m5a08329c439642e4, arg2_m9faf53d9154c2d2f -> {
               if (!(arg2_m9faf53d9154c2d2f.getValue() instanceof List)) {
                  throw new IllegalStateException("List exptected");
               } else if (((List)arg2_m9faf53d9154c2d2f.getValue()).isEmpty()) {
                  Dynamic<?> local4_2_m9faf53d9154c2d2f = arg3_mdfc46b7278007071.get(DSL.remainderFinder());
                  Dynamic<?> local5_3_m9faf53d9154c2d2f = this.recreateSettings(local4_2_m9faf53d9154c2d2f);
                  return DataFixUtils.orElse(
                     local3_3_m5a08329c439642e4.readTyped(local5_3_m9faf53d9154c2d2f).result().map(Pair::getFirst), arg2_m9faf53d9154c2d2f
                  );
               } else {
                  return arg2_m9faf53d9154c2d2f;
               }
            })
         )
      );
   }

   private <T> Dynamic<T> recreateSettings(Dynamic<T> arg0_ma0e85a395e28a612) {
      long local2_1_ma0e85a395e28a612 = arg0_ma0e85a395e28a612.get("seed").asLong(0L);
      return new Dynamic<>(
         arg0_ma0e85a395e28a612.getOps(),
         WorldGenSettingsFix.vanillaLevels(
            arg0_ma0e85a395e28a612, local2_1_ma0e85a395e28a612, WorldGenSettingsFix.defaultOverworld(arg0_ma0e85a395e28a612, local2_1_ma0e85a395e28a612), false
         )
      );
   }

   protected static <A> Type<Pair<Either<A, Unit>, Dynamic<?>>> optionalFields(String arg0_m0fa7a49c7b0ffd3f, Type<A> arg1_m0fa7a49c7b0ffd3f) {
      return DSL.and(DSL.optional(DSL.field(arg0_m0fa7a49c7b0ffd3f, arg1_m0fa7a49c7b0ffd3f)), DSL.remainderType());
   }

   protected static Type<? extends Pair<? extends Either<? extends Pair<? extends Either<?, Unit>, ? extends Pair<? extends Either<? extends List<? extends Pair<? extends Either<?, Unit>, Dynamic<?>>>, Unit>, Dynamic<?>>>, Unit>, Dynamic<?>>> flatType(
      Schema arg0_mc2f2313629ea4c59
   ) {
      return optionalFields(
         "settings",
         optionalFields(
            "biome",
            arg0_mc2f2313629ea4c59.getType(References.BIOME),
            "layers",
            DSL.list(optionalFields("block", arg0_mc2f2313629ea4c59.getType(References.BLOCK_NAME)))
         )
      );
   }

   protected static <A> Type<Pair<A, Dynamic<?>>> fields(String arg0_m5aa8e9e440f34c98, Type<A> arg1_m5aa8e9e440f34c98) {
      return DSL.and(DSL.field(arg0_m5aa8e9e440f34c98, arg1_m5aa8e9e440f34c98), DSL.remainderType());
   }

   protected static <A1, A2> Type<Pair<Either<A1, Unit>, Pair<Either<A2, Unit>, Dynamic<?>>>> optionalFields(
      String arg0_ma0d8b0190c2a9448, Type<A1> arg1_ma0d8b0190c2a9448, String arg2_ma0d8b0190c2a9448, Type<A2> arg3_ma0d8b0190c2a9448
   ) {
      return DSL.and(
         DSL.optional(DSL.field(arg0_ma0d8b0190c2a9448, arg1_ma0d8b0190c2a9448)),
         DSL.optional(DSL.field(arg2_ma0d8b0190c2a9448, arg3_ma0d8b0190c2a9448)),
         DSL.remainderType()
      );
   }

   public MissingDimensionFix(Schema arg0_mda8844193a81ac1d, boolean arg1_mda8844193a81ac1d) {
      super(arg0_mda8844193a81ac1d, arg1_mda8844193a81ac1d);
   }
}

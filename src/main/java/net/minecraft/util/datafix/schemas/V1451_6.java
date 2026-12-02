package net.minecraft.util.datafix.schemas;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.types.templates.Hook.HookFunction;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.datafix.fixes.References;

public class V1451_6 extends NamespacedSchema {
   public static final String SPECIAL_OBJECTIVE_MARKER = "_special";
   protected static final HookFunction UNPACK_OBJECTIVE_ID = new HookFunction() {
      @Override
      public <T> T apply(DynamicOps<T> arg0_m7b39c0f213032062, T arg1_m7b39c0f213032062) {
         Dynamic<T> local3_1_m7b39c0f213032062 = new Dynamic<>(arg0_m7b39c0f213032062, arg1_m7b39c0f213032062);
         return DataFixUtils.orElse(
               local3_1_m7b39c0f213032062.get("CriteriaName")
                  .asString()
                  .result()
                  .map(
                     arg0_m0fd7f8b60ddaa329 -> {
                        int local1_1_m0fd7f8b60ddaa329 = arg0_m0fd7f8b60ddaa329.indexOf(58);
                        if (local1_1_m0fd7f8b60ddaa329 < 0) {
                           return Pair.of("_special", arg0_m0fd7f8b60ddaa329);
                        }

                        try {
                           ResourceLocation local2_3_m0fd7f8b60ddaa329 = ResourceLocation.bySeparator(
                              arg0_m0fd7f8b60ddaa329.substring(0, local1_1_m0fd7f8b60ddaa329), '.'
                           );
                           ResourceLocation local3_4_m0fd7f8b60ddaa329 = ResourceLocation.bySeparator(
                              arg0_m0fd7f8b60ddaa329.substring(local1_1_m0fd7f8b60ddaa329 + 1), '.'
                           );
                           return Pair.of(local2_3_m0fd7f8b60ddaa329.toString(), local3_4_m0fd7f8b60ddaa329.toString());
                        } catch (Exception local2_7_m0fd7f8b60ddaa329) {
                           return Pair.of("_special", arg0_m0fd7f8b60ddaa329);
                        }
                     }
                  )
                  .map(
                     arg1_mf79d01368cc850d1 -> local3_1_m7b39c0f213032062.set(
                        "CriteriaType",
                        local3_1_m7b39c0f213032062.createMap(
                           ImmutableMap.of(
                              local3_1_m7b39c0f213032062.createString("type"),
                              local3_1_m7b39c0f213032062.createString(arg1_mf79d01368cc850d1.getFirst()),
                              local3_1_m7b39c0f213032062.createString("id"),
                              local3_1_m7b39c0f213032062.createString(arg1_mf79d01368cc850d1.getSecond())
                           )
                        )
                     )
                  ),
               local3_1_m7b39c0f213032062
            )
            .getValue();
      }
   };
   protected static final HookFunction REPACK_OBJECTIVE_ID = new HookFunction() {
      @Override
      public <T> T apply(DynamicOps<T> var1, T var2) {
         com.mojang.serialization.Dynamic<T> var3 = new Dynamic<>(var1, var2);
         Optional<Dynamic<T>> var4 = var3.get("CriteriaType")
            .get()
            .result()
            .flatMap(
               var1x -> {
                  Optional<String> var2x = var1x.get("type").asString().result();
                  Optional<String> var3x = var1x.get("id").asString().result();
                  if (var2x.isPresent() && var3x.isPresent()) {
                     String var4x = (String)var2x.get();
                     return var4x.equals("_special")
                        ? Optional.of(var3.createString((String)var3x.get()))
                        : Optional.of(var1x.createString(V1451_6.packNamespacedWithDot(var4x) + ":" + V1451_6.packNamespacedWithDot((String)var3x.get())));
                  } else {
                     return Optional.empty();
                  }
               }
            );
         return DataFixUtils.orElse(var4.map(var1x -> var3.set("CriteriaName", (Dynamic<?>)var1x).remove("CriteriaType")), var3).getValue();
      }
   };

   public static String packNamespacedWithDot(String arg0_m83e4b93c3f013d3c) {
      ResourceLocation local1_1_m83e4b93c3f013d3c = ResourceLocation.tryParse(arg0_m83e4b93c3f013d3c);
      return local1_1_m83e4b93c3f013d3c != null
         ? local1_1_m83e4b93c3f013d3c.getNamespace() + "." + local1_1_m83e4b93c3f013d3c.getPath()
         : arg0_m83e4b93c3f013d3c;
   }

   protected static Map<String, Supplier<TypeTemplate>> createCriterionTypes(Schema arg0_m51b986c7fc9eb637) {
      Supplier<TypeTemplate> local1_1_m51b986c7fc9eb637 = () -> DSL.optionalFields("id", References.ITEM_NAME.in(arg0_m51b986c7fc9eb637));
      Supplier<TypeTemplate> local2_2_m51b986c7fc9eb637 = () -> DSL.optionalFields("id", References.BLOCK_NAME.in(arg0_m51b986c7fc9eb637));
      Supplier<TypeTemplate> local3_3_m51b986c7fc9eb637 = () -> DSL.optionalFields("id", References.ENTITY_NAME.in(arg0_m51b986c7fc9eb637));
      Map<String, Supplier<TypeTemplate>> local4_4_m51b986c7fc9eb637 = Maps.newHashMap();
      local4_4_m51b986c7fc9eb637.put("minecraft:mined", local2_2_m51b986c7fc9eb637);
      local4_4_m51b986c7fc9eb637.put("minecraft:crafted", local1_1_m51b986c7fc9eb637);
      local4_4_m51b986c7fc9eb637.put("minecraft:used", local1_1_m51b986c7fc9eb637);
      local4_4_m51b986c7fc9eb637.put("minecraft:broken", local1_1_m51b986c7fc9eb637);
      local4_4_m51b986c7fc9eb637.put("minecraft:picked_up", local1_1_m51b986c7fc9eb637);
      local4_4_m51b986c7fc9eb637.put("minecraft:dropped", local1_1_m51b986c7fc9eb637);
      local4_4_m51b986c7fc9eb637.put("minecraft:killed", local3_3_m51b986c7fc9eb637);
      local4_4_m51b986c7fc9eb637.put("minecraft:killed_by", local3_3_m51b986c7fc9eb637);
      local4_4_m51b986c7fc9eb637.put("minecraft:custom", () -> DSL.optionalFields("id", DSL.constType(namespacedString())));
      local4_4_m51b986c7fc9eb637.put("_special", () -> DSL.optionalFields("id", DSL.constType(DSL.string())));
      return local4_4_m51b986c7fc9eb637;
   }

   public V1451_6(int arg0_m4b94b8b9e42f791e, Schema arg1_m4b94b8b9e42f791e) {
      super(arg0_m4b94b8b9e42f791e, arg1_m4b94b8b9e42f791e);
   }

   @Override
   public void registerTypes(
      Schema arg0_m19e346edf014c0ab, Map<String, Supplier<TypeTemplate>> arg1_m19e346edf014c0ab, Map<String, Supplier<TypeTemplate>> arg2_m19e346edf014c0ab
   ) {
      super.registerTypes(arg0_m19e346edf014c0ab, arg1_m19e346edf014c0ab, arg2_m19e346edf014c0ab);
      Supplier<TypeTemplate> local4_1_m19e346edf014c0ab = () -> DSL.compoundList(References.ITEM_NAME.in(arg0_m19e346edf014c0ab), DSL.constType(DSL.intType()));
      arg0_m19e346edf014c0ab.registerType(
         false,
         References.STATS,
         () -> DSL.optionalFields(
            "stats",
            DSL.optionalFields(
               Pair.of("minecraft:mined", DSL.compoundList(References.BLOCK_NAME.in(arg0_m19e346edf014c0ab), DSL.constType(DSL.intType()))),
               Pair.of("minecraft:crafted", local4_1_m19e346edf014c0ab.get()),
               Pair.of("minecraft:used", local4_1_m19e346edf014c0ab.get()),
               Pair.of("minecraft:broken", local4_1_m19e346edf014c0ab.get()),
               Pair.of("minecraft:picked_up", local4_1_m19e346edf014c0ab.get()),
               Pair.of("minecraft:dropped", local4_1_m19e346edf014c0ab.get()),
               Pair.of("minecraft:killed", DSL.compoundList(References.ENTITY_NAME.in(arg0_m19e346edf014c0ab), DSL.constType(DSL.intType()))),
               Pair.of("minecraft:killed_by", DSL.compoundList(References.ENTITY_NAME.in(arg0_m19e346edf014c0ab), DSL.constType(DSL.intType()))),
               Pair.of("minecraft:custom", DSL.compoundList(DSL.constType(namespacedString()), DSL.constType(DSL.intType())))
            )
         )
      );
      Map<String, Supplier<TypeTemplate>> local5_2_m19e346edf014c0ab = createCriterionTypes(arg0_m19e346edf014c0ab);
      arg0_m19e346edf014c0ab.registerType(
         false,
         References.OBJECTIVE,
         () -> DSL.hook(
            DSL.optionalFields("CriteriaType", DSL.taggedChoiceLazy("type", DSL.string(), local5_2_m19e346edf014c0ab)),
            UNPACK_OBJECTIVE_ID,
            REPACK_OBJECTIVE_ID
         )
      );
   }
}

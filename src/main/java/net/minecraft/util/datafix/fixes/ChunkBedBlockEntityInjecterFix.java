package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Streams;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List.ListType;
import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ChunkBedBlockEntityInjecterFix extends DataFix {
   private <TE> TypeRewriteRule cap(Type<?> arg0_m8a59df19687669fa, ListType<TE> arg1_m8a59df19687669fa) {
      Type<TE> local3_1_m8a59df19687669fa = arg1_m8a59df19687669fa.getElement();
      OpticFinder<?> local4_2_m8a59df19687669fa = DSL.fieldFinder("Level", arg0_m8a59df19687669fa);
      OpticFinder<List<TE>> local5_3_m8a59df19687669fa = DSL.fieldFinder("TileEntities", arg1_m8a59df19687669fa);
      int local6_4_m8a59df19687669fa = 416;
      return TypeRewriteRule.seq(
         this.<Object, Object>fixTypeEverywhere(
            "InjectBedBlockEntityType",
            (Type)this.getInputSchema().findChoiceType(References.BLOCK_ENTITY),
            (Type)this.getOutputSchema().findChoiceType(References.BLOCK_ENTITY),
            arg0_md6272104c8bf299d -> arg0_m5b51d1172c7cafeb -> arg0_m5b51d1172c7cafeb
         ),
         this.fixTypeEverywhereTyped(
            "BedBlockEntityInjecter",
            this.getOutputSchema().getType(References.CHUNK),
            arg3_m878bba4e9a9ca227 -> {
               Typed<?> local4_1_m878bba4e9a9ca227 = arg3_m878bba4e9a9ca227.getTyped(local4_2_m8a59df19687669fa);
               Dynamic<?> local5_2_m878bba4e9a9ca227 = local4_1_m878bba4e9a9ca227.get(DSL.remainderFinder());
               int local6_3_m878bba4e9a9ca227 = local5_2_m878bba4e9a9ca227.get("xPos").asInt(0);
               int local7_4_m878bba4e9a9ca227 = local5_2_m878bba4e9a9ca227.get("zPos").asInt(0);
               List<TE> local8_5_m878bba4e9a9ca227 = Lists.newArrayList(local4_1_m878bba4e9a9ca227.getOrCreate(local5_3_m8a59df19687669fa));

               for (Dynamic<?> local10_7_m878bba4e9a9ca227 : local5_2_m878bba4e9a9ca227.get("Sections").asList(Function.identity())) {
                  int local11_8_m878bba4e9a9ca227 = local10_7_m878bba4e9a9ca227.get("Y").asInt(0);
                  Streams.mapWithIndex(
                        local10_7_m878bba4e9a9ca227.get("Blocks").asIntStream(),
                        (arg4_mbfac1eeddc2121a9, arg5_mbfac1eeddc2121a9) -> {
                           if (416 == (arg4_mbfac1eeddc2121a9 & 0xFF) << 4) {
                              int local7_1_mbfac1eeddc2121a9 = (int)arg5_mbfac1eeddc2121a9;
                              int local8_2_mbfac1eeddc2121a9 = local7_1_mbfac1eeddc2121a9 & 15;
                              int local9_3_mbfac1eeddc2121a9 = local7_1_mbfac1eeddc2121a9 >> 8 & 15;
                              int local10_4_mbfac1eeddc2121a9 = local7_1_mbfac1eeddc2121a9 >> 4 & 15;
                              Map<Dynamic<?>, Dynamic<?>> local11_5_mbfac1eeddc2121a9 = Maps.newHashMap();
                              local11_5_mbfac1eeddc2121a9.put(
                                 local10_7_m878bba4e9a9ca227.createString("id"), local10_7_m878bba4e9a9ca227.createString("minecraft:bed")
                              );
                              local11_5_mbfac1eeddc2121a9.put(
                                 local10_7_m878bba4e9a9ca227.createString("x"),
                                 local10_7_m878bba4e9a9ca227.createInt(local8_2_mbfac1eeddc2121a9 + (local6_3_m878bba4e9a9ca227 << 4))
                              );
                              local11_5_mbfac1eeddc2121a9.put(
                                 local10_7_m878bba4e9a9ca227.createString("y"),
                                 local10_7_m878bba4e9a9ca227.createInt(local9_3_mbfac1eeddc2121a9 + (local11_8_m878bba4e9a9ca227 << 4))
                              );
                              local11_5_mbfac1eeddc2121a9.put(
                                 local10_7_m878bba4e9a9ca227.createString("z"),
                                 local10_7_m878bba4e9a9ca227.createInt(local10_4_mbfac1eeddc2121a9 + (local7_4_m878bba4e9a9ca227 << 4))
                              );
                              local11_5_mbfac1eeddc2121a9.put(
                                 local10_7_m878bba4e9a9ca227.createString("color"), local10_7_m878bba4e9a9ca227.createShort((short)14)
                              );
                              return local11_5_mbfac1eeddc2121a9;
                           } else {
                              return null;
                           }
                        }
                     )
                     .forEachOrdered(
                        arg3_m4013f75fe3f60607 -> {
                           if (arg3_m4013f75fe3f60607 != null) {
                              local8_5_m878bba4e9a9ca227.add(
                                 local3_1_m8a59df19687669fa.read(
                                       local10_7_m878bba4e9a9ca227.createMap((Map<? extends Dynamic<?>, ? extends Dynamic<?>>)arg3_m4013f75fe3f60607)
                                    )
                                    .result()
                                    .orElseThrow(() -> new IllegalStateException("Could not parse newly created bed block entity."))
                                    .getFirst()
                              );
                           }
                        }
                     );
               }

               return !local8_5_m878bba4e9a9ca227.isEmpty()
                  ? arg3_m878bba4e9a9ca227.set(
                     local4_2_m8a59df19687669fa, local4_1_m878bba4e9a9ca227.set(local5_3_m8a59df19687669fa, local8_5_m878bba4e9a9ca227)
                  )
                  : arg3_m878bba4e9a9ca227;
            }
         )
      );
   }

   public ChunkBedBlockEntityInjecterFix(Schema arg0_m13b2feafc905600e, boolean arg1_m13b2feafc905600e) {
      super(arg0_m13b2feafc905600e, arg1_m13b2feafc905600e);
   }

   @Override
   public TypeRewriteRule makeRule() {
      Type<?> local1_1_m2a953f7964184249 = this.getOutputSchema().getType(References.CHUNK);
      Type<?> local2_2_m2a953f7964184249 = local1_1_m2a953f7964184249.findFieldType("Level");
      if (local2_2_m2a953f7964184249.findFieldType("TileEntities") instanceof ListType<?> local3_3_m2a953f7964184249) {
         return this.cap(local2_2_m2a953f7964184249, local3_3_m2a953f7964184249);
      } else {
         throw new IllegalStateException("Tile entity type is not a list type.");
      }
   }
}

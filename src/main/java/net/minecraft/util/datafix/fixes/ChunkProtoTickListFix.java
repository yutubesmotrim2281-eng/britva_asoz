package net.minecraft.util.datafix.fixes;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List.ListType;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import org.apache.commons.lang3.mutable.MutableInt;

public class ChunkProtoTickListFix extends DataFix {
   private static final int SECTION_WIDTH = 16;
   private static final ImmutableSet<String> ALWAYS_WATERLOGGED = ImmutableSet.of(
      "minecraft:bubble_column", "minecraft:kelp", "minecraft:kelp_plant", "minecraft:seagrass", "minecraft:tall_seagrass"
   );

   private static String getBlock(@Nullable Dynamic<?> arg0_m3f05591beaafc320) {
      return arg0_m3f05591beaafc320 != null ? arg0_m3f05591beaafc320.get("Name").asString("minecraft:air") : "minecraft:air";
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Type<?> local1_1_m4bb1106684285e02 = this.getInputSchema().getType(References.CHUNK);
      OpticFinder<?> local2_2_m4bb1106684285e02 = local1_1_m4bb1106684285e02.findField("Level");
      OpticFinder<?> local3_3_m4bb1106684285e02 = local2_2_m4bb1106684285e02.type().findField("Sections");
      OpticFinder<?> local4_4_m4bb1106684285e02 = ((ListType)local3_3_m4bb1106684285e02.type()).getElement().finder();
      OpticFinder<?> local5_5_m4bb1106684285e02 = local4_4_m4bb1106684285e02.type().findField("block_states");
      OpticFinder<?> local6_6_m4bb1106684285e02 = local4_4_m4bb1106684285e02.type().findField("biomes");
      OpticFinder<?> local7_7_m4bb1106684285e02 = local5_5_m4bb1106684285e02.type().findField("palette");
      OpticFinder<?> local8_8_m4bb1106684285e02 = local2_2_m4bb1106684285e02.type().findField("TileTicks");
      return this.fixTypeEverywhereTyped(
         "ChunkProtoTickListFix",
         local1_1_m4bb1106684285e02,
         arg7_m2948c43254ca2071 -> arg7_m2948c43254ca2071.updateTyped(
            local2_2_m4bb1106684285e02,
            arg6_ma48f27d73349e226 -> {
               arg6_ma48f27d73349e226 = arg6_ma48f27d73349e226.update(
                  DSL.remainderFinder(),
                  arg0_m9b6b17f810b48f68 -> DataFixUtils.orElse(
                     arg0_m9b6b17f810b48f68.get("LiquidTicks")
                        .result()
                        .map(arg1_m8e62490fe14af8f5 -> arg0_m9b6b17f810b48f68.set("fluid_ticks", (Dynamic<?>)arg1_m8e62490fe14af8f5).remove("LiquidTicks")),
                     arg0_m9b6b17f810b48f68
                  )
               );
               Dynamic<?> local8_1_ma48f27d73349e226 = arg6_ma48f27d73349e226.get(DSL.remainderFinder());
               MutableInt local9_2_ma48f27d73349e226 = new MutableInt();
               Int2ObjectMap<Supplier<ChunkProtoTickListFix.PoorMansPalettedContainer>> local10_3_ma48f27d73349e226 = new Int2ObjectArrayMap<>();
               arg6_ma48f27d73349e226.getOptionalTyped(local3_3_m4bb1106684285e02)
                  .ifPresent(
                     arg6_mbf301a7c6535ff65 -> arg6_mbf301a7c6535ff65.getAllTyped(local4_4_m4bb1106684285e02)
                        .forEach(
                           arg5_m2fa3c72d7a0698b3 -> {
                              Dynamic<?> local6_1_m2fa3c72d7a0698b3 = arg5_m2fa3c72d7a0698b3.get(DSL.remainderFinder());
                              int local7_2_m2fa3c72d7a0698b3 = local6_1_m2fa3c72d7a0698b3.get("Y").asInt(Integer.MAX_VALUE);
                              if (local7_2_m2fa3c72d7a0698b3 != Integer.MAX_VALUE) {
                                 if (arg5_m2fa3c72d7a0698b3.getOptionalTyped(local6_6_m4bb1106684285e02).isPresent()) {
                                    local9_2_ma48f27d73349e226.setValue(Math.min(local7_2_m2fa3c72d7a0698b3, local9_2_ma48f27d73349e226.getValue()));
                                 }

                                 arg5_m2fa3c72d7a0698b3.getOptionalTyped(local5_5_m4bb1106684285e02)
                                    .ifPresent(
                                       arg3_m2244cba122a74fcd -> local10_3_ma48f27d73349e226.put(
                                          local7_2_m2fa3c72d7a0698b3,
                                          Suppliers.memoize(
                                             () -> {
                                                List<? extends Dynamic<?>> local2_1_m22fdb4597ba67777 = arg3_m2244cba122a74fcd.getOptionalTyped(
                                                      local7_7_m4bb1106684285e02
                                                   )
                                                   .map(
                                                      arg0_m96e768905fbf8988 -> arg0_m96e768905fbf8988.write()
                                                         .result()
                                                         .map(arg0_m72dc942997b9aa6a -> arg0_m72dc942997b9aa6a.asList(Function.identity()))
                                                         .orElse(Collections.emptyList())
                                                   )
                                                   .orElse(Collections.emptyList());
                                                long[] local3_2_m22fdb4597ba67777 = arg3_m2244cba122a74fcd.get(DSL.remainderFinder())
                                                   .get("data")
                                                   .asLongStream()
                                                   .toArray();
                                                return new ChunkProtoTickListFix.PoorMansPalettedContainer(
                                                   local2_1_m22fdb4597ba67777, local3_2_m22fdb4597ba67777
                                                );
                                             }
                                          )
                                       )
                                    );
                              }
                           }
                        )
                  );
               byte local11_4_ma48f27d73349e226 = local9_2_ma48f27d73349e226.getValue().byteValue();
               arg6_ma48f27d73349e226 = arg6_ma48f27d73349e226.update(
                  DSL.remainderFinder(),
                  arg1_m625be8b651bca757 -> arg1_m625be8b651bca757.update(
                     "yPos", arg1_ma0b43f78b0efc6e5 -> arg1_ma0b43f78b0efc6e5.createByte(local11_4_ma48f27d73349e226)
                  )
               );
               if (!arg6_ma48f27d73349e226.getOptionalTyped(local8_8_m4bb1106684285e02).isPresent()
                  && !local8_1_ma48f27d73349e226.get("fluid_ticks").result().isPresent()) {
                  int local12_5_ma48f27d73349e226 = local8_1_ma48f27d73349e226.get("xPos").asInt(0);
                  int local13_6_ma48f27d73349e226 = local8_1_ma48f27d73349e226.get("zPos").asInt(0);
                  Dynamic<?> local14_7_ma48f27d73349e226 = this.makeTickList(
                     local8_1_ma48f27d73349e226,
                     local10_3_ma48f27d73349e226,
                     local11_4_ma48f27d73349e226,
                     local12_5_ma48f27d73349e226,
                     local13_6_ma48f27d73349e226,
                     "LiquidsToBeTicked",
                     ChunkProtoTickListFix::getLiquid
                  );
                  Dynamic<?> local15_8_ma48f27d73349e226 = this.makeTickList(
                     local8_1_ma48f27d73349e226,
                     local10_3_ma48f27d73349e226,
                     local11_4_ma48f27d73349e226,
                     local12_5_ma48f27d73349e226,
                     local13_6_ma48f27d73349e226,
                     "ToBeTicked",
                     ChunkProtoTickListFix::getBlock
                  );
                  Optional<? extends Pair<? extends Typed<?>, ?>> local16_9_ma48f27d73349e226 = local8_8_m4bb1106684285e02.type()
                     .readTyped(local15_8_ma48f27d73349e226)
                     .result();
                  if (local16_9_ma48f27d73349e226.isPresent()) {
                     arg6_ma48f27d73349e226 = arg6_ma48f27d73349e226.set(local8_8_m4bb1106684285e02, (Typed<?>)local16_9_ma48f27d73349e226.get().getFirst());
                  }

                  return arg6_ma48f27d73349e226.update(
                     DSL.remainderFinder(),
                     arg1_mb8652342e1054fa9 -> arg1_mb8652342e1054fa9.remove("ToBeTicked")
                        .remove("LiquidsToBeTicked")
                        .set("fluid_ticks", local14_7_ma48f27d73349e226)
                  );
               } else {
                  return arg6_ma48f27d73349e226;
               }
            }
         )
      );
   }

   private static String getLiquid(@Nullable Dynamic<?> arg0_m23a9d71cb80fc9a1) {
      if (arg0_m23a9d71cb80fc9a1 == null) {
         return "minecraft:empty";
      } else {
         String local1_2_m23a9d71cb80fc9a1 = arg0_m23a9d71cb80fc9a1.get("Name").asString("");
         if ("minecraft:water".equals(local1_2_m23a9d71cb80fc9a1)) {
            return arg0_m23a9d71cb80fc9a1.get("Properties").get("level").asInt(0) == 0 ? "minecraft:water" : "minecraft:flowing_water";
         } else if ("minecraft:lava".equals(local1_2_m23a9d71cb80fc9a1)) {
            return arg0_m23a9d71cb80fc9a1.get("Properties").get("level").asInt(0) == 0 ? "minecraft:lava" : "minecraft:flowing_lava";
         } else {
            return !ALWAYS_WATERLOGGED.contains(local1_2_m23a9d71cb80fc9a1) && !arg0_m23a9d71cb80fc9a1.get("Properties").get("waterlogged").asBoolean(false)
               ? "minecraft:empty"
               : "minecraft:water";
         }
      }
   }

   public ChunkProtoTickListFix(Schema arg0_m8ab4c6b5e43298c8) {
      super(arg0_m8ab4c6b5e43298c8, false);
   }

   private Dynamic<?> makeTickList(
      Dynamic<?> arg0_m9c42b63a0cc1ac59,
      Int2ObjectMap<Supplier<ChunkProtoTickListFix.PoorMansPalettedContainer>> arg1_m9c42b63a0cc1ac59,
      byte arg2_m9c42b63a0cc1ac59,
      int arg3_m9c42b63a0cc1ac59,
      int arg4_m9c42b63a0cc1ac59,
      String arg5_m9c42b63a0cc1ac59,
      Function<Dynamic<?>, String> arg6_m9c42b63a0cc1ac59
   ) {
      Stream<Dynamic<?>> local8_1_m9c42b63a0cc1ac59 = Stream.empty();
      List<? extends Dynamic<?>> local9_2_m9c42b63a0cc1ac59 = arg0_m9c42b63a0cc1ac59.get(arg5_m9c42b63a0cc1ac59).asList(Function.identity());

      for (int local10_3_m9c42b63a0cc1ac59 = 0; local10_3_m9c42b63a0cc1ac59 < local9_2_m9c42b63a0cc1ac59.size(); local10_3_m9c42b63a0cc1ac59++) {
         int local11_4_m9c42b63a0cc1ac59 = local10_3_m9c42b63a0cc1ac59 + arg2_m9c42b63a0cc1ac59;
         Supplier<ChunkProtoTickListFix.PoorMansPalettedContainer> local12_5_m9c42b63a0cc1ac59 = arg1_m9c42b63a0cc1ac59.get(local11_4_m9c42b63a0cc1ac59);
         Stream<? extends Dynamic<?>> local13_6_m9c42b63a0cc1ac59 = local9_2_m9c42b63a0cc1ac59.get(local10_3_m9c42b63a0cc1ac59)
            .asStream()
            .mapToInt(arg0_m8f7e81ac46276bd5 -> arg0_m8f7e81ac46276bd5.asShort((short)-1))
            .filter(arg0_m567b08d4f6ce593c -> arg0_m567b08d4f6ce593c > 0)
            .mapToObj(
               arg6_m3598d28268cf997b -> this.createTick(
                  arg0_m9c42b63a0cc1ac59,
                  local12_5_m9c42b63a0cc1ac59,
                  arg3_m9c42b63a0cc1ac59,
                  local11_4_m9c42b63a0cc1ac59,
                  arg4_m9c42b63a0cc1ac59,
                  arg6_m3598d28268cf997b,
                  arg6_m9c42b63a0cc1ac59
               )
            );
         local8_1_m9c42b63a0cc1ac59 = Stream.concat(local8_1_m9c42b63a0cc1ac59, local13_6_m9c42b63a0cc1ac59);
      }

      return arg0_m9c42b63a0cc1ac59.createList(local8_1_m9c42b63a0cc1ac59);
   }

   private Dynamic<?> createTick(
      Dynamic<?> arg0_m0645e9f2eedcfe99,
      @Nullable Supplier<ChunkProtoTickListFix.PoorMansPalettedContainer> arg1_m0645e9f2eedcfe99,
      int arg2_m0645e9f2eedcfe99,
      int arg3_m0645e9f2eedcfe99,
      int arg4_m0645e9f2eedcfe99,
      int arg5_m0645e9f2eedcfe99,
      Function<Dynamic<?>, String> arg6_m0645e9f2eedcfe99
   ) {
      int local8_1_m0645e9f2eedcfe99 = arg5_m0645e9f2eedcfe99 & 15;
      int local9_2_m0645e9f2eedcfe99 = arg5_m0645e9f2eedcfe99 >>> 4 & 15;
      int local10_3_m0645e9f2eedcfe99 = arg5_m0645e9f2eedcfe99 >>> 8 & 15;
      String local11_6_m0645e9f2eedcfe99 = arg6_m0645e9f2eedcfe99.apply(
         arg1_m0645e9f2eedcfe99 != null
            ? arg1_m0645e9f2eedcfe99.get().get(local8_1_m0645e9f2eedcfe99, local9_2_m0645e9f2eedcfe99, local10_3_m0645e9f2eedcfe99)
            : null
      );
      return arg0_m0645e9f2eedcfe99.createMap(
         ImmutableMap.<Dynamic<?>, Dynamic<?>>builder()
            .put(arg0_m0645e9f2eedcfe99.createString("i"), arg0_m0645e9f2eedcfe99.createString(local11_6_m0645e9f2eedcfe99))
            .put(arg0_m0645e9f2eedcfe99.createString("x"), arg0_m0645e9f2eedcfe99.createInt(arg2_m0645e9f2eedcfe99 * 16 + local8_1_m0645e9f2eedcfe99))
            .put(arg0_m0645e9f2eedcfe99.createString("y"), arg0_m0645e9f2eedcfe99.createInt(arg3_m0645e9f2eedcfe99 * 16 + local9_2_m0645e9f2eedcfe99))
            .put(arg0_m0645e9f2eedcfe99.createString("z"), arg0_m0645e9f2eedcfe99.createInt(arg4_m0645e9f2eedcfe99 * 16 + local10_3_m0645e9f2eedcfe99))
            .put(arg0_m0645e9f2eedcfe99.createString("t"), arg0_m0645e9f2eedcfe99.createInt(0))
            .put(arg0_m0645e9f2eedcfe99.createString("p"), arg0_m0645e9f2eedcfe99.createInt(0))
            .build()
      );
   }

   public static final class PoorMansPalettedContainer {
      private static final long SIZE_BITS = 4L;
      private final List<? extends Dynamic<?>> palette;
      private final long[] data;
      private final int bits;
      private final long mask;
      private final int valuesPerLong;

      private int getIndex(int arg0_me1aa200752366493, int arg1_me1aa200752366493, int arg2_me1aa200752366493) {
         return (arg1_me1aa200752366493 << 4 | arg2_me1aa200752366493) << 4 | arg0_me1aa200752366493;
      }

      public long[] data() {
         return this.data;
      }

      @Nullable
      public Dynamic<?> get(int arg0_m0319a09ff312bf26, int arg1_m0319a09ff312bf26, int arg2_m0319a09ff312bf26) {
         int local4_1_m0319a09ff312bf26 = this.palette.size();
         if (local4_1_m0319a09ff312bf26 < 1) {
            return null;
         } else if (local4_1_m0319a09ff312bf26 == 1) {
            return (Dynamic<?>)this.palette.get(0);
         } else {
            int local5_4_m0319a09ff312bf26 = this.getIndex(arg0_m0319a09ff312bf26, arg1_m0319a09ff312bf26, arg2_m0319a09ff312bf26);
            int local6_5_m0319a09ff312bf26 = local5_4_m0319a09ff312bf26 / this.valuesPerLong;
            if (local6_5_m0319a09ff312bf26 >= 0 && local6_5_m0319a09ff312bf26 < this.data.length) {
               long local7_6_m0319a09ff312bf26 = this.data[local6_5_m0319a09ff312bf26];
               int local9_7_m0319a09ff312bf26 = (local5_4_m0319a09ff312bf26 - local6_5_m0319a09ff312bf26 * this.valuesPerLong) * this.bits;
               int local10_8_m0319a09ff312bf26 = (int)(local7_6_m0319a09ff312bf26 >> local9_7_m0319a09ff312bf26 & this.mask);
               return (Dynamic<?>)(local10_8_m0319a09ff312bf26 >= 0 && local10_8_m0319a09ff312bf26 < local4_1_m0319a09ff312bf26
                  ? this.palette.get(local10_8_m0319a09ff312bf26)
                  : null);
            } else {
               return null;
            }
         }
      }

      public PoorMansPalettedContainer(List<? extends Dynamic<?>> arg0_m95fe5a4120a360f6, long[] arg1_m95fe5a4120a360f6) {
         this.palette = arg0_m95fe5a4120a360f6;
         this.data = arg1_m95fe5a4120a360f6;
         this.bits = Math.max(4, ChunkHeightAndBiomeFix.ceillog2(arg0_m95fe5a4120a360f6.size()));
         this.mask = (1L << this.bits) - 1L;
         this.valuesPerLong = (char)(64 / this.bits);
      }

      public List<? extends Dynamic<?>> palette() {
         return this.palette;
      }
   }
}

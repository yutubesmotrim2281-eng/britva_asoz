package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ChunkToProtochunkFix extends DataFix {
   private static final int NUM_SECTIONS = 16;

   private static <T> Dynamic<T> fixChunkData(Dynamic<T> arg0_medb97c2fe1d65051) {
      boolean local1_1_medb97c2fe1d65051 = arg0_medb97c2fe1d65051.get("TerrainPopulated").asBoolean(false);
      boolean local2_5_medb97c2fe1d65051 = arg0_medb97c2fe1d65051.get("LightPopulated").asNumber().result().isEmpty()
         || arg0_medb97c2fe1d65051.get("LightPopulated").asBoolean(false);
      String local3_6_medb97c2fe1d65051;
      if (local1_1_medb97c2fe1d65051) {
         if (local2_5_medb97c2fe1d65051) {
            local3_6_medb97c2fe1d65051 = "mobs_spawned";
         } else {
            local3_6_medb97c2fe1d65051 = "decorated";
         }
      } else {
         local3_6_medb97c2fe1d65051 = "carved";
      }

      return repackTicks(repackBiomes(arg0_medb97c2fe1d65051))
         .set("Status", arg0_medb97c2fe1d65051.createString(local3_6_medb97c2fe1d65051))
         .set("hasLegacyStructureData", arg0_medb97c2fe1d65051.createBoolean(true));
   }

   private static <T> Dynamic<T> repackBiomes(Dynamic<T> arg0_m39d7e451ad059271) {
      return arg0_m39d7e451ad059271.update(
         "Biomes", arg1_madddd02250a8fe27 -> DataFixUtils.orElse(arg1_madddd02250a8fe27.asByteBufferOpt().result().map(arg1_mb13ff205f177e1f4 -> {
            int[] local2_1_mb13ff205f177e1f4 = new int[256];

            for (int local3_2_mb13ff205f177e1f4 = 0; local3_2_mb13ff205f177e1f4 < local2_1_mb13ff205f177e1f4.length; local3_2_mb13ff205f177e1f4++) {
               if (local3_2_mb13ff205f177e1f4 < arg1_mb13ff205f177e1f4.capacity()) {
                  local2_1_mb13ff205f177e1f4[local3_2_mb13ff205f177e1f4] = arg1_mb13ff205f177e1f4.get(local3_2_mb13ff205f177e1f4) & 255;
               }
            }

            return arg0_m39d7e451ad059271.createIntList(Arrays.stream(local2_1_mb13ff205f177e1f4));
         }), arg1_madddd02250a8fe27)
      );
   }

   @Override
   public TypeRewriteRule makeRule() {
      return this.writeFixAndRead(
         "ChunkToProtoChunkFix",
         this.getInputSchema().getType(References.CHUNK),
         this.getOutputSchema().getType(References.CHUNK),
         arg0_m9fc46f156e957c49 -> arg0_m9fc46f156e957c49.update("Level", ChunkToProtochunkFix::fixChunkData)
      );
   }

   private static short packOffsetCoordinates(int arg0_mbe6a0e7d1c6ed4d6, int arg1_mbe6a0e7d1c6ed4d6, int arg2_mbe6a0e7d1c6ed4d6) {
      return (short)(arg0_mbe6a0e7d1c6ed4d6 & 15 | (arg1_mbe6a0e7d1c6ed4d6 & 15) << 4 | (arg2_mbe6a0e7d1c6ed4d6 & 15) << 8);
   }

   private static <T> Dynamic<T> repackTicks(Dynamic<T> arg0_m81b784707282e4d9) {
      return DataFixUtils.orElse(
         arg0_m81b784707282e4d9.get("TileTicks")
            .asStreamOpt()
            .result()
            .map(
               arg1_mab8afd7abcf2dfb8 -> {
                  List<ShortList> local2_1_mab8afd7abcf2dfb8 = IntStream.range(0, 16)
                     .mapToObj(arg0_m8d07a74a090dc276 -> new ShortArrayList())
                     .collect(Collectors.toList());
                  arg1_mab8afd7abcf2dfb8.forEach(arg1_m7f2d0c3d474f2319 -> {
                     int local2_1_m7f2d0c3d474f2319 = arg1_m7f2d0c3d474f2319.get("x").asInt(0);
                     int local3_2_m7f2d0c3d474f2319 = arg1_m7f2d0c3d474f2319.get("y").asInt(0);
                     int local4_3_m7f2d0c3d474f2319 = arg1_m7f2d0c3d474f2319.get("z").asInt(0);
                     short local5_4_m7f2d0c3d474f2319 = packOffsetCoordinates(
                        local2_1_m7f2d0c3d474f2319, local3_2_m7f2d0c3d474f2319, local4_3_m7f2d0c3d474f2319
                     );
                     local2_1_mab8afd7abcf2dfb8.get(local3_2_m7f2d0c3d474f2319 >> 4).add(local5_4_m7f2d0c3d474f2319);
                  });
                  return arg0_m81b784707282e4d9.remove("TileTicks")
                     .set(
                        "ToBeTicked",
                        arg0_m81b784707282e4d9.createList(
                           local2_1_mab8afd7abcf2dfb8.stream()
                              .map(
                                 arg1_mb0e6f49b400d3a1e -> arg0_m81b784707282e4d9.createList(
                                    arg1_mb0e6f49b400d3a1e.intStream()
                                       .mapToObj(arg1_mec1f43f189f82ae8 -> arg0_m81b784707282e4d9.createShort((short)arg1_mec1f43f189f82ae8))
                                 )
                              )
                        )
                     );
               }
            ),
         arg0_m81b784707282e4d9
      );
   }

   public ChunkToProtochunkFix(Schema arg0_mb42472421742e548, boolean arg1_mb42472421742e548) {
      super(arg0_mb42472421742e548, arg1_mb42472421742e548);
   }
}

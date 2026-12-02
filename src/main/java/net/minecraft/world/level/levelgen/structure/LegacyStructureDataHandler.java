package net.minecraft.world.level.levelgen.structure;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.DimensionDataStorage;

public class LegacyStructureDataHandler {
   private static final Map<String, String> CURRENT_TO_LEGACY_MAP = Util.make(Maps.newHashMap(), arg0_m490ce93f0bb630f1 -> {
      arg0_m490ce93f0bb630f1.put("Village", "Village");
      arg0_m490ce93f0bb630f1.put("Mineshaft", "Mineshaft");
      arg0_m490ce93f0bb630f1.put("Mansion", "Mansion");
      arg0_m490ce93f0bb630f1.put("Igloo", "Temple");
      arg0_m490ce93f0bb630f1.put("Desert_Pyramid", "Temple");
      arg0_m490ce93f0bb630f1.put("Jungle_Pyramid", "Temple");
      arg0_m490ce93f0bb630f1.put("Swamp_Hut", "Temple");
      arg0_m490ce93f0bb630f1.put("Stronghold", "Stronghold");
      arg0_m490ce93f0bb630f1.put("Monument", "Monument");
      arg0_m490ce93f0bb630f1.put("Fortress", "Fortress");
      arg0_m490ce93f0bb630f1.put("EndCity", "EndCity");
   });
   private static final Map<String, String> LEGACY_TO_CURRENT_MAP = Util.make(Maps.newHashMap(), arg0_maa8aad8b8db6a6e1 -> {
      arg0_maa8aad8b8db6a6e1.put("Iglu", "Igloo");
      arg0_maa8aad8b8db6a6e1.put("TeDP", "Desert_Pyramid");
      arg0_maa8aad8b8db6a6e1.put("TeJP", "Jungle_Pyramid");
      arg0_maa8aad8b8db6a6e1.put("TeSH", "Swamp_Hut");
   });
   private static final Set<String> OLD_STRUCTURE_REGISTRY_KEYS = Set.of(
      "pillager_outpost",
      "mineshaft",
      "mansion",
      "jungle_pyramid",
      "desert_pyramid",
      "igloo",
      "ruined_portal",
      "shipwreck",
      "swamp_hut",
      "stronghold",
      "monument",
      "ocean_ruin",
      "fortress",
      "endcity",
      "buried_treasure",
      "village",
      "nether_fossil",
      "bastion_remnant"
   );
   private final boolean hasLegacyData;
   private final Map<String, Long2ObjectMap<CompoundTag>> dataMap = Maps.newHashMap();
   private final Map<String, StructureFeatureIndexSavedData> indexMap = Maps.newHashMap();
   private final List<String> legacyKeys;
   private final List<String> currentKeys;

   private boolean isUnhandledStructureStart(int arg0_m00a8987bd37659ae, int arg1_m00a8987bd37659ae) {
      if (!this.hasLegacyData) {
         return false;
      }

      for (String local4_3_m00a8987bd37659ae : this.currentKeys) {
         if (this.dataMap.get(local4_3_m00a8987bd37659ae) != null
            && this.indexMap
               .get(CURRENT_TO_LEGACY_MAP.get(local4_3_m00a8987bd37659ae))
               .hasUnhandledIndex(ChunkPos.asLong(arg0_m00a8987bd37659ae, arg1_m00a8987bd37659ae))) {
            return true;
         }
      }

      return false;
   }

   private void populateCaches(@Nullable DimensionDataStorage arg0_ma80ff580bda98fe7) {
      if (arg0_ma80ff580bda98fe7 != null) {
         java.util.Iterator<java.lang.String> var2 = this.legacyKeys.iterator();

         while (true) {
            String local3_2_ma80ff580bda98fe7;
            CompoundTag local4_3_ma80ff580bda98fe7;
            while (true) {
               if (!var2.hasNext()) {
                  return;
               }

               local3_2_ma80ff580bda98fe7 = (String)var2.next();
               local4_3_ma80ff580bda98fe7 = new CompoundTag();

               try {
                  local4_3_ma80ff580bda98fe7 = arg0_ma80ff580bda98fe7.readTagFromDisk(
                        local3_2_ma80ff580bda98fe7, DataFixTypes.SAVED_DATA_STRUCTURE_FEATURE_INDICES, 1493
                     )
                     .getCompound("data")
                     .getCompound("Features");
                  if (local4_3_ma80ff580bda98fe7.isEmpty()) {
                     continue;
                  }
               } catch (IOException var13) {
               }
               break;
            }

            for (String local6_9_ma80ff580bda98fe7 : local4_3_ma80ff580bda98fe7.getAllKeys()) {
               CompoundTag local7_10_ma80ff580bda98fe7 = local4_3_ma80ff580bda98fe7.getCompound(local6_9_ma80ff580bda98fe7);
               long local8_11_ma80ff580bda98fe7 = ChunkPos.asLong(local7_10_ma80ff580bda98fe7.getInt("ChunkX"), local7_10_ma80ff580bda98fe7.getInt("ChunkZ"));
               ListTag local10_12_ma80ff580bda98fe7 = local7_10_ma80ff580bda98fe7.getList("Children", 10);
               if (!local10_12_ma80ff580bda98fe7.isEmpty()) {
                  String local11_13_ma80ff580bda98fe7 = local10_12_ma80ff580bda98fe7.getCompound(0).getString("id");
                  String local12_14_ma80ff580bda98fe7 = LEGACY_TO_CURRENT_MAP.get(local11_13_ma80ff580bda98fe7);
                  if (local12_14_ma80ff580bda98fe7 != null) {
                     local7_10_ma80ff580bda98fe7.putString("id", local12_14_ma80ff580bda98fe7);
                  }
               }

               String local11_16_ma80ff580bda98fe7 = local7_10_ma80ff580bda98fe7.getString("id");
               this.dataMap
                  .computeIfAbsent(local11_16_ma80ff580bda98fe7, arg0_m613602059531c20b -> new Long2ObjectOpenHashMap<>())
                  .put(local8_11_ma80ff580bda98fe7, local7_10_ma80ff580bda98fe7);
            }

            String local5_19_ma80ff580bda98fe7 = local3_2_ma80ff580bda98fe7 + "_index";
            StructureFeatureIndexSavedData local6_20_ma80ff580bda98fe7 = arg0_ma80ff580bda98fe7.computeIfAbsent(
               StructureFeatureIndexSavedData.factory(), local5_19_ma80ff580bda98fe7
            );
            if (local6_20_ma80ff580bda98fe7.getAll().isEmpty()) {
               StructureFeatureIndexSavedData local7_21_ma80ff580bda98fe7 = new StructureFeatureIndexSavedData();
               this.indexMap.put(local3_2_ma80ff580bda98fe7, local7_21_ma80ff580bda98fe7);

               for (String local9_23_ma80ff580bda98fe7 : local4_3_ma80ff580bda98fe7.getAllKeys()) {
                  CompoundTag local10_24_ma80ff580bda98fe7 = local4_3_ma80ff580bda98fe7.getCompound(local9_23_ma80ff580bda98fe7);
                  local7_21_ma80ff580bda98fe7.addIndex(
                     ChunkPos.asLong(local10_24_ma80ff580bda98fe7.getInt("ChunkX"), local10_24_ma80ff580bda98fe7.getInt("ChunkZ"))
                  );
               }
            } else {
               this.indexMap.put(local3_2_ma80ff580bda98fe7, local6_20_ma80ff580bda98fe7);
            }
         }
      }
   }

   public static LegacyStructureDataHandler getLegacyStructureHandler(
      ResourceKey<Level> arg0_me8d716849b0df635, @Nullable DimensionDataStorage arg1_me8d716849b0df635
   ) {
      if (arg0_me8d716849b0df635 == Level.OVERWORLD) {
         return new LegacyStructureDataHandler(
            arg1_me8d716849b0df635,
            ImmutableList.of("Monument", "Stronghold", "Village", "Mineshaft", "Temple", "Mansion"),
            ImmutableList.of("Village", "Mineshaft", "Mansion", "Igloo", "Desert_Pyramid", "Jungle_Pyramid", "Swamp_Hut", "Stronghold", "Monument")
         );
      } else if (arg0_me8d716849b0df635 == Level.NETHER) {
         List<String> local2_2_me8d716849b0df635 = ImmutableList.of("Fortress");
         return new LegacyStructureDataHandler(arg1_me8d716849b0df635, local2_2_me8d716849b0df635, local2_2_me8d716849b0df635);
      } else if (arg0_me8d716849b0df635 == Level.END) {
         List<String> local2_4_me8d716849b0df635 = ImmutableList.of("EndCity");
         return new LegacyStructureDataHandler(arg1_me8d716849b0df635, local2_4_me8d716849b0df635, local2_4_me8d716849b0df635);
      } else {
         throw new RuntimeException(String.format(Locale.ROOT, "Unknown dimension type : %s", arg0_me8d716849b0df635));
      }
   }

   public void removeIndex(long arg0_mab150a7f5bebc51c) {
      for (String local4_2_mab150a7f5bebc51c : this.legacyKeys) {
         StructureFeatureIndexSavedData local5_3_mab150a7f5bebc51c = this.indexMap.get(local4_2_mab150a7f5bebc51c);
         if (local5_3_mab150a7f5bebc51c != null && local5_3_mab150a7f5bebc51c.hasUnhandledIndex(arg0_mab150a7f5bebc51c)) {
            local5_3_mab150a7f5bebc51c.removeIndex(arg0_mab150a7f5bebc51c);
         }
      }
   }

   public LegacyStructureDataHandler(
      @Nullable DimensionDataStorage arg0_mbb7d359994abf05d, List<String> arg1_mbb7d359994abf05d, List<String> arg2_mbb7d359994abf05d
   ) {
      this.legacyKeys = arg1_mbb7d359994abf05d;
      this.currentKeys = arg2_mbb7d359994abf05d;
      this.populateCaches(arg0_mbb7d359994abf05d);
      boolean local4_1_mbb7d359994abf05d = false;

      for (String local6_3_mbb7d359994abf05d : this.currentKeys) {
         local4_1_mbb7d359994abf05d |= this.dataMap.get(local6_3_mbb7d359994abf05d) != null;
      }

      this.hasLegacyData = local4_1_mbb7d359994abf05d;
   }

   public CompoundTag updateFromLegacy(CompoundTag arg0_maee5a3b4401aaf51) {
      CompoundTag local2_1_maee5a3b4401aaf51 = arg0_maee5a3b4401aaf51.getCompound("Level");
      ChunkPos local3_2_maee5a3b4401aaf51 = new ChunkPos(local2_1_maee5a3b4401aaf51.getInt("xPos"), local2_1_maee5a3b4401aaf51.getInt("zPos"));
      if (this.isUnhandledStructureStart(local3_2_maee5a3b4401aaf51.x, local3_2_maee5a3b4401aaf51.z)) {
         arg0_maee5a3b4401aaf51 = this.updateStructureStart(arg0_maee5a3b4401aaf51, local3_2_maee5a3b4401aaf51);
      }

      CompoundTag local4_4_maee5a3b4401aaf51 = local2_1_maee5a3b4401aaf51.getCompound("Structures");
      CompoundTag local5_5_maee5a3b4401aaf51 = local4_4_maee5a3b4401aaf51.getCompound("References");

      for (String local7_7_maee5a3b4401aaf51 : this.currentKeys) {
         boolean local8_8_maee5a3b4401aaf51 = OLD_STRUCTURE_REGISTRY_KEYS.contains(local7_7_maee5a3b4401aaf51.toLowerCase(Locale.ROOT));
         if (!local5_5_maee5a3b4401aaf51.contains(local7_7_maee5a3b4401aaf51, 12) && local8_8_maee5a3b4401aaf51) {
            int local9_9_maee5a3b4401aaf51 = 8;
            LongList local10_10_maee5a3b4401aaf51 = new LongArrayList();

            for (int local11_11_maee5a3b4401aaf51 = local3_2_maee5a3b4401aaf51.x - 8;
               local11_11_maee5a3b4401aaf51 <= local3_2_maee5a3b4401aaf51.x + 8;
               local11_11_maee5a3b4401aaf51++
            ) {
               for (int local12_12_maee5a3b4401aaf51 = local3_2_maee5a3b4401aaf51.z - 8;
                  local12_12_maee5a3b4401aaf51 <= local3_2_maee5a3b4401aaf51.z + 8;
                  local12_12_maee5a3b4401aaf51++
               ) {
                  if (this.hasLegacyStart(local11_11_maee5a3b4401aaf51, local12_12_maee5a3b4401aaf51, local7_7_maee5a3b4401aaf51)) {
                     local10_10_maee5a3b4401aaf51.add(ChunkPos.asLong(local11_11_maee5a3b4401aaf51, local12_12_maee5a3b4401aaf51));
                  }
               }
            }

            local5_5_maee5a3b4401aaf51.putLongArray(local7_7_maee5a3b4401aaf51, local10_10_maee5a3b4401aaf51);
         }
      }

      local4_4_maee5a3b4401aaf51.put("References", local5_5_maee5a3b4401aaf51);
      local2_1_maee5a3b4401aaf51.put("Structures", local4_4_maee5a3b4401aaf51);
      arg0_maee5a3b4401aaf51.put("Level", local2_1_maee5a3b4401aaf51);
      return arg0_maee5a3b4401aaf51;
   }

   private CompoundTag updateStructureStart(CompoundTag arg0_m2cbcf5afb80f0120, ChunkPos arg1_m2cbcf5afb80f0120) {
      CompoundTag local3_1_m2cbcf5afb80f0120 = arg0_m2cbcf5afb80f0120.getCompound("Level");
      CompoundTag local4_2_m2cbcf5afb80f0120 = local3_1_m2cbcf5afb80f0120.getCompound("Structures");
      CompoundTag local5_3_m2cbcf5afb80f0120 = local4_2_m2cbcf5afb80f0120.getCompound("Starts");

      for (String local7_5_m2cbcf5afb80f0120 : this.currentKeys) {
         Long2ObjectMap<CompoundTag> local8_6_m2cbcf5afb80f0120 = this.dataMap.get(local7_5_m2cbcf5afb80f0120);
         if (local8_6_m2cbcf5afb80f0120 != null) {
            long local9_7_m2cbcf5afb80f0120 = arg1_m2cbcf5afb80f0120.toLong();
            if (this.indexMap.get(CURRENT_TO_LEGACY_MAP.get(local7_5_m2cbcf5afb80f0120)).hasUnhandledIndex(local9_7_m2cbcf5afb80f0120)) {
               CompoundTag local11_8_m2cbcf5afb80f0120 = local8_6_m2cbcf5afb80f0120.get(local9_7_m2cbcf5afb80f0120);
               if (local11_8_m2cbcf5afb80f0120 != null) {
                  local5_3_m2cbcf5afb80f0120.put(local7_5_m2cbcf5afb80f0120, local11_8_m2cbcf5afb80f0120);
               }
            }
         }
      }

      local4_2_m2cbcf5afb80f0120.put("Starts", local5_3_m2cbcf5afb80f0120);
      local3_1_m2cbcf5afb80f0120.put("Structures", local4_2_m2cbcf5afb80f0120);
      arg0_m2cbcf5afb80f0120.put("Level", local3_1_m2cbcf5afb80f0120);
      return arg0_m2cbcf5afb80f0120;
   }

   private boolean hasLegacyStart(int arg0_m8320b4ea0ab3003b, int arg1_m8320b4ea0ab3003b, String arg2_m8320b4ea0ab3003b) {
      return !this.hasLegacyData
         ? false
         : this.dataMap.get(arg2_m8320b4ea0ab3003b) != null
            && this.indexMap
               .get(CURRENT_TO_LEGACY_MAP.get(arg2_m8320b4ea0ab3003b))
               .hasStartIndex(ChunkPos.asLong(arg0_m8320b4ea0ab3003b, arg1_m8320b4ea0ab3003b));
   }
}

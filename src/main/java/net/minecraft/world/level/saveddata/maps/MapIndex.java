package net.minecraft.world.level.saveddata.maps;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

public class MapIndex extends SavedData {
   public static final String FILE_NAME = "idcounts";
   private final Object2IntMap<String> usedAuxIds = new Object2IntOpenHashMap<>();

   public static MapIndex load(CompoundTag arg0_m401e938cc2e7f715, HolderLookup.Provider arg1_m401e938cc2e7f715) {
      MapIndex local2_1_m401e938cc2e7f715 = new MapIndex();

      for (String local4_3_m401e938cc2e7f715 : arg0_m401e938cc2e7f715.getAllKeys()) {
         if (arg0_m401e938cc2e7f715.contains(local4_3_m401e938cc2e7f715, 99)) {
            local2_1_m401e938cc2e7f715.usedAuxIds.put(local4_3_m401e938cc2e7f715, arg0_m401e938cc2e7f715.getInt(local4_3_m401e938cc2e7f715));
         }
      }

      return local2_1_m401e938cc2e7f715;
   }

   @Override
   public CompoundTag save(CompoundTag arg0_mab80c1dfc9c377b7, HolderLookup.Provider arg1_mab80c1dfc9c377b7) {
      for (Entry<String> local4_2_mab80c1dfc9c377b7 : this.usedAuxIds.object2IntEntrySet()) {
         arg0_mab80c1dfc9c377b7.putInt(local4_2_mab80c1dfc9c377b7.getKey(), local4_2_mab80c1dfc9c377b7.getIntValue());
      }

      return arg0_mab80c1dfc9c377b7;
   }

   public static SavedData.Factory<MapIndex> factory() {
      return new SavedData.Factory<>(MapIndex::new, MapIndex::load, DataFixTypes.SAVED_DATA_MAP_INDEX);
   }

   public MapIndex() {
      this.usedAuxIds.defaultReturnValue(-1);
   }

   public MapId getFreeAuxValueForMap() {
      int local1_1_mfd918666b4291ca3 = this.usedAuxIds.getInt("map") + 1;
      this.usedAuxIds.put("map", local1_1_mfd918666b4291ca3);
      this.setDirty();
      return new MapId(local1_1_mfd918666b4291ca3);
   }
}

package net.minecraft.world.level.levelgen.structure;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

public class StructureFeatureIndexSavedData extends SavedData {
   private static final String TAG_REMAINING_INDEXES = "Remaining";
   private static final String TAG_All_INDEXES = "All";
   private final LongSet all;
   private final LongSet remaining;

   public LongSet getAll() {
      return this.all;
   }

   private StructureFeatureIndexSavedData(LongSet arg0_m82878c7ee56cf5bc, LongSet arg1_m82878c7ee56cf5bc) {
      this.all = arg0_m82878c7ee56cf5bc;
      this.remaining = arg1_m82878c7ee56cf5bc;
   }

   @Override
   public CompoundTag save(CompoundTag arg0_m6b013cb79ae0fdc0, HolderLookup.Provider arg1_m6b013cb79ae0fdc0) {
      arg0_m6b013cb79ae0fdc0.putLongArray("All", this.all.toLongArray());
      arg0_m6b013cb79ae0fdc0.putLongArray("Remaining", this.remaining.toLongArray());
      return arg0_m6b013cb79ae0fdc0;
   }

   public static StructureFeatureIndexSavedData load(CompoundTag arg0_m0a77e7cbe5ad82fe, HolderLookup.Provider arg1_m0a77e7cbe5ad82fe) {
      return new StructureFeatureIndexSavedData(
         new LongOpenHashSet(arg0_m0a77e7cbe5ad82fe.getLongArray("All")), new LongOpenHashSet(arg0_m0a77e7cbe5ad82fe.getLongArray("Remaining"))
      );
   }

   public static SavedData.Factory<StructureFeatureIndexSavedData> factory() {
      return new SavedData.Factory<>(
         StructureFeatureIndexSavedData::new, StructureFeatureIndexSavedData::load, DataFixTypes.SAVED_DATA_STRUCTURE_FEATURE_INDICES
      );
   }

   public void addIndex(long arg0_m5114657733951f42) {
      this.all.add(arg0_m5114657733951f42);
      this.remaining.add(arg0_m5114657733951f42);
      this.setDirty();
   }

   public StructureFeatureIndexSavedData() {
      this(new LongOpenHashSet(), new LongOpenHashSet());
   }

   public boolean hasStartIndex(long arg0_mca5b8da281698144) {
      return this.all.contains(arg0_mca5b8da281698144);
   }

   public void removeIndex(long arg0_md44244fce91236bc) {
      if (this.remaining.remove(arg0_md44244fce91236bc)) {
         this.setDirty();
      }
   }

   public boolean hasUnhandledIndex(long arg0_ma256b694eee395c7) {
      return this.remaining.contains(arg0_ma256b694eee395c7);
   }
}

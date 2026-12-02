package net.minecraft.world.level.saveddata;

import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.DataFixTypes;

public abstract class SavedData {
   private boolean dirty;

   public void setDirty() {
      this.setDirty(true);
   }

   public boolean isDirty() {
      return this.dirty;
   }

   public abstract CompoundTag save(CompoundTag var1, HolderLookup.Provider var2);

   public void setDirty(boolean arg0_m93a8abc886882ae5) {
      this.dirty = arg0_m93a8abc886882ae5;
   }

   public CompoundTag save(HolderLookup.Provider arg0_m3adecaab259f2e03) {
      CompoundTag local2_1_m3adecaab259f2e03 = new CompoundTag();
      local2_1_m3adecaab259f2e03.put("data", this.save(new CompoundTag(), arg0_m3adecaab259f2e03));
      NbtUtils.addCurrentDataVersion(local2_1_m3adecaab259f2e03);
      this.setDirty(false);
      return local2_1_m3adecaab259f2e03;
   }

   public record Factory<T extends SavedData>(Supplier<T> constructor, BiFunction<CompoundTag, HolderLookup.Provider, T> deserializer, DataFixTypes type) {
   }
}

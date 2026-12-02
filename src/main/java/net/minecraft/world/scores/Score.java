package net.minecraft.world.scores;

import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.NumberFormatTypes;

public class Score implements ReadOnlyScoreInfo {
   private static final String TAG_SCORE = "Score";
   private static final String TAG_LOCKED = "Locked";
   private static final String TAG_DISPLAY = "display";
   private static final String TAG_FORMAT = "format";
   private int value;
   private boolean locked = true;
   @Nullable
   private Component display;
   @Nullable
   private NumberFormat numberFormat;

   public CompoundTag write(HolderLookup.Provider arg0_m7c6fd80b3fed9232) {
      CompoundTag local2_1_m7c6fd80b3fed9232 = new CompoundTag();
      local2_1_m7c6fd80b3fed9232.putInt("Score", this.value);
      local2_1_m7c6fd80b3fed9232.putBoolean("Locked", this.locked);
      if (this.display != null) {
         local2_1_m7c6fd80b3fed9232.putString("display", Component.Serializer.toJson(this.display, arg0_m7c6fd80b3fed9232));
      }

      if (this.numberFormat != null) {
         NumberFormatTypes.CODEC
            .encodeStart(arg0_m7c6fd80b3fed9232.createSerializationContext(NbtOps.INSTANCE), this.numberFormat)
            .ifSuccess(arg1_m497ab2830badbe8a -> local2_1_m7c6fd80b3fed9232.put("format", arg1_m497ab2830badbe8a));
      }

      return local2_1_m7c6fd80b3fed9232;
   }

   public static Score read(CompoundTag arg0_ma889e89b33ec3954, HolderLookup.Provider arg1_ma889e89b33ec3954) {
      Score local2_1_ma889e89b33ec3954 = new Score();
      local2_1_ma889e89b33ec3954.value = arg0_ma889e89b33ec3954.getInt("Score");
      local2_1_ma889e89b33ec3954.locked = arg0_ma889e89b33ec3954.getBoolean("Locked");
      if (arg0_ma889e89b33ec3954.contains("display", 8)) {
         local2_1_ma889e89b33ec3954.display = Component.Serializer.fromJson(arg0_ma889e89b33ec3954.getString("display"), arg1_ma889e89b33ec3954);
      }

      if (arg0_ma889e89b33ec3954.contains("format", 10)) {
         NumberFormatTypes.CODEC
            .parse(arg1_ma889e89b33ec3954.createSerializationContext(NbtOps.INSTANCE), arg0_ma889e89b33ec3954.get("format"))
            .ifSuccess(arg1_m42900180709eb8b8 -> local2_1_ma889e89b33ec3954.numberFormat = arg1_m42900180709eb8b8);
      }

      return local2_1_ma889e89b33ec3954;
   }

   public void value(int arg0_m070d36c8cf23b2b5) {
      this.value = arg0_m070d36c8cf23b2b5;
   }

   public void setLocked(boolean arg0_m66181743273c3f2e) {
      this.locked = arg0_m66181743273c3f2e;
   }

   @Override
   public int value() {
      return this.value;
   }

   public void numberFormat(@Nullable NumberFormat arg0_me6b77d3c417cc9c4) {
      this.numberFormat = arg0_me6b77d3c417cc9c4;
   }

   @Override
   public boolean isLocked() {
      return this.locked;
   }

   @Nullable
   public Component display() {
      return this.display;
   }

   @Nullable
   @Override
   public NumberFormat numberFormat() {
      return this.numberFormat;
   }

   public void display(@Nullable Component arg0_m503468c19bd997c5) {
      this.display = arg0_m503468c19bd997c5;
   }
}

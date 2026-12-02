package net.minecraft.world.level.chunk.storage;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.BitSet;

public class RegionBitmap {
   private final BitSet used = new BitSet();

   public void force(int arg0_m3930dd0c77423c40, int arg1_m3930dd0c77423c40) {
      this.used.set(arg0_m3930dd0c77423c40, arg0_m3930dd0c77423c40 + arg1_m3930dd0c77423c40);
   }

   public void free(int arg0_m542c07275802cc19, int arg1_m542c07275802cc19) {
      this.used.clear(arg0_m542c07275802cc19, arg0_m542c07275802cc19 + arg1_m542c07275802cc19);
   }

   public int allocate(int arg0_m3f14ed44994822cb) {
      int local2_1_m3f14ed44994822cb = 0;

      while (true) {
         int local3_2_m3f14ed44994822cb = this.used.nextClearBit(local2_1_m3f14ed44994822cb);
         int local4_3_m3f14ed44994822cb = this.used.nextSetBit(local3_2_m3f14ed44994822cb);
         if (local4_3_m3f14ed44994822cb == -1 || local4_3_m3f14ed44994822cb - local3_2_m3f14ed44994822cb >= arg0_m3f14ed44994822cb) {
            this.force(local3_2_m3f14ed44994822cb, arg0_m3f14ed44994822cb);
            return local3_2_m3f14ed44994822cb;
         }

         local2_1_m3f14ed44994822cb = local4_3_m3f14ed44994822cb;
      }
   }

   @VisibleForTesting
   public IntSet getUsed() {
      return this.used.stream().collect(IntArraySet::new, IntCollection::add, IntCollection::addAll);
   }
}

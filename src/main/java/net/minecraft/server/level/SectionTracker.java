package net.minecraft.server.level;

import net.minecraft.core.SectionPos;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;

public abstract class SectionTracker extends DynamicGraphMinFixedPoint {
   @Override
   protected int getComputedLevel(long arg0_mcdb52fb5aea4826e, long arg1_mcdb52fb5aea4826e, int arg2_mcdb52fb5aea4826e) {
      int local6_1_mcdb52fb5aea4826e = arg2_mcdb52fb5aea4826e;

      for (int local7_2_mcdb52fb5aea4826e = -1; local7_2_mcdb52fb5aea4826e <= 1; local7_2_mcdb52fb5aea4826e++) {
         for (int local8_3_mcdb52fb5aea4826e = -1; local8_3_mcdb52fb5aea4826e <= 1; local8_3_mcdb52fb5aea4826e++) {
            for (int local9_4_mcdb52fb5aea4826e = -1; local9_4_mcdb52fb5aea4826e <= 1; local9_4_mcdb52fb5aea4826e++) {
               long local10_5_mcdb52fb5aea4826e = SectionPos.offset(
                  arg0_mcdb52fb5aea4826e, local7_2_mcdb52fb5aea4826e, local8_3_mcdb52fb5aea4826e, local9_4_mcdb52fb5aea4826e
               );
               if (local10_5_mcdb52fb5aea4826e == arg0_mcdb52fb5aea4826e) {
                  local10_5_mcdb52fb5aea4826e = Long.MAX_VALUE;
               }

               if (local10_5_mcdb52fb5aea4826e != arg1_mcdb52fb5aea4826e) {
                  int local12_7_mcdb52fb5aea4826e = this.computeLevelFromNeighbor(
                     local10_5_mcdb52fb5aea4826e, arg0_mcdb52fb5aea4826e, this.getLevel(local10_5_mcdb52fb5aea4826e)
                  );
                  if (local6_1_mcdb52fb5aea4826e > local12_7_mcdb52fb5aea4826e) {
                     local6_1_mcdb52fb5aea4826e = local12_7_mcdb52fb5aea4826e;
                  }

                  if (local6_1_mcdb52fb5aea4826e == 0) {
                     return local6_1_mcdb52fb5aea4826e;
                  }
               }
            }
         }
      }

      return local6_1_mcdb52fb5aea4826e;
   }

   public void update(long arg0_me58cfd8d962421f8, int arg1_me58cfd8d962421f8, boolean arg2_me58cfd8d962421f8) {
      this.checkEdge(Long.MAX_VALUE, arg0_me58cfd8d962421f8, arg1_me58cfd8d962421f8, arg2_me58cfd8d962421f8);
   }

   @Override
   protected void checkNeighborsAfterUpdate(long arg0_m0383c0eb812eecd8, int arg1_m0383c0eb812eecd8, boolean arg2_m0383c0eb812eecd8) {
      if (!arg2_m0383c0eb812eecd8 || arg1_m0383c0eb812eecd8 < this.levelCount - 2) {
         for (int local5_2_m0383c0eb812eecd8 = -1; local5_2_m0383c0eb812eecd8 <= 1; local5_2_m0383c0eb812eecd8++) {
            for (int local6_3_m0383c0eb812eecd8 = -1; local6_3_m0383c0eb812eecd8 <= 1; local6_3_m0383c0eb812eecd8++) {
               for (int local7_4_m0383c0eb812eecd8 = -1; local7_4_m0383c0eb812eecd8 <= 1; local7_4_m0383c0eb812eecd8++) {
                  long local8_5_m0383c0eb812eecd8 = SectionPos.offset(
                     arg0_m0383c0eb812eecd8, local5_2_m0383c0eb812eecd8, local6_3_m0383c0eb812eecd8, local7_4_m0383c0eb812eecd8
                  );
                  if (local8_5_m0383c0eb812eecd8 != arg0_m0383c0eb812eecd8) {
                     this.checkNeighbor(arg0_m0383c0eb812eecd8, local8_5_m0383c0eb812eecd8, arg1_m0383c0eb812eecd8, arg2_m0383c0eb812eecd8);
                  }
               }
            }
         }
      }
   }

   @Override
   protected int computeLevelFromNeighbor(long arg0_m6835bf887db19e6c, long arg1_m6835bf887db19e6c, int arg2_m6835bf887db19e6c) {
      return this.isSource(arg0_m6835bf887db19e6c) ? this.getLevelFromSource(arg1_m6835bf887db19e6c) : arg2_m6835bf887db19e6c + 1;
   }

   protected SectionTracker(int arg0_me62ff92692816627, int arg1_me62ff92692816627, int arg2_me62ff92692816627) {
      super(arg0_me62ff92692816627, arg1_me62ff92692816627, arg2_me62ff92692816627);
   }

   protected abstract int getLevelFromSource(long var1);
}

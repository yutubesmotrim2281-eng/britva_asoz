package baritone.utils.pathing;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;

public final class BlockedPlacements {
   public static final long DEFAULT_TTL_MS = 3000L;
   private final Long2LongOpenHashMap expiry = new Long2LongOpenHashMap();
   private volatile boolean any;

   private synchronized boolean isBlockedSlow(int arg0_mfa5ebab2233b0a01, int arg1_mfa5ebab2233b0a01, int arg2_mfa5ebab2233b0a01) {
      long local4_1_mfa5ebab2233b0a01 = BlockPos.asLong(arg0_mfa5ebab2233b0a01, arg1_mfa5ebab2233b0a01, arg2_mfa5ebab2233b0a01);
      long local6_2_mfa5ebab2233b0a01 = this.expiry.get(local4_1_mfa5ebab2233b0a01);
      if (local6_2_mfa5ebab2233b0a01 == 0L) {
         return false;
      }

      if (System.currentTimeMillis() > local6_2_mfa5ebab2233b0a01) {
         this.expiry.remove(local4_1_mfa5ebab2233b0a01);
         if (this.expiry.isEmpty()) {
            this.any = false;
         }

         return false;
      } else {
         return true;
      }
   }

   public synchronized void block(int arg0_m27073f219a527031, int arg1_m27073f219a527031, int arg2_m27073f219a527031, long arg3_m27073f219a527031) {
      this.expiry
         .put(BlockPos.asLong(arg0_m27073f219a527031, arg1_m27073f219a527031, arg2_m27073f219a527031), System.currentTimeMillis() + arg3_m27073f219a527031);
      this.any = true;
   }

   public synchronized void clear() {
      this.expiry.clear();
      this.any = false;
   }

   public void block(BlockPos arg0_m1530c374cc806191) {
      this.block(arg0_m1530c374cc806191.getX(), arg0_m1530c374cc806191.getY(), arg0_m1530c374cc806191.getZ(), 3000L);
   }

   public boolean isBlocked(int arg0_m13740e148564143e, int arg1_m13740e148564143e, int arg2_m13740e148564143e) {
      return this.any && this.isBlockedSlow(arg0_m13740e148564143e, arg1_m13740e148564143e, arg2_m13740e148564143e);
   }
}

package baritone.api.utils;

import javax.annotation.Nonnull;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;

public final class BetterBlockPos extends BlockPos {
   private static final int NUM_X_BITS = 26;
   private static final int NUM_Z_BITS = 26;
   private static final int NUM_Y_BITS = 12;
   private static final int Y_SHIFT = 26;
   private static final int X_SHIFT = 38;
   private static final long X_MASK = 67108863L;
   private static final long Y_MASK = 4095L;
   private static final long Z_MASK = 67108863L;
   public static final BetterBlockPos ORIGIN = new BetterBlockPos(0, 0, 0);
   public final int x;
   public final int y;
   public final int z;

   public BetterBlockPos south(int arg0_mf4c729267fd60b54) {
      return arg0_mf4c729267fd60b54 == 0 ? this : new BetterBlockPos(this.x, this.y, this.z + arg0_mf4c729267fd60b54);
   }

   @Nonnull
   @Override
   public String toString() {
      return String.format(
         "BetterBlockPos{x=%s,y=%s,z=%s}", SettingsUtil.maybeCensor(this.x), SettingsUtil.maybeCensor(this.y), SettingsUtil.maybeCensor(this.z)
      );
   }

   public static long longHash(int arg0_m93a37cfd84e04ab0, int arg1_m93a37cfd84e04ab0, int arg2_m93a37cfd84e04ab0) {
      long local3_1_m93a37cfd84e04ab0 = 3241L;
      local3_1_m93a37cfd84e04ab0 = 3457689L * local3_1_m93a37cfd84e04ab0 + arg0_m93a37cfd84e04ab0;
      local3_1_m93a37cfd84e04ab0 = 8734625L * local3_1_m93a37cfd84e04ab0 + arg1_m93a37cfd84e04ab0;
      return 2873465L * local3_1_m93a37cfd84e04ab0 + arg2_m93a37cfd84e04ab0;
   }

   public BetterBlockPos west() {
      return new BetterBlockPos(this.x - 1, this.y, this.z);
   }

   public BetterBlockPos west(int arg0_m8cec8ddcb319b4d0) {
      return arg0_m8cec8ddcb319b4d0 == 0 ? this : new BetterBlockPos(this.x - arg0_m8cec8ddcb319b4d0, this.y, this.z);
   }

   public BetterBlockPos south() {
      return new BetterBlockPos(this.x, this.y, this.z + 1);
   }

   public BetterBlockPos below(int arg0_m650ef52b28afcd3d) {
      return arg0_m650ef52b28afcd3d == 0 ? this : new BetterBlockPos(this.x, this.y - arg0_m650ef52b28afcd3d, this.z);
   }

   public BetterBlockPos east() {
      return new BetterBlockPos(this.x + 1, this.y, this.z);
   }

   public BetterBlockPos east(int arg0_mce176078e72ff6be) {
      return arg0_mce176078e72ff6be == 0 ? this : new BetterBlockPos(this.x + arg0_mce176078e72ff6be, this.y, this.z);
   }

   public BetterBlockPos(BlockPos arg0_m85661a7f90c9e4a6) {
      this(arg0_m85661a7f90c9e4a6.getX(), arg0_m85661a7f90c9e4a6.getY(), arg0_m85661a7f90c9e4a6.getZ());
   }

   public BetterBlockPos relative(Direction arg0_ma0bdf76732f2d63d, int arg1_ma0bdf76732f2d63d) {
      if (arg1_ma0bdf76732f2d63d == 0) {
         return this;
      }

      Vec3i local3_2_ma0bdf76732f2d63d = arg0_ma0bdf76732f2d63d.getUnitVec3i();
      return new BetterBlockPos(
         this.x + local3_2_ma0bdf76732f2d63d.getX() * arg1_ma0bdf76732f2d63d,
         this.y + local3_2_ma0bdf76732f2d63d.getY() * arg1_ma0bdf76732f2d63d,
         this.z + local3_2_ma0bdf76732f2d63d.getZ() * arg1_ma0bdf76732f2d63d
      );
   }

   public BetterBlockPos north(int arg0_m256e7db5316781e9) {
      return arg0_m256e7db5316781e9 == 0 ? this : new BetterBlockPos(this.x, this.y, this.z - arg0_m256e7db5316781e9);
   }

   @Override
   public int hashCode() {
      return (int)longHash(this.x, this.y, this.z);
   }

   @Override
   public boolean equals(Object arg0_md165c401140334b2) {
      if (arg0_md165c401140334b2 == null) {
         return false;
      } else if (arg0_md165c401140334b2 instanceof BetterBlockPos local2_2_md165c401140334b2) {
         return local2_2_md165c401140334b2.x == this.x && local2_2_md165c401140334b2.y == this.y && local2_2_md165c401140334b2.z == this.z;
      } else {
         BlockPos local2_6_md165c401140334b2 = (BlockPos)arg0_md165c401140334b2;
         return local2_6_md165c401140334b2.getX() == this.x && local2_6_md165c401140334b2.getY() == this.y && local2_6_md165c401140334b2.getZ() == this.z;
      }
   }

   public BetterBlockPos below() {
      return new BetterBlockPos(this.x, this.y - 1, this.z);
   }

   public BetterBlockPos(int arg0_m951a8611d65a597d, int arg1_m951a8611d65a597d, int arg2_m951a8611d65a597d) {
      super(arg0_m951a8611d65a597d, arg1_m951a8611d65a597d, arg2_m951a8611d65a597d);
      this.x = arg0_m951a8611d65a597d;
      this.y = arg1_m951a8611d65a597d;
      this.z = arg2_m951a8611d65a597d;
   }

   public static BetterBlockPos deserializeFromLong(long arg0_m639beb9c1eb98915) {
      int local2_1_m639beb9c1eb98915 = (int)(arg0_m639beb9c1eb98915 << 0 >> 38);
      int local3_2_m639beb9c1eb98915 = (int)(arg0_m639beb9c1eb98915 << 26 >> 52);
      int local4_3_m639beb9c1eb98915 = (int)(arg0_m639beb9c1eb98915 << 38 >> 38);
      return new BetterBlockPos(local2_1_m639beb9c1eb98915, local3_2_m639beb9c1eb98915, local4_3_m639beb9c1eb98915);
   }

   public BetterBlockPos above() {
      return new BetterBlockPos(this.x, this.y + 1, this.z);
   }

   public BetterBlockPos relative(Direction arg0_m54d6972d2878e6de) {
      Vec3i local2_1_m54d6972d2878e6de = arg0_m54d6972d2878e6de.getUnitVec3i();
      return new BetterBlockPos(
         this.x + local2_1_m54d6972d2878e6de.getX(), this.y + local2_1_m54d6972d2878e6de.getY(), this.z + local2_1_m54d6972d2878e6de.getZ()
      );
   }

   public BetterBlockPos north() {
      return new BetterBlockPos(this.x, this.y, this.z - 1);
   }

   public double distanceSq(BetterBlockPos arg0_m47dde4a0af74dfd2) {
      double local2_1_m47dde4a0af74dfd2 = (double)this.x - arg0_m47dde4a0af74dfd2.x;
      double local4_2_m47dde4a0af74dfd2 = (double)this.y - arg0_m47dde4a0af74dfd2.y;
      double local6_3_m47dde4a0af74dfd2 = (double)this.z - arg0_m47dde4a0af74dfd2.z;
      return local2_1_m47dde4a0af74dfd2 * local2_1_m47dde4a0af74dfd2
         + local4_2_m47dde4a0af74dfd2 * local4_2_m47dde4a0af74dfd2
         + local6_3_m47dde4a0af74dfd2 * local6_3_m47dde4a0af74dfd2;
   }

   public static BetterBlockPos from(BlockPos arg0_m80c16f60447d3d7c) {
      return arg0_m80c16f60447d3d7c == null ? null : new BetterBlockPos(arg0_m80c16f60447d3d7c);
   }

   public BetterBlockPos above(int arg0_meb57a8a06a2155e6) {
      return arg0_meb57a8a06a2155e6 == 0 ? this : new BetterBlockPos(this.x, this.y + arg0_meb57a8a06a2155e6, this.z);
   }

   public static long serializeToLong(int arg0_mf077800466c734f9, int arg1_mf077800466c734f9, int arg2_mf077800466c734f9) {
      return (arg0_mf077800466c734f9 & 67108863L) << 38 | (arg1_mf077800466c734f9 & 4095L) << 26 | arg2_mf077800466c734f9 & 67108863L;
   }

   public double distanceTo(BetterBlockPos arg0_mc6f4c41ff3207d5c) {
      double local2_1_mc6f4c41ff3207d5c = (double)this.x - arg0_mc6f4c41ff3207d5c.x;
      double local4_2_mc6f4c41ff3207d5c = (double)this.y - arg0_mc6f4c41ff3207d5c.y;
      double local6_3_mc6f4c41ff3207d5c = (double)this.z - arg0_mc6f4c41ff3207d5c.z;
      return Math.sqrt(
         local2_1_mc6f4c41ff3207d5c * local2_1_mc6f4c41ff3207d5c
            + local4_2_mc6f4c41ff3207d5c * local4_2_mc6f4c41ff3207d5c
            + local6_3_mc6f4c41ff3207d5c * local6_3_mc6f4c41ff3207d5c
      );
   }

   public BetterBlockPos(double arg0_m861a4a27ceb8cce1, double arg1_m861a4a27ceb8cce1, double arg2_m861a4a27ceb8cce1) {
      this(Mth.floor(arg0_m861a4a27ceb8cce1), Mth.floor(arg1_m861a4a27ceb8cce1), Mth.floor(arg2_m861a4a27ceb8cce1));
   }

   public static long longHash(BetterBlockPos arg0_m75ffa45f47d809ef) {
      return longHash(arg0_m75ffa45f47d809ef.x, arg0_m75ffa45f47d809ef.y, arg0_m75ffa45f47d809ef.z);
   }
}

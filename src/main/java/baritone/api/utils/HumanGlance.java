package baritone.api.utils;

import java.util.Random;

public final class HumanGlance {
   public static final float OFFSET = 45.0F;
   private final Random rand;
   private final int gapMin;
   private final int gapSpan;
   private final int lenMin;
   private final int lenSpan;
   private long nextAt;
   private long until = -1L;
   private float side;
   private float pitch;

   public boolean active() {
      return this.until >= 0L;
   }

   public HumanGlance copy(long arg0_m3a6ea163830315d2) {
      HumanGlance local3_1_m3a6ea163830315d2 = new HumanGlance(this);
      local3_1_m3a6ea163830315d2.rand.setSeed(arg0_m3a6ea163830315d2);
      return local3_1_m3a6ea163830315d2;
   }

   public HumanGlance(long arg0_ma017ca392f37bc37) {
      this.rand = new Random(arg0_ma017ca392f37bc37);
      this.gapMin = 30 + this.rand.nextInt(16);
      this.gapSpan = 20 + this.rand.nextInt(30);
      this.lenMin = 5 + this.rand.nextInt(3);
      this.lenSpan = 4 + this.rand.nextInt(4);
      this.nextAt = this.gapMin / 2 + this.rand.nextInt(this.gapMin);
   }

   public float[] step(
      long arg0_m9704c05289b6f9aa,
      float arg1_m9704c05289b6f9aa,
      boolean arg2_m9704c05289b6f9aa,
      boolean arg3_m9704c05289b6f9aa,
      float arg4_m9704c05289b6f9aa,
      float arg5_m9704c05289b6f9aa
   ) {
      if (this.until >= 0L) {
         if (arg3_m9704c05289b6f9aa && arg0_m9704c05289b6f9aa < this.until) {
            return new float[]{arg1_m9704c05289b6f9aa + this.side * 45.0F, this.pitch};
         }

         this.cancel(arg0_m9704c05289b6f9aa);
         return null;
      } else if (arg2_m9704c05289b6f9aa && arg3_m9704c05289b6f9aa && arg0_m9704c05289b6f9aa >= this.nextAt && !Float.isNaN(arg4_m9704c05289b6f9aa)) {
         float local8_6_m9704c05289b6f9aa = MoveGeom.wrapDegrees(arg4_m9704c05289b6f9aa - arg1_m9704c05289b6f9aa);
         if (!(Math.abs(local8_6_m9704c05289b6f9aa) < 25.0F) && !(Math.abs(local8_6_m9704c05289b6f9aa) > 135.0F)) {
            this.side = Math.signum(local8_6_m9704c05289b6f9aa);
            this.pitch = Math.max(-40.0F, Math.min(20.0F, arg5_m9704c05289b6f9aa));
            this.until = arg0_m9704c05289b6f9aa + this.lenMin + this.rand.nextInt(this.lenSpan + 1);
            return new float[]{arg1_m9704c05289b6f9aa + this.side * 45.0F, this.pitch};
         } else {
            this.nextAt = arg0_m9704c05289b6f9aa + 4L;
            return null;
         }
      } else {
         return null;
      }
   }

   public void cancel(long arg0_m9e98ddd92eac0155) {
      if (this.until >= 0L) {
         this.until = -1L;
         this.nextAt = arg0_m9e98ddd92eac0155 + this.gapMin + this.rand.nextInt(this.gapSpan + 1);
      }
   }

   private HumanGlance(HumanGlance arg0_mefefd1339f9dbd27) {
      this.rand = new Random();
      this.gapMin = arg0_mefefd1339f9dbd27.gapMin;
      this.gapSpan = arg0_mefefd1339f9dbd27.gapSpan;
      this.lenMin = arg0_mefefd1339f9dbd27.lenMin;
      this.lenSpan = arg0_mefefd1339f9dbd27.lenSpan;
      this.nextAt = arg0_mefefd1339f9dbd27.nextAt;
      this.until = arg0_mefefd1339f9dbd27.until;
      this.side = arg0_mefefd1339f9dbd27.side;
      this.pitch = arg0_mefefd1339f9dbd27.pitch;
   }

   public float side() {
      return this.side;
   }
}

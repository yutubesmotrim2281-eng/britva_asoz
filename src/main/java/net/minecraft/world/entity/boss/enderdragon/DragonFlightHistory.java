package net.minecraft.world.entity.boss.enderdragon;

import java.util.Arrays;
import net.minecraft.util.Mth;

public class DragonFlightHistory {
   public static final int LENGTH = 64;
   private static final int MASK = 63;
   private final DragonFlightHistory.Sample[] samples = new DragonFlightHistory.Sample[64];
   private int head = -1;

   public DragonFlightHistory() {
      Arrays.fill(this.samples, new DragonFlightHistory.Sample(0.0, 0.0F));
   }

   public void record(double arg0_mdd304182ef89850f, float arg1_mdd304182ef89850f) {
      DragonFlightHistory.Sample local4_1_mdd304182ef89850f = new DragonFlightHistory.Sample(arg0_mdd304182ef89850f, arg1_mdd304182ef89850f);
      if (this.head < 0) {
         Arrays.fill(this.samples, local4_1_mdd304182ef89850f);
      }

      if (++this.head == 64) {
         this.head = 0;
      }

      this.samples[this.head] = local4_1_mdd304182ef89850f;
   }

   public DragonFlightHistory.Sample get(int arg0_m85cb48ce60a0e59e, float arg1_m85cb48ce60a0e59e) {
      DragonFlightHistory.Sample local3_1_m85cb48ce60a0e59e = this.get(arg0_m85cb48ce60a0e59e);
      DragonFlightHistory.Sample local4_2_m85cb48ce60a0e59e = this.get(arg0_m85cb48ce60a0e59e + 1);
      return new DragonFlightHistory.Sample(
         Mth.lerp(arg1_m85cb48ce60a0e59e, local4_2_m85cb48ce60a0e59e.y, local3_1_m85cb48ce60a0e59e.y),
         Mth.rotLerp(arg1_m85cb48ce60a0e59e, local4_2_m85cb48ce60a0e59e.yRot, local3_1_m85cb48ce60a0e59e.yRot)
      );
   }

   public DragonFlightHistory.Sample get(int arg0_m827a578d7c19db66) {
      return this.samples[this.head - arg0_m827a578d7c19db66 & 63];
   }

   public void copyFrom(DragonFlightHistory arg0_m3c76ce84c4121e4b) {
      System.arraycopy(arg0_m3c76ce84c4121e4b.samples, 0, this.samples, 0, 64);
      this.head = arg0_m3c76ce84c4121e4b.head;
   }

   public record Sample(double y, float yRot) {
   }
}

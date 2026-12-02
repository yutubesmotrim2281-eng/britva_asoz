package net.minecraft.world.inventory;

public class SimpleContainerData implements ContainerData {
   private final int[] ints;

   public SimpleContainerData(int arg0_mc7708d36362e8df6) {
      this.ints = new int[arg0_mc7708d36362e8df6];
   }

   @Override
   public int get(int arg0_m2c93f9850909299e) {
      return this.ints[arg0_m2c93f9850909299e];
   }

   @Override
   public void set(int arg0_m32a8f5b13b9805df, int arg1_m32a8f5b13b9805df) {
      this.ints[arg0_m32a8f5b13b9805df] = arg1_m32a8f5b13b9805df;
   }

   @Override
   public int getCount() {
      return this.ints.length;
   }
}

package net.minecraft.world.inventory;

public abstract class DataSlot {
   private int prevValue;

   public boolean checkAndClearUpdateFlag() {
      int local1_1_mfc5e6e95f02daf90 = this.get();
      boolean local2_4_mfc5e6e95f02daf90 = local1_1_mfc5e6e95f02daf90 != this.prevValue;
      this.prevValue = local1_1_mfc5e6e95f02daf90;
      return local2_4_mfc5e6e95f02daf90;
   }

   public static DataSlot standalone() {
      return new DataSlot() {
         private int value;

         @Override
         public int get() {
            return this.value;
         }

         @Override
         public void set(int arg0_md578bc3f547ed1c2) {
            this.value = arg0_md578bc3f547ed1c2;
         }
      };
   }

   public static DataSlot shared(final int[] arg0_m186e4884227eed6e, final int arg1_m186e4884227eed6e) {
      return new DataSlot() {
         @Override
         public int get() {
            return arg0_m186e4884227eed6e[arg1_m186e4884227eed6e];
         }

         @Override
         public void set(int arg0_md0fc6ece20f4be19) {
            arg0_m186e4884227eed6e[arg1_m186e4884227eed6e] = arg0_md0fc6ece20f4be19;
         }
      };
   }

   public abstract int get();

   public abstract void set(int var1);

   public static DataSlot forContainer(final ContainerData arg0_ma603b1fbbef11df0, final int arg1_ma603b1fbbef11df0) {
      return new DataSlot() {
         @Override
         public void set(int arg0_m8fea5a055158fc07) {
            arg0_ma603b1fbbef11df0.set(arg1_ma603b1fbbef11df0, arg0_m8fea5a055158fc07);
         }

         @Override
         public int get() {
            return arg0_ma603b1fbbef11df0.get(arg1_ma603b1fbbef11df0);
         }
      };
   }
}

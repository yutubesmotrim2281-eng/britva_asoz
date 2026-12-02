package net.minecraft.core.dispenser;

public abstract class OptionalDispenseItemBehavior extends DefaultDispenseItemBehavior {
   private boolean success = true;

   @Override
   protected void playSound(BlockSource arg0_mbc5ac6dcf517a06e) {
      arg0_mbc5ac6dcf517a06e.level().levelEvent(this.isSuccess() ? 1000 : 1001, arg0_mbc5ac6dcf517a06e.pos(), 0);
   }

   public boolean isSuccess() {
      return this.success;
   }

   public void setSuccess(boolean arg0_m68f61f1162f498b9) {
      this.success = arg0_m68f61f1162f498b9;
   }
}

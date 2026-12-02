package baritone.api.schematic.mask;

public abstract class AbstractMask implements Mask {
   private final int widthX;
   private final int heightY;
   private final int lengthZ;

   @Override
   public int widthX() {
      return this.widthX;
   }

   public AbstractMask(int arg0_m011a86bfb88461d5, int arg1_m011a86bfb88461d5, int arg2_m011a86bfb88461d5) {
      this.widthX = arg0_m011a86bfb88461d5;
      this.heightY = arg1_m011a86bfb88461d5;
      this.lengthZ = arg2_m011a86bfb88461d5;
   }

   @Override
   public int heightY() {
      return this.heightY;
   }

   @Override
   public int lengthZ() {
      return this.lengthZ;
   }
}

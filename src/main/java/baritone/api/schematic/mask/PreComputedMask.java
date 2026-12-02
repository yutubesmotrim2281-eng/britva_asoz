package baritone.api.schematic.mask;

final class PreComputedMask extends AbstractMask implements StaticMask {
   private final boolean[][][] mask = new boolean[this.heightY()][this.lengthZ()][this.widthX()];

   @Override
   public boolean partOfMask(int arg0_m7264abdbd4bef2b5, int arg1_m7264abdbd4bef2b5, int arg2_m7264abdbd4bef2b5) {
      return this.mask[arg1_m7264abdbd4bef2b5][arg2_m7264abdbd4bef2b5][arg0_m7264abdbd4bef2b5];
   }

   public PreComputedMask(StaticMask arg0_m90880b1bd357feed) {
      super(arg0_m90880b1bd357feed.widthX(), arg0_m90880b1bd357feed.heightY(), arg0_m90880b1bd357feed.lengthZ());

      for (int local2_1_m90880b1bd357feed = 0; local2_1_m90880b1bd357feed < this.heightY(); local2_1_m90880b1bd357feed++) {
         for (int local3_2_m90880b1bd357feed = 0; local3_2_m90880b1bd357feed < this.lengthZ(); local3_2_m90880b1bd357feed++) {
            for (int local4_3_m90880b1bd357feed = 0; local4_3_m90880b1bd357feed < this.widthX(); local4_3_m90880b1bd357feed++) {
               this.mask[local2_1_m90880b1bd357feed][local3_2_m90880b1bd357feed][local4_3_m90880b1bd357feed] = arg0_m90880b1bd357feed.partOfMask(
                  local4_3_m90880b1bd357feed, local2_1_m90880b1bd357feed, local3_2_m90880b1bd357feed
               );
            }
         }
      }
   }
}

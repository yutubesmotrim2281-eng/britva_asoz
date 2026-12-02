package baritone.api.schematic;

import baritone.api.utils.BlockOptionalMetaLookup;
import net.minecraft.world.level.block.state.BlockState;

public class ReplaceSchematic extends MaskSchematic {
   private final BlockOptionalMetaLookup filter;
   private final Boolean[][][] cache;

   @Override
   public void reset() {
      for (int local1_1_m48be6d0b5dcebfaf = 0; local1_1_m48be6d0b5dcebfaf < this.cache.length; local1_1_m48be6d0b5dcebfaf++) {
         for (int local2_2_m48be6d0b5dcebfaf = 0; local2_2_m48be6d0b5dcebfaf < this.cache[0].length; local2_2_m48be6d0b5dcebfaf++) {
            for (int local3_3_m48be6d0b5dcebfaf = 0; local3_3_m48be6d0b5dcebfaf < this.cache[0][0].length; local3_3_m48be6d0b5dcebfaf++) {
               this.cache[local1_1_m48be6d0b5dcebfaf][local2_2_m48be6d0b5dcebfaf][local3_3_m48be6d0b5dcebfaf] = null;
            }
         }
      }
   }

   public ReplaceSchematic(ISchematic arg0_mc5f384baa4fd72bd, BlockOptionalMetaLookup arg1_mc5f384baa4fd72bd) {
      super(arg0_mc5f384baa4fd72bd);
      this.filter = arg1_mc5f384baa4fd72bd;
      this.cache = new Boolean[this.widthX()][this.heightY()][this.lengthZ()];
   }

   @Override
   protected boolean partOfMask(int arg0_mbb345cc17a58be2b, int arg1_mbb345cc17a58be2b, int arg2_mbb345cc17a58be2b, BlockState arg3_mbb345cc17a58be2b) {
      if (this.cache[arg0_mbb345cc17a58be2b][arg1_mbb345cc17a58be2b][arg2_mbb345cc17a58be2b] == null) {
         this.cache[arg0_mbb345cc17a58be2b][arg1_mbb345cc17a58be2b][arg2_mbb345cc17a58be2b] = this.filter.has(arg3_mbb345cc17a58be2b);
      }

      return this.cache[arg0_mbb345cc17a58be2b][arg1_mbb345cc17a58be2b][arg2_mbb345cc17a58be2b];
   }
}

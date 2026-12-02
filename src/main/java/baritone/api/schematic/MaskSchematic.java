package baritone.api.schematic;

import baritone.api.schematic.mask.Mask;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;

public abstract class MaskSchematic extends AbstractSchematic {
   private final ISchematic schematic;

   @Override
   public BlockState desiredState(
      int arg0_m9533c8a2eb66852a,
      int arg1_m9533c8a2eb66852a,
      int arg2_m9533c8a2eb66852a,
      BlockState arg3_m9533c8a2eb66852a,
      List<BlockState> arg4_m9533c8a2eb66852a
   ) {
      return this.schematic
         .desiredState(arg0_m9533c8a2eb66852a, arg1_m9533c8a2eb66852a, arg2_m9533c8a2eb66852a, arg3_m9533c8a2eb66852a, arg4_m9533c8a2eb66852a);
   }

   @Override
   public boolean inSchematic(int arg0_md2437dce40b9ec1f, int arg1_md2437dce40b9ec1f, int arg2_md2437dce40b9ec1f, BlockState arg3_md2437dce40b9ec1f) {
      return this.schematic.inSchematic(arg0_md2437dce40b9ec1f, arg1_md2437dce40b9ec1f, arg2_md2437dce40b9ec1f, arg3_md2437dce40b9ec1f)
         && this.partOfMask(arg0_md2437dce40b9ec1f, arg1_md2437dce40b9ec1f, arg2_md2437dce40b9ec1f, arg3_md2437dce40b9ec1f);
   }

   protected abstract boolean partOfMask(int var1, int var2, int var3, BlockState var4);

   public static MaskSchematic create(ISchematic arg0_m543f5eca8040557a, final Mask arg1_m543f5eca8040557a) {
      return new MaskSchematic(arg0_m543f5eca8040557a) {
         @Override
         protected boolean partOfMask(int arg0_m81df10fe1fbf5398, int arg1_m81df10fe1fbf5398, int arg2_m81df10fe1fbf5398, BlockState arg3_m81df10fe1fbf5398) {
            return arg1_m543f5eca8040557a.partOfMask(arg0_m81df10fe1fbf5398, arg1_m81df10fe1fbf5398, arg2_m81df10fe1fbf5398, arg3_m81df10fe1fbf5398);
         }
      };
   }

   public MaskSchematic(ISchematic arg0_m52d6558d49c6910d) {
      super(arg0_m52d6558d49c6910d.widthX(), arg0_m52d6558d49c6910d.heightY(), arg0_m52d6558d49c6910d.lengthZ());
      this.schematic = arg0_m52d6558d49c6910d;
   }
}

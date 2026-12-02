package baritone.api.schematic;

import baritone.api.utils.BlockOptionalMeta;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;

public class FillSchematic extends AbstractSchematic {
   private final BlockOptionalMeta bom;

   public FillSchematic(int arg0_m95ba2b7a1e49dcda, int arg1_m95ba2b7a1e49dcda, int arg2_m95ba2b7a1e49dcda, BlockState arg3_m95ba2b7a1e49dcda) {
      this(arg0_m95ba2b7a1e49dcda, arg1_m95ba2b7a1e49dcda, arg2_m95ba2b7a1e49dcda, new BlockOptionalMeta(arg3_m95ba2b7a1e49dcda.getBlock()));
   }

   public FillSchematic(int arg0_m984d7f21a7d12f6a, int arg1_m984d7f21a7d12f6a, int arg2_m984d7f21a7d12f6a, BlockOptionalMeta arg3_m984d7f21a7d12f6a) {
      super(arg0_m984d7f21a7d12f6a, arg1_m984d7f21a7d12f6a, arg2_m984d7f21a7d12f6a);
      this.bom = arg3_m984d7f21a7d12f6a;
   }

   public BlockOptionalMeta getBom() {
      return this.bom;
   }

   @Override
   public BlockState desiredState(
      int arg0_m8223b23a8bada951,
      int arg1_m8223b23a8bada951,
      int arg2_m8223b23a8bada951,
      BlockState arg3_m8223b23a8bada951,
      List<BlockState> arg4_m8223b23a8bada951
   ) {
      if (this.bom.matches(arg3_m8223b23a8bada951)) {
         return arg3_m8223b23a8bada951;
      }

      for (BlockState local7_3_m8223b23a8bada951 : arg4_m8223b23a8bada951) {
         if (this.bom.matches(local7_3_m8223b23a8bada951)) {
            return local7_3_m8223b23a8bada951;
         }
      }

      return this.bom.getAnyBlockState();
   }
}

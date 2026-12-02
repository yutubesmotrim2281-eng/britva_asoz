package baritone.utils.schematic;

import baritone.api.schematic.AbstractSchematic;
import baritone.api.schematic.IStaticSchematic;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;

public class StaticSchematic extends AbstractSchematic implements IStaticSchematic {
   protected BlockState[][][] states;

   @Override
   public BlockState getDirect(int arg0_md4412133f09682b0, int arg1_md4412133f09682b0, int arg2_md4412133f09682b0) {
      return this.states[arg0_md4412133f09682b0][arg2_md4412133f09682b0][arg1_md4412133f09682b0];
   }

   @Override
   public BlockState[] getColumn(int arg0_m343f75245e548026, int arg1_m343f75245e548026) {
      return this.states[arg0_m343f75245e548026][arg1_m343f75245e548026];
   }

   public StaticSchematic(BlockState[][][] arg0_m2e42504c78c69e8b) {
      this.states = arg0_m2e42504c78c69e8b;
      boolean local2_4_m2e42504c78c69e8b = arg0_m2e42504c78c69e8b.length == 0
         || arg0_m2e42504c78c69e8b[0].length == 0
         || arg0_m2e42504c78c69e8b[0][0].length == 0;
      this.x = local2_4_m2e42504c78c69e8b ? 0 : arg0_m2e42504c78c69e8b.length;
      this.z = local2_4_m2e42504c78c69e8b ? 0 : arg0_m2e42504c78c69e8b[0].length;
      this.y = local2_4_m2e42504c78c69e8b ? 0 : arg0_m2e42504c78c69e8b[0][0].length;
   }

   public StaticSchematic() {
   }

   @Override
   public BlockState desiredState(
      int arg0_mbdb99e632be4ec3c,
      int arg1_mbdb99e632be4ec3c,
      int arg2_mbdb99e632be4ec3c,
      BlockState arg3_mbdb99e632be4ec3c,
      List<BlockState> arg4_mbdb99e632be4ec3c
   ) {
      return this.states[arg0_mbdb99e632be4ec3c][arg2_mbdb99e632be4ec3c][arg1_mbdb99e632be4ec3c];
   }
}

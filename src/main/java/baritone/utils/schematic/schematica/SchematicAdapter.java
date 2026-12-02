package baritone.utils.schematic.schematica;

import baritone.api.schematic.IStaticSchematic;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import sg.SchematicaWorld;

public final class SchematicAdapter implements IStaticSchematic {
   private final sg.SchematicaWorld schematic;

   @Override
   public BlockState getDirect(int arg0_m0b764ef08d4be19f, int arg1_m0b764ef08d4be19f, int arg2_m0b764ef08d4be19f) {
      return this.schematic.getSchematic().getBlockState(new BlockPos(arg0_m0b764ef08d4be19f, arg1_m0b764ef08d4be19f, arg2_m0b764ef08d4be19f));
   }

   @Override
   public BlockState desiredState(
      int arg0_m3b65b3554ead09e2,
      int arg1_m3b65b3554ead09e2,
      int arg2_m3b65b3554ead09e2,
      BlockState arg3_m3b65b3554ead09e2,
      List<BlockState> arg4_m3b65b3554ead09e2
   ) {
      return this.getDirect(arg0_m3b65b3554ead09e2, arg1_m3b65b3554ead09e2, arg2_m3b65b3554ead09e2);
   }

   public SchematicAdapter(sg.SchematicaWorld arg0_meec6822cf7a41a9d) {
      this.schematic = arg0_meec6822cf7a41a9d;
   }

   @Override
   public int lengthZ() {
      return this.schematic.getSchematic().getLength();
   }

   @Override
   public int widthX() {
      return this.schematic.getSchematic().getWidth();
   }

   @Override
   public int heightY() {
      return this.schematic.getSchematic().getHeight();
   }
}

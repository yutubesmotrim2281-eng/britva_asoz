package baritone.api.process;

import baritone.api.schematic.ISchematic;
import java.io.File;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;

public interface IBuilderProcess extends IBaritoneProcess {
   Optional<Integer> getMinLayer();

   @Deprecated
   default boolean build(String arg0_m64feb61782ec480b, BlockPos arg1_m64feb61782ec480b) {
      File local3_1_m64feb61782ec480b = new File(new File(Minecraft.getInstance().gameDirectory, "schematics"), arg0_m64feb61782ec480b);
      return this.build(arg0_m64feb61782ec480b, local3_1_m64feb61782ec480b, arg1_m64feb61782ec480b);
   }

   boolean isPaused();

   void resume();

   List<BlockState> getApproxPlaceable();

   void build(String var1, ISchematic var2, Vec3i var3);

   void buildOpenSchematic();

   void pause();

   void clearArea(BlockPos var1, BlockPos var2);

   Optional<Integer> getMaxLayer();

   boolean build(String var1, File var2, Vec3i var3);

   void buildOpenLitematic(int var1);
}

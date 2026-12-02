package baritone.api.schematic;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;

public class CompositeSchematic extends AbstractSchematic {
   private final List<CompositeSchematicEntry> schematics = new ArrayList<>();
   private CompositeSchematicEntry[] schematicArr;

   private CompositeSchematicEntry getSchematic(
      int arg0_mb17ca6e97c867f60, int arg1_mb17ca6e97c867f60, int arg2_mb17ca6e97c867f60, BlockState arg3_mb17ca6e97c867f60
   ) {
      for (CompositeSchematicEntry local8_2_mb17ca6e97c867f60 : this.schematicArr) {
         if (arg0_mb17ca6e97c867f60 >= local8_2_mb17ca6e97c867f60.x
            && arg1_mb17ca6e97c867f60 >= local8_2_mb17ca6e97c867f60.y
            && arg2_mb17ca6e97c867f60 >= local8_2_mb17ca6e97c867f60.z
            && local8_2_mb17ca6e97c867f60.schematic
               .inSchematic(
                  arg0_mb17ca6e97c867f60 - local8_2_mb17ca6e97c867f60.x,
                  arg1_mb17ca6e97c867f60 - local8_2_mb17ca6e97c867f60.y,
                  arg2_mb17ca6e97c867f60 - local8_2_mb17ca6e97c867f60.z,
                  arg3_mb17ca6e97c867f60
               )) {
            return local8_2_mb17ca6e97c867f60;
         }
      }

      return null;
   }

   public CompositeSchematic(int arg0_m73f866a65675ca3b, int arg1_m73f866a65675ca3b, int arg2_m73f866a65675ca3b) {
      super(arg0_m73f866a65675ca3b, arg1_m73f866a65675ca3b, arg2_m73f866a65675ca3b);
      this.recalcArr();
   }

   @Override
   public boolean inSchematic(int arg0_m66e7d0e8e4b49cd3, int arg1_m66e7d0e8e4b49cd3, int arg2_m66e7d0e8e4b49cd3, BlockState arg3_m66e7d0e8e4b49cd3) {
      CompositeSchematicEntry local5_1_m66e7d0e8e4b49cd3 = this.getSchematic(
         arg0_m66e7d0e8e4b49cd3, arg1_m66e7d0e8e4b49cd3, arg2_m66e7d0e8e4b49cd3, arg3_m66e7d0e8e4b49cd3
      );
      return local5_1_m66e7d0e8e4b49cd3 != null
         && local5_1_m66e7d0e8e4b49cd3.schematic
            .inSchematic(
               arg0_m66e7d0e8e4b49cd3 - local5_1_m66e7d0e8e4b49cd3.x,
               arg1_m66e7d0e8e4b49cd3 - local5_1_m66e7d0e8e4b49cd3.y,
               arg2_m66e7d0e8e4b49cd3 - local5_1_m66e7d0e8e4b49cd3.z,
               arg3_m66e7d0e8e4b49cd3
            );
   }

   public void put(ISchematic arg0_m70b8e696925f23c8, int arg1_m70b8e696925f23c8, int arg2_m70b8e696925f23c8, int arg3_m70b8e696925f23c8) {
      this.schematics.add(new CompositeSchematicEntry(arg0_m70b8e696925f23c8, arg1_m70b8e696925f23c8, arg2_m70b8e696925f23c8, arg3_m70b8e696925f23c8));
      this.recalcArr();
   }

   @Override
   public void reset() {
      for (CompositeSchematicEntry local4_2_md446ba60b4f68aeb : this.schematicArr) {
         local4_2_md446ba60b4f68aeb.schematic.reset();
      }
   }

   private void recalcArr() {
      this.schematicArr = this.schematics.toArray(new CompositeSchematicEntry[0]);

      for (CompositeSchematicEntry local4_2_mb7ed0f289f7c7e11 : this.schematicArr) {
         this.x = Math.max(this.x, local4_2_mb7ed0f289f7c7e11.x + local4_2_mb7ed0f289f7c7e11.schematic.widthX());
         this.y = Math.max(this.y, local4_2_mb7ed0f289f7c7e11.y + local4_2_mb7ed0f289f7c7e11.schematic.heightY());
         this.z = Math.max(this.z, local4_2_mb7ed0f289f7c7e11.z + local4_2_mb7ed0f289f7c7e11.schematic.lengthZ());
      }
   }

   @Override
   public BlockState desiredState(
      int arg0_mfb668025d06c7d3e,
      int arg1_mfb668025d06c7d3e,
      int arg2_mfb668025d06c7d3e,
      BlockState arg3_mfb668025d06c7d3e,
      List<BlockState> arg4_mfb668025d06c7d3e
   ) {
      CompositeSchematicEntry local6_1_mfb668025d06c7d3e = this.getSchematic(
         arg0_mfb668025d06c7d3e, arg1_mfb668025d06c7d3e, arg2_mfb668025d06c7d3e, arg3_mfb668025d06c7d3e
      );
      if (local6_1_mfb668025d06c7d3e == null) {
         throw new IllegalStateException("couldn't find schematic for this position");
      } else {
         return local6_1_mfb668025d06c7d3e.schematic
            .desiredState(
               arg0_mfb668025d06c7d3e - local6_1_mfb668025d06c7d3e.x,
               arg1_mfb668025d06c7d3e - local6_1_mfb668025d06c7d3e.y,
               arg2_mfb668025d06c7d3e - local6_1_mfb668025d06c7d3e.z,
               arg3_mfb668025d06c7d3e,
               arg4_mfb668025d06c7d3e
            );
      }
   }
}

package baritone.api.schematic;

import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

public class RotatedSchematic implements ISchematic {
   private final ISchematic schematic;
   private final Rotation rotation;
   private final Rotation inverseRotation;

   private static int rotateZ(
      int arg0_m8931c5f65f956c0b, int arg1_m8931c5f65f956c0b, int arg2_m8931c5f65f956c0b, int arg3_m8931c5f65f956c0b, Rotation arg4_m8931c5f65f956c0b
   ) {
      switch (arg4_m8931c5f65f956c0b) {
         case NONE:
            return arg1_m8931c5f65f956c0b;
         case CLOCKWISE_90:
            return arg0_m8931c5f65f956c0b;
         case CLOCKWISE_180:
            return arg3_m8931c5f65f956c0b - arg1_m8931c5f65f956c0b - 1;
         case COUNTERCLOCKWISE_90:
            return arg2_m8931c5f65f956c0b - arg0_m8931c5f65f956c0b - 1;
         default:
            throw new IllegalArgumentException("Unknown rotation");
      }
   }

   @Override
   public void reset() {
      this.schematic.reset();
   }

   private static int rotateX(
      int arg0_mf652640d9a57d1c0, int arg1_mf652640d9a57d1c0, int arg2_mf652640d9a57d1c0, int arg3_mf652640d9a57d1c0, Rotation arg4_mf652640d9a57d1c0
   ) {
      switch (arg4_mf652640d9a57d1c0) {
         case NONE:
            return arg0_mf652640d9a57d1c0;
         case CLOCKWISE_90:
            return arg3_mf652640d9a57d1c0 - arg1_mf652640d9a57d1c0 - 1;
         case CLOCKWISE_180:
            return arg2_mf652640d9a57d1c0 - arg0_mf652640d9a57d1c0 - 1;
         case COUNTERCLOCKWISE_90:
            return arg1_mf652640d9a57d1c0;
         default:
            throw new IllegalArgumentException("Unknown rotation");
      }
   }

   private static boolean flipsCoordinates(Rotation arg0_m2c4a6d86dcc7103d) {
      return arg0_m2c4a6d86dcc7103d == Rotation.CLOCKWISE_90 || arg0_m2c4a6d86dcc7103d == Rotation.COUNTERCLOCKWISE_90;
   }

   @Override
   public boolean inSchematic(int arg0_m1516974eda012a92, int arg1_m1516974eda012a92, int arg2_m1516974eda012a92, BlockState arg3_m1516974eda012a92) {
      return this.schematic
         .inSchematic(
            rotateX(arg0_m1516974eda012a92, arg2_m1516974eda012a92, this.widthX(), this.lengthZ(), this.inverseRotation),
            arg1_m1516974eda012a92,
            rotateZ(arg0_m1516974eda012a92, arg2_m1516974eda012a92, this.widthX(), this.lengthZ(), this.inverseRotation),
            rotate(arg3_m1516974eda012a92, this.inverseRotation)
         );
   }

   private static BlockState rotate(BlockState arg0_m4ef9d20a5ff07a8c, Rotation arg1_m4ef9d20a5ff07a8c) {
      return arg0_m4ef9d20a5ff07a8c == null ? null : arg0_m4ef9d20a5ff07a8c.rotate(arg1_m4ef9d20a5ff07a8c);
   }

   @Override
   public int lengthZ() {
      return flipsCoordinates(this.rotation) ? this.schematic.widthX() : this.schematic.lengthZ();
   }

   @Override
   public int widthX() {
      return flipsCoordinates(this.rotation) ? this.schematic.lengthZ() : this.schematic.widthX();
   }

   @Override
   public BlockState desiredState(
      int arg0_m14f20bfe0167a8d3,
      int arg1_m14f20bfe0167a8d3,
      int arg2_m14f20bfe0167a8d3,
      BlockState arg3_m14f20bfe0167a8d3,
      List<BlockState> arg4_m14f20bfe0167a8d3
   ) {
      return rotate(
         this.schematic
            .desiredState(
               rotateX(arg0_m14f20bfe0167a8d3, arg2_m14f20bfe0167a8d3, this.widthX(), this.lengthZ(), this.inverseRotation),
               arg1_m14f20bfe0167a8d3,
               rotateZ(arg0_m14f20bfe0167a8d3, arg2_m14f20bfe0167a8d3, this.widthX(), this.lengthZ(), this.inverseRotation),
               rotate(arg3_m14f20bfe0167a8d3, this.inverseRotation),
               rotate(arg4_m14f20bfe0167a8d3, this.inverseRotation)
            ),
         this.rotation
      );
   }

   @Override
   public int heightY() {
      return this.schematic.heightY();
   }

   public RotatedSchematic(ISchematic arg0_m6105f6bbc17550d1, Rotation arg1_m6105f6bbc17550d1) {
      this.schematic = arg0_m6105f6bbc17550d1;
      this.rotation = arg1_m6105f6bbc17550d1;
      this.inverseRotation = arg1_m6105f6bbc17550d1.getRotated(arg1_m6105f6bbc17550d1).getRotated(arg1_m6105f6bbc17550d1);
   }

   private static List<BlockState> rotate(List<BlockState> arg0_mf32de70b0857b31e, Rotation arg1_mf32de70b0857b31e) {
      return arg0_mf32de70b0857b31e == null
         ? null
         : arg0_mf32de70b0857b31e.stream().map(arg1_m7e8f272514e5e1a2 -> rotate(arg1_m7e8f272514e5e1a2, arg1_mf32de70b0857b31e)).collect(Collectors.toList());
   }
}

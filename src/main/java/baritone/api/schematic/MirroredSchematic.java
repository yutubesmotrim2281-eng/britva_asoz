package baritone.api.schematic;

import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;

public class MirroredSchematic implements ISchematic {
   private final ISchematic schematic;
   private final Mirror mirror;

   private static int mirrorZ(int arg0_m31dcbf70cd81699f, int arg1_m31dcbf70cd81699f, Mirror arg2_m31dcbf70cd81699f) {
      switch (arg2_m31dcbf70cd81699f) {
         case NONE:
         case FRONT_BACK:
            return arg0_m31dcbf70cd81699f;
         case LEFT_RIGHT:
            return arg1_m31dcbf70cd81699f - arg0_m31dcbf70cd81699f - 1;
         default:
            throw new IllegalArgumentException("Unknown mirror");
      }
   }

   public MirroredSchematic(ISchematic arg0_m6116e838a0e56ada, Mirror arg1_m6116e838a0e56ada) {
      this.schematic = arg0_m6116e838a0e56ada;
      this.mirror = arg1_m6116e838a0e56ada;
   }

   private static int mirrorX(int arg0_m7ffe22f236867e13, int arg1_m7ffe22f236867e13, Mirror arg2_m7ffe22f236867e13) {
      switch (arg2_m7ffe22f236867e13) {
         case NONE:
         case LEFT_RIGHT:
            return arg0_m7ffe22f236867e13;
         case FRONT_BACK:
            return arg1_m7ffe22f236867e13 - arg0_m7ffe22f236867e13 - 1;
         default:
            throw new IllegalArgumentException("Unknown mirror");
      }
   }

   private static BlockState mirror(BlockState arg0_m3d40dd68c12e5b96, Mirror arg1_m3d40dd68c12e5b96) {
      return arg0_m3d40dd68c12e5b96 == null ? null : arg0_m3d40dd68c12e5b96.mirror(arg1_m3d40dd68c12e5b96);
   }

   @Override
   public BlockState desiredState(
      int arg0_m7f0dbddaaf23bcd3,
      int arg1_m7f0dbddaaf23bcd3,
      int arg2_m7f0dbddaaf23bcd3,
      BlockState arg3_m7f0dbddaaf23bcd3,
      List<BlockState> arg4_m7f0dbddaaf23bcd3
   ) {
      return mirror(
         this.schematic
            .desiredState(
               mirrorX(arg0_m7f0dbddaaf23bcd3, this.widthX(), this.mirror),
               arg1_m7f0dbddaaf23bcd3,
               mirrorZ(arg2_m7f0dbddaaf23bcd3, this.lengthZ(), this.mirror),
               mirror(arg3_m7f0dbddaaf23bcd3, this.mirror),
               mirror(arg4_m7f0dbddaaf23bcd3, this.mirror)
            ),
         this.mirror
      );
   }

   @Override
   public void reset() {
      this.schematic.reset();
   }

   @Override
   public int lengthZ() {
      return this.schematic.lengthZ();
   }

   @Override
   public int widthX() {
      return this.schematic.widthX();
   }

   @Override
   public int heightY() {
      return this.schematic.heightY();
   }

   @Override
   public boolean inSchematic(int arg0_mc472f14911a71dbd, int arg1_mc472f14911a71dbd, int arg2_mc472f14911a71dbd, BlockState arg3_mc472f14911a71dbd) {
      return this.schematic
         .inSchematic(
            mirrorX(arg0_mc472f14911a71dbd, this.widthX(), this.mirror),
            arg1_mc472f14911a71dbd,
            mirrorZ(arg2_mc472f14911a71dbd, this.lengthZ(), this.mirror),
            mirror(arg3_mc472f14911a71dbd, this.mirror)
         );
   }

   private static List<BlockState> mirror(List<BlockState> arg0_mb09c7c8fcecbf37e, Mirror arg1_mb09c7c8fcecbf37e) {
      return arg0_mb09c7c8fcecbf37e == null
         ? null
         : arg0_mb09c7c8fcecbf37e.stream().map(arg1_me8b207799ed0647d -> mirror(arg1_me8b207799ed0647d, arg1_mb09c7c8fcecbf37e)).collect(Collectors.toList());
   }
}

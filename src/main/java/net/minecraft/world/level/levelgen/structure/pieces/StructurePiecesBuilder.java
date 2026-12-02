package net.minecraft.world.level.levelgen.structure.pieces;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;

public class StructurePiecesBuilder implements StructurePieceAccessor {
   private final List<StructurePiece> pieces = Lists.newArrayList();

   /** @deprecated */
   public void moveInsideHeights(RandomSource arg0_maa6cda60ec0da3b8, int arg1_maa6cda60ec0da3b8, int arg2_maa6cda60ec0da3b8) {
      BoundingBox local4_1_maa6cda60ec0da3b8 = this.getBoundingBox();
      int local5_2_maa6cda60ec0da3b8 = arg2_maa6cda60ec0da3b8 - arg1_maa6cda60ec0da3b8 + 1 - local4_1_maa6cda60ec0da3b8.getYSpan();
      int local6_3_maa6cda60ec0da3b8;
      if (local5_2_maa6cda60ec0da3b8 > 1) {
         local6_3_maa6cda60ec0da3b8 = arg1_maa6cda60ec0da3b8 + arg0_maa6cda60ec0da3b8.nextInt(local5_2_maa6cda60ec0da3b8);
      } else {
         local6_3_maa6cda60ec0da3b8 = arg1_maa6cda60ec0da3b8;
      }

      int local7_6_maa6cda60ec0da3b8 = local6_3_maa6cda60ec0da3b8 - local4_1_maa6cda60ec0da3b8.minY();
      this.offsetPiecesVertically(local7_6_maa6cda60ec0da3b8);
   }

   @Deprecated
   public int moveBelowSeaLevel(int arg0_m93195e1d00c22236, int arg1_m93195e1d00c22236, RandomSource arg2_m93195e1d00c22236, int arg3_m93195e1d00c22236) {
      int local5_1_m93195e1d00c22236 = arg0_m93195e1d00c22236 - arg3_m93195e1d00c22236;
      BoundingBox local6_2_m93195e1d00c22236 = this.getBoundingBox();
      int local7_3_m93195e1d00c22236 = local6_2_m93195e1d00c22236.getYSpan() + arg1_m93195e1d00c22236 + 1;
      if (local7_3_m93195e1d00c22236 < local5_1_m93195e1d00c22236) {
         local7_3_m93195e1d00c22236 += arg2_m93195e1d00c22236.nextInt(local5_1_m93195e1d00c22236 - local7_3_m93195e1d00c22236);
      }

      int local8_5_m93195e1d00c22236 = local7_3_m93195e1d00c22236 - local6_2_m93195e1d00c22236.maxY();
      this.offsetPiecesVertically(local8_5_m93195e1d00c22236);
      return local8_5_m93195e1d00c22236;
   }

   public void clear() {
      this.pieces.clear();
   }

   @Nullable
   @Override
   public StructurePiece findCollisionPiece(BoundingBox arg0_m0b5c40f4f320dc80) {
      return StructurePiece.findCollisionPiece(this.pieces, arg0_m0b5c40f4f320dc80);
   }

   public PiecesContainer build() {
      return new PiecesContainer(this.pieces);
   }

   @Deprecated
   public void offsetPiecesVertically(int arg0_m16df7af7a23245fa) {
      for (StructurePiece local3_2_m16df7af7a23245fa : this.pieces) {
         local3_2_m16df7af7a23245fa.move(0, arg0_m16df7af7a23245fa, 0);
      }
   }

   public boolean isEmpty() {
      return this.pieces.isEmpty();
   }

   public BoundingBox getBoundingBox() {
      return StructurePiece.createBoundingBox(this.pieces.stream());
   }

   @Override
   public void addPiece(StructurePiece arg0_me5ac5c896d0d9d14) {
      this.pieces.add(arg0_me5ac5c896d0d9d14);
   }
}

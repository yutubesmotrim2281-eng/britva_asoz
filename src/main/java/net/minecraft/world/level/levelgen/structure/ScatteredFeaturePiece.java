package net.minecraft.world.level.levelgen.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public abstract class ScatteredFeaturePiece extends StructurePiece {
   protected final int width;
   protected final int height;
   protected final int depth;
   protected int heightPosition = -1;

   @Override
   protected void addAdditionalSaveData(StructurePieceSerializationContext arg0_mea3676e2e3c60aa3, CompoundTag arg1_mea3676e2e3c60aa3) {
      arg1_mea3676e2e3c60aa3.putInt("Width", this.width);
      arg1_mea3676e2e3c60aa3.putInt("Height", this.height);
      arg1_mea3676e2e3c60aa3.putInt("Depth", this.depth);
      arg1_mea3676e2e3c60aa3.putInt("HPos", this.heightPosition);
   }

   protected boolean updateAverageGroundHeight(LevelAccessor arg0_m0b4ec67ff74077ad, BoundingBox arg1_m0b4ec67ff74077ad, int arg2_m0b4ec67ff74077ad) {
      if (this.heightPosition >= 0) {
         return true;
      }

      int local4_2_m0b4ec67ff74077ad = 0;
      int local5_3_m0b4ec67ff74077ad = 0;
      BlockPos.MutableBlockPos local6_4_m0b4ec67ff74077ad = new BlockPos.MutableBlockPos();

      for (int local7_5_m0b4ec67ff74077ad = this.boundingBox.minZ(); local7_5_m0b4ec67ff74077ad <= this.boundingBox.maxZ(); local7_5_m0b4ec67ff74077ad++) {
         for (int local8_6_m0b4ec67ff74077ad = this.boundingBox.minX(); local8_6_m0b4ec67ff74077ad <= this.boundingBox.maxX(); local8_6_m0b4ec67ff74077ad++) {
            local6_4_m0b4ec67ff74077ad.set(local8_6_m0b4ec67ff74077ad, 64, local7_5_m0b4ec67ff74077ad);
            if (arg1_m0b4ec67ff74077ad.isInside(local6_4_m0b4ec67ff74077ad)) {
               local4_2_m0b4ec67ff74077ad += arg0_m0b4ec67ff74077ad.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, local6_4_m0b4ec67ff74077ad)
                  .getY();
               local5_3_m0b4ec67ff74077ad++;
            }
         }
      }

      if (local5_3_m0b4ec67ff74077ad == 0) {
         return false;
      }

      this.heightPosition = local4_2_m0b4ec67ff74077ad / local5_3_m0b4ec67ff74077ad;
      this.boundingBox.move(0, this.heightPosition - this.boundingBox.minY() + arg2_m0b4ec67ff74077ad, 0);
      return true;
   }

   protected boolean updateHeightPositionToLowestGroundHeight(LevelAccessor arg0_mce868f9b557dac9e, int arg1_mce868f9b557dac9e) {
      if (this.heightPosition >= 0) {
         return true;
      }

      int local3_2_mce868f9b557dac9e = arg0_mce868f9b557dac9e.getMaxY() + 1;
      boolean local4_3_mce868f9b557dac9e = false;
      BlockPos.MutableBlockPos local5_4_mce868f9b557dac9e = new BlockPos.MutableBlockPos();

      for (int local6_5_mce868f9b557dac9e = this.boundingBox.minZ(); local6_5_mce868f9b557dac9e <= this.boundingBox.maxZ(); local6_5_mce868f9b557dac9e++) {
         for (int local7_6_mce868f9b557dac9e = this.boundingBox.minX(); local7_6_mce868f9b557dac9e <= this.boundingBox.maxX(); local7_6_mce868f9b557dac9e++) {
            local5_4_mce868f9b557dac9e.set(local7_6_mce868f9b557dac9e, 0, local6_5_mce868f9b557dac9e);
            local3_2_mce868f9b557dac9e = Math.min(
               local3_2_mce868f9b557dac9e, arg0_mce868f9b557dac9e.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, local5_4_mce868f9b557dac9e).getY()
            );
            local4_3_mce868f9b557dac9e = true;
         }
      }

      if (!local4_3_mce868f9b557dac9e) {
         return false;
      }

      this.heightPosition = local3_2_mce868f9b557dac9e;
      this.boundingBox.move(0, this.heightPosition - this.boundingBox.minY() + arg1_mce868f9b557dac9e, 0);
      return true;
   }

   protected ScatteredFeaturePiece(
      StructurePieceType arg0_m891b200b40a9c773,
      int arg1_m891b200b40a9c773,
      int arg2_m891b200b40a9c773,
      int arg3_m891b200b40a9c773,
      int arg4_m891b200b40a9c773,
      int arg5_m891b200b40a9c773,
      int arg6_m891b200b40a9c773,
      Direction arg7_m891b200b40a9c773
   ) {
      super(
         arg0_m891b200b40a9c773,
         0,
         StructurePiece.makeBoundingBox(
            arg1_m891b200b40a9c773,
            arg2_m891b200b40a9c773,
            arg3_m891b200b40a9c773,
            arg7_m891b200b40a9c773,
            arg4_m891b200b40a9c773,
            arg5_m891b200b40a9c773,
            arg6_m891b200b40a9c773
         )
      );
      this.width = arg4_m891b200b40a9c773;
      this.height = arg5_m891b200b40a9c773;
      this.depth = arg6_m891b200b40a9c773;
      this.setOrientation(arg7_m891b200b40a9c773);
   }

   protected ScatteredFeaturePiece(StructurePieceType arg0_m3a4ca69c12b860a7, CompoundTag arg1_m3a4ca69c12b860a7) {
      super(arg0_m3a4ca69c12b860a7, arg1_m3a4ca69c12b860a7);
      this.width = arg1_m3a4ca69c12b860a7.getInt("Width");
      this.height = arg1_m3a4ca69c12b860a7.getInt("Height");
      this.depth = arg1_m3a4ca69c12b860a7.getInt("Depth");
      this.heightPosition = arg1_m3a4ca69c12b860a7.getInt("HPos");
   }
}

package net.minecraft.client.renderer;

import net.minecraft.Util;
import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public enum FaceInfo {
   DOWN(
      new FaceInfo.VertexInfo(FaceInfo.Constants.MIN_X, FaceInfo.Constants.MIN_Y, FaceInfo.Constants.MAX_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MIN_X, FaceInfo.Constants.MIN_Y, FaceInfo.Constants.MIN_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MAX_X, FaceInfo.Constants.MIN_Y, FaceInfo.Constants.MIN_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MAX_X, FaceInfo.Constants.MIN_Y, FaceInfo.Constants.MAX_Z)
   ),
   UP(
      new FaceInfo.VertexInfo(FaceInfo.Constants.MIN_X, FaceInfo.Constants.MAX_Y, FaceInfo.Constants.MIN_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MIN_X, FaceInfo.Constants.MAX_Y, FaceInfo.Constants.MAX_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MAX_X, FaceInfo.Constants.MAX_Y, FaceInfo.Constants.MAX_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MAX_X, FaceInfo.Constants.MAX_Y, FaceInfo.Constants.MIN_Z)
   ),
   NORTH(
      new FaceInfo.VertexInfo(FaceInfo.Constants.MAX_X, FaceInfo.Constants.MAX_Y, FaceInfo.Constants.MIN_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MAX_X, FaceInfo.Constants.MIN_Y, FaceInfo.Constants.MIN_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MIN_X, FaceInfo.Constants.MIN_Y, FaceInfo.Constants.MIN_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MIN_X, FaceInfo.Constants.MAX_Y, FaceInfo.Constants.MIN_Z)
   ),
   SOUTH(
      new FaceInfo.VertexInfo(FaceInfo.Constants.MIN_X, FaceInfo.Constants.MAX_Y, FaceInfo.Constants.MAX_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MIN_X, FaceInfo.Constants.MIN_Y, FaceInfo.Constants.MAX_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MAX_X, FaceInfo.Constants.MIN_Y, FaceInfo.Constants.MAX_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MAX_X, FaceInfo.Constants.MAX_Y, FaceInfo.Constants.MAX_Z)
   ),
   WEST(
      new FaceInfo.VertexInfo(FaceInfo.Constants.MIN_X, FaceInfo.Constants.MAX_Y, FaceInfo.Constants.MIN_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MIN_X, FaceInfo.Constants.MIN_Y, FaceInfo.Constants.MIN_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MIN_X, FaceInfo.Constants.MIN_Y, FaceInfo.Constants.MAX_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MIN_X, FaceInfo.Constants.MAX_Y, FaceInfo.Constants.MAX_Z)
   ),
   EAST(
      new FaceInfo.VertexInfo(FaceInfo.Constants.MAX_X, FaceInfo.Constants.MAX_Y, FaceInfo.Constants.MAX_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MAX_X, FaceInfo.Constants.MIN_Y, FaceInfo.Constants.MAX_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MAX_X, FaceInfo.Constants.MIN_Y, FaceInfo.Constants.MIN_Z),
      new FaceInfo.VertexInfo(FaceInfo.Constants.MAX_X, FaceInfo.Constants.MAX_Y, FaceInfo.Constants.MIN_Z)
   );

   private static final FaceInfo[] BY_FACING = Util.make(new FaceInfo[6], arg0_m93e01d25da25ce07 -> {
      arg0_m93e01d25da25ce07[FaceInfo.Constants.MIN_Y] = DOWN;
      arg0_m93e01d25da25ce07[FaceInfo.Constants.MAX_Y] = UP;
      arg0_m93e01d25da25ce07[FaceInfo.Constants.MIN_Z] = NORTH;
      arg0_m93e01d25da25ce07[FaceInfo.Constants.MAX_Z] = SOUTH;
      arg0_m93e01d25da25ce07[FaceInfo.Constants.MIN_X] = WEST;
      arg0_m93e01d25da25ce07[FaceInfo.Constants.MAX_X] = EAST;
   });
   private final FaceInfo.VertexInfo[] infos;

   public static FaceInfo fromFacing(Direction arg0_m7eecd92d20b20af1) {
      return BY_FACING[arg0_m7eecd92d20b20af1.get3DDataValue()];
   }

   FaceInfo(FaceInfo.VertexInfo... arg2_m451aa2ddb543d8f1) {
      this.infos = arg2_m451aa2ddb543d8f1;
   }

   public FaceInfo.VertexInfo getVertexInfo(int arg0_m61da2afdf5a229fd) {
      return this.infos[arg0_m61da2afdf5a229fd];
   }

   @OnlyIn(Dist.CLIENT)
   public static final class Constants {
      public static final int MAX_Z = Direction.SOUTH.get3DDataValue();
      public static final int MAX_Y = Direction.UP.get3DDataValue();
      public static final int MAX_X = Direction.EAST.get3DDataValue();
      public static final int MIN_Z = Direction.NORTH.get3DDataValue();
      public static final int MIN_Y = Direction.DOWN.get3DDataValue();
      public static final int MIN_X = Direction.WEST.get3DDataValue();
   }

   @OnlyIn(Dist.CLIENT)
   public static class VertexInfo {
      public final int xFace;
      public final int yFace;
      public final int zFace;

      VertexInfo(int arg0_mfc4eee9d39e7cf4d, int arg1_mfc4eee9d39e7cf4d, int arg2_mfc4eee9d39e7cf4d) {
         this.xFace = arg0_mfc4eee9d39e7cf4d;
         this.yFace = arg1_mfc4eee9d39e7cf4d;
         this.zFace = arg2_mfc4eee9d39e7cf4d;
      }
   }
}

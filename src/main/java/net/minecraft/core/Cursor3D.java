package net.minecraft.core;

public class Cursor3D {
   public static final int TYPE_INSIDE = 0;
   public static final int TYPE_FACE = 1;
   public static final int TYPE_EDGE = 2;
   public static final int TYPE_CORNER = 3;
   private final int originX;
   private final int originY;
   private final int originZ;
   private final int width;
   private final int height;
   private final int depth;
   private final int end;
   private int index;
   private int x;
   private int y;
   private int z;

   public boolean advance() {
      if (this.index == this.end) {
         return false;
      }

      this.x = this.index % this.width;
      int local1_2_m72426a7c97a28136 = this.index / this.width;
      this.y = local1_2_m72426a7c97a28136 % this.height;
      this.z = local1_2_m72426a7c97a28136 / this.height;
      this.index++;
      return true;
   }

   public int nextY() {
      return this.originY + this.y;
   }

   public int getNextType() {
      int local1_1_m83bbf4ca6337bf40 = 0;
      if (this.x == 0 || this.x == this.width - 1) {
         local1_1_m83bbf4ca6337bf40++;
      }

      if (this.y == 0 || this.y == this.height - 1) {
         local1_1_m83bbf4ca6337bf40++;
      }

      if (this.z == 0 || this.z == this.depth - 1) {
         local1_1_m83bbf4ca6337bf40++;
      }

      return local1_1_m83bbf4ca6337bf40;
   }

   public int nextX() {
      return this.originX + this.x;
   }

   public int nextZ() {
      return this.originZ + this.z;
   }

   public Cursor3D(
      int arg0_m3e9ab0122bcc3c79,
      int arg1_m3e9ab0122bcc3c79,
      int arg2_m3e9ab0122bcc3c79,
      int arg3_m3e9ab0122bcc3c79,
      int arg4_m3e9ab0122bcc3c79,
      int arg5_m3e9ab0122bcc3c79
   ) {
      this.originX = arg0_m3e9ab0122bcc3c79;
      this.originY = arg1_m3e9ab0122bcc3c79;
      this.originZ = arg2_m3e9ab0122bcc3c79;
      this.width = arg3_m3e9ab0122bcc3c79 - arg0_m3e9ab0122bcc3c79 + 1;
      this.height = arg4_m3e9ab0122bcc3c79 - arg1_m3e9ab0122bcc3c79 + 1;
      this.depth = arg5_m3e9ab0122bcc3c79 - arg2_m3e9ab0122bcc3c79 + 1;
      this.end = this.width * this.height * this.depth;
   }
}

package net.minecraft.core;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

public class Rotations {
   public static final StreamCodec<ByteBuf, Rotations> STREAM_CODEC = new StreamCodec<ByteBuf, Rotations>() {
      public Rotations decode(ByteBuf var1) {
         return new Rotations(var1.readFloat(), var1.readFloat(), var1.readFloat());
      }

      public void encode(ByteBuf var1, Rotations var2) {
         var1.writeFloat(var2.x);
         var1.writeFloat(var2.y);
         var1.writeFloat(var2.z);
      }
   };
   protected final float x;
   protected final float y;
   protected final float z;

   public float getWrappedZ() {
      return Mth.wrapDegrees(this.z);
   }

   public float getX() {
      return this.x;
   }

   public float getWrappedX() {
      return Mth.wrapDegrees(this.x);
   }

   public Rotations(ListTag arg0_mdf55abb05d7ec00a) {
      this(arg0_mdf55abb05d7ec00a.getFloat(0), arg0_mdf55abb05d7ec00a.getFloat(1), arg0_mdf55abb05d7ec00a.getFloat(2));
   }

   public float getWrappedY() {
      return Mth.wrapDegrees(this.y);
   }

   public Rotations(float arg0_mbba20823eda154d3, float arg1_mbba20823eda154d3, float arg2_mbba20823eda154d3) {
      this.x = !Float.isInfinite(arg0_mbba20823eda154d3) && !Float.isNaN(arg0_mbba20823eda154d3) ? arg0_mbba20823eda154d3 % 360.0F : 0.0F;
      this.y = !Float.isInfinite(arg1_mbba20823eda154d3) && !Float.isNaN(arg1_mbba20823eda154d3) ? arg1_mbba20823eda154d3 % 360.0F : 0.0F;
      this.z = !Float.isInfinite(arg2_mbba20823eda154d3) && !Float.isNaN(arg2_mbba20823eda154d3) ? arg2_mbba20823eda154d3 % 360.0F : 0.0F;
   }

   public ListTag save() {
      ListTag local1_1_mb61b872396bac16f = new ListTag();
      local1_1_mb61b872396bac16f.add(FloatTag.valueOf(this.x));
      local1_1_mb61b872396bac16f.add(FloatTag.valueOf(this.y));
      local1_1_mb61b872396bac16f.add(FloatTag.valueOf(this.z));
      return local1_1_mb61b872396bac16f;
   }

   public float getY() {
      return this.y;
   }

   public float getZ() {
      return this.z;
   }

   @Override
   public boolean equals(Object arg0_m26f64554a3c126ce) {
      return arg0_m26f64554a3c126ce instanceof Rotations local2_1_m26f64554a3c126ce
         ? this.x == local2_1_m26f64554a3c126ce.x && this.y == local2_1_m26f64554a3c126ce.y && this.z == local2_1_m26f64554a3c126ce.z
         : false;
   }
}

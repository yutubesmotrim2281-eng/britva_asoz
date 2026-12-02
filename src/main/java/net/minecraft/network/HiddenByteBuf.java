package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.util.ReferenceCounted;

public record HiddenByteBuf(ByteBuf contents) implements ReferenceCounted {
   public HiddenByteBuf touch() {
      this.contents.touch();
      return this;
   }

   @Override
   public int refCnt() {
      return this.contents.refCnt();
   }

   @Override
   public boolean release() {
      return this.contents.release();
   }

   public static Object pack(Object arg0_m1e3c88ccdb188611) {
      return arg0_m1e3c88ccdb188611 instanceof ByteBuf local1_1_m1e3c88ccdb188611 ? new HiddenByteBuf(local1_1_m1e3c88ccdb188611) : arg0_m1e3c88ccdb188611;
   }

   public HiddenByteBuf touch(Object arg0_mf218760bb542e795) {
      this.contents.touch(arg0_mf218760bb542e795);
      return this;
   }

   public static Object unpack(Object arg0_mf74fc73466fa2af9) {
      return arg0_mf74fc73466fa2af9 instanceof HiddenByteBuf local1_1_mf74fc73466fa2af9
         ? ByteBufUtil.ensureAccessible(local1_1_mf74fc73466fa2af9.contents)
         : arg0_mf74fc73466fa2af9;
   }

   @Override
   public boolean release(int arg0_mb693610f22d9eb90) {
      return this.contents.release(arg0_mb693610f22d9eb90);
   }

   public HiddenByteBuf retain() {
      this.contents.retain();
      return this;
   }

   public HiddenByteBuf retain(int arg0_m61958e73c2b08806) {
      this.contents.retain(arg0_m61958e73c2b08806);
      return this;
   }

   public HiddenByteBuf(ByteBuf contents) {
      this.contents = ByteBufUtil.ensureAccessible(contents);
   }
}

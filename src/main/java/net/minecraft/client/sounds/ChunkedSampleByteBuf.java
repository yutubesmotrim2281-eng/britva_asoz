package net.minecraft.client.sounds;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.floats.FloatConsumer;
import java.nio.ByteBuffer;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.BufferUtils;

@OnlyIn(Dist.CLIENT)
public class ChunkedSampleByteBuf implements FloatConsumer {
   private final List<ByteBuffer> buffers = Lists.newArrayList();
   private final int bufferSize;
   private int byteCount;
   private ByteBuffer currentBuffer;

   @Override
   public void accept(float arg0_mff32a6ab605f6d67) {
      if (this.currentBuffer.remaining() == 0) {
         this.currentBuffer.flip();
         this.buffers.add(this.currentBuffer);
         this.currentBuffer = BufferUtils.createByteBuffer(this.bufferSize);
      }

      int local2_2_mff32a6ab605f6d67 = Mth.clamp((int)(arg0_mff32a6ab605f6d67 * 32767.5F - 0.5F), -32768, 32767);
      this.currentBuffer.putShort((short)local2_2_mff32a6ab605f6d67);
      this.byteCount += 2;
   }

   public ByteBuffer get() {
      this.currentBuffer.flip();
      if (this.buffers.isEmpty()) {
         return this.currentBuffer;
      }

      ByteBuffer local1_2_m0eb1537b571495ac = BufferUtils.createByteBuffer(this.byteCount);
      this.buffers.forEach(local1_2_m0eb1537b571495ac::put);
      local1_2_m0eb1537b571495ac.put(this.currentBuffer);
      local1_2_m0eb1537b571495ac.flip();
      return local1_2_m0eb1537b571495ac;
   }

   public int size() {
      return this.byteCount;
   }

   public ChunkedSampleByteBuf(int arg0_m9d56d62cbc2fbbd7) {
      this.bufferSize = arg0_m9d56d62cbc2fbbd7 + 1 & -2;
      this.currentBuffer = BufferUtils.createByteBuffer(arg0_m9d56d62cbc2fbbd7);
   }
}

package net.minecraft.client.sounds;

import it.unimi.dsi.fastutil.floats.FloatConsumer;
import java.io.IOException;
import java.nio.ByteBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface FloatSampleSource extends FiniteAudioStream {
   int EXPECTED_MAX_FRAME_SIZE = 8192;

   boolean readChunk(FloatConsumer var1) throws IOException;

   @Override
   default ByteBuffer readAll() throws IOException {
      ChunkedSampleByteBuf local1_1_m85f0e90c95bf4b6a = new ChunkedSampleByteBuf(16384);

      while (this.readChunk(local1_1_m85f0e90c95bf4b6a)) {
      }

      return local1_1_m85f0e90c95bf4b6a.get();
   }

   @Override
   default ByteBuffer read(int arg0_m2d317dba7ce50ca4) throws IOException {
      ChunkedSampleByteBuf local2_1_m2d317dba7ce50ca4 = new ChunkedSampleByteBuf(arg0_m2d317dba7ce50ca4 + 8192);

      while (this.readChunk(local2_1_m2d317dba7ce50ca4) && local2_1_m2d317dba7ce50ca4.size() < arg0_m2d317dba7ce50ca4) {
      }

      return local2_1_m2d317dba7ce50ca4.get();
   }
}

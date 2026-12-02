package net.minecraft.client.sounds;

import java.io.BufferedInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import javax.sound.sampled.AudioFormat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LoopingAudioStream implements AudioStream {
   private final LoopingAudioStream.AudioStreamProvider provider;
   private AudioStream stream;
   private final BufferedInputStream bufferedInputStream;

   public LoopingAudioStream(LoopingAudioStream.AudioStreamProvider arg0_m9c5ae88bac6cd1b2, InputStream arg1_m9c5ae88bac6cd1b2) throws IOException {
      this.provider = arg0_m9c5ae88bac6cd1b2;
      this.bufferedInputStream = new BufferedInputStream(arg1_m9c5ae88bac6cd1b2);
      this.bufferedInputStream.mark(Integer.MAX_VALUE);
      this.stream = arg0_m9c5ae88bac6cd1b2.create(new LoopingAudioStream.NoCloseBuffer(this.bufferedInputStream));
   }

   @Override
   public void close() throws IOException {
      this.stream.close();
      this.bufferedInputStream.close();
   }

   @Override
   public AudioFormat getFormat() {
      return this.stream.getFormat();
   }

   @Override
   public ByteBuffer read(int arg0_m52865776eb1c9225) throws IOException {
      ByteBuffer local2_1_m52865776eb1c9225 = this.stream.read(arg0_m52865776eb1c9225);
      if (!local2_1_m52865776eb1c9225.hasRemaining()) {
         this.stream.close();
         this.bufferedInputStream.reset();
         this.stream = this.provider.create(new LoopingAudioStream.NoCloseBuffer(this.bufferedInputStream));
         local2_1_m52865776eb1c9225 = this.stream.read(arg0_m52865776eb1c9225);
      }

      return local2_1_m52865776eb1c9225;
   }

   @FunctionalInterface
   @OnlyIn(Dist.CLIENT)
   public interface AudioStreamProvider {
      AudioStream create(InputStream var1) throws IOException;
   }

   @OnlyIn(Dist.CLIENT)
   static class NoCloseBuffer extends FilterInputStream {
      @Override
      public void close() {
      }

      NoCloseBuffer(InputStream var1) {
         super(var1);
      }
   }
}

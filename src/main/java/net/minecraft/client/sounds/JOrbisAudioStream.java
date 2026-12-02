package net.minecraft.client.sounds;

import com.jcraft.jogg.Packet;
import com.jcraft.jogg.Page;
import com.jcraft.jogg.StreamState;
import com.jcraft.jogg.SyncState;
import com.jcraft.jorbis.Block;
import com.jcraft.jorbis.Comment;
import com.jcraft.jorbis.DspState;
import com.jcraft.jorbis.Info;
import it.unimi.dsi.fastutil.floats.FloatConsumer;
import java.io.IOException;
import java.io.InputStream;
import javax.annotation.Nullable;
import javax.sound.sampled.AudioFormat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class JOrbisAudioStream implements FloatSampleSource {
   private static final int BUFSIZE = 8192;
   private static final int PAGEOUT_RECAPTURE = -1;
   private static final int PAGEOUT_NEED_MORE_DATA = 0;
   private static final int PAGEOUT_OK = 1;
   private static final int PACKETOUT_ERROR = -1;
   private static final int PACKETOUT_NEED_MORE_DATA = 0;
   private static final int PACKETOUT_OK = 1;
   private final SyncState syncState = new SyncState();
   private final Page page = new Page();
   private final StreamState streamState = new StreamState();
   private final Packet packet = new Packet();
   private final Info info = new Info();
   private final DspState dspState = new DspState();
   private final Block block = new Block(this.dspState);
   private final AudioFormat audioFormat;
   private final InputStream input;
   private long samplesWritten;
   private long totalSamplesInStream = Long.MAX_VALUE;

   private Packet readIdentificationPacket(Page arg0_mf0bddcdab494907a) throws IOException {
      this.streamState.init(arg0_mf0bddcdab494907a.serialno());
      if (isError(this.streamState.pagein(arg0_mf0bddcdab494907a))) {
         throw new IOException("Failed to parse page");
      } else {
         int local2_2_mf0bddcdab494907a = this.streamState.packetout(this.packet);
         if (local2_2_mf0bddcdab494907a != 1) {
            throw new IOException("Failed to read identification packet: " + local2_2_mf0bddcdab494907a);
         } else {
            return this.packet;
         }
      }
   }

   private static void copyAnyChannels(
      float[][] arg0_ma61453d4cd35e28d,
      int arg1_ma61453d4cd35e28d,
      int[] arg2_ma61453d4cd35e28d,
      long arg3_ma61453d4cd35e28d,
      FloatConsumer arg4_ma61453d4cd35e28d
   ) {
      for (int local6_1_ma61453d4cd35e28d = 0; local6_1_ma61453d4cd35e28d < arg3_ma61453d4cd35e28d; local6_1_ma61453d4cd35e28d++) {
         for (int local7_2_ma61453d4cd35e28d = 0; local7_2_ma61453d4cd35e28d < arg1_ma61453d4cd35e28d; local7_2_ma61453d4cd35e28d++) {
            int local8_3_ma61453d4cd35e28d = arg2_ma61453d4cd35e28d[local7_2_ma61453d4cd35e28d];
            float local9_4_ma61453d4cd35e28d = arg0_ma61453d4cd35e28d[local7_2_ma61453d4cd35e28d][local8_3_ma61453d4cd35e28d + local6_1_ma61453d4cd35e28d];
            arg4_ma61453d4cd35e28d.accept(local9_4_ma61453d4cd35e28d);
         }
      }
   }

   @Override
   public void close() throws IOException {
      this.input.close();
   }

   @Nullable
   private Packet readPacket() throws IOException {
      while (true) {
         int local1_1_m85256351da32ea70 = this.streamState.packetout(this.packet);
         switch (local1_1_m85256351da32ea70) {
            case -1:
               throw new IOException("Failed to parse packet");
            case 0:
               Page local2_4_m85256351da32ea70 = this.readPage();
               if (local2_4_m85256351da32ea70 == null) {
                  return null;
               }

               if (!isError(this.streamState.pagein(local2_4_m85256351da32ea70))) {
                  break;
               }

               throw new IOException("Failed to parse page");
            case 1:
               return this.packet;
            default:
               throw new IllegalStateException("Unknown packet decode result: " + local1_1_m85256351da32ea70);
         }
      }
   }

   @Nullable
   private Page readPage() throws IOException {
      while (true) {
         int local1_1_m069106c9b0bf9b63 = this.syncState.pageout(this.page);
         switch (local1_1_m069106c9b0bf9b63) {
            case -1:
               throw new IllegalStateException("Corrupt or missing data in bitstream");
            case 0:
               if (this.readToBuffer()) {
                  break;
               }

               return null;
            case 1:
               if (this.page.eos() != 0) {
                  this.totalSamplesInStream = this.page.granulepos();
               }

               return this.page;
            default:
               throw new IllegalStateException("Unknown page decode result: " + local1_1_m069106c9b0bf9b63);
         }
      }
   }

   private static boolean isError(int arg0_m61bf02a50a2f9530) {
      return arg0_m61bf02a50a2f9530 < 0;
   }

   private long getSamplesToWrite(int arg0_m972ad50c88810066) {
      long local2_1_m972ad50c88810066 = this.samplesWritten + arg0_m972ad50c88810066;
      long local4_2_m972ad50c88810066;
      if (local2_1_m972ad50c88810066 > this.totalSamplesInStream) {
         local4_2_m972ad50c88810066 = this.totalSamplesInStream - this.samplesWritten;
         this.samplesWritten = this.totalSamplesInStream;
      } else {
         this.samplesWritten = local2_1_m972ad50c88810066;
         local4_2_m972ad50c88810066 = arg0_m972ad50c88810066;
      }

      return local4_2_m972ad50c88810066;
   }

   private static void copyStereo(
      float[] arg0_m16190074d3080165,
      int arg1_m16190074d3080165,
      float[] arg2_m16190074d3080165,
      int arg3_m16190074d3080165,
      long arg4_m16190074d3080165,
      FloatConsumer arg5_m16190074d3080165
   ) {
      for (int local7_1_m16190074d3080165 = 0; local7_1_m16190074d3080165 < arg4_m16190074d3080165; local7_1_m16190074d3080165++) {
         arg5_m16190074d3080165.accept(arg0_m16190074d3080165[arg1_m16190074d3080165 + local7_1_m16190074d3080165]);
         arg5_m16190074d3080165.accept(arg2_m16190074d3080165[arg3_m16190074d3080165 + local7_1_m16190074d3080165]);
      }
   }

   private boolean readToBuffer() throws IOException {
      int local1_1_m19c015010d114303 = this.syncState.buffer(8192);
      byte[] local2_2_m19c015010d114303 = this.syncState.data;
      int local3_3_m19c015010d114303 = this.input.read(local2_2_m19c015010d114303, local1_1_m19c015010d114303, 8192);
      if (local3_3_m19c015010d114303 == -1) {
         return false;
      }

      this.syncState.wrote(local3_3_m19c015010d114303);
      return true;
   }

   @Override
   public boolean readChunk(FloatConsumer arg0_mc3b7e2909f2d019c) throws IOException {
      float[][][] local2_1_mc3b7e2909f2d019c = new float[1][][];
      int[] local3_2_mc3b7e2909f2d019c = new int[this.info.channels];
      Packet local4_3_mc3b7e2909f2d019c = this.readPacket();
      if (local4_3_mc3b7e2909f2d019c == null) {
         return false;
      }

      if (isError(this.block.synthesis(local4_3_mc3b7e2909f2d019c))) {
         throw new IOException("Can't decode audio packet");
      }

      this.dspState.synthesis_blockin(this.block);

      int local5_7_mc3b7e2909f2d019c;
      while ((local5_7_mc3b7e2909f2d019c = this.dspState.synthesis_pcmout(local2_1_mc3b7e2909f2d019c, local3_2_mc3b7e2909f2d019c)) > 0) {
         float[][] local6_8_mc3b7e2909f2d019c = local2_1_mc3b7e2909f2d019c[0];
         long local7_9_mc3b7e2909f2d019c = this.getSamplesToWrite(local5_7_mc3b7e2909f2d019c);
         switch (this.info.channels) {
            case 1:
               copyMono(local6_8_mc3b7e2909f2d019c[0], local3_2_mc3b7e2909f2d019c[0], local7_9_mc3b7e2909f2d019c, arg0_mc3b7e2909f2d019c);
               break;
            case 2:
               copyStereo(
                  local6_8_mc3b7e2909f2d019c[0],
                  local3_2_mc3b7e2909f2d019c[0],
                  local6_8_mc3b7e2909f2d019c[1],
                  local3_2_mc3b7e2909f2d019c[1],
                  local7_9_mc3b7e2909f2d019c,
                  arg0_mc3b7e2909f2d019c
               );
               break;
            default:
               copyAnyChannels(local6_8_mc3b7e2909f2d019c, this.info.channels, local3_2_mc3b7e2909f2d019c, local7_9_mc3b7e2909f2d019c, arg0_mc3b7e2909f2d019c);
         }

         this.dspState.synthesis_read(local5_7_mc3b7e2909f2d019c);
      }

      return true;
   }

   private static void copyMono(float[] arg0_mf9cc7edd5846fe5a, int arg1_mf9cc7edd5846fe5a, long arg2_mf9cc7edd5846fe5a, FloatConsumer arg3_mf9cc7edd5846fe5a) {
      for (int local5_1_mf9cc7edd5846fe5a = arg1_mf9cc7edd5846fe5a;
         local5_1_mf9cc7edd5846fe5a < arg1_mf9cc7edd5846fe5a + arg2_mf9cc7edd5846fe5a;
         local5_1_mf9cc7edd5846fe5a++
      ) {
         arg3_mf9cc7edd5846fe5a.accept(arg0_mf9cc7edd5846fe5a[local5_1_mf9cc7edd5846fe5a]);
      }
   }

   public JOrbisAudioStream(InputStream arg0_m75041222bbe220a4) throws IOException {
      this.input = arg0_m75041222bbe220a4;
      Comment local2_1_m75041222bbe220a4 = new Comment();
      Page local3_2_m75041222bbe220a4 = this.readPage();
      if (local3_2_m75041222bbe220a4 == null) {
         throw new IOException("Invalid Ogg file - can't find first page");
      }

      Packet local4_4_m75041222bbe220a4 = this.readIdentificationPacket(local3_2_m75041222bbe220a4);
      if (isError(this.info.synthesis_headerin(local2_1_m75041222bbe220a4, local4_4_m75041222bbe220a4))) {
         throw new IOException("Invalid Ogg identification packet");
      }

      for (int local5_6_m75041222bbe220a4 = 0; local5_6_m75041222bbe220a4 < 2; local5_6_m75041222bbe220a4++) {
         local4_4_m75041222bbe220a4 = this.readPacket();
         if (local4_4_m75041222bbe220a4 == null) {
            throw new IOException("Unexpected end of Ogg stream");
         }

         if (isError(this.info.synthesis_headerin(local2_1_m75041222bbe220a4, local4_4_m75041222bbe220a4))) {
            throw new IOException("Invalid Ogg header packet " + local5_6_m75041222bbe220a4);
         }
      }

      this.dspState.synthesis_init(this.info);
      this.block.init(this.dspState);
      this.audioFormat = new AudioFormat(this.info.rate, 16, this.info.channels, true, false);
   }

   @Override
   public AudioFormat getFormat() {
      return this.audioFormat;
   }
}

package com.mojang.blaze3d.audio;

import java.nio.ByteBuffer;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import javax.sound.sampled.AudioFormat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.openal.AL10;

@OnlyIn(Dist.CLIENT)
public class SoundBuffer {
   @Nullable
   private ByteBuffer data;
   private final AudioFormat format;
   private boolean hasAlBuffer;
   private int alBuffer;

   public void discardAlBuffer() {
      if (this.hasAlBuffer) {
         AL10.alDeleteBuffers(new int[]{this.alBuffer});
         if (OpenAlUtil.checkALError("Deleting stream buffers")) {
            return;
         }
      }

      this.hasAlBuffer = false;
   }

   public SoundBuffer(ByteBuffer arg0_m9d89fd258dc24219, AudioFormat arg1_m9d89fd258dc24219) {
      this.data = arg0_m9d89fd258dc24219;
      this.format = arg1_m9d89fd258dc24219;
   }

   OptionalInt getAlBuffer() {
      if (!this.hasAlBuffer) {
         if (this.data == null) {
            return OptionalInt.empty();
         }

         int local1_2_m0135138c6f0d7ac3 = OpenAlUtil.audioFormatToOpenAl(this.format);
         int[] local2_3_m0135138c6f0d7ac3 = new int[1];
         AL10.alGenBuffers(local2_3_m0135138c6f0d7ac3);
         if (OpenAlUtil.checkALError("Creating buffer")) {
            return OptionalInt.empty();
         }

         AL10.alBufferData(local2_3_m0135138c6f0d7ac3[0], local1_2_m0135138c6f0d7ac3, this.data, (int)this.format.getSampleRate());
         if (OpenAlUtil.checkALError("Assigning buffer data")) {
            return OptionalInt.empty();
         }

         this.alBuffer = local2_3_m0135138c6f0d7ac3[0];
         this.hasAlBuffer = true;
         this.data = null;
      }

      return OptionalInt.of(this.alBuffer);
   }

   public OptionalInt releaseAlBuffer() {
      OptionalInt local1_1_mb4dab6f14c961257 = this.getAlBuffer();
      this.hasAlBuffer = false;
      return local1_1_mb4dab6f14c961257;
   }
}

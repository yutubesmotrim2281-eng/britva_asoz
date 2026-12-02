package com.mojang.blaze3d.audio;

import com.mojang.logging.LogUtils;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioFormat.Encoding;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class OpenAlUtil {
   private static final Logger LOGGER = LogUtils.getLogger();

   static boolean checkALError(String arg0_m3698c4170fec7f5b) {
      int local1_1_m3698c4170fec7f5b = AL10.alGetError();
      if (local1_1_m3698c4170fec7f5b != 0) {
         LOGGER.error("{}: {}", arg0_m3698c4170fec7f5b, alErrorToString(local1_1_m3698c4170fec7f5b));
         return true;
      } else {
         return false;
      }
   }

   static int audioFormatToOpenAl(AudioFormat arg0_m4eb79ccb71dee7df) {
      Encoding local1_1_m4eb79ccb71dee7df = arg0_m4eb79ccb71dee7df.getEncoding();
      int local2_2_m4eb79ccb71dee7df = arg0_m4eb79ccb71dee7df.getChannels();
      int local3_3_m4eb79ccb71dee7df = arg0_m4eb79ccb71dee7df.getSampleSizeInBits();
      if (local1_1_m4eb79ccb71dee7df.equals(Encoding.PCM_UNSIGNED) || local1_1_m4eb79ccb71dee7df.equals(Encoding.PCM_SIGNED)) {
         if (local2_2_m4eb79ccb71dee7df == 1) {
            if (local3_3_m4eb79ccb71dee7df == 8) {
               return 4352;
            }

            if (local3_3_m4eb79ccb71dee7df == 16) {
               return 4353;
            }
         } else if (local2_2_m4eb79ccb71dee7df == 2) {
            if (local3_3_m4eb79ccb71dee7df == 8) {
               return 4354;
            }

            if (local3_3_m4eb79ccb71dee7df == 16) {
               return 4355;
            }
         }
      }

      throw new IllegalArgumentException("Invalid audio format: " + arg0_m4eb79ccb71dee7df);
   }

   static boolean checkALCError(long arg0_m04a084543f05588f, String arg1_m04a084543f05588f) {
      int local3_1_m04a084543f05588f = ALC10.alcGetError(arg0_m04a084543f05588f);
      if (local3_1_m04a084543f05588f != 0) {
         LOGGER.error("{} ({}): {}", arg1_m04a084543f05588f, arg0_m04a084543f05588f, alcErrorToString(local3_1_m04a084543f05588f));
         return true;
      } else {
         return false;
      }
   }

   private static String alErrorToString(int arg0_m0946eb26d2af52d0) {
      switch (arg0_m0946eb26d2af52d0) {
         case 40961:
            return "Invalid name parameter.";
         case 40962:
            return "Invalid enumerated parameter value.";
         case 40963:
            return "Invalid parameter parameter value.";
         case 40964:
            return "Invalid operation.";
         case 40965:
            return "Unable to allocate memory.";
         default:
            return "An unrecognized error occurred.";
      }
   }

   private static String alcErrorToString(int arg0_me6c21202926394bb) {
      switch (arg0_me6c21202926394bb) {
         case 40961:
            return "Invalid device.";
         case 40962:
            return "Invalid context.";
         case 40963:
            return "Illegal enum.";
         case 40964:
            return "Invalid value.";
         case 40965:
            return "Unable to allocate memory.";
         default:
            return "An unrecognized error occurred.";
      }
   }
}

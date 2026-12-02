package net.minecraft.client.gui.font.providers;

import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.freetype.FT_Vector;
import org.lwjgl.util.freetype.FreeType;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class FreeTypeUtil {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final Object LIBRARY_LOCK = new Object();
   private static long library = 0L;

   public static void destroy() {
      synchronized (LIBRARY_LOCK) {
         if (library != 0L) {
            FreeType.FT_Done_Library(library);
            library = 0L;
         }
      }
   }

   public static FT_Vector setVector(FT_Vector arg0_m56ac7a65afcc8708, float arg1_m56ac7a65afcc8708, float arg2_m56ac7a65afcc8708) {
      long local3_1_m56ac7a65afcc8708 = Math.round(arg1_m56ac7a65afcc8708 * 64.0F);
      long local5_2_m56ac7a65afcc8708 = Math.round(arg2_m56ac7a65afcc8708 * 64.0F);
      return arg0_m56ac7a65afcc8708.set(local3_1_m56ac7a65afcc8708, local5_2_m56ac7a65afcc8708);
   }

   public static boolean checkError(int arg0_m1a48b6883d055fd3, String arg1_m1a48b6883d055fd3) {
      if (arg0_m1a48b6883d055fd3 != 0) {
         LOGGER.error("FreeType error: {} ({})", describeError(arg0_m1a48b6883d055fd3), arg1_m1a48b6883d055fd3);
         return true;
      } else {
         return false;
      }
   }

   public static float x(FT_Vector arg0_m92d6508882ab3e42) {
      return (float)arg0_m92d6508882ab3e42.x() / 64.0F;
   }

   public static void assertError(int arg0_mc3521cd3c10a641d, String arg1_mc3521cd3c10a641d) {
      if (arg0_mc3521cd3c10a641d != 0) {
         throw new IllegalStateException("FreeType error: " + describeError(arg0_mc3521cd3c10a641d) + " (" + arg1_mc3521cd3c10a641d + ")");
      }
   }

   public static long getLibrary() {
      synchronized (LIBRARY_LOCK) {
         if (library == 0L) {
            try (MemoryStack local1_1_m1a8de4241c4961fa = MemoryStack.stackPush()) {
               PointerBuffer local2_2_m1a8de4241c4961fa = local1_1_m1a8de4241c4961fa.mallocPointer(1);
               assertError(FreeType.FT_Init_FreeType(local2_2_m1a8de4241c4961fa), "Initializing FreeType library");
               library = local2_2_m1a8de4241c4961fa.get();
            }
         }

         return library;
      }
   }

   private static String describeError(int arg0_mb945c4c09eda0a36) {
      String local1_1_mb945c4c09eda0a36 = FreeType.FT_Error_String(arg0_mb945c4c09eda0a36);
      return local1_1_mb945c4c09eda0a36 != null ? local1_1_mb945c4c09eda0a36 : "Unrecognized error: 0x" + Integer.toHexString(arg0_mb945c4c09eda0a36);
   }
}

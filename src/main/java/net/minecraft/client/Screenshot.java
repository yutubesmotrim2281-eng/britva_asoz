package net.minecraft.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class Screenshot {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final String SCREENSHOT_DIR = "screenshots";
   private int rowHeight;
   private final DataOutputStream outputStream;
   private final byte[] bytes;
   private final int width;
   private final int height;
   private File file;

   public static void grab(
      File arg0_m36dab0cdf1abf160, @Nullable String arg1_m36dab0cdf1abf160, RenderTarget arg2_m36dab0cdf1abf160, Consumer<Component> arg3_m36dab0cdf1abf160
   ) {
      if (!RenderSystem.isOnRenderThread()) {
         RenderSystem.recordRenderCall(() -> _grab(arg0_m36dab0cdf1abf160, arg1_m36dab0cdf1abf160, arg2_m36dab0cdf1abf160, arg3_m36dab0cdf1abf160));
      } else {
         _grab(arg0_m36dab0cdf1abf160, arg1_m36dab0cdf1abf160, arg2_m36dab0cdf1abf160, arg3_m36dab0cdf1abf160);
      }
   }

   public static NativeImage takeScreenshot(RenderTarget arg0_m6a2be88535493ea5) {
      int local1_1_m6a2be88535493ea5 = arg0_m6a2be88535493ea5.width;
      int local2_2_m6a2be88535493ea5 = arg0_m6a2be88535493ea5.height;
      NativeImage local3_3_m6a2be88535493ea5 = new NativeImage(local1_1_m6a2be88535493ea5, local2_2_m6a2be88535493ea5, false);
      RenderSystem.bindTexture(arg0_m6a2be88535493ea5.getColorTextureId());
      local3_3_m6a2be88535493ea5.downloadTexture(0, true);
      local3_3_m6a2be88535493ea5.flipY();
      return local3_3_m6a2be88535493ea5;
   }

   public void addRegion(
      ByteBuffer arg0_m1dab19278c448556, int arg1_m1dab19278c448556, int arg2_m1dab19278c448556, int arg3_m1dab19278c448556, int arg4_m1dab19278c448556
   ) {
      int local6_1_m1dab19278c448556 = arg3_m1dab19278c448556;
      int local7_2_m1dab19278c448556 = arg4_m1dab19278c448556;
      if (arg3_m1dab19278c448556 > this.width - arg1_m1dab19278c448556) {
         local6_1_m1dab19278c448556 = this.width - arg1_m1dab19278c448556;
      }

      if (arg4_m1dab19278c448556 > this.height - arg2_m1dab19278c448556) {
         local7_2_m1dab19278c448556 = this.height - arg2_m1dab19278c448556;
      }

      this.rowHeight = local7_2_m1dab19278c448556;

      for (int local8_5_m1dab19278c448556 = 0; local8_5_m1dab19278c448556 < local7_2_m1dab19278c448556; local8_5_m1dab19278c448556++) {
         arg0_m1dab19278c448556.position(
            (arg4_m1dab19278c448556 - local7_2_m1dab19278c448556) * arg3_m1dab19278c448556 * 3 + local8_5_m1dab19278c448556 * arg3_m1dab19278c448556 * 3
         );
         int local9_6_m1dab19278c448556 = (arg1_m1dab19278c448556 + local8_5_m1dab19278c448556 * this.width) * 3;
         arg0_m1dab19278c448556.get(this.bytes, local9_6_m1dab19278c448556, local6_1_m1dab19278c448556 * 3);
      }
   }

   public Screenshot(File arg0_m9f4a937a689b9f06, int arg1_m9f4a937a689b9f06, int arg2_m9f4a937a689b9f06, int arg3_m9f4a937a689b9f06) throws IOException {
      this.width = arg1_m9f4a937a689b9f06;
      this.height = arg2_m9f4a937a689b9f06;
      this.rowHeight = arg3_m9f4a937a689b9f06;
      File local5_1_m9f4a937a689b9f06 = new File(arg0_m9f4a937a689b9f06, "screenshots");
      local5_1_m9f4a937a689b9f06.mkdir();
      String local6_2_m9f4a937a689b9f06 = "huge_" + Util.getFilenameFormattedDateTime();
      int local7_3_m9f4a937a689b9f06 = 1;

      while (
         (this.file = new File(
               local5_1_m9f4a937a689b9f06, local6_2_m9f4a937a689b9f06 + (local7_3_m9f4a937a689b9f06 == 1 ? "" : "_" + local7_3_m9f4a937a689b9f06) + ".tga"
            ))
            .exists()
      ) {
         local7_3_m9f4a937a689b9f06++;
      }

      byte[] local8_8_m9f4a937a689b9f06 = new byte[18];
      local8_8_m9f4a937a689b9f06[2] = 2;
      local8_8_m9f4a937a689b9f06[12] = (byte)(arg1_m9f4a937a689b9f06 % 256);
      local8_8_m9f4a937a689b9f06[13] = (byte)(arg1_m9f4a937a689b9f06 / 256);
      local8_8_m9f4a937a689b9f06[14] = (byte)(arg2_m9f4a937a689b9f06 % 256);
      local8_8_m9f4a937a689b9f06[15] = (byte)(arg2_m9f4a937a689b9f06 / 256);
      local8_8_m9f4a937a689b9f06[16] = 24;
      this.bytes = new byte[arg1_m9f4a937a689b9f06 * arg3_m9f4a937a689b9f06 * 3];
      this.outputStream = new DataOutputStream(new FileOutputStream(this.file));
      this.outputStream.write(local8_8_m9f4a937a689b9f06);
   }

   public static void grab(File arg0_m38ec07bfaede62cc, RenderTarget arg1_m38ec07bfaede62cc, Consumer<Component> arg2_m38ec07bfaede62cc) {
      grab(arg0_m38ec07bfaede62cc, null, arg1_m38ec07bfaede62cc, arg2_m38ec07bfaede62cc);
   }

   public void saveRow() throws IOException {
      this.outputStream.write(this.bytes, 0, this.width * 3 * this.rowHeight);
   }

   private static File getFile(File arg0_mef2dab27cc793ab5) {
      String local1_1_mef2dab27cc793ab5 = Util.getFilenameFormattedDateTime();
      int local2_2_mef2dab27cc793ab5 = 1;

      while (true) {
         File local3_5_mef2dab27cc793ab5 = new File(
            arg0_mef2dab27cc793ab5, local1_1_mef2dab27cc793ab5 + (local2_2_mef2dab27cc793ab5 == 1 ? "" : "_" + local2_2_mef2dab27cc793ab5) + ".png"
         );
         if (!local3_5_mef2dab27cc793ab5.exists()) {
            return local3_5_mef2dab27cc793ab5;
         }

         local2_2_mef2dab27cc793ab5++;
      }
   }

   private static void _grab(
      File arg0_m249838930d804d68, @Nullable String arg1_m249838930d804d68, RenderTarget arg2_m249838930d804d68, Consumer<Component> arg3_m249838930d804d68
   ) {
      NativeImage local4_1_m249838930d804d68 = takeScreenshot(arg2_m249838930d804d68);
      File local5_2_m249838930d804d68 = new File(arg0_m249838930d804d68, "screenshots");
      local5_2_m249838930d804d68.mkdir();
      File local6_3_m249838930d804d68;
      if (arg1_m249838930d804d68 == null) {
         local6_3_m249838930d804d68 = getFile(local5_2_m249838930d804d68);
      } else {
         local6_3_m249838930d804d68 = new File(local5_2_m249838930d804d68, arg1_m249838930d804d68);
      }

      Util.ioPool()
         .execute(
            () -> {
               try {
                  local4_1_m249838930d804d68.writeToFile(local6_3_m249838930d804d68);
                  Component local3_1_ma82cf886479d9936 = Component.literal(local6_3_m249838930d804d68.getName())
                     .withStyle(ChatFormatting.UNDERLINE)
                     .withStyle(
                        arg1_ma48d86e9c67491b9 -> arg1_ma48d86e9c67491b9.withClickEvent(
                           new ClickEvent(ClickEvent.Action.OPEN_FILE, local6_3_m249838930d804d68.getAbsolutePath())
                        )
                     );
                  arg3_m249838930d804d68.accept(Component.translatable("screenshot.success", local3_1_ma82cf886479d9936));
               } catch (Exception local3_4_ma82cf886479d9936) {
                  LOGGER.warn("Couldn't save screenshot", local3_4_ma82cf886479d9936);
                  arg3_m249838930d804d68.accept(Component.translatable("screenshot.failure", local3_4_ma82cf886479d9936.getMessage()));
               } finally {
                  local4_1_m249838930d804d68.close();
               }
            }
         );
   }

   public File close() throws IOException {
      this.outputStream.close();
      return this.file;
   }
}

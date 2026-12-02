package net.minecraft.client.server;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import net.minecraft.DefaultUncaughtExceptionHandler;

@OnlyIn(Dist.CLIENT)
public class LanServerPinger extends Thread {
   private static final AtomicInteger UNIQUE_THREAD_ID = new AtomicInteger(0);
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final String MULTICAST_GROUP = "224.0.2.60";
   public static final int PING_PORT = 4445;
   private static final long PING_INTERVAL = 1500L;
   private final String motd;
   private final DatagramSocket socket;
   private boolean isRunning = true;
   private final String serverAddress;

   @Override
   public void interrupt() {
      super.interrupt();
      this.isRunning = false;
   }

   public static String parseMotd(String arg0_ma3cbb69087450d99) {
      int local1_1_ma3cbb69087450d99 = arg0_ma3cbb69087450d99.indexOf("[MOTD]");
      if (local1_1_ma3cbb69087450d99 < 0) {
         return "missing no";
      }

      int local2_3_ma3cbb69087450d99 = arg0_ma3cbb69087450d99.indexOf("[/MOTD]", local1_1_ma3cbb69087450d99 + "[MOTD]".length());
      return local2_3_ma3cbb69087450d99 < local1_1_ma3cbb69087450d99
         ? "missing no"
         : arg0_ma3cbb69087450d99.substring(local1_1_ma3cbb69087450d99 + "[MOTD]".length(), local2_3_ma3cbb69087450d99);
   }

   @Override
   public void run() {
      String local1_1_mc5d8c71e624ebed2 = createPingString(this.motd, this.serverAddress);
      byte[] local2_2_mc5d8c71e624ebed2 = local1_1_mc5d8c71e624ebed2.getBytes(StandardCharsets.UTF_8);

      while (!this.isInterrupted() && this.isRunning) {
         try {
            InetAddress local3_4_mc5d8c71e624ebed2 = InetAddress.getByName("224.0.2.60");
            DatagramPacket local4_5_mc5d8c71e624ebed2 = new DatagramPacket(
               local2_2_mc5d8c71e624ebed2, local2_2_mc5d8c71e624ebed2.length, local3_4_mc5d8c71e624ebed2, 4445
            );
            this.socket.send(local4_5_mc5d8c71e624ebed2);
         } catch (IOException local3_8_mc5d8c71e624ebed2) {
            LOGGER.warn("LanServerPinger: {}", local3_8_mc5d8c71e624ebed2.getMessage());
            break;
         }

         try {
            sleep(1500L);
         } catch (InterruptedException var5) {
         }
      }
   }

   public LanServerPinger(String arg0_mf2a481d29c247dd0, String arg1_mf2a481d29c247dd0) throws IOException {
      super("LanServerPinger #" + UNIQUE_THREAD_ID.incrementAndGet());
      this.motd = arg0_mf2a481d29c247dd0;
      this.serverAddress = arg1_mf2a481d29c247dd0;
      this.setDaemon(true);
      this.setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandler(LOGGER));
      this.socket = new DatagramSocket();
   }

   public static String createPingString(String arg0_m44c9ce506145024e, String arg1_m44c9ce506145024e) {
      return "[MOTD]" + arg0_m44c9ce506145024e + "[/MOTD][AD]" + arg1_m44c9ce506145024e + "[/AD]";
   }

   public static String parseAddress(String arg0_m4ec366f77e630b02) {
      int local1_1_m4ec366f77e630b02 = arg0_m4ec366f77e630b02.indexOf("[/MOTD]");
      if (local1_1_m4ec366f77e630b02 < 0) {
         return null;
      }

      int local2_3_m4ec366f77e630b02 = arg0_m4ec366f77e630b02.indexOf("[/MOTD]", local1_1_m4ec366f77e630b02 + "[/MOTD]".length());
      if (local2_3_m4ec366f77e630b02 >= 0) {
         return null;
      }

      int local3_5_m4ec366f77e630b02 = arg0_m4ec366f77e630b02.indexOf("[AD]", local1_1_m4ec366f77e630b02 + "[/MOTD]".length());
      if (local3_5_m4ec366f77e630b02 < 0) {
         return null;
      }

      int local4_7_m4ec366f77e630b02 = arg0_m4ec366f77e630b02.indexOf("[/AD]", local3_5_m4ec366f77e630b02 + "[AD]".length());
      return local4_7_m4ec366f77e630b02 < local3_5_m4ec366f77e630b02
         ? null
         : arg0_m4ec366f77e630b02.substring(local3_5_m4ec366f77e630b02 + "[AD]".length(), local4_7_m4ec366f77e630b02);
   }
}

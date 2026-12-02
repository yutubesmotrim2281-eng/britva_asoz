package net.minecraft.server.rcon.thread;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.ServerInterface;
import net.minecraft.server.dedicated.DedicatedServerProperties;
import org.slf4j.Logger;

public class RconThread extends GenericThread {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final ServerSocket socket;
   private final String rconPassword;
   private final List<RconClient> clients = Lists.newArrayList();
   private final ServerInterface serverInterface;

   private void clearClients() {
      this.clients.removeIf(arg0_m69955bce59d6e8f7 -> !arg0_m69955bce59d6e8f7.isRunning());
   }

   @Nullable
   public static RconThread create(ServerInterface arg0_m4c64bcc50868c3bb) {
      DedicatedServerProperties local1_1_m4c64bcc50868c3bb = arg0_m4c64bcc50868c3bb.getProperties();
      String local2_2_m4c64bcc50868c3bb = arg0_m4c64bcc50868c3bb.getServerIp();
      if (local2_2_m4c64bcc50868c3bb.isEmpty()) {
         local2_2_m4c64bcc50868c3bb = "0.0.0.0";
      }

      int local3_4_m4c64bcc50868c3bb = local1_1_m4c64bcc50868c3bb.rconPort;
      if (0 < local3_4_m4c64bcc50868c3bb && 65535 >= local3_4_m4c64bcc50868c3bb) {
         String local4_5_m4c64bcc50868c3bb = local1_1_m4c64bcc50868c3bb.rconPassword;
         if (local4_5_m4c64bcc50868c3bb.isEmpty()) {
            LOGGER.warn("No rcon password set in server.properties, rcon disabled!");
            return null;
         }

         try {
            ServerSocket local5_7_m4c64bcc50868c3bb = new ServerSocket(local3_4_m4c64bcc50868c3bb, 0, InetAddress.getByName(local2_2_m4c64bcc50868c3bb));
            local5_7_m4c64bcc50868c3bb.setSoTimeout(500);
            RconThread local6_8_m4c64bcc50868c3bb = new RconThread(arg0_m4c64bcc50868c3bb, local5_7_m4c64bcc50868c3bb, local4_5_m4c64bcc50868c3bb);
            if (!local6_8_m4c64bcc50868c3bb.start()) {
               return null;
            }

            LOGGER.info("RCON running on {}:{}", local2_2_m4c64bcc50868c3bb, local3_4_m4c64bcc50868c3bb);
            return local6_8_m4c64bcc50868c3bb;
         } catch (IOException local5_13_m4c64bcc50868c3bb) {
            LOGGER.warn("Unable to initialise RCON on {}:{}", local2_2_m4c64bcc50868c3bb, local3_4_m4c64bcc50868c3bb, local5_13_m4c64bcc50868c3bb);
            return null;
         }
      } else {
         LOGGER.warn("Invalid rcon port {} found in server.properties, rcon disabled!", local3_4_m4c64bcc50868c3bb);
         return null;
      }
   }

   @Override
   public void stop() {
      this.running = false;
      this.closeSocket(this.socket);
      super.stop();

      for (RconClient local2_2_mf941f70b109c5710 : this.clients) {
         if (local2_2_mf941f70b109c5710.isRunning()) {
            local2_2_mf941f70b109c5710.stop();
         }
      }

      this.clients.clear();
   }

   private void closeSocket(ServerSocket arg0_mdec12670cfdd4b62) {
      LOGGER.debug("closeSocket: {}", arg0_mdec12670cfdd4b62);

      try {
         arg0_mdec12670cfdd4b62.close();
      } catch (IOException local2_4_mdec12670cfdd4b62) {
         LOGGER.warn("Failed to close socket", local2_4_mdec12670cfdd4b62);
      }
   }

   @Override
   public void run() {
      try {
         while (this.running) {
            try {
               Socket local1_2_m86bf2fc6d4015db3 = this.socket.accept();
               RconClient local2_3_m86bf2fc6d4015db3 = new RconClient(this.serverInterface, this.rconPassword, local1_2_m86bf2fc6d4015db3);
               local2_3_m86bf2fc6d4015db3.start();
               this.clients.add(local2_3_m86bf2fc6d4015db3);
               this.clearClients();
            } catch (SocketTimeoutException local1_6_m86bf2fc6d4015db3) {
               this.clearClients();
            } catch (IOException local1_9_m86bf2fc6d4015db3) {
               if (this.running) {
                  LOGGER.info("IO exception: ", local1_9_m86bf2fc6d4015db3);
               }
            }
         }
      } finally {
         this.closeSocket(this.socket);
      }
   }

   private RconThread(ServerInterface arg0_mb58d5113b67cf2ea, ServerSocket arg1_mb58d5113b67cf2ea, String arg2_mb58d5113b67cf2ea) {
      super("RCON Listener");
      this.serverInterface = arg0_mb58d5113b67cf2ea;
      this.socket = arg1_mb58d5113b67cf2ea;
      this.rconPassword = arg2_mb58d5113b67cf2ea;
   }
}

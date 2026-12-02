package net.minecraft.server.rcon.thread;

import com.mojang.logging.LogUtils;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import net.minecraft.server.ServerInterface;
import net.minecraft.server.rcon.PktUtils;
import org.slf4j.Logger;

public class RconClient extends GenericThread {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int SERVERDATA_AUTH = 3;
   private static final int SERVERDATA_EXECCOMMAND = 2;
   private static final int SERVERDATA_RESPONSE_VALUE = 0;
   private static final int SERVERDATA_AUTH_RESPONSE = 2;
   private static final int SERVERDATA_AUTH_FAILURE = -1;
   private boolean authed;
   private final Socket client;
   private final byte[] buf = new byte[1460];
   private final String rconPassword;
   private final ServerInterface serverInterface;

   private void sendAuthFailure() throws IOException {
      this.send(-1, 2, "");
   }

   @Override
   public void stop() {
      this.running = false;
      this.closeSocket();
      super.stop();
   }

   private void sendCmdResponse(int arg0_mbfae4807afc941f5, String arg1_mbfae4807afc941f5) throws IOException {
      int local3_1_mbfae4807afc941f5 = arg1_mbfae4807afc941f5.length();

      do {
         int local4_4_mbfae4807afc941f5 = 4096 <= local3_1_mbfae4807afc941f5 ? 4096 : local3_1_mbfae4807afc941f5;
         this.send(arg0_mbfae4807afc941f5, 0, arg1_mbfae4807afc941f5.substring(0, local4_4_mbfae4807afc941f5));
         arg1_mbfae4807afc941f5 = arg1_mbfae4807afc941f5.substring(local4_4_mbfae4807afc941f5);
         local3_1_mbfae4807afc941f5 = arg1_mbfae4807afc941f5.length();
      } while (0 != local3_1_mbfae4807afc941f5);
   }

   RconClient(ServerInterface arg0_m2d4b78b234db73a3, String arg1_m2d4b78b234db73a3, Socket arg2_m2d4b78b234db73a3) {
      super("RCON Client " + arg2_m2d4b78b234db73a3.getInetAddress());
      this.serverInterface = arg0_m2d4b78b234db73a3;
      this.client = arg2_m2d4b78b234db73a3;

      try {
         this.client.setSoTimeout(0);
      } catch (Exception local4_4_m2d4b78b234db73a3) {
         this.running = false;
      }

      this.rconPassword = arg1_m2d4b78b234db73a3;
   }

   private void closeSocket() {
      try {
         this.client.close();
      } catch (IOException local1_3_me72fc19e7ba1bee6) {
         LOGGER.warn("Failed to close socket", local1_3_me72fc19e7ba1bee6);
      }
   }

   private void send(int arg0_m467199bc7dcfe7c2, int arg1_m467199bc7dcfe7c2, String arg2_m467199bc7dcfe7c2) throws IOException {
      ByteArrayOutputStream local4_1_m467199bc7dcfe7c2 = new ByteArrayOutputStream(1248);
      DataOutputStream local5_2_m467199bc7dcfe7c2 = new DataOutputStream(local4_1_m467199bc7dcfe7c2);
      byte[] local6_3_m467199bc7dcfe7c2 = arg2_m467199bc7dcfe7c2.getBytes(StandardCharsets.UTF_8);
      local5_2_m467199bc7dcfe7c2.writeInt(Integer.reverseBytes(local6_3_m467199bc7dcfe7c2.length + 10));
      local5_2_m467199bc7dcfe7c2.writeInt(Integer.reverseBytes(arg0_m467199bc7dcfe7c2));
      local5_2_m467199bc7dcfe7c2.writeInt(Integer.reverseBytes(arg1_m467199bc7dcfe7c2));
      local5_2_m467199bc7dcfe7c2.write(local6_3_m467199bc7dcfe7c2);
      local5_2_m467199bc7dcfe7c2.write(0);
      local5_2_m467199bc7dcfe7c2.write(0);
      this.client.getOutputStream().write(local4_1_m467199bc7dcfe7c2.toByteArray());
   }

   @Override
   public void run() {
      try {
         try {
            while (this.running) {
               BufferedInputStream local1_1_m13c76097d11cf71a = new BufferedInputStream(this.client.getInputStream());
               int local2_2_m13c76097d11cf71a = local1_1_m13c76097d11cf71a.read(this.buf, 0, 1460);
               if (10 > local2_2_m13c76097d11cf71a) {
                  return;
               }

               int local3_5_m13c76097d11cf71a = 0;
               int local4_6_m13c76097d11cf71a = PktUtils.intFromByteArray(this.buf, 0, local2_2_m13c76097d11cf71a);
               if (local4_6_m13c76097d11cf71a != local2_2_m13c76097d11cf71a - 4) {
                  return;
               }

               local3_5_m13c76097d11cf71a += 4;
               int local5_9_m13c76097d11cf71a = PktUtils.intFromByteArray(this.buf, local3_5_m13c76097d11cf71a, local2_2_m13c76097d11cf71a);
               local3_5_m13c76097d11cf71a += 4;
               int local6_10_m13c76097d11cf71a = PktUtils.intFromByteArray(this.buf, local3_5_m13c76097d11cf71a);
               local3_5_m13c76097d11cf71a += 4;
               switch (local6_10_m13c76097d11cf71a) {
                  case 2:
                     if (this.authed) {
                        String local7_12_m13c76097d11cf71a = PktUtils.stringFromByteArray(this.buf, local3_5_m13c76097d11cf71a, local2_2_m13c76097d11cf71a);

                        try {
                           this.sendCmdResponse(local5_9_m13c76097d11cf71a, this.serverInterface.runCommand(local7_12_m13c76097d11cf71a));
                        } catch (Exception local8_15_m13c76097d11cf71a) {
                           this.sendCmdResponse(
                              local5_9_m13c76097d11cf71a,
                              "Error executing: " + local7_12_m13c76097d11cf71a + " (" + local8_15_m13c76097d11cf71a.getMessage() + ")"
                           );
                        }
                        break;
                     }

                     this.sendAuthFailure();
                     break;
                  case 3:
                     String local7_19_m13c76097d11cf71a = PktUtils.stringFromByteArray(this.buf, local3_5_m13c76097d11cf71a, local2_2_m13c76097d11cf71a);
                     local3_5_m13c76097d11cf71a += local7_19_m13c76097d11cf71a.length();
                     if (!local7_19_m13c76097d11cf71a.isEmpty() && local7_19_m13c76097d11cf71a.equals(this.rconPassword)) {
                        this.authed = true;
                        this.send(local5_9_m13c76097d11cf71a, 2, "");
                        break;
                     }

                     this.authed = false;
                     this.sendAuthFailure();
                     break;
                  default:
                     this.sendCmdResponse(
                        local5_9_m13c76097d11cf71a, String.format(Locale.ROOT, "Unknown request %s", Integer.toHexString(local6_10_m13c76097d11cf71a))
                     );
               }
            }

            return;
         } catch (IOException var15) {
         } catch (Exception local1_26_m13c76097d11cf71a) {
            LOGGER.error("Exception whilst parsing RCON input", local1_26_m13c76097d11cf71a);
         }
      } finally {
         this.closeSocket();
         LOGGER.info("Thread {} shutting down", this.name);
         this.running = false;
      }
   }
}

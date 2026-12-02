package net.minecraft.client.server;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import net.minecraft.DefaultUncaughtExceptionHandler;

@OnlyIn(Dist.CLIENT)
public class LanServerDetection {
   static final AtomicInteger UNIQUE_THREAD_ID = new AtomicInteger(0);
   static final Logger LOGGER = LogUtils.getLogger();

   @OnlyIn(Dist.CLIENT)
   public static class LanServerDetector extends Thread {
      private final LanServerDetection.LanServerList serverList;
      private final InetAddress pingGroup;
      private final MulticastSocket socket;

      public LanServerDetector(LanServerDetection.LanServerList var1) throws IOException {
         super("LanServerDetector #" + LanServerDetection.UNIQUE_THREAD_ID.incrementAndGet());
         this.serverList = var1;
         this.setDaemon(true);
         this.setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandler(LanServerDetection.LOGGER));
         this.socket = new MulticastSocket(4445);
         this.pingGroup = InetAddress.getByName("224.0.2.60");
         this.socket.setSoTimeout(5000);
         this.socket.joinGroup(this.pingGroup);
      }

      @Override
      public void run() {
         byte[] var1 = new byte[1024];

         while (!this.isInterrupted()) {
            DatagramPacket var2 = new DatagramPacket(var1, var1.length);

            try {
               this.socket.receive(var2);
            } catch (SocketTimeoutException var5) {
               continue;
            } catch (IOException var6) {
               LanServerDetection.LOGGER.error("Couldn't ping server", var6);
               break;
            }

            String var3 = new String(var2.getData(), var2.getOffset(), var2.getLength(), StandardCharsets.UTF_8);
            LanServerDetection.LOGGER.debug("{}: {}", var2.getAddress(), var3);
            this.serverList.addServer(var3, var2.getAddress());
         }

         try {
            this.socket.leaveGroup(this.pingGroup);
         } catch (IOException var4) {
         }

         this.socket.close();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class LanServerList {
      private final List<LanServer> servers = Lists.newArrayList();
      private boolean isDirty;

      @Nullable
      public synchronized List<LanServer> takeDirtyServers() {
         if (this.isDirty) {
            List<LanServer> local1_1_mbad4357f42fa36aa = List.copyOf(this.servers);
            this.isDirty = false;
            return local1_1_mbad4357f42fa36aa;
         } else {
            return null;
         }
      }

      public synchronized void addServer(String arg0_m86343429414e9c2a, InetAddress arg1_m86343429414e9c2a) {
         String local3_1_m86343429414e9c2a = LanServerPinger.parseMotd(arg0_m86343429414e9c2a);
         String local4_2_m86343429414e9c2a = LanServerPinger.parseAddress(arg0_m86343429414e9c2a);
         if (local4_2_m86343429414e9c2a != null) {
            local4_2_m86343429414e9c2a = arg1_m86343429414e9c2a.getHostAddress() + ":" + local4_2_m86343429414e9c2a;
            boolean local5_3_m86343429414e9c2a = false;

            for (LanServer local7_5_m86343429414e9c2a : this.servers) {
               if (local7_5_m86343429414e9c2a.getAddress().equals(local4_2_m86343429414e9c2a)) {
                  local7_5_m86343429414e9c2a.updatePingTime();
                  local5_3_m86343429414e9c2a = true;
                  break;
               }
            }

            if (!local5_3_m86343429414e9c2a) {
               this.servers.add(new LanServer(local3_1_m86343429414e9c2a, local4_2_m86343429414e9c2a));
               this.isDirty = true;
            }
         }
      }
   }
}

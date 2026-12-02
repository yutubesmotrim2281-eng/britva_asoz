package net.minecraft.server.rcon.thread;

import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.PortUnreachableException;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.server.ServerInterface;
import net.minecraft.server.rcon.NetworkDataOutputStream;
import net.minecraft.server.rcon.PktUtils;
import net.minecraft.util.RandomSource;
import org.slf4j.Logger;

public class QueryThreadGs4 extends GenericThread {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String GAME_TYPE = "SMP";
   private static final String GAME_ID = "MINECRAFT";
   private static final long CHALLENGE_CHECK_INTERVAL = 30000L;
   private static final long RESPONSE_CACHE_TIME = 5000L;
   private long lastChallengeCheck;
   private final int port;
   private final int serverPort;
   private final int maxPlayers;
   private final String serverName;
   private final String worldName;
   private DatagramSocket socket;
   private final byte[] buffer = new byte[1460];
   private String hostIp;
   private String serverIp;
   private final Map<SocketAddress, QueryThreadGs4.RequestChallenge> validChallenges;
   private final NetworkDataOutputStream rulesResponse;
   private long lastRulesResponse;
   private final ServerInterface serverInterface;

   private QueryThreadGs4(ServerInterface arg0_m64984f8441699107, int arg1_m64984f8441699107) {
      super("Query Listener");
      this.serverInterface = arg0_m64984f8441699107;
      this.port = arg1_m64984f8441699107;
      this.serverIp = arg0_m64984f8441699107.getServerIp();
      this.serverPort = arg0_m64984f8441699107.getServerPort();
      this.serverName = arg0_m64984f8441699107.getServerName();
      this.maxPlayers = arg0_m64984f8441699107.getMaxPlayers();
      this.worldName = arg0_m64984f8441699107.getLevelIdName();
      this.lastRulesResponse = 0L;
      this.hostIp = "0.0.0.0";
      if (!this.serverIp.isEmpty() && !this.hostIp.equals(this.serverIp)) {
         this.hostIp = this.serverIp;
      } else {
         this.serverIp = "0.0.0.0";

         try {
            InetAddress local3_3_m64984f8441699107 = InetAddress.getLocalHost();
            this.hostIp = local3_3_m64984f8441699107.getHostAddress();
         } catch (UnknownHostException local3_6_m64984f8441699107) {
            LOGGER.warn("Unable to determine local host IP, please set server-ip in server.properties", local3_6_m64984f8441699107);
         }
      }

      this.rulesResponse = new NetworkDataOutputStream(1460);
      this.validChallenges = Maps.newHashMap();
   }

   @Nullable
   public static QueryThreadGs4 create(ServerInterface arg0_mc11fdcc60cbd8837) {
      int local1_1_mc11fdcc60cbd8837 = arg0_mc11fdcc60cbd8837.getProperties().queryPort;
      if (0 < local1_1_mc11fdcc60cbd8837 && 65535 >= local1_1_mc11fdcc60cbd8837) {
         QueryThreadGs4 local2_2_mc11fdcc60cbd8837 = new QueryThreadGs4(arg0_mc11fdcc60cbd8837, local1_1_mc11fdcc60cbd8837);
         return !local2_2_mc11fdcc60cbd8837.start() ? null : local2_2_mc11fdcc60cbd8837;
      } else {
         LOGGER.warn("Invalid query port {} found in server.properties (queries disabled)", local1_1_mc11fdcc60cbd8837);
         return null;
      }
   }

   private boolean initSocket() {
      try {
         this.socket = new DatagramSocket(this.port, InetAddress.getByName(this.serverIp));
         this.socket.setSoTimeout(500);
         return true;
      } catch (Exception local1_3_mac90e867975e08a9) {
         LOGGER.warn("Unable to initialise query system on {}:{}", this.serverIp, this.port, local1_3_mac90e867975e08a9);
         return false;
      }
   }

   private void sendChallenge(DatagramPacket arg0_m2ec5f7e49351833b) throws IOException {
      QueryThreadGs4.RequestChallenge local2_1_m2ec5f7e49351833b = new QueryThreadGs4.RequestChallenge(arg0_m2ec5f7e49351833b);
      this.validChallenges.put(arg0_m2ec5f7e49351833b.getSocketAddress(), local2_1_m2ec5f7e49351833b);
      this.sendTo(local2_1_m2ec5f7e49351833b.getChallengeBytes(), arg0_m2ec5f7e49351833b);
   }

   @Override
   public boolean start() {
      if (this.running) {
         return true;
      } else {
         return !this.initSocket() ? false : super.start();
      }
   }

   private boolean processPacket(DatagramPacket arg0_m8e0b8fdac8e16f2e) throws IOException {
      byte[] local2_1_m8e0b8fdac8e16f2e = arg0_m8e0b8fdac8e16f2e.getData();
      int local3_2_m8e0b8fdac8e16f2e = arg0_m8e0b8fdac8e16f2e.getLength();
      SocketAddress local4_3_m8e0b8fdac8e16f2e = arg0_m8e0b8fdac8e16f2e.getSocketAddress();
      LOGGER.debug("Packet len {} [{}]", local3_2_m8e0b8fdac8e16f2e, local4_3_m8e0b8fdac8e16f2e);
      if (3 <= local3_2_m8e0b8fdac8e16f2e && -2 == local2_1_m8e0b8fdac8e16f2e[0] && -3 == local2_1_m8e0b8fdac8e16f2e[1]) {
         LOGGER.debug("Packet '{}' [{}]", PktUtils.toHexString(local2_1_m8e0b8fdac8e16f2e[2]), local4_3_m8e0b8fdac8e16f2e);
         switch (local2_1_m8e0b8fdac8e16f2e[2]) {
            case 0:
               if (!this.validChallenge(arg0_m8e0b8fdac8e16f2e)) {
                  LOGGER.debug("Invalid challenge [{}]", local4_3_m8e0b8fdac8e16f2e);
                  return false;
               } else if (15 == local3_2_m8e0b8fdac8e16f2e) {
                  this.sendTo(this.buildRuleResponse(arg0_m8e0b8fdac8e16f2e), arg0_m8e0b8fdac8e16f2e);
                  LOGGER.debug("Rules [{}]", local4_3_m8e0b8fdac8e16f2e);
               } else {
                  NetworkDataOutputStream local5_7_m8e0b8fdac8e16f2e = new NetworkDataOutputStream(1460);
                  local5_7_m8e0b8fdac8e16f2e.write(0);
                  local5_7_m8e0b8fdac8e16f2e.writeBytes(this.getIdentBytes(arg0_m8e0b8fdac8e16f2e.getSocketAddress()));
                  local5_7_m8e0b8fdac8e16f2e.writeString(this.serverName);
                  local5_7_m8e0b8fdac8e16f2e.writeString("SMP");
                  local5_7_m8e0b8fdac8e16f2e.writeString(this.worldName);
                  local5_7_m8e0b8fdac8e16f2e.writeString(Integer.toString(this.serverInterface.getPlayerCount()));
                  local5_7_m8e0b8fdac8e16f2e.writeString(Integer.toString(this.maxPlayers));
                  local5_7_m8e0b8fdac8e16f2e.writeShort((short)this.serverPort);
                  local5_7_m8e0b8fdac8e16f2e.writeString(this.hostIp);
                  this.sendTo(local5_7_m8e0b8fdac8e16f2e.toByteArray(), arg0_m8e0b8fdac8e16f2e);
                  LOGGER.debug("Status [{}]", local4_3_m8e0b8fdac8e16f2e);
               }
            default:
               return true;
            case 9:
               this.sendChallenge(arg0_m8e0b8fdac8e16f2e);
               LOGGER.debug("Challenge [{}]", local4_3_m8e0b8fdac8e16f2e);
               return true;
         }
      } else {
         LOGGER.debug("Invalid packet [{}]", local4_3_m8e0b8fdac8e16f2e);
         return false;
      }
   }

   private void sendTo(byte[] arg0_mc03c51e16c655a62, DatagramPacket arg1_mc03c51e16c655a62) throws IOException {
      this.socket.send(new DatagramPacket(arg0_mc03c51e16c655a62, arg0_mc03c51e16c655a62.length, arg1_mc03c51e16c655a62.getSocketAddress()));
   }

   private byte[] buildRuleResponse(DatagramPacket arg0_m86bcbd935386f43e) throws IOException {
      long local2_1_m86bcbd935386f43e = Util.getMillis();
      if (local2_1_m86bcbd935386f43e < this.lastRulesResponse + 5000L) {
         byte[] local4_2_m86bcbd935386f43e = this.rulesResponse.toByteArray();
         byte[] local5_3_m86bcbd935386f43e = this.getIdentBytes(arg0_m86bcbd935386f43e.getSocketAddress());
         local4_2_m86bcbd935386f43e[1] = local5_3_m86bcbd935386f43e[0];
         local4_2_m86bcbd935386f43e[2] = local5_3_m86bcbd935386f43e[1];
         local4_2_m86bcbd935386f43e[3] = local5_3_m86bcbd935386f43e[2];
         local4_2_m86bcbd935386f43e[4] = local5_3_m86bcbd935386f43e[3];
         return local4_2_m86bcbd935386f43e;
      }

      this.lastRulesResponse = local2_1_m86bcbd935386f43e;
      this.rulesResponse.reset();
      this.rulesResponse.write(0);
      this.rulesResponse.writeBytes(this.getIdentBytes(arg0_m86bcbd935386f43e.getSocketAddress()));
      this.rulesResponse.writeString("splitnum");
      this.rulesResponse.write(128);
      this.rulesResponse.write(0);
      this.rulesResponse.writeString("hostname");
      this.rulesResponse.writeString(this.serverName);
      this.rulesResponse.writeString("gametype");
      this.rulesResponse.writeString("SMP");
      this.rulesResponse.writeString("game_id");
      this.rulesResponse.writeString("MINECRAFT");
      this.rulesResponse.writeString("version");
      this.rulesResponse.writeString(this.serverInterface.getServerVersion());
      this.rulesResponse.writeString("plugins");
      this.rulesResponse.writeString(this.serverInterface.getPluginNames());
      this.rulesResponse.writeString("map");
      this.rulesResponse.writeString(this.worldName);
      this.rulesResponse.writeString("numplayers");
      this.rulesResponse.writeString(this.serverInterface.getPlayerCount() + "");
      this.rulesResponse.writeString("maxplayers");
      this.rulesResponse.writeString(this.maxPlayers + "");
      this.rulesResponse.writeString("hostport");
      this.rulesResponse.writeString(this.serverPort + "");
      this.rulesResponse.writeString("hostip");
      this.rulesResponse.writeString(this.hostIp);
      this.rulesResponse.write(0);
      this.rulesResponse.write(1);
      this.rulesResponse.writeString("player_");
      this.rulesResponse.write(0);
      String[] local4_5_m86bcbd935386f43e = this.serverInterface.getPlayerNames();

      for (String local8_7_m86bcbd935386f43e : local4_5_m86bcbd935386f43e) {
         this.rulesResponse.writeString(local8_7_m86bcbd935386f43e);
      }

      this.rulesResponse.write(0);
      return this.rulesResponse.toByteArray();
   }

   private void recoverSocketError(Exception arg0_mb9e1bce59e9d418c) {
      if (this.running) {
         LOGGER.warn("Unexpected exception", arg0_mb9e1bce59e9d418c);
         if (!this.initSocket()) {
            LOGGER.error("Failed to recover from exception, shutting down!");
            this.running = false;
         }
      }
   }

   private byte[] getIdentBytes(SocketAddress arg0_m8cd1f24a10489506) {
      return this.validChallenges.get(arg0_m8cd1f24a10489506).getIdentBytes();
   }

   private Boolean validChallenge(DatagramPacket arg0_mcdf64d3a759f9c17) {
      SocketAddress local2_1_mcdf64d3a759f9c17 = arg0_mcdf64d3a759f9c17.getSocketAddress();
      if (!this.validChallenges.containsKey(local2_1_mcdf64d3a759f9c17)) {
         return false;
      }

      byte[] local3_3_mcdf64d3a759f9c17 = arg0_mcdf64d3a759f9c17.getData();
      return this.validChallenges.get(local2_1_mcdf64d3a759f9c17).getChallenge()
         == PktUtils.intFromNetworkByteArray(local3_3_mcdf64d3a759f9c17, 7, arg0_mcdf64d3a759f9c17.getLength());
   }

   @Override
   public void run() {
      LOGGER.info("Query running on {}:{}", this.serverIp, this.port);
      this.lastChallengeCheck = Util.getMillis();
      DatagramPacket local1_1_m55d747532a0b2720 = new DatagramPacket(this.buffer, this.buffer.length);

      try {
         while (this.running) {
            try {
               this.socket.receive(local1_1_m55d747532a0b2720);
               this.pruneChallenges();
               this.processPacket(local1_1_m55d747532a0b2720);
            } catch (SocketTimeoutException local2_5_m55d747532a0b2720) {
               this.pruneChallenges();
            } catch (PortUnreachableException var9) {
            } catch (IOException local2_9_m55d747532a0b2720) {
               this.recoverSocketError(local2_9_m55d747532a0b2720);
            }
         }
      } finally {
         LOGGER.debug("closeSocket: {}:{}", this.serverIp, this.port);
         this.socket.close();
      }
   }

   private void pruneChallenges() {
      if (this.running) {
         long local1_1_m03b784bc9c3ad130 = Util.getMillis();
         if (local1_1_m03b784bc9c3ad130 >= this.lastChallengeCheck + 30000L) {
            this.lastChallengeCheck = local1_1_m03b784bc9c3ad130;
            this.validChallenges.values().removeIf(arg1_me1fddb128364be88 -> arg1_me1fddb128364be88.before(local1_1_m03b784bc9c3ad130));
         }
      }
   }

   static class RequestChallenge {
      private final long time = new Date().getTime();
      private final int challenge;
      private final byte[] identBytes;
      private final byte[] challengeBytes;
      private final String ident;

      public byte[] getIdentBytes() {
         return this.identBytes;
      }

      public Boolean before(long arg0_ma09f80d47ebd0fb4) {
         return this.time < arg0_ma09f80d47ebd0fb4;
      }

      public byte[] getChallengeBytes() {
         return this.challengeBytes;
      }

      public RequestChallenge(DatagramPacket arg0_m2a988b8f74dab87e) {
         byte[] local2_1_m2a988b8f74dab87e = arg0_m2a988b8f74dab87e.getData();
         this.identBytes = new byte[4];
         this.identBytes[0] = local2_1_m2a988b8f74dab87e[3];
         this.identBytes[1] = local2_1_m2a988b8f74dab87e[4];
         this.identBytes[2] = local2_1_m2a988b8f74dab87e[5];
         this.identBytes[3] = local2_1_m2a988b8f74dab87e[6];
         this.ident = new String(this.identBytes, StandardCharsets.UTF_8);
         this.challenge = RandomSource.create().nextInt(16777216);
         this.challengeBytes = String.format(Locale.ROOT, "\t%s%d\u0000", this.ident, this.challenge).getBytes(StandardCharsets.UTF_8);
      }

      public int getChallenge() {
         return this.challenge;
      }

      public String getIdent() {
         return this.ident;
      }
   }
}

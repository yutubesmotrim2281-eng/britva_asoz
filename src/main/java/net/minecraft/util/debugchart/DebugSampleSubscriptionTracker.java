package net.minecraft.util.debugchart;

import com.google.common.collect.Maps;
import java.util.EnumMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import net.minecraft.Util;
import net.minecraft.network.protocol.game.ClientboundDebugSamplePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;

public class DebugSampleSubscriptionTracker {
   public static final int STOP_SENDING_AFTER_TICKS = 200;
   public static final int STOP_SENDING_AFTER_MS = 10000;
   private final PlayerList playerList;
   private final EnumMap<RemoteDebugSampleType, Map<ServerPlayer, DebugSampleSubscriptionTracker.SubscriptionStartedAt>> subscriptions;
   private final Queue<DebugSampleSubscriptionTracker.SubscriptionRequest> subscriptionRequestQueue = new LinkedList<>();

   public DebugSampleSubscriptionTracker(PlayerList arg0_m22ed42b39ac573d6) {
      this.playerList = arg0_m22ed42b39ac573d6;
      this.subscriptions = new EnumMap<>(RemoteDebugSampleType.class);

      for (RemoteDebugSampleType local5_2_m22ed42b39ac573d6 : RemoteDebugSampleType.values()) {
         this.subscriptions.put(local5_2_m22ed42b39ac573d6, Maps.newHashMap());
      }
   }

   private void handleUnsubscriptions(long arg0_m42634ff94bbe4433, int arg1_m42634ff94bbe4433) {
      for (Map<ServerPlayer, DebugSampleSubscriptionTracker.SubscriptionStartedAt> local5_2_m42634ff94bbe4433 : this.subscriptions.values()) {
         local5_2_m42634ff94bbe4433.entrySet()
            .removeIf(
               arg2_mb982aa55bcc8b535 -> {
                  boolean local5_3_mb982aa55bcc8b535 = !this.playerList.isOp(arg2_mb982aa55bcc8b535.getKey().getGameProfile());
                  DebugSampleSubscriptionTracker.SubscriptionStartedAt local6_4_mb982aa55bcc8b535 = arg2_mb982aa55bcc8b535.getValue();
                  return local5_3_mb982aa55bcc8b535
                     || arg1_m42634ff94bbe4433 > local6_4_mb982aa55bcc8b535.tick() + 200
                        && arg0_m42634ff94bbe4433 > local6_4_mb982aa55bcc8b535.millis() + 10000L;
               }
            );
      }
   }

   private void handleSubscriptions(long arg0_m0564812ab5018fc4, int arg1_m0564812ab5018fc4) {
      for (DebugSampleSubscriptionTracker.SubscriptionRequest local5_2_m0564812ab5018fc4 : this.subscriptionRequestQueue) {
         this.subscriptions
            .get(local5_2_m0564812ab5018fc4.sampleType())
            .put(local5_2_m0564812ab5018fc4.player(), new DebugSampleSubscriptionTracker.SubscriptionStartedAt(arg0_m0564812ab5018fc4, arg1_m0564812ab5018fc4));
      }
   }

   public void tick(int arg0_mb69c41e64b17ad3d) {
      long local2_1_mb69c41e64b17ad3d = Util.getMillis();
      this.handleSubscriptions(local2_1_mb69c41e64b17ad3d, arg0_mb69c41e64b17ad3d);
      this.handleUnsubscriptions(local2_1_mb69c41e64b17ad3d, arg0_mb69c41e64b17ad3d);
   }

   public boolean shouldLogSamples(RemoteDebugSampleType arg0_m1b308bab6b468edd) {
      return !this.subscriptions.get(arg0_m1b308bab6b468edd).isEmpty();
   }

   public void subscribe(ServerPlayer arg0_m0bbb074da360a094, RemoteDebugSampleType arg1_m0bbb074da360a094) {
      if (this.playerList.isOp(arg0_m0bbb074da360a094.getGameProfile())) {
         this.subscriptionRequestQueue.add(new DebugSampleSubscriptionTracker.SubscriptionRequest(arg0_m0bbb074da360a094, arg1_m0bbb074da360a094));
      }
   }

   public void broadcast(ClientboundDebugSamplePacket arg0_m7f7ee24f8691a292) {
      for (ServerPlayer local3_2_m7f7ee24f8691a292 : this.subscriptions.get(arg0_m7f7ee24f8691a292.debugSampleType()).keySet()) {
         local3_2_m7f7ee24f8691a292.connection.send(arg0_m7f7ee24f8691a292);
      }
   }

   record SubscriptionRequest(ServerPlayer player, RemoteDebugSampleType sampleType) {
   }

   record SubscriptionStartedAt(long millis, int tick) {
   }
}

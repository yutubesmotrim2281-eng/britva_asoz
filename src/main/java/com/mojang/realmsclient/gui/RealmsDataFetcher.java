package com.mojang.realmsclient.gui;

import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsNews;
import com.mojang.realmsclient.dto.RealmsNotification;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerPlayerLists;
import com.mojang.realmsclient.gui.task.DataFetcher;
import com.mojang.realmsclient.util.RealmsPersistence;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import net.minecraft.Util;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.realmsclient.dto.RealmsServerList;
import com.mojang.realmsclient.gui.task.RepeatedDelayStrategy;
import com.mojang.realmsclient.gui.RealmsNewsManager;

@OnlyIn(Dist.CLIENT)
public class RealmsDataFetcher {
   public final DataFetcher dataFetcher = new DataFetcher(Util.ioPool(), TimeUnit.MILLISECONDS, Util.timeSource);
   private final List<DataFetcher.Task<?>> tasks;
   public final DataFetcher.Task<List<RealmsNotification>> notificationsTask;
   public final DataFetcher.Task<RealmsDataFetcher.ServerListData> task;
   public final DataFetcher.Task<Integer> pendingInvitesTask;
   public final DataFetcher.Task<Boolean> trialAvailabilityTask;
   public final DataFetcher.Task<RealmsNews> newsTask;
   public final DataFetcher.Task<RealmsServerPlayerLists> onlinePlayersTask;
   public final com.mojang.realmsclient.gui.RealmsNewsManager newsManager = new com.mojang.realmsclient.gui.RealmsNewsManager(new RealmsPersistence());

   public List<DataFetcher.Task<?>> getTasks() {
      return this.tasks;
   }

   public RealmsDataFetcher(RealmsClient arg0_m9f46c56948ae23d1) {
      this.task = this.dataFetcher
         .createTask(
            "server list",
            () -> {
               com.mojang.realmsclient.dto.RealmsServerList local1_1_m790d186fb82977b0 = arg0_m9f46c56948ae23d1.listRealms();
               return RealmsMainScreen.isSnapshot()
                  ? new RealmsDataFetcher.ServerListData(local1_1_m790d186fb82977b0.servers, arg0_m9f46c56948ae23d1.listSnapshotEligibleRealms())
                  : new RealmsDataFetcher.ServerListData(local1_1_m790d186fb82977b0.servers, List.of());
            },
            Duration.ofSeconds(60L),
            com.mojang.realmsclient.gui.task.RepeatedDelayStrategy.CONSTANT
         );
      this.pendingInvitesTask = this.dataFetcher
         .createTask("pending invite count", arg0_m9f46c56948ae23d1::pendingInvitesCount, Duration.ofSeconds(10L), com.mojang.realmsclient.gui.task.RepeatedDelayStrategy.exponentialBackoff(360));
      this.trialAvailabilityTask = this.dataFetcher.createTask("trial availablity", arg0_m9f46c56948ae23d1::trialAvailable, Duration.ofSeconds(60L), com.mojang.realmsclient.gui.task.RepeatedDelayStrategy.exponentialBackoff(60));
      this.newsTask = this.dataFetcher.createTask("unread news", arg0_m9f46c56948ae23d1::getNews, Duration.ofMinutes(5L), com.mojang.realmsclient.gui.task.RepeatedDelayStrategy.CONSTANT);
      this.notificationsTask = this.dataFetcher.createTask("notifications", arg0_m9f46c56948ae23d1::getNotifications, Duration.ofMinutes(5L), com.mojang.realmsclient.gui.task.RepeatedDelayStrategy.CONSTANT);
      this.onlinePlayersTask = this.dataFetcher.createTask("online players", arg0_m9f46c56948ae23d1::getLiveStats, Duration.ofSeconds(10L), com.mojang.realmsclient.gui.task.RepeatedDelayStrategy.CONSTANT);
      this.tasks = List.of(this.notificationsTask, this.task, this.pendingInvitesTask, this.trialAvailabilityTask, this.newsTask, this.onlinePlayersTask);
   }

   @OnlyIn(Dist.CLIENT)
   public record ServerListData(List<RealmsServer> serverList, List<RealmsServer> availableSnapshotServers) {
   }
}

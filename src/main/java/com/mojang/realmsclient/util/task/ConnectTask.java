package com.mojang.realmsclient.util.task;

import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerAddress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsConnect;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ConnectTask extends LongRunningTask {
   private static final Component TITLE = Component.translatable("mco.connect.connecting");
   private final RealmsConnect realmsConnect;
   private final RealmsServer server;
   private final RealmsServerAddress address;

   @Override
   public Component getTitle() {
      return TITLE;
   }

   @Override
   public void run() {
      if (this.address.address != null) {
         this.realmsConnect.connect(this.server, ServerAddress.parseString(this.address.address));
      } else {
         this.abortTask();
      }
   }

   @Override
   public void tick() {
      this.realmsConnect.tick();
   }

   public ConnectTask(Screen arg0_mba5180abcf0c5a5c, RealmsServer arg1_mba5180abcf0c5a5c, RealmsServerAddress arg2_mba5180abcf0c5a5c) {
      this.server = arg1_mba5180abcf0c5a5c;
      this.address = arg2_mba5180abcf0c5a5c;
      this.realmsConnect = new RealmsConnect(arg0_mba5180abcf0c5a5c);
   }

   @Override
   public void abortTask() {
      super.abortTask();
      this.realmsConnect.abort();
      Minecraft.getInstance().getDownloadedPackSource().cleanupAfterDisconnect();
   }
}

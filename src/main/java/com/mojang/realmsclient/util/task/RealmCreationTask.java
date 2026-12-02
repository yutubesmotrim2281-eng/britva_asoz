package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.exception.RealmsServiceException;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmCreationTask extends LongRunningTask {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable("mco.create.world.wait");
   private final String name;
   private final String motd;
   private final long realmId;

   @Override
   public void run() {
      RealmsClient local1_1_m340f18b299fceb22 = RealmsClient.create();

      try {
         local1_1_m340f18b299fceb22.initializeRealm(this.realmId, this.name, this.motd);
      } catch (RealmsServiceException local2_4_m340f18b299fceb22) {
         LOGGER.error("Couldn't create world", local2_4_m340f18b299fceb22);
         this.error(local2_4_m340f18b299fceb22);
      } catch (Exception local2_7_m340f18b299fceb22) {
         LOGGER.error("Could not create world", local2_7_m340f18b299fceb22);
         this.error(local2_7_m340f18b299fceb22);
      }
   }

   public RealmCreationTask(long arg0_mac4f530dbc028bd1, String arg1_mac4f530dbc028bd1, String arg2_mac4f530dbc028bd1) {
      this.realmId = arg0_mac4f530dbc028bd1;
      this.name = arg1_mac4f530dbc028bd1;
      this.motd = arg2_mac4f530dbc028bd1;
   }

   @Override
   public Component getTitle() {
      return TITLE;
   }
}

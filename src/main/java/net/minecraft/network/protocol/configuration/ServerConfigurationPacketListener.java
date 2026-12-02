package net.minecraft.network.protocol.configuration;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.common.ServerCommonPacketListener;

public interface ServerConfigurationPacketListener extends ServerCommonPacketListener {
   @Override
   default ConnectionProtocol protocol() {
      return ConnectionProtocol.CONFIGURATION;
   }

   void handleSelectKnownPacks(ServerboundSelectKnownPacks var1);

   void handleConfigurationFinished(ServerboundFinishConfigurationPacket var1);
}

package net.minecraft.server;

import net.minecraft.server.dedicated.DedicatedServerProperties;

public interface ServerInterface extends ServerInfo {
   String getLevelIdName();

   String getServerIp();

   String getPluginNames();

   String getServerName();

   String[] getPlayerNames();

   DedicatedServerProperties getProperties();

   int getServerPort();

   String runCommand(String var1);
}

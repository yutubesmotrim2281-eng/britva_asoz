package net.minecraft.server;

public interface ServerInfo {
   int getMaxPlayers();

   int getPlayerCount();

   String getServerVersion();

   String getMotd();
}

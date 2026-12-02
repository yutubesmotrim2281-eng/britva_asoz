package net.minecraft.server.dedicated;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.storage.PlayerDataStorage;
import org.slf4j.Logger;

public class DedicatedPlayerList extends PlayerList {
   private static final Logger LOGGER = LogUtils.getLogger();

   @Override
   public boolean canBypassPlayerLimit(GameProfile arg0_m079ff4e42111de0e) {
      return this.getOps().canBypassPlayerLimit(arg0_m079ff4e42111de0e);
   }

   public DedicatedPlayerList(
      DedicatedServer arg0_m8ff879c7579e0450, LayeredRegistryAccess<RegistryLayer> arg1_m8ff879c7579e0450, PlayerDataStorage arg2_m8ff879c7579e0450
   ) {
      super(arg0_m8ff879c7579e0450, arg1_m8ff879c7579e0450, arg2_m8ff879c7579e0450, arg0_m8ff879c7579e0450.getProperties().maxPlayers);
      DedicatedServerProperties local4_1_m8ff879c7579e0450 = arg0_m8ff879c7579e0450.getProperties();
      this.setViewDistance(local4_1_m8ff879c7579e0450.viewDistance);
      this.setSimulationDistance(local4_1_m8ff879c7579e0450.simulationDistance);
      super.setUsingWhiteList(local4_1_m8ff879c7579e0450.whiteList.get());
      this.loadUserBanList();
      this.saveUserBanList();
      this.loadIpBanList();
      this.saveIpBanList();
      this.loadOps();
      this.loadWhiteList();
      this.saveOps();
      if (!this.getWhiteList().getFile().exists()) {
         this.saveWhiteList();
      }
   }

   @Override
   public void setUsingWhiteList(boolean arg0_m1d8ae7f463242494) {
      super.setUsingWhiteList(arg0_m1d8ae7f463242494);
      this.getServer().storeUsingWhiteList(arg0_m1d8ae7f463242494);
   }

   @Override
   public void op(GameProfile arg0_m3c97784b97197976) {
      super.op(arg0_m3c97784b97197976);
      this.saveOps();
   }

   private void loadOps() {
      try {
         this.getOps().load();
      } catch (Exception local1_3_m676631e137bbb5c6) {
         LOGGER.warn("Failed to load operators list: ", local1_3_m676631e137bbb5c6);
      }
   }

   @Override
   public boolean isWhiteListed(GameProfile arg0_m53573264fe76e980) {
      return !this.isUsingWhitelist() || this.isOp(arg0_m53573264fe76e980) || this.getWhiteList().isWhiteListed(arg0_m53573264fe76e980);
   }

   private void loadWhiteList() {
      try {
         this.getWhiteList().load();
      } catch (Exception local1_3_m5f25d9aa37ae1733) {
         LOGGER.warn("Failed to load white-list: ", local1_3_m5f25d9aa37ae1733);
      }
   }

   @Override
   public void reloadWhiteList() {
      this.loadWhiteList();
   }

   private void saveOps() {
      try {
         this.getOps().save();
      } catch (Exception local1_3_m2b0d019f10c072c5) {
         LOGGER.warn("Failed to save operators list: ", local1_3_m2b0d019f10c072c5);
      }
   }

   @Override
   public void deop(GameProfile arg0_m7ba5f9b6f47d538e) {
      super.deop(arg0_m7ba5f9b6f47d538e);
      this.saveOps();
   }

   private void saveUserBanList() {
      try {
         this.getBans().save();
      } catch (IOException local1_3_m67673728aa7f2394) {
         LOGGER.warn("Failed to save user banlist: ", local1_3_m67673728aa7f2394);
      }
   }

   public DedicatedServer getServer() {
      return (DedicatedServer)super.getServer();
   }

   private void loadUserBanList() {
      try {
         this.getBans().load();
      } catch (IOException local1_3_m77ec77ac4c0ec767) {
         LOGGER.warn("Failed to load user banlist: ", local1_3_m77ec77ac4c0ec767);
      }
   }

   private void saveWhiteList() {
      try {
         this.getWhiteList().save();
      } catch (Exception local1_3_m3979c5024bd5d231) {
         LOGGER.warn("Failed to save white-list: ", local1_3_m3979c5024bd5d231);
      }
   }

   private void loadIpBanList() {
      try {
         this.getIpBans().load();
      } catch (IOException local1_3_m1a903c47719d1153) {
         LOGGER.warn("Failed to load ip banlist: ", local1_3_m1a903c47719d1153);
      }
   }

   private void saveIpBanList() {
      try {
         this.getIpBans().save();
      } catch (IOException local1_3_m8376deceae4a547c) {
         LOGGER.warn("Failed to save ip banlist: ", local1_3_m8376deceae4a547c);
      }
   }
}

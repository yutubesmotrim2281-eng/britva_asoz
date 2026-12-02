package net.minecraft.client.telemetry.events;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.client.telemetry.TelemetryPropertyMap;
import net.minecraft.world.level.GameType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WorldLoadEvent {
   private boolean eventSent;
   @Nullable
   private TelemetryProperty.GameMode gameMode;
   @Nullable
   private String serverBrand;
   @Nullable
   private final String minigameName;
   private static final String VANILLA_SERVER_BRAND = "vanilla";

   public void addProperties(TelemetryPropertyMap.Builder arg0_m32346ba088fca01f) {
      if (this.serverBrand != null) {
         arg0_m32346ba088fca01f.put(TelemetryProperty.SERVER_MODDED, !this.serverBrand.equals(VANILLA_SERVER_BRAND));
      }

      arg0_m32346ba088fca01f.put(TelemetryProperty.SERVER_TYPE, this.getServerType());
   }

   public WorldLoadEvent(@Nullable String arg0_m04416ccd62ed2dfc) {
      this.minigameName = arg0_m04416ccd62ed2dfc;
   }

   public void setGameMode(GameType arg0_ma9ffe0c4acd2b491, boolean arg1_ma9ffe0c4acd2b491) {
      this.gameMode = switch (arg0_ma9ffe0c4acd2b491) {
         case SURVIVAL -> arg1_ma9ffe0c4acd2b491 ? TelemetryProperty.GameMode.HARDCORE : TelemetryProperty.GameMode.SURVIVAL;
         case CREATIVE -> TelemetryProperty.GameMode.CREATIVE;
         case ADVENTURE -> TelemetryProperty.GameMode.ADVENTURE;
         case SPECTATOR -> TelemetryProperty.GameMode.SPECTATOR;
      };
   }

   public void setServerBrand(String arg0_mdc64bc0073861bab) {
      this.serverBrand = arg0_mdc64bc0073861bab;
   }

   private TelemetryProperty.ServerType getServerType() {
      ServerData local1_1_ma519e5837fe8d90e = Minecraft.getInstance().getCurrentServer();
      if (local1_1_ma519e5837fe8d90e != null && local1_1_ma519e5837fe8d90e.isRealm()) {
         return TelemetryProperty.ServerType.REALM;
      } else {
         return Minecraft.getInstance().hasSingleplayerServer() ? TelemetryProperty.ServerType.LOCAL : TelemetryProperty.ServerType.OTHER;
      }
   }

   public boolean send(TelemetryEventSender arg0_mfbfc03a01d5bc041) {
      if (!this.eventSent && this.gameMode != null && this.serverBrand != null) {
         this.eventSent = true;
         arg0_mfbfc03a01d5bc041.send(TelemetryEventType.WORLD_LOADED, arg0_mf9584348daa8ce40 -> {
            arg0_mf9584348daa8ce40.put(TelemetryProperty.GAME_MODE, this.gameMode);
            if (this.minigameName != null) {
               arg0_mf9584348daa8ce40.put(TelemetryProperty.REALMS_MAP_CONTENT, this.minigameName);
            }
         });
         return true;
      } else {
         return false;
      }
   }
}

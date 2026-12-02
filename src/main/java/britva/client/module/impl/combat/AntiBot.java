package britva.client.module.impl.combat;

import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.WorldChangeEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.util.world.ClientWorldUtils;
import com.mojang.authlib.GameProfile;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.world.entity.player.Player;
import sg.LazyValue;

public class AntiBot extends Module {
   public static sg.LazyValue<AntiBot> INSTANCE = sg.LazyValue.of(() -> Module.getModule(AntiBot.class));
   private static final int ак = 1;
   private final Set<String> botNames = ConcurrentHashMap.newKeySet();
   private final Map<UUID, String> playerNames = new ConcurrentHashMap<>();
   private static final String MODULE_NAME = "AntiBot";
   private static final String DESCRIPTION = "Удаляет ботов для функций";

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof ClientboundPlayerInfoUpdatePacket packet) {
         this.processPlayerInfo(packet);
      }
   }

   @Subscribe
   public void onWorldChange(WorldChangeEvent event) {
      this.clear();
   }

   public void clear() {
      this.botNames.clear();
      this.playerNames.clear();
   }

   @Override
   protected void onEnabled() {
      super.onEnabled();
      this.clear();
   }

   public AntiBot() {
      super(MODULE_NAME, Category.Combat, -1, DESCRIPTION);
   }

   private void processPlayerInfo(ClientboundPlayerInfoUpdatePacket packet) {
      boolean addsPlayers = packet.actions().contains(ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER);
      boolean updatesLatency = packet.actions().contains(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY);
      if (addsPlayers || updatesLatency) {
         for (ClientboundPlayerInfoUpdatePacket.Entry entry : packet.entries()) {
            UUID profileId = entry.profileId();
            if (profileId != null) {
               int latency = entry.latency();
               GameProfile profile = entry.profile();
               if (profile != null && profile.getName() != null) {
                  this.playerNames.put(profileId, profile.getName());
               }

               String playerName = this.playerNames.get(profileId);
               if (playerName != null) {
                  if (latency <= 1) {
                     this.botNames.add(playerName);
                  } else {
                     this.botNames.remove(playerName);
                  }
               }
            }
         }
      }
   }

   public boolean isBot(Player player) {
      if (player == null) {
         return false;
      }

      GameProfile profile = player.getGameProfile();
      String playerName = profile != null ? profile.getName() : null;
      boolean listedBot = playerName != null && this.botNames.contains(playerName);
      if (playerName != null && ClientWorldUtils.isInvalidPlayerName(playerName)) {
         boolean invalidPlayerName = true;
      } else {
         boolean invalidPlayerName = false;
      }

      return listedBot;
   }
}

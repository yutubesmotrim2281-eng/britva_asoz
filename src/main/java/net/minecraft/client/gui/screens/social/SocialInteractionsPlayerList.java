package net.minecraft.client.gui.screens.social;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.chat.ChatLog;
import net.minecraft.client.multiplayer.chat.LoggedChatMessage;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SocialInteractionsPlayerList extends ContainerObjectSelectionList<PlayerEntry> {
   private final SocialInteractionsScreen socialInteractionsScreen;
   private final List<PlayerEntry> players = Lists.newArrayList();
   @Nullable
   private String filter;

   private void addOnlinePlayers(Collection<UUID> arg0_md3d0993225786b3a, Map<UUID, PlayerEntry> arg1_md3d0993225786b3a) {
      ClientPacketListener local3_1_md3d0993225786b3a = this.minecraft.player.connection;

      for (UUID local5_3_md3d0993225786b3a : arg0_md3d0993225786b3a) {
         PlayerInfo local6_4_md3d0993225786b3a = local3_1_md3d0993225786b3a.getPlayerInfo(local5_3_md3d0993225786b3a);
         if (local6_4_md3d0993225786b3a != null) {
            boolean local7_5_md3d0993225786b3a = local6_4_md3d0993225786b3a.hasVerifiableChat();
            arg1_md3d0993225786b3a.put(
               local5_3_md3d0993225786b3a,
               new PlayerEntry(
                  this.minecraft,
                  this.socialInteractionsScreen,
                  local5_3_md3d0993225786b3a,
                  local6_4_md3d0993225786b3a.getProfile().getName(),
                  local6_4_md3d0993225786b3a::getSkin,
                  local7_5_md3d0993225786b3a
               )
            );
         }
      }
   }

   @Override
   protected void renderListSeparators(GuiGraphics arg0_m82ddb59cc3dd1af5) {
   }

   private void updateFiltersAndScroll(Collection<PlayerEntry> arg0_mbc63f822b7f4c944, double arg1_mbc63f822b7f4c944) {
      this.players.clear();
      this.players.addAll(arg0_mbc63f822b7f4c944);
      this.sortPlayerEntries();
      this.updateFilteredPlayers();
      this.replaceEntries(this.players);
      this.setScrollAmount(arg1_mbc63f822b7f4c944);
   }

   public SocialInteractionsPlayerList(
      SocialInteractionsScreen arg0_mcb493954d031e6ad,
      Minecraft arg1_mcb493954d031e6ad,
      int arg2_mcb493954d031e6ad,
      int arg3_mcb493954d031e6ad,
      int arg4_mcb493954d031e6ad,
      int arg5_mcb493954d031e6ad
   ) {
      super(arg1_mcb493954d031e6ad, arg2_mcb493954d031e6ad, arg3_mcb493954d031e6ad, arg4_mcb493954d031e6ad, arg5_mcb493954d031e6ad);
      this.socialInteractionsScreen = arg0_mcb493954d031e6ad;
   }

   @Override
   protected void enableScissor(GuiGraphics arg0_meb713cd5f16c263c) {
      arg0_meb713cd5f16c263c.enableScissor(this.getX(), this.getY() + 4, this.getRight(), this.getBottom());
   }

   private void sortPlayerEntries() {
      this.players
         .sort(
            Comparator.<PlayerEntry, Integer>comparing(arg0_m17938608f66eb10b -> {
                  if (this.minecraft.isLocalPlayer(arg0_m17938608f66eb10b.getPlayerId())) {
                     return 0;
                  } else if (this.minecraft.getReportingContext().hasDraftReportFor(arg0_m17938608f66eb10b.getPlayerId())) {
                     return 1;
                  } else {
                     return arg0_m17938608f66eb10b.getPlayerId().version() == 2 ? 4 : arg0_m17938608f66eb10b.hasRecentMessages() ? 2 : 3;
                  }
               })
               .thenComparing(
                  arg0_m0d23422911288102 -> {
                     if (!arg0_m0d23422911288102.getPlayerName().isBlank()) {
                        int local1_1_m0d23422911288102 = arg0_m0d23422911288102.getPlayerName().codePointAt(0);
                        if (local1_1_m0d23422911288102 == 95
                           || local1_1_m0d23422911288102 >= 97 && local1_1_m0d23422911288102 <= 122
                           || local1_1_m0d23422911288102 >= 65 && local1_1_m0d23422911288102 <= 90
                           || local1_1_m0d23422911288102 >= 48 && local1_1_m0d23422911288102 <= 57) {
                           return 0;
                        }
                     }

                     return 1;
                  }
               )
               .thenComparing(PlayerEntry::getPlayerName, String::compareToIgnoreCase)
         );
   }

   public void removePlayer(UUID arg0_mc98c708d7f34b29f) {
      for (PlayerEntry local3_2_mc98c708d7f34b29f : this.players) {
         if (local3_2_mc98c708d7f34b29f.getPlayerId().equals(arg0_mc98c708d7f34b29f)) {
            local3_2_mc98c708d7f34b29f.setRemoved(true);
            return;
         }
      }
   }

   public boolean isEmpty() {
      return this.players.isEmpty();
   }

   public void setFilter(String arg0_m32cca3e0ac159dc8) {
      this.filter = arg0_m32cca3e0ac159dc8;
   }

   private static Collection<GameProfile> collectProfilesFromChatLog(ChatLog arg0_m1b7a4bb25b81cde1) {
      Set<GameProfile> local1_1_m1b7a4bb25b81cde1 = new ObjectLinkedOpenHashSet<>();

      for (int local2_2_m1b7a4bb25b81cde1 = arg0_m1b7a4bb25b81cde1.end();
         local2_2_m1b7a4bb25b81cde1 >= arg0_m1b7a4bb25b81cde1.start();
         local2_2_m1b7a4bb25b81cde1--
      ) {
         if (arg0_m1b7a4bb25b81cde1.lookup(local2_2_m1b7a4bb25b81cde1) instanceof LoggedChatMessage.Player local4_4_m1b7a4bb25b81cde1
            && local4_4_m1b7a4bb25b81cde1.message().hasSignature()) {
            local1_1_m1b7a4bb25b81cde1.add(local4_4_m1b7a4bb25b81cde1.profile());
         }
      }

      return local1_1_m1b7a4bb25b81cde1;
   }

   public void addPlayer(PlayerInfo arg0_mc9de19f6ee8e0a15, SocialInteractionsScreen.Page arg1_mc9de19f6ee8e0a15) {
      UUID local3_1_mc9de19f6ee8e0a15 = arg0_mc9de19f6ee8e0a15.getProfile().getId();

      for (PlayerEntry local5_3_mc9de19f6ee8e0a15 : this.players) {
         if (local5_3_mc9de19f6ee8e0a15.getPlayerId().equals(local3_1_mc9de19f6ee8e0a15)) {
            local5_3_mc9de19f6ee8e0a15.setRemoved(false);
            return;
         }
      }

      if ((
            arg1_mc9de19f6ee8e0a15 == SocialInteractionsScreen.Page.ALL
               || this.minecraft.getPlayerSocialManager().shouldHideMessageFrom(local3_1_mc9de19f6ee8e0a15)
         )
         && (Strings.isNullOrEmpty(this.filter) || arg0_mc9de19f6ee8e0a15.getProfile().getName().toLowerCase(Locale.ROOT).contains(this.filter))) {
         boolean local4_8_mc9de19f6ee8e0a15 = arg0_mc9de19f6ee8e0a15.hasVerifiableChat();
         PlayerEntry local5_9_mc9de19f6ee8e0a15 = new PlayerEntry(
            this.minecraft,
            this.socialInteractionsScreen,
            arg0_mc9de19f6ee8e0a15.getProfile().getId(),
            arg0_mc9de19f6ee8e0a15.getProfile().getName(),
            arg0_mc9de19f6ee8e0a15::getSkin,
            local4_8_mc9de19f6ee8e0a15
         );
         this.addEntry(local5_9_mc9de19f6ee8e0a15);
         this.players.add(local5_9_mc9de19f6ee8e0a15);
      }
   }

   public void updatePlayerList(Collection<UUID> arg0_m0eaacf8a00950f15, double arg1_m0eaacf8a00950f15, boolean arg2_m0eaacf8a00950f15) {
      Map<UUID, PlayerEntry> local5_1_m0eaacf8a00950f15 = new HashMap<>();
      this.addOnlinePlayers(arg0_m0eaacf8a00950f15, local5_1_m0eaacf8a00950f15);
      this.updatePlayersFromChatLog(local5_1_m0eaacf8a00950f15, arg2_m0eaacf8a00950f15);
      this.updateFiltersAndScroll(local5_1_m0eaacf8a00950f15.values(), arg1_m0eaacf8a00950f15);
   }

   private void updateFilteredPlayers() {
      if (this.filter != null) {
         this.players.removeIf(arg0_mcf47c7bce7356d3f -> !arg0_mcf47c7bce7356d3f.getPlayerName().toLowerCase(Locale.ROOT).contains(this.filter));
         this.replaceEntries(this.players);
      }
   }

   private void updatePlayersFromChatLog(Map<UUID, PlayerEntry> arg0_m22dd80071ec5db77, boolean arg1_m22dd80071ec5db77) {
      for (GameProfile local4_2_m22dd80071ec5db77 : collectProfilesFromChatLog(this.minecraft.getReportingContext().chatLog())) {
         PlayerEntry local5_3_m22dd80071ec5db77;
         if (arg1_m22dd80071ec5db77) {
            local5_3_m22dd80071ec5db77 = arg0_m22dd80071ec5db77.computeIfAbsent(
               local4_2_m22dd80071ec5db77.getId(),
               arg1_mfbb3cd2ee8b538fd -> {
                  PlayerEntry local3_1_mfbb3cd2ee8b538fd = new PlayerEntry(
                     this.minecraft,
                     this.socialInteractionsScreen,
                     local4_2_m22dd80071ec5db77.getId(),
                     local4_2_m22dd80071ec5db77.getName(),
                     this.minecraft.getSkinManager().lookupInsecure(local4_2_m22dd80071ec5db77),
                     true
                  );
                  local3_1_mfbb3cd2ee8b538fd.setRemoved(true);
                  return local3_1_mfbb3cd2ee8b538fd;
               }
            );
         } else {
            local5_3_m22dd80071ec5db77 = arg0_m22dd80071ec5db77.get(local4_2_m22dd80071ec5db77.getId());
            if (local5_3_m22dd80071ec5db77 == null) {
               continue;
            }
         }

         local5_3_m22dd80071ec5db77.setHasRecentMessages(true);
      }
   }

   @Override
   protected void renderListBackground(GuiGraphics arg0_m4bb91041333e9f34) {
   }
}

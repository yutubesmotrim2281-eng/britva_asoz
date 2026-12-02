package net.minecraft.client.gui.spectator.categories;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.gui.spectator.SpectatorMenuCategory;
import net.minecraft.client.gui.spectator.SpectatorMenuItem;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TeleportToTeamMenuCategory implements SpectatorMenuItem, SpectatorMenuCategory {
   private static final ResourceLocation TELEPORT_TO_TEAM_SPRITE = ResourceLocation.withDefaultNamespace("spectator/teleport_to_team");
   private static final Component TELEPORT_TEXT = Component.translatable("spectatorMenu.team_teleport");
   private static final Component TELEPORT_PROMPT = Component.translatable("spectatorMenu.team_teleport.prompt");
   private final List<SpectatorMenuItem> items;

   private static List<SpectatorMenuItem> createTeamEntries(Minecraft arg0_m659f8d675de6da19, Scoreboard arg1_m659f8d675de6da19) {
      return arg1_m659f8d675de6da19.getPlayerTeams()
         .stream()
         .flatMap(arg1_m429d72a5b7b7a5bc -> TeleportToTeamMenuCategory.TeamSelectionItem.create(arg0_m659f8d675de6da19, arg1_m429d72a5b7b7a5bc).stream())
         .toList();
   }

   @Override
   public boolean isEnabled() {
      return !this.items.isEmpty();
   }

   @Override
   public Component getPrompt() {
      return TELEPORT_PROMPT;
   }

   public TeleportToTeamMenuCategory() {
      Minecraft local1_1_mf6d2e198f6ce76e1 = Minecraft.getInstance();
      this.items = createTeamEntries(local1_1_mf6d2e198f6ce76e1, local1_1_mf6d2e198f6ce76e1.level.getScoreboard());
   }

   @Override
   public void renderIcon(GuiGraphics arg0_m4296e274268835fd, float arg1_m4296e274268835fd, float arg2_m4296e274268835fd) {
      arg0_m4296e274268835fd.blitSprite(
         RenderType::guiTextured,
         TELEPORT_TO_TEAM_SPRITE,
         0,
         0,
         16,
         16,
         ARGB.colorFromFloat(arg2_m4296e274268835fd, arg1_m4296e274268835fd, arg1_m4296e274268835fd, arg1_m4296e274268835fd)
      );
   }

   @Override
   public void selectItem(SpectatorMenu arg0_m2810364356230339) {
      arg0_m2810364356230339.selectCategory(this);
   }

   @Override
   public List<SpectatorMenuItem> getItems() {
      return this.items;
   }

   @Override
   public Component getName() {
      return TELEPORT_TEXT;
   }

   @OnlyIn(Dist.CLIENT)
   static class TeamSelectionItem implements SpectatorMenuItem {
      private final PlayerTeam team;
      private final Supplier<PlayerSkin> iconSkin;
      private final List<PlayerInfo> players;

      public static Optional<SpectatorMenuItem> create(Minecraft arg0_md905f6248ed5269a, PlayerTeam arg1_md905f6248ed5269a) {
         List<PlayerInfo> local2_1_md905f6248ed5269a = new ArrayList<>();

         for (String local4_3_md905f6248ed5269a : arg1_md905f6248ed5269a.getPlayers()) {
            PlayerInfo local5_4_md905f6248ed5269a = arg0_md905f6248ed5269a.getConnection().getPlayerInfo(local4_3_md905f6248ed5269a);
            if (local5_4_md905f6248ed5269a != null && local5_4_md905f6248ed5269a.getGameMode() != GameType.SPECTATOR) {
               local2_1_md905f6248ed5269a.add(local5_4_md905f6248ed5269a);
            }
         }

         if (local2_1_md905f6248ed5269a.isEmpty()) {
            return Optional.empty();
         }

         GameProfile local3_8_md905f6248ed5269a = local2_1_md905f6248ed5269a.get(RandomSource.create().nextInt(local2_1_md905f6248ed5269a.size())).getProfile();
         Supplier<PlayerSkin> local4_9_md905f6248ed5269a = arg0_md905f6248ed5269a.getSkinManager().lookupInsecure(local3_8_md905f6248ed5269a);
         return Optional.of(new TeleportToTeamMenuCategory.TeamSelectionItem(arg1_md905f6248ed5269a, local2_1_md905f6248ed5269a, local4_9_md905f6248ed5269a));
      }

      @Override
      public Component getName() {
         return this.team.getDisplayName();
      }

      @Override
      public void selectItem(SpectatorMenu arg0_m392776858c36b28f) {
         arg0_m392776858c36b28f.selectCategory(new TeleportToPlayerMenuCategory(this.players));
      }

      private TeamSelectionItem(PlayerTeam arg0_m430737e507643c78, List<PlayerInfo> arg1_m430737e507643c78, Supplier<PlayerSkin> arg2_m430737e507643c78) {
         this.team = arg0_m430737e507643c78;
         this.players = arg1_m430737e507643c78;
         this.iconSkin = arg2_m430737e507643c78;
      }

      @Override
      public boolean isEnabled() {
         return true;
      }

      @Override
      public void renderIcon(GuiGraphics arg0_mb3944aeef9885962, float arg1_mb3944aeef9885962, float arg2_mb3944aeef9885962) {
         Integer local4_1_mb3944aeef9885962 = this.team.getColor().getColor();
         if (local4_1_mb3944aeef9885962 != null) {
            float local5_2_mb3944aeef9885962 = (local4_1_mb3944aeef9885962 >> 16 & 0xFF) / 255.0F;
            float local6_3_mb3944aeef9885962 = (local4_1_mb3944aeef9885962 >> 8 & 0xFF) / 255.0F;
            float local7_4_mb3944aeef9885962 = (local4_1_mb3944aeef9885962 & 0xFF) / 255.0F;
            arg0_mb3944aeef9885962.fill(
               1,
               1,
               15,
               15,
               ARGB.colorFromFloat(
                  arg2_mb3944aeef9885962,
                  local5_2_mb3944aeef9885962 * arg1_mb3944aeef9885962,
                  local6_3_mb3944aeef9885962 * arg1_mb3944aeef9885962,
                  local7_4_mb3944aeef9885962 * arg1_mb3944aeef9885962
               )
            );
         }

         PlayerFaceRenderer.draw(
            arg0_mb3944aeef9885962,
            this.iconSkin.get(),
            2,
            2,
            12,
            ARGB.colorFromFloat(arg2_mb3944aeef9885962, arg1_mb3944aeef9885962, arg1_mb3944aeef9885962, arg1_mb3944aeef9885962)
         );
      }
   }
}

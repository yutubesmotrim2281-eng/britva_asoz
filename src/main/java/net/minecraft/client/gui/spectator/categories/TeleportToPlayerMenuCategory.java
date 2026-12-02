package net.minecraft.client.gui.spectator.categories;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.spectator.PlayerMenuItem;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.gui.spectator.SpectatorMenuCategory;
import net.minecraft.client.gui.spectator.SpectatorMenuItem;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.GameType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TeleportToPlayerMenuCategory implements SpectatorMenuItem, SpectatorMenuCategory {
   private static final ResourceLocation TELEPORT_TO_PLAYER_SPRITE = ResourceLocation.withDefaultNamespace("spectator/teleport_to_player");
   private static final Comparator<PlayerInfo> PROFILE_ORDER = Comparator.comparing(arg0_m9bf60c815d4c2f65 -> arg0_m9bf60c815d4c2f65.getProfile().getId());
   private static final Component TELEPORT_TEXT = Component.translatable("spectatorMenu.teleport");
   private static final Component TELEPORT_PROMPT = Component.translatable("spectatorMenu.teleport.prompt");
   private final List<SpectatorMenuItem> items;

   @Override
   public boolean isEnabled() {
      return !this.items.isEmpty();
   }

   @Override
   public Component getPrompt() {
      return TELEPORT_PROMPT;
   }

   @Override
   public Component getName() {
      return TELEPORT_TEXT;
   }

   public TeleportToPlayerMenuCategory() {
      this(Minecraft.getInstance().getConnection().getListedOnlinePlayers());
   }

   @Override
   public void selectItem(SpectatorMenu arg0_mde1b1a41bb4ad8f3) {
      arg0_mde1b1a41bb4ad8f3.selectCategory(this);
   }

   @Override
   public void renderIcon(GuiGraphics arg0_m93d990b76b9b6dd3, float arg1_m93d990b76b9b6dd3, float arg2_m93d990b76b9b6dd3) {
      arg0_m93d990b76b9b6dd3.blitSprite(
         RenderType::guiTextured,
         TELEPORT_TO_PLAYER_SPRITE,
         0,
         0,
         16,
         16,
         ARGB.colorFromFloat(arg2_m93d990b76b9b6dd3, arg1_m93d990b76b9b6dd3, arg1_m93d990b76b9b6dd3, arg1_m93d990b76b9b6dd3)
      );
   }

   public TeleportToPlayerMenuCategory(Collection<PlayerInfo> arg0_md7d7a93506deb2a6) {
      this.items = arg0_md7d7a93506deb2a6.stream()
         .filter(arg0_ma0d4e82bb8f32f9d -> arg0_ma0d4e82bb8f32f9d.getGameMode() != GameType.SPECTATOR)
         .sorted(PROFILE_ORDER)
         .<SpectatorMenuItem>map(arg0_m31ff1995a2e600be -> new PlayerMenuItem(arg0_m31ff1995a2e600be.getProfile()))
         .toList();
   }

   @Override
   public List<SpectatorMenuItem> getItems() {
      return this.items;
   }
}

package net.minecraft.client.gui.screens.debug;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GameModeSwitcherScreen extends Screen {
   static final ResourceLocation SLOT_SPRITE = ResourceLocation.withDefaultNamespace("gamemode_switcher/slot");
   static final ResourceLocation SELECTION_SPRITE = ResourceLocation.withDefaultNamespace("gamemode_switcher/selection");
   private static final ResourceLocation GAMEMODE_SWITCHER_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/gamemode_switcher.png");
   private static final int SPRITE_SHEET_WIDTH = 128;
   private static final int SPRITE_SHEET_HEIGHT = 128;
   private static final int SLOT_AREA = 26;
   private static final int SLOT_PADDING = 5;
   private static final int SLOT_AREA_PADDED = 31;
   private static final int HELP_TIPS_OFFSET_Y = 5;
   private static final int ALL_SLOTS_WIDTH = GameModeSwitcherScreen.GameModeIcon.values().length * 31 - 5;
   private static final Component SELECT_KEY = Component.translatable(
      "debug.gamemodes.select_next", Component.translatable("debug.gamemodes.press_f4").withStyle(ChatFormatting.AQUA)
   );
   private final GameModeSwitcherScreen.GameModeIcon previousHovered;
   private GameModeSwitcherScreen.GameModeIcon currentlyHovered;
   private int firstMouseX;
   private int firstMouseY;
   private boolean setFirstMousePos;
   private final List<GameModeSwitcherScreen.GameModeSlot> slots = Lists.newArrayList();

   private boolean checkToClose() {
      if (!InputConstants.isKeyDown(this.minecraft.getWindow().getWindow(), 292)) {
         this.switchToHoveredGameMode();
         this.minecraft.setScreen(null);
         return true;
      } else {
         return false;
      }
   }

   private GameType getDefaultSelected() {
      MultiPlayerGameMode local1_1_m30478df3f2819b67 = Minecraft.getInstance().gameMode;
      GameType local2_2_m30478df3f2819b67 = local1_1_m30478df3f2819b67.getPreviousPlayerMode();
      if (local2_2_m30478df3f2819b67 != null) {
         return local2_2_m30478df3f2819b67;
      } else {
         return local1_1_m30478df3f2819b67.getPlayerMode() == GameType.CREATIVE ? GameType.SURVIVAL : GameType.CREATIVE;
      }
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m52e64ebe7ff67f67, int arg1_m52e64ebe7ff67f67, int arg2_m52e64ebe7ff67f67, float arg3_m52e64ebe7ff67f67) {
   }

   private static void switchToHoveredGameMode(Minecraft arg0_m937b01c3a7c759e7, GameModeSwitcherScreen.GameModeIcon arg1_m937b01c3a7c759e7) {
      if (arg0_m937b01c3a7c759e7.gameMode != null && arg0_m937b01c3a7c759e7.player != null) {
         GameModeSwitcherScreen.GameModeIcon local2_1_m937b01c3a7c759e7 = GameModeSwitcherScreen.GameModeIcon.getFromGameType(
            arg0_m937b01c3a7c759e7.gameMode.getPlayerMode()
         );
         if (arg0_m937b01c3a7c759e7.player.hasPermissions(2) && arg1_m937b01c3a7c759e7 != local2_1_m937b01c3a7c759e7) {
            arg0_m937b01c3a7c759e7.player.connection.sendUnsignedCommand(arg1_m937b01c3a7c759e7.getCommand());
         }
      }
   }

   private void switchToHoveredGameMode() {
      switchToHoveredGameMode(this.minecraft, this.currentlyHovered);
   }

   public GameModeSwitcherScreen() {
      super(GameNarrator.NO_TITLE);
      this.previousHovered = GameModeSwitcherScreen.GameModeIcon.getFromGameType(this.getDefaultSelected());
      this.currentlyHovered = this.previousHovered;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public boolean keyPressed(int arg0_m7eb6c11dd2dfcc8c, int arg1_m7eb6c11dd2dfcc8c, int arg2_m7eb6c11dd2dfcc8c) {
      if (arg0_m7eb6c11dd2dfcc8c == 293) {
         this.setFirstMousePos = false;
         this.currentlyHovered = this.currentlyHovered.getNext();
         return true;
      } else {
         return super.keyPressed(arg0_m7eb6c11dd2dfcc8c, arg1_m7eb6c11dd2dfcc8c, arg2_m7eb6c11dd2dfcc8c);
      }
   }

   @Override
   protected void init() {
      super.init();
      this.currentlyHovered = this.previousHovered;

      for (int local1_1_m46a3bc617b20d37f = 0; local1_1_m46a3bc617b20d37f < GameModeSwitcherScreen.GameModeIcon.VALUES.length; local1_1_m46a3bc617b20d37f++) {
         GameModeSwitcherScreen.GameModeIcon local2_2_m46a3bc617b20d37f = GameModeSwitcherScreen.GameModeIcon.VALUES[local1_1_m46a3bc617b20d37f];
         this.slots
            .add(
               new GameModeSwitcherScreen.GameModeSlot(
                  local2_2_m46a3bc617b20d37f, this.width / 2 - ALL_SLOTS_WIDTH / 2 + local1_1_m46a3bc617b20d37f * 31, this.height / 2 - 31
               )
            );
      }
   }

   @Override
   public void render(GuiGraphics arg0_m887fd4d322338205, int arg1_m887fd4d322338205, int arg2_m887fd4d322338205, float arg3_m887fd4d322338205) {
      if (!this.checkToClose()) {
         arg0_m887fd4d322338205.pose().pushPose();
         int local5_1_m887fd4d322338205 = this.width / 2 - 62;
         int local6_2_m887fd4d322338205 = this.height / 2 - 31 - 27;
         arg0_m887fd4d322338205.blit(
            RenderType::guiTextured, GAMEMODE_SWITCHER_LOCATION, local5_1_m887fd4d322338205, local6_2_m887fd4d322338205, 0.0F, 0.0F, 125, 75, 128, 128
         );
         arg0_m887fd4d322338205.pose().popPose();
         super.render(arg0_m887fd4d322338205, arg1_m887fd4d322338205, arg2_m887fd4d322338205, arg3_m887fd4d322338205);
         arg0_m887fd4d322338205.drawCenteredString(this.font, this.currentlyHovered.getName(), this.width / 2, this.height / 2 - 31 - 20, -1);
         arg0_m887fd4d322338205.drawCenteredString(this.font, SELECT_KEY, this.width / 2, this.height / 2 + 5, 16777215);
         if (!this.setFirstMousePos) {
            this.firstMouseX = arg1_m887fd4d322338205;
            this.firstMouseY = arg2_m887fd4d322338205;
            this.setFirstMousePos = true;
         }

         boolean local7_6_m887fd4d322338205 = this.firstMouseX == arg1_m887fd4d322338205 && this.firstMouseY == arg2_m887fd4d322338205;

         for (GameModeSwitcherScreen.GameModeSlot local9_8_m887fd4d322338205 : this.slots) {
            local9_8_m887fd4d322338205.render(arg0_m887fd4d322338205, arg1_m887fd4d322338205, arg2_m887fd4d322338205, arg3_m887fd4d322338205);
            local9_8_m887fd4d322338205.setSelected(this.currentlyHovered == local9_8_m887fd4d322338205.icon);
            if (!local7_6_m887fd4d322338205 && local9_8_m887fd4d322338205.isHoveredOrFocused()) {
               this.currentlyHovered = local9_8_m887fd4d322338205.icon;
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   enum GameModeIcon {
      CREATIVE(Component.translatable("gameMode.creative"), "gamemode creative", new ItemStack(Blocks.GRASS_BLOCK)),
      SURVIVAL(Component.translatable("gameMode.survival"), "gamemode survival", new ItemStack(Items.IRON_SWORD)),
      ADVENTURE(Component.translatable("gameMode.adventure"), "gamemode adventure", new ItemStack(Items.MAP)),
      SPECTATOR(Component.translatable("gameMode.spectator"), "gamemode spectator", new ItemStack(Items.ENDER_EYE));

      protected static final GameModeSwitcherScreen.GameModeIcon[] VALUES = values();
      private static final int ICON_AREA = 16;
      protected static final int ICON_TOP_LEFT = 5;
      final Component name;
      final String command;
      final ItemStack renderStack;

      GameModeIcon(Component arg2_m5bc85b91f6f3a356, String arg3_m5bc85b91f6f3a356, ItemStack arg4_m5bc85b91f6f3a356) {
         this.name = arg2_m5bc85b91f6f3a356;
         this.command = arg3_m5bc85b91f6f3a356;
         this.renderStack = arg4_m5bc85b91f6f3a356;
      }

      void drawIcon(GuiGraphics arg0_m9657e77075d9f3ee, int arg1_m9657e77075d9f3ee, int arg2_m9657e77075d9f3ee) {
         arg0_m9657e77075d9f3ee.renderItem(this.renderStack, arg1_m9657e77075d9f3ee, arg2_m9657e77075d9f3ee);
      }

      Component getName() {
         return this.name;
      }

      String getCommand() {
         return this.command;
      }

      GameModeSwitcherScreen.GameModeIcon getNext() {
         return switch (this) {
            case CREATIVE -> SURVIVAL;
            case SURVIVAL -> ADVENTURE;
            case ADVENTURE -> SPECTATOR;
            case SPECTATOR -> CREATIVE;
         };
      }

      static GameModeSwitcherScreen.GameModeIcon getFromGameType(GameType arg0_me875cb1067923364) {
         return switch (arg0_me875cb1067923364) {
            case SPECTATOR -> SPECTATOR;
            case SURVIVAL -> SURVIVAL;
            case CREATIVE -> CREATIVE;
            case ADVENTURE -> ADVENTURE;
         };
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class GameModeSlot extends AbstractWidget {
      final GameModeSwitcherScreen.GameModeIcon icon;
      private boolean isSelected;

      private void drawSelection(GuiGraphics arg0_m754c1b6f2032b451) {
         arg0_m754c1b6f2032b451.blitSprite(RenderType::guiTextured, GameModeSwitcherScreen.SELECTION_SPRITE, this.getX(), this.getY(), 26, 26);
      }

      @Override
      public void updateWidgetNarration(NarrationElementOutput arg0_mb2cd781034e678c2) {
         this.defaultButtonNarrationText(arg0_mb2cd781034e678c2);
      }

      public GameModeSlot(GameModeSwitcherScreen.GameModeIcon arg0_m6b0404f98f5ed0a5, int arg1_m6b0404f98f5ed0a5, int arg2_m6b0404f98f5ed0a5) {
         super(arg1_m6b0404f98f5ed0a5, arg2_m6b0404f98f5ed0a5, 26, 26, arg0_m6b0404f98f5ed0a5.getName());
         this.icon = arg0_m6b0404f98f5ed0a5;
      }

      public void setSelected(boolean arg0_mb0bdf8408ad4f324) {
         this.isSelected = arg0_mb0bdf8408ad4f324;
      }

      @Override
      public boolean isHoveredOrFocused() {
         return super.isHoveredOrFocused() || this.isSelected;
      }

      @Override
      public void renderWidget(GuiGraphics arg0_maa1ae23602b5167e, int arg1_maa1ae23602b5167e, int arg2_maa1ae23602b5167e, float arg3_maa1ae23602b5167e) {
         this.drawSlot(arg0_maa1ae23602b5167e);
         this.icon.drawIcon(arg0_maa1ae23602b5167e, this.getX() + 5, this.getY() + 5);
         if (this.isSelected) {
            this.drawSelection(arg0_maa1ae23602b5167e);
         }
      }

      private void drawSlot(GuiGraphics arg0_m7931103efda3bd64) {
         arg0_m7931103efda3bd64.blitSprite(RenderType::guiTextured, GameModeSwitcherScreen.SLOT_SPRITE, this.getX(), this.getY(), 26, 26);
      }
   }
}

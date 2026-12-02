package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.RealmsUtil;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.realmsclient.dto.PlayerInfo;
import com.mojang.realmsclient.gui.screens.RealmsConfirmScreen;
import com.mojang.realmsclient.dto.Ops;

@OnlyIn(Dist.CLIENT)
public class RealmsPlayerScreen extends RealmsScreen {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable("mco.configure.world.players.title");
   static final Component QUESTION_TITLE = Component.translatable("mco.question");
   private static final int PADDING = 8;
   final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private final RealmsConfigureWorldScreen lastScreen;
   final RealmsServer serverData;
   @Nullable
   private RealmsPlayerScreen.InvitedObjectSelectionList invitedList;
   boolean stateChanged;

   @Override
   public void onClose() {
      this.backButtonClicked();
   }

   @Override
   public void init() {
      this.layout.addTitleHeader(TITLE, this.font);
      this.invitedList = this.layout.addToContents(new RealmsPlayerScreen.InvitedObjectSelectionList());
      this.repopulateInvitedList();
      LinearLayout local1_1_m3cb0bb99eb5c02fe = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      local1_1_m3cb0bb99eb5c02fe.addChild(
         Button.builder(
               Component.translatable("mco.configure.world.buttons.invite"),
               arg0_m438ddf53ce789c2d -> this.minecraft.setScreen(new RealmsInviteScreen(this.lastScreen, this, this.serverData))
            )
            .build()
      );
      local1_1_m3cb0bb99eb5c02fe.addChild(Button.builder(CommonComponents.GUI_BACK, arg0_m9bc59a94ad2eb491 -> this.onClose()).build());
      this.layout.visitWidgets(arg0_me5dc677c1fb47300 -> {
         AbstractWidget local2_1_me5dc677c1fb47300 = this.addRenderableWidget(arg0_me5dc677c1fb47300);
      });
      this.repositionElements();
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
      if (this.invitedList != null) {
         this.invitedList.updateSize(this.width, this.layout);
      }
   }

   void repopulateInvitedList() {
      if (this.invitedList != null) {
         this.invitedList.children().clear();

         for (com.mojang.realmsclient.dto.PlayerInfo local2_2_mf875bbc9e6968220 : this.serverData.players) {
            this.invitedList.children().add(new RealmsPlayerScreen.Entry(local2_2_mf875bbc9e6968220));
         }
      }
   }

   private void backButtonClicked() {
      if (this.stateChanged) {
         this.minecraft.setScreen(this.lastScreen.getNewScreen());
      } else {
         this.minecraft.setScreen(this.lastScreen);
      }
   }

   public RealmsPlayerScreen(RealmsConfigureWorldScreen arg0_m8e9b2f668760094f, RealmsServer arg1_m8e9b2f668760094f) {
      super(TITLE);
      this.lastScreen = arg0_m8e9b2f668760094f;
      this.serverData = arg1_m8e9b2f668760094f;
   }

   @OnlyIn(Dist.CLIENT)
   class Entry extends ContainerObjectSelectionList.Entry<RealmsPlayerScreen.Entry> {
      private static final Component NORMAL_USER_TEXT = Component.translatable("mco.configure.world.invites.normal.tooltip");
      private static final Component OP_TEXT = Component.translatable("mco.configure.world.invites.ops.tooltip");
      private static final Component REMOVE_TEXT = Component.translatable("mco.configure.world.invites.remove.tooltip");
      private static final ResourceLocation MAKE_OP_SPRITE = ResourceLocation.withDefaultNamespace("player_list/make_operator");
      private static final ResourceLocation REMOVE_OP_SPRITE = ResourceLocation.withDefaultNamespace("player_list/remove_operator");
      private static final ResourceLocation REMOVE_PLAYER_SPRITE = ResourceLocation.withDefaultNamespace("player_list/remove_player");
      private static final int ICON_WIDTH = 8;
      private static final int ICON_HEIGHT = 7;
      private final com.mojang.realmsclient.dto.PlayerInfo playerInfo;
      private final Button removeButton;
      private final Button makeOpButton;
      private final Button removeOpButton;

      private void updateOpButtons() {
         this.makeOpButton.visible = !this.playerInfo.isOperator();
         this.removeOpButton.visible = !this.makeOpButton.visible;
      }

      private void uninvite(int arg0_mb7a441ed91318ea0) {
         if (arg0_mb7a441ed91318ea0 >= 0 && arg0_mb7a441ed91318ea0 < RealmsPlayerScreen.this.serverData.players.size()) {
            com.mojang.realmsclient.dto.PlayerInfo local2_1_mb7a441ed91318ea0 = RealmsPlayerScreen.this.serverData.players.get(arg0_mb7a441ed91318ea0);
            com.mojang.realmsclient.gui.screens.RealmsConfirmScreen local3_2_mb7a441ed91318ea0 = new com.mojang.realmsclient.gui.screens.RealmsConfirmScreen(arg2_mab2e756bd4d5c568 -> {
               if (arg2_mab2e756bd4d5c568) {
                  RealmsClient local4_1_mab2e756bd4d5c568 = RealmsClient.create();

                  try {
                     local4_1_mab2e756bd4d5c568.uninvite(RealmsPlayerScreen.this.serverData.id, local2_1_mb7a441ed91318ea0.getUuid());
                  } catch (RealmsServiceException local5_4_mab2e756bd4d5c568) {
                     RealmsPlayerScreen.LOGGER.error("Couldn't uninvite user", local5_4_mab2e756bd4d5c568);
                  }

                  RealmsPlayerScreen.this.serverData.players.remove(arg0_mb7a441ed91318ea0);
                  RealmsPlayerScreen.this.repopulateInvitedList();
               }

               RealmsPlayerScreen.this.stateChanged = true;
               RealmsPlayerScreen.this.minecraft.setScreen(RealmsPlayerScreen.this);
            }, RealmsPlayerScreen.QUESTION_TITLE, Component.translatable("mco.configure.world.uninvite.player", local2_1_mb7a441ed91318ea0.getName()));
            RealmsPlayerScreen.this.minecraft.setScreen(local3_2_mb7a441ed91318ea0);
         }
      }

      @Override
      public void render(
         GuiGraphics arg0_m62b936879de99292,
         int arg1_m62b936879de99292,
         int arg2_m62b936879de99292,
         int arg3_m62b936879de99292,
         int arg4_m62b936879de99292,
         int arg5_m62b936879de99292,
         int arg6_m62b936879de99292,
         int arg7_m62b936879de99292,
         boolean arg8_m62b936879de99292,
         float arg9_m62b936879de99292
      ) {
         int local11_1_m62b936879de99292;
         if (!this.playerInfo.getAccepted()) {
            local11_1_m62b936879de99292 = -6250336;
         } else if (this.playerInfo.getOnline()) {
            local11_1_m62b936879de99292 = 8388479;
         } else {
            local11_1_m62b936879de99292 = -1;
         }

         int local12_6_m62b936879de99292 = arg2_m62b936879de99292 + arg5_m62b936879de99292 / 2 - 16;
         RealmsUtil.renderPlayerFace(arg0_m62b936879de99292, arg3_m62b936879de99292, local12_6_m62b936879de99292, 32, this.playerInfo.getUuid());
         int local13_7_m62b936879de99292 = arg2_m62b936879de99292 + arg5_m62b936879de99292 / 2 - 4;
         arg0_m62b936879de99292.drawString(
            RealmsPlayerScreen.this.font, this.playerInfo.getName(), arg3_m62b936879de99292 + 8 + 32, local13_7_m62b936879de99292, local11_1_m62b936879de99292
         );
         int local14_8_m62b936879de99292 = arg2_m62b936879de99292 + arg5_m62b936879de99292 / 2 - 10;
         int local15_9_m62b936879de99292 = arg3_m62b936879de99292 + arg4_m62b936879de99292 - this.removeButton.getWidth();
         this.removeButton.setPosition(local15_9_m62b936879de99292, local14_8_m62b936879de99292);
         this.removeButton.render(arg0_m62b936879de99292, arg6_m62b936879de99292, arg7_m62b936879de99292, arg9_m62b936879de99292);
         int local16_10_m62b936879de99292 = local15_9_m62b936879de99292 - this.activeOpButton().getWidth() - 8;
         this.makeOpButton.setPosition(local16_10_m62b936879de99292, local14_8_m62b936879de99292);
         this.makeOpButton.render(arg0_m62b936879de99292, arg6_m62b936879de99292, arg7_m62b936879de99292, arg9_m62b936879de99292);
         this.removeOpButton.setPosition(local16_10_m62b936879de99292, local14_8_m62b936879de99292);
         this.removeOpButton.render(arg0_m62b936879de99292, arg6_m62b936879de99292, arg7_m62b936879de99292, arg9_m62b936879de99292);
      }

      private void updateOps(com.mojang.realmsclient.dto.Ops arg0_ma5203e771a19653a) {
         for (com.mojang.realmsclient.dto.PlayerInfo local3_2_ma5203e771a19653a : RealmsPlayerScreen.this.serverData.players) {
            local3_2_ma5203e771a19653a.setOperator(arg0_ma5203e771a19653a.ops.contains(local3_2_ma5203e771a19653a.getName()));
         }
      }

      @Override
      public List<? extends GuiEventListener> children() {
         return ImmutableList.of(this.activeOpButton(), this.removeButton);
      }

      private void op(int arg0_mcbdb5c51bd379a39) {
         RealmsClient local2_1_mcbdb5c51bd379a39 = RealmsClient.create();
         UUID local3_2_mcbdb5c51bd379a39 = RealmsPlayerScreen.this.serverData.players.get(arg0_mcbdb5c51bd379a39).getUuid();

         try {
            this.updateOps(local2_1_mcbdb5c51bd379a39.op(RealmsPlayerScreen.this.serverData.id, local3_2_mcbdb5c51bd379a39));
         } catch (RealmsServiceException local4_5_mcbdb5c51bd379a39) {
            RealmsPlayerScreen.LOGGER.error("Couldn't op the user", local4_5_mcbdb5c51bd379a39);
         }

         this.updateOpButtons();
      }

      @Override
      public List<? extends NarratableEntry> narratables() {
         return ImmutableList.of(this.activeOpButton(), this.removeButton);
      }

      public Entry(com.mojang.realmsclient.dto.PlayerInfo arg1_m7b88ec35744c3e6b) {
         this.playerInfo = arg1_m7b88ec35744c3e6b;
         int local3_1_m7b88ec35744c3e6b = RealmsPlayerScreen.this.serverData.players.indexOf(this.playerInfo);
         this.makeOpButton = SpriteIconButton.builder(NORMAL_USER_TEXT, arg1_m35868e1df3508e77 -> this.op(local3_1_m7b88ec35744c3e6b), false)
            .sprite(MAKE_OP_SPRITE, 8, 7)
            .width(16 + RealmsPlayerScreen.this.font.width(NORMAL_USER_TEXT))
            .narration(
               arg1_md4b21f6aaeea99a6 -> CommonComponents.joinForNarration(
                  Component.translatable("mco.invited.player.narration", arg1_m7b88ec35744c3e6b.getName()),
                  arg1_md4b21f6aaeea99a6.get(),
                  Component.translatable("narration.cycle_button.usage.focused", OP_TEXT)
               )
            )
            .build();
         this.removeOpButton = SpriteIconButton.builder(OP_TEXT, arg1_m0980301fdaba5fa1 -> this.deop(local3_1_m7b88ec35744c3e6b), false)
            .sprite(REMOVE_OP_SPRITE, 8, 7)
            .width(16 + RealmsPlayerScreen.this.font.width(OP_TEXT))
            .narration(
               arg1_mf07b853e7a038682 -> CommonComponents.joinForNarration(
                  Component.translatable("mco.invited.player.narration", arg1_m7b88ec35744c3e6b.getName()),
                  arg1_mf07b853e7a038682.get(),
                  Component.translatable("narration.cycle_button.usage.focused", NORMAL_USER_TEXT)
               )
            )
            .build();
         this.removeButton = SpriteIconButton.builder(REMOVE_TEXT, arg1_m0bc982eec20632a9 -> this.uninvite(local3_1_m7b88ec35744c3e6b), false)
            .sprite(REMOVE_PLAYER_SPRITE, 8, 7)
            .width(16 + RealmsPlayerScreen.this.font.width(REMOVE_TEXT))
            .narration(
               arg1_md0814bd0f1d67697 -> CommonComponents.joinForNarration(
                  Component.translatable("mco.invited.player.narration", arg1_m7b88ec35744c3e6b.getName()), arg1_md0814bd0f1d67697.get()
               )
            )
            .build();
         this.updateOpButtons();
      }

      private Button activeOpButton() {
         return this.makeOpButton.visible ? this.makeOpButton : this.removeOpButton;
      }

      private void deop(int arg0_m87e668dc3c06de02) {
         RealmsClient local2_1_m87e668dc3c06de02 = RealmsClient.create();
         UUID local3_2_m87e668dc3c06de02 = RealmsPlayerScreen.this.serverData.players.get(arg0_m87e668dc3c06de02).getUuid();

         try {
            this.updateOps(local2_1_m87e668dc3c06de02.deop(RealmsPlayerScreen.this.serverData.id, local3_2_m87e668dc3c06de02));
         } catch (RealmsServiceException local4_5_m87e668dc3c06de02) {
            RealmsPlayerScreen.LOGGER.error("Couldn't deop the user", local4_5_m87e668dc3c06de02);
         }

         this.updateOpButtons();
      }
   }

   @OnlyIn(Dist.CLIENT)
   class InvitedObjectSelectionList extends ContainerObjectSelectionList<RealmsPlayerScreen.Entry> {
      private static final int ITEM_HEIGHT = 36;

      @Override
      protected void renderHeader(GuiGraphics arg0_m6358d7452da91165, int arg1_m6358d7452da91165, int arg2_m6358d7452da91165) {
         String local4_3_m6358d7452da91165 = RealmsPlayerScreen.this.serverData.players != null
            ? Integer.toString(RealmsPlayerScreen.this.serverData.players.size())
            : "0";
         Component local5_4_m6358d7452da91165 = Component.translatable("mco.configure.world.invited.number", local4_3_m6358d7452da91165)
            .withStyle(ChatFormatting.UNDERLINE);
         arg0_m6358d7452da91165.drawString(
            RealmsPlayerScreen.this.font,
            local5_4_m6358d7452da91165,
            arg1_m6358d7452da91165 + this.getRowWidth() / 2 - RealmsPlayerScreen.this.font.width(local5_4_m6358d7452da91165) / 2,
            arg2_m6358d7452da91165,
            -1
         );
      }

      @Override
      public int getRowWidth() {
         return 300;
      }

      public InvitedObjectSelectionList() {
         super(
            Minecraft.getInstance(),
            RealmsPlayerScreen.this.width,
            RealmsPlayerScreen.this.layout.getContentHeight(),
            RealmsPlayerScreen.this.layout.getHeaderHeight(),
            36,
            13
         );
      }
   }
}

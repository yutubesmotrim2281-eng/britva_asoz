package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.PendingInvite;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RealmsDataFetcher;
import com.mojang.realmsclient.gui.RowButton;
import com.mojang.realmsclient.util.RealmsUtil;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsPendingInvitesScreen extends RealmsScreen {
   static final ResourceLocation ACCEPT_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("pending_invite/accept_highlighted");
   static final ResourceLocation ACCEPT_SPRITE = ResourceLocation.withDefaultNamespace("pending_invite/accept");
   static final ResourceLocation REJECT_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("pending_invite/reject_highlighted");
   static final ResourceLocation REJECT_SPRITE = ResourceLocation.withDefaultNamespace("pending_invite/reject");
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component NO_PENDING_INVITES_TEXT = Component.translatable("mco.invites.nopending");
   static final Component ACCEPT_INVITE = Component.translatable("mco.invites.button.accept");
   static final Component REJECT_INVITE = Component.translatable("mco.invites.button.reject");
   private final Screen lastScreen;
   private final CompletableFuture<List<PendingInvite>> pendingInvites = CompletableFuture.supplyAsync(() -> {
      try {
         return RealmsClient.create().pendingInvites().pendingInvites;
      } catch (RealmsServiceException local0_3_madd3fed0aa34abe7) {
         LOGGER.error("Couldn't list invites", local0_3_madd3fed0aa34abe7);
         return List.of();
      }
   }, Util.ioPool());
   @Nullable
   Component toolTip;
   RealmsPendingInvitesScreen.PendingInvitationSelectionList pendingInvitationSelectionList;
   private Button acceptButton;
   private Button rejectButton;

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   void handleInvitation(boolean arg0_m9202a90c55a9e401) {
      if (this.pendingInvitationSelectionList.getSelected() instanceof RealmsPendingInvitesScreen.Entry local2_1_m9202a90c55a9e401) {
         String local3_2_m9202a90c55a9e401 = local2_1_m9202a90c55a9e401.pendingInvite.invitationId;
         CompletableFuture.<Boolean>supplyAsync(() -> {
            try {
               RealmsClient local2_1_m700fa905ba8c5dcc = RealmsClient.create();
               if (arg0_m9202a90c55a9e401) {
                  local2_1_m700fa905ba8c5dcc.acceptInvitation(local3_2_m9202a90c55a9e401);
               } else {
                  local2_1_m700fa905ba8c5dcc.rejectInvitation(local3_2_m9202a90c55a9e401);
               }

               return true;
            } catch (RealmsServiceException local2_6_m700fa905ba8c5dcc) {
               LOGGER.error("Couldn't handle invite", local2_6_m700fa905ba8c5dcc);
               return false;
            }
         }, Util.ioPool()).thenAcceptAsync(arg2_m52d9c2f9d058ab1a -> {
            if (arg2_m52d9c2f9d058ab1a) {
               this.pendingInvitationSelectionList.removeInvitation(local2_1_m9202a90c55a9e401);
               this.updateButtonStates();
               RealmsDataFetcher local4_1_m52d9c2f9d058ab1a = this.minecraft.realmsDataFetcher();
               if (arg0_m9202a90c55a9e401) {
                  local4_1_m52d9c2f9d058ab1a.task.reset();
               }

               local4_1_m52d9c2f9d058ab1a.pendingInvitesTask.reset();
            }
         }, this.screenExecutor);
      }
   }

   public RealmsPendingInvitesScreen(Screen arg0_m87ca110a667b841d, Component arg1_m87ca110a667b841d) {
      super(arg1_m87ca110a667b841d);
      this.lastScreen = arg0_m87ca110a667b841d;
   }

   void updateButtonStates() {
      RealmsPendingInvitesScreen.Entry local1_1_m5744ca60d8f80ff4 = this.pendingInvitationSelectionList.getSelected();
      this.acceptButton.visible = local1_1_m5744ca60d8f80ff4 != null;
      this.rejectButton.visible = local1_1_m5744ca60d8f80ff4 != null;
   }

   @Override
   public void render(GuiGraphics arg0_m834d5b30854881c8, int arg1_m834d5b30854881c8, int arg2_m834d5b30854881c8, float arg3_m834d5b30854881c8) {
      this.toolTip = null;
      super.render(arg0_m834d5b30854881c8, arg1_m834d5b30854881c8, arg2_m834d5b30854881c8, arg3_m834d5b30854881c8);
      arg0_m834d5b30854881c8.drawCenteredString(this.font, this.title, this.width / 2, 12, -1);
      if (this.toolTip != null) {
         arg0_m834d5b30854881c8.renderTooltip(this.font, this.toolTip, arg1_m834d5b30854881c8, arg2_m834d5b30854881c8);
      }

      if (this.pendingInvites.isDone() && this.pendingInvitationSelectionList.hasPendingInvites()) {
         arg0_m834d5b30854881c8.drawCenteredString(this.font, NO_PENDING_INVITES_TEXT, this.width / 2, this.height / 2 - 20, -1);
      }
   }

   @Override
   public void init() {
      RealmsMainScreen.refreshPendingInvites();
      this.pendingInvitationSelectionList = new RealmsPendingInvitesScreen.PendingInvitationSelectionList();
      this.pendingInvites
         .thenAcceptAsync(
            arg0_m4d38ff284e9cdaa0 -> {
               List<RealmsPendingInvitesScreen.Entry> local2_1_m4d38ff284e9cdaa0 = arg0_m4d38ff284e9cdaa0.stream()
                  .map(arg0_mcd842f72705d4850 -> new RealmsPendingInvitesScreen.Entry(arg0_mcd842f72705d4850))
                  .toList();
               this.pendingInvitationSelectionList.replaceEntries(local2_1_m4d38ff284e9cdaa0);
               if (local2_1_m4d38ff284e9cdaa0.isEmpty()) {
                  this.minecraft.getNarrator().say(NO_PENDING_INVITES_TEXT);
               }
            },
            this.screenExecutor
         );
      this.addRenderableWidget(this.pendingInvitationSelectionList);
      this.acceptButton = this.addRenderableWidget(
         Button.builder(ACCEPT_INVITE, arg0_m1ae236b7b9115d95 -> this.handleInvitation(true)).bounds(this.width / 2 - 174, this.height - 32, 100, 20).build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, arg0_me6dae97c80f03c8a -> this.onClose()).bounds(this.width / 2 - 50, this.height - 32, 100, 20).build()
      );
      this.rejectButton = this.addRenderableWidget(
         Button.builder(REJECT_INVITE, arg0_m96b3e6ac099e17fe -> this.handleInvitation(false)).bounds(this.width / 2 + 74, this.height - 32, 100, 20).build()
      );
      this.updateButtonStates();
   }

   @OnlyIn(Dist.CLIENT)
   class Entry extends ObjectSelectionList.Entry<RealmsPendingInvitesScreen.Entry> {
      private static final int TEXT_LEFT = 38;
      final PendingInvite pendingInvite;
      private final List<RowButton> rowButtons;

      @Override
      public Component getNarration() {
         Component local1_1_mc07115c6aae59581 = CommonComponents.joinLines(
            Component.literal(this.pendingInvite.realmName),
            Component.literal(this.pendingInvite.realmOwnerName),
            RealmsUtil.convertToAgePresentationFromInstant(this.pendingInvite.date)
         );
         return Component.translatable("narrator.select", local1_1_mc07115c6aae59581);
      }

      Entry(PendingInvite arg1_mcba9503fd3a4e2b6) {
         this.pendingInvite = arg1_mcba9503fd3a4e2b6;
         this.rowButtons = Arrays.asList(new RealmsPendingInvitesScreen.Entry.AcceptRowButton(), new RealmsPendingInvitesScreen.Entry.RejectRowButton());
      }

      @Override
      public void render(
         GuiGraphics arg0_m94a0e4c558fba976,
         int arg1_m94a0e4c558fba976,
         int arg2_m94a0e4c558fba976,
         int arg3_m94a0e4c558fba976,
         int arg4_m94a0e4c558fba976,
         int arg5_m94a0e4c558fba976,
         int arg6_m94a0e4c558fba976,
         int arg7_m94a0e4c558fba976,
         boolean arg8_m94a0e4c558fba976,
         float arg9_m94a0e4c558fba976
      ) {
         this.renderPendingInvitationItem(
            arg0_m94a0e4c558fba976, this.pendingInvite, arg3_m94a0e4c558fba976, arg2_m94a0e4c558fba976, arg6_m94a0e4c558fba976, arg7_m94a0e4c558fba976
         );
      }

      @Override
      public boolean mouseClicked(double arg0_m0721cb71dcc296fe, double arg1_m0721cb71dcc296fe, int arg2_m0721cb71dcc296fe) {
         RowButton.rowButtonMouseClicked(
            RealmsPendingInvitesScreen.this.pendingInvitationSelectionList,
            this,
            this.rowButtons,
            arg2_m0721cb71dcc296fe,
            arg0_m0721cb71dcc296fe,
            arg1_m0721cb71dcc296fe
         );
         return super.mouseClicked(arg0_m0721cb71dcc296fe, arg1_m0721cb71dcc296fe, arg2_m0721cb71dcc296fe);
      }

      private void renderPendingInvitationItem(
         GuiGraphics arg0_m3521bc20507145c1,
         PendingInvite arg1_m3521bc20507145c1,
         int arg2_m3521bc20507145c1,
         int arg3_m3521bc20507145c1,
         int arg4_m3521bc20507145c1,
         int arg5_m3521bc20507145c1
      ) {
         arg0_m3521bc20507145c1.drawString(
            RealmsPendingInvitesScreen.this.font, arg1_m3521bc20507145c1.realmName, arg2_m3521bc20507145c1 + 38, arg3_m3521bc20507145c1 + 1, -1
         );
         arg0_m3521bc20507145c1.drawString(
            RealmsPendingInvitesScreen.this.font, arg1_m3521bc20507145c1.realmOwnerName, arg2_m3521bc20507145c1 + 38, arg3_m3521bc20507145c1 + 12, 7105644
         );
         arg0_m3521bc20507145c1.drawString(
            RealmsPendingInvitesScreen.this.font,
            RealmsUtil.convertToAgePresentationFromInstant(arg1_m3521bc20507145c1.date),
            arg2_m3521bc20507145c1 + 38,
            arg3_m3521bc20507145c1 + 24,
            7105644
         );
         RowButton.drawButtonsInRow(
            arg0_m3521bc20507145c1,
            this.rowButtons,
            RealmsPendingInvitesScreen.this.pendingInvitationSelectionList,
            arg2_m3521bc20507145c1,
            arg3_m3521bc20507145c1,
            arg4_m3521bc20507145c1,
            arg5_m3521bc20507145c1
         );
         RealmsUtil.renderPlayerFace(arg0_m3521bc20507145c1, arg2_m3521bc20507145c1, arg3_m3521bc20507145c1, 32, arg1_m3521bc20507145c1.realmOwnerUuid);
      }

      @OnlyIn(Dist.CLIENT)
      class AcceptRowButton extends RowButton {
         @Override
         protected void draw(GuiGraphics arg0_m82994f30630010e4, int arg1_m82994f30630010e4, int arg2_m82994f30630010e4, boolean arg3_m82994f30630010e4) {
            arg0_m82994f30630010e4.blitSprite(
               RenderType::guiTextured,
               arg3_m82994f30630010e4 ? RealmsPendingInvitesScreen.ACCEPT_HIGHLIGHTED_SPRITE : RealmsPendingInvitesScreen.ACCEPT_SPRITE,
               arg1_m82994f30630010e4,
               arg2_m82994f30630010e4,
               18,
               18
            );
            if (arg3_m82994f30630010e4) {
               RealmsPendingInvitesScreen.this.toolTip = RealmsPendingInvitesScreen.ACCEPT_INVITE;
            }
         }

         @Override
         public void onClick(int arg0_m0c4431703d5d9ca0) {
            RealmsPendingInvitesScreen.this.handleInvitation(true);
         }

         AcceptRowButton() {
            super(15, 15, 215, 5);
         }
      }

      @OnlyIn(Dist.CLIENT)
      class RejectRowButton extends RowButton {
         @Override
         protected void draw(GuiGraphics arg0_m991baaf3827a478b, int arg1_m991baaf3827a478b, int arg2_m991baaf3827a478b, boolean arg3_m991baaf3827a478b) {
            arg0_m991baaf3827a478b.blitSprite(
               RenderType::guiTextured,
               arg3_m991baaf3827a478b ? RealmsPendingInvitesScreen.REJECT_HIGHLIGHTED_SPRITE : RealmsPendingInvitesScreen.REJECT_SPRITE,
               arg1_m991baaf3827a478b,
               arg2_m991baaf3827a478b,
               18,
               18
            );
            if (arg3_m991baaf3827a478b) {
               RealmsPendingInvitesScreen.this.toolTip = RealmsPendingInvitesScreen.REJECT_INVITE;
            }
         }

         @Override
         public void onClick(int arg0_m13b2d01a479b9d02) {
            RealmsPendingInvitesScreen.this.handleInvitation(false);
         }

         RejectRowButton() {
            super(15, 15, 235, 5);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   class PendingInvitationSelectionList extends ObjectSelectionList<RealmsPendingInvitesScreen.Entry> {
      public boolean hasPendingInvites() {
         return this.getItemCount() == 0;
      }

      public PendingInvitationSelectionList() {
         super(Minecraft.getInstance(), RealmsPendingInvitesScreen.this.width, RealmsPendingInvitesScreen.this.height - 72, 32, 36);
      }

      public void removeInvitation(RealmsPendingInvitesScreen.Entry arg0_maa535c9a4f114f8e) {
         this.removeEntry(arg0_maa535c9a4f114f8e);
      }

      @Override
      public int getRowWidth() {
         return 260;
      }

      @Override
      public void setSelectedIndex(int arg0_md27918ef083eb882) {
         super.setSelectedIndex(arg0_md27918ef083eb882);
         RealmsPendingInvitesScreen.this.updateButtonStates();
      }
   }
}

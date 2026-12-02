package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.StringUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsInviteScreen extends RealmsScreen {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable("mco.configure.world.buttons.invite");
   private static final Component NAME_LABEL = Component.translatable("mco.configure.world.invite.profile.name").withColor(-6250336);
   private static final Component INVITING_PLAYER_TEXT = Component.translatable("mco.configure.world.players.inviting").withColor(-6250336);
   private static final Component NO_SUCH_PLAYER_ERROR_TEXT = Component.translatable("mco.configure.world.players.error").withColor(-65536);
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private EditBox profileName;
   private Button inviteButton;
   private final RealmsServer serverData;
   private final RealmsConfigureWorldScreen configureScreen;
   private final Screen lastScreen;
   @Nullable
   private Component message;

   private void showMessage(Component arg0_mcc559cc9e8f7f756) {
      this.message = arg0_mcc559cc9e8f7f756;
      this.minecraft.getNarrator().sayNow(arg0_mcc559cc9e8f7f756);
   }

   @Override
   public void init() {
      this.layout.addTitleHeader(TITLE, this.font);
      LinearLayout local1_1_mf3218c8f46bfccfc = this.layout.addToContents(LinearLayout.vertical().spacing(8));
      this.profileName = new EditBox(this.minecraft.font, 200, 20, Component.translatable("mco.configure.world.invite.profile.name"));
      local1_1_mf3218c8f46bfccfc.addChild(CommonLayouts.labeledElement(this.font, this.profileName, NAME_LABEL));
      this.inviteButton = local1_1_mf3218c8f46bfccfc.addChild(Button.builder(TITLE, arg0_m0390cd22131c7c42 -> this.onInvite()).width(200).build());
      this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, arg0_m9e51dba2afa0f19e -> this.onClose()).width(200).build());
      this.layout.visitWidgets(arg0_mc0695a75d5293def -> {
         AbstractWidget local2_1_mc0695a75d5293def = this.addRenderableWidget(arg0_mc0695a75d5293def);
      });
      this.repositionElements();
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   public RealmsInviteScreen(RealmsConfigureWorldScreen arg0_md14a180bbe8b2b9b, Screen arg1_md14a180bbe8b2b9b, RealmsServer arg2_md14a180bbe8b2b9b) {
      super(TITLE);
      this.configureScreen = arg0_md14a180bbe8b2b9b;
      this.lastScreen = arg1_md14a180bbe8b2b9b;
      this.serverData = arg2_md14a180bbe8b2b9b;
   }

   @Override
   public void render(GuiGraphics arg0_mb21c9e878c04bfa7, int arg1_mb21c9e878c04bfa7, int arg2_mb21c9e878c04bfa7, float arg3_mb21c9e878c04bfa7) {
      super.render(arg0_mb21c9e878c04bfa7, arg1_mb21c9e878c04bfa7, arg2_mb21c9e878c04bfa7, arg3_mb21c9e878c04bfa7);
      if (this.message != null) {
         arg0_mb21c9e878c04bfa7.drawCenteredString(this.font, this.message, this.width / 2, this.inviteButton.getY() + this.inviteButton.getHeight() + 8, -1);
      }
   }

   private void onInvite() {
      if (StringUtil.isBlank(this.profileName.getValue())) {
         this.showMessage(NO_SUCH_PLAYER_ERROR_TEXT);
      } else {
         long local1_2_mce3077ab49851ecf = this.serverData.id;
         String local3_3_mce3077ab49851ecf = this.profileName.getValue().trim();
         this.inviteButton.active = false;
         this.profileName.setEditable(false);
         this.showMessage(INVITING_PLAYER_TEXT);
         CompletableFuture.<RealmsServer>supplyAsync(() -> {
            try {
               return RealmsClient.create().invite(local1_2_mce3077ab49851ecf, local3_3_mce3077ab49851ecf);
            } catch (Exception local3_3_m5ceb04b762f19b65) {
               LOGGER.error("Couldn't invite user");
               return null;
            }
         }, Util.ioPool()).thenAcceptAsync(arg0_m582f735a67fda989 -> {
            if (arg0_m582f735a67fda989 != null) {
               this.serverData.players = arg0_m582f735a67fda989.players;
               this.minecraft.setScreen(new RealmsPlayerScreen(this.configureScreen, this.serverData));
            } else {
               this.showMessage(NO_SUCH_PLAYER_ERROR_TEXT);
            }

            this.profileName.setEditable(true);
            this.inviteButton.active = true;
         }, this.screenExecutor);
      }
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.profileName);
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
   }
}

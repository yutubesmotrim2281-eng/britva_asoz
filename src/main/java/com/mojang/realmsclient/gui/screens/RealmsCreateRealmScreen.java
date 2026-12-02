package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.RealmsResetWorldScreen;
import com.mojang.realmsclient.util.task.RealmCreationTask;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.Util;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.StringUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsCreateRealmScreen extends RealmsScreen {
   private static final Component CREATE_REALM_TEXT = Component.translatable("mco.selectServer.create");
   private static final Component NAME_LABEL = Component.translatable("mco.configure.world.name");
   private static final Component DESCRIPTION_LABEL = Component.translatable("mco.configure.world.description");
   private static final int BUTTON_SPACING = 10;
   private static final int CONTENT_WIDTH = 210;
   private final RealmsMainScreen lastScreen;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   private EditBox nameBox;
   private EditBox editBox;
   private final Runnable createWorldRunnable;

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
   }

   private static RealmsServer createSnapshotRealm(RealmsServer arg0_m52119c5e81656027) {
      RealmsClient local1_1_m52119c5e81656027 = RealmsClient.create();

      try {
         return local1_1_m52119c5e81656027.createSnapshotRealm(arg0_m52119c5e81656027.id);
      } catch (RealmsServiceException local2_4_m52119c5e81656027) {
         throw new RuntimeException(local2_4_m52119c5e81656027);
      }
   }

   private void createWorld(RealmsServer arg0_mf33793c7792d8bd6, boolean arg1_mf33793c7792d8bd6) {
      if (!arg0_mf33793c7792d8bd6.isSnapshotRealm() && arg1_mf33793c7792d8bd6) {
         AtomicBoolean local3_1_mf33793c7792d8bd6 = new AtomicBoolean();
         this.minecraft.setScreen(new AlertScreen(() -> {
            local3_1_mf33793c7792d8bd6.set(true);
            this.lastScreen.resetScreen();
            this.minecraft.setScreen(this.lastScreen);
         }, Component.translatable("mco.upload.preparing"), Component.empty()));
         CompletableFuture.<RealmsServer>supplyAsync(() -> createSnapshotRealm(arg0_mf33793c7792d8bd6), Util.backgroundExecutor()).thenAcceptAsync(arg1_m7e5a8c4debfc83d1 -> {
            if (!local3_1_mf33793c7792d8bd6.get()) {
               this.showResetWorldScreen(arg1_m7e5a8c4debfc83d1);
            }
         }, this.minecraft).exceptionallyAsync(arg0_mcd021cd4f3f630cc -> {
            this.lastScreen.resetScreen();
            Component local2_3_mcd021cd4f3f630cc;
            if (arg0_mcd021cd4f3f630cc.getCause() instanceof RealmsServiceException local3_2_mcd021cd4f3f630cc) {
               local2_3_mcd021cd4f3f630cc = local3_2_mcd021cd4f3f630cc.realmsError.errorMessage();
            } else {
               local2_3_mcd021cd4f3f630cc = Component.translatable("mco.errorMessage.initialize.failed");
            }

            this.minecraft.setScreen(new RealmsGenericErrorScreen(local2_3_mcd021cd4f3f630cc, this.lastScreen));
            return null;
         }, this.minecraft);
      } else {
         this.showResetWorldScreen(arg0_mf33793c7792d8bd6);
      }
   }

   @Override
   public void init() {
      this.layout.addTitleHeader(this.title, this.font);
      LinearLayout local1_1_mbabd24e5aa9e7f21 = this.layout.addToContents(LinearLayout.vertical()).spacing(10);
      Button local2_2_mbabd24e5aa9e7f21 = Button.builder(CommonComponents.GUI_CONTINUE, arg0_m6c8452cc856b849c -> this.createWorldRunnable.run()).build();
      local2_2_mbabd24e5aa9e7f21.active = false;
      this.nameBox = new EditBox(this.font, 210, 20, NAME_LABEL);
      this.nameBox.setResponder(arg1_m2513ec9fa7c0f359 -> local2_2_mbabd24e5aa9e7f21.active = !StringUtil.isBlank(arg1_m2513ec9fa7c0f359));
      this.editBox = new EditBox(this.font, 210, 20, DESCRIPTION_LABEL);
      local1_1_mbabd24e5aa9e7f21.addChild(CommonLayouts.labeledElement(this.font, this.nameBox, NAME_LABEL));
      local1_1_mbabd24e5aa9e7f21.addChild(CommonLayouts.labeledElement(this.font, this.editBox, DESCRIPTION_LABEL));
      LinearLayout local3_3_mbabd24e5aa9e7f21 = this.layout.addToFooter(LinearLayout.horizontal().spacing(10));
      local3_3_mbabd24e5aa9e7f21.addChild(local2_2_mbabd24e5aa9e7f21);
      local3_3_mbabd24e5aa9e7f21.addChild(Button.builder(CommonComponents.GUI_BACK, arg0_meab4b029d99d36e5 -> this.onClose()).build());
      this.layout.visitWidgets(arg0_maedb9f1fde11a8aa -> {
         AbstractWidget local2_1_maedb9f1fde11a8aa = this.addRenderableWidget(arg0_maedb9f1fde11a8aa);
      });
      this.repositionElements();
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.nameBox);
   }

   public RealmsCreateRealmScreen(RealmsMainScreen arg0_m2b01dda35c0658a4, RealmsServer arg1_m2b01dda35c0658a4, boolean arg2_m2b01dda35c0658a4) {
      super(CREATE_REALM_TEXT);
      this.lastScreen = arg0_m2b01dda35c0658a4;
      this.createWorldRunnable = () -> this.createWorld(arg1_m2b01dda35c0658a4, arg2_m2b01dda35c0658a4);
   }

   private void showResetWorldScreen(RealmsServer arg0_m03eaf39b3444a96d) {
      RealmCreationTask local2_1_m03eaf39b3444a96d = new RealmCreationTask(arg0_m03eaf39b3444a96d.id, this.nameBox.getValue(), this.editBox.getValue());
      RealmsResetWorldScreen local3_2_m03eaf39b3444a96d = RealmsResetWorldScreen.forNewRealm(
         this, arg0_m03eaf39b3444a96d, local2_1_m03eaf39b3444a96d, () -> this.minecraft.execute(() -> {
            RealmsMainScreen.refreshServerList();
            this.minecraft.setScreen(this.lastScreen);
         })
      );
      this.minecraft.setScreen(local3_2_m03eaf39b3444a96d);
   }
}

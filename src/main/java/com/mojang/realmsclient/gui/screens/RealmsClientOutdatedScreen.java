package com.mojang.realmsclient.gui.screens;

import net.minecraft.SharedConstants;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsClientOutdatedScreen extends RealmsScreen {
   private static final Component INCOMPATIBLE_TITLE = Component.translatable("mco.client.incompatible.title").withColor(-65536);
   private static final Component INCOMPATIBLE_CLIENT_VERSION = Component.literal(SharedConstants.getCurrentVersion().getName()).withColor(-65536);
   private static final Component UNSUPPORTED_SNAPSHOT_VERSION = Component.translatable("mco.client.unsupported.snapshot.version", INCOMPATIBLE_CLIENT_VERSION);
   private static final Component OUTDATED_STABLE_VERSION = Component.translatable("mco.client.outdated.stable.version", INCOMPATIBLE_CLIENT_VERSION);
   private final Screen lastScreen;
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   @Override
   public void init() {
      this.layout.addTitleHeader(INCOMPATIBLE_TITLE, this.font);
      this.layout.addToContents(new MultiLineTextWidget(this.getErrorMessage(), this.font).setCentered(true));
      this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, arg0_m42c66f6b56adf3a6 -> this.onClose()).width(200).build());
      this.layout.visitWidgets(arg0_m4a628c504ca49463 -> {
         AbstractWidget local2_1_m4a628c504ca49463 = this.addRenderableWidget(arg0_m4a628c504ca49463);
      });
      this.repositionElements();
   }

   private Component getErrorMessage() {
      return SharedConstants.getCurrentVersion().isStable() ? OUTDATED_STABLE_VERSION : UNSUPPORTED_SNAPSHOT_VERSION;
   }

   @Override
   protected void repositionElements() {
      this.layout.arrangeElements();
   }

   public RealmsClientOutdatedScreen(Screen arg0_m41e2863cc44a23e5) {
      super(INCOMPATIBLE_TITLE);
      this.lastScreen = arg0_m41e2863cc44a23e5;
   }
}

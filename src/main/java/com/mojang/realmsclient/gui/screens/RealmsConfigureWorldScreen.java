package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.dto.WorldTemplate;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RealmsWorldSlotButton;
import com.mojang.realmsclient.util.task.CloseServerTask;
import com.mojang.realmsclient.util.task.OpenServerTask;
import com.mojang.realmsclient.util.task.SwitchMinigameTask;
import com.mojang.realmsclient.util.task.SwitchSlotTask;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsConfigureWorldScreen extends RealmsScreen {
   private static final ResourceLocation EXPIRED_SPRITE = ResourceLocation.withDefaultNamespace("realm_status/expired");
   private static final ResourceLocation EXPIRES_SOON_SPRITE = ResourceLocation.withDefaultNamespace("realm_status/expires_soon");
   private static final ResourceLocation OPEN_SPRITE = ResourceLocation.withDefaultNamespace("realm_status/open");
   private static final ResourceLocation CLOSED_SPRITE = ResourceLocation.withDefaultNamespace("realm_status/closed");
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component WORLD_LIST_TITLE = Component.translatable("mco.configure.worlds.title");
   private static final Component TITLE = Component.translatable("mco.configure.world.title");
   private static final Component SERVER_EXPIRED_TOOLTIP = Component.translatable("mco.selectServer.expired");
   private static final Component SERVER_EXPIRING_SOON_TOOLTIP = Component.translatable("mco.selectServer.expires.soon");
   private static final Component SERVER_EXPIRING_IN_DAY_TOOLTIP = Component.translatable("mco.selectServer.expires.day");
   private static final Component SERVER_OPEN_TOOLTIP = Component.translatable("mco.selectServer.open");
   private static final Component SERVER_CLOSED_TOOLTIP = Component.translatable("mco.selectServer.closed");
   private static final int DEFAULT_BUTTON_WIDTH = 80;
   private static final int DEFAULT_BUTTON_OFFSET = 5;
   @Nullable
   private Component toolTip;
   private final RealmsMainScreen lastScreen;
   @Nullable
   private RealmsServer serverData;
   private final long serverId;
   private int leftX;
   private int rightX;
   private Button playersButton;
   private Button button;
   private Button subscriptionButton;
   private Button optionsButton;
   private Button backupButton;
   private Button resetWorldButton;
   private Button switchMinigameButton;
   private boolean stateChanged;
   private final List<RealmsWorldSlotButton> slotButtonList = Lists.newArrayList();

   private int centerButton(int arg0_mb14a41483b67287c, int arg1_mb14a41483b67287c) {
      return this.width / 2 - (arg1_mb14a41483b67287c * 105 - 5) / 2 + arg0_mb14a41483b67287c * 105;
   }

   public void saveSlotSettings(RealmsWorldOptions arg0_m93246580d112c002) {
      RealmsWorldOptions local2_1_m93246580d112c002 = this.serverData.slots.get(this.serverData.activeSlot);
      arg0_m93246580d112c002.templateId = local2_1_m93246580d112c002.templateId;
      arg0_m93246580d112c002.templateImage = local2_1_m93246580d112c002.templateImage;
      RealmsClient local3_2_m93246580d112c002 = RealmsClient.create();

      try {
         local3_2_m93246580d112c002.updateSlot(this.serverData.id, this.serverData.activeSlot, arg0_m93246580d112c002);
         this.serverData.slots.put(this.serverData.activeSlot, arg0_m93246580d112c002);
         if (local2_1_m93246580d112c002.gameMode != arg0_m93246580d112c002.gameMode || local2_1_m93246580d112c002.hardcore != arg0_m93246580d112c002.hardcore) {
            RealmsMainScreen.refreshServerList();
         }
      } catch (RealmsServiceException local4_6_m93246580d112c002) {
         LOGGER.error("Couldn't save slot settings", local4_6_m93246580d112c002);
         this.minecraft.setScreen(new RealmsGenericErrorScreen(local4_6_m93246580d112c002, this));
         return;
      }

      this.minecraft.setScreen(this);
   }

   public void fetchServerData(long arg0_me2ae4e5930892ba2) {
      new Thread(() -> {
         RealmsClient local3_1_m66f49e32f6dc3b15 = RealmsClient.create();

         try {
            RealmsServer local4_2_m66f49e32f6dc3b15 = local3_1_m66f49e32f6dc3b15.getOwnRealm(arg0_me2ae4e5930892ba2);
            this.minecraft.execute(() -> {
               this.serverData = local4_2_m66f49e32f6dc3b15;
               this.disableButtons();
               if (this.isMinigame()) {
                  this.show(this.switchMinigameButton);
               } else {
                  this.show(this.optionsButton);
                  this.show(this.backupButton);
                  this.show(this.resetWorldButton);
               }

               for (RealmsWorldSlotButton local3_4_m115792f7a2c2cd32 : this.slotButtonList) {
                  local3_4_m115792f7a2c2cd32.setServerData(local4_2_m66f49e32f6dc3b15);
               }
            });
         } catch (RealmsServiceException local4_5_m66f49e32f6dc3b15) {
            LOGGER.error("Couldn't get own world", local4_5_m66f49e32f6dc3b15);
            this.minecraft.execute(() -> this.minecraft.setScreen(new RealmsGenericErrorScreen(local4_5_m66f49e32f6dc3b15, this.lastScreen)));
         }
      }).start();
   }

   private void hideMinigameButtons() {
      this.hide(this.switchMinigameButton);
   }

   private void show(Button arg0_m028ef0b60779b35e) {
      arg0_m028ef0b60779b35e.visible = true;
   }

   private boolean isMinigame() {
      return this.serverData != null && this.serverData.isMinigameActive();
   }

   private void switchToFullSlot(int arg0_m0c5f4f52621842e1, RealmsServer arg1_m0c5f4f52621842e1) {
      this.minecraft
         .setScreen(
            RealmsPopups.infoPopupScreen(
               this,
               Component.translatable("mco.configure.world.slot.switch.question.line1"),
               arg2_m7d37c0c9188d084c -> {
                  this.stateChanged();
                  this.minecraft
                     .setScreen(
                        new RealmsLongRunningMcoTaskScreen(
                           this.lastScreen,
                           new SwitchSlotTask(
                              arg1_m0c5f4f52621842e1.id,
                              arg0_m0c5f4f52621842e1,
                              () -> this.minecraft.execute(() -> this.minecraft.setScreen(this.getNewScreen()))
                           )
                        )
                     );
               }
            )
         );
   }

   public RealmsConfigureWorldScreen getNewScreen() {
      RealmsConfigureWorldScreen local1_1_mf871ea687f9407f2 = new RealmsConfigureWorldScreen(this.lastScreen, this.serverId);
      local1_1_mf871ea687f9407f2.stateChanged = this.stateChanged;
      return local1_1_mf871ea687f9407f2;
   }

   private void templateSelectionCallback(@Nullable WorldTemplate arg0_m23b1c9064c72734b) {
      if (arg0_m23b1c9064c72734b != null && WorldTemplate.WorldTemplateType.MINIGAME == arg0_m23b1c9064c72734b.type) {
         this.stateChanged();
         this.minecraft
            .setScreen(
               new RealmsLongRunningMcoTaskScreen(this.lastScreen, new SwitchMinigameTask(this.serverData.id, arg0_m23b1c9064c72734b, this.getNewScreen()))
            );
      } else {
         this.minecraft.setScreen(this);
      }
   }

   private void drawServerStatus(
      GuiGraphics arg0_m97376d5761f1b3f6, int arg1_m97376d5761f1b3f6, int arg2_m97376d5761f1b3f6, int arg3_m97376d5761f1b3f6, int arg4_m97376d5761f1b3f6
   ) {
      if (this.serverData.expired) {
         this.drawRealmStatus(
            arg0_m97376d5761f1b3f6,
            arg1_m97376d5761f1b3f6,
            arg2_m97376d5761f1b3f6,
            arg3_m97376d5761f1b3f6,
            arg4_m97376d5761f1b3f6,
            EXPIRED_SPRITE,
            () -> SERVER_EXPIRED_TOOLTIP
         );
      } else if (this.serverData.state == RealmsServer.State.CLOSED) {
         this.drawRealmStatus(
            arg0_m97376d5761f1b3f6,
            arg1_m97376d5761f1b3f6,
            arg2_m97376d5761f1b3f6,
            arg3_m97376d5761f1b3f6,
            arg4_m97376d5761f1b3f6,
            CLOSED_SPRITE,
            () -> SERVER_CLOSED_TOOLTIP
         );
      } else if (this.serverData.state == RealmsServer.State.OPEN) {
         if (this.serverData.daysLeft < 7) {
            this.drawRealmStatus(
               arg0_m97376d5761f1b3f6,
               arg1_m97376d5761f1b3f6,
               arg2_m97376d5761f1b3f6,
               arg3_m97376d5761f1b3f6,
               arg4_m97376d5761f1b3f6,
               EXPIRES_SOON_SPRITE,
               () -> {
                  if (this.serverData.daysLeft <= 0) {
                     return SERVER_EXPIRING_SOON_TOOLTIP;
                  } else {
                     return this.serverData.daysLeft == 1
                        ? SERVER_EXPIRING_IN_DAY_TOOLTIP
                        : Component.translatable("mco.selectServer.expires.days", this.serverData.daysLeft);
                  }
               }
            );
         } else {
            this.drawRealmStatus(
               arg0_m97376d5761f1b3f6,
               arg1_m97376d5761f1b3f6,
               arg2_m97376d5761f1b3f6,
               arg3_m97376d5761f1b3f6,
               arg4_m97376d5761f1b3f6,
               OPEN_SPRITE,
               () -> SERVER_OPEN_TOOLTIP
            );
         }
      }
   }

   private RealmsWorldSlotButton addSlotButton(int arg0_mcbe0532ceae2f249) {
      int local2_1_mcbe0532ceae2f249 = this.frame(arg0_mcbe0532ceae2f249);
      int local3_2_mcbe0532ceae2f249 = row(5) + 5;
      RealmsWorldSlotButton local4_3_mcbe0532ceae2f249 = new RealmsWorldSlotButton(
         local2_1_mcbe0532ceae2f249, local3_2_mcbe0532ceae2f249, 80, 80, arg0_mcbe0532ceae2f249, arg1_m4fc4abe02f6e97b6 -> {
            RealmsWorldSlotButton.State local3_1_m4fc4abe02f6e97b6 = ((RealmsWorldSlotButton)arg1_m4fc4abe02f6e97b6).getState();
            if (local3_1_m4fc4abe02f6e97b6 != null) {
               switch (local3_1_m4fc4abe02f6e97b6.action) {
                  case NOTHING:
                     break;
                  case JOIN:
                     this.joinRealm(this.serverData);
                     break;
                  case SWITCH_SLOT:
                     if (local3_1_m4fc4abe02f6e97b6.minigame) {
                        this.switchToMinigame();
                     } else if (local3_1_m4fc4abe02f6e97b6.empty) {
                        this.switchToEmptySlot(arg0_mcbe0532ceae2f249, this.serverData);
                     } else {
                        this.switchToFullSlot(arg0_mcbe0532ceae2f249, this.serverData);
                     }
                     break;
                  default:
                     throw new IllegalStateException("Unknown action " + local3_1_m4fc4abe02f6e97b6.action);
               }
            }
         }
      );
      if (this.serverData != null) {
         local4_3_mcbe0532ceae2f249.setServerData(this.serverData);
      }

      return this.addRenderableWidget(local4_3_mcbe0532ceae2f249);
   }

   public void stateChanged() {
      this.stateChanged = true;
   }

   private void joinRealm(RealmsServer arg0_mde54f03c65de7976) {
      if (this.serverData.state == RealmsServer.State.OPEN) {
         RealmsMainScreen.play(arg0_mde54f03c65de7976, this);
      } else {
         this.openTheWorld(true);
      }
   }

   private void disableButtons() {
      this.playersButton.active = !this.serverData.expired;
      this.button.active = !this.serverData.expired;
      this.subscriptionButton.active = true;
      this.switchMinigameButton.active = !this.serverData.expired;
      this.optionsButton.active = !this.serverData.expired;
      this.resetWorldButton.active = !this.serverData.expired;
   }

   public RealmsConfigureWorldScreen(RealmsMainScreen arg0_mfb02146ba7f67e42, long arg1_mfb02146ba7f67e42) {
      super(TITLE);
      this.lastScreen = arg0_mfb02146ba7f67e42;
      this.serverId = arg1_mfb02146ba7f67e42;
   }

   public void openTheWorld(boolean arg0_m88cb097167cedd56) {
      RealmsConfigureWorldScreen local2_1_m88cb097167cedd56 = this.getNewScreen();
      this.minecraft
         .setScreen(
            new RealmsLongRunningMcoTaskScreen(
               local2_1_m88cb097167cedd56, new OpenServerTask(this.serverData, local2_1_m88cb097167cedd56, arg0_m88cb097167cedd56, this.minecraft)
            )
         );
   }

   private void switchToMinigame() {
      RealmsSelectWorldTemplateScreen local1_1_me71cb8c9fdc50433 = new RealmsSelectWorldTemplateScreen(
         Component.translatable("mco.template.title.minigame"), this::templateSelectionCallback, RealmsServer.WorldType.MINIGAME
      );
      local1_1_me71cb8c9fdc50433.setWarning(Component.translatable("mco.minigame.world.info.line1"), Component.translatable("mco.minigame.world.info.line2"));
      this.minecraft.setScreen(local1_1_me71cb8c9fdc50433);
   }

   private void drawRealmStatus(
      GuiGraphics arg0_m51cc4917e8bbcb31,
      int arg1_m51cc4917e8bbcb31,
      int arg2_m51cc4917e8bbcb31,
      int arg3_m51cc4917e8bbcb31,
      int arg4_m51cc4917e8bbcb31,
      ResourceLocation arg5_m51cc4917e8bbcb31,
      Supplier<Component> arg6_m51cc4917e8bbcb31
   ) {
      arg0_m51cc4917e8bbcb31.blitSprite(RenderType::guiTextured, arg5_m51cc4917e8bbcb31, arg1_m51cc4917e8bbcb31, arg2_m51cc4917e8bbcb31, 10, 28);
      if (arg3_m51cc4917e8bbcb31 >= arg1_m51cc4917e8bbcb31
         && arg3_m51cc4917e8bbcb31 <= arg1_m51cc4917e8bbcb31 + 9
         && arg4_m51cc4917e8bbcb31 >= arg2_m51cc4917e8bbcb31
         && arg4_m51cc4917e8bbcb31 <= arg2_m51cc4917e8bbcb31 + 27) {
         this.setTooltipForNextRenderPass(arg6_m51cc4917e8bbcb31.get());
      }
   }

   public void closeTheWorld() {
      RealmsConfigureWorldScreen local1_1_madde92602bc390e6 = this.getNewScreen();
      this.minecraft
         .setScreen(new RealmsLongRunningMcoTaskScreen(local1_1_madde92602bc390e6, new CloseServerTask(this.serverData, local1_1_madde92602bc390e6)));
   }

   private void switchToEmptySlot(int arg0_me9431ea54d188951, RealmsServer arg1_me9431ea54d188951) {
      this.minecraft
         .setScreen(
            RealmsPopups.infoPopupScreen(
               this,
               Component.translatable("mco.configure.world.slot.switch.question.line1"),
               arg2_mf498468e6dfb713f -> {
                  this.stateChanged();
                  RealmsResetWorldScreen local4_1_mf498468e6dfb713f = RealmsResetWorldScreen.forEmptySlot(
                     this, arg0_me9431ea54d188951, arg1_me9431ea54d188951, () -> this.minecraft.execute(() -> this.minecraft.setScreen(this.getNewScreen()))
                  );
                  this.minecraft.setScreen(local4_1_mf498468e6dfb713f);
               }
            )
         );
   }

   @Override
   public void init() {
      if (this.serverData == null) {
         this.fetchServerData(this.serverId);
      }

      this.leftX = this.width / 2 - 187;
      this.rightX = this.width / 2 + 190;
      this.playersButton = this.addRenderableWidget(
         Button.builder(
               Component.translatable("mco.configure.world.buttons.players"),
               arg0_m05de6c207cd4fed7 -> this.minecraft.setScreen(new RealmsPlayerScreen(this, this.serverData))
            )
            .bounds(this.centerButton(0, 3), row(0), 100, 20)
            .build()
      );
      this.button = this.addRenderableWidget(
         Button.builder(
               Component.translatable("mco.configure.world.buttons.settings"),
               arg0_mb671d7145d889049 -> this.minecraft.setScreen(new RealmsSettingsScreen(this, this.serverData.clone()))
            )
            .bounds(this.centerButton(1, 3), row(0), 100, 20)
            .build()
      );
      this.subscriptionButton = this.addRenderableWidget(
         Button.builder(
               Component.translatable("mco.configure.world.buttons.subscription"),
               arg0_md7eb2fc2907972c4 -> this.minecraft.setScreen(new RealmsSubscriptionInfoScreen(this, this.serverData.clone(), this.lastScreen))
            )
            .bounds(this.centerButton(2, 3), row(0), 100, 20)
            .build()
      );
      this.slotButtonList.clear();

      for (int local1_2_mcb6501271475a750 = 1; local1_2_mcb6501271475a750 < 5; local1_2_mcb6501271475a750++) {
         this.slotButtonList.add(this.addSlotButton(local1_2_mcb6501271475a750));
      }

      this.switchMinigameButton = this.addRenderableWidget(
         Button.builder(
               Component.translatable("mco.configure.world.buttons.switchminigame"),
               arg0_m48d4544c0d368306 -> this.minecraft
                  .setScreen(
                     new RealmsSelectWorldTemplateScreen(
                        Component.translatable("mco.template.title.minigame"), this::templateSelectionCallback, RealmsServer.WorldType.MINIGAME
                     )
                  )
            )
            .bounds(this.leftButton(0), row(13) - 5, 100, 20)
            .build()
      );
      this.optionsButton = this.addRenderableWidget(
         Button.builder(
               Component.translatable("mco.configure.world.buttons.options"),
               arg0_m229c42019db6360c -> this.minecraft
                  .setScreen(
                     new RealmsSlotOptionsScreen(
                        this, this.serverData.slots.get(this.serverData.activeSlot).clone(), this.serverData.worldType, this.serverData.activeSlot
                     )
                  )
            )
            .bounds(this.leftButton(0), row(13) - 5, 90, 20)
            .build()
      );
      this.backupButton = this.addRenderableWidget(
         Button.builder(
               Component.translatable("mco.configure.world.backup"),
               arg0_m87f26fd3d7b37118 -> this.minecraft.setScreen(new RealmsBackupScreen(this, this.serverData.clone(), this.serverData.activeSlot))
            )
            .bounds(this.leftButton(1), row(13) - 5, 90, 20)
            .build()
      );
      this.resetWorldButton = this.addRenderableWidget(
         Button.builder(
               Component.translatable("mco.configure.world.buttons.resetworld"),
               arg0_mbfdf542823695686 -> this.minecraft
                  .setScreen(
                     RealmsResetWorldScreen.forResetSlot(
                        this, this.serverData.clone(), () -> this.minecraft.execute(() -> this.minecraft.setScreen(this.getNewScreen()))
                     )
                  )
            )
            .bounds(this.leftButton(2), row(13) - 5, 90, 20)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_BACK, arg0_m182ed777f19adccb -> this.onClose()).bounds(this.rightX - 80 + 8, row(13) - 5, 70, 20).build()
      );
      this.backupButton.active = true;
      if (this.serverData == null) {
         this.hideMinigameButtons();
         this.hideRegularButtons();
         this.playersButton.active = false;
         this.button.active = false;
         this.subscriptionButton.active = false;
      } else {
         this.disableButtons();
         if (this.isMinigame()) {
            this.hideRegularButtons();
         } else {
            this.hideMinigameButtons();
         }
      }
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
      if (this.stateChanged) {
         this.lastScreen.resetScreen();
      }
   }

   private void hide(Button arg0_m2e37d9f9784a520f) {
      arg0_m2e37d9f9784a520f.visible = false;
   }

   @Override
   public void render(GuiGraphics arg0_mf3aaaa22e4c54994, int arg1_mf3aaaa22e4c54994, int arg2_mf3aaaa22e4c54994, float arg3_mf3aaaa22e4c54994) {
      super.render(arg0_mf3aaaa22e4c54994, arg1_mf3aaaa22e4c54994, arg2_mf3aaaa22e4c54994, arg3_mf3aaaa22e4c54994);
      this.toolTip = null;
      arg0_mf3aaaa22e4c54994.drawCenteredString(this.font, WORLD_LIST_TITLE, this.width / 2, row(4), -1);
      if (this.serverData == null) {
         arg0_mf3aaaa22e4c54994.drawCenteredString(this.font, this.title, this.width / 2, 17, -1);
      } else {
         String local5_2_mf3aaaa22e4c54994 = Objects.requireNonNullElse(this.serverData.getName(), "");
         int local6_3_mf3aaaa22e4c54994 = this.font.width(local5_2_mf3aaaa22e4c54994);
         int local7_6_mf3aaaa22e4c54994 = this.serverData.state == RealmsServer.State.CLOSED ? -6250336 : 8388479;
         int local8_7_mf3aaaa22e4c54994 = this.font.width(this.title);
         arg0_mf3aaaa22e4c54994.drawCenteredString(this.font, this.title, this.width / 2, 12, -1);
         arg0_mf3aaaa22e4c54994.drawCenteredString(this.font, local5_2_mf3aaaa22e4c54994, this.width / 2, 24, local7_6_mf3aaaa22e4c54994);
         int local9_8_mf3aaaa22e4c54994 = Math.min(
            this.centerButton(2, 3) + 80 - 11, this.width / 2 + local6_3_mf3aaaa22e4c54994 / 2 + local8_7_mf3aaaa22e4c54994 / 2 + 10
         );
         this.drawServerStatus(arg0_mf3aaaa22e4c54994, local9_8_mf3aaaa22e4c54994, 7, arg1_mf3aaaa22e4c54994, arg2_mf3aaaa22e4c54994);
         if (this.isMinigame()) {
            String local10_9_mf3aaaa22e4c54994 = this.serverData.getMinigameName();
            if (local10_9_mf3aaaa22e4c54994 != null) {
               arg0_mf3aaaa22e4c54994.drawString(
                  this.font, Component.translatable("mco.configure.world.minigame", local10_9_mf3aaaa22e4c54994), this.leftX + 80 + 20 + 10, row(13), -1
               );
            }
         }
      }
   }

   private int leftButton(int arg0_m06dfa55d310bdf2f) {
      return this.leftX + arg0_m06dfa55d310bdf2f * 95;
   }

   private void hideRegularButtons() {
      this.hide(this.optionsButton);
      this.hide(this.backupButton);
      this.hide(this.resetWorldButton);
   }

   public void saveSettings(String arg0_mf36e53d3ef1aa4a7, String arg1_mf36e53d3ef1aa4a7) {
      String local3_3_mf36e53d3ef1aa4a7 = StringUtil.isBlank(arg1_mf36e53d3ef1aa4a7) ? "" : arg1_mf36e53d3ef1aa4a7;
      RealmsClient local4_4_mf36e53d3ef1aa4a7 = RealmsClient.create();

      try {
         local4_4_mf36e53d3ef1aa4a7.update(this.serverData.id, arg0_mf36e53d3ef1aa4a7, local3_3_mf36e53d3ef1aa4a7);
         this.serverData.setName(arg0_mf36e53d3ef1aa4a7);
         this.serverData.setDescription(local3_3_mf36e53d3ef1aa4a7);
         this.stateChanged();
      } catch (RealmsServiceException local5_7_mf36e53d3ef1aa4a7) {
         LOGGER.error("Couldn't save settings", local5_7_mf36e53d3ef1aa4a7);
         this.minecraft.setScreen(new RealmsGenericErrorScreen(local5_7_mf36e53d3ef1aa4a7, this));
         return;
      }

      this.minecraft.setScreen(this);
   }

   private int frame(int arg0_m1b80a3a191f27edb) {
      return this.leftX + (arg0_m1b80a3a191f27edb - 1) * 98;
   }
}

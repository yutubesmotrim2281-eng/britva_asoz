package com.mojang.realmsclient.gui.screens;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.dto.WorldDownload;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.RealmsWorldSlotButton;
import com.mojang.realmsclient.util.RealmsTextureManager;
import com.mojang.realmsclient.util.task.OpenServerTask;
import com.mojang.realmsclient.util.task.SwitchSlotTask;
import java.util.List;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsBrokenWorldScreen extends RealmsScreen {
   private static final ResourceLocation SLOT_FRAME_SPRITE = ResourceLocation.withDefaultNamespace("widget/slot_frame");
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int DEFAULT_BUTTON_WIDTH = 80;
   private final Screen lastScreen;
   @Nullable
   private RealmsServer serverData;
   private final long serverId;
   private final Component[] message = new Component[]{
      Component.translatable("mco.brokenworld.message.line1"), Component.translatable("mco.brokenworld.message.line2")
   };
   private int leftX;
   private final List<Integer> slotsThatHasBeenDownloaded = Lists.newArrayList();
   private int animTick;

   private void drawSlotFrame(
      GuiGraphics arg0_me7b1e2dff1cad15a,
      int arg1_me7b1e2dff1cad15a,
      int arg2_me7b1e2dff1cad15a,
      int arg3_me7b1e2dff1cad15a,
      int arg4_me7b1e2dff1cad15a,
      boolean arg5_me7b1e2dff1cad15a,
      String arg6_me7b1e2dff1cad15a,
      int arg7_me7b1e2dff1cad15a,
      long arg8_me7b1e2dff1cad15a,
      @Nullable String arg9_me7b1e2dff1cad15a,
      boolean arg10_me7b1e2dff1cad15a
   ) {
      ResourceLocation local13_1_me7b1e2dff1cad15a;
      if (arg10_me7b1e2dff1cad15a) {
         local13_1_me7b1e2dff1cad15a = RealmsWorldSlotButton.EMPTY_SLOT_LOCATION;
      } else if (arg9_me7b1e2dff1cad15a != null && arg8_me7b1e2dff1cad15a != -1L) {
         local13_1_me7b1e2dff1cad15a = RealmsTextureManager.worldTemplate(String.valueOf(arg8_me7b1e2dff1cad15a), arg9_me7b1e2dff1cad15a);
      } else if (arg7_me7b1e2dff1cad15a == 1) {
         local13_1_me7b1e2dff1cad15a = RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_1;
      } else if (arg7_me7b1e2dff1cad15a == 2) {
         local13_1_me7b1e2dff1cad15a = RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_2;
      } else if (arg7_me7b1e2dff1cad15a == 3) {
         local13_1_me7b1e2dff1cad15a = RealmsWorldSlotButton.DEFAULT_WORLD_SLOT_3;
      } else {
         local13_1_me7b1e2dff1cad15a = RealmsTextureManager.worldTemplate(String.valueOf(this.serverData.minigameId), this.serverData.minigameImage);
      }

      if (arg5_me7b1e2dff1cad15a) {
         float local14_12_me7b1e2dff1cad15a = 0.9F + 0.1F * Mth.cos(this.animTick * 0.2F);
         arg0_me7b1e2dff1cad15a.blit(
            RenderType::guiTextured,
            local13_1_me7b1e2dff1cad15a,
            arg1_me7b1e2dff1cad15a + 3,
            arg2_me7b1e2dff1cad15a + 3,
            0.0F,
            0.0F,
            74,
            74,
            74,
            74,
            74,
            74,
            ARGB.colorFromFloat(1.0F, local14_12_me7b1e2dff1cad15a, local14_12_me7b1e2dff1cad15a, local14_12_me7b1e2dff1cad15a)
         );
         arg0_me7b1e2dff1cad15a.blitSprite(RenderType::guiTextured, SLOT_FRAME_SPRITE, arg1_me7b1e2dff1cad15a, arg2_me7b1e2dff1cad15a, 80, 80);
      } else {
         int local14_15_me7b1e2dff1cad15a = ARGB.colorFromFloat(1.0F, 0.56F, 0.56F, 0.56F);
         arg0_me7b1e2dff1cad15a.blit(
            RenderType::guiTextured,
            local13_1_me7b1e2dff1cad15a,
            arg1_me7b1e2dff1cad15a + 3,
            arg2_me7b1e2dff1cad15a + 3,
            0.0F,
            0.0F,
            74,
            74,
            74,
            74,
            74,
            74,
            local14_15_me7b1e2dff1cad15a
         );
         arg0_me7b1e2dff1cad15a.blitSprite(
            RenderType::guiTextured, SLOT_FRAME_SPRITE, arg1_me7b1e2dff1cad15a, arg2_me7b1e2dff1cad15a, 80, 80, local14_15_me7b1e2dff1cad15a
         );
      }

      arg0_me7b1e2dff1cad15a.drawCenteredString(this.font, arg6_me7b1e2dff1cad15a, arg1_me7b1e2dff1cad15a + 40, arg2_me7b1e2dff1cad15a + 66, -1);
   }

   private boolean isMinigame() {
      return this.serverData != null && this.serverData.isMinigameActive();
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.lastScreen);
   }

   private int getFramePositionX(int arg0_m0a6fd3d75899ae2c) {
      return this.leftX + (arg0_m0a6fd3d75899ae2c - 1) * 110;
   }

   private void downloadWorld(int arg0_md15087a645ddae43) {
      RealmsClient local2_1_md15087a645ddae43 = RealmsClient.create();

      try {
         WorldDownload local3_2_md15087a645ddae43 = local2_1_md15087a645ddae43.requestDownloadInfo(this.serverData.id, arg0_md15087a645ddae43);
         RealmsDownloadLatestWorldScreen local4_3_md15087a645ddae43 = new RealmsDownloadLatestWorldScreen(
            this, local3_2_md15087a645ddae43, this.serverData.getWorldName(arg0_md15087a645ddae43), arg1_meab0416dde713398 -> {
               if (arg1_meab0416dde713398) {
                  this.slotsThatHasBeenDownloaded.add(arg0_md15087a645ddae43);
                  this.clearWidgets();
                  this.addButtons();
               } else {
                  this.minecraft.setScreen(this);
               }
            }
         );
         this.minecraft.setScreen(local4_3_md15087a645ddae43);
      } catch (RealmsServiceException local3_6_md15087a645ddae43) {
         LOGGER.error("Couldn't download world data", local3_6_md15087a645ddae43);
         this.minecraft.setScreen(new RealmsGenericErrorScreen(local3_6_md15087a645ddae43, this));
      }
   }

   @Override
   public void render(GuiGraphics arg0_m440fe9d5e66ffade, int arg1_m440fe9d5e66ffade, int arg2_m440fe9d5e66ffade, float arg3_m440fe9d5e66ffade) {
      super.render(arg0_m440fe9d5e66ffade, arg1_m440fe9d5e66ffade, arg2_m440fe9d5e66ffade, arg3_m440fe9d5e66ffade);
      arg0_m440fe9d5e66ffade.drawCenteredString(this.font, this.title, this.width / 2, 17, -1);

      for (int local5_1_m440fe9d5e66ffade = 0; local5_1_m440fe9d5e66ffade < this.message.length; local5_1_m440fe9d5e66ffade++) {
         arg0_m440fe9d5e66ffade.drawCenteredString(
            this.font, this.message[local5_1_m440fe9d5e66ffade], this.width / 2, row(-1) + 3 + local5_1_m440fe9d5e66ffade * 12, -6250336
         );
      }

      if (this.serverData != null) {
         for (Entry<Integer, RealmsWorldOptions> local6_4_m440fe9d5e66ffade : this.serverData.slots.entrySet()) {
            if (local6_4_m440fe9d5e66ffade.getValue().templateImage != null && local6_4_m440fe9d5e66ffade.getValue().templateId != -1L) {
               this.drawSlotFrame(
                  arg0_m440fe9d5e66ffade,
                  this.getFramePositionX(local6_4_m440fe9d5e66ffade.getKey()),
                  row(1) + 5,
                  arg1_m440fe9d5e66ffade,
                  arg2_m440fe9d5e66ffade,
                  this.serverData.activeSlot == local6_4_m440fe9d5e66ffade.getKey() && !this.isMinigame(),
                  local6_4_m440fe9d5e66ffade.getValue().getSlotName(local6_4_m440fe9d5e66ffade.getKey()),
                  local6_4_m440fe9d5e66ffade.getKey(),
                  local6_4_m440fe9d5e66ffade.getValue().templateId,
                  local6_4_m440fe9d5e66ffade.getValue().templateImage,
                  local6_4_m440fe9d5e66ffade.getValue().empty
               );
            } else {
               this.drawSlotFrame(
                  arg0_m440fe9d5e66ffade,
                  this.getFramePositionX(local6_4_m440fe9d5e66ffade.getKey()),
                  row(1) + 5,
                  arg1_m440fe9d5e66ffade,
                  arg2_m440fe9d5e66ffade,
                  this.serverData.activeSlot == local6_4_m440fe9d5e66ffade.getKey() && !this.isMinigame(),
                  local6_4_m440fe9d5e66ffade.getValue().getSlotName(local6_4_m440fe9d5e66ffade.getKey()),
                  local6_4_m440fe9d5e66ffade.getKey(),
                  -1L,
                  null,
                  local6_4_m440fe9d5e66ffade.getValue().empty
               );
            }
         }
      }
   }

   public void doSwitchOrReset() {
      new Thread(
            () -> {
               RealmsClient local1_1_m0926f043d283f3bb = RealmsClient.create();
               if (this.serverData.state == RealmsServer.State.CLOSED) {
                  this.minecraft
                     .execute(
                        () -> this.minecraft
                           .setScreen(new RealmsLongRunningMcoTaskScreen(this, new OpenServerTask(this.serverData, this, true, this.minecraft)))
                     );
               } else {
                  try {
                     RealmsServer local2_3_m0926f043d283f3bb = local1_1_m0926f043d283f3bb.getOwnRealm(this.serverId);
                     this.minecraft.execute(() -> RealmsMainScreen.play(local2_3_m0926f043d283f3bb, this));
                  } catch (RealmsServiceException local2_6_m0926f043d283f3bb) {
                     LOGGER.error("Couldn't get own world", local2_6_m0926f043d283f3bb);
                     this.minecraft.execute(() -> this.minecraft.setScreen(this.lastScreen));
                  }
               }
            }
         )
         .start();
   }

   @Override
   public Component getNarrationMessage() {
      return ComponentUtils.formatList(Stream.concat(Stream.of(this.title), Stream.of(this.message)).collect(Collectors.toList()), CommonComponents.SPACE);
   }

   @Override
   public void tick() {
      this.animTick++;
   }

   private void fetchServerData(long arg0_m10fcc675462006a3) {
      new Thread(() -> {
         RealmsClient local3_1_md64a240ecf5f219a = RealmsClient.create();

         try {
            this.serverData = local3_1_md64a240ecf5f219a.getOwnRealm(arg0_m10fcc675462006a3);
            this.addButtons();
         } catch (RealmsServiceException local4_4_md64a240ecf5f219a) {
            LOGGER.error("Couldn't get own world", local4_4_md64a240ecf5f219a);
            this.minecraft.setScreen(new RealmsGenericErrorScreen(local4_4_md64a240ecf5f219a, this.lastScreen));
         }
      }).start();
   }

   private void addButtons() {
      for (Entry<Integer, RealmsWorldOptions> local2_2_m53a7a626a794cc90 : this.serverData.slots.entrySet()) {
         int local3_3_m53a7a626a794cc90 = local2_2_m53a7a626a794cc90.getKey();
         boolean local4_7_m53a7a626a794cc90 = local3_3_m53a7a626a794cc90 != this.serverData.activeSlot || this.serverData.isMinigameActive();
         Button local5_8_m53a7a626a794cc90;
         if (local4_7_m53a7a626a794cc90) {
            local5_8_m53a7a626a794cc90 = Button.builder(
                  Component.translatable("mco.brokenworld.play"),
                  arg1_m78e752f3760f8d3f -> this.minecraft
                     .setScreen(
                        new RealmsLongRunningMcoTaskScreen(this.lastScreen, new SwitchSlotTask(this.serverData.id, local3_3_m53a7a626a794cc90, this::doSwitchOrReset))
                     )
               )
               .bounds(this.getFramePositionX(local3_3_m53a7a626a794cc90), row(8), 80, 20)
               .build();
            local5_8_m53a7a626a794cc90.active = !this.serverData.slots.get(local3_3_m53a7a626a794cc90).empty;
         } else {
            local5_8_m53a7a626a794cc90 = Button.builder(
                  Component.translatable("mco.brokenworld.download"),
                  arg1_m8397e58faa5f8dfa -> this.minecraft
                     .setScreen(
                        RealmsPopups.infoPopupScreen(
                           this,
                           Component.translatable("mco.configure.world.restore.download.question.line1"),
                           arg1_mfe855d4a902f5851 -> this.downloadWorld(local3_3_m53a7a626a794cc90)
                        )
                     )
               )
               .bounds(this.getFramePositionX(local3_3_m53a7a626a794cc90), row(8), 80, 20)
               .build();
         }

         if (this.slotsThatHasBeenDownloaded.contains(local3_3_m53a7a626a794cc90)) {
            local5_8_m53a7a626a794cc90.active = false;
            local5_8_m53a7a626a794cc90.setMessage(Component.translatable("mco.brokenworld.downloaded"));
         }

         this.addRenderableWidget(local5_8_m53a7a626a794cc90);
      }
   }

   @Override
   public void init() {
      this.leftX = this.width / 2 - 150;
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_BACK, arg0_m2b8932aeec7b943b -> this.onClose()).bounds((this.width - 150) / 2, row(13) - 5, 150, 20).build()
      );
      if (this.serverData == null) {
         this.fetchServerData(this.serverId);
      } else {
         this.addButtons();
      }
   }

   public RealmsBrokenWorldScreen(Screen arg0_me9d885a35c82c6a7, long arg1_me9d885a35c82c6a7, boolean arg2_me9d885a35c82c6a7) {
      super(arg2_me9d885a35c82c6a7 ? Component.translatable("mco.brokenworld.minigame.title") : Component.translatable("mco.brokenworld.title"));
      this.lastScreen = arg0_me9d885a35c82c6a7;
      this.serverId = arg1_me9d885a35c82c6a7;
   }
}

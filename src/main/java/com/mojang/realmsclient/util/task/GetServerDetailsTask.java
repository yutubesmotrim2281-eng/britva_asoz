package com.mojang.realmsclient.util.task;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerAddress;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.RealmsBrokenWorldScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTickTaskScreen;
import com.mojang.realmsclient.gui.screens.RealmsPopups;
import com.mojang.realmsclient.gui.screens.RealmsTermsScreen;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.PopupScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.server.DownloadedPackSource;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import com.mojang.realmsclient.exception.RetryCallException;

@OnlyIn(Dist.CLIENT)
public class GetServerDetailsTask extends LongRunningTask {
   private static final Component APPLYING_PACK_TEXT = Component.translatable("multiplayer.applyingPack");
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable("mco.connect.connecting");
   private final RealmsServer server;
   private final Screen lastScreen;

   @Override
   public void run() {
      RealmsServerAddress local1_1_m4ab18d1706748fd5;
      try {
         local1_1_m4ab18d1706748fd5 = this.fetchServerAddress();
      } catch (CancellationException local2_3_m4ab18d1706748fd5) {
         LOGGER.info("User aborted connecting to realms");
         return;
      } catch (RealmsServiceException local2_5_m4ab18d1706748fd5) {
         switch (local2_5_m4ab18d1706748fd5.realmsError.errorCode()) {
            case 6002:
               setScreen(new RealmsTermsScreen(this.lastScreen, this.server));
               return;
            case 6006:
               boolean local3_8_m4ab18d1706748fd5 = Minecraft.getInstance().isLocalPlayer(this.server.ownerUUID);
               setScreen(
                  local3_8_m4ab18d1706748fd5
                     ? new RealmsBrokenWorldScreen(this.lastScreen, this.server.id, this.server.isMinigameActive())
                     : new RealmsGenericErrorScreen(
                        Component.translatable("mco.brokenworld.nonowner.title"), Component.translatable("mco.brokenworld.nonowner.error"), this.lastScreen
                     )
               );
               return;
            default:
               this.error(local2_5_m4ab18d1706748fd5);
               LOGGER.error("Couldn't connect to world", local2_5_m4ab18d1706748fd5);
               return;
         }
      } catch (TimeoutException local2_13_m4ab18d1706748fd5) {
         this.error(Component.translatable("mco.errorMessage.connectionFailure"));
         return;
      } catch (Exception local2_15_m4ab18d1706748fd5) {
         LOGGER.error("Couldn't connect to world", local2_15_m4ab18d1706748fd5);
         this.error(local2_15_m4ab18d1706748fd5);
         return;
      }

      if (local1_1_m4ab18d1706748fd5.address == null) {
         this.error(Component.translatable("mco.errorMessage.connectionFailure"));
      } else {
         boolean local2_20_m4ab18d1706748fd5 = local1_1_m4ab18d1706748fd5.resourcePackUrl != null && local1_1_m4ab18d1706748fd5.resourcePackHash != null;
         Screen local3_23_m4ab18d1706748fd5 = local2_20_m4ab18d1706748fd5
            ? this.resourcePackDownloadConfirmationScreen(local1_1_m4ab18d1706748fd5, generatePackId(this.server), this::connectScreen)
            : this.connectScreen(local1_1_m4ab18d1706748fd5);
         setScreen(local3_23_m4ab18d1706748fd5);
      }
   }

   private CompletableFuture<?> scheduleResourcePackDownload(RealmsServerAddress arg0_m04c53767fd91a667, UUID arg1_m04c53767fd91a667) {
      try {
         if (arg0_m04c53767fd91a667.resourcePackUrl == null) {
            return CompletableFuture.failedFuture(new IllegalStateException("resourcePackUrl was null"));
         }

         if (arg0_m04c53767fd91a667.resourcePackHash == null) {
            return CompletableFuture.failedFuture(new IllegalStateException("resourcePackHash was null"));
         }

         DownloadedPackSource local3_5_m04c53767fd91a667 = Minecraft.getInstance().getDownloadedPackSource();
         CompletableFuture<Void> local4_6_m04c53767fd91a667 = local3_5_m04c53767fd91a667.waitForPackFeedback(arg1_m04c53767fd91a667);
         local3_5_m04c53767fd91a667.allowServerPacks();
         local3_5_m04c53767fd91a667.pushPack(arg1_m04c53767fd91a667, new URL(arg0_m04c53767fd91a667.resourcePackUrl), arg0_m04c53767fd91a667.resourcePackHash);
         return local4_6_m04c53767fd91a667;
      } catch (Exception local3_9_m04c53767fd91a667) {
         return CompletableFuture.failedFuture(local3_9_m04c53767fd91a667);
      }
   }

   private static UUID generatePackId(RealmsServer arg0_m6c9b2fabf02908b9) {
      return arg0_m6c9b2fabf02908b9.minigameName != null
         ? UUID.nameUUIDFromBytes(("minigame:" + arg0_m6c9b2fabf02908b9.minigameName).getBytes(StandardCharsets.UTF_8))
         : UUID.nameUUIDFromBytes(
            ("realms:" + Objects.requireNonNullElse(arg0_m6c9b2fabf02908b9.name, "") + ":" + arg0_m6c9b2fabf02908b9.activeSlot)
               .getBytes(StandardCharsets.UTF_8)
         );
   }

   private RealmsServerAddress fetchServerAddress() throws RealmsServiceException, TimeoutException, CancellationException {
      RealmsClient local1_1_m27cf6ed70fffc54f = RealmsClient.create();

      for (int local2_2_m27cf6ed70fffc54f = 0; local2_2_m27cf6ed70fffc54f < 40; local2_2_m27cf6ed70fffc54f++) {
         if (this.aborted()) {
            throw new CancellationException();
         }

         try {
            return local1_1_m27cf6ed70fffc54f.join(this.server.id);
         } catch (com.mojang.realmsclient.exception.RetryCallException local3_6_m27cf6ed70fffc54f) {
            pause(local3_6_m27cf6ed70fffc54f.delaySeconds);
         }
      }

      throw new TimeoutException();
   }

   private PopupScreen resourcePackDownloadConfirmationScreen(
      RealmsServerAddress arg0_m3636da5234661621, UUID arg1_m3636da5234661621, Function<RealmsServerAddress, Screen> arg2_m3636da5234661621
   ) {
      Component local4_1_m3636da5234661621 = Component.translatable("mco.configure.world.resourcepack.question");
      return RealmsPopups.infoPopupScreen(
         this.lastScreen,
         local4_1_m3636da5234661621,
         arg3_mb7d09163109d7f63 -> {
            setScreen(new net.minecraft.client.gui.screens.GenericMessageScreen(APPLYING_PACK_TEXT));
            this.scheduleResourcePackDownload(arg0_m3636da5234661621, arg1_m3636da5234661621)
               .thenRun(() -> setScreen(arg2_m3636da5234661621.apply(arg0_m3636da5234661621)))
               .exceptionally(arg1_m631e960ea4befa89 -> {
                  Minecraft.getInstance().getDownloadedPackSource().cleanupAfterDisconnect();
                  LOGGER.error("Failed to download resource pack from {}", arg0_m3636da5234661621, arg1_m631e960ea4befa89);
                  setScreen(new RealmsGenericErrorScreen(Component.translatable("mco.download.resourcePack.fail"), this.lastScreen));
                  return null;
               });
         }
      );
   }

   @Override
   public Component getTitle() {
      return TITLE;
   }

   public RealmsLongRunningMcoTaskScreen connectScreen(RealmsServerAddress arg0_m80c01bdee3fb7d67) {
      return new RealmsLongRunningMcoTickTaskScreen(this.lastScreen, new ConnectTask(this.lastScreen, this.server, arg0_m80c01bdee3fb7d67));
   }

   public GetServerDetailsTask(Screen arg0_m54aacaf6fe160cbf, RealmsServer arg1_m54aacaf6fe160cbf) {
      this.lastScreen = arg0_m54aacaf6fe160cbf;
      this.server = arg1_m54aacaf6fe160cbf;
   }
}

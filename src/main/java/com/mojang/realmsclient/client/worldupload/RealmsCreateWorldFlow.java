package com.mojang.realmsclient.client.worldupload;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.gui.screens.RealmsConfigureWorldScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.util.task.RealmCreationTask;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletionException;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.RegistryLayer;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import com.mojang.realmsclient.client.worldupload.RealmsWorldUploadStatusTracker;
import com.mojang.realmsclient.client.worldupload.RealmsUploadCanceledException;
import com.mojang.realmsclient.client.worldupload.RealmsWorldUpload;
import com.mojang.realmsclient.client.worldupload.RealmsUploadFailedException;

@OnlyIn(Dist.CLIENT)
public class RealmsCreateWorldFlow {
   private static final Logger LOGGER = LogUtils.getLogger();

   private static Path createTemporaryWorldFolder(
      LayeredRegistryAccess<RegistryLayer> arg0_ma1cdddf8e51e6a6f, PrimaryLevelData arg1_ma1cdddf8e51e6a6f, @Nullable Path arg2_ma1cdddf8e51e6a6f
   ) throws IOException {
      Path local3_1_ma1cdddf8e51e6a6f = Files.createTempDirectory("minecraft_realms_world_upload");
      if (arg2_ma1cdddf8e51e6a6f != null) {
         Files.move(arg2_ma1cdddf8e51e6a6f, local3_1_ma1cdddf8e51e6a6f.resolve("datapacks"));
      }

      CompoundTag local4_3_ma1cdddf8e51e6a6f = arg1_ma1cdddf8e51e6a6f.createTag(arg0_ma1cdddf8e51e6a6f.compositeAccess(), null);
      CompoundTag local5_4_ma1cdddf8e51e6a6f = new CompoundTag();
      local5_4_ma1cdddf8e51e6a6f.put("Data", local4_3_ma1cdddf8e51e6a6f);
      Path local6_5_ma1cdddf8e51e6a6f = Files.createFile(local3_1_ma1cdddf8e51e6a6f.resolve("level.dat"));
      NbtIo.writeCompressed(local5_4_ma1cdddf8e51e6a6f, local6_5_ma1cdddf8e51e6a6f);
      return local3_1_ma1cdddf8e51e6a6f;
   }

   public static void createWorld(
      Minecraft arg0_m90d5d0e01c875090,
      Screen arg1_m90d5d0e01c875090,
      Screen arg2_m90d5d0e01c875090,
      int arg3_m90d5d0e01c875090,
      RealmsServer arg4_m90d5d0e01c875090,
      @Nullable RealmCreationTask arg5_m90d5d0e01c875090
   ) {
      CreateWorldScreen.openFresh(
         arg0_m90d5d0e01c875090,
         arg1_m90d5d0e01c875090,
         (arg6_mc039904afc2670cf, arg7_mc039904afc2670cf, arg8_mc039904afc2670cf, arg9_mc039904afc2670cf) -> {
            Path local10_1_mc039904afc2670cf;
            try {
               local10_1_mc039904afc2670cf = createTemporaryWorldFolder(arg7_mc039904afc2670cf, arg8_mc039904afc2670cf, arg9_mc039904afc2670cf);
            } catch (IOException local11_3_mc039904afc2670cf) {
               LOGGER.warn("Failed to create temporary world folder.");
               arg0_m90d5d0e01c875090.setScreen(new RealmsGenericErrorScreen(Component.translatable("mco.create.world.failed"), arg2_m90d5d0e01c875090));
               return true;
            }

            RealmsWorldOptions local11_5_mc039904afc2670cf = RealmsWorldOptions.createFromSettings(
               arg8_mc039904afc2670cf.getLevelSettings(), SharedConstants.getCurrentVersion().getName()
            );
            com.mojang.realmsclient.client.worldupload.RealmsWorldUpload local12_6_mc039904afc2670cf = new com.mojang.realmsclient.client.worldupload.RealmsWorldUpload(
               local10_1_mc039904afc2670cf,
               local11_5_mc039904afc2670cf,
               arg0_m90d5d0e01c875090.getUser(),
               arg4_m90d5d0e01c875090.id,
               arg3_m90d5d0e01c875090,
               com.mojang.realmsclient.client.worldupload.RealmsWorldUploadStatusTracker.noOp()
            );
            arg0_m90d5d0e01c875090.forceSetScreen(
               new AlertScreen(
                  local12_6_mc039904afc2670cf::cancel,
                  Component.translatable("mco.create.world.reset.title"),
                  Component.empty(),
                  CommonComponents.GUI_CANCEL,
                  false
               )
            );
            if (arg5_m90d5d0e01c875090 != null) {
               arg5_m90d5d0e01c875090.run();
            }

            local12_6_mc039904afc2670cf.packAndUpload()
               .handleAsync(
                  (arg5_m7ad3ae7ecce77dea, arg6_m7ad3ae7ecce77dea) -> {
                     if (arg6_m7ad3ae7ecce77dea != null) {
                        if (arg6_m7ad3ae7ecce77dea instanceof CompletionException local7_1_m7ad3ae7ecce77dea) {
                           arg6_m7ad3ae7ecce77dea = local7_1_m7ad3ae7ecce77dea.getCause();
                        }

                        if (arg6_m7ad3ae7ecce77dea instanceof com.mojang.realmsclient.client.worldupload.RealmsUploadCanceledException) {
                           arg0_m90d5d0e01c875090.forceSetScreen(arg2_m90d5d0e01c875090);
                        } else {
                           if (arg6_m7ad3ae7ecce77dea instanceof com.mojang.realmsclient.client.worldupload.RealmsUploadFailedException local7_4_m7ad3ae7ecce77dea) {
                              LOGGER.warn("Failed to create realms world {}", local7_4_m7ad3ae7ecce77dea.getStatusMessage());
                           } else {
                              LOGGER.warn("Failed to create realms world {}", arg6_m7ad3ae7ecce77dea.getMessage());
                           }

                           arg0_m90d5d0e01c875090.forceSetScreen(
                              new RealmsGenericErrorScreen(Component.translatable("mco.create.world.failed"), arg2_m90d5d0e01c875090)
                           );
                        }
                     } else {
                        if (arg1_m90d5d0e01c875090 instanceof RealmsConfigureWorldScreen local7_8_m7ad3ae7ecce77dea) {
                           local7_8_m7ad3ae7ecce77dea.fetchServerData(arg4_m90d5d0e01c875090.id);
                        }

                        if (arg5_m90d5d0e01c875090 != null) {
                           RealmsMainScreen.play(arg4_m90d5d0e01c875090, arg1_m90d5d0e01c875090, true);
                        } else {
                           arg0_m90d5d0e01c875090.forceSetScreen(arg1_m90d5d0e01c875090);
                        }

                        RealmsMainScreen.refreshServerList();
                     }

                     return null;
                  },
                  arg0_m90d5d0e01c875090
               );
            return true;
         }
      );
   }
}

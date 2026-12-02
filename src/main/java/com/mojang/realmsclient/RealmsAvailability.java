package com.mojang.realmsclient;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.RealmsClientOutdatedScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.RealmsParentalConsentScreen;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class RealmsAvailability {
   private static final Logger LOGGER = LogUtils.getLogger();
   @Nullable
   private static CompletableFuture<RealmsAvailability.Result> future;

   private static boolean shouldRefresh(CompletableFuture<RealmsAvailability.Result> arg0_mf30dfca8a3411bb0) {
      RealmsAvailability.Result local1_1_mf30dfca8a3411bb0 = arg0_mf30dfca8a3411bb0.getNow(null);
      return local1_1_mf30dfca8a3411bb0 != null && local1_1_mf30dfca8a3411bb0.exception() != null;
   }

   public static CompletableFuture<RealmsAvailability.Result> get() {
      if (future == null || shouldRefresh(future)) {
         future = check();
      }

      return future;
   }

   private static CompletableFuture<RealmsAvailability.Result> check() {
      User local0_0_md95f90ac53c334b0 = Minecraft.getInstance().getUser();
      return local0_0_md95f90ac53c334b0.getType() != User.Type.MSA
         ? CompletableFuture.completedFuture(new RealmsAvailability.Result(RealmsAvailability.Type.AUTHENTICATION_ERROR))
         : CompletableFuture.supplyAsync(
            () -> {
               RealmsClient local0_0_m9486e31fe3e720e9 = RealmsClient.create();

               try {
                  if (local0_0_m9486e31fe3e720e9.clientCompatible() != RealmsClient.CompatibleVersionResponse.COMPATIBLE) {
                     return new RealmsAvailability.Result(RealmsAvailability.Type.INCOMPATIBLE_CLIENT);
                  } else {
                     return !local0_0_m9486e31fe3e720e9.hasParentalConsent()
                        ? new RealmsAvailability.Result(RealmsAvailability.Type.NEEDS_PARENTAL_CONSENT)
                        : new RealmsAvailability.Result(RealmsAvailability.Type.SUCCESS);
                  }
               } catch (RealmsServiceException local1_6_m9486e31fe3e720e9) {
                  LOGGER.error("Couldn't connect to realms", local1_6_m9486e31fe3e720e9);
                  return local1_6_m9486e31fe3e720e9.realmsError.errorCode() == 401
                     ? new RealmsAvailability.Result(RealmsAvailability.Type.AUTHENTICATION_ERROR)
                     : new RealmsAvailability.Result(local1_6_m9486e31fe3e720e9);
               }
            },
            Util.ioPool()
         );
   }

   @OnlyIn(Dist.CLIENT)
   public record Result(RealmsAvailability.Type type, @Nullable RealmsServiceException exception) {
      public Result(RealmsAvailability.Type arg0_m4631f4932d9d7cad) {
         this(arg0_m4631f4932d9d7cad, null);
      }

      public Result(RealmsServiceException arg0_m5005ae780066bccb) {
         this(RealmsAvailability.Type.UNEXPECTED_ERROR, arg0_m5005ae780066bccb);
      }

      @Nullable
      public Screen createErrorScreen(Screen arg0_m3f0bf9ada873117d) {
         return switch (this.type) {
            case SUCCESS -> null;
            case INCOMPATIBLE_CLIENT -> new RealmsClientOutdatedScreen(arg0_m3f0bf9ada873117d);
            case NEEDS_PARENTAL_CONSENT -> new RealmsParentalConsentScreen(arg0_m3f0bf9ada873117d);
            case AUTHENTICATION_ERROR -> new RealmsGenericErrorScreen(
               Component.translatable("mco.error.invalid.session.title"), Component.translatable("mco.error.invalid.session.message"), arg0_m3f0bf9ada873117d
            );
            case UNEXPECTED_ERROR -> new RealmsGenericErrorScreen(Objects.requireNonNull(this.exception), arg0_m3f0bf9ada873117d);
         };
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum Type {
      SUCCESS,
      INCOMPATIBLE_CLIENT,
      NEEDS_PARENTAL_CONSENT,
      AUTHENTICATION_ERROR,
      UNEXPECTED_ERROR;
   }
}

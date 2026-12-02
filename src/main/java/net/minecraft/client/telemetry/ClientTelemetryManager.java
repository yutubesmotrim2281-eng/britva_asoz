package net.minecraft.client.telemetry;

import com.google.common.base.Suppliers;
import com.mojang.authlib.minecraft.TelemetrySession;
import com.mojang.authlib.minecraft.UserApiService;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientTelemetryManager implements AutoCloseable {
   private static final AtomicInteger THREAD_COUNT = new AtomicInteger(1);
   private static final Executor EXECUTOR = Executors.newSingleThreadExecutor(arg0_m74c2ee18239290b6 -> {
      Thread local1_1_m74c2ee18239290b6 = new Thread(arg0_m74c2ee18239290b6);
      local1_1_m74c2ee18239290b6.setName("Telemetry-Sender-#" + THREAD_COUNT.getAndIncrement());
      return local1_1_m74c2ee18239290b6;
   });
   private final Minecraft minecraft;
   private final UserApiService userApiService;
   private final TelemetryPropertyMap deviceSessionProperties;
   private final Path logDirectory;
   private final CompletableFuture<Optional<TelemetryLogManager>> logManager;
   private final Supplier<TelemetryEventSender> outsideSessionSender = Suppliers.memoize(this::createEventSender);

   @Override
   public void close() {
      this.logManager.thenAccept(arg0_m265c1dec5091399c -> arg0_m265c1dec5091399c.ifPresent(TelemetryLogManager::close));
   }

   public ClientTelemetryManager(Minecraft arg0_m6c5d73d37fc540b7, UserApiService arg1_m6c5d73d37fc540b7, User arg2_m6c5d73d37fc540b7) {
      this.minecraft = arg0_m6c5d73d37fc540b7;
      this.userApiService = arg1_m6c5d73d37fc540b7;
      TelemetryPropertyMap.Builder local4_1_m6c5d73d37fc540b7 = TelemetryPropertyMap.builder();
      arg2_m6c5d73d37fc540b7.getXuid().ifPresent(arg1_m657c12f91717c0c3 -> local4_1_m6c5d73d37fc540b7.put(TelemetryProperty.USER_ID, arg1_m657c12f91717c0c3));
      arg2_m6c5d73d37fc540b7.getClientId()
         .ifPresent(arg1_mc14d41bf3103eb1e -> local4_1_m6c5d73d37fc540b7.put(TelemetryProperty.CLIENT_ID, arg1_mc14d41bf3103eb1e));
      local4_1_m6c5d73d37fc540b7.put(TelemetryProperty.MINECRAFT_SESSION_ID, UUID.randomUUID());
      local4_1_m6c5d73d37fc540b7.put(TelemetryProperty.GAME_VERSION, SharedConstants.getCurrentVersion().getId());
      local4_1_m6c5d73d37fc540b7.put(TelemetryProperty.OPERATING_SYSTEM, Util.getPlatform().telemetryName());
      local4_1_m6c5d73d37fc540b7.put(TelemetryProperty.PLATFORM, System.getProperty("os.name"));
      local4_1_m6c5d73d37fc540b7.put(TelemetryProperty.CLIENT_MODDED, Minecraft.checkModStatus().shouldReportAsModified());
      local4_1_m6c5d73d37fc540b7.putIfNotNull(TelemetryProperty.LAUNCHER_NAME, Minecraft.getLauncherBrand());
      this.deviceSessionProperties = local4_1_m6c5d73d37fc540b7.build();
      this.logDirectory = arg0_m6c5d73d37fc540b7.gameDirectory.toPath().resolve("logs/telemetry");
      this.logManager = TelemetryLogManager.open(this.logDirectory);
   }

   private TelemetryEventSender createEventSender() {
      if (!this.minecraft.allowsTelemetry()) {
         return TelemetryEventSender.DISABLED;
      }

      TelemetrySession local1_2_m16ec57fdba2f5ae7 = this.userApiService.newTelemetrySession(EXECUTOR);
      if (!local1_2_m16ec57fdba2f5ae7.isEnabled()) {
         return TelemetryEventSender.DISABLED;
      }

      CompletableFuture<Optional<TelemetryEventLogger>> local2_4_m16ec57fdba2f5ae7 = this.logManager
         .thenCompose(
            arg0_md4399138e858b96c -> arg0_md4399138e858b96c.map(TelemetryLogManager::openLogger)
               .orElseGet(() -> CompletableFuture.completedFuture(Optional.empty()))
         );
      return (arg2_m5cb24c2ef9dfe684, arg3_m5cb24c2ef9dfe684) -> {
         if (!arg2_m5cb24c2ef9dfe684.isOptIn() || Minecraft.getInstance().telemetryOptInExtra()) {
            TelemetryPropertyMap.Builder local5_2_m5cb24c2ef9dfe684 = TelemetryPropertyMap.builder();
            local5_2_m5cb24c2ef9dfe684.putAll(this.deviceSessionProperties);
            local5_2_m5cb24c2ef9dfe684.put(TelemetryProperty.EVENT_TIMESTAMP_UTC, Instant.now());
            local5_2_m5cb24c2ef9dfe684.put(TelemetryProperty.OPT_IN, arg2_m5cb24c2ef9dfe684.isOptIn());
            arg3_m5cb24c2ef9dfe684.accept(local5_2_m5cb24c2ef9dfe684);
            TelemetryEventInstance local6_3_m5cb24c2ef9dfe684 = new TelemetryEventInstance(arg2_m5cb24c2ef9dfe684, local5_2_m5cb24c2ef9dfe684.build());
            local2_4_m16ec57fdba2f5ae7.thenAccept(arg2_me7d3398fa609137a -> {
               if (!arg2_me7d3398fa609137a.isEmpty()) {
                  arg2_me7d3398fa609137a.get().log(local6_3_m5cb24c2ef9dfe684);
                  local6_3_m5cb24c2ef9dfe684.export(local1_2_m16ec57fdba2f5ae7).send();
               }
            });
         }
      };
   }

   public WorldSessionTelemetryManager createWorldSessionManager(
      boolean arg0_m8663b76884f8a1b9, @Nullable Duration arg1_m8663b76884f8a1b9, @Nullable String arg2_m8663b76884f8a1b9
   ) {
      return new WorldSessionTelemetryManager(this.createEventSender(), arg0_m8663b76884f8a1b9, arg1_m8663b76884f8a1b9, arg2_m8663b76884f8a1b9);
   }

   public TelemetryEventSender getOutsideSessionSender() {
      return this.outsideSessionSender.get();
   }

   public Path getLogDirectory() {
      return this.logDirectory;
   }
}

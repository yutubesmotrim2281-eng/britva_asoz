package net.minecraft.client.gui.screens.worldselection;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Lifecycle;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.DatapackLoadFailureScreen;
import net.minecraft.client.gui.screens.NoticeWithLinkScreen;
import net.minecraft.client.gui.screens.RecoverWorldDataScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.server.DownloadedPackSource;
import net.minecraft.commands.Commands;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.WorldStem;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.CloseableResourceManager;
import net.minecraft.util.MemoryReserve;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.storage.LevelDataAndDimensions;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.world.level.validation.ContentValidationException;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.nbt.NbtException;

@OnlyIn(Dist.CLIENT)
public class WorldOpenFlows {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final UUID WORLD_PACK_ID = UUID.fromString("640a6a92-b6cb-48a0-b391-831586500359");
   private final Minecraft minecraft;
   private final LevelStorageSource levelSource;

   private <D, R> R loadWorldDataBlocking(
      WorldLoader.PackConfig arg0_md6f3abce36e86414,
      WorldLoader.WorldDataSupplier<D> arg1_md6f3abce36e86414,
      WorldLoader.ResultFactory<D, R> arg2_md6f3abce36e86414
   ) throws Exception {
      WorldLoader.InitConfig local4_1_md6f3abce36e86414 = new WorldLoader.InitConfig(arg0_md6f3abce36e86414, Commands.CommandSelection.INTEGRATED, 2);
      CompletableFuture<R> local5_2_md6f3abce36e86414 = WorldLoader.load(
         local4_1_md6f3abce36e86414, arg1_md6f3abce36e86414, arg2_md6f3abce36e86414, Util.backgroundExecutor(), this.minecraft
      );
      this.minecraft.managedBlock(local5_2_md6f3abce36e86414::isDone);
      return local5_2_md6f3abce36e86414.get();
   }

   private void openWorldLoadLevelData(LevelStorageSource.LevelStorageAccess arg0_m6f5dfcf0c547c103, Runnable arg1_m6f5dfcf0c547c103) {
      this.minecraft.forceSetScreen(new net.minecraft.client.gui.screens.GenericMessageScreen(Component.translatable("selectWorld.data_read")));

      Dynamic<?> local3_2_m6f5dfcf0c547c103;
      LevelSummary local4_3_m6f5dfcf0c547c103;
      try {
         local3_2_m6f5dfcf0c547c103 = arg0_m6f5dfcf0c547c103.getDataTag();
         local4_3_m6f5dfcf0c547c103 = arg0_m6f5dfcf0c547c103.getSummary(local3_2_m6f5dfcf0c547c103);
      } catch (net.minecraft.nbt.NbtException | ReportedNbtException | IOException local5_5_m6f5dfcf0c547c103) {
         this.minecraft.setScreen(new RecoverWorldDataScreen(this.minecraft, arg2_m9b5075d82efd5a9e -> {
            if (arg2_m9b5075d82efd5a9e) {
               this.openWorldLoadLevelData(arg0_m6f5dfcf0c547c103, arg1_m6f5dfcf0c547c103);
            } else {
               arg0_m6f5dfcf0c547c103.safeClose();
               arg1_m6f5dfcf0c547c103.run();
            }
         }, arg0_m6f5dfcf0c547c103));
         return;
      } catch (OutOfMemoryError local5_7_m6f5dfcf0c547c103) {
         MemoryReserve.release();
         String local6_8_m6f5dfcf0c547c103 = "Ran out of memory trying to read level data of world folder \"" + arg0_m6f5dfcf0c547c103.getLevelId() + "\"";
         LOGGER.error(LogUtils.FATAL_MARKER, local6_8_m6f5dfcf0c547c103);
         OutOfMemoryError local7_9_m6f5dfcf0c547c103 = new OutOfMemoryError("Ran out of memory reading level data");
         local7_9_m6f5dfcf0c547c103.initCause(local5_7_m6f5dfcf0c547c103);
         CrashReport local8_10_m6f5dfcf0c547c103 = CrashReport.forThrowable(local7_9_m6f5dfcf0c547c103, local6_8_m6f5dfcf0c547c103);
         CrashReportCategory local9_11_m6f5dfcf0c547c103 = local8_10_m6f5dfcf0c547c103.addCategory("World details");
         local9_11_m6f5dfcf0c547c103.setDetail("World folder", arg0_m6f5dfcf0c547c103.getLevelId());
         throw new ReportedException(local8_10_m6f5dfcf0c547c103);
      }

      this.openWorldCheckVersionCompatibility(arg0_m6f5dfcf0c547c103, local4_3_m6f5dfcf0c547c103, local3_2_m6f5dfcf0c547c103, arg1_m6f5dfcf0c547c103);
   }

   private void openWorldCheckVersionCompatibility(
      LevelStorageSource.LevelStorageAccess arg0_m18ca429dd50c8cd1,
      LevelSummary arg1_m18ca429dd50c8cd1,
      Dynamic<?> arg2_m18ca429dd50c8cd1,
      Runnable arg3_m18ca429dd50c8cd1
   ) {
      if (!arg1_m18ca429dd50c8cd1.isCompatible()) {
         arg0_m18ca429dd50c8cd1.safeClose();
         this.minecraft
            .setScreen(
               new AlertScreen(
                  arg3_m18ca429dd50c8cd1,
                  Component.translatable("selectWorld.incompatible.title").withColor(-65536),
                  Component.translatable("selectWorld.incompatible.description", arg1_m18ca429dd50c8cd1.getWorldVersionName())
               )
            );
      } else {
         LevelSummary.BackupStatus local5_2_m18ca429dd50c8cd1 = arg1_m18ca429dd50c8cd1.backupStatus();
         if (local5_2_m18ca429dd50c8cd1.shouldBackup()) {
            String local6_3_m18ca429dd50c8cd1 = "selectWorld.backupQuestion." + local5_2_m18ca429dd50c8cd1.getTranslationKey();
            String local7_4_m18ca429dd50c8cd1 = "selectWorld.backupWarning." + local5_2_m18ca429dd50c8cd1.getTranslationKey();
            MutableComponent local8_5_m18ca429dd50c8cd1 = Component.translatable(local6_3_m18ca429dd50c8cd1);
            if (local5_2_m18ca429dd50c8cd1.isSevere()) {
               local8_5_m18ca429dd50c8cd1.withColor(-2142128);
            }

            Component local9_7_m18ca429dd50c8cd1 = Component.translatable(
               local7_4_m18ca429dd50c8cd1, arg1_m18ca429dd50c8cd1.getWorldVersionName(), SharedConstants.getCurrentVersion().getName()
            );
            this.minecraft.setScreen(new BackupConfirmScreen(() -> {
               arg0_m18ca429dd50c8cd1.safeClose();
               arg3_m18ca429dd50c8cd1.run();
            }, (arg3_m1a022230883afd5d, arg4_m1a022230883afd5d) -> {
               if (arg3_m1a022230883afd5d) {
                  EditWorldScreen.makeBackupAndShowToast(arg0_m18ca429dd50c8cd1);
               }

               this.openWorldLoadLevelStem(arg0_m18ca429dd50c8cd1, arg2_m18ca429dd50c8cd1, false, arg3_m18ca429dd50c8cd1);
            }, local8_5_m18ca429dd50c8cd1, local9_7_m18ca429dd50c8cd1, false));
         } else {
            this.openWorldLoadLevelStem(arg0_m18ca429dd50c8cd1, arg2_m18ca429dd50c8cd1, false, arg3_m18ca429dd50c8cd1);
         }
      }
   }

   private void openWorldLoadLevelStem(
      LevelStorageSource.LevelStorageAccess arg0_mc721baf50a376b73,
      Dynamic<?> arg1_mc721baf50a376b73,
      boolean arg2_mc721baf50a376b73,
      Runnable arg3_mc721baf50a376b73
   ) {
      this.minecraft.forceSetScreen(new net.minecraft.client.gui.screens.GenericMessageScreen(Component.translatable("selectWorld.resource_load")));
      PackRepository local5_1_mc721baf50a376b73 = ServerPacksSource.createPackRepository(arg0_mc721baf50a376b73);

      WorldStem local6_2_mc721baf50a376b73;
      try {
         local6_2_mc721baf50a376b73 = this.loadWorldStem(arg1_mc721baf50a376b73, arg2_mc721baf50a376b73, local5_1_mc721baf50a376b73);

         for (LevelStem local8_4_mc721baf50a376b73 : local6_2_mc721baf50a376b73.registries().compositeAccess().lookupOrThrow(Registries.LEVEL_STEM)) {
            local8_4_mc721baf50a376b73.generator().validate();
         }
      } catch (Exception local7_8_mc721baf50a376b73) {
         LOGGER.warn("Failed to load level data or datapacks, can't proceed with server load", local7_8_mc721baf50a376b73);
         if (!arg2_mc721baf50a376b73) {
            this.minecraft.setScreen(new DatapackLoadFailureScreen(() -> {
               arg0_mc721baf50a376b73.safeClose();
               arg3_mc721baf50a376b73.run();
            }, () -> this.openWorldLoadLevelStem(arg0_mc721baf50a376b73, arg1_mc721baf50a376b73, true, arg3_mc721baf50a376b73)));
         } else {
            arg0_mc721baf50a376b73.safeClose();
            this.minecraft
               .setScreen(
                  new AlertScreen(
                     arg3_mc721baf50a376b73,
                     Component.translatable("datapackFailure.safeMode.failed.title"),
                     Component.translatable("datapackFailure.safeMode.failed.description"),
                     CommonComponents.GUI_BACK,
                     true
                  )
               );
         }

         return;
      }

      this.openWorldCheckWorldStemCompatibility(arg0_mc721baf50a376b73, local6_2_mc721baf50a376b73, local5_1_mc721baf50a376b73, arg3_mc721baf50a376b73);
   }

   public WorldStem loadWorldStem(Dynamic<?> arg0_m851caef0c951690b, boolean arg1_m851caef0c951690b, PackRepository arg2_m851caef0c951690b) throws Exception {
      WorldLoader.PackConfig local4_1_m851caef0c951690b = LevelStorageSource.getPackConfig(
         arg0_m851caef0c951690b, arg2_m851caef0c951690b, arg1_m851caef0c951690b
      );
      return this.loadWorldDataBlocking(
         local4_1_m851caef0c951690b,
         arg1_mba7dd44972b5ab74 -> {
            Registry<LevelStem> local2_1_mba7dd44972b5ab74 = arg1_mba7dd44972b5ab74.datapackDimensions().lookupOrThrow(Registries.LEVEL_STEM);
            LevelDataAndDimensions local3_2_mba7dd44972b5ab74 = LevelStorageSource.getLevelDataAndDimensions(
               arg0_m851caef0c951690b, arg1_mba7dd44972b5ab74.dataConfiguration(), local2_1_mba7dd44972b5ab74, arg1_mba7dd44972b5ab74.datapackWorldgen()
            );
            return new WorldLoader.DataLoadOutput<>(local3_2_mba7dd44972b5ab74.worldData(), local3_2_mba7dd44972b5ab74.dimensions().dimensionsRegistryAccess());
         },
         WorldStem::new
      );
   }

   private CompletableFuture<Boolean> promptBundledPackLoadFailure() {
      CompletableFuture<Boolean> local1_1_mc5c3d44ffe548320 = new CompletableFuture<>();
      this.minecraft
         .setScreen(
            new ConfirmScreen(
               local1_1_mc5c3d44ffe548320::complete,
               Component.translatable("multiplayer.texturePrompt.failure.line1"),
               Component.translatable("multiplayer.texturePrompt.failure.line2"),
               CommonComponents.GUI_PROCEED,
               CommonComponents.GUI_CANCEL
            )
         );
      return local1_1_mc5c3d44ffe548320;
   }

   private void openWorldCheckWorldStemCompatibility(
      LevelStorageSource.LevelStorageAccess arg0_m1279c24791275379,
      WorldStem arg1_m1279c24791275379,
      PackRepository arg2_m1279c24791275379,
      Runnable arg3_m1279c24791275379
   ) {
      WorldData local5_1_m1279c24791275379 = arg1_m1279c24791275379.worldData();
      boolean local6_2_m1279c24791275379 = local5_1_m1279c24791275379.worldGenOptions().isOldCustomizedWorld();
      boolean local7_5_m1279c24791275379 = local5_1_m1279c24791275379.worldGenSettingsLifecycle() != Lifecycle.stable();
      if (!local6_2_m1279c24791275379 && !local7_5_m1279c24791275379) {
         this.openWorldLoadBundledResourcePack(arg0_m1279c24791275379, arg1_m1279c24791275379, arg2_m1279c24791275379, arg3_m1279c24791275379);
      } else {
         this.askForBackup(
            arg0_m1279c24791275379,
            local6_2_m1279c24791275379,
            () -> this.openWorldLoadBundledResourcePack(arg0_m1279c24791275379, arg1_m1279c24791275379, arg2_m1279c24791275379, arg3_m1279c24791275379),
            () -> {
               arg1_m1279c24791275379.close();
               arg0_m1279c24791275379.safeClose();
               arg3_m1279c24791275379.run();
            }
         );
      }
   }

   @Nullable
   private LevelStorageSource.LevelStorageAccess createWorldAccess(String arg0_mefb7271a6a2eff20) {
      try {
         return this.levelSource.validateAndCreateAccess(arg0_mefb7271a6a2eff20);
      } catch (IOException local2_3_mefb7271a6a2eff20) {
         LOGGER.warn("Failed to read level {} data", arg0_mefb7271a6a2eff20, local2_3_mefb7271a6a2eff20);
         SystemToast.onWorldAccessFailure(this.minecraft, arg0_mefb7271a6a2eff20);
         this.minecraft.setScreen(null);
         return null;
      } catch (ContentValidationException local2_5_mefb7271a6a2eff20) {
         LOGGER.warn("{}", local2_5_mefb7271a6a2eff20.getMessage());
         this.minecraft.setScreen(NoticeWithLinkScreen.createWorldSymlinkWarningScreen(() -> this.minecraft.setScreen(null)));
         return null;
      }
   }

   public static void confirmWorldCreation(
      Minecraft arg0_m3427afa288e0b8fc,
      CreateWorldScreen arg1_m3427afa288e0b8fc,
      Lifecycle arg2_m3427afa288e0b8fc,
      Runnable arg3_m3427afa288e0b8fc,
      boolean arg4_m3427afa288e0b8fc
   ) {
      BooleanConsumer local5_1_m3427afa288e0b8fc = arg3_mb7ff847c24f10c9b -> {
         if (arg3_mb7ff847c24f10c9b) {
            arg3_m3427afa288e0b8fc.run();
         } else {
            arg0_m3427afa288e0b8fc.setScreen(arg1_m3427afa288e0b8fc);
         }
      };
      if (arg4_m3427afa288e0b8fc || arg2_m3427afa288e0b8fc == Lifecycle.stable()) {
         arg3_m3427afa288e0b8fc.run();
      } else if (arg2_m3427afa288e0b8fc == Lifecycle.experimental()) {
         arg0_m3427afa288e0b8fc.setScreen(
            new ConfirmScreen(
               local5_1_m3427afa288e0b8fc,
               Component.translatable("selectWorld.warning.experimental.title"),
               Component.translatable("selectWorld.warning.experimental.question")
            )
         );
      } else {
         arg0_m3427afa288e0b8fc.setScreen(
            new ConfirmScreen(
               local5_1_m3427afa288e0b8fc,
               Component.translatable("selectWorld.warning.deprecated.title"),
               Component.translatable("selectWorld.warning.deprecated.question")
            )
         );
      }
   }

   private void openWorldLoadBundledResourcePack(
      LevelStorageSource.LevelStorageAccess arg0_m0e613ddbd40e4cae,
      WorldStem arg1_m0e613ddbd40e4cae,
      PackRepository arg2_m0e613ddbd40e4cae,
      Runnable arg3_m0e613ddbd40e4cae
   ) {
      DownloadedPackSource local5_1_m0e613ddbd40e4cae = this.minecraft.getDownloadedPackSource();
      this.loadBundledResourcePack(local5_1_m0e613ddbd40e4cae, arg0_m0e613ddbd40e4cae)
         .thenApply(arg0_m920f101c97122a4c -> true)
         .exceptionallyComposeAsync(arg0_mb1bd09de1c655de4 -> {
            LOGGER.warn("Failed to load pack: ", arg0_mb1bd09de1c655de4);
            return this.promptBundledPackLoadFailure();
         }, this.minecraft)
         .thenAcceptAsync(
            arg5_m990a720c27d6f3ed -> {
               if (arg5_m990a720c27d6f3ed) {
                  this.openWorldCheckDiskSpace(
                     arg0_m0e613ddbd40e4cae, arg1_m0e613ddbd40e4cae, local5_1_m0e613ddbd40e4cae, arg2_m0e613ddbd40e4cae, arg3_m0e613ddbd40e4cae
                  );
               } else {
                  local5_1_m0e613ddbd40e4cae.popAll();
                  arg1_m0e613ddbd40e4cae.close();
                  arg0_m0e613ddbd40e4cae.safeClose();
                  arg3_m0e613ddbd40e4cae.run();
               }
            },
            this.minecraft
         )
         .exceptionally(arg0_m062441f7ea176cb0 -> {
            this.minecraft.delayCrash(CrashReport.forThrowable(arg0_m062441f7ea176cb0, "Load world"));
            return null;
         });
   }

   public Pair<LevelSettings, WorldCreationContext> recreateWorldData(LevelStorageSource.LevelStorageAccess arg0_m0a83c5acad969051) throws Exception {
      PackRepository local2_1_m0a83c5acad969051 = ServerPacksSource.createPackRepository(arg0_m0a83c5acad969051);
      Dynamic<?> local3_2_m0a83c5acad969051 = arg0_m0a83c5acad969051.getDataTag();
      WorldLoader.PackConfig local4_3_m0a83c5acad969051 = LevelStorageSource.getPackConfig(local3_2_m0a83c5acad969051, local2_1_m0a83c5acad969051, false);

      @OnlyIn(Dist.CLIENT)
      record Data(LevelSettings levelSettings, WorldOptions options, Registry<LevelStem> existingDimensions) {
      }

      return this.loadWorldDataBlocking(
         local4_3_m0a83c5acad969051,
         arg1_m273a5ee8243c50f6 -> {
            Registry<LevelStem> local2_1_m273a5ee8243c50f6 = new MappedRegistry<>(Registries.LEVEL_STEM, Lifecycle.stable()).freeze();
            LevelDataAndDimensions local3_2_m273a5ee8243c50f6 = LevelStorageSource.getLevelDataAndDimensions(
               local3_2_m0a83c5acad969051, arg1_m273a5ee8243c50f6.dataConfiguration(), local2_1_m273a5ee8243c50f6, arg1_m273a5ee8243c50f6.datapackWorldgen()
            );
            return new WorldLoader.DataLoadOutput<>(
               new Data(
                  local3_2_m273a5ee8243c50f6.worldData().getLevelSettings(),
                  local3_2_m273a5ee8243c50f6.worldData().worldGenOptions(),
                  local3_2_m273a5ee8243c50f6.dimensions().dimensions()
               ),
               arg1_m273a5ee8243c50f6.datapackDimensions()
            );
         },
         (arg0_mb9f7d76bc0734456, arg1_mb9f7d76bc0734456, arg2_mb9f7d76bc0734456, arg3_mb9f7d76bc0734456) -> {
            arg0_mb9f7d76bc0734456.close();
            InitialWorldCreationOptions local4_1_mb9f7d76bc0734456 = new InitialWorldCreationOptions(
               WorldCreationUiState.SelectedGameMode.SURVIVAL, Set.of(), null
            );
            return Pair.of(
               arg3_mb9f7d76bc0734456.levelSettings,
               new WorldCreationContext(
                  arg3_mb9f7d76bc0734456.options,
                  new WorldDimensions(arg3_mb9f7d76bc0734456.existingDimensions),
                  arg2_mb9f7d76bc0734456,
                  arg1_mb9f7d76bc0734456,
                  arg3_mb9f7d76bc0734456.levelSettings.getDataConfiguration(),
                  local4_1_mb9f7d76bc0734456
               )
            );
         }
      );
   }

   public void openWorld(String arg0_mbb37fed0d161e085, Runnable arg1_mbb37fed0d161e085) {
      this.minecraft.forceSetScreen(new net.minecraft.client.gui.screens.GenericMessageScreen(Component.translatable("selectWorld.data_read")));
      LevelStorageSource.LevelStorageAccess local3_1_mbb37fed0d161e085 = this.createWorldAccess(arg0_mbb37fed0d161e085);
      if (local3_1_mbb37fed0d161e085 != null) {
         this.openWorldLoadLevelData(local3_1_mbb37fed0d161e085, arg1_mbb37fed0d161e085);
      }
   }

   private CompletableFuture<Void> loadBundledResourcePack(
      DownloadedPackSource arg0_mc530c0f03035fb7b, LevelStorageSource.LevelStorageAccess arg1_mc530c0f03035fb7b
   ) {
      Path local3_1_mc530c0f03035fb7b = arg1_mc530c0f03035fb7b.getLevelPath(LevelResource.MAP_RESOURCE_FILE);
      if (Files.exists(local3_1_mc530c0f03035fb7b) && !Files.isDirectory(local3_1_mc530c0f03035fb7b)) {
         arg0_mc530c0f03035fb7b.configureForLocalWorld();
         CompletableFuture<Void> local4_2_mc530c0f03035fb7b = arg0_mc530c0f03035fb7b.waitForPackFeedback(WORLD_PACK_ID);
         arg0_mc530c0f03035fb7b.pushLocalPack(WORLD_PACK_ID, local3_1_mc530c0f03035fb7b);
         return local4_2_mc530c0f03035fb7b;
      } else {
         return CompletableFuture.completedFuture(null);
      }
   }

   private void openWorldCheckDiskSpace(
      LevelStorageSource.LevelStorageAccess arg0_m76540e87f72615bf,
      WorldStem arg1_m76540e87f72615bf,
      DownloadedPackSource arg2_m76540e87f72615bf,
      PackRepository arg3_m76540e87f72615bf,
      Runnable arg4_m76540e87f72615bf
   ) {
      if (arg0_m76540e87f72615bf.checkForLowDiskSpace()) {
         this.minecraft
            .setScreen(
               new ConfirmScreen(
                  arg5_ma89fd7a9d994bc8b -> {
                     if (arg5_ma89fd7a9d994bc8b) {
                        this.openWorldDoLoad(arg0_m76540e87f72615bf, arg1_m76540e87f72615bf, arg3_m76540e87f72615bf);
                     } else {
                        arg2_m76540e87f72615bf.popAll();
                        arg1_m76540e87f72615bf.close();
                        arg0_m76540e87f72615bf.safeClose();
                        arg4_m76540e87f72615bf.run();
                     }
                  },
                  Component.translatable("selectWorld.warning.lowDiskSpace.title").withStyle(ChatFormatting.RED),
                  Component.translatable("selectWorld.warning.lowDiskSpace.description"),
                  CommonComponents.GUI_CONTINUE,
                  CommonComponents.GUI_BACK
               )
            );
      } else {
         this.openWorldDoLoad(arg0_m76540e87f72615bf, arg1_m76540e87f72615bf, arg3_m76540e87f72615bf);
      }
   }

   public WorldOpenFlows(Minecraft arg0_m5d032e438e71f1bc, LevelStorageSource arg1_m5d032e438e71f1bc) {
      this.minecraft = arg0_m5d032e438e71f1bc;
      this.levelSource = arg1_m5d032e438e71f1bc;
   }

   private void openWorldDoLoad(
      LevelStorageSource.LevelStorageAccess arg0_m8b76603bcf8f1d6a, WorldStem arg1_m8b76603bcf8f1d6a, PackRepository arg2_m8b76603bcf8f1d6a
   ) {
      this.minecraft.doWorldLoad(arg0_m8b76603bcf8f1d6a, arg2_m8b76603bcf8f1d6a, arg1_m8b76603bcf8f1d6a, false);
   }

   public void createLevelFromExistingSettings(
      LevelStorageSource.LevelStorageAccess arg0_m9dc1ca8bd3411364,
      ReloadableServerResources arg1_m9dc1ca8bd3411364,
      LayeredRegistryAccess<RegistryLayer> arg2_m9dc1ca8bd3411364,
      WorldData arg3_m9dc1ca8bd3411364
   ) {
      PackRepository local5_1_m9dc1ca8bd3411364 = ServerPacksSource.createPackRepository(arg0_m9dc1ca8bd3411364);
      CloseableResourceManager local6_2_m9dc1ca8bd3411364 = new WorldLoader.PackConfig(
            local5_1_m9dc1ca8bd3411364, arg3_m9dc1ca8bd3411364.getDataConfiguration(), false, false
         )
         .createResourceManager()
         .getSecond();
      this.minecraft
         .doWorldLoad(
            arg0_m9dc1ca8bd3411364,
            local5_1_m9dc1ca8bd3411364,
            new WorldStem(local6_2_m9dc1ca8bd3411364, arg1_m9dc1ca8bd3411364, arg2_m9dc1ca8bd3411364, arg3_m9dc1ca8bd3411364),
            true
         );
   }

   private void askForBackup(
      LevelStorageSource.LevelStorageAccess arg0_m402ee64fc7629565,
      boolean arg1_m402ee64fc7629565,
      Runnable arg2_m402ee64fc7629565,
      Runnable arg3_m402ee64fc7629565
   ) {
      Component local5_1_m402ee64fc7629565;
      Component local6_2_m402ee64fc7629565;
      if (arg1_m402ee64fc7629565) {
         local5_1_m402ee64fc7629565 = Component.translatable("selectWorld.backupQuestion.customized");
         local6_2_m402ee64fc7629565 = Component.translatable("selectWorld.backupWarning.customized");
      } else {
         local5_1_m402ee64fc7629565 = Component.translatable("selectWorld.backupQuestion.experimental");
         local6_2_m402ee64fc7629565 = Component.translatable("selectWorld.backupWarning.experimental");
      }

      this.minecraft.setScreen(new BackupConfirmScreen(arg3_m402ee64fc7629565, (arg2_mdb1344009535c240, arg3_mdb1344009535c240) -> {
         if (arg2_mdb1344009535c240) {
            EditWorldScreen.makeBackupAndShowToast(arg0_m402ee64fc7629565);
         }

         arg2_m402ee64fc7629565.run();
      }, local5_1_m402ee64fc7629565, local6_2_m402ee64fc7629565, false));
   }

   public void createFreshLevel(
      String arg0_mbab8866374a43a45,
      LevelSettings arg1_mbab8866374a43a45,
      WorldOptions arg2_mbab8866374a43a45,
      Function<HolderLookup.Provider, WorldDimensions> arg3_mbab8866374a43a45,
      Screen arg4_mbab8866374a43a45
   ) {
      this.minecraft.forceSetScreen(new net.minecraft.client.gui.screens.GenericMessageScreen(Component.translatable("selectWorld.data_read")));
      LevelStorageSource.LevelStorageAccess local6_1_mbab8866374a43a45 = this.createWorldAccess(arg0_mbab8866374a43a45);
      if (local6_1_mbab8866374a43a45 != null) {
         PackRepository local7_2_mbab8866374a43a45 = ServerPacksSource.createPackRepository(local6_1_mbab8866374a43a45);
         WorldDataConfiguration local8_3_mbab8866374a43a45 = arg1_mbab8866374a43a45.getDataConfiguration();

         try {
            WorldLoader.PackConfig local9_4_mbab8866374a43a45 = new WorldLoader.PackConfig(local7_2_mbab8866374a43a45, local8_3_mbab8866374a43a45, false, false);
            WorldStem local10_5_mbab8866374a43a45 = this.loadWorldDataBlocking(
               local9_4_mbab8866374a43a45,
               arg3_mf46b038cfc04e245 -> {
                  WorldDimensions.Complete local4_1_mf46b038cfc04e245 = arg3_mbab8866374a43a45.apply(arg3_mf46b038cfc04e245.datapackWorldgen())
                     .bake(arg3_mf46b038cfc04e245.datapackDimensions().lookupOrThrow(Registries.LEVEL_STEM));
                  return new WorldLoader.DataLoadOutput<>(
                     new PrimaryLevelData(
                        arg1_mbab8866374a43a45,
                        arg2_mbab8866374a43a45,
                        local4_1_mf46b038cfc04e245.specialWorldProperty(),
                        local4_1_mf46b038cfc04e245.lifecycle()
                     ),
                     local4_1_mf46b038cfc04e245.dimensionsRegistryAccess()
                  );
               },
               WorldStem::new
            );
            this.minecraft.doWorldLoad(local6_1_mbab8866374a43a45, local7_2_mbab8866374a43a45, local10_5_mbab8866374a43a45, true);
         } catch (Exception local9_8_mbab8866374a43a45) {
            LOGGER.warn("Failed to load datapacks, can't proceed with server load", local9_8_mbab8866374a43a45);
            local6_1_mbab8866374a43a45.safeClose();
            this.minecraft.setScreen(arg4_mbab8866374a43a45);
         }
      }
   }
}

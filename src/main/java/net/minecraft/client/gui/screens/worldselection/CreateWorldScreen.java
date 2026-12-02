package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.FileUtil;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.commands.Commands;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPresets;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.world.level.validation.DirectoryValidator;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;
import net.minecraft.client.gui.screens.GenericMessageScreen;

@OnlyIn(Dist.CLIENT)
public class CreateWorldScreen extends Screen {
   private static final int GROUP_BOTTOM = 1;
   private static final int TAB_COLUMN_WIDTH = 210;
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String TEMP_WORLD_PREFIX = "mcworld-";
   static final Component GAME_MODEL_LABEL = Component.translatable("selectWorld.gameMode");
   static final Component NAME_LABEL = Component.translatable("selectWorld.enterName");
   static final Component EXPERIMENTS_LABEL = Component.translatable("selectWorld.experiments");
   static final Component ALLOW_COMMANDS_INFO = Component.translatable("selectWorld.allowCommands.info");
   private static final Component PREPARING_WORLD_DATA = Component.translatable("createWorld.preparing");
   private static final int HORIZONTAL_BUTTON_SPACING = 10;
   private static final int VERTICAL_BUTTON_SPACING = 8;
   public static final ResourceLocation TAB_HEADER_BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/tab_header_background.png");
   private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
   final WorldCreationUiState uiState;
   private final TabManager tabManager = new TabManager(arg0_mf59dcef7d6bd4c79 -> {
      AbstractWidget local2_1_mf59dcef7d6bd4c79 = this.addRenderableWidget(arg0_mf59dcef7d6bd4c79);
   }, arg0_m6807b7b1f58256bd -> this.removeWidget(arg0_m6807b7b1f58256bd));
   private boolean recreated;
   private final DirectoryValidator packValidator;
   private final CreateWorldCallback createWorldCallback;
   @Nullable
   private final Screen lastScreen;
   @Nullable
   private Path tempDataPackDir;
   @Nullable
   private PackRepository tempDataPackRepository;
   @Nullable
   private TabNavigationBar tabNavigationBar;
   private Screen britvaHost;

   @Override
   public void render(GuiGraphics arg0_md62a4c4c4bebe525, int arg1_md62a4c4c4bebe525, int arg2_md62a4c4c4bebe525, float arg3_md62a4c4c4bebe525) {
      if (this.britvaHost == null) {
         super.render(arg0_md62a4c4c4bebe525, arg1_md62a4c4c4bebe525, arg2_md62a4c4c4bebe525, arg3_md62a4c4c4bebe525);
         arg0_md62a4c4c4bebe525.blit(
            RenderType::guiTextured, Screen.FOOTER_SEPARATOR, 0, this.height - this.layout.getFooterHeight() - 2, 0.0F, 0.0F, this.width, 2, 32, 2
         );
      }
   }

   @Override
   public void added() {
      if (this.britvaHost != null) {
         Screen local1_1_me98402e1f85c0c82 = this.britvaHost;
         this.minecraft.execute(() -> {
            if (this.minecraft.screen == this) {
               this.minecraft.setScreen(local1_1_me98402e1f85c0c82);
            }
         });
      }
   }

   private static void copyBetweenDirs(Path arg0_me8dcc13c37bf6b70, Path arg1_me8dcc13c37bf6b70, Path arg2_me8dcc13c37bf6b70) {
      try {
         Util.copyBetweenDirs(arg0_me8dcc13c37bf6b70, arg1_me8dcc13c37bf6b70, arg2_me8dcc13c37bf6b70);
      } catch (IOException local3_3_me8dcc13c37bf6b70) {
         LOGGER.warn("Failed to copy datapack file from {} to {}", arg2_me8dcc13c37bf6b70, arg1_me8dcc13c37bf6b70);
         throw new UncheckedIOException(local3_3_me8dcc13c37bf6b70);
      }
   }

   private void createWorldAndCleanup(LayeredRegistryAccess<RegistryLayer> arg0_m4b03ff465ed9f41d, PrimaryLevelData arg1_m4b03ff465ed9f41d) {
      boolean local3_1_m4b03ff465ed9f41d = this.createWorldCallback.create(this, arg0_m4b03ff465ed9f41d, arg1_m4b03ff465ed9f41d, this.tempDataPackDir);
      this.removeTempDataPackDir();
      if (!local3_1_m4b03ff465ed9f41d) {
         this.popScreen();
      }
   }

   private LevelSettings createLevelSettings(boolean arg0_m3a3167ac3a667b85) {
      String local2_1_m3a3167ac3a667b85 = this.uiState.getName().trim();
      if (arg0_m3a3167ac3a667b85) {
         GameRules local3_2_m3a3167ac3a667b85 = new GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures());
         local3_2_m3a3167ac3a667b85.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
         return new LevelSettings(
            local2_1_m3a3167ac3a667b85, GameType.SPECTATOR, false, Difficulty.PEACEFUL, true, local3_2_m3a3167ac3a667b85, WorldDataConfiguration.DEFAULT
         );
      } else {
         return new LevelSettings(
            local2_1_m3a3167ac3a667b85,
            this.uiState.getGameMode().gameType,
            this.uiState.isHardcore(),
            this.uiState.getDifficulty(),
            this.uiState.isAllowCommands(),
            this.uiState.getGameRules(),
            this.uiState.getSettings().dataConfiguration()
         );
      }
   }

   public static void testWorld(Minecraft arg0_m54f1e9f414b82dd9, @Nullable Screen arg1_m54f1e9f414b82dd9) {
      WorldCreationContextMapper local2_1_m54f1e9f414b82dd9 = (arg0_m47082d9451f282f3, arg1_m47082d9451f282f3, arg2_m47082d9451f282f3) -> new WorldCreationContext(
         arg2_m47082d9451f282f3.worldGenSettings().options(),
         arg2_m47082d9451f282f3.worldGenSettings().dimensions(),
         arg1_m47082d9451f282f3,
         arg0_m47082d9451f282f3,
         arg2_m47082d9451f282f3.dataConfiguration(),
         new InitialWorldCreationOptions(
            WorldCreationUiState.SelectedGameMode.CREATIVE,
            Set.of(GameRules.RULE_DAYLIGHT, GameRules.RULE_WEATHER_CYCLE, GameRules.RULE_DOMOBSPAWNING),
            FlatLevelGeneratorPresets.REDSTONE_READY
         )
      );
      Function<WorldLoader.DataLoadContext, WorldGenSettings> local3_2_m54f1e9f414b82dd9 = arg0_m0160c191ad559436 -> new WorldGenSettings(
         WorldOptions.testWorldWithRandomSeed(), WorldPresets.createFlatWorldDimensions(arg0_m0160c191ad559436.datapackWorldgen())
      );
      openCreateWorldScreen(
         arg0_m54f1e9f414b82dd9,
         arg1_m54f1e9f414b82dd9,
         local3_2_m54f1e9f414b82dd9,
         local2_1_m54f1e9f414b82dd9,
         WorldPresets.FLAT,
         (arg0_md71834bef20950bb, arg1_md71834bef20950bb, arg2_md71834bef20950bb, arg3_md71834bef20950bb) -> arg0_md71834bef20950bb.createNewWorld(
            arg1_md71834bef20950bb, arg2_md71834bef20950bb
         )
      );
   }

   @Nullable
   private Pair<Path, PackRepository> getDataPackSelectionSettings(WorldDataConfiguration arg0_mb0cce2717755c7b7) {
      Path local2_1_mb0cce2717755c7b7 = this.getOrCreateTempDataPackDir();
      if (local2_1_mb0cce2717755c7b7 != null) {
         if (this.tempDataPackRepository == null) {
            this.tempDataPackRepository = ServerPacksSource.createPackRepository(local2_1_mb0cce2717755c7b7, this.packValidator);
            this.tempDataPackRepository.reload();
         }

         this.tempDataPackRepository.setSelected(arg0_mb0cce2717755c7b7.dataPacks().getEnabled());
         return Pair.of(local2_1_mb0cce2717755c7b7, this.tempDataPackRepository);
      } else {
         return null;
      }
   }

   @Override
   public void onClose() {
      this.popScreen();
   }

   public static void openFresh(Minecraft arg0_m154e504653367f5a, @Nullable Screen arg1_m154e504653367f5a) {
      openFresh(
         arg0_m154e504653367f5a,
         arg1_m154e504653367f5a,
         (arg0_m8814ee8df17ffc92, arg1_m8814ee8df17ffc92, arg2_m8814ee8df17ffc92, arg3_m8814ee8df17ffc92) -> arg0_m8814ee8df17ffc92.createNewWorld(
            arg1_m8814ee8df17ffc92, arg2_m8814ee8df17ffc92
         )
      );
   }

   public void openDataPackSelectionScreen(WorldDataConfiguration arg0_mc4061cc9ab8d26c1) {
      Pair<Path, PackRepository> local2_1_mc4061cc9ab8d26c1 = this.getDataPackSelectionSettings(arg0_mc4061cc9ab8d26c1);
      if (local2_1_mc4061cc9ab8d26c1 != null) {
         this.minecraft
            .setScreen(
               new PackSelectionScreen(
                  local2_1_mc4061cc9ab8d26c1.getSecond(),
                  arg0_m6c5f5c6c744869b9 -> this.tryApplyNewDataPacks(arg0_m6c5f5c6c744869b9, true, this::openDataPackSelectionScreen),
                  local2_1_mc4061cc9ab8d26c1.getFirst(),
                  Component.translatable("dataPack.title")
               )
            );
      }
   }

   @Override
   public boolean keyPressed(int arg0_m2de9fda60cd7d76d, int arg1_m2de9fda60cd7d76d, int arg2_m2de9fda60cd7d76d) {
      if (this.britvaHost != null) {
         return false;
      }

      if (this.tabNavigationBar.keyPressed(arg0_m2de9fda60cd7d76d)) {
         return true;
      }

      if (super.keyPressed(arg0_m2de9fda60cd7d76d, arg1_m2de9fda60cd7d76d, arg2_m2de9fda60cd7d76d)) {
         return true;
      }

      if (arg0_m2de9fda60cd7d76d != 257 && arg0_m2de9fda60cd7d76d != 335) {
         return false;
      }

      this.onCreate();
      return true;
   }

   private void removeTempDataPackDir() {
      if (this.tempDataPackDir != null && Files.exists(this.tempDataPackDir)) {
         try (Stream<Path> local1_2_m0de14cbe256472dd = Files.walk(this.tempDataPackDir)) {
            local1_2_m0de14cbe256472dd.sorted(Comparator.reverseOrder()).forEach(arg0_m98ddeafa44a55738 -> {
               try {
                  Files.delete(arg0_m98ddeafa44a55738);
               } catch (IOException local1_3_m98ddeafa44a55738) {
                  LOGGER.warn("Failed to remove temporary file {}", arg0_m98ddeafa44a55738, local1_3_m98ddeafa44a55738);
               }
            });
         } catch (IOException local1_11_m0de14cbe256472dd) {
            LOGGER.warn("Failed to list temporary dir {}", this.tempDataPackDir);
         }
      }

      this.tempDataPackDir = null;
   }

   private void applyNewPackConfig(
      PackRepository arg0_mcedb06049bfa24b5, WorldDataConfiguration arg1_mcedb06049bfa24b5, Consumer<WorldDataConfiguration> arg2_mcedb06049bfa24b5
   ) {
      this.minecraft.forceSetScreen(new net.minecraft.client.gui.screens.GenericMessageScreen(Component.translatable("dataPack.validation.working")));
      WorldLoader.InitConfig local4_1_mcedb06049bfa24b5 = createDefaultLoadConfig(arg0_mcedb06049bfa24b5, arg1_mcedb06049bfa24b5);
      WorldLoader.<DataPackReloadCookie, WorldCreationContext>load(
            local4_1_mcedb06049bfa24b5,
            arg0_m7783d9dfdbbefcec -> {
               if (arg0_m7783d9dfdbbefcec.datapackWorldgen().lookupOrThrow(Registries.WORLD_PRESET).listElements().findAny().isEmpty()) {
                  throw new IllegalStateException("Needs at least one world preset to continue");
               }

               if (arg0_m7783d9dfdbbefcec.datapackWorldgen().lookupOrThrow(Registries.BIOME).listElements().findAny().isEmpty()) {
                  throw new IllegalStateException("Needs at least one biome continue");
               }

               WorldCreationContext local2_3_m7783d9dfdbbefcec = this.uiState.getSettings();
               DynamicOps<JsonElement> local3_4_m7783d9dfdbbefcec = local2_3_m7783d9dfdbbefcec.worldgenLoadContext()
                  .createSerializationContext(JsonOps.INSTANCE);
               DataResult<JsonElement> local4_5_m7783d9dfdbbefcec = WorldGenSettings.encode(
                     local3_4_m7783d9dfdbbefcec, local2_3_m7783d9dfdbbefcec.options(), local2_3_m7783d9dfdbbefcec.selectedDimensions()
                  )
                  .setLifecycle(Lifecycle.stable());
               DynamicOps<JsonElement> local5_6_m7783d9dfdbbefcec = arg0_m7783d9dfdbbefcec.datapackWorldgen().createSerializationContext(JsonOps.INSTANCE);
               WorldGenSettings local6_7_m7783d9dfdbbefcec = local4_5_m7783d9dfdbbefcec.<WorldGenSettings>flatMap(
                     arg1_m51bc4f3ec75d4b8c -> WorldGenSettings.CODEC.parse(local5_6_m7783d9dfdbbefcec, arg1_m51bc4f3ec75d4b8c)
                  )
                  .getOrThrow(
                     arg0_m8fe1bdfcb460a051 -> new IllegalStateException("Error parsing worldgen settings after loading data packs: " + arg0_m8fe1bdfcb460a051)
                  );
               return new WorldLoader.DataLoadOutput<>(
                  new DataPackReloadCookie(local6_7_m7783d9dfdbbefcec, arg0_m7783d9dfdbbefcec.dataConfiguration()), arg0_m7783d9dfdbbefcec.datapackDimensions()
               );
            },
            (arg0_m01bd3b50ea666fac, arg1_m01bd3b50ea666fac, arg2_m01bd3b50ea666fac, arg3_m01bd3b50ea666fac) -> {
               arg0_m01bd3b50ea666fac.close();
               return new WorldCreationContext(
                  arg3_m01bd3b50ea666fac.worldGenSettings(), arg2_m01bd3b50ea666fac, arg1_m01bd3b50ea666fac, arg3_m01bd3b50ea666fac.dataConfiguration()
               );
            },
            Util.backgroundExecutor(),
            this.minecraft
         )
         .thenApply(arg0_m0701b13aaba05474 -> {
            arg0_m0701b13aaba05474.validate();
            return (WorldCreationContext)arg0_m0701b13aaba05474;
         })
         .thenAcceptAsync(this.uiState::setSettings, this.minecraft)
         .handleAsync(
            (arg1_m285da21b4e72165b, arg2_m285da21b4e72165b) -> {
               if (arg2_m285da21b4e72165b != null) {
                  LOGGER.warn("Failed to validate datapack", arg2_m285da21b4e72165b);
                  this.minecraft
                     .setScreen(
                        new ConfirmScreen(
                           arg1_m1b52052ba8b54d31 -> {
                              if (arg1_m1b52052ba8b54d31) {
                                 arg2_mcedb06049bfa24b5.accept(this.uiState.getSettings().dataConfiguration());
                              } else {
                                 arg2_mcedb06049bfa24b5.accept(WorldDataConfiguration.DEFAULT);
                              }
                           },
                           Component.translatable("dataPack.validation.failed"),
                           CommonComponents.EMPTY,
                           Component.translatable("dataPack.validation.back"),
                           Component.translatable("dataPack.validation.reset")
                        )
                     );
               } else {
                  this.minecraft.setScreen(this);
               }

               return null;
            },
            this.minecraft
         );
   }

   public void britvaAttach(Minecraft arg0_mb214eddfa422acfc, Screen arg1_mb214eddfa422acfc) {
      this.minecraft = arg0_mb214eddfa422acfc;
      this.font = arg0_mb214eddfa422acfc.font;
      this.britvaHost = arg1_mb214eddfa422acfc;
   }

   private static WorldLoader.InitConfig createDefaultLoadConfig(PackRepository arg0_mf90bd070e1ded73d, WorldDataConfiguration arg1_mf90bd070e1ded73d) {
      WorldLoader.PackConfig local2_1_mf90bd070e1ded73d = new WorldLoader.PackConfig(arg0_mf90bd070e1ded73d, arg1_mf90bd070e1ded73d, false, true);
      return new WorldLoader.InitConfig(local2_1_mf90bd070e1ded73d, Commands.CommandSelection.INTEGRATED, 2);
   }

   private static void queueLoadScreen(Minecraft arg0_m512c84aa9db924d7, Component arg1_m512c84aa9db924d7) {
      arg0_m512c84aa9db924d7.forceSetScreen(new net.minecraft.client.gui.screens.GenericMessageScreen(arg1_m512c84aa9db924d7));
   }

   private static void openCreateWorldScreen(
      Minecraft arg0_m37b34b8ab355e8f6,
      @Nullable Screen arg1_m37b34b8ab355e8f6,
      Function<WorldLoader.DataLoadContext, WorldGenSettings> arg2_m37b34b8ab355e8f6,
      WorldCreationContextMapper arg3_m37b34b8ab355e8f6,
      ResourceKey<WorldPreset> arg4_m37b34b8ab355e8f6,
      CreateWorldCallback arg5_m37b34b8ab355e8f6
   ) {
      queueLoadScreen(arg0_m37b34b8ab355e8f6, PREPARING_WORLD_DATA);
      PackRepository local6_1_m37b34b8ab355e8f6 = new PackRepository(new ServerPacksSource(arg0_m37b34b8ab355e8f6.directoryValidator()));
      WorldLoader.InitConfig local7_2_m37b34b8ab355e8f6 = createDefaultLoadConfig(local6_1_m37b34b8ab355e8f6, WorldDataConfiguration.DEFAULT);
      CompletableFuture<WorldCreationContext> local8_3_m37b34b8ab355e8f6 = WorldLoader.load(
         local7_2_m37b34b8ab355e8f6,
         arg1_m45e1d453689919ca -> new WorldLoader.DataLoadOutput<>(
            new DataPackReloadCookie(arg2_m37b34b8ab355e8f6.apply(arg1_m45e1d453689919ca), arg1_m45e1d453689919ca.dataConfiguration()),
            arg1_m45e1d453689919ca.datapackDimensions()
         ),
         (arg1_mde671b835f66a637, arg2_mde671b835f66a637, arg3_mde671b835f66a637, arg4_mde671b835f66a637) -> {
            arg1_mde671b835f66a637.close();
            return arg3_m37b34b8ab355e8f6.apply(arg2_mde671b835f66a637, arg3_mde671b835f66a637, arg4_mde671b835f66a637);
         },
         Util.backgroundExecutor(),
         arg0_m37b34b8ab355e8f6
      );
      arg0_m37b34b8ab355e8f6.managedBlock(local8_3_m37b34b8ab355e8f6::isDone);
      arg0_m37b34b8ab355e8f6.setScreen(
         new CreateWorldScreen(
            arg0_m37b34b8ab355e8f6,
            arg1_m37b34b8ab355e8f6,
            local8_3_m37b34b8ab355e8f6.join(),
            Optional.of(arg4_m37b34b8ab355e8f6),
            OptionalLong.empty(),
            arg5_m37b34b8ab355e8f6
         )
      );
   }

   public void popScreen() {
      this.minecraft.setScreen(this.lastScreen);
      this.removeTempDataPackDir();
   }

   @Override
   protected void init() {
      if (this.britvaHost == null) {
         this.tabNavigationBar = TabNavigationBar.builder(this.tabManager, this.width)
            .addTabs(new CreateWorldScreen.GameTab(), new CreateWorldScreen.WorldTab(), new CreateWorldScreen.MoreTab())
            .build();
         this.addRenderableWidget(this.tabNavigationBar);
         LinearLayout local1_2_m7c56258e7e4c47fb = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
         local1_2_m7c56258e7e4c47fb.addChild(Button.builder(Component.translatable("selectWorld.create"), arg0_me4994dfd4eac5424 -> this.onCreate()).build());
         local1_2_m7c56258e7e4c47fb.addChild(Button.builder(CommonComponents.GUI_CANCEL, arg0_ma37d5f543287b5fb -> this.popScreen()).build());
         this.layout.visitWidgets(arg0_ma819f82ab62986e3 -> {
            arg0_ma819f82ab62986e3.setTabOrderGroup(1);
            this.addRenderableWidget(arg0_ma819f82ab62986e3);
         });
         this.tabNavigationBar.selectTab(0, false);
         this.uiState.onChanged();
         this.repositionElements();
      }
   }

   @Override
   protected void setInitialFocus() {
   }

   public static CreateWorldScreen createFromExisting(
      Minecraft arg0_m3c91ac5ad33006e6,
      @Nullable Screen arg1_m3c91ac5ad33006e6,
      LevelSettings arg2_m3c91ac5ad33006e6,
      WorldCreationContext arg3_m3c91ac5ad33006e6,
      @Nullable Path arg4_m3c91ac5ad33006e6
   ) {
      CreateWorldScreen local5_1_m3c91ac5ad33006e6 = new CreateWorldScreen(
         arg0_m3c91ac5ad33006e6,
         arg1_m3c91ac5ad33006e6,
         arg3_m3c91ac5ad33006e6,
         WorldPresets.fromSettings(arg3_m3c91ac5ad33006e6.selectedDimensions()),
         OptionalLong.of(arg3_m3c91ac5ad33006e6.options().seed()),
         (arg0_m36778a607ee25abe, arg1_m36778a607ee25abe, arg2_m36778a607ee25abe, arg3_m36778a607ee25abe) -> arg0_m36778a607ee25abe.createNewWorld(
            arg1_m36778a607ee25abe, arg2_m36778a607ee25abe
         )
      );
      local5_1_m3c91ac5ad33006e6.recreated = true;
      local5_1_m3c91ac5ad33006e6.uiState.setName(arg2_m3c91ac5ad33006e6.levelName());
      local5_1_m3c91ac5ad33006e6.uiState.setAllowCommands(arg2_m3c91ac5ad33006e6.allowCommands());
      local5_1_m3c91ac5ad33006e6.uiState.setDifficulty(arg2_m3c91ac5ad33006e6.difficulty());
      local5_1_m3c91ac5ad33006e6.uiState.getGameRules().assignFrom(arg2_m3c91ac5ad33006e6.gameRules(), null);
      if (arg2_m3c91ac5ad33006e6.hardcore()) {
         local5_1_m3c91ac5ad33006e6.uiState.setGameMode(WorldCreationUiState.SelectedGameMode.HARDCORE);
      } else if (arg2_m3c91ac5ad33006e6.gameType().isSurvival()) {
         local5_1_m3c91ac5ad33006e6.uiState.setGameMode(WorldCreationUiState.SelectedGameMode.SURVIVAL);
      } else if (arg2_m3c91ac5ad33006e6.gameType().isCreative()) {
         local5_1_m3c91ac5ad33006e6.uiState.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
      }

      local5_1_m3c91ac5ad33006e6.tempDataPackDir = arg4_m3c91ac5ad33006e6;
      return local5_1_m3c91ac5ad33006e6;
   }

   @Override
   public void repositionElements() {
      if (this.tabNavigationBar != null) {
         this.tabNavigationBar.setWidth(this.width);
         this.tabNavigationBar.arrangeElements();
         int local1_1_m141f23b71f9d119d = this.tabNavigationBar.getRectangle().bottom();
         ScreenRectangle local2_2_m141f23b71f9d119d = new ScreenRectangle(
            0, local1_1_m141f23b71f9d119d, this.width, this.height - this.layout.getFooterHeight() - local1_1_m141f23b71f9d119d
         );
         this.tabManager.setTabArea(local2_2_m141f23b71f9d119d);
         this.layout.setHeaderHeight(local1_1_m141f23b71f9d119d);
         this.layout.arrangeElements();
      }
   }

   private static Optional<LevelStorageSource.LevelStorageAccess> createNewWorldDirectory(
      Minecraft arg0_m33920f447c5026df, String arg1_m33920f447c5026df, @Nullable Path arg2_m33920f447c5026df
   ) {
      try {
         LevelStorageSource.LevelStorageAccess local3_1_m33920f447c5026df = arg0_m33920f447c5026df.getLevelSource().createAccess(arg1_m33920f447c5026df);
         if (arg2_m33920f447c5026df == null) {
            return Optional.of(local3_1_m33920f447c5026df);
         }

         try (Stream<Path> local5_4_m33920f447c5026df = Files.walk(arg2_m33920f447c5026df)) {
            Path local6_5_m33920f447c5026df = local3_1_m33920f447c5026df.getLevelPath(LevelResource.DATAPACK_DIR);
            FileUtil.createDirectoriesSafe(local6_5_m33920f447c5026df);
            local5_4_m33920f447c5026df.filter(arg1_m518aa518c82d71ed -> !arg1_m518aa518c82d71ed.equals(arg2_m33920f447c5026df))
               .forEach(arg2_m90c810e008e15703 -> copyBetweenDirs(arg2_m33920f447c5026df, local6_5_m33920f447c5026df, arg2_m90c810e008e15703));
            return Optional.of(local3_1_m33920f447c5026df);
         } catch (UncheckedIOException | IOException local4_15_m33920f447c5026df) {
            LOGGER.warn("Failed to copy datapacks to world {}", arg1_m33920f447c5026df, local4_15_m33920f447c5026df);
            local3_1_m33920f447c5026df.close();
         }
      } catch (UncheckedIOException | IOException local3_18_m33920f447c5026df) {
         LOGGER.warn("Failed to create access for {}", arg1_m33920f447c5026df, local3_18_m33920f447c5026df);
      }

      return Optional.empty();
   }

   @Override
   protected void renderMenuBackground(GuiGraphics arg0_md331fc7b7653f3d7) {
      arg0_md331fc7b7653f3d7.blit(RenderType::guiTextured, TAB_HEADER_BACKGROUND, 0, 0, 0.0F, 0.0F, this.width, this.layout.getHeaderHeight(), 16, 16);
      this.renderMenuBackground(arg0_md331fc7b7653f3d7, 0, this.layout.getHeaderHeight(), this.width, this.height);
   }

   public void openExperimentsScreen(WorldDataConfiguration arg0_m2375de851947ea95) {
      Pair<Path, PackRepository> local2_1_m2375de851947ea95 = this.getDataPackSelectionSettings(arg0_m2375de851947ea95);
      if (local2_1_m2375de851947ea95 != null) {
         this.minecraft
            .setScreen(
               new ExperimentsScreen(
                  this,
                  local2_1_m2375de851947ea95.getSecond(),
                  arg0_m6d71ea8e21a15138 -> this.tryApplyNewDataPacks(arg0_m6d71ea8e21a15138, false, this::openExperimentsScreen)
               )
            );
      }
   }

   private void tryApplyNewDataPacks(
      PackRepository arg0_ma1e4333bbecde700, boolean arg1_ma1e4333bbecde700, Consumer<WorldDataConfiguration> arg2_ma1e4333bbecde700
   ) {
      List<String> local4_1_ma1e4333bbecde700 = ImmutableList.copyOf(arg0_ma1e4333bbecde700.getSelectedIds());
      List<String> local5_2_ma1e4333bbecde700 = arg0_ma1e4333bbecde700.getAvailableIds()
         .stream()
         .filter(arg1_m0835ecb0aeb943e1 -> !local4_1_ma1e4333bbecde700.contains(arg1_m0835ecb0aeb943e1))
         .collect(ImmutableList.toImmutableList());
      WorldDataConfiguration local6_3_ma1e4333bbecde700 = new WorldDataConfiguration(
         new DataPackConfig(local4_1_ma1e4333bbecde700, local5_2_ma1e4333bbecde700), this.uiState.getSettings().dataConfiguration().enabledFeatures()
      );
      if (this.uiState.tryUpdateDataConfiguration(local6_3_ma1e4333bbecde700)) {
         this.minecraft.setScreen(this);
      } else {
         FeatureFlagSet local7_5_ma1e4333bbecde700 = arg0_ma1e4333bbecde700.getRequestedFeatureFlags();
         if (FeatureFlags.isExperimental(local7_5_ma1e4333bbecde700) && arg1_ma1e4333bbecde700) {
            this.minecraft.setScreen(new ConfirmExperimentalFeaturesScreen(arg0_ma1e4333bbecde700.getSelectedPacks(), arg3_m1eadfb1b5451c365 -> {
               if (arg3_m1eadfb1b5451c365) {
                  this.applyNewPackConfig(arg0_ma1e4333bbecde700, local6_3_ma1e4333bbecde700, arg2_ma1e4333bbecde700);
               } else {
                  arg2_ma1e4333bbecde700.accept(this.uiState.getSettings().dataConfiguration());
               }
            }));
         } else {
            this.applyNewPackConfig(arg0_ma1e4333bbecde700, local6_3_ma1e4333bbecde700, arg2_ma1e4333bbecde700);
         }
      }
   }

   private CreateWorldScreen(
      Minecraft arg0_m29f2752f81c5421e,
      @Nullable Screen arg1_m29f2752f81c5421e,
      WorldCreationContext arg2_m29f2752f81c5421e,
      Optional<ResourceKey<WorldPreset>> arg3_m29f2752f81c5421e,
      OptionalLong arg4_m29f2752f81c5421e,
      CreateWorldCallback arg5_m29f2752f81c5421e
   ) {
      super(Component.translatable("selectWorld.create"));
      this.lastScreen = arg1_m29f2752f81c5421e;
      this.packValidator = arg0_m29f2752f81c5421e.directoryValidator();
      this.createWorldCallback = arg5_m29f2752f81c5421e;
      this.uiState = new WorldCreationUiState(
         arg0_m29f2752f81c5421e.getLevelSource().getBaseDir(), arg2_m29f2752f81c5421e, arg3_m29f2752f81c5421e, arg4_m29f2752f81c5421e
      );
   }

   @Nullable
   public static Path createTempDataPackDirFromExistingWorld(Path arg0_m0ed09827b8da6c94, Minecraft arg1_m0ed09827b8da6c94) {
      MutableObject<Path> local2_1_m0ed09827b8da6c94 = new MutableObject<>();

      try (Stream<Path> local3_2_m0ed09827b8da6c94 = Files.walk(arg0_m0ed09827b8da6c94)) {
         local3_2_m0ed09827b8da6c94.filter(arg1_m7ce4e35ed73d3daa -> !arg1_m7ce4e35ed73d3daa.equals(arg0_m0ed09827b8da6c94))
            .forEach(arg2_m7fdcc47b4dc7cda3 -> {
               Path local3_1_m7fdcc47b4dc7cda3 = local2_1_m0ed09827b8da6c94.getValue();
               if (local3_1_m7fdcc47b4dc7cda3 == null) {
                  try {
                     local3_1_m7fdcc47b4dc7cda3 = Files.createTempDirectory("mcworld-");
                  } catch (IOException local4_5_m7fdcc47b4dc7cda3) {
                     LOGGER.warn("Failed to create temporary dir");
                     throw new UncheckedIOException(local4_5_m7fdcc47b4dc7cda3);
                  }

                  local2_1_m0ed09827b8da6c94.setValue(local3_1_m7fdcc47b4dc7cda3);
               }

               copyBetweenDirs(arg0_m0ed09827b8da6c94, local3_1_m7fdcc47b4dc7cda3, arg2_m7fdcc47b4dc7cda3);
            });
      } catch (UncheckedIOException | IOException local3_11_m0ed09827b8da6c94) {
         LOGGER.warn("Failed to copy datapacks from world {}", arg0_m0ed09827b8da6c94, local3_11_m0ed09827b8da6c94);
         SystemToast.onPackCopyFailure(arg1_m0ed09827b8da6c94, arg0_m0ed09827b8da6c94.toString());
         return null;
      }

      return local2_1_m0ed09827b8da6c94.getValue();
   }

   public void onCreate() {
      WorldCreationContext local1_1_m0e1d4397f61d4144 = this.uiState.getSettings();
      WorldDimensions.Complete local2_2_m0e1d4397f61d4144 = local1_1_m0e1d4397f61d4144.selectedDimensions()
         .bake(local1_1_m0e1d4397f61d4144.datapackDimensions());
      LayeredRegistryAccess<RegistryLayer> local3_3_m0e1d4397f61d4144 = local1_1_m0e1d4397f61d4144.worldgenRegistries()
         .replaceFrom(RegistryLayer.DIMENSIONS, local2_2_m0e1d4397f61d4144.dimensionsRegistryAccess());
      Lifecycle local4_6_m0e1d4397f61d4144 = FeatureFlags.isExperimental(local1_1_m0e1d4397f61d4144.dataConfiguration().enabledFeatures())
         ? Lifecycle.experimental()
         : Lifecycle.stable();
      Lifecycle local5_7_m0e1d4397f61d4144 = local3_3_m0e1d4397f61d4144.compositeAccess().allRegistriesLifecycle();
      Lifecycle local6_8_m0e1d4397f61d4144 = local5_7_m0e1d4397f61d4144.add(local4_6_m0e1d4397f61d4144);
      boolean local7_11_m0e1d4397f61d4144 = !this.recreated && local5_7_m0e1d4397f61d4144 == Lifecycle.stable();
      LevelSettings local8_14_m0e1d4397f61d4144 = this.createLevelSettings(
         local2_2_m0e1d4397f61d4144.specialWorldProperty() == PrimaryLevelData.SpecialWorldProperty.DEBUG
      );
      PrimaryLevelData local9_15_m0e1d4397f61d4144 = new PrimaryLevelData(
         local8_14_m0e1d4397f61d4144, this.uiState.getSettings().options(), local2_2_m0e1d4397f61d4144.specialWorldProperty(), local6_8_m0e1d4397f61d4144
      );
      WorldOpenFlows.confirmWorldCreation(
         this.minecraft,
         this,
         local6_8_m0e1d4397f61d4144,
         () -> this.createWorldAndCleanup(local3_3_m0e1d4397f61d4144, local9_15_m0e1d4397f61d4144),
         local7_11_m0e1d4397f61d4144
      );
   }

   private boolean createNewWorld(LayeredRegistryAccess<RegistryLayer> arg0_m6f8660a25fb8fab7, WorldData arg1_m6f8660a25fb8fab7) {
      String local3_1_m6f8660a25fb8fab7 = this.uiState.getTargetFolder();
      WorldCreationContext local4_2_m6f8660a25fb8fab7 = this.uiState.getSettings();
      queueLoadScreen(this.minecraft, PREPARING_WORLD_DATA);
      Optional<LevelStorageSource.LevelStorageAccess> local5_3_m6f8660a25fb8fab7 = createNewWorldDirectory(
         this.minecraft, local3_1_m6f8660a25fb8fab7, this.tempDataPackDir
      );
      if (local5_3_m6f8660a25fb8fab7.isEmpty()) {
         SystemToast.onPackCopyFailure(this.minecraft, local3_1_m6f8660a25fb8fab7);
         return false;
      } else {
         this.minecraft
            .createWorldOpenFlows()
            .createLevelFromExistingSettings(
               local5_3_m6f8660a25fb8fab7.get(), local4_2_m6f8660a25fb8fab7.dataPackResources(), arg0_m6f8660a25fb8fab7, arg1_m6f8660a25fb8fab7
            );
         return true;
      }
   }

   @Nullable
   private Path getOrCreateTempDataPackDir() {
      if (this.tempDataPackDir == null) {
         try {
            this.tempDataPackDir = Files.createTempDirectory("mcworld-");
         } catch (IOException local1_4_m86c7dc0eccb224a8) {
            LOGGER.warn("Failed to create temporary dir", local1_4_m86c7dc0eccb224a8);
            SystemToast.onPackCopyFailure(this.minecraft, this.uiState.getTargetFolder());
            this.popScreen();
         }
      }

      return this.tempDataPackDir;
   }

   public static void openFresh(Minecraft arg0_m5d09303aaea4a248, @Nullable Screen arg1_m5d09303aaea4a248, CreateWorldCallback arg2_m5d09303aaea4a248) {
      WorldCreationContextMapper local3_1_m5d09303aaea4a248 = (arg0_mdb6bc29c15f13a4e, arg1_mdb6bc29c15f13a4e, arg2_mdb6bc29c15f13a4e) -> new WorldCreationContext(
         arg2_mdb6bc29c15f13a4e.worldGenSettings(), arg1_mdb6bc29c15f13a4e, arg0_mdb6bc29c15f13a4e, arg2_mdb6bc29c15f13a4e.dataConfiguration()
      );
      Function<WorldLoader.DataLoadContext, WorldGenSettings> local4_2_m5d09303aaea4a248 = arg0_mbfa485fe5bdcf893 -> new WorldGenSettings(
         WorldOptions.defaultWithRandomSeed(), WorldPresets.createNormalWorldDimensions(arg0_mbfa485fe5bdcf893.datapackWorldgen())
      );
      openCreateWorldScreen(
         arg0_m5d09303aaea4a248, arg1_m5d09303aaea4a248, local4_2_m5d09303aaea4a248, local3_1_m5d09303aaea4a248, WorldPresets.NORMAL, arg2_m5d09303aaea4a248
      );
   }

   public WorldCreationUiState getUiState() {
      return this.uiState;
   }

   @OnlyIn(Dist.CLIENT)
   class GameTab extends GridLayoutTab {
      private static final Component TITLE = Component.translatable("createWorld.tab.game.title");
      private static final Component ALLOW_COMMANDS = Component.translatable("selectWorld.allowCommands");
      private final EditBox nameEdit;

      GameTab() {
         super(TITLE);
         GridLayout.RowHelper var2 = this.layout.rowSpacing(8).createRowHelper(1);
         LayoutSettings var3 = var2.newCellSettings();
         this.nameEdit = new EditBox(CreateWorldScreen.this.font, 208, 20, Component.translatable("selectWorld.enterName"));
         this.nameEdit.setValue(CreateWorldScreen.this.uiState.getName());
         this.nameEdit.setResponder(CreateWorldScreen.this.uiState::setName);
         CreateWorldScreen.this.uiState
            .addListener(
               var1x -> this.nameEdit
                  .setTooltip(
                     Tooltip.create(
                        Component.translatable("selectWorld.targetFolder", Component.literal(var1x.getTargetFolder()).withStyle(ChatFormatting.ITALIC))
                     )
                  )
            );
         CreateWorldScreen.this.setInitialFocus(this.nameEdit);
         var2.addChild(
            CommonLayouts.labeledElement(CreateWorldScreen.this.font, this.nameEdit, CreateWorldScreen.NAME_LABEL),
            var2.newCellSettings().alignHorizontallyCenter()
         );
         net.minecraft.client.gui.components.CycleButton<net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.SelectedGameMode> var4 = var2.addChild(
            CycleButton.<WorldCreationUiState.SelectedGameMode>builder(var0 -> var0.displayName)
               .withValues(
                  WorldCreationUiState.SelectedGameMode.SURVIVAL,
                  WorldCreationUiState.SelectedGameMode.HARDCORE,
                  WorldCreationUiState.SelectedGameMode.CREATIVE
               )
               .create(0, 0, 210, 20, CreateWorldScreen.GAME_MODEL_LABEL, (var1x, var2x) -> CreateWorldScreen.this.uiState.setGameMode(var2x)),
            var3
         );
         CreateWorldScreen.this.uiState.addListener(var1x -> {
            var4.setValue(var1x.getGameMode());
            var4.active = !var1x.isDebug();
            var4.setTooltip(Tooltip.create(var1x.getGameMode().getInfo()));
         });
         net.minecraft.client.gui.components.CycleButton<net.minecraft.world.Difficulty> var5 = var2.addChild(
            CycleButton.builder(Difficulty::getDisplayName)
               .withValues(Difficulty.values())
               .create(0, 0, 210, 20, Component.translatable("options.difficulty"), (var1x, var2x) -> CreateWorldScreen.this.uiState.setDifficulty(var2x)),
            var3
         );
         CreateWorldScreen.this.uiState.addListener(var2x -> {
            var5.setValue(CreateWorldScreen.this.uiState.getDifficulty());
            var5.active = !CreateWorldScreen.this.uiState.isHardcore();
            var5.setTooltip(Tooltip.create(CreateWorldScreen.this.uiState.getDifficulty().getInfo()));
         });
         net.minecraft.client.gui.components.CycleButton<java.lang.Boolean> var6 = var2.addChild(
            CycleButton.onOffBuilder()
               .withTooltip(var0 -> Tooltip.create(CreateWorldScreen.ALLOW_COMMANDS_INFO))
               .create(0, 0, 210, 20, ALLOW_COMMANDS, (var1x, var2x) -> CreateWorldScreen.this.uiState.setAllowCommands(var2x))
         );
         CreateWorldScreen.this.uiState.addListener(var2x -> {
            var6.setValue(CreateWorldScreen.this.uiState.isAllowCommands());
            var6.active = !CreateWorldScreen.this.uiState.isDebug() && !CreateWorldScreen.this.uiState.isHardcore();
         });
         if (!SharedConstants.getCurrentVersion().isStable()) {
            var2.addChild(
               Button.builder(
                     CreateWorldScreen.EXPERIMENTS_LABEL,
                     var1x -> CreateWorldScreen.this.openExperimentsScreen(CreateWorldScreen.this.uiState.getSettings().dataConfiguration())
                  )
                  .width(210)
                  .build()
            );
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   class MoreTab extends GridLayoutTab {
      private static final Component TITLE = Component.translatable("createWorld.tab.more.title");
      private static final Component GAME_RULES_LABEL = Component.translatable("selectWorld.gameRules");
      private static final Component DATA_PACKS_LABEL = Component.translatable("selectWorld.dataPacks");

      MoreTab() {
         super(TITLE);
         GridLayout.RowHelper var2 = this.layout.rowSpacing(8).createRowHelper(1);
         var2.addChild(Button.builder(GAME_RULES_LABEL, var1x -> this.openGameRulesScreen()).width(210).build());
         var2.addChild(
            Button.builder(
                  CreateWorldScreen.EXPERIMENTS_LABEL,
                  var1x -> CreateWorldScreen.this.openExperimentsScreen(CreateWorldScreen.this.uiState.getSettings().dataConfiguration())
               )
               .width(210)
               .build()
         );
         var2.addChild(
            Button.builder(
                  DATA_PACKS_LABEL,
                  var1x -> CreateWorldScreen.this.openDataPackSelectionScreen(CreateWorldScreen.this.uiState.getSettings().dataConfiguration())
               )
               .width(210)
               .build()
         );
      }

      private void openGameRulesScreen() {
         CreateWorldScreen.this.minecraft
            .setScreen(
               new EditGameRulesScreen(
                  CreateWorldScreen.this.uiState.getGameRules().copy(CreateWorldScreen.this.uiState.getSettings().dataConfiguration().enabledFeatures()),
                  var1 -> {
                     CreateWorldScreen.this.minecraft.setScreen(CreateWorldScreen.this);
                     var1.ifPresent(CreateWorldScreen.this.uiState::setGameRules);
                  }
               )
            );
      }
   }

   @OnlyIn(Dist.CLIENT)
   class WorldTab extends GridLayoutTab {
      private static final Component TITLE = Component.translatable("createWorld.tab.world.title");
      private static final Component AMPLIFIED_HELP_TEXT = Component.translatable("generator.minecraft.amplified.info");
      private static final Component GENERATE_STRUCTURES = Component.translatable("selectWorld.mapFeatures");
      private static final Component GENERATE_STRUCTURES_INFO = Component.translatable("selectWorld.mapFeatures.info");
      private static final Component BONUS_CHEST = Component.translatable("selectWorld.bonusItems");
      private static final Component SEED_LABEL = Component.translatable("selectWorld.enterSeed");
      static final Component SEED_EMPTY_HINT = Component.translatable("selectWorld.seedInfo").withStyle(ChatFormatting.DARK_GRAY);
      private static final int WORLD_TAB_WIDTH = 310;
      private final EditBox seedEdit;
      private final Button customizeTypeButton;

      private void openPresetEditor() {
         PresetEditor var1 = CreateWorldScreen.this.uiState.getPresetEditor();
         if (var1 != null) {
            CreateWorldScreen.this.minecraft.setScreen(var1.createEditScreen(CreateWorldScreen.this, CreateWorldScreen.this.uiState.getSettings()));
         }
      }

      private static MutableComponent createTypeButtonNarration(CycleButton<WorldCreationUiState.WorldTypeEntry> var0) {
         return ((WorldCreationUiState.WorldTypeEntry)var0.getValue()).isAmplified()
            ? CommonComponents.joinForNarration(var0.createDefaultNarrationMessage(), AMPLIFIED_HELP_TEXT)
            : var0.createDefaultNarrationMessage();
      }

      WorldTab() {
         super(TITLE);
         GridLayout.RowHelper var2 = this.layout.columnSpacing(10).rowSpacing(8).createRowHelper(2);
         net.minecraft.client.gui.components.CycleButton<net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.WorldTypeEntry> var3 = var2.addChild(
            CycleButton.builder(WorldCreationUiState.WorldTypeEntry::describePreset)
               .withValues(this.createWorldTypeValueSupplier())
               .withCustomNarration(CreateWorldScreen.WorldTab::createTypeButtonNarration)
               .create(0, 0, 150, 20, Component.translatable("selectWorld.mapType"), (var1x, var2x) -> CreateWorldScreen.this.uiState.setWorldType(var2x))
         );
         var3.setValue(CreateWorldScreen.this.uiState.getWorldType());
         CreateWorldScreen.this.uiState.addListener(var2x -> {
            WorldCreationUiState.WorldTypeEntry var3x = var2x.getWorldType();
            var3.setValue(var3x);
            if (var3x.isAmplified()) {
               var3.setTooltip(Tooltip.create(AMPLIFIED_HELP_TEXT));
            } else {
               var3.setTooltip(null);
            }

            var3.active = CreateWorldScreen.this.uiState.getWorldType().preset() != null;
         });
         this.customizeTypeButton = var2.addChild(Button.builder(Component.translatable("selectWorld.customizeType"), var1x -> this.openPresetEditor()).build());
         CreateWorldScreen.this.uiState.addListener(var1x -> this.customizeTypeButton.active = !var1x.isDebug() && var1x.getPresetEditor() != null);
         this.seedEdit = new EditBox(CreateWorldScreen.this.font, 308, 20, Component.translatable("selectWorld.enterSeed")) {
            @Override
            protected MutableComponent createNarrationMessage() {
               return super.createNarrationMessage().append(CommonComponents.NARRATION_SEPARATOR).append(CreateWorldScreen.WorldTab.SEED_EMPTY_HINT);
            }
         };
         this.seedEdit.setHint(SEED_EMPTY_HINT);
         this.seedEdit.setValue(CreateWorldScreen.this.uiState.getSeed());
         this.seedEdit.setResponder(var1x -> CreateWorldScreen.this.uiState.setSeed(this.seedEdit.getValue()));
         var2.addChild(CommonLayouts.labeledElement(CreateWorldScreen.this.font, this.seedEdit, SEED_LABEL), 2);
         SwitchGrid.Builder var4 = SwitchGrid.builder(310);
         var4.addSwitch(GENERATE_STRUCTURES, CreateWorldScreen.this.uiState::isGenerateStructures, CreateWorldScreen.this.uiState::setGenerateStructures)
            .withIsActiveCondition(() -> !CreateWorldScreen.this.uiState.isDebug())
            .withInfo(GENERATE_STRUCTURES_INFO);
         var4.addSwitch(BONUS_CHEST, CreateWorldScreen.this.uiState::isBonusChest, CreateWorldScreen.this.uiState::setBonusChest)
            .withIsActiveCondition(() -> !CreateWorldScreen.this.uiState.isHardcore() && !CreateWorldScreen.this.uiState.isDebug());
         SwitchGrid var5 = var4.build();
         var2.addChild(var5.layout(), 2);
         CreateWorldScreen.this.uiState.addListener(var1x -> var5.refreshStates());
      }

      private CycleButton.ValueListSupplier<WorldCreationUiState.WorldTypeEntry> createWorldTypeValueSupplier() {
         return new CycleButton.ValueListSupplier<WorldCreationUiState.WorldTypeEntry>() {
            @Override
            public List<WorldCreationUiState.WorldTypeEntry> getDefaultList() {
               return CreateWorldScreen.this.uiState.getNormalPresetList();
            }

            @Override
            public List<WorldCreationUiState.WorldTypeEntry> getSelectedList() {
               return CycleButton.DEFAULT_ALT_LIST_SELECTOR.getAsBoolean()
                  ? CreateWorldScreen.this.uiState.getAltPresetList()
                  : CreateWorldScreen.this.uiState.getNormalPresetList();
            }
         };
      }
   }
}

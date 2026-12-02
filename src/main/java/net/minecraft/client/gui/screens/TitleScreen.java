package net.minecraft.client.gui.screens;

import com.mojang.authlib.minecraft.BanDetails;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen;
import java.io.IOException;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import sg.MenuWorldManager;
import sg.MenuSnapshotTransition;
import sg.TitleMenuLayout;
import sg.UiRenderer;
import sg.ServerBrowserScreen;

@OnlyIn(Dist.CLIENT)
public class TitleScreen extends Screen {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component TITLE = Component.translatable(TitleScreen.TITLE_NARRATION_TRANSLATION_KEY);
   private static final Component COPYRIGHT_TEXT = Component.translatable(TitleScreen.CREDITS_TRANSLATION_KEY);
   private static final String DEMO_LEVEL_ID = "Demo_World";
   private static final float FADE_IN_TIME = 2000.0F;
   @Nullable
   private SplashRenderer splash;
   private Button resetDemoButton;
   @Nullable
   private RealmsNotificationsScreen realmsNotificationsScreen;
   private float panoramaFade = 1.0F;
   private boolean fading;
   private long fadeInStart;
   private final LogoRenderer logoRenderer;
   private static final String CREATE_TEST_WORLD_LABEL = "Create Test World";
   private static final String SINGLEPLAYER_TRANSLATION_KEY = "menu.singleplayer";
   private static final String MULTIPLAYER_TRANSLATION_KEY = "menu.multiplayer";
   private static final String REALMS_TRANSLATION_KEY = "menu.online";
   private static final String NAME_BANNED_TRANSLATION_KEY = "title.multiplayer.disabled.banned.name";
   private static final String TEMPORARY_BAN_TRANSLATION_KEY = "title.multiplayer.disabled.banned.temporary";
   private static final String PERMANENT_BAN_TRANSLATION_KEY = "title.multiplayer.disabled.banned.permanent";
   private static final String MULTIPLAYER_DISABLED_TRANSLATION_KEY = "title.multiplayer.disabled";
   private static final String PLAY_DEMO_TRANSLATION_KEY = "menu.playdemo";
   private static final String RESET_DEMO_TRANSLATION_KEY = "menu.resetdemo";
   private static final String DEMO_PRESENCE_LEVEL_ID = "Demo_World";
   private static final String DEMO_PRESENCE_FAILURE_LEVEL_ID = "Demo_World";
   private static final String DEMO_READ_FAILURE_MESSAGE = "Failed to read demo world data";
   private static final String DEMO_DELETE_LEVEL_ID = "Demo_World";
   private static final String DEMO_DELETE_FAILURE_LEVEL_ID = "Demo_World";
   private static final String DEMO_DELETE_FAILURE_MESSAGE = "Failed to delete demo world";
   private static final String DEMO_RESET_ACCESS_LEVEL_ID = "Demo_World";
   private static final String DEMO_DELETE_QUESTION_TRANSLATION_KEY = "selectWorld.deleteQuestion";
   private static final String DEMO_DELETE_WARNING_TRANSLATION_KEY = "selectWorld.deleteWarning";
   private static final String DEMO_DELETE_BUTTON_TRANSLATION_KEY = "selectWorld.deleteButton";
   private static final String DEMO_RESET_FAILURE_LEVEL_ID = "Demo_World";
   private static final String DEMO_ACCESS_FAILURE_MESSAGE = "Failed to access demo world";
   private static final String DEMO_OPEN_LEVEL_ID = "Demo_World";
   private static final String DEMO_CREATE_LEVEL_ID = "Demo_World";
   private static final String TITLE_NARRATION_TRANSLATION_KEY = "narrator.screen.title";
   private static final String CREDITS_TRANSLATION_KEY = "title.credits";

   private int createTestWorldButton(int arg0_m48f8c3c4a175d5bb, int arg1_m48f8c3c4a175d5bb) {
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         this.addRenderableWidget(
            Button.builder(Component.literal(CREATE_TEST_WORLD_LABEL), arg0_m24a9b46049aca69e -> CreateWorldScreen.testWorld(this.minecraft, this))
               .bounds(this.width / 2 - 100, arg0_m48f8c3c4a175d5bb += arg1_m48f8c3c4a175d5bb, 200, 20)
               .build()
         );
      }

      return arg0_m48f8c3c4a175d5bb;
   }

   public TitleScreen() {
      this(false);
   }

   @Override
   protected void init() {
      this.fading = false;
      this.panoramaFade = 1.0F;
      sg.TitleMenuLayout.restartContentEntrance();
      sg.TitleMenuLayout.addButtons(this, this.width, this.height, this::addRenderableWidget);
   }

   @Override
   protected void renderPanorama(GuiGraphics arg0_m7d57934a6cc9d77f, float arg1_m7d57934a6cc9d77f) {
   }

   public TitleScreen(boolean arg0_mc3ee02debe7ceb5d) {
      this(arg0_mc3ee02debe7ceb5d, null);
   }

   @Override
   public boolean mouseClicked(double arg0_mc1d9562093c8b500, double arg1_mc1d9562093c8b500, int arg2_mc1d9562093c8b500) {
      if (sg.MenuWorldManager.shouldCoverMenu()) {
         return false;
      } else {
         return super.mouseClicked(arg0_mc1d9562093c8b500, arg1_mc1d9562093c8b500, arg2_mc1d9562093c8b500)
            ? true
            : this.realmsNotificationsEnabled()
               && this.realmsNotificationsScreen.mouseClicked(arg0_mc1d9562093c8b500, arg1_mc1d9562093c8b500, arg2_mc1d9562093c8b500);
      }
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   private int createNormalMenuOptions(int arg0_m7242cb4a13d3d89f, int arg1_m7242cb4a13d3d89f) {
      this.addRenderableWidget(
         Button.builder(Component.translatable(SINGLEPLAYER_TRANSLATION_KEY), arg0_m0c6c211373a381af -> this.minecraft.setScreen(new SelectWorldScreen(this)))
            .bounds(this.width / 2 - 100, arg0_m7242cb4a13d3d89f, 200, 20)
            .build()
      );
      Component local3_1_m7242cb4a13d3d89f = this.getMultiplayerDisabledReason();
      boolean local4_4_m7242cb4a13d3d89f = local3_1_m7242cb4a13d3d89f == null;
      Tooltip local5_7_m7242cb4a13d3d89f = local3_1_m7242cb4a13d3d89f != null ? Tooltip.create(local3_1_m7242cb4a13d3d89f) : null;
      int local6_8_m7242cb4a13d3d89f;
      this.addRenderableWidget(
            Button.builder(Component.translatable(MULTIPLAYER_TRANSLATION_KEY), arg0_m9cd123ebf0fa93e6 -> {
                  Screen local2_3_m9cd123ebf0fa93e6 = this.minecraft.options.skipMultiplayerWarning ? new sg.ServerBrowserScreen(this) : new SafetyScreen(this);
                  this.minecraft.setScreen(local2_3_m9cd123ebf0fa93e6);
               })
               .bounds(this.width / 2 - 100, local6_8_m7242cb4a13d3d89f = arg0_m7242cb4a13d3d89f + arg1_m7242cb4a13d3d89f, 200, 20)
               .tooltip(local5_7_m7242cb4a13d3d89f)
               .build()
         )
         .active = local4_4_m7242cb4a13d3d89f;
      this.addRenderableWidget(
            Button.builder(Component.translatable(REALMS_TRANSLATION_KEY), arg0_m21399b17580cbddf -> this.minecraft.setScreen(new RealmsMainScreen(this)))
               .bounds(this.width / 2 - 100, arg0_m7242cb4a13d3d89f = local6_8_m7242cb4a13d3d89f + arg1_m7242cb4a13d3d89f, 200, 20)
               .tooltip(local5_7_m7242cb4a13d3d89f)
               .build()
         )
         .active = local4_4_m7242cb4a13d3d89f;
      return arg0_m7242cb4a13d3d89f;
   }

   @Override
   public void render(GuiGraphics arg0_m0e76c5c0eae72935, int arg1_m0e76c5c0eae72935, int arg2_m0e76c5c0eae72935, float arg3_m0e76c5c0eae72935) {
      if (sg.MenuWorldManager.shouldCoverMenu()) {
         sg.TitleMenuLayout.restartScreenEntrance(this);
      } else {
         sg.UiRenderer.beginGuiFrame(arg0_m0e76c5c0eae72935);
         sg.UiRenderer.setGlobalAlpha(sg.MenuSnapshotTransition.contentAlpha());
         sg.TitleMenuLayout.renderBackdrop(arg0_m0e76c5c0eae72935, this.width, this.height);
         sg.TitleMenuLayout.renderContent(arg0_m0e76c5c0eae72935, this.width, this.height, arg1_m0e76c5c0eae72935, arg2_m0e76c5c0eae72935);
         super.render(arg0_m0e76c5c0eae72935, arg1_m0e76c5c0eae72935, arg2_m0e76c5c0eae72935, arg3_m0e76c5c0eae72935);
         sg.UiRenderer.renderGuiBatches(arg0_m0e76c5c0eae72935);
         sg.UiRenderer.setGlobalAlpha(1.0F);
      }
   }

   private void fadeWidgets(float arg0_ma95b78acb43ccbb5) {
      for (GuiEventListener local3_2_ma95b78acb43ccbb5 : this.children()) {
         if (local3_2_ma95b78acb43ccbb5 instanceof AbstractWidget local4_3_ma95b78acb43ccbb5) {
            local4_3_ma95b78acb43ccbb5.setAlpha(arg0_ma95b78acb43ccbb5);
         }
      }
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void removed() {
      if (this.realmsNotificationsScreen != null) {
         this.realmsNotificationsScreen.removed();
      }
   }

   @Override
   public void added() {
      super.added();
      if (this.realmsNotificationsScreen != null) {
         this.realmsNotificationsScreen.added();
      }
   }

   public TitleScreen(boolean arg0_mf01b8072a7bd9cba, @Nullable LogoRenderer arg1_mf01b8072a7bd9cba) {
      super(TITLE);
      this.fading = arg0_mf01b8072a7bd9cba;
      this.logoRenderer = Objects.requireNonNullElseGet(arg1_mf01b8072a7bd9cba, () -> new LogoRenderer(false));
   }

   private int createDemoMenuOptions(int arg0_m9f90c4298edd13b7, int arg1_m9f90c4298edd13b7) {
      boolean local3_1_m9f90c4298edd13b7 = this.checkDemoWorldPresence();
      this.addRenderableWidget(
         Button.builder(
               Component.translatable(PLAY_DEMO_TRANSLATION_KEY),
               arg1_m725053c3f02a72fe -> {
                  if (local3_1_m9f90c4298edd13b7) {
                     this.minecraft.createWorldOpenFlows().openWorld(DEMO_OPEN_LEVEL_ID, () -> this.minecraft.setScreen(this));
                  } else {
                     this.minecraft
                        .createWorldOpenFlows()
                        .createFreshLevel(DEMO_CREATE_LEVEL_ID, MinecraftServer.DEMO_SETTINGS, WorldOptions.DEMO_OPTIONS, WorldPresets::createNormalWorldDimensions, this);
                  }
               }
            )
            .bounds(this.width / 2 - 100, arg0_m9f90c4298edd13b7, 200, 20)
            .build()
      );
      int local4_2_m9f90c4298edd13b7;
      this.resetDemoButton = this.addRenderableWidget(
         Button.builder(
               Component.translatable(RESET_DEMO_TRANSLATION_KEY),
               arg0_mb7a38d53799881c7 -> {
                  LevelStorageSource local2_1_mb7a38d53799881c7 = this.minecraft.getLevelSource();

                  try (LevelStorageSource.LevelStorageAccess local3_2_mb7a38d53799881c7 = local2_1_mb7a38d53799881c7.createAccess(DEMO_RESET_ACCESS_LEVEL_ID)) {
                     if (local3_2_mb7a38d53799881c7.hasWorldData()) {
                        this.minecraft
                           .setScreen(
                              new ConfirmScreen(
                                 this::confirmDemo,
                                 Component.translatable(DEMO_DELETE_QUESTION_TRANSLATION_KEY),
                                 Component.translatable(DEMO_DELETE_WARNING_TRANSLATION_KEY, MinecraftServer.DEMO_SETTINGS.levelName()),
                                 Component.translatable(DEMO_DELETE_BUTTON_TRANSLATION_KEY),
                                 CommonComponents.GUI_CANCEL
                              )
                           );
                     }
                  } catch (IOException local3_11_mb7a38d53799881c7) {
                     SystemToast.onWorldAccessFailure(this.minecraft, DEMO_RESET_FAILURE_LEVEL_ID);
                     LOGGER.warn(DEMO_ACCESS_FAILURE_MESSAGE, local3_11_mb7a38d53799881c7);
                  }
               }
            )
            .bounds(this.width / 2 - 100, local4_2_m9f90c4298edd13b7 = arg0_m9f90c4298edd13b7 + arg1_m9f90c4298edd13b7, 200, 20)
            .build()
      );
      this.resetDemoButton.active = local3_1_m9f90c4298edd13b7;
      return local4_2_m9f90c4298edd13b7;
   }

   private void confirmDemo(boolean arg0_md468a4b3c1cbff83) {
      if (arg0_md468a4b3c1cbff83) {
         try (LevelStorageSource.LevelStorageAccess local2_2_md468a4b3c1cbff83 = this.minecraft.getLevelSource().createAccess(DEMO_DELETE_LEVEL_ID)) {
            local2_2_md468a4b3c1cbff83.deleteLevel();
         } catch (IOException local2_11_md468a4b3c1cbff83) {
            SystemToast.onWorldDeleteFailure(this.minecraft, DEMO_DELETE_FAILURE_LEVEL_ID);
            LOGGER.warn(DEMO_DELETE_FAILURE_MESSAGE, local2_11_md468a4b3c1cbff83);
         }
      }

      this.minecraft.setScreen(this);
   }

   @Nullable
   private Component getMultiplayerDisabledReason() {
      if (this.minecraft.allowsMultiplayer()) {
         return null;
      } else if (this.minecraft.isNameBanned()) {
         return Component.translatable(NAME_BANNED_TRANSLATION_KEY);
      } else {
         BanDetails local1_3_mac94be03cc1e6d60 = this.minecraft.multiplayerBan();
         if (local1_3_mac94be03cc1e6d60 != null) {
            return local1_3_mac94be03cc1e6d60.expires() != null ? Component.translatable(TEMPORARY_BAN_TRANSLATION_KEY) : Component.translatable(PERMANENT_BAN_TRANSLATION_KEY);
         } else {
            return Component.translatable(MULTIPLAYER_DISABLED_TRANSLATION_KEY);
         }
      }
   }

   private boolean realmsNotificationsEnabled() {
      return this.realmsNotificationsScreen != null;
   }

   private boolean checkDemoWorldPresence() {
      try (LevelStorageSource.LevelStorageAccess local2_1_m007e18780baf1d59 = this.minecraft.getLevelSource().createAccess(DEMO_PRESENCE_LEVEL_ID)) {
         return local2_1_m007e18780baf1d59.hasWorldData();
      } catch (IOException local1_11_m007e18780baf1d59) {
         SystemToast.onWorldAccessFailure(this.minecraft, DEMO_PRESENCE_FAILURE_LEVEL_ID);
         LOGGER.warn(DEMO_READ_FAILURE_MESSAGE, local1_11_m007e18780baf1d59);
         return false;
      }
   }

   @Override
   public void tick() {
      if (this.realmsNotificationsEnabled()) {
         this.realmsNotificationsScreen.tick();
      }
   }

   @Override
   public void renderBackground(GuiGraphics arg0_mfeda14fbe7e3c2f8, int arg1_mfeda14fbe7e3c2f8, int arg2_mfeda14fbe7e3c2f8, float arg3_mfeda14fbe7e3c2f8) {
   }

   public static void registerTextures(TextureManager arg0_mea9a05d238002ae9) {
      arg0_mea9a05d238002ae9.registerForNextReload(LogoRenderer.MINECRAFT_LOGO);
      arg0_mea9a05d238002ae9.registerForNextReload(LogoRenderer.MINECRAFT_EDITION);
      arg0_mea9a05d238002ae9.registerForNextReload(PanoramaRenderer.PANORAMA_OVERLAY);
      CUBE_MAP.registerTextures(arg0_mea9a05d238002ae9);
   }
}

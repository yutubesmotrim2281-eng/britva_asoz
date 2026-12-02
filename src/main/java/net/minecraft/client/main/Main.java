package net.minecraft.client.main;

import britva.client.BritvaClient;
import britva.client.event.impl.ClientShutdownEvent;
import com.google.common.base.Stopwatch;
import com.google.common.base.Ticker;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.properties.PropertyMap.Serializer;
import com.mojang.blaze3d.platform.DisplayData;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.jtracy.TracyClient;
import com.mojang.logging.LogUtils;
import com.mojang.util.UndashedUuid;
import java.io.File;
import java.net.Authenticator;
import java.net.InetSocketAddress;
import java.net.PasswordAuthentication;
import java.net.Proxy;
import java.net.Proxy.Type;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import joptsimple.ArgumentAcceptingOptionSpec;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpec;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.ClientBootstrap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.telemetry.TelemetryProperty;
import net.minecraft.client.telemetry.events.GameLoadTimesEvent;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.profiling.jfr.Environment;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.StringEscapeUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import com.mojang.blaze3d.TracyBootstrap;
import net.minecraft.DefaultUncaughtExceptionHandler;
import com.mojang.blaze3d.vertex.BufferUploader;
import net.minecraft.obfuscate.DontObfuscate;

@OnlyIn(Dist.CLIENT)
public class Main {
   private static final String OPTION_DEMO = "demo";
   private static final String OPTION_DISABLE_MULTIPLAYER = "disableMultiplayer";
   private static final String OPTION_DISABLE_CHAT = "disableChat";
   private static final String OPTION_FULLSCREEN = "fullscreen";
   private static final String OPTION_CHECK_GL_ERRORS = "checkGlErrors";
   private static final String OPTION_JFR_PROFILE = "jfrProfile";
   private static final String OPTION_TRACY = "tracy";
   private static final String OPTION_TRACY_NO_IMAGES = "tracyNoImages";
   private static final String OPTION_QUICK_PLAY_PATH = "quickPlayPath";
   private static final String OPTION_QUICK_PLAY_SINGLEPLAYER = "quickPlaySingleplayer";
   private static final String OPTION_QUICK_PLAY_MULTIPLAYER = "quickPlayMultiplayer";
   private static final String OPTION_QUICK_PLAY_REALMS = "quickPlayRealms";
   private static final String OPTION_GAME_DIRECTORY = "gameDir";
   private static final String DEFAULT_GAME_DIRECTORY = ".";
   private static final String OPTION_ASSETS_DIRECTORY = "assetsDir";
   private static final String OPTION_RESOURCE_PACK_DIRECTORY = "resourcePackDir";
   private static final String OPTION_PROXY_HOST = "proxyHost";
   private static final String OPTION_PROXY_PORT = "proxyPort";
   private static final String DEFAULT_PROXY_PORT = "8080";
   private static final String OPTION_PROXY_USER = "proxyUser";
   private static final String OPTION_PROXY_PASSWORD = "proxyPass";
   private static final String OPTION_USERNAME = "username";
   private static final long DEFAULT_USERNAME_SUFFIX_MODULUS = 1000L;
   private static final String OPTION_UUID = "uuid";
   private static final String OPTION_XUID = "xuid";
   private static final String OPTION_CLIENT_ID = "clientId";
   private static final String OPTION_ACCESS_TOKEN = "accessToken";
   private static final String OPTION_VERSION = "version";
   private static final String OPTION_WIDTH = "width";
   private static final String OPTION_HEIGHT = "height";
   private static final String OPTION_FULLSCREEN_WIDTH = "fullscreenWidth";
   private static final String OPTION_FULLSCREEN_HEIGHT = "fullscreenHeight";
   private static final String OPTION_USER_PROPERTIES = "userProperties";
   private static final String DEFAULT_USER_PROPERTIES = "{}";
   private static final String OPTION_PROFILE_PROPERTIES = "profileProperties";
   private static final String DEFAULT_PROFILE_PROPERTIES = "{}";
   private static final String OPTION_ASSET_INDEX = "assetIndex";
   private static final String OPTION_USER_TYPE = "userType";
   private static final String DEFAULT_USER_TYPE = "legacy";
   private static final String OPTION_VERSION_TYPE = "versionType";
   private static final String DEFAULT_VERSION_TYPE = "release";
   private static final String PRE_BOOTSTRAP_STAGE = "Pre-bootstrap";
   private static final String BOOTSTRAP_STAGE = "Bootstrap";
   private static final String ARGUMENT_PARSING_STAGE = "Argument parsing";
   private static final String IGNORED_ARGUMENTS_MESSAGE = "Completely ignored arguments: {}";
   private static final String UNRECOGNIZED_USER_TYPE_MESSAGE = "Unrecognized user type: {}";
   private static final String FULLSCREEN_FLAG = "fullscreen";
   private static final String DEMO_FLAG = "demo";
   private static final String DISABLE_MULTIPLAYER_FLAG = "disableMultiplayer";
   private static final String DISABLE_CHAT_FLAG = "disableChat";
   private static final String DEFAULT_ASSETS_SUBDIRECTORY = "assets/";
   private static final String DEFAULT_RESOURCE_PACK_SUBDIRECTORY = "resourcepacks/";
   private static final String PRE_WINDOW_CRASH_CATEGORY = "Initialization";
   private static final String RENDER_THREAD_NAME = "Render thread";
   private static final String WINDOW_CREATION_FAILURE_MESSAGE = "Failed to create window: ";
   private static final String GAME_INITIALIZATION_CRASH_TITLE = "Initializing game";
   private static final String GAME_INITIALIZATION_CRASH_CATEGORY = "Initialization";
   private static final String SHUTDOWN_THREAD_NAME = "Client Shutdown Thread";
   private static final String INVALID_UUID_MESSAGE = "Invalid UUID: '{}";
   private static final String AWT_HEADLESS_PROPERTY = "java.awt.headless";
   private static final String AWT_HEADLESS_VALUE = "true";
   private static final String NOT_NULL_RETURN_MESSAGE_TEMPLATE = "@NotNull method %s.%s must not return null";
   private static final String NOT_NULL_RETURN_OWNER_NAME = "net/minecraft/client/main/Main";
   private static final String NOT_NULL_RETURN_METHOD_NAME = "shootdown";

   @net.minecraft.obfuscate.DontObfuscate
   public static void main(String[] arguments) {
      OptionParser optionParser = new OptionParser();
      optionParser.allowsUnrecognizedOptions();
      optionParser.accepts(OPTION_DEMO);
      optionParser.accepts(OPTION_DISABLE_MULTIPLAYER);
      optionParser.accepts(OPTION_DISABLE_CHAT);
      optionParser.accepts(OPTION_FULLSCREEN);
      optionParser.accepts(OPTION_CHECK_GL_ERRORS);
      OptionSpec<Void> jfrProfileOption = optionParser.accepts(OPTION_JFR_PROFILE);
      OptionSpec<Void> tracyOption = optionParser.accepts(OPTION_TRACY);
      OptionSpec<Void> tracyNoImagesOption = optionParser.accepts(OPTION_TRACY_NO_IMAGES);
      OptionSpec<String> quickPlayPathOption = optionParser.accepts(OPTION_QUICK_PLAY_PATH).withRequiredArg();
      OptionSpec<String> quickPlaySingleplayerOption = optionParser.accepts(OPTION_QUICK_PLAY_SINGLEPLAYER).withRequiredArg();
      OptionSpec<String> quickPlayMultiplayerOption = optionParser.accepts(OPTION_QUICK_PLAY_MULTIPLAYER).withRequiredArg();
      OptionSpec<String> quickPlayRealmsOption = optionParser.accepts(OPTION_QUICK_PLAY_REALMS).withRequiredArg();
      OptionSpec<File> gameDirectoryOption = optionParser.accepts(OPTION_GAME_DIRECTORY).withRequiredArg().ofType(File.class).defaultsTo(new File(DEFAULT_GAME_DIRECTORY));
      OptionSpec<File> assetsDirectoryOption = optionParser.accepts(OPTION_ASSETS_DIRECTORY).withRequiredArg().ofType(File.class);
      OptionSpec<File> resourcePackDirectoryOption = optionParser.accepts(OPTION_RESOURCE_PACK_DIRECTORY).withRequiredArg().ofType(File.class);
      OptionSpec<String> proxyHostOption = optionParser.accepts(OPTION_PROXY_HOST).withRequiredArg();
      OptionSpec<Integer> proxyPortOption = optionParser.accepts(OPTION_PROXY_PORT).withRequiredArg().defaultsTo(DEFAULT_PROXY_PORT).ofType(Integer.class);
      OptionSpec<String> proxyUserOption = optionParser.accepts(OPTION_PROXY_USER).withRequiredArg();
      OptionSpec<String> proxyPasswordOption = optionParser.accepts(OPTION_PROXY_PASSWORD).withRequiredArg();
      OptionSpec<String> usernameOption = optionParser.accepts(OPTION_USERNAME)
         .withRequiredArg()
         .defaultsTo("Player" + System.currentTimeMillis() % DEFAULT_USERNAME_SUFFIX_MODULUS);
      OptionSpec<String> uuidOption = optionParser.accepts(OPTION_UUID).withRequiredArg();
      OptionSpec<String> xuidOption = optionParser.accepts(OPTION_XUID).withOptionalArg().defaultsTo("");
      OptionSpec<String> clientIdOption = optionParser.accepts(OPTION_CLIENT_ID).withOptionalArg().defaultsTo("");
      OptionSpec<String> accessTokenOption = optionParser.accepts(OPTION_ACCESS_TOKEN).withRequiredArg().required();
      OptionSpec<String> versionOption = optionParser.accepts(OPTION_VERSION).withRequiredArg().required();
      OptionSpec<Integer> widthOption = optionParser.accepts(OPTION_WIDTH).withRequiredArg().ofType(Integer.class).defaultsTo(854);
      OptionSpec<Integer> heightOption = optionParser.accepts(OPTION_HEIGHT).withRequiredArg().ofType(Integer.class).defaultsTo(480);
      OptionSpec<Integer> fullscreenWidthOption = optionParser.accepts(OPTION_FULLSCREEN_WIDTH).withRequiredArg().ofType(Integer.class);
      OptionSpec<Integer> fullscreenHeightOption = optionParser.accepts(OPTION_FULLSCREEN_HEIGHT).withRequiredArg().ofType(Integer.class);
      OptionSpec<String> userPropertiesOption = optionParser.accepts(OPTION_USER_PROPERTIES).withRequiredArg().defaultsTo(DEFAULT_USER_PROPERTIES);
      OptionSpec<String> profilePropertiesOption = optionParser.accepts(OPTION_PROFILE_PROPERTIES).withRequiredArg().defaultsTo(DEFAULT_PROFILE_PROPERTIES);
      OptionSpec<String> assetIndexOption = optionParser.accepts(OPTION_ASSET_INDEX).withRequiredArg();
      OptionSpec<String> userTypeOption = optionParser.accepts(OPTION_USER_TYPE).withRequiredArg().defaultsTo(DEFAULT_USER_TYPE);
      OptionSpec<String> versionTypeOption = optionParser.accepts(OPTION_VERSION_TYPE).withRequiredArg().defaultsTo(DEFAULT_VERSION_TYPE);
      OptionSpec<String> nonOptionArguments = optionParser.nonOptions();
      OptionSet options = optionParser.parse(arguments);
      File gameDirectory = parseArgument(options, gameDirectoryOption);
      String launchVersion = parseArgument(options, versionOption);
      String initializationStage = PRE_BOOTSTRAP_STAGE;

      Logger logger;
      GameConfig gameConfig;
      try {
         if (options.has(jfrProfileOption)) {
            JvmProfiler.INSTANCE.start(Environment.CLIENT);
         }

         if (options.has(tracyOption)) {
            com.mojang.blaze3d.TracyBootstrap.setup();
         }

         Stopwatch totalLoadStopwatch = Stopwatch.createStarted(Ticker.systemTicker());
         Stopwatch preWindowStopwatch = Stopwatch.createStarted(Ticker.systemTicker());
         GameLoadTimesEvent.INSTANCE.beginStep(TelemetryProperty.LOAD_TIME_TOTAL_TIME_MS, totalLoadStopwatch);
         GameLoadTimesEvent.INSTANCE.beginStep(TelemetryProperty.LOAD_TIME_PRE_WINDOW_MS, preWindowStopwatch);
         SharedConstants.tryDetectVersion();
         TracyClient.reportAppInfo("Minecraft Java Edition " + SharedConstants.getCurrentVersion().getName());
         CompletableFuture<?> dataFixerOptimization = DataFixers.optimize(DataFixTypes.TYPES_FOR_LEVEL_LIST);
         CrashReport.preload();
         logger = LogUtils.getLogger();
         initializationStage = BOOTSTRAP_STAGE;
         Bootstrap.bootStrap();
         ClientBootstrap.bootstrap();
         GameLoadTimesEvent.INSTANCE.setBootstrapTime(Bootstrap.bootstrapDuration.get());
         Bootstrap.validate();
         initializationStage = ARGUMENT_PARSING_STAGE;
         List<String> ignoredArguments = options.valuesOf(nonOptionArguments);
         if (!ignoredArguments.isEmpty()) {
            logger.info(IGNORED_ARGUMENTS_MESSAGE, ignoredArguments);
         }

         String userTypeName = userTypeOption.value(options);
         User.Type userType = User.Type.byName(userTypeName);
         if (userType == null) {
            logger.warn(UNRECOGNIZED_USER_TYPE_MESSAGE, userTypeName);
         }

         String proxyHost = parseArgument(options, proxyHostOption);
         Proxy proxy = Proxy.NO_PROXY;
         if (proxyHost != null) {
            try {
               proxy = new Proxy(
                  Type.SOCKS, new InetSocketAddress(proxyHost, parseArgument(options, proxyPortOption))
               );
            } catch (Exception proxyInitializationFailure) {
            }
         }

         final String proxyUser = parseArgument(options, proxyUserOption);
         final String proxyPassword = parseArgument(options, proxyPasswordOption);
         if (!proxy.equals(Proxy.NO_PROXY)
            && stringHasValue(proxyUser)
            && stringHasValue(proxyPassword)) {
            Authenticator.setDefault(new Authenticator() {
               @Override
               protected PasswordAuthentication getPasswordAuthentication() {
                  return new PasswordAuthentication(proxyUser, proxyPassword.toCharArray());
               }
            });
         }

         int width = parseArgument(options, widthOption);
         int height = parseArgument(options, heightOption);
         OptionalInt fullscreenWidth = ofNullable(parseArgument(options, fullscreenWidthOption));
         OptionalInt fullscreenHeight = ofNullable(parseArgument(options, fullscreenHeightOption));
         boolean fullscreen = options.has(FULLSCREEN_FLAG);
         boolean demo = options.has(DEMO_FLAG);
         boolean disableMultiplayer = options.has(DISABLE_MULTIPLAYER_FLAG);
         boolean disableChat = options.has(DISABLE_CHAT_FLAG);
         boolean tracyImagesEnabled = !options.has(tracyNoImagesOption);
         Gson propertyGson = new GsonBuilder().registerTypeAdapter(PropertyMap.class, new Serializer()).create();
         PropertyMap userProperties = GsonHelper.fromJson(
            propertyGson, parseArgument(options, userPropertiesOption), PropertyMap.class
         );
         PropertyMap profileProperties = GsonHelper.fromJson(
            propertyGson, parseArgument(options, profilePropertiesOption), PropertyMap.class
         );
         String versionType = parseArgument(options, versionTypeOption);
         File assetsDirectory = options.has(assetsDirectoryOption)
            ? parseArgument(options, assetsDirectoryOption)
            : new File(gameDirectory, DEFAULT_ASSETS_SUBDIRECTORY);
         File resourcePackDirectory = options.has(resourcePackDirectoryOption)
            ? parseArgument(options, resourcePackDirectoryOption)
            : new File(gameDirectory, DEFAULT_RESOURCE_PACK_SUBDIRECTORY);
         UUID uuid = hasValidUuid(uuidOption, options, logger)
            ? UndashedUuid.fromStringLenient(uuidOption.value(options))
            : UUIDUtil.createOfflinePlayerUUID(usernameOption.value(options));
         String assetIndex = options.has(assetIndexOption)
            ? assetIndexOption.value(options)
            : null;
         String xuid = options.valueOf(xuidOption);
         String clientId = options.valueOf(clientIdOption);
         String quickPlayPath = parseArgument(options, quickPlayPathOption);
         String quickPlaySingleplayer = unescapeJavaArgument(parseArgument(options, quickPlaySingleplayerOption));
         String quickPlayMultiplayer = unescapeJavaArgument(parseArgument(options, quickPlayMultiplayerOption));
         String quickPlayRealms = unescapeJavaArgument(parseArgument(options, quickPlayRealmsOption));
         User user = new User(
            usernameOption.value(options),
            uuid,
            accessTokenOption.value(options),
            emptyStringToEmptyOptional(xuid),
            emptyStringToEmptyOptional(clientId),
            userType
         );
         gameConfig = new GameConfig(
            new GameConfig.UserData(user, userProperties, profileProperties, proxy),
            new DisplayData(
               width,
               height,
               fullscreenWidth,
               fullscreenHeight,
               fullscreen
            ),
            new GameConfig.FolderData(gameDirectory, resourcePackDirectory, assetsDirectory, assetIndex),
            new GameConfig.GameData(
               demo,
               launchVersion,
               versionType,
               disableMultiplayer,
               disableChat,
               tracyImagesEnabled
            ),
            new GameConfig.QuickPlayData(quickPlayPath, quickPlaySingleplayer, quickPlayMultiplayer, quickPlayRealms)
         );
         Util.startTimerHackThread();
         dataFixerOptimization.join();
      } catch (Throwable preWindowInitializationFailure) {
         CrashReport preWindowCrashReport = CrashReport.forThrowable(preWindowInitializationFailure, initializationStage);
         CrashReportCategory preWindowCrashCategory = preWindowCrashReport.addCategory(PRE_WINDOW_CRASH_CATEGORY);
         NativeModuleLister.addCrashSection(preWindowCrashCategory);
         Minecraft.fillReport(null, null, launchVersion, null, preWindowCrashReport);
         Minecraft.crash(null, gameDirectory, preWindowCrashReport);
         return;
      }

      Thread shutdownThread = shootdown(logger);
      Runtime.getRuntime().addShutdownHook(shutdownThread);
      Minecraft minecraft = null;

      try {
         Thread.currentThread().setName(RENDER_THREAD_NAME);
         RenderSystem.initRenderThread();
         RenderSystem.beginInitialization();
         minecraft = new Minecraft(gameConfig);
         RenderSystem.finishInitialization();
      } catch (SilentInitException windowInitializationFailure) {
         Util.shutdownExecutors();
         logger.warn(WINDOW_CREATION_FAILURE_MESSAGE, windowInitializationFailure);
         return;
      } catch (Throwable gameInitializationFailure) {
         CrashReport gameInitializationCrashReport = CrashReport.forThrowable(gameInitializationFailure, GAME_INITIALIZATION_CRASH_TITLE);
         CrashReportCategory gameInitializationCrashCategory = gameInitializationCrashReport.addCategory(GAME_INITIALIZATION_CRASH_CATEGORY);
         NativeModuleLister.addCrashSection(gameInitializationCrashCategory);
         Minecraft.fillReport(minecraft, null, gameConfig.game.launchVersion, null, gameInitializationCrashReport);
         Minecraft.crash(minecraft, gameConfig.location.gameDirectory, gameInitializationCrashReport);
         return;
      }

      Minecraft runningMinecraft = minecraft;
      minecraft.run();
      com.mojang.blaze3d.vertex.BufferUploader.reset();

      try {
         runningMinecraft.stop();
      } finally {
         minecraft.destroy();
      }
   }

   private static OptionalInt ofNullable(@Nullable Integer value) {
      return value != null ? OptionalInt.of(value) : OptionalInt.empty();
   }

   @NotNull
   private static Thread shootdown(Logger logger) {
      Thread shutdownThread = new Thread(SHUTDOWN_THREAD_NAME) {
         @Override
         public void run() {
            BritvaClient.getInstance().getEventBus().post(new ClientShutdownEvent());
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft != null) {
               IntegratedServer integratedServer = minecraft.getSingleplayerServer();
               if (integratedServer != null) {
                  integratedServer.halt(true);
               }
            }
         }
      };
      shutdownThread.setUncaughtExceptionHandler(new net.minecraft.DefaultUncaughtExceptionHandler(logger));
      return shutdownThread;
   }

   private static boolean stringHasValue(@Nullable String value) {
      return value != null && !value.isEmpty();
   }

   static {
      System.setProperty(AWT_HEADLESS_PROPERTY, AWT_HEADLESS_VALUE);
   }

   private static Optional<String> emptyStringToEmptyOptional(String value) {
      return value.isEmpty() ? Optional.empty() : Optional.of(value);
   }

   @Nullable
   private static String unescapeJavaArgument(@Nullable String argument) {
      return argument == null ? null : StringEscapeUtils.unescapeJava(argument);
   }

   private static boolean isUuidValid(OptionSpec<String> uuidOption, OptionSet options, Logger logger) {
      try {
         UndashedUuid.fromStringLenient(uuidOption.value(options));
         return true;
      } catch (IllegalArgumentException invalidUuid) {
         logger.warn(INVALID_UUID_MESSAGE, uuidOption.value(options));
         return false;
      }
   }

   private static boolean hasValidUuid(OptionSpec<String> uuidOption, OptionSet options, Logger logger) {
      return options.has(uuidOption) && isUuidValid(uuidOption, options, logger);
   }

   @Nullable
   private static <T> T parseArgument(OptionSet options, OptionSpec<T> option) {
      try {
         return options.valueOf(option);
      } catch (Throwable argumentFailure) {
         if (option instanceof ArgumentAcceptingOptionSpec<T> argumentOption) {
            List<T> defaultValues = argumentOption.defaultValues();
            if (!defaultValues.isEmpty()) {
               return defaultValues.get(0);
            }
         }

         throw argumentFailure;
      }
   }
}

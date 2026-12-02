package net.minecraft.client;

import com.google.common.base.Charsets;
import com.google.common.base.MoreObjects;
import com.google.common.base.Splitter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.GpuWarnlistManager;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ARGB;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import sg.MenuWorldManager;

@OnlyIn(Dist.CLIENT)
public class Options {
   static final Logger LOGGER = LogUtils.getLogger();
   static final Gson GSON = new Gson();
   private static final TypeToken<List<String>> LIST_OF_STRINGS_TYPE = new TypeToken<List<String>>() {};
   public static final int RENDER_DISTANCE_TINY = 2;
   public static final int RENDER_DISTANCE_SHORT = 4;
   public static final int RENDER_DISTANCE_NORMAL = 8;
   public static final int RENDER_DISTANCE_FAR = 12;
   public static final int RENDER_DISTANCE_REALLY_FAR = 16;
   public static final int RENDER_DISTANCE_EXTREME = 32;
   private static final Splitter OPTION_SPLITTER = Splitter.on(':').limit(2);
   public static final String DEFAULT_SOUND_DEVICE = "";
   private static final Component ACCESSIBILITY_TOOLTIP_DARK_MOJANG_BACKGROUND = Component.translatable("options.darkMojangStudiosBackgroundColor.tooltip");
   private final OptionInstance<Boolean> darkMojangStudiosBackground = OptionInstance.createBoolean(
      "options.darkMojangStudiosBackgroundColor", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_DARK_MOJANG_BACKGROUND), false
   );
   private static final Component ACCESSIBILITY_TOOLTIP_HIDE_LIGHTNING_FLASHES = Component.translatable("options.hideLightningFlashes.tooltip");
   private final OptionInstance<Boolean> hideLightningFlash = OptionInstance.createBoolean(
      "options.hideLightningFlashes", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_HIDE_LIGHTNING_FLASHES), false
   );
   private static final Component ACCESSIBILITY_TOOLTIP_HIDE_SPLASH_TEXTS = Component.translatable("options.hideSplashTexts.tooltip");
   private final OptionInstance<Boolean> hideSplashTexts = OptionInstance.createBoolean(
      "options.hideSplashTexts", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_HIDE_SPLASH_TEXTS), false
   );
   private final OptionInstance<Double> sensitivity = new OptionInstance<>(
      "options.sensitivity",
      OptionInstance.noTooltip(),
      (arg0_m34afd0e52d11b01f, arg1_m34afd0e52d11b01f) -> {
         if (arg1_m34afd0e52d11b01f == 0.0) {
            return genericValueLabel(arg0_m34afd0e52d11b01f, Component.translatable("options.sensitivity.min"));
         } else {
            return arg1_m34afd0e52d11b01f == 1.0
               ? genericValueLabel(arg0_m34afd0e52d11b01f, Component.translatable("options.sensitivity.max"))
               : percentValueLabel(arg0_m34afd0e52d11b01f, 2.0 * arg1_m34afd0e52d11b01f);
         }
      },
      OptionInstance.UnitDouble.INSTANCE,
      0.5,
      arg0_mb96af2d99ee76215 -> {}
   );
   private final OptionInstance<Integer> renderDistance;
   private final OptionInstance<Integer> simulationDistance;
   private int serverRenderDistance = 0;
   private final OptionInstance<Double> entityDistanceScaling = new OptionInstance<>(
      "options.entityDistanceScaling",
      OptionInstance.noTooltip(),
      Options::percentValueLabel,
      new OptionInstance.IntRange(2, 20)
         .xmap(arg0_m00c23be1456216d7 -> arg0_m00c23be1456216d7 / 4.0, arg0_m327fcad767fa659a -> (int)(arg0_m327fcad767fa659a * 4.0)),
      Codec.doubleRange(0.5, 5.0),
      1.0,
      arg0_mabcd7e661dcf3a9d -> {}
   );
   public static final int UNLIMITED_FRAMERATE_CUTOFF = 260;
   private final OptionInstance<Integer> framerateLimit = new OptionInstance<>(
      "options.framerateLimit",
      OptionInstance.noTooltip(),
      (arg0_mdb78a77ba71dfc74, arg1_mdb78a77ba71dfc74) -> arg1_mdb78a77ba71dfc74 == 260
         ? genericValueLabel(arg0_mdb78a77ba71dfc74, Component.translatable("options.framerateLimit.max"))
         : genericValueLabel(arg0_mdb78a77ba71dfc74, Component.translatable("options.framerate", arg1_mdb78a77ba71dfc74)),
      new OptionInstance.IntRange(1, 26).xmap(arg0_m291ed8f107bb747f -> arg0_m291ed8f107bb747f * 10, arg0_m332a69749d1e41bd -> arg0_m332a69749d1e41bd / 10),
      Codec.intRange(10, 260),
      120,
      arg0_m30ce531d32bad60c -> Minecraft.getInstance().getFramerateLimitTracker().setFramerateLimit(arg0_m30ce531d32bad60c)
   );
   private static final Component INACTIVITY_FPS_LIMIT_TOOLTIP_MINIMIZED = Component.translatable("options.inactivityFpsLimit.minimized.tooltip");
   private static final Component INACTIVITY_FPS_LIMIT_TOOLTIP_AFK = Component.translatable("options.inactivityFpsLimit.afk.tooltip");
   private final OptionInstance<InactivityFpsLimit> inactivityFpsLimit = new OptionInstance<>(
      "options.inactivityFpsLimit",
      arg0_m4ee38c43dafc5476 -> {
         return switch (arg0_m4ee38c43dafc5476) {
            case MINIMIZED -> Tooltip.create(INACTIVITY_FPS_LIMIT_TOOLTIP_MINIMIZED);
            case AFK -> Tooltip.create(INACTIVITY_FPS_LIMIT_TOOLTIP_AFK);
         };
      },
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(Arrays.asList(InactivityFpsLimit.values()), InactivityFpsLimit.CODEC),
      InactivityFpsLimit.AFK,
      arg0_m2c03c084b8e1b957 -> {}
   );
   private final OptionInstance<CloudStatus> cloudStatus = new OptionInstance<>(
      "options.renderClouds",
      OptionInstance.noTooltip(),
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(
         Arrays.asList(CloudStatus.values()),
         Codec.withAlternative(CloudStatus.CODEC, Codec.BOOL, arg0_m82216a350465468b -> arg0_m82216a350465468b ? CloudStatus.FANCY : CloudStatus.OFF)
      ),
      CloudStatus.FANCY,
      arg0_m6ca0b3ba3b9653b7 -> {}
   );
   private static final Component GRAPHICS_TOOLTIP_FAST = Component.translatable("options.graphics.fast.tooltip");
   private static final Component GRAPHICS_TOOLTIP_FABULOUS = Component.translatable(
      "options.graphics.fabulous.tooltip", Component.translatable("options.graphics.fabulous").withStyle(ChatFormatting.ITALIC)
   );
   private static final Component GRAPHICS_TOOLTIP_FANCY = Component.translatable("options.graphics.fancy.tooltip");
   private final OptionInstance<GraphicsStatus> graphicsMode = new OptionInstance<>(
      "options.graphics",
      arg0_mbfdad192d2ebf955 -> {
         return switch (arg0_mbfdad192d2ebf955) {
            case FANCY -> Tooltip.create(GRAPHICS_TOOLTIP_FANCY);
            case FAST -> Tooltip.create(GRAPHICS_TOOLTIP_FAST);
            case FABULOUS -> Tooltip.create(GRAPHICS_TOOLTIP_FABULOUS);
         };
      },
      (arg0_ma6fb14c4894e6086, arg1_ma6fb14c4894e6086) -> {
         MutableComponent local2_1_ma6fb14c4894e6086 = Component.translatable(arg1_ma6fb14c4894e6086.getKey());
         return arg1_ma6fb14c4894e6086 == GraphicsStatus.FABULOUS ? local2_1_ma6fb14c4894e6086.withStyle(ChatFormatting.ITALIC) : local2_1_ma6fb14c4894e6086;
      },
      new OptionInstance.AltEnum<>(
         Arrays.asList(GraphicsStatus.values()),
         Stream.of(GraphicsStatus.values()).filter(arg0_m1ac384d025e413fa -> arg0_m1ac384d025e413fa != GraphicsStatus.FABULOUS).collect(Collectors.toList()),
         () -> Minecraft.getInstance().isRunning() && Minecraft.getInstance().getGpuWarnlistManager().isSkippingFabulous(),
         (arg0_m7b3210fd84421070, arg1_m7b3210fd84421070) -> {
            Minecraft local2_1_m7b3210fd84421070 = Minecraft.getInstance();
            GpuWarnlistManager local3_2_m7b3210fd84421070 = local2_1_m7b3210fd84421070.getGpuWarnlistManager();
            if (arg1_m7b3210fd84421070 == GraphicsStatus.FABULOUS && local3_2_m7b3210fd84421070.willShowWarning()) {
               local3_2_m7b3210fd84421070.showWarning();
            } else {
               arg0_m7b3210fd84421070.set(arg1_m7b3210fd84421070);
               local2_1_m7b3210fd84421070.levelRenderer.allChanged();
            }
         },
         Codec.INT.xmap(GraphicsStatus::byId, GraphicsStatus::getId)
      ),
      GraphicsStatus.FANCY,
      arg0_mf1f16be2a512e146 -> {}
   );
   private final OptionInstance<Boolean> ambientOcclusion = OptionInstance.createBoolean(
      "options.ao", true, arg0_mb8c61b5214bf2905 -> Minecraft.getInstance().levelRenderer.allChanged()
   );
   private static final Component PRIORITIZE_CHUNK_TOOLTIP_NONE = Component.translatable("options.prioritizeChunkUpdates.none.tooltip");
   private static final Component PRIORITIZE_CHUNK_TOOLTIP_PLAYER_AFFECTED = Component.translatable("options.prioritizeChunkUpdates.byPlayer.tooltip");
   private static final Component PRIORITIZE_CHUNK_TOOLTIP_NEARBY = Component.translatable("options.prioritizeChunkUpdates.nearby.tooltip");
   private final OptionInstance<PrioritizeChunkUpdates> prioritizeChunkUpdates = new OptionInstance<>(
      "options.prioritizeChunkUpdates",
      arg0_m4447d28bb94ba433 -> {
         return switch (arg0_m4447d28bb94ba433) {
            case NONE -> Tooltip.create(PRIORITIZE_CHUNK_TOOLTIP_NONE);
            case PLAYER_AFFECTED -> Tooltip.create(PRIORITIZE_CHUNK_TOOLTIP_PLAYER_AFFECTED);
            case NEARBY -> Tooltip.create(PRIORITIZE_CHUNK_TOOLTIP_NEARBY);
         };
      },
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(Arrays.asList(PrioritizeChunkUpdates.values()), Codec.INT.xmap(PrioritizeChunkUpdates::byId, PrioritizeChunkUpdates::getId)),
      PrioritizeChunkUpdates.NONE,
      arg0_m86f2dd590408f0a6 -> {}
   );
   public List<String> resourcePacks = Lists.newArrayList();
   public List<String> incompatibleResourcePacks = Lists.newArrayList();
   private final OptionInstance<ChatVisiblity> chatVisibility = new OptionInstance<>(
      "options.chat.visibility",
      OptionInstance.noTooltip(),
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(Arrays.asList(ChatVisiblity.values()), Codec.INT.xmap(ChatVisiblity::byId, ChatVisiblity::getId)),
      ChatVisiblity.FULL,
      arg0_m95c80c6f49747bbf -> {}
   );
   private final OptionInstance<Double> chatOpacity = new OptionInstance<>(
      "options.chat.opacity",
      OptionInstance.noTooltip(),
      (arg0_m6e3a0955ed4a4735, arg1_m6e3a0955ed4a4735) -> percentValueLabel(arg0_m6e3a0955ed4a4735, arg1_m6e3a0955ed4a4735 * 0.9 + 0.1),
      OptionInstance.UnitDouble.INSTANCE,
      1.0,
      arg0_me33f27820f28e458 -> Minecraft.getInstance().gui.getChat().rescaleChat()
   );
   private final OptionInstance<Double> chatLineSpacing = new OptionInstance<>(
      "options.chat.line_spacing",
      OptionInstance.noTooltip(),
      Options::percentValueLabel,
      OptionInstance.UnitDouble.INSTANCE,
      0.0,
      arg0_mcb05d605b4afdb56 -> {}
   );
   private static final Component MENU_BACKGROUND_BLURRINESS_TOOLTIP = Component.translatable("options.accessibility.menu_background_blurriness.tooltip");
   private static final int BLURRINESS_DEFAULT_VALUE = 5;
   private final OptionInstance<Integer> menuBackgroundBlurriness = new OptionInstance<>(
      "options.accessibility.menu_background_blurriness",
      OptionInstance.cachedConstantTooltip(MENU_BACKGROUND_BLURRINESS_TOOLTIP),
      Options::genericValueOrOffLabel,
      new OptionInstance.IntRange(0, 10),
      5,
      arg0_m6d54c5edfbe4127e -> {}
   );
   private final OptionInstance<Double> textBackgroundOpacity = new OptionInstance<>(
      "options.accessibility.text_background_opacity",
      OptionInstance.noTooltip(),
      Options::percentValueLabel,
      OptionInstance.UnitDouble.INSTANCE,
      0.5,
      arg0_mba43319ae52964df -> Minecraft.getInstance().gui.getChat().rescaleChat()
   );
   private final OptionInstance<Double> panoramaSpeed = new OptionInstance<>(
      "options.accessibility.panorama_speed",
      OptionInstance.noTooltip(),
      Options::percentValueLabel,
      OptionInstance.UnitDouble.INSTANCE,
      1.0,
      arg0_m7dfd5634dfae86e7 -> {}
   );
   private static final Component ACCESSIBILITY_TOOLTIP_CONTRAST_MODE = Component.translatable("options.accessibility.high_contrast.tooltip");
   private final OptionInstance<Boolean> highContrast = OptionInstance.createBoolean(
      "options.accessibility.high_contrast", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_CONTRAST_MODE), false, arg0_mf4e276fe618e6efd -> {
         PackRepository local2_1_mf4e276fe618e6efd = Minecraft.getInstance().getResourcePackRepository();
         boolean local3_2_mf4e276fe618e6efd = local2_1_mf4e276fe618e6efd.getSelectedIds().contains("high_contrast");
         if (!local3_2_mf4e276fe618e6efd && arg0_mf4e276fe618e6efd) {
            if (local2_1_mf4e276fe618e6efd.addPack("high_contrast")) {
               this.updateResourcePacks(local2_1_mf4e276fe618e6efd);
            }
         } else if (local3_2_mf4e276fe618e6efd && !arg0_mf4e276fe618e6efd && local2_1_mf4e276fe618e6efd.removePack("high_contrast")) {
            this.updateResourcePacks(local2_1_mf4e276fe618e6efd);
         }
      }
   );
   private static final Component HIGH_CONTRAST_BLOCK_OUTLINE_TOOLTIP = Component.translatable("options.accessibility.high_contrast_block_outline.tooltip");
   private final OptionInstance<Boolean> highContrastBlockOutline = OptionInstance.createBoolean(
      "options.accessibility.high_contrast_block_outline", OptionInstance.cachedConstantTooltip(HIGH_CONTRAST_BLOCK_OUTLINE_TOOLTIP), false
   );
   private final OptionInstance<Boolean> narratorHotkey = OptionInstance.createBoolean(
      "options.accessibility.narrator_hotkey",
      OptionInstance.cachedConstantTooltip(
         Minecraft.ON_OSX
            ? Component.translatable("options.accessibility.narrator_hotkey.mac.tooltip")
            : Component.translatable("options.accessibility.narrator_hotkey.tooltip")
      ),
      true
   );
   @Nullable
   public String fullscreenVideoModeString;
   public boolean hideServerAddress;
   public boolean advancedItemTooltips;
   public boolean pauseOnLostFocus = true;
   private final Set<PlayerModelPart> modelParts = EnumSet.allOf(PlayerModelPart.class);
   private final OptionInstance<HumanoidArm> mainHand = new OptionInstance<>(
      "options.mainHand",
      OptionInstance.noTooltip(),
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(Arrays.asList(HumanoidArm.values()), HumanoidArm.CODEC),
      HumanoidArm.RIGHT,
      arg0_mfcad344f90104962 -> {}
   );
   public int overrideWidth;
   public int overrideHeight;
   private final OptionInstance<Double> chatScale = new OptionInstance<>(
      "options.chat.scale",
      OptionInstance.noTooltip(),
      (arg0_m98f60809df85fd00, arg1_m98f60809df85fd00) -> arg1_m98f60809df85fd00 == 0.0
         ? CommonComponents.optionStatus(arg0_m98f60809df85fd00, false)
         : percentValueLabel(arg0_m98f60809df85fd00, arg1_m98f60809df85fd00),
      OptionInstance.UnitDouble.INSTANCE,
      1.0,
      arg0_m49edcb6c8716205c -> Minecraft.getInstance().gui.getChat().rescaleChat()
   );
   private final OptionInstance<Double> chatWidth = new OptionInstance<>(
      "options.chat.width",
      OptionInstance.noTooltip(),
      (arg0_m27d9499dab20f330, arg1_m27d9499dab20f330) -> pixelValueLabel(arg0_m27d9499dab20f330, ChatComponent.getWidth(arg1_m27d9499dab20f330)),
      OptionInstance.UnitDouble.INSTANCE,
      1.0,
      arg0_m24fe0d406a474d99 -> Minecraft.getInstance().gui.getChat().rescaleChat()
   );
   private final OptionInstance<Double> chatHeightUnfocused = new OptionInstance<>(
      "options.chat.height.unfocused",
      OptionInstance.noTooltip(),
      (arg0_mef9a6a177a355e8c, arg1_mef9a6a177a355e8c) -> pixelValueLabel(arg0_mef9a6a177a355e8c, ChatComponent.getHeight(arg1_mef9a6a177a355e8c)),
      OptionInstance.UnitDouble.INSTANCE,
      ChatComponent.defaultUnfocusedPct(),
      arg0_m5f2c007c382734c9 -> Minecraft.getInstance().gui.getChat().rescaleChat()
   );
   private final OptionInstance<Double> chatHeightFocused = new OptionInstance<>(
      "options.chat.height.focused",
      OptionInstance.noTooltip(),
      (arg0_m5dc49dd33e8eead7, arg1_m5dc49dd33e8eead7) -> pixelValueLabel(arg0_m5dc49dd33e8eead7, ChatComponent.getHeight(arg1_m5dc49dd33e8eead7)),
      OptionInstance.UnitDouble.INSTANCE,
      1.0,
      arg0_m85357f61d6d476e1 -> Minecraft.getInstance().gui.getChat().rescaleChat()
   );
   private final OptionInstance<Double> chatDelay = new OptionInstance<>(
      "options.chat.delay_instant",
      OptionInstance.noTooltip(),
      (arg0_m06a8225e36fd77ec, arg1_m06a8225e36fd77ec) -> arg1_m06a8225e36fd77ec <= 0.0
         ? Component.translatable("options.chat.delay_none")
         : Component.translatable("options.chat.delay", String.format(Locale.ROOT, "%.1f", arg1_m06a8225e36fd77ec)),
      new OptionInstance.IntRange(0, 60)
         .xmap(arg0_mf26aeafd8fc285ea -> arg0_mf26aeafd8fc285ea / 10.0, arg0_m6bcf31b7881d4176 -> (int)(arg0_m6bcf31b7881d4176 * 10.0)),
      Codec.doubleRange(0.0, 6.0),
      0.0,
      arg0_m8219136abe8391ba -> Minecraft.getInstance().getChatListener().setMessageDelay(arg0_m8219136abe8391ba)
   );
   private static final Component ACCESSIBILITY_TOOLTIP_NOTIFICATION_DISPLAY_TIME = Component.translatable("options.notifications.display_time.tooltip");
   private final OptionInstance<Double> notificationDisplayTime = new OptionInstance<>(
      "options.notifications.display_time",
      OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_NOTIFICATION_DISPLAY_TIME),
      (arg0_mc101c0be5bd0cfd9, arg1_mc101c0be5bd0cfd9) -> genericValueLabel(
         arg0_mc101c0be5bd0cfd9, Component.translatable("options.multiplier", arg1_mc101c0be5bd0cfd9)
      ),
      new OptionInstance.IntRange(5, 100)
         .xmap(arg0_m98b3c7bc936e494f -> arg0_m98b3c7bc936e494f / 10.0, arg0_mc18a84ce8dca294a -> (int)(arg0_mc18a84ce8dca294a * 10.0)),
      Codec.doubleRange(0.5, 10.0),
      1.0,
      arg0_m815d8618a3cb3a0f -> {}
   );
   private final OptionInstance<Integer> mipmapLevels = new OptionInstance<>(
      "options.mipmapLevels",
      OptionInstance.noTooltip(),
      (arg0_m936a0378632ce423, arg1_m936a0378632ce423) -> arg1_m936a0378632ce423 == 0
         ? CommonComponents.optionStatus(arg0_m936a0378632ce423, false)
         : genericValueLabel(arg0_m936a0378632ce423, arg1_m936a0378632ce423),
      new OptionInstance.IntRange(0, 4),
      4,
      arg0_m6ad4bd98632e7b73 -> {}
   );
   public boolean useNativeTransport = true;
   private final OptionInstance<AttackIndicatorStatus> attackIndicator = new OptionInstance<>(
      "options.attackIndicator",
      OptionInstance.noTooltip(),
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(Arrays.asList(AttackIndicatorStatus.values()), Codec.INT.xmap(AttackIndicatorStatus::byId, AttackIndicatorStatus::getId)),
      AttackIndicatorStatus.CROSSHAIR,
      arg0_m445cdf73c5bea310 -> {}
   );
   public TutorialSteps tutorialStep = TutorialSteps.MOVEMENT;
   public boolean joinedFirstServer = false;
   private final OptionInstance<Integer> biomeBlendRadius = new OptionInstance<>(
      "options.biomeBlendRadius", OptionInstance.noTooltip(), (arg0_me6511076c2a500d0, arg1_me6511076c2a500d0) -> {
         int local2_1_me6511076c2a500d0 = arg1_me6511076c2a500d0 * 2 + 1;
         return genericValueLabel(arg0_me6511076c2a500d0, Component.translatable("options.biomeBlendRadius." + local2_1_me6511076c2a500d0));
      }, new OptionInstance.IntRange(0, 7, false), 2, arg0_m96fbeb34bd70991c -> Minecraft.getInstance().levelRenderer.allChanged()
   );
   private final OptionInstance<Double> mouseWheelSensitivity = new OptionInstance<>(
      "options.mouseWheelSensitivity",
      OptionInstance.noTooltip(),
      (arg0_m3fe66f115e6aa6b9, arg1_m3fe66f115e6aa6b9) -> genericValueLabel(
         arg0_m3fe66f115e6aa6b9, Component.literal(String.format(Locale.ROOT, "%.2f", arg1_m3fe66f115e6aa6b9))
      ),
      new OptionInstance.IntRange(-200, 100).xmap(Options::logMouse, Options::unlogMouse),
      Codec.doubleRange(logMouse(-200), logMouse(100)),
      logMouse(0),
      arg0_m2100fb3028edea00 -> {}
   );
   private final OptionInstance<Boolean> rawMouseInput = OptionInstance.createBoolean("options.rawMouseInput", true, arg0_m9e8bfadd7f6df99e -> {
      Window local1_1_m9e8bfadd7f6df99e = Minecraft.getInstance().getWindow();
      if (local1_1_m9e8bfadd7f6df99e != null) {
         local1_1_m9e8bfadd7f6df99e.updateRawMouseInput(arg0_m9e8bfadd7f6df99e);
      }
   });
   public int glDebugVerbosity = 1;
   private final OptionInstance<Boolean> autoJump = OptionInstance.createBoolean("options.autoJump", false);
   private static final Component ACCESSIBILITY_TOOLTIP_ROTATE_WITH_MINECART = Component.translatable("options.rotateWithMinecart.tooltip");
   private final OptionInstance<Boolean> rotateWithMinecart = OptionInstance.createBoolean(
      "options.rotateWithMinecart", OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_ROTATE_WITH_MINECART), false
   );
   private final OptionInstance<Boolean> operatorItemsTab = OptionInstance.createBoolean("options.operatorItemsTab", false);
   private final OptionInstance<Boolean> autoSuggestions = OptionInstance.createBoolean("options.autoSuggestCommands", true);
   private final OptionInstance<Boolean> chatColors = OptionInstance.createBoolean("options.chat.color", true);
   private final OptionInstance<Boolean> chatLinks = OptionInstance.createBoolean("options.chat.links", true);
   private final OptionInstance<Boolean> chatLinksPrompt = OptionInstance.createBoolean("options.chat.links.prompt", true);
   private final OptionInstance<Boolean> enableVsync = OptionInstance.createBoolean("options.vsync", true, arg0_me87e3bd4bb66cd74 -> {
      if (Minecraft.getInstance().getWindow() != null) {
         Minecraft.getInstance().getWindow().updateVsync(arg0_me87e3bd4bb66cd74);
      }
   });
   private final OptionInstance<Boolean> entityShadows = OptionInstance.createBoolean("options.entityShadows", true);
   private final OptionInstance<Boolean> forceUnicodeFont = OptionInstance.createBoolean(
      "options.forceUnicodeFont", false, arg0_m4f0f89bf7fcb12d7 -> updateFontOptions()
   );
   private final OptionInstance<Boolean> japaneseGlyphVariants = OptionInstance.createBoolean(
      "options.japaneseGlyphVariants",
      OptionInstance.cachedConstantTooltip(Component.translatable("options.japaneseGlyphVariants.tooltip")),
      japaneseGlyphVariantsDefault(),
      arg0_m3a8334b88cea6150 -> updateFontOptions()
   );
   private final OptionInstance<Boolean> invertYMouse = OptionInstance.createBoolean("options.invertMouse", false);
   private final OptionInstance<Boolean> discreteMouseScroll = OptionInstance.createBoolean("options.discrete_mouse_scroll", false);
   private static final Component REALMS_NOTIFICATIONS_TOOLTIP = Component.translatable("options.realmsNotifications.tooltip");
   private final OptionInstance<Boolean> realmsNotifications = OptionInstance.createBoolean(
      "options.realmsNotifications", OptionInstance.cachedConstantTooltip(REALMS_NOTIFICATIONS_TOOLTIP), true
   );
   private static final Component ALLOW_SERVER_LISTING_TOOLTIP = Component.translatable("options.allowServerListing.tooltip");
   private final OptionInstance<Boolean> allowServerListing = OptionInstance.createBoolean(
      "options.allowServerListing", OptionInstance.cachedConstantTooltip(ALLOW_SERVER_LISTING_TOOLTIP), true, arg0_mc3fa9fafcfde0859 -> {}
   );
   private final OptionInstance<Boolean> reducedDebugInfo = OptionInstance.createBoolean("options.reducedDebugInfo", false);
   private final Map<SoundSource, OptionInstance<Double>> soundSourceVolumes = Util.make(
      new EnumMap<>(SoundSource.class),
      arg0_m0f1caa762145faf7 -> {
         for (SoundSource local5_2_m0f1caa762145faf7 : SoundSource.values()) {
            arg0_m0f1caa762145faf7.put(
               local5_2_m0f1caa762145faf7,
               this.createSoundSliderOptionInstance("soundCategory." + local5_2_m0f1caa762145faf7.getName(), local5_2_m0f1caa762145faf7)
            );
         }
      }
   );
   private final OptionInstance<Boolean> showSubtitles = OptionInstance.createBoolean("options.showSubtitles", false);
   private static final Component DIRECTIONAL_AUDIO_TOOLTIP_ON = Component.translatable("options.directionalAudio.on.tooltip");
   private static final Component DIRECTIONAL_AUDIO_TOOLTIP_OFF = Component.translatable("options.directionalAudio.off.tooltip");
   private final OptionInstance<Boolean> directionalAudio = OptionInstance.createBoolean(
      "options.directionalAudio",
      arg0_m25aca619ccf312e1 -> arg0_m25aca619ccf312e1 ? Tooltip.create(DIRECTIONAL_AUDIO_TOOLTIP_ON) : Tooltip.create(DIRECTIONAL_AUDIO_TOOLTIP_OFF),
      false,
      arg0_m0065b2bc1396b46c -> {
         SoundManager local1_1_m0065b2bc1396b46c = Minecraft.getInstance().getSoundManager();
         local1_1_m0065b2bc1396b46c.reload();
         local1_1_m0065b2bc1396b46c.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      }
   );
   private final OptionInstance<Boolean> backgroundForChatOnly = new OptionInstance<>(
      "options.accessibility.text_background",
      OptionInstance.noTooltip(),
      (arg0_m6ee062fe14ac6ee4, arg1_m6ee062fe14ac6ee4) -> arg1_m6ee062fe14ac6ee4
         ? Component.translatable("options.accessibility.text_background.chat")
         : Component.translatable("options.accessibility.text_background.everywhere"),
      OptionInstance.BOOLEAN_VALUES,
      true,
      arg0_m37b5844bc39fc2cb -> {}
   );
   private final OptionInstance<Boolean> touchscreen = OptionInstance.createBoolean("options.touchscreen", false);
   private final OptionInstance<Boolean> fullscreen = OptionInstance.createBoolean("options.fullscreen", false, arg0_md80f3f27ca2b8e2d -> {
      Minecraft local2_1_md80f3f27ca2b8e2d = Minecraft.getInstance();
      if (local2_1_md80f3f27ca2b8e2d.getWindow() != null && local2_1_md80f3f27ca2b8e2d.getWindow().isFullscreen() != arg0_md80f3f27ca2b8e2d) {
         local2_1_md80f3f27ca2b8e2d.getWindow().toggleFullScreen();
         this.fullscreen().set(local2_1_md80f3f27ca2b8e2d.getWindow().isFullscreen());
      }
   });
   private final OptionInstance<Boolean> bobView = OptionInstance.createBoolean("options.viewBobbing", true);
   private static final Component MOVEMENT_TOGGLE = Component.translatable("options.key.toggle");
   private static final Component MOVEMENT_HOLD = Component.translatable("options.key.hold");
   private final OptionInstance<Boolean> toggleCrouch = new OptionInstance<>(
      "key.sneak",
      OptionInstance.noTooltip(),
      (arg0_m345d43e21fc19fba, arg1_m345d43e21fc19fba) -> arg1_m345d43e21fc19fba ? MOVEMENT_TOGGLE : MOVEMENT_HOLD,
      OptionInstance.BOOLEAN_VALUES,
      false,
      arg0_mfdac939381c12886 -> {}
   );
   private final OptionInstance<Boolean> toggleSprint = new OptionInstance<>(
      "key.sprint",
      OptionInstance.noTooltip(),
      (arg0_m933fabb576aa53ec, arg1_m933fabb576aa53ec) -> arg1_m933fabb576aa53ec ? MOVEMENT_TOGGLE : MOVEMENT_HOLD,
      OptionInstance.BOOLEAN_VALUES,
      false,
      arg0_m77b1d7d8e3e9ce3d -> {}
   );
   public boolean skipMultiplayerWarning;
   private static final Component CHAT_TOOLTIP_HIDE_MATCHED_NAMES = Component.translatable("options.hideMatchedNames.tooltip");
   private final OptionInstance<Boolean> hideMatchedNames = OptionInstance.createBoolean(
      "options.hideMatchedNames", OptionInstance.cachedConstantTooltip(CHAT_TOOLTIP_HIDE_MATCHED_NAMES), true
   );
   private final OptionInstance<Boolean> showAutosaveIndicator = OptionInstance.createBoolean("options.autosaveIndicator", true);
   private static final Component CHAT_TOOLTIP_ONLY_SHOW_SECURE = Component.translatable("options.onlyShowSecureChat.tooltip");
   private final OptionInstance<Boolean> onlyShowSecureChat = OptionInstance.createBoolean(
      "options.onlyShowSecureChat", OptionInstance.cachedConstantTooltip(CHAT_TOOLTIP_ONLY_SHOW_SECURE), false
   );
   public final KeyMapping keyUp = new KeyMapping("key.forward", 87, "key.categories.movement");
   public final KeyMapping keyLeft = new KeyMapping("key.left", 65, "key.categories.movement");
   public final KeyMapping keyDown = new KeyMapping("key.back", 83, "key.categories.movement");
   public final KeyMapping keyRight = new KeyMapping("key.right", 68, "key.categories.movement");
   public final KeyMapping keyJump = new KeyMapping("key.jump", 32, "key.categories.movement");
   public final KeyMapping keyShift = new ToggleKeyMapping("key.sneak", 340, "key.categories.movement", this.toggleCrouch::get);
   public final KeyMapping keySprint = new ToggleKeyMapping("key.sprint", 341, "key.categories.movement", this.toggleSprint::get);
   public final KeyMapping keyInventory = new KeyMapping("key.inventory", 69, "key.categories.inventory");
   public final KeyMapping keySwapOffhand = new KeyMapping("key.swapOffhand", 70, "key.categories.inventory");
   public final KeyMapping keyDrop = new KeyMapping("key.drop", 81, "key.categories.inventory");
   public final KeyMapping keyUse = new KeyMapping("key.use", InputConstants.Type.MOUSE, 1, "key.categories.gameplay");
   public final KeyMapping keyAttack = new KeyMapping("key.attack", InputConstants.Type.MOUSE, 0, "key.categories.gameplay");
   public final KeyMapping keyPickItem = new KeyMapping("key.pickItem", InputConstants.Type.MOUSE, 2, "key.categories.gameplay");
   public final KeyMapping keyChat = new KeyMapping("key.chat", 84, "key.categories.multiplayer");
   public final KeyMapping keyPlayerList = new KeyMapping("key.playerlist", 258, "key.categories.multiplayer");
   public final KeyMapping keyCommand = new KeyMapping("key.command", 47, "key.categories.multiplayer");
   public final KeyMapping keySocialInteractions = new KeyMapping("key.socialInteractions", 80, "key.categories.multiplayer");
   public final KeyMapping keyScreenshot = new KeyMapping("key.screenshot", 291, "key.categories.misc");
   public final KeyMapping keyTogglePerspective = new KeyMapping("key.togglePerspective", 294, "key.categories.misc");
   public final KeyMapping keySmoothCamera = new KeyMapping("key.smoothCamera", InputConstants.UNKNOWN.getValue(), "key.categories.misc");
   public final KeyMapping keyFullscreen = new KeyMapping("key.fullscreen", 300, "key.categories.misc");
   public final KeyMapping keySpectatorOutlines = new KeyMapping("key.spectatorOutlines", InputConstants.UNKNOWN.getValue(), "key.categories.misc");
   public final KeyMapping keyAdvancements = new KeyMapping("key.advancements", 76, "key.categories.misc");
   public final KeyMapping[] keyHotbarSlots = new KeyMapping[]{
      new KeyMapping("key.hotbar.1", 49, "key.categories.inventory"),
      new KeyMapping("key.hotbar.2", 50, "key.categories.inventory"),
      new KeyMapping("key.hotbar.3", 51, "key.categories.inventory"),
      new KeyMapping("key.hotbar.4", 52, "key.categories.inventory"),
      new KeyMapping("key.hotbar.5", 53, "key.categories.inventory"),
      new KeyMapping("key.hotbar.6", 54, "key.categories.inventory"),
      new KeyMapping("key.hotbar.7", 55, "key.categories.inventory"),
      new KeyMapping("key.hotbar.8", 56, "key.categories.inventory"),
      new KeyMapping("key.hotbar.9", 57, "key.categories.inventory")
   };
   public final KeyMapping keySaveHotbarActivator = new KeyMapping("key.saveToolbarActivator", 67, "key.categories.creative");
   public final KeyMapping keyLoadHotbarActivator = new KeyMapping("key.loadToolbarActivator", 88, "key.categories.creative");
   public final KeyMapping[] keyMappings = ArrayUtils.addAll(
      new KeyMapping[]{
         this.keyAttack,
         this.keyUse,
         this.keyUp,
         this.keyLeft,
         this.keyDown,
         this.keyRight,
         this.keyJump,
         this.keyShift,
         this.keySprint,
         this.keyDrop,
         this.keyInventory,
         this.keyChat,
         this.keyPlayerList,
         this.keyPickItem,
         this.keyCommand,
         this.keySocialInteractions,
         this.keyScreenshot,
         this.keyTogglePerspective,
         this.keySmoothCamera,
         this.keyFullscreen,
         this.keySpectatorOutlines,
         this.keySwapOffhand,
         this.keySaveHotbarActivator,
         this.keyLoadHotbarActivator,
         this.keyAdvancements
      },
      this.keyHotbarSlots
   );
   protected Minecraft minecraft;
   private final File optionsFile;
   public boolean hideGui;
   private CameraType cameraType = CameraType.FIRST_PERSON;
   public String lastMpIp = "";
   public boolean smoothCamera;
   private final OptionInstance<Integer> fov = new OptionInstance<>(
      "options.fov",
      OptionInstance.noTooltip(),
      (arg0_mcb8329b5854b6778, arg1_mcb8329b5854b6778) -> {
         return switch (arg1_mcb8329b5854b6778) {
            case 70 -> genericValueLabel(arg0_mcb8329b5854b6778, Component.translatable("options.fov.min"));
            case 110 -> genericValueLabel(arg0_mcb8329b5854b6778, Component.translatable("options.fov.max"));
            default -> genericValueLabel(arg0_mcb8329b5854b6778, arg1_mcb8329b5854b6778);
         };
      },
      new OptionInstance.IntRange(30, 110),
      Codec.DOUBLE
         .xmap(
            arg0_mbe05f56a64a69638 -> (int)(arg0_mbe05f56a64a69638 * 40.0 + 70.0), arg0_md06a6d881e55a223 -> (arg0_md06a6d881e55a223.intValue() - 70.0) / 40.0
         ),
      70,
      arg0_mc66024a6bc877172 -> Minecraft.getInstance().levelRenderer.needsUpdate()
   );
   private static final Component TELEMETRY_TOOLTIP = Component.translatable(
      "options.telemetry.button.tooltip", Component.translatable("options.telemetry.state.minimal"), Component.translatable("options.telemetry.state.all")
   );
   private final OptionInstance<Boolean> telemetryOptInExtra = OptionInstance.createBoolean(
      "options.telemetry.button",
      OptionInstance.cachedConstantTooltip(TELEMETRY_TOOLTIP),
      (arg0_me5442d14f5a0cd20, arg1_me5442d14f5a0cd20) -> {
         Minecraft local2_1_me5442d14f5a0cd20 = Minecraft.getInstance();
         if (!local2_1_me5442d14f5a0cd20.allowsTelemetry()) {
            return Component.translatable("options.telemetry.state.none");
         } else {
            return arg1_me5442d14f5a0cd20 && local2_1_me5442d14f5a0cd20.extraTelemetryAvailable()
               ? Component.translatable("options.telemetry.state.all")
               : Component.translatable("options.telemetry.state.minimal");
         }
      },
      false,
      arg0_m77d42b52d781d923 -> {}
   );
   private static final Component ACCESSIBILITY_TOOLTIP_SCREEN_EFFECT = Component.translatable("options.screenEffectScale.tooltip");
   private final OptionInstance<Double> screenEffectScale = new OptionInstance<>(
      "options.screenEffectScale",
      OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_SCREEN_EFFECT),
      Options::percentValueOrOffLabel,
      OptionInstance.UnitDouble.INSTANCE,
      1.0,
      arg0_madc1ba1979cb95fe -> {}
   );
   private static final Component ACCESSIBILITY_TOOLTIP_FOV_EFFECT = Component.translatable("options.fovEffectScale.tooltip");
   private final OptionInstance<Double> fovEffectScale = new OptionInstance<>(
      "options.fovEffectScale",
      OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_FOV_EFFECT),
      Options::percentValueOrOffLabel,
      OptionInstance.UnitDouble.INSTANCE.xmap(Mth::square, Math::sqrt),
      Codec.doubleRange(0.0, 1.0),
      1.0,
      arg0_m29668b23f05cc4a6 -> {}
   );
   private static final Component ACCESSIBILITY_TOOLTIP_DARKNESS_EFFECT = Component.translatable("options.darknessEffectScale.tooltip");
   private final OptionInstance<Double> darknessEffectScale = new OptionInstance<>(
      "options.darknessEffectScale",
      OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_DARKNESS_EFFECT),
      Options::percentValueOrOffLabel,
      OptionInstance.UnitDouble.INSTANCE.xmap(Mth::square, Math::sqrt),
      1.0,
      arg0_ma0733fe0a9fe2f5f -> {}
   );
   private static final Component ACCESSIBILITY_TOOLTIP_GLINT_SPEED = Component.translatable("options.glintSpeed.tooltip");
   private final OptionInstance<Double> glintSpeed = new OptionInstance<>(
      "options.glintSpeed",
      OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_GLINT_SPEED),
      Options::percentValueOrOffLabel,
      OptionInstance.UnitDouble.INSTANCE,
      0.5,
      arg0_md79ee903bbaaf016 -> {}
   );
   private static final Component ACCESSIBILITY_TOOLTIP_GLINT_STRENGTH = Component.translatable("options.glintStrength.tooltip");
   private final OptionInstance<Double> glintStrength = new OptionInstance<>(
      "options.glintStrength",
      OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_GLINT_STRENGTH),
      Options::percentValueOrOffLabel,
      OptionInstance.UnitDouble.INSTANCE,
      0.75,
      RenderSystem::setShaderGlintAlpha
   );
   private static final Component ACCESSIBILITY_TOOLTIP_DAMAGE_TILT_STRENGTH = Component.translatable("options.damageTiltStrength.tooltip");
   private final OptionInstance<Double> damageTiltStrength = new OptionInstance<>(
      "options.damageTiltStrength",
      OptionInstance.cachedConstantTooltip(ACCESSIBILITY_TOOLTIP_DAMAGE_TILT_STRENGTH),
      Options::percentValueOrOffLabel,
      OptionInstance.UnitDouble.INSTANCE,
      1.0,
      arg0_m92312145b57643fd -> {}
   );
   private final OptionInstance<Double> gamma = new OptionInstance<>(
      "options.gamma",
      OptionInstance.noTooltip(),
      (arg0_mc280f76c75f49d67, arg1_mc280f76c75f49d67) -> {
         int local2_1_mc280f76c75f49d67 = (int)(arg1_mc280f76c75f49d67 * 100.0);
         if (local2_1_mc280f76c75f49d67 == 0) {
            return genericValueLabel(arg0_mc280f76c75f49d67, Component.translatable("options.gamma.min"));
         } else if (local2_1_mc280f76c75f49d67 == 50) {
            return genericValueLabel(arg0_mc280f76c75f49d67, Component.translatable("options.gamma.default"));
         } else {
            return local2_1_mc280f76c75f49d67 == 100
               ? genericValueLabel(arg0_mc280f76c75f49d67, Component.translatable("options.gamma.max"))
               : genericValueLabel(arg0_mc280f76c75f49d67, local2_1_mc280f76c75f49d67);
         }
      },
      OptionInstance.UnitDouble.INSTANCE,
      0.5,
      arg0_m93fd08eb598fb7f7 -> {}
   );
   public static final int AUTO_GUI_SCALE = 0;
   private static final int MAX_GUI_SCALE_INCLUSIVE = 2147483646;
   private final OptionInstance<Integer> guiScale = new OptionInstance<>(
      "options.guiScale",
      OptionInstance.noTooltip(),
      (arg0_m760599328f1631ae, arg1_m760599328f1631ae) -> arg1_m760599328f1631ae == 0
         ? Component.translatable("options.guiScale.auto")
         : Component.literal(Integer.toString(arg1_m760599328f1631ae)),
      new OptionInstance.ClampingLazyMaxIntRange(
         0,
         () -> {
            Minecraft local0_0_m06ab1b14afd208e0 = Minecraft.getInstance();
            return !local0_0_m06ab1b14afd208e0.isRunning()
               ? 2147483646
               : local0_0_m06ab1b14afd208e0.getWindow().calculateScale(0, local0_0_m06ab1b14afd208e0.isEnforceUnicode());
         },
         2147483646
      ),
      0,
      arg0_md579650899e9d12f -> this.minecraft.resizeDisplay()
   );
   private final OptionInstance<ParticleStatus> particles = new OptionInstance<>(
      "options.particles",
      OptionInstance.noTooltip(),
      OptionInstance.forOptionEnum(),
      new OptionInstance.Enum<>(Arrays.asList(ParticleStatus.values()), Codec.INT.xmap(ParticleStatus::byId, ParticleStatus::getId)),
      ParticleStatus.ALL,
      arg0_meb55c0f55af4931f -> {}
   );
   private final OptionInstance<NarratorStatus> narrator = new OptionInstance<>(
      "options.narrator",
      OptionInstance.noTooltip(),
      (arg0_m7ba62da1d53baf7b, arg1_m7ba62da1d53baf7b) -> this.minecraft.getNarrator().isActive()
         ? arg1_m7ba62da1d53baf7b.getName()
         : Component.translatable("options.narrator.notavailable"),
      new OptionInstance.Enum<>(Arrays.asList(NarratorStatus.values()), Codec.INT.xmap(NarratorStatus::byId, NarratorStatus::getId)),
      NarratorStatus.OFF,
      arg0_m7ee9495886a739fe -> this.minecraft.getNarrator().updateNarratorStatus(arg0_m7ee9495886a739fe)
   );
   public String languageCode = "en_us";
   private final OptionInstance<String> soundDevice = new OptionInstance<>(
      "options.audioDevice",
      OptionInstance.noTooltip(),
      (arg0_m411ab647b88e49ac, arg1_m411ab647b88e49ac) -> {
         if ("".equals(arg1_m411ab647b88e49ac)) {
            return Component.translatable("options.audioDevice.default");
         } else {
            return arg1_m411ab647b88e49ac.startsWith("OpenAL Soft on ")
               ? Component.literal(arg1_m411ab647b88e49ac.substring(SoundEngine.OPEN_AL_SOFT_PREFIX_LENGTH))
               : Component.literal(arg1_m411ab647b88e49ac);
         }
      },
      new OptionInstance.LazyEnum<>(
         () -> Stream.concat(Stream.of(""), Minecraft.getInstance().getSoundManager().getAvailableSoundDevices().stream()).toList(),
         arg0_mdf7ecaa28c2a1268 -> Minecraft.getInstance().isRunning()
               && arg0_mdf7ecaa28c2a1268 != ""
               && !Minecraft.getInstance().getSoundManager().getAvailableSoundDevices().contains(arg0_mdf7ecaa28c2a1268)
            ? Optional.empty()
            : Optional.of(arg0_mdf7ecaa28c2a1268),
         Codec.STRING
      ),
      "",
      arg0_m179ddf0e26c6dda4 -> {
         SoundManager local1_1_m179ddf0e26c6dda4 = Minecraft.getInstance().getSoundManager();
         local1_1_m179ddf0e26c6dda4.reload();
         local1_1_m179ddf0e26c6dda4.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
      }
   );
   public boolean onboardAccessibility = true;
   public boolean syncWrites;

   public OptionInstance<Boolean> onlyShowSecureChat() {
      return this.onlyShowSecureChat;
   }

   public OptionInstance<Boolean> autoSuggestions() {
      return this.autoSuggestions;
   }

   public final OptionInstance<Double> getSoundSourceOptionInstance(SoundSource arg0_m4db94d08aa12a4ee) {
      return Objects.requireNonNull(this.soundSourceVolumes.get(arg0_m4db94d08aa12a4ee));
   }

   public static Component genericValueLabel(Component arg0_m6805c45563754dc0, Component arg1_m6805c45563754dc0) {
      return Component.translatable("options.generic_value", arg0_m6805c45563754dc0, arg1_m6805c45563754dc0);
   }

   public OptionInstance<Boolean> hideLightningFlash() {
      return this.hideLightningFlash;
   }

   public OptionInstance<Integer> biomeBlendRadius() {
      return this.biomeBlendRadius;
   }

   public OptionInstance<Boolean> bobView() {
      return this.bobView;
   }

   public OptionInstance<InactivityFpsLimit> inactivityFpsLimit() {
      return this.inactivityFpsLimit;
   }

   private void processOptions(Options.FieldAccess arg0_mc87563b5da11c8c7) {
      this.processDumpedOptions(arg0_mc87563b5da11c8c7);
      arg0_mc87563b5da11c8c7.process("autoJump", this.autoJump);
      arg0_mc87563b5da11c8c7.process("rotateWithMinecart", this.rotateWithMinecart);
      arg0_mc87563b5da11c8c7.process("operatorItemsTab", this.operatorItemsTab);
      arg0_mc87563b5da11c8c7.process("autoSuggestions", this.autoSuggestions);
      arg0_mc87563b5da11c8c7.process("chatColors", this.chatColors);
      arg0_mc87563b5da11c8c7.process("chatLinks", this.chatLinks);
      arg0_mc87563b5da11c8c7.process("chatLinksPrompt", this.chatLinksPrompt);
      arg0_mc87563b5da11c8c7.process("discrete_mouse_scroll", this.discreteMouseScroll);
      arg0_mc87563b5da11c8c7.process("invertYMouse", this.invertYMouse);
      arg0_mc87563b5da11c8c7.process("realmsNotifications", this.realmsNotifications);
      arg0_mc87563b5da11c8c7.process("showSubtitles", this.showSubtitles);
      arg0_mc87563b5da11c8c7.process("directionalAudio", this.directionalAudio);
      arg0_mc87563b5da11c8c7.process("touchscreen", this.touchscreen);
      arg0_mc87563b5da11c8c7.process("bobView", this.bobView);
      arg0_mc87563b5da11c8c7.process("toggleCrouch", this.toggleCrouch);
      arg0_mc87563b5da11c8c7.process("toggleSprint", this.toggleSprint);
      arg0_mc87563b5da11c8c7.process("darkMojangStudiosBackground", this.darkMojangStudiosBackground);
      arg0_mc87563b5da11c8c7.process("hideLightningFlashes", this.hideLightningFlash);
      arg0_mc87563b5da11c8c7.process("hideSplashTexts", this.hideSplashTexts);
      arg0_mc87563b5da11c8c7.process("mouseSensitivity", this.sensitivity);
      arg0_mc87563b5da11c8c7.process("damageTiltStrength", this.damageTiltStrength);
      arg0_mc87563b5da11c8c7.process("highContrast", this.highContrast);
      arg0_mc87563b5da11c8c7.process("highContrastBlockOutline", this.highContrastBlockOutline);
      arg0_mc87563b5da11c8c7.process("narratorHotkey", this.narratorHotkey);
      this.resourcePacks = arg0_mc87563b5da11c8c7.process("resourcePacks", this.resourcePacks, Options::readListOfStrings, GSON::toJson);
      this.incompatibleResourcePacks = arg0_mc87563b5da11c8c7.process(
         "incompatibleResourcePacks", this.incompatibleResourcePacks, Options::readListOfStrings, GSON::toJson
      );
      this.lastMpIp = arg0_mc87563b5da11c8c7.process("lastServer", this.lastMpIp);
      this.languageCode = arg0_mc87563b5da11c8c7.process("lang", this.languageCode);
      arg0_mc87563b5da11c8c7.process("chatVisibility", this.chatVisibility);
      arg0_mc87563b5da11c8c7.process("chatOpacity", this.chatOpacity);
      arg0_mc87563b5da11c8c7.process("chatLineSpacing", this.chatLineSpacing);
      arg0_mc87563b5da11c8c7.process("textBackgroundOpacity", this.textBackgroundOpacity);
      arg0_mc87563b5da11c8c7.process("backgroundForChatOnly", this.backgroundForChatOnly);
      this.hideServerAddress = arg0_mc87563b5da11c8c7.process("hideServerAddress", this.hideServerAddress);
      this.advancedItemTooltips = arg0_mc87563b5da11c8c7.process("advancedItemTooltips", this.advancedItemTooltips);
      this.pauseOnLostFocus = arg0_mc87563b5da11c8c7.process("pauseOnLostFocus", this.pauseOnLostFocus);
      this.overrideWidth = arg0_mc87563b5da11c8c7.process("overrideWidth", this.overrideWidth);
      this.overrideHeight = arg0_mc87563b5da11c8c7.process("overrideHeight", this.overrideHeight);
      arg0_mc87563b5da11c8c7.process("chatHeightFocused", this.chatHeightFocused);
      arg0_mc87563b5da11c8c7.process("chatDelay", this.chatDelay);
      arg0_mc87563b5da11c8c7.process("chatHeightUnfocused", this.chatHeightUnfocused);
      arg0_mc87563b5da11c8c7.process("chatScale", this.chatScale);
      arg0_mc87563b5da11c8c7.process("chatWidth", this.chatWidth);
      arg0_mc87563b5da11c8c7.process("notificationDisplayTime", this.notificationDisplayTime);
      this.useNativeTransport = arg0_mc87563b5da11c8c7.process("useNativeTransport", this.useNativeTransport);
      arg0_mc87563b5da11c8c7.process("mainHand", this.mainHand);
      arg0_mc87563b5da11c8c7.process("attackIndicator", this.attackIndicator);
      this.tutorialStep = arg0_mc87563b5da11c8c7.process("tutorialStep", this.tutorialStep, TutorialSteps::getByName, TutorialSteps::getName);
      arg0_mc87563b5da11c8c7.process("mouseWheelSensitivity", this.mouseWheelSensitivity);
      arg0_mc87563b5da11c8c7.process("rawMouseInput", this.rawMouseInput);
      this.glDebugVerbosity = arg0_mc87563b5da11c8c7.process("glDebugVerbosity", this.glDebugVerbosity);
      this.skipMultiplayerWarning = arg0_mc87563b5da11c8c7.process("skipMultiplayerWarning", this.skipMultiplayerWarning);
      arg0_mc87563b5da11c8c7.process("hideMatchedNames", this.hideMatchedNames);
      this.joinedFirstServer = arg0_mc87563b5da11c8c7.process("joinedFirstServer", this.joinedFirstServer);
      this.syncWrites = arg0_mc87563b5da11c8c7.process("syncChunkWrites", this.syncWrites);
      arg0_mc87563b5da11c8c7.process("showAutosaveIndicator", this.showAutosaveIndicator);
      arg0_mc87563b5da11c8c7.process("allowServerListing", this.allowServerListing);
      arg0_mc87563b5da11c8c7.process("onlyShowSecureChat", this.onlyShowSecureChat);
      arg0_mc87563b5da11c8c7.process("panoramaScrollSpeed", this.panoramaSpeed);
      arg0_mc87563b5da11c8c7.process("telemetryOptInExtra", this.telemetryOptInExtra);
      this.onboardAccessibility = arg0_mc87563b5da11c8c7.process("onboardAccessibility", this.onboardAccessibility);
      arg0_mc87563b5da11c8c7.process("menuBackgroundBlurriness", this.menuBackgroundBlurriness);

      for (KeyMapping local5_2_mc87563b5da11c8c7 : this.keyMappings) {
         String local6_3_mc87563b5da11c8c7 = local5_2_mc87563b5da11c8c7.saveString();
         String local7_4_mc87563b5da11c8c7 = arg0_mc87563b5da11c8c7.process("key_" + local5_2_mc87563b5da11c8c7.getName(), local6_3_mc87563b5da11c8c7);
         if (!local6_3_mc87563b5da11c8c7.equals(local7_4_mc87563b5da11c8c7)) {
            local5_2_mc87563b5da11c8c7.setKey(InputConstants.getKey(local7_4_mc87563b5da11c8c7));
         }
      }

      for (SoundSource local5_8_mc87563b5da11c8c7 : SoundSource.values()) {
         arg0_mc87563b5da11c8c7.process("soundCategory_" + local5_8_mc87563b5da11c8c7.getName(), this.soundSourceVolumes.get(local5_8_mc87563b5da11c8c7));
      }

      for (PlayerModelPart local5_12_mc87563b5da11c8c7 : PlayerModelPart.values()) {
         boolean local6_13_mc87563b5da11c8c7 = this.modelParts.contains(local5_12_mc87563b5da11c8c7);
         boolean local7_14_mc87563b5da11c8c7 = arg0_mc87563b5da11c8c7.process("modelPart_" + local5_12_mc87563b5da11c8c7.getId(), local6_13_mc87563b5da11c8c7);
         if (local7_14_mc87563b5da11c8c7 != local6_13_mc87563b5da11c8c7) {
            this.setModelPart(local5_12_mc87563b5da11c8c7, local7_14_mc87563b5da11c8c7);
         }
      }
   }

   private static Component pixelValueLabel(Component arg0_m4b48f650c22825e5, int arg1_m4b48f650c22825e5) {
      return Component.translatable("options.pixel_value", arg0_m4b48f650c22825e5, arg1_m4b48f650c22825e5);
   }

   public OptionInstance<Double> chatDelay() {
      return this.chatDelay;
   }

   public OptionInstance<Integer> fov() {
      return this.fov;
   }

   private OptionInstance<Double> createSoundSliderOptionInstance(String arg0_m454713d37be588fc, SoundSource arg1_m454713d37be588fc) {
      return new OptionInstance<>(
         arg0_m454713d37be588fc,
         OptionInstance.noTooltip(),
         Options::percentValueOrOffLabel,
         OptionInstance.UnitDouble.INSTANCE,
         1.0,
         arg1_m9d8e8468b792d62a -> Minecraft.getInstance().getSoundManager().updateSourceVolume(arg1_m454713d37be588fc, arg1_m9d8e8468b792d62a.floatValue())
      );
   }

   public static Component genericValueOrOffLabel(Component arg0_mba82813c109d68f2, int arg1_mba82813c109d68f2) {
      return arg1_mba82813c109d68f2 == 0
         ? genericValueLabel(arg0_mba82813c109d68f2, CommonComponents.OPTION_OFF)
         : genericValueLabel(arg0_mba82813c109d68f2, arg1_mba82813c109d68f2);
   }

   private CompoundTag dataFix(CompoundTag arg0_m354bfa3e84a659ce) {
      int local2_1_m354bfa3e84a659ce = 0;

      try {
         local2_1_m354bfa3e84a659ce = Integer.parseInt(arg0_m354bfa3e84a659ce.getString("version"));
      } catch (RuntimeException var4) {
      }

      return DataFixTypes.OPTIONS.updateToCurrentVersion(this.minecraft.getFixerUpper(), arg0_m354bfa3e84a659ce, local2_1_m354bfa3e84a659ce);
   }

   public int getBackgroundColor(float arg0_m5e750e3564da5476) {
      return ARGB.colorFromFloat(this.getBackgroundOpacity(arg0_m5e750e3564da5476), 0.0F, 0.0F, 0.0F);
   }

   public CameraType getCameraType() {
      return this.cameraType;
   }

   public OptionInstance<Boolean> chatLinks() {
      return this.chatLinks;
   }

   public OptionInstance<Boolean> chatLinksPrompt() {
      return this.chatLinksPrompt;
   }

   private static Component percentValueOrOffLabel(Component arg0_m9d95e4700a9b7e03, double arg1_m9d95e4700a9b7e03) {
      return arg1_m9d95e4700a9b7e03 == 0.0
         ? genericValueLabel(arg0_m9d95e4700a9b7e03, CommonComponents.OPTION_OFF)
         : percentValueLabel(arg0_m9d95e4700a9b7e03, arg1_m9d95e4700a9b7e03);
   }

   public OptionInstance<Boolean> hideMatchedNames() {
      return this.hideMatchedNames;
   }

   public OptionInstance<Double> damageTiltStrength() {
      return this.damageTiltStrength;
   }

   static boolean isTrue(String arg0_mc9165a25aea989a5) {
      return "true".equals(arg0_mc9165a25aea989a5);
   }

   public OptionInstance<Boolean> highContrast() {
      return this.highContrast;
   }

   public OptionInstance<Integer> guiScale() {
      return this.guiScale;
   }

   private static boolean japaneseGlyphVariantsDefault() {
      return Locale.getDefault().getLanguage().equalsIgnoreCase("ja");
   }

   public OptionInstance<GraphicsStatus> graphicsMode() {
      return this.graphicsMode;
   }

   public OptionInstance<Boolean> reducedDebugInfo() {
      return this.reducedDebugInfo;
   }

   public ClientInformation buildPlayerInformation() {
      int local1_1_mc1b24b8b5aa19323 = 0;

      for (PlayerModelPart local3_3_mc1b24b8b5aa19323 : this.modelParts) {
         local1_1_mc1b24b8b5aa19323 |= local3_3_mc1b24b8b5aa19323.getMask();
      }

      return new ClientInformation(
         this.languageCode,
         this.renderDistance.get(),
         this.chatVisibility.get(),
         this.chatColors.get(),
         local1_1_mc1b24b8b5aa19323,
         this.mainHand.get(),
         this.minecraft.isTextFilteringEnabled(),
         this.allowServerListing.get(),
         this.particles.get()
      );
   }

   public OptionInstance<Double> chatScale() {
      return this.chatScale;
   }

   public OptionInstance<Boolean> darkMojangStudiosBackground() {
      return this.darkMojangStudiosBackground;
   }

   public OptionInstance<Double> fovEffectScale() {
      return this.fovEffectScale;
   }

   public OptionInstance<Boolean> rawMouseInput() {
      return this.rawMouseInput;
   }

   public OptionInstance<Boolean> toggleSprint() {
      return this.toggleSprint;
   }

   public void setCameraType(CameraType arg0_mee2f5a49d89b3967) {
      this.cameraType = arg0_mee2f5a49d89b3967;
   }

   public OptionInstance<Double> notificationDisplayTime() {
      return this.notificationDisplayTime;
   }

   private static List<String> readListOfStrings(String arg0_m22ab72cab9cead9c) {
      List<String> local1_1_m22ab72cab9cead9c = GsonHelper.fromNullableJson(GSON, arg0_m22ab72cab9cead9c, LIST_OF_STRINGS_TYPE);
      return local1_1_m22ab72cab9cead9c != null ? local1_1_m22ab72cab9cead9c : Lists.newArrayList();
   }

   public OptionInstance<Boolean> entityShadows() {
      return this.entityShadows;
   }

   public OptionInstance<Boolean> invertYMouse() {
      return this.invertYMouse;
   }

   public OptionInstance<HumanoidArm> mainHand() {
      return this.mainHand;
   }

   public OptionInstance<Double> chatOpacity() {
      return this.chatOpacity;
   }

   public int getBackgroundColor(int arg0_me796d1d2e9cc92d2) {
      return this.backgroundForChatOnly.get() ? arg0_me796d1d2e9cc92d2 : ARGB.colorFromFloat(this.textBackgroundOpacity.get().floatValue(), 0.0F, 0.0F, 0.0F);
   }

   public void updateResourcePacks(PackRepository arg0_mcf310e2b024b19cb) {
      List<String> local2_1_mcf310e2b024b19cb = ImmutableList.copyOf(this.resourcePacks);
      this.resourcePacks.clear();
      this.incompatibleResourcePacks.clear();

      for (Pack local4_3_mcf310e2b024b19cb : arg0_mcf310e2b024b19cb.getSelectedPacks()) {
         if (!local4_3_mcf310e2b024b19cb.isFixedPosition()) {
            this.resourcePacks.add(local4_3_mcf310e2b024b19cb.getId());
            if (!local4_3_mcf310e2b024b19cb.getCompatibility().isCompatible()) {
               this.incompatibleResourcePacks.add(local4_3_mcf310e2b024b19cb.getId());
            }
         }
      }

      this.save();
      List<String> local3_6_mcf310e2b024b19cb = ImmutableList.copyOf(this.resourcePacks);
      if (!local3_6_mcf310e2b024b19cb.equals(local2_1_mcf310e2b024b19cb)) {
         this.minecraft.reloadResourcePacks();
      }
   }

   public OptionInstance<Boolean> forceUnicodeFont() {
      return this.forceUnicodeFont;
   }

   public OptionInstance<Double> glintSpeed() {
      return this.glintSpeed;
   }

   public OptionInstance<ParticleStatus> particles() {
      return this.particles;
   }

   static boolean isFalse(String arg0_md4d9e7fa2a233cbe) {
      return "false".equals(arg0_md4d9e7fa2a233cbe);
   }

   public OptionInstance<Boolean> toggleCrouch() {
      return this.toggleCrouch;
   }

   public void setPointOfView(CameraType arg0_me178e2602c0364b3) {
      this.cameraType = arg0_me178e2602c0364b3;
   }

   private void processDumpedOptions(Options.OptionAccess arg0_m4025634c55bff5b9) {
      arg0_m4025634c55bff5b9.process("ao", this.ambientOcclusion);
      arg0_m4025634c55bff5b9.process("biomeBlendRadius", this.biomeBlendRadius);
      arg0_m4025634c55bff5b9.process("enableVsync", this.enableVsync);
      arg0_m4025634c55bff5b9.process("entityDistanceScaling", this.entityDistanceScaling);
      arg0_m4025634c55bff5b9.process("entityShadows", this.entityShadows);
      arg0_m4025634c55bff5b9.process("forceUnicodeFont", this.forceUnicodeFont);
      arg0_m4025634c55bff5b9.process("japaneseGlyphVariants", this.japaneseGlyphVariants);
      arg0_m4025634c55bff5b9.process("fov", this.fov);
      arg0_m4025634c55bff5b9.process("fovEffectScale", this.fovEffectScale);
      arg0_m4025634c55bff5b9.process("darknessEffectScale", this.darknessEffectScale);
      arg0_m4025634c55bff5b9.process("glintSpeed", this.glintSpeed);
      arg0_m4025634c55bff5b9.process("glintStrength", this.glintStrength);
      arg0_m4025634c55bff5b9.process("prioritizeChunkUpdates", this.prioritizeChunkUpdates);
      arg0_m4025634c55bff5b9.process("fullscreen", this.fullscreen);
      arg0_m4025634c55bff5b9.process("gamma", this.gamma);
      arg0_m4025634c55bff5b9.process("graphicsMode", this.graphicsMode);
      arg0_m4025634c55bff5b9.process("guiScale", this.guiScale);
      arg0_m4025634c55bff5b9.process("maxFps", this.framerateLimit);
      arg0_m4025634c55bff5b9.process("inactivityFpsLimit", this.inactivityFpsLimit);
      arg0_m4025634c55bff5b9.process("mipmapLevels", this.mipmapLevels);
      arg0_m4025634c55bff5b9.process("narrator", this.narrator);
      arg0_m4025634c55bff5b9.process("particles", this.particles);
      arg0_m4025634c55bff5b9.process("reducedDebugInfo", this.reducedDebugInfo);
      arg0_m4025634c55bff5b9.process("renderClouds", this.cloudStatus);
      arg0_m4025634c55bff5b9.process("renderDistance", this.renderDistance);
      arg0_m4025634c55bff5b9.process("simulationDistance", this.simulationDistance);
      arg0_m4025634c55bff5b9.process("screenEffectScale", this.screenEffectScale);
      arg0_m4025634c55bff5b9.process("soundDevice", this.soundDevice);
   }

   public int getMenuBackgroundBlurriness() {
      return this.menuBackgroundBlurriness().get();
   }

   public OptionInstance<Boolean> allowServerListing() {
      return this.allowServerListing;
   }

   public OptionInstance<Boolean> telemetryOptInExtra() {
      return this.telemetryOptInExtra;
   }

   public static Component genericValueLabel(Component arg0_m6d6f96a29125ec47, int arg1_m6d6f96a29125ec47) {
      return genericValueLabel(arg0_m6d6f96a29125ec47, Component.literal(Integer.toString(arg1_m6d6f96a29125ec47)));
   }

   public OptionInstance<Boolean> backgroundForChatOnly() {
      return this.backgroundForChatOnly;
   }

   public OptionInstance<Double> darknessEffectScale() {
      return this.darknessEffectScale;
   }

   public OptionInstance<Boolean> hideSplashTexts() {
      return this.hideSplashTexts;
   }

   public void setModelPart(PlayerModelPart arg0_m1315787620cd173e, boolean arg1_m1315787620cd173e) {
      if (arg1_m1315787620cd173e) {
         this.modelParts.add(arg0_m1315787620cd173e);
      } else {
         this.modelParts.remove(arg0_m1315787620cd173e);
      }
   }

   public OptionInstance<Boolean> fullscreen() {
      return this.fullscreen;
   }

   public OptionInstance<Double> mouseWheelSensitivity() {
      return this.mouseWheelSensitivity;
   }

   public OptionInstance<ChatVisiblity> chatVisibility() {
      return this.chatVisibility;
   }

   public OptionInstance<Double> glintStrength() {
      return this.glintStrength;
   }

   public OptionInstance<Boolean> highContrastBlockOutline() {
      return this.highContrastBlockOutline;
   }

   public OptionInstance<Double> chatWidth() {
      return this.chatWidth;
   }

   public OptionInstance<Boolean> showSubtitles() {
      return this.showSubtitles;
   }

   public OptionInstance<Boolean> discreteMouseScroll() {
      return this.discreteMouseScroll;
   }

   public File getFile() {
      return this.optionsFile;
   }

   public OptionInstance<Integer> simulationDistance() {
      return this.simulationDistance;
   }

   public OptionInstance<Boolean> autoJump() {
      return this.autoJump;
   }

   public void loadSelectedResourcePacks(PackRepository arg0_m6a0dd16f70072832) {
      Set<String> local2_1_m6a0dd16f70072832 = Sets.newLinkedHashSet();
      Iterator<String> local3_2_m6a0dd16f70072832 = this.resourcePacks.iterator();

      while (local3_2_m6a0dd16f70072832.hasNext()) {
         String local4_3_m6a0dd16f70072832 = local3_2_m6a0dd16f70072832.next();
         Pack local5_4_m6a0dd16f70072832 = arg0_m6a0dd16f70072832.getPack(local4_3_m6a0dd16f70072832);
         if (local5_4_m6a0dd16f70072832 == null && !local4_3_m6a0dd16f70072832.startsWith("file/")) {
            local5_4_m6a0dd16f70072832 = arg0_m6a0dd16f70072832.getPack("file/" + local4_3_m6a0dd16f70072832);
         }

         if (local5_4_m6a0dd16f70072832 == null) {
            LOGGER.warn("Removed resource pack {} from options because it doesn't seem to exist anymore", local4_3_m6a0dd16f70072832);
            local3_2_m6a0dd16f70072832.remove();
         } else if (!local5_4_m6a0dd16f70072832.getCompatibility().isCompatible() && !this.incompatibleResourcePacks.contains(local4_3_m6a0dd16f70072832)) {
            LOGGER.warn("Removed resource pack {} from options because it is no longer compatible", local4_3_m6a0dd16f70072832);
            local3_2_m6a0dd16f70072832.remove();
         } else if (local5_4_m6a0dd16f70072832.getCompatibility().isCompatible() && this.incompatibleResourcePacks.contains(local4_3_m6a0dd16f70072832)) {
            LOGGER.info("Removed resource pack {} from incompatibility list because it's now compatible", local4_3_m6a0dd16f70072832);
            this.incompatibleResourcePacks.remove(local4_3_m6a0dd16f70072832);
         } else {
            local2_1_m6a0dd16f70072832.add(local5_4_m6a0dd16f70072832.getId());
         }
      }

      arg0_m6a0dd16f70072832.setSelected(local2_1_m6a0dd16f70072832);
   }

   public OptionInstance<Double> sensitivity() {
      return this.sensitivity;
   }

   public OptionInstance<Boolean> touchscreen() {
      return this.touchscreen;
   }

   public void onboardingAccessibilityFinished() {
      this.onboardAccessibility = false;
      this.save();
   }

   public OptionInstance<Boolean> enableVsync() {
      return this.enableVsync;
   }

   public boolean isModelPartEnabled(PlayerModelPart arg0_m9cf73f9bf8b9b54a) {
      return this.modelParts.contains(arg0_m9cf73f9bf8b9b54a);
   }

   public OptionInstance<Integer> renderDistance() {
      return this.renderDistance;
   }

   public OptionInstance<Boolean> rotateWithMinecart() {
      return this.rotateWithMinecart;
   }

   public OptionInstance<Double> chatHeightFocused() {
      return this.chatHeightFocused;
   }

   public OptionInstance<Double> panoramaSpeed() {
      return this.panoramaSpeed;
   }

   public OptionInstance<Boolean> ambientOcclusion() {
      return this.ambientOcclusion;
   }

   public OptionInstance<Boolean> japaneseGlyphVariants() {
      return this.japaneseGlyphVariants;
   }

   public OptionInstance<Double> gamma() {
      return this.gamma;
   }

   public OptionInstance<Boolean> showAutosaveIndicator() {
      return this.showAutosaveIndicator;
   }

   private static void updateFontOptions() {
      Minecraft local0_0_m4c1107225e199cdd = Minecraft.getInstance();
      if (local0_0_m4c1107225e199cdd.getWindow() != null) {
         local0_0_m4c1107225e199cdd.updateFontOptions();
         local0_0_m4c1107225e199cdd.resizeDisplay();
      }
   }

   public String dumpOptionsForReport() {
      final List<Pair<String, Object>> local1_1_m073a56b1d02afe63 = new ArrayList<>();
      this.processDumpedOptions(new Options.OptionAccess() {
         @Override
         public <T> void process(String var1, OptionInstance<T> var2) {
            local1_1_m073a56b1d02afe63.add(Pair.of(var1, var2.get()));
         }
      });
      local1_1_m073a56b1d02afe63.add(Pair.of("fullscreenResolution", String.valueOf(this.fullscreenVideoModeString)));
      local1_1_m073a56b1d02afe63.add(Pair.of("glDebugVerbosity", this.glDebugVerbosity));
      local1_1_m073a56b1d02afe63.add(Pair.of("overrideHeight", this.overrideHeight));
      local1_1_m073a56b1d02afe63.add(Pair.of("overrideWidth", this.overrideWidth));
      local1_1_m073a56b1d02afe63.add(Pair.of("syncChunkWrites", this.syncWrites));
      local1_1_m073a56b1d02afe63.add(Pair.of("useNativeTransport", this.useNativeTransport));
      local1_1_m073a56b1d02afe63.add(Pair.of("resourcePacks", this.resourcePacks));
      return local1_1_m073a56b1d02afe63.stream()
         .sorted(Comparator.comparing(Pair::getFirst))
         .map(arg0_m7b3edacd2e6ab092 -> arg0_m7b3edacd2e6ab092.getFirst() + ": " + arg0_m7b3edacd2e6ab092.getSecond())
         .collect(Collectors.joining(System.lineSeparator()));
   }

   public void save() {
      try (final PrintWriter local1_1_m646f0045937b427b = new PrintWriter(
            new OutputStreamWriter(new FileOutputStream(this.optionsFile), StandardCharsets.UTF_8)
         )) {
         local1_1_m646f0045937b427b.println("version:" + SharedConstants.getCurrentVersion().getDataVersion().getVersion());
         this.processOptions(
            new Options.FieldAccess() {
               @Override
               public <T> T process(
                  String arg0_m9f1df04fbc8e6f4c,
                  T arg1_m9f1df04fbc8e6f4c,
                  Function<String, T> arg2_m9f1df04fbc8e6f4c,
                  Function<T, String> arg3_m9f1df04fbc8e6f4c
               ) {
                  this.writePrefix(arg0_m9f1df04fbc8e6f4c);
                  local1_1_m646f0045937b427b.println(arg3_m9f1df04fbc8e6f4c.apply(arg1_m9f1df04fbc8e6f4c));
                  return arg1_m9f1df04fbc8e6f4c;
               }

               @Override
               public boolean process(String arg0_ma8199c459e505973, boolean arg1_ma8199c459e505973) {
                  this.writePrefix(arg0_ma8199c459e505973);
                  local1_1_m646f0045937b427b.println(arg1_ma8199c459e505973);
                  return arg1_ma8199c459e505973;
               }

               @Override
               public int process(String arg0_m15257b585ecffce1, int arg1_m15257b585ecffce1) {
                  this.writePrefix(arg0_m15257b585ecffce1);
                  local1_1_m646f0045937b427b.println(arg1_m15257b585ecffce1);
                  return arg1_m15257b585ecffce1;
               }

               public void writePrefix(String arg0_mc43d2dead8a90416) {
                  local1_1_m646f0045937b427b.print(arg0_mc43d2dead8a90416);
                  local1_1_m646f0045937b427b.print(':');
               }

               @Override
               public float process(String arg0_me8aac89f46663d26, float arg1_me8aac89f46663d26) {
                  this.writePrefix(arg0_me8aac89f46663d26);
                  local1_1_m646f0045937b427b.println(arg1_me8aac89f46663d26);
                  return arg1_me8aac89f46663d26;
               }

               @Override
               public String process(String arg0_m438d8a575b898b7f, String arg1_m438d8a575b898b7f) {
                  this.writePrefix(arg0_m438d8a575b898b7f);
                  local1_1_m646f0045937b427b.println(arg1_m438d8a575b898b7f);
                  return arg1_m438d8a575b898b7f;
               }

               @Override
               public <T> void process(String arg0_m6423098acd63df9e, OptionInstance<T> arg1_m6423098acd63df9e) {
                  arg1_m6423098acd63df9e.codec()
                     .encodeStart(JsonOps.INSTANCE, arg1_m6423098acd63df9e.get())
                     .ifError(arg1_m25a246160a90ed9a -> Options.LOGGER.error("Error saving option " + arg1_m6423098acd63df9e + ": " + arg1_m25a246160a90ed9a))
                     .ifSuccess(arg2_m4bf4b879e4f485a0 -> {
                        this.writePrefix(arg0_m6423098acd63df9e);
                        local1_1_m646f0045937b427b.println(Options.GSON.toJson(arg2_m4bf4b879e4f485a0));
                     });
               }
            }
         );
         if (this.minecraft.getWindow().getPreferredFullscreenVideoMode().isPresent()) {
            local1_1_m646f0045937b427b.println("fullscreenResolution:" + this.minecraft.getWindow().getPreferredFullscreenVideoMode().get().write());
         }
      } catch (Exception local1_10_m646f0045937b427b) {
         LOGGER.error("Failed to save options", local1_10_m646f0045937b427b);
      }

      this.broadcastOptions();
   }

   public OptionInstance<Double> textBackgroundOpacity() {
      return this.textBackgroundOpacity;
   }

   public final float getSoundSourceVolume(SoundSource arg0_m01212c9aa8609ed5) {
      return this.getSoundSourceOptionInstance(arg0_m01212c9aa8609ed5).get().floatValue();
   }

   public OptionInstance<Boolean> narratorHotkey() {
      return this.narratorHotkey;
   }

   public OptionInstance<Double> chatLineSpacing() {
      return this.chatLineSpacing;
   }

   public OptionInstance<Double> chatHeightUnfocused() {
      return this.chatHeightUnfocused;
   }

   public OptionInstance<Boolean> directionalAudio() {
      return this.directionalAudio;
   }

   public OptionInstance<Integer> framerateLimit() {
      return this.framerateLimit;
   }

   public CameraType getPointOfView() {
      return this.cameraType;
   }

   public Options(Minecraft arg0_m692bd5eb21e7ddaf, File arg1_m692bd5eb21e7ddaf) {
      this.minecraft = arg0_m692bd5eb21e7ddaf;
      this.optionsFile = new File(arg1_m692bd5eb21e7ddaf, "options.txt");
      boolean local3_5_m692bd5eb21e7ddaf = Runtime.getRuntime().maxMemory() >= 1000000000L;
      this.renderDistance = new OptionInstance<>(
         "options.renderDistance",
         OptionInstance.noTooltip(),
         (arg0_m0981d6dc3c17546e, arg1_m0981d6dc3c17546e) -> genericValueLabel(
            arg0_m0981d6dc3c17546e, Component.translatable("options.chunks", arg1_m0981d6dc3c17546e)
         ),
         new OptionInstance.IntRange(2, local3_5_m692bd5eb21e7ddaf ? 32 : 16, false),
         12,
         arg0_m547082a500d06327 -> Minecraft.getInstance().levelRenderer.needsUpdate()
      );
      this.simulationDistance = new OptionInstance<>(
         "options.simulationDistance",
         OptionInstance.noTooltip(),
         (arg0_m59a0646843fbb27d, arg1_m59a0646843fbb27d) -> genericValueLabel(
            arg0_m59a0646843fbb27d, Component.translatable("options.chunks", arg1_m59a0646843fbb27d)
         ),
         new OptionInstance.IntRange(5, local3_5_m692bd5eb21e7ddaf ? 32 : 16, false),
         12,
         arg0_m5b10fcf8648f486f -> {}
      );
      this.syncWrites = Util.getPlatform() == Util.OS.WINDOWS;
      this.load();
   }

   public OptionInstance<Integer> mipmapLevels() {
      return this.mipmapLevels;
   }

   private static Component percentValueLabel(Component arg0_m9ef21e8f8f990fa1, double arg1_m9ef21e8f8f990fa1) {
      return Component.translatable("options.percent_value", arg0_m9ef21e8f8f990fa1, (int)(arg1_m9ef21e8f8f990fa1 * 100.0));
   }

   private static int unlogMouse(double arg0_m1a4fa375808b449a) {
      return Mth.floor(Math.log10(arg0_m1a4fa375808b449a) * 100.0);
   }

   public void broadcastOptions() {
      if (this.minecraft.player != null) {
         this.minecraft.player.connection.broadcastClientInformation(this.buildPlayerInformation());
      }
   }

   private static double logMouse(int arg0_m0d3fc14b43a5cbf4) {
      return Math.pow(10.0, arg0_m0d3fc14b43a5cbf4 / 100.0);
   }

   public OptionInstance<NarratorStatus> narrator() {
      return this.narrator;
   }

   public void setServerRenderDistance(int arg0_m1cc163043619604f) {
      this.serverRenderDistance = arg0_m1cc163043619604f;
   }

   public OptionInstance<Boolean> chatColors() {
      return this.chatColors;
   }

   public OptionInstance<CloudStatus> cloudStatus() {
      return this.cloudStatus;
   }

   public CloudStatus getCloudsType() {
      return this.getEffectiveRenderDistance() >= 4 ? this.cloudStatus.get() : CloudStatus.OFF;
   }

   public OptionInstance<Double> screenEffectScale() {
      return this.screenEffectScale;
   }

   public OptionInstance<Boolean> operatorItemsTab() {
      return this.operatorItemsTab;
   }

   public boolean useNativeTransport() {
      return this.useNativeTransport;
   }

   public OptionInstance<Boolean> realmsNotifications() {
      return this.realmsNotifications;
   }

   public OptionInstance<Double> entityDistanceScaling() {
      return this.entityDistanceScaling;
   }

   public OptionInstance<Integer> menuBackgroundBlurriness() {
      return this.menuBackgroundBlurriness;
   }

   public OptionInstance<String> soundDevice() {
      return this.soundDevice;
   }

   public OptionInstance<PrioritizeChunkUpdates> prioritizeChunkUpdates() {
      return this.prioritizeChunkUpdates;
   }

   public OptionInstance<AttackIndicatorStatus> attackIndicator() {
      return this.attackIndicator;
   }

   public float getBackgroundOpacity(float arg0_m0b2dc7dc0794adfa) {
      return this.backgroundForChatOnly.get() ? arg0_m0b2dc7dc0794adfa : this.textBackgroundOpacity().get().floatValue();
   }

   public void load() {
      try {
         if (!this.optionsFile.exists()) {
            return;
         }

         CompoundTag local1_3_m299ae6ab5e041c2f = new CompoundTag();

         try (BufferedReader local2_4_m299ae6ab5e041c2f = Files.newReader(this.optionsFile, Charsets.UTF_8)) {
            local2_4_m299ae6ab5e041c2f.lines().forEach(arg1_m2d1603ba4f6d6f5d -> {
               try {
                  Iterator<String> local2_1_m2d1603ba4f6d6f5d = OPTION_SPLITTER.split(arg1_m2d1603ba4f6d6f5d).iterator();
                  local1_3_m299ae6ab5e041c2f.putString(local2_1_m2d1603ba4f6d6f5d.next(), local2_1_m2d1603ba4f6d6f5d.next());
               } catch (Exception local2_4_m2d1603ba4f6d6f5d) {
                  LOGGER.warn("Skipping bad option: {}", arg1_m2d1603ba4f6d6f5d);
               }
            });
         }

         final CompoundTag local2_12_m299ae6ab5e041c2f = this.dataFix(local1_3_m299ae6ab5e041c2f);
         if (!local2_12_m299ae6ab5e041c2f.contains("graphicsMode") && local2_12_m299ae6ab5e041c2f.contains("fancyGraphics")) {
            if (isTrue(local2_12_m299ae6ab5e041c2f.getString("fancyGraphics"))) {
               this.graphicsMode.set(GraphicsStatus.FANCY);
            } else {
               this.graphicsMode.set(GraphicsStatus.FAST);
            }
         }

         this.processOptions(
            new Options.FieldAccess() {
               @Override
               public float process(String arg0_m8d1a7543a71d2a93, float arg1_m8d1a7543a71d2a93) {
                  String local3_1_m8d1a7543a71d2a93 = this.getValueOrNull(arg0_m8d1a7543a71d2a93);
                  if (local3_1_m8d1a7543a71d2a93 == null) {
                     return arg1_m8d1a7543a71d2a93;
                  }

                  if (Options.isTrue(local3_1_m8d1a7543a71d2a93)) {
                     return 1.0F;
                  }

                  if (Options.isFalse(local3_1_m8d1a7543a71d2a93)) {
                     return 0.0F;
                  }

                  try {
                     return Float.parseFloat(local3_1_m8d1a7543a71d2a93);
                  } catch (NumberFormatException local4_7_m8d1a7543a71d2a93) {
                     Options.LOGGER
                        .warn("Invalid floating point value for option {} = {}", arg0_m8d1a7543a71d2a93, local3_1_m8d1a7543a71d2a93, local4_7_m8d1a7543a71d2a93);
                     return arg1_m8d1a7543a71d2a93;
                  }
               }

               @Override
               public boolean process(String arg0_m823fc2def99aea77, boolean arg1_m823fc2def99aea77) {
                  String local3_1_m823fc2def99aea77 = this.getValueOrNull(arg0_m823fc2def99aea77);
                  return local3_1_m823fc2def99aea77 != null ? Options.isTrue(local3_1_m823fc2def99aea77) : arg1_m823fc2def99aea77;
               }

               @Override
               public String process(String arg0_m878268cee3a46256, String arg1_m878268cee3a46256) {
                  return MoreObjects.firstNonNull(this.getValueOrNull(arg0_m878268cee3a46256), arg1_m878268cee3a46256);
               }

               @Override
               public <T> T process(
                  String arg0_m21629bd0fb18b91b,
                  T arg1_m21629bd0fb18b91b,
                  Function<String, T> arg2_m21629bd0fb18b91b,
                  Function<T, String> arg3_m21629bd0fb18b91b
               ) {
                  String local5_1_m21629bd0fb18b91b = this.getValueOrNull(arg0_m21629bd0fb18b91b);
                  return local5_1_m21629bd0fb18b91b == null ? arg1_m21629bd0fb18b91b : arg2_m21629bd0fb18b91b.apply(local5_1_m21629bd0fb18b91b);
               }

               @Override
               public int process(String arg0_mc093a0b66683cadb, int arg1_mc093a0b66683cadb) {
                  String local3_1_mc093a0b66683cadb = this.getValueOrNull(arg0_mc093a0b66683cadb);
                  if (local3_1_mc093a0b66683cadb != null) {
                     try {
                        return Integer.parseInt(local3_1_mc093a0b66683cadb);
                     } catch (NumberFormatException local4_5_mc093a0b66683cadb) {
                        Options.LOGGER
                           .warn("Invalid integer value for option {} = {}", arg0_mc093a0b66683cadb, local3_1_mc093a0b66683cadb, local4_5_mc093a0b66683cadb);
                     }
                  }

                  return arg1_mc093a0b66683cadb;
               }

               @Nullable
               private String getValueOrNull(String arg0_mc8f849f537c9c91e) {
                  return local2_12_m299ae6ab5e041c2f.contains(arg0_mc8f849f537c9c91e)
                     ? local2_12_m299ae6ab5e041c2f.get(arg0_mc8f849f537c9c91e).getAsString()
                     : null;
               }

               @Override
               public <T> void process(String arg0_mceb6ea3f7df237f1, OptionInstance<T> arg1_mceb6ea3f7df237f1) {
                  String local3_1_mceb6ea3f7df237f1 = this.getValueOrNull(arg0_mceb6ea3f7df237f1);
                  if (local3_1_mceb6ea3f7df237f1 != null) {
                     JsonReader local4_6_mceb6ea3f7df237f1 = new JsonReader(
                        new StringReader(local3_1_mceb6ea3f7df237f1.isEmpty() ? "\"\"" : local3_1_mceb6ea3f7df237f1)
                     );
                     JsonElement local5_7_mceb6ea3f7df237f1 = JsonParser.parseReader(local4_6_mceb6ea3f7df237f1);
                     DataResult<T> local6_8_mceb6ea3f7df237f1 = arg1_mceb6ea3f7df237f1.codec().parse(JsonOps.INSTANCE, local5_7_mceb6ea3f7df237f1);
                     local6_8_mceb6ea3f7df237f1.error()
                        .ifPresent(
                           arg2_mba883eaf57bf3dcd -> Options.LOGGER
                              .error(
                                 "Error parsing option value "
                                    + local3_1_mceb6ea3f7df237f1
                                    + " for option "
                                    + arg1_mceb6ea3f7df237f1
                                    + ": "
                                    + arg2_mba883eaf57bf3dcd.message()
                              )
                        );
                     local6_8_mceb6ea3f7df237f1.ifSuccess(arg1_mceb6ea3f7df237f1::set);
                  }
               }
            }
         );
         if (local2_12_m299ae6ab5e041c2f.contains("fullscreenResolution")) {
            this.fullscreenVideoModeString = local2_12_m299ae6ab5e041c2f.getString("fullscreenResolution");
         }

         KeyMapping.resetMapping();
      } catch (Exception local1_18_m299ae6ab5e041c2f) {
         LOGGER.error("Failed to load options", local1_18_m299ae6ab5e041c2f);
      }
   }

   public int getEffectiveRenderDistance() {
      return sg.MenuWorldManager.renderDistanceChunks(this.serverRenderDistance > 0 ? Math.min(this.renderDistance.get(), this.serverRenderDistance) : this.renderDistance.get());
   }

   @OnlyIn(Dist.CLIENT)
   interface FieldAccess extends Options.OptionAccess {
      String process(String var1, String var2);

      int process(String var1, int var2);

      float process(String var1, float var2);

      <T> T process(String var1, T var2, Function<String, T> var3, Function<T, String> var4);

      boolean process(String var1, boolean var2);
   }

   @OnlyIn(Dist.CLIENT)
   interface OptionAccess {
      <T> void process(String var1, OptionInstance<T> var2);
   }
}

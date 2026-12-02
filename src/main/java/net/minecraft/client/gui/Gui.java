package net.minecraft.client.gui;

import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.event.impl.OverlayRenderEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.module.impl.render.HUD;
import britva.client.module.impl.render.NoRender;
import britva.client.module.impl.render.PotionHighlight;
import britva.client.module.impl.utils.BetterMinecraft;
import britva.client.module.impl.utils.InfoSpoof;
import britva.client.ui.theme.ThemeManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Ordering;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.gui.components.SubtitleOverlay;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringUtil;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4fStack;
import ru.hogoshi.Animation;
import ru.hogoshi.util.Easings;
import sg.FpvDroneSettings;
import sg.SnowEffectController;
import sg.FpvDroneController;
import sg.ShaderPackManager;
import sg.AnimeAuraRenderer;
import sg.BotChatTabs;

@OnlyIn(Dist.CLIENT)
public class Gui {
   private static final ResourceLocation CROSSHAIR_SPRITE = ResourceLocation.withDefaultNamespace("hud/crosshair");
   private static final ResourceLocation CROSSHAIR_ATTACK_INDICATOR_FULL_SPRITE = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_full");
   private static final ResourceLocation CROSSHAIR_ATTACK_INDICATOR_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace(
      "hud/crosshair_attack_indicator_background"
   );
   private static final ResourceLocation CROSSHAIR_ATTACK_INDICATOR_PROGRESS_SPRITE = ResourceLocation.withDefaultNamespace(
      "hud/crosshair_attack_indicator_progress"
   );
   private static final ResourceLocation EFFECT_BACKGROUND_AMBIENT_SPRITE = ResourceLocation.withDefaultNamespace("hud/effect_background_ambient");
   private static final ResourceLocation EFFECT_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("hud/effect_background");
   private static final ResourceLocation HOTBAR_SPRITE = ResourceLocation.withDefaultNamespace("hud/hotbar");
   private static final ResourceLocation HOTBAR_SELECTION_SPRITE = ResourceLocation.withDefaultNamespace("hud/hotbar_selection");
   private static final ResourceLocation HOTBAR_OFFHAND_LEFT_SPRITE = ResourceLocation.withDefaultNamespace("hud/hotbar_offhand_left");
   private static final ResourceLocation HOTBAR_OFFHAND_RIGHT_SPRITE = ResourceLocation.withDefaultNamespace("hud/hotbar_offhand_right");
   private static final ResourceLocation HOTBAR_ATTACK_INDICATOR_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace(
      "hud/hotbar_attack_indicator_background"
   );
   private static final ResourceLocation HOTBAR_ATTACK_INDICATOR_PROGRESS_SPRITE = ResourceLocation.withDefaultNamespace("hud/hotbar_attack_indicator_progress");
   private static final ResourceLocation JUMP_BAR_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("hud/jump_bar_background");
   private static final ResourceLocation JUMP_BAR_COOLDOWN_SPRITE = ResourceLocation.withDefaultNamespace("hud/jump_bar_cooldown");
   private static final ResourceLocation JUMP_BAR_PROGRESS_SPRITE = ResourceLocation.withDefaultNamespace("hud/jump_bar_progress");
   private static final ResourceLocation EXPERIENCE_BAR_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("hud/experience_bar_background");
   private static final ResourceLocation EXPERIENCE_BAR_PROGRESS_SPRITE = ResourceLocation.withDefaultNamespace("hud/experience_bar_progress");
   private static final ResourceLocation ARMOR_EMPTY_SPRITE = ResourceLocation.withDefaultNamespace("hud/armor_empty");
   private static final ResourceLocation ARMOR_HALF_SPRITE = ResourceLocation.withDefaultNamespace("hud/armor_half");
   private static final ResourceLocation ARMOR_FULL_SPRITE = ResourceLocation.withDefaultNamespace("hud/armor_full");
   private static final ResourceLocation FOOD_EMPTY_HUNGER_SPRITE = ResourceLocation.withDefaultNamespace("hud/food_empty_hunger");
   private static final ResourceLocation FOOD_HALF_HUNGER_SPRITE = ResourceLocation.withDefaultNamespace("hud/food_half_hunger");
   private static final ResourceLocation FOOD_FULL_HUNGER_SPRITE = ResourceLocation.withDefaultNamespace("hud/food_full_hunger");
   private static final ResourceLocation FOOD_EMPTY_SPRITE = ResourceLocation.withDefaultNamespace("hud/food_empty");
   private static final ResourceLocation FOOD_HALF_SPRITE = ResourceLocation.withDefaultNamespace("hud/food_half");
   private static final ResourceLocation FOOD_FULL_SPRITE = ResourceLocation.withDefaultNamespace("hud/food_full");
   private static final ResourceLocation AIR_SPRITE = ResourceLocation.withDefaultNamespace("hud/air");
   private static final ResourceLocation AIR_POPPING_SPRITE = ResourceLocation.withDefaultNamespace("hud/air_bursting");
   private static final ResourceLocation AIR_EMPTY_SPRITE = ResourceLocation.withDefaultNamespace("hud/air_empty");
   private static final ResourceLocation HEART_VEHICLE_CONTAINER_SPRITE = ResourceLocation.withDefaultNamespace("hud/heart/vehicle_container");
   private static final ResourceLocation HEART_VEHICLE_FULL_SPRITE = ResourceLocation.withDefaultNamespace("hud/heart/vehicle_full");
   private static final ResourceLocation HEART_VEHICLE_HALF_SPRITE = ResourceLocation.withDefaultNamespace("hud/heart/vehicle_half");
   private static final ResourceLocation VIGNETTE_LOCATION = ResourceLocation.withDefaultNamespace("textures/misc/vignette.png");
   public static final ResourceLocation NAUSEA_LOCATION = ResourceLocation.withDefaultNamespace("textures/misc/nausea.png");
   private static final ResourceLocation SPYGLASS_SCOPE_LOCATION = ResourceLocation.withDefaultNamespace("textures/misc/spyglass_scope.png");
   private static final ResourceLocation POWDER_SNOW_OUTLINE_LOCATION = ResourceLocation.withDefaultNamespace("textures/misc/powder_snow_outline.png");
   private static final Comparator<PlayerScoreEntry> SCORE_DISPLAY_ORDER = Comparator.comparing(PlayerScoreEntry::value)
      .reversed()
      .thenComparing(PlayerScoreEntry::owner, String.CASE_INSENSITIVE_ORDER);
   private static final Component DEMO_EXPIRED_TEXT = Component.translatable("demo.demoExpired");
   private static final Component SAVING_TEXT = Component.translatable("menu.savingLevel");
   private static final float MIN_CROSSHAIR_ATTACK_SPEED = 5.0F;
   private static final int NUM_HEARTS_PER_ROW = 10;
   private static final int LINE_HEIGHT = 10;
   private static final String SPACER = ": ";
   private static final float PORTAL_OVERLAY_ALPHA_MIN = 0.2F;
   private static final int HEART_SIZE = 9;
   private static final int HEART_SEPARATION = 8;
   private static final int NUM_AIR_BUBBLES = 10;
   private static final int AIR_BUBBLE_SIZE = 9;
   private static final int AIR_BUBBLE_SEPERATION = 8;
   private static final int AIR_BUBBLE_POPPING_DURATION = 2;
   private static final int EMPTY_AIR_BUBBLE_DELAY_DURATION = 1;
   private static final float AIR_BUBBLE_POP_SOUND_VOLUME_BASE = 0.5F;
   private static final float AIR_BUBBLE_POP_SOUND_VOLUME_INCREMENT = 0.1F;
   private static final float AIR_BUBBLE_POP_SOUND_PITCH_BASE = 1.0F;
   private static final float AIR_BUBBLE_POP_SOUND_PITCH_INCREMENT = 0.1F;
   private static final int NUM_AIR_BUBBLE_POPPED_BEFORE_SOUND_VOLUME_INCREASE = 3;
   private static final int NUM_AIR_BUBBLE_POPPED_BEFORE_SOUND_PITCH_INCREASE = 5;
   private static final float AUTOSAVE_FADE_SPEED_FACTOR = 0.2F;
   private static final int SAVING_INDICATOR_WIDTH_PADDING_RIGHT = 5;
   private static final int SAVING_INDICATOR_HEIGHT_PADDING_BOTTOM = 5;
   private final RandomSource random = RandomSource.create();
   private final Minecraft minecraft;
   private final ChatComponent chat;
   private int tickCount;
   @Nullable
   private Component overlayMessageString;
   private int overlayMessageTime;
   private boolean animateOverlayMessageColor;
   private boolean chatDisabledByPlayerShown;
   public float vignetteBrightness = 1.0F;
   private int toolHighlightTimer;
   private ItemStack lastToolHighlight = ItemStack.EMPTY;
   private final DebugScreenOverlay debugOverlay;
   private final SubtitleOverlay subtitleOverlay;
   private final SpectatorGui spectatorGui;
   private final PlayerTabOverlay tabList;
   private final BossHealthOverlay bossOverlay;
   private int titleTime;
   @Nullable
   private Component title;
   @Nullable
   private Component subtitle;
   private int titleFadeInTime;
   private int titleStayTime;
   private int titleFadeOutTime;
   private int lastHealth;
   private int displayHealth;
   private long lastHealthTime;
   private long healthBlinkTime;
   private int lastBubblePopSoundPlayed;
   private float autosaveIndicatorValue;
   private float lastAutosaveIndicatorValue;
   private final LayeredDraw layers = new LayeredDraw();
   private float scopeScale;
   private final Animation hotbarSelectionAnim = new Animation().setValue(0.0);
   private int lastSelectedSlot = -1;
   private final Animation expBarAnim = new Animation().setValue(0.0);
   private float lastExpProgress = -1.0F;
   private static final long SIDEBAR_REFRESH_MS = 150L;
   private Objective sidebarObjective;
   private long sidebarBuiltAt;
   private Gui$1DisplayEntry[] sidebarEntries;
   private Component sidebarTitle;
   private static final Pattern ANARCHY = Pattern.compile("⚡ Анархия-\\d+");
   private static final Pattern ANARCHY_REPL = Pattern.compile("Анархия-\\d+");
   private final Map<String, Component> spoofCache = new HashMap<>();
   private int spoofVersion = -1;
   private int[] prevColors = null;
   private int[] curColors = null;
   private long transitionStart = 0L;
   private static final long TRANSITION_MS = 600L;
   private static final Pattern COINS = Pattern.compile("Монет[^\\d]*([\\d,]+)");
   private boolean lastIsbetter = false;
   private long betterTransitionStart = 0L;
   private static final long BETTER_MS = 500L;
   private static final Animation armorAnim = new Animation().setValue(0.0);
   private static int lastArmorValue = -1;
   private final Animation healthAnim = new Animation().setValue(20.0);
   private int lastAnimHealth = -1;

   public boolean isShowingChatDisabledByPlayer() {
      return this.chatDisabledByPlayerShown && this.overlayMessageTime > 0;
   }

   public void setTitle(Component arg0_mddf1b453cffea7d5) {
      this.title = arg0_mddf1b453cffea7d5;
      this.titleTime = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime;
   }

   private void renderHotbarAndDecorations(GuiGraphics arg0_m6199e3c3c7077b19, DeltaTracker arg1_m6199e3c3c7077b19) {
      if (!this.fpvHidesHud()) {
         if (this.minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR) {
            this.spectatorGui.renderHotbar(arg0_m6199e3c3c7077b19);
         } else {
            this.renderItemHotbar(arg0_m6199e3c3c7077b19, arg1_m6199e3c3c7077b19);
         }

         int local3_4_m6199e3c3c7077b19 = arg0_m6199e3c3c7077b19.guiWidth() / 2 - 91;
         PlayerRideableJumping local4_5_m6199e3c3c7077b19 = this.minecraft.player.jumpableVehicle();
         if (local4_5_m6199e3c3c7077b19 != null) {
            this.renderJumpMeter(local4_5_m6199e3c3c7077b19, arg0_m6199e3c3c7077b19, local3_4_m6199e3c3c7077b19);
         } else if (this.isExperienceBarVisible()) {
            this.renderExperienceBar(arg0_m6199e3c3c7077b19, local3_4_m6199e3c3c7077b19);
         }

         if (this.minecraft.gameMode.canHurtPlayer()) {
            this.renderPlayerHealth(arg0_m6199e3c3c7077b19);
         }

         this.renderVehicleHealth(arg0_m6199e3c3c7077b19);
         if (this.minecraft.gameMode.getPlayerMode() != GameType.SPECTATOR) {
            this.renderSelectedItemName(arg0_m6199e3c3c7077b19);
         } else if (this.minecraft.player.isSpectator()) {
            this.spectatorGui.renderTooltip(arg0_m6199e3c3c7077b19);
         }
      }
   }

   private void renderItemHotbar(GuiGraphics arg0_md9fa5d11feb1021a, DeltaTracker arg1_md9fa5d11feb1021a) {
      Player local3_1_md9fa5d11feb1021a = this.getCameraPlayer();
      if (local3_1_md9fa5d11feb1021a != null) {
         ItemStack local4_2_md9fa5d11feb1021a;
         HumanoidArm local5_3_md9fa5d11feb1021a;
         int local6_4_md9fa5d11feb1021a;
         boolean var23;
         label54: {
            local4_2_md9fa5d11feb1021a = local3_1_md9fa5d11feb1021a.getOffhandItem();
            local5_3_md9fa5d11feb1021a = local3_1_md9fa5d11feb1021a.getMainArm().getOpposite();
            local6_4_md9fa5d11feb1021a = arg0_md9fa5d11feb1021a.guiWidth() / 2;
            int local7_5_md9fa5d11feb1021a = 182;
            int local8_6_md9fa5d11feb1021a = 91;
            arg0_md9fa5d11feb1021a.pose().pushPose();
            arg0_md9fa5d11feb1021a.pose().translate(0.0F, 0.0F, -90.0F);
            arg0_md9fa5d11feb1021a.blitSprite(
               RenderType::guiTextured, HOTBAR_SPRITE, local6_4_md9fa5d11feb1021a - 91, arg0_md9fa5d11feb1021a.guiHeight() - 22, 182, 22
            );
            if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
               BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
               if (BetterMinecraft.enhancementOptions.isSelected("Хотбар")) {
                  var23 = true;
                  break label54;
               }
            }

            var23 = false;
         }

         boolean local9_9_md9fa5d11feb1021a = var23;
         if (local9_9_md9fa5d11feb1021a) {
            int local10_10_md9fa5d11feb1021a = local3_1_md9fa5d11feb1021a.getInventory().selected;
            if (this.lastSelectedSlot != local10_10_md9fa5d11feb1021a) {
               this.hotbarSelectionAnim.animate(local10_10_md9fa5d11feb1021a * 20.0, 0.15, Easings.EXPO_OUT);
               this.lastSelectedSlot = local10_10_md9fa5d11feb1021a;
            }

            this.hotbarSelectionAnim.update();
            int local11_12_md9fa5d11feb1021a = (int)Math.round(this.hotbarSelectionAnim.getValue());
            arg0_md9fa5d11feb1021a.blitSprite(
               RenderType::guiTextured,
               HOTBAR_SELECTION_SPRITE,
               local6_4_md9fa5d11feb1021a - 91 - 1 + local11_12_md9fa5d11feb1021a,
               arg0_md9fa5d11feb1021a.guiHeight() - 22 - 1,
               24,
               23
            );
         } else {
            arg0_md9fa5d11feb1021a.blitSprite(
               RenderType::guiTextured,
               HOTBAR_SELECTION_SPRITE,
               local6_4_md9fa5d11feb1021a - 91 - 1 + local3_1_md9fa5d11feb1021a.getInventory().selected * 20,
               arg0_md9fa5d11feb1021a.guiHeight() - 22 - 1,
               24,
               23
            );
         }

         if (!local4_2_md9fa5d11feb1021a.isEmpty()) {
            if (local5_3_md9fa5d11feb1021a == HumanoidArm.LEFT) {
               arg0_md9fa5d11feb1021a.blitSprite(
                  RenderType::guiTextured, HOTBAR_OFFHAND_LEFT_SPRITE, local6_4_md9fa5d11feb1021a - 91 - 29, arg0_md9fa5d11feb1021a.guiHeight() - 23, 29, 24
               );
            } else {
               arg0_md9fa5d11feb1021a.blitSprite(
                  RenderType::guiTextured, HOTBAR_OFFHAND_RIGHT_SPRITE, local6_4_md9fa5d11feb1021a + 91, arg0_md9fa5d11feb1021a.guiHeight() - 23, 29, 24
               );
            }
         }

         arg0_md9fa5d11feb1021a.pose().popPose();
         int local10_18_md9fa5d11feb1021a = 1;

         for (int local11_19_md9fa5d11feb1021a = 0; local11_19_md9fa5d11feb1021a < 9; local11_19_md9fa5d11feb1021a++) {
            int local12_20_md9fa5d11feb1021a = local6_4_md9fa5d11feb1021a - 90 + local11_19_md9fa5d11feb1021a * 20 + 2;
            int local13_21_md9fa5d11feb1021a = arg0_md9fa5d11feb1021a.guiHeight() - 16 - 3;
            this.renderSlot(
               arg0_md9fa5d11feb1021a,
               local12_20_md9fa5d11feb1021a,
               local13_21_md9fa5d11feb1021a,
               arg1_md9fa5d11feb1021a,
               local3_1_md9fa5d11feb1021a,
               local3_1_md9fa5d11feb1021a.getInventory().items.get(local11_19_md9fa5d11feb1021a),
               local10_18_md9fa5d11feb1021a++
            );
         }

         if (!local4_2_md9fa5d11feb1021a.isEmpty()) {
            int local11_24_md9fa5d11feb1021a = arg0_md9fa5d11feb1021a.guiHeight() - 16 - 3;
            if (local5_3_md9fa5d11feb1021a == HumanoidArm.LEFT) {
               this.renderSlot(
                  arg0_md9fa5d11feb1021a,
                  local6_4_md9fa5d11feb1021a - 91 - 26,
                  local11_24_md9fa5d11feb1021a,
                  arg1_md9fa5d11feb1021a,
                  local3_1_md9fa5d11feb1021a,
                  local4_2_md9fa5d11feb1021a,
                  local10_18_md9fa5d11feb1021a++
               );
            } else {
               this.renderSlot(
                  arg0_md9fa5d11feb1021a,
                  local6_4_md9fa5d11feb1021a + 91 + 10,
                  local11_24_md9fa5d11feb1021a,
                  arg1_md9fa5d11feb1021a,
                  local3_1_md9fa5d11feb1021a,
                  local4_2_md9fa5d11feb1021a,
                  local10_18_md9fa5d11feb1021a++
               );
            }
         }

         if (this.minecraft.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR) {
            float local11_27_md9fa5d11feb1021a = this.minecraft.player.getAttackStrengthScale(0.0F);
            if (local11_27_md9fa5d11feb1021a < 1.0F) {
               int local12_28_md9fa5d11feb1021a = arg0_md9fa5d11feb1021a.guiHeight() - 20;
               int local13_29_md9fa5d11feb1021a = local6_4_md9fa5d11feb1021a + 91 + 6;
               if (local5_3_md9fa5d11feb1021a == HumanoidArm.RIGHT) {
                  local13_29_md9fa5d11feb1021a = local6_4_md9fa5d11feb1021a - 91 - 22;
               }

               int local14_31_md9fa5d11feb1021a = (int)(local11_27_md9fa5d11feb1021a * 19.0F);
               arg0_md9fa5d11feb1021a.blitSprite(
                  RenderType::guiTextured, HOTBAR_ATTACK_INDICATOR_BACKGROUND_SPRITE, local13_29_md9fa5d11feb1021a, local12_28_md9fa5d11feb1021a, 18, 18
               );
               arg0_md9fa5d11feb1021a.blitSprite(
                  RenderType::guiTextured,
                  HOTBAR_ATTACK_INDICATOR_PROGRESS_SPRITE,
                  18,
                  18,
                  0,
                  18 - local14_31_md9fa5d11feb1021a,
                  local13_29_md9fa5d11feb1021a,
                  local12_28_md9fa5d11feb1021a + 18 - local14_31_md9fa5d11feb1021a,
                  18,
                  local14_31_md9fa5d11feb1021a
               );
            }
         }
      }
   }

   private static boolean hasBorder(String arg0_m630ac5e9a2ff24b4) {
      for (int local1_1_m630ac5e9a2ff24b4 = 0; local1_1_m630ac5e9a2ff24b4 < arg0_m630ac5e9a2ff24b4.length(); local1_1_m630ac5e9a2ff24b4++) {
         if (isBorderChar(arg0_m630ac5e9a2ff24b4.charAt(local1_1_m630ac5e9a2ff24b4))) {
            return true;
         }
      }

      return false;
   }

   private static boolean isBorderChar(char arg0_m0e40bfda1e14eeed) {
      return arg0_m0e40bfda1e14eeed >= 9552 && arg0_m0e40bfda1e14eeed <= 9580;
   }

   private void renderCameraOverlays(GuiGraphics arg0_mbca5b87e0a6f058d, DeltaTracker arg1_mbca5b87e0a6f058d) {
      BritvaClient.getInstance()
         .getEventBus()
         .post(new RenderEvent.HudRenderEvent.PreCameraOverlayRenderEvent(MinecraftAccess.partialTick, arg0_mbca5b87e0a6f058d, this.minecraft.getWindow()));
      if (Minecraft.useFancyGraphics() && sg.ShaderPackManager.shouldRenderVignette()) {
         this.renderVignette(arg0_mbca5b87e0a6f058d, this.minecraft.getCameraEntity());
      }

      float local3_2_mbca5b87e0a6f058d = arg1_mbca5b87e0a6f058d.getGameTimeDeltaTicks();
      this.scopeScale = Mth.lerp(0.5F * local3_2_mbca5b87e0a6f058d, this.scopeScale, 1.125F);
      if (this.minecraft.options.getCameraType().isFirstPerson()) {
         if (this.minecraft.player.isScoping()) {
            this.renderSpyglassOverlay(arg0_mbca5b87e0a6f058d, this.scopeScale);
         } else {
            this.scopeScale = 0.5F;

            for (EquipmentSlot local7_5_mbca5b87e0a6f058d : EquipmentSlot.values()) {
               ItemStack local8_6_mbca5b87e0a6f058d = this.minecraft.player.getItemBySlot(local7_5_mbca5b87e0a6f058d);
               Equippable local9_7_mbca5b87e0a6f058d = local8_6_mbca5b87e0a6f058d.get(DataComponents.EQUIPPABLE);
               if (local9_7_mbca5b87e0a6f058d != null
                  && local9_7_mbca5b87e0a6f058d.slot() == local7_5_mbca5b87e0a6f058d
                  && local9_7_mbca5b87e0a6f058d.cameraOverlay().isPresent()) {
                  this.renderTextureOverlay(
                     arg0_mbca5b87e0a6f058d,
                     local9_7_mbca5b87e0a6f058d.cameraOverlay().get().withPath(arg0_mdbef7884d3d5b2b8 -> "textures/" + arg0_mdbef7884d3d5b2b8 + ".png"),
                     1.0F
                  );
               }
            }
         }
      }

      if (this.minecraft.player.getTicksFrozen() > 0) {
         this.renderTextureOverlay(arg0_mbca5b87e0a6f058d, POWDER_SNOW_OUTLINE_LOCATION, this.minecraft.player.getPercentFrozen());
      }

      float local4_11_mbca5b87e0a6f058d = Mth.lerp(
         arg1_mbca5b87e0a6f058d.getGameTimeDeltaPartialTick(false),
         this.minecraft.player.oSpinningEffectIntensity,
         this.minecraft.player.spinningEffectIntensity
      );
      if (local4_11_mbca5b87e0a6f058d > 0.0F) {
         if (!this.minecraft.player.hasEffect(MobEffects.CONFUSION)) {
            this.renderPortalOverlay(arg0_mbca5b87e0a6f058d, local4_11_mbca5b87e0a6f058d);
         } else {
            float local5_13_mbca5b87e0a6f058d = this.minecraft.options.screenEffectScale().get().floatValue();
            if (local5_13_mbca5b87e0a6f058d < 1.0F) {
               float local6_14_mbca5b87e0a6f058d = local4_11_mbca5b87e0a6f058d * (1.0F - local5_13_mbca5b87e0a6f058d);
               this.renderConfusionOverlay(arg0_mbca5b87e0a6f058d, local6_14_mbca5b87e0a6f058d);
            }
         }
      }

      this.renderColdOverlay(arg0_mbca5b87e0a6f058d);
      sg.AnimeAuraRenderer.renderOverlay(arg0_mbca5b87e0a6f058d);
      if (!this.minecraft.options.hideGui && this.minecraft.level != null) {
         arg0_mbca5b87e0a6f058d.flush();
         arg0_mbca5b87e0a6f058d.pose().pushPose();
         BritvaClient.getInstance()
            .getEventBus()
            .post(new RenderEvent.HudRenderEvent.PostCameraOverlayRenderEvent(MinecraftAccess.partialTick, arg0_mbca5b87e0a6f058d, this.minecraft.getWindow()));
         BritvaClient.getInstance()
            .getEventBus()
            .post(
               new RenderEvent.HudRenderEvent.HudElementsRenderEvent(
                  MinecraftAccess.partialTick, arg0_mbca5b87e0a6f058d, this.minecraft.screen instanceof ChatScreen, this.minecraft.getWindow()
               )
            );
         arg0_mbca5b87e0a6f058d.pose().popPose();
         arg0_mbca5b87e0a6f058d.flush();
      }
   }

   public void clearCache() {
      this.debugOverlay.clearChunkCache();
   }

   public void setTimes(int arg0_m47b0354abcf06973, int arg1_m47b0354abcf06973, int arg2_m47b0354abcf06973) {
      if (arg0_m47b0354abcf06973 >= 0) {
         this.titleFadeInTime = arg0_m47b0354abcf06973;
      }

      if (arg1_m47b0354abcf06973 >= 0) {
         this.titleStayTime = arg1_m47b0354abcf06973;
      }

      if (arg2_m47b0354abcf06973 >= 0) {
         this.titleFadeOutTime = arg2_m47b0354abcf06973;
      }

      if (this.titleTime > 0) {
         this.titleTime = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime;
      }
   }

   private void renderPortalOverlay(GuiGraphics arg0_m119f205b807fd024, float arg1_m119f205b807fd024) {
      if (arg1_m119f205b807fd024 < 1.0F) {
         arg1_m119f205b807fd024 *= arg1_m119f205b807fd024;
         arg1_m119f205b807fd024 *= arg1_m119f205b807fd024;
         arg1_m119f205b807fd024 = arg1_m119f205b807fd024 * 0.8F + 0.2F;
      }

      int local3_2_m119f205b807fd024 = ARGB.white(arg1_m119f205b807fd024);
      TextureAtlasSprite local4_3_m119f205b807fd024 = this.minecraft
         .getBlockRenderer()
         .getBlockModelShaper()
         .getParticleIcon(Blocks.NETHER_PORTAL.defaultBlockState());
      arg0_m119f205b807fd024.blitSprite(
         RenderType::guiTexturedOverlay,
         local4_3_m119f205b807fd024,
         0,
         0,
         arg0_m119f205b807fd024.guiWidth(),
         arg0_m119f205b807fd024.guiHeight(),
         local3_2_m119f205b807fd024
      );
   }

   private void playAirBubblePoppedSound(int arg0_ma8556ae1562ed999, Player arg1_ma8556ae1562ed999, int arg2_ma8556ae1562ed999) {
      if (this.lastBubblePopSoundPlayed != arg0_ma8556ae1562ed999) {
         float local4_1_ma8556ae1562ed999 = 0.5F + 0.1F * Math.max(0, arg2_ma8556ae1562ed999 - 3 + 1);
         float local5_2_ma8556ae1562ed999 = 1.0F + 0.1F * Math.max(0, arg2_ma8556ae1562ed999 - 5 + 1);
         arg1_ma8556ae1562ed999.playSound(SoundEvents.BUBBLE_POP, local4_1_ma8556ae1562ed999, local5_2_ma8556ae1562ed999);
         this.lastBubblePopSoundPlayed = arg0_ma8556ae1562ed999;
      }
   }

   public void onDisconnected() {
      this.tabList.reset();
      this.bossOverlay.reset();
      this.minecraft.getToastManager().clear();
      this.debugOverlay.reset();
      this.chat.clearMessages(true);
      this.clearTitles();
      this.resetTitleTimes();
   }

   private int getAirBubbleYLine(int arg0_m293ba39b48726298, int arg1_m293ba39b48726298) {
      int local3_1_m293ba39b48726298 = this.getVisibleVehicleHeartRows(arg0_m293ba39b48726298) - 1;
      return arg1_m293ba39b48726298 - local3_1_m293ba39b48726298 * 10;
   }

   private Component transformUncached(
      Component arg0_m804e1090c2da7931,
      String arg1_m804e1090c2da7931,
      InfoSpoof arg2_m804e1090c2da7931,
      BetterMinecraft arg3_m804e1090c2da7931,
      boolean arg4_m804e1090c2da7931,
      boolean arg5_m804e1090c2da7931,
      boolean arg6_m804e1090c2da7931,
      boolean arg7_m804e1090c2da7931,
      boolean arg8_m804e1090c2da7931,
      boolean arg9_m804e1090c2da7931
   ) {
      float local11_1_m804e1090c2da7931 = this.betterBlend(arg7_m804e1090c2da7931);
      if (arg9_m804e1090c2da7931) {
         Component local12_2_m804e1090c2da7931 = this.buildCoinsComponent(
            arg0_m804e1090c2da7931, arg0_m804e1090c2da7931.getStyle(), arg3_m804e1090c2da7931, arg7_m804e1090c2da7931
         );
         return arg6_m804e1090c2da7931 ? this.colorBordersBlend(local12_2_m804e1090c2da7931, local11_1_m804e1090c2da7931) : local12_2_m804e1090c2da7931;
      }

      if ((arg4_m804e1090c2da7931 || arg8_m804e1090c2da7931) && ANARCHY.matcher(arg1_m804e1090c2da7931).matches()) {
         Component local12_7_m804e1090c2da7931 = this.buildAnarchyBlend(
            arg0_m804e1090c2da7931, arg2_m804e1090c2da7931, arg4_m804e1090c2da7931, local11_1_m804e1090c2da7931
         );
         return arg6_m804e1090c2da7931 ? this.colorBordersBlend(local12_7_m804e1090c2da7931, local11_1_m804e1090c2da7931) : local12_7_m804e1090c2da7931;
      }

      if (arg5_m804e1090c2da7931) {
         if (arg1_m804e1090c2da7931.indexOf("Ранг:") >= 0
            || arg0_m804e1090c2da7931.getSiblings().stream().anyMatch(arg0_m51ea82c2d2672665 -> arg0_m51ea82c2d2672665.getString().contains("Ранг:"))) {
            Component local12_12_m804e1090c2da7931 = this.buildRankComponent(arg0_m804e1090c2da7931, arg0_m804e1090c2da7931.getStyle(), arg2_m804e1090c2da7931);
            return arg6_m804e1090c2da7931 ? this.colorBordersBlend(local12_12_m804e1090c2da7931, local11_1_m804e1090c2da7931) : local12_12_m804e1090c2da7931;
         }

         if (arg1_m804e1090c2da7931.indexOf("Донат") >= 0
            || arg1_m804e1090c2da7931.indexOf("/don") >= 0
            || arg0_m804e1090c2da7931.getSiblings().stream().anyMatch(arg0_m16a6038e27f720c4 -> {
               String local1_1_m16a6038e27f720c4 = arg0_m16a6038e27f720c4.getString();
               return local1_1_m16a6038e27f720c4.contains("Донат") || local1_1_m16a6038e27f720c4.contains("/don");
            })) {
            Component local12_17_m804e1090c2da7931 = this.buildDonatComponent(arg0_m804e1090c2da7931, arg0_m804e1090c2da7931.getStyle());
            return arg6_m804e1090c2da7931 ? this.colorBordersBlend(local12_17_m804e1090c2da7931, local11_1_m804e1090c2da7931) : local12_17_m804e1090c2da7931;
         }
      }

      return arg6_m804e1090c2da7931 ? this.colorBordersBlend(arg0_m804e1090c2da7931, local11_1_m804e1090c2da7931) : arg0_m804e1090c2da7931;
   }

   private int computeSpoofVersion(InfoSpoof arg0_m43b45819ccd64346) {
      int local2_3_m43b45819ccd64346 = arg0_m43b45819ccd64346.isEnabled() ? 1 : 0;
      local2_3_m43b45819ccd64346 = local2_3_m43b45819ccd64346 * 31 + (arg0_m43b45819ccd64346.spoofTargets.isSelected("Анку") ? 1 : 0);
      local2_3_m43b45819ccd64346 = local2_3_m43b45819ccd64346 * 31 + (arg0_m43b45819ccd64346.spoofTargets.isSelected("Донат") ? 1 : 0);
      return local2_3_m43b45819ccd64346 * 31 + arg0_m43b45819ccd64346.replacementAnarchy.getValue().hashCode();
   }

   public void resetTitleTimes() {
      this.titleFadeInTime = 10;
      this.titleStayTime = 70;
      this.titleFadeOutTime = 20;
   }

   private Component buildCoinsComponent(
      Component arg0_m8a7285441cceaa5b, Style arg1_m8a7285441cceaa5b, BetterMinecraft arg2_m8a7285441cceaa5b, boolean arg3_m8a7285441cceaa5b
   ) {
      MutableComponent local5_1_m8a7285441cceaa5b = Component.literal("").setStyle(arg1_m8a7285441cceaa5b);
      String local6_2_m8a7285441cceaa5b = contentString(arg0_m8a7285441cceaa5b);
      if (!local6_2_m8a7285441cceaa5b.isEmpty()) {
         String local7_3_m8a7285441cceaa5b = this.applyCoinsAnimated(local6_2_m8a7285441cceaa5b, arg2_m8a7285441cceaa5b, arg3_m8a7285441cceaa5b);
         local5_1_m8a7285441cceaa5b.append(Component.literal(local7_3_m8a7285441cceaa5b).setStyle(arg0_m8a7285441cceaa5b.getStyle()));
      }

      for (Component local8_6_m8a7285441cceaa5b : arg0_m8a7285441cceaa5b.getSiblings()) {
         local5_1_m8a7285441cceaa5b.append(
            this.buildCoinsComponent(local8_6_m8a7285441cceaa5b, local8_6_m8a7285441cceaa5b.getStyle(), arg2_m8a7285441cceaa5b, arg3_m8a7285441cceaa5b)
         );
      }

      return local5_1_m8a7285441cceaa5b;
   }

   private String replaceAnarchyAnimated(String arg0_mf4c1f0bc493bce57, InfoSpoof arg1_mf4c1f0bc493bce57) {
      Matcher local3_1_mf4c1f0bc493bce57 = ANARCHY_REPL.matcher(arg0_mf4c1f0bc493bce57);
      if (!local3_1_mf4c1f0bc493bce57.find()) {
         return arg0_mf4c1f0bc493bce57;
      }

      String local4_3_mf4c1f0bc493bce57 = local3_1_mf4c1f0bc493bce57.group().replaceAll("\\D+", "");
      String local5_4_mf4c1f0bc493bce57 = arg1_mf4c1f0bc493bce57.replacementAnarchy.getValue();
      String local6_5_mf4c1f0bc493bce57 = arg1_mf4c1f0bc493bce57.animateAnarchy(local4_3_mf4c1f0bc493bce57, local5_4_mf4c1f0bc493bce57);
      return local3_1_mf4c1f0bc493bce57.replaceAll(Matcher.quoteReplacement("Анархия-" + local6_5_mf4c1f0bc493bce57));
   }

   private void appendColoredBordersBlend(
      MutableComponent arg0_mb289c9c8b6abbc43, String arg1_mb289c9c8b6abbc43, Style arg2_mb289c9c8b6abbc43, float arg3_mb289c9c8b6abbc43
   ) {
      int local5_1_mb289c9c8b6abbc43 = 0;
      int local6_2_mb289c9c8b6abbc43 = arg1_mb289c9c8b6abbc43.length();

      while (local5_1_mb289c9c8b6abbc43 < local6_2_mb289c9c8b6abbc43) {
         boolean local7_3_mb289c9c8b6abbc43 = isBorderChar(arg1_mb289c9c8b6abbc43.charAt(local5_1_mb289c9c8b6abbc43));
         int local8_4_mb289c9c8b6abbc43 = local5_1_mb289c9c8b6abbc43;

         while (
            local5_1_mb289c9c8b6abbc43 < local6_2_mb289c9c8b6abbc43
               && isBorderChar(arg1_mb289c9c8b6abbc43.charAt(local5_1_mb289c9c8b6abbc43)) == local7_3_mb289c9c8b6abbc43
         ) {
            local5_1_mb289c9c8b6abbc43++;
         }

         String local9_6_mb289c9c8b6abbc43 = arg1_mb289c9c8b6abbc43.substring(local8_4_mb289c9c8b6abbc43, local5_1_mb289c9c8b6abbc43);
         if (local7_3_mb289c9c8b6abbc43) {
            int local10_9_mb289c9c8b6abbc43 = arg2_mb289c9c8b6abbc43.getColor() != null ? arg2_mb289c9c8b6abbc43.getColor().getValue() & 16777215 : 16777215;
            int[] local11_12_mb289c9c8b6abbc43 = this.curColors != null ? this.curColors : ThemeManager.getInstance().getSelected().colors();
            int local12_13_mb289c9c8b6abbc43 = this.sampleGradient(local11_12_mb289c9c8b6abbc43, 0.0F);
            if (this.themeTransitioning() && this.prevColors != null) {
               float local13_14_mb289c9c8b6abbc43 = (float)(System.currentTimeMillis() - this.transitionStart) / 600.0F;
               if (local13_14_mb289c9c8b6abbc43 > 1.0F) {
                  local13_14_mb289c9c8b6abbc43 = 1.0F;
               }

               local13_14_mb289c9c8b6abbc43 = local13_14_mb289c9c8b6abbc43 * local13_14_mb289c9c8b6abbc43 * (3.0F - 2.0F * local13_14_mb289c9c8b6abbc43);
               local12_13_mb289c9c8b6abbc43 = this.lerpColor(
                  this.sampleGradient(this.prevColors, 0.0F), local12_13_mb289c9c8b6abbc43, local13_14_mb289c9c8b6abbc43
               );
            }

            int local13_17_mb289c9c8b6abbc43 = this.lerpColor(local10_9_mb289c9c8b6abbc43, local12_13_mb289c9c8b6abbc43, arg3_mb289c9c8b6abbc43);
            arg0_mb289c9c8b6abbc43.append(
               Component.literal(local9_6_mb289c9c8b6abbc43).setStyle(arg2_mb289c9c8b6abbc43.withColor(local13_17_mb289c9c8b6abbc43 & 16777215))
            );
         } else {
            arg0_mb289c9c8b6abbc43.append(Component.literal(local9_6_mb289c9c8b6abbc43).setStyle(arg2_mb289c9c8b6abbc43));
         }
      }
   }

   private void renderVehicleHealth(GuiGraphics arg0_mb775e8fba81ac5f9) {
      LivingEntity local2_1_mb775e8fba81ac5f9 = this.getPlayerVehicleWithHealth();
      if (local2_1_mb775e8fba81ac5f9 != null) {
         int local3_2_mb775e8fba81ac5f9 = this.getVehicleMaxHearts(local2_1_mb775e8fba81ac5f9);
         if (local3_2_mb775e8fba81ac5f9 != 0) {
            int local4_3_mb775e8fba81ac5f9 = (int)Math.ceil(local2_1_mb775e8fba81ac5f9.getHealth());
            Profiler.get().popPush("mountHealth");
            int local5_4_mb775e8fba81ac5f9 = arg0_mb775e8fba81ac5f9.guiHeight() - 39;
            int local6_5_mb775e8fba81ac5f9 = arg0_mb775e8fba81ac5f9.guiWidth() / 2 + 91;
            int local7_6_mb775e8fba81ac5f9 = local5_4_mb775e8fba81ac5f9;

            for (int local8_7_mb775e8fba81ac5f9 = 0; local3_2_mb775e8fba81ac5f9 > 0; local8_7_mb775e8fba81ac5f9 += 20) {
               int local9_8_mb775e8fba81ac5f9 = Math.min(local3_2_mb775e8fba81ac5f9, 10);
               local3_2_mb775e8fba81ac5f9 -= local9_8_mb775e8fba81ac5f9;

               for (int local10_9_mb775e8fba81ac5f9 = 0; local10_9_mb775e8fba81ac5f9 < local9_8_mb775e8fba81ac5f9; local10_9_mb775e8fba81ac5f9++) {
                  int local11_10_mb775e8fba81ac5f9 = local6_5_mb775e8fba81ac5f9 - local10_9_mb775e8fba81ac5f9 * 8 - 9;
                  arg0_mb775e8fba81ac5f9.blitSprite(
                     RenderType::guiTextured, HEART_VEHICLE_CONTAINER_SPRITE, local11_10_mb775e8fba81ac5f9, local7_6_mb775e8fba81ac5f9, 9, 9
                  );
                  if (local10_9_mb775e8fba81ac5f9 * 2 + 1 + local8_7_mb775e8fba81ac5f9 < local4_3_mb775e8fba81ac5f9) {
                     arg0_mb775e8fba81ac5f9.blitSprite(
                        RenderType::guiTextured, HEART_VEHICLE_FULL_SPRITE, local11_10_mb775e8fba81ac5f9, local7_6_mb775e8fba81ac5f9, 9, 9
                     );
                  }

                  if (local10_9_mb775e8fba81ac5f9 * 2 + 1 + local8_7_mb775e8fba81ac5f9 == local4_3_mb775e8fba81ac5f9) {
                     arg0_mb775e8fba81ac5f9.blitSprite(
                        RenderType::guiTextured, HEART_VEHICLE_HALF_SPRITE, local11_10_mb775e8fba81ac5f9, local7_6_mb775e8fba81ac5f9, 9, 9
                     );
                  }
               }

               local7_6_mb775e8fba81ac5f9 -= 10;
            }
         }
      }
   }

   private void drawScoreboardSidebar(GuiGraphics arg0_m2eb98de0b03955e5, Gui$1DisplayEntry[] arg1_m2eb98de0b03955e5, Component arg2_m2eb98de0b03955e5) {
      int local4_1_m2eb98de0b03955e5 = this.getFont().width(arg2_m2eb98de0b03955e5);
      int local5_2_m2eb98de0b03955e5 = local4_1_m2eb98de0b03955e5;
      int local6_3_m2eb98de0b03955e5 = this.getFont().width(": ");

      for (Gui$1DisplayEntry local10_5_m2eb98de0b03955e5 : arg1_m2eb98de0b03955e5) {
         local5_2_m2eb98de0b03955e5 = Math.max(
            local5_2_m2eb98de0b03955e5,
            this.getFont().width(local10_5_m2eb98de0b03955e5.name())
               + (local10_5_m2eb98de0b03955e5.scoreWidth() > 0 ? local6_3_m2eb98de0b03955e5 + local10_5_m2eb98de0b03955e5.scoreWidth() : 0)
         );
      }

      int local7_10_m2eb98de0b03955e5 = arg1_m2eb98de0b03955e5.length;
      int local8_11_m2eb98de0b03955e5 = local7_10_m2eb98de0b03955e5 * 9;
      int local9_12_m2eb98de0b03955e5 = arg0_m2eb98de0b03955e5.guiHeight() / 2 + local8_11_m2eb98de0b03955e5 / 3;
      int local10_13_m2eb98de0b03955e5 = 3;
      int local11_14_m2eb98de0b03955e5 = arg0_m2eb98de0b03955e5.guiWidth() - local5_2_m2eb98de0b03955e5 - 3;
      int local12_15_m2eb98de0b03955e5 = arg0_m2eb98de0b03955e5.guiWidth() - 3 + 2;
      int local13_16_m2eb98de0b03955e5 = this.minecraft.options.getBackgroundColor(0.3F);
      int local14_17_m2eb98de0b03955e5 = this.minecraft.options.getBackgroundColor(0.4F);
      int local15_18_m2eb98de0b03955e5 = local9_12_m2eb98de0b03955e5 - local7_10_m2eb98de0b03955e5 * 9;
      arg0_m2eb98de0b03955e5.fill(
         local11_14_m2eb98de0b03955e5 - 2,
         local15_18_m2eb98de0b03955e5 - 9 - 1,
         local12_15_m2eb98de0b03955e5,
         local15_18_m2eb98de0b03955e5 - 1,
         local14_17_m2eb98de0b03955e5
      );
      arg0_m2eb98de0b03955e5.fill(
         local11_14_m2eb98de0b03955e5 - 2,
         local15_18_m2eb98de0b03955e5 - 1,
         local12_15_m2eb98de0b03955e5,
         local9_12_m2eb98de0b03955e5,
         local13_16_m2eb98de0b03955e5
      );
      arg0_m2eb98de0b03955e5.drawString(
         this.getFont(),
         arg2_m2eb98de0b03955e5,
         local11_14_m2eb98de0b03955e5 + local5_2_m2eb98de0b03955e5 / 2 - local4_1_m2eb98de0b03955e5 / 2,
         local15_18_m2eb98de0b03955e5 - 9,
         -1,
         false
      );

      for (int local16_19_m2eb98de0b03955e5 = 0; local16_19_m2eb98de0b03955e5 < local7_10_m2eb98de0b03955e5; local16_19_m2eb98de0b03955e5++) {
         Gui$1DisplayEntry local17_20_m2eb98de0b03955e5 = arg1_m2eb98de0b03955e5[local16_19_m2eb98de0b03955e5];
         int local18_21_m2eb98de0b03955e5 = local9_12_m2eb98de0b03955e5 - (local7_10_m2eb98de0b03955e5 - local16_19_m2eb98de0b03955e5) * 9;
         arg0_m2eb98de0b03955e5.drawString(
            this.getFont(), local17_20_m2eb98de0b03955e5.name(), local11_14_m2eb98de0b03955e5, local18_21_m2eb98de0b03955e5, -1, false
         );
         arg0_m2eb98de0b03955e5.drawString(
            this.getFont(),
            local17_20_m2eb98de0b03955e5.score(),
            local12_15_m2eb98de0b03955e5 - local17_20_m2eb98de0b03955e5.scoreWidth(),
            local18_21_m2eb98de0b03955e5,
            -1,
            false
         );
      }
   }

   private String applyCoinsAnimated(String arg0_m595b5ee78e71a0b0, BetterMinecraft arg1_m595b5ee78e71a0b0, boolean arg2_m595b5ee78e71a0b0) {
      try {
         Matcher local4_1_m595b5ee78e71a0b0 = Pattern.compile("\\d{1,3}(?:,\\d{3})+|\\d{4,}").matcher(arg0_m595b5ee78e71a0b0);
         if (!local4_1_m595b5ee78e71a0b0.find()) {
            return arg0_m595b5ee78e71a0b0;
         }

         String local5_4_m595b5ee78e71a0b0 = local4_1_m595b5ee78e71a0b0.group().replace(",", "");
         if (local5_4_m595b5ee78e71a0b0.isEmpty()) {
            return arg0_m595b5ee78e71a0b0;
         }

         long local6_7_m595b5ee78e71a0b0 = Long.parseLong(local5_4_m595b5ee78e71a0b0);
         String local8_8_m595b5ee78e71a0b0 = arg1_m595b5ee78e71a0b0.formatAnimatedNumber(local6_7_m595b5ee78e71a0b0, arg2_m595b5ee78e71a0b0);
         return new StringBuilder(arg0_m595b5ee78e71a0b0)
            .replace(local4_1_m595b5ee78e71a0b0.start(), local4_1_m595b5ee78e71a0b0.end(), local8_8_m595b5ee78e71a0b0)
            .toString();
      } catch (Throwable local4_11_m595b5ee78e71a0b0) {
         local4_11_m595b5ee78e71a0b0.printStackTrace();
         return arg0_m595b5ee78e71a0b0;
      }
   }

   private static int getEmptyBubbleDelayDuration(int arg0_meb143fdfb34a65c2, boolean arg1_meb143fdfb34a65c2) {
      return arg0_meb143fdfb34a65c2 != 0 && arg1_meb143fdfb34a65c2 ? 1 : 0;
   }

   private boolean betterTransitioning() {
      return System.currentTimeMillis() - this.betterTransitionStart < 500L;
   }

   private MutableComponent gradientBlend(String arg0_m8005a2823f3ef3f3, Style arg1_m8005a2823f3ef3f3, float arg2_m8005a2823f3ef3f3) {
      MutableComponent local4_1_m8005a2823f3ef3f3 = Component.literal("").setStyle(arg1_m8005a2823f3ef3f3);
      int local5_2_m8005a2823f3ef3f3 = arg0_m8005a2823f3ef3f3.length();
      if (local5_2_m8005a2823f3ef3f3 == 0) {
         return local4_1_m8005a2823f3ef3f3;
      }

      int local6_6_m8005a2823f3ef3f3 = arg1_m8005a2823f3ef3f3.getColor() != null ? arg1_m8005a2823f3ef3f3.getColor().getValue() & 16777215 : 16777215;
      int[] local7_9_m8005a2823f3ef3f3 = this.curColors != null ? this.curColors : ThemeManager.getInstance().getSelected().colors();
      boolean local8_10_m8005a2823f3ef3f3 = this.themeTransitioning();
      float local9_11_m8005a2823f3ef3f3 = 1.0F;
      if (local8_10_m8005a2823f3ef3f3) {
         local9_11_m8005a2823f3ef3f3 = (float)(System.currentTimeMillis() - this.transitionStart) / 600.0F;
         if (local9_11_m8005a2823f3ef3f3 > 1.0F) {
            local9_11_m8005a2823f3ef3f3 = 1.0F;
         }

         local9_11_m8005a2823f3ef3f3 = local9_11_m8005a2823f3ef3f3 * local9_11_m8005a2823f3ef3f3 * (3.0F - 2.0F * local9_11_m8005a2823f3ef3f3);
      }

      for (int local10_14_m8005a2823f3ef3f3 = 0; local10_14_m8005a2823f3ef3f3 < local5_2_m8005a2823f3ef3f3; local10_14_m8005a2823f3ef3f3++) {
         float local11_17_m8005a2823f3ef3f3 = local5_2_m8005a2823f3ef3f3 == 1 ? 0.0F : (float)local10_14_m8005a2823f3ef3f3 / (local5_2_m8005a2823f3ef3f3 - 1);
         int local12_18_m8005a2823f3ef3f3 = this.sampleGradient(local7_9_m8005a2823f3ef3f3, local11_17_m8005a2823f3ef3f3);
         if (local8_10_m8005a2823f3ef3f3 && this.prevColors != null) {
            local12_18_m8005a2823f3ef3f3 = this.lerpColor(
               this.sampleGradient(this.prevColors, local11_17_m8005a2823f3ef3f3), local12_18_m8005a2823f3ef3f3, local9_11_m8005a2823f3ef3f3
            );
         }

         int local13_20_m8005a2823f3ef3f3 = this.lerpColor(local6_6_m8005a2823f3ef3f3, local12_18_m8005a2823f3ef3f3, arg2_m8005a2823f3ef3f3);
         local4_1_m8005a2823f3ef3f3.append(
            Component.literal(String.valueOf(arg0_m8005a2823f3ef3f3.charAt(local10_14_m8005a2823f3ef3f3)))
               .setStyle(arg1_m8005a2823f3ef3f3.withColor(local13_20_m8005a2823f3ef3f3 & 16777215))
         );
      }

      return local4_1_m8005a2823f3ef3f3;
   }

   private void renderScoreboardSidebar(GuiGraphics arg0_m423dfc60a672e2db, DeltaTracker arg1_m423dfc60a672e2db) {
      Scoreboard local3_1_m423dfc60a672e2db = this.minecraft.level.getScoreboard();
      Objective local4_2_m423dfc60a672e2db = null;
      PlayerTeam local5_3_m423dfc60a672e2db = local3_1_m423dfc60a672e2db.getPlayersTeam(this.minecraft.player.getScoreboardName());
      if (local5_3_m423dfc60a672e2db != null) {
         DisplaySlot local6_4_m423dfc60a672e2db = DisplaySlot.teamColorToSlot(local5_3_m423dfc60a672e2db.getColor());
         if (local6_4_m423dfc60a672e2db != null) {
            local4_2_m423dfc60a672e2db = local3_1_m423dfc60a672e2db.getDisplayObjective(local6_4_m423dfc60a672e2db);
         }
      }

      Objective local6_8_m423dfc60a672e2db = local4_2_m423dfc60a672e2db != null
         ? local4_2_m423dfc60a672e2db
         : local3_1_m423dfc60a672e2db.getDisplayObjective(DisplaySlot.SIDEBAR);
      if (local6_8_m423dfc60a672e2db != null) {
         this.displayScoreboardSidebar(arg0_m423dfc60a672e2db, local6_8_m423dfc60a672e2db);
      }
   }

   public Font getFont() {
      return this.minecraft.font;
   }

   private void tick() {
      if (this.overlayMessageTime > 0) {
         this.overlayMessageTime--;
      }

      if (this.titleTime > 0) {
         this.titleTime--;
         if (this.titleTime <= 0) {
            this.title = null;
            this.subtitle = null;
         }
      }

      this.tickCount++;
      Entity local1_3_m51da75086af9abdf = this.minecraft.getCameraEntity();
      if (local1_3_m51da75086af9abdf != null) {
         this.updateVignetteBrightness(local1_3_m51da75086af9abdf);
      }

      if (this.minecraft.player != null) {
         ItemStack local2_5_m51da75086af9abdf = this.minecraft.player.getInventory().getSelected();
         if (local2_5_m51da75086af9abdf.isEmpty()) {
            this.toolHighlightTimer = 0;
         } else if (this.lastToolHighlight.isEmpty()
            || !local2_5_m51da75086af9abdf.is(this.lastToolHighlight.getItem())
            || !local2_5_m51da75086af9abdf.getHoverName().equals(this.lastToolHighlight.getHoverName())) {
            this.toolHighlightTimer = (int)(40.0 * this.minecraft.options.notificationDisplayTime().get());
         } else if (this.toolHighlightTimer > 0) {
            this.toolHighlightTimer--;
         }

         this.lastToolHighlight = local2_5_m51da75086af9abdf;
      }

      this.chat.tick();
      sg.SnowEffectController.tick();
      sg.AnimeAuraRenderer.tick();
   }

   private static int getCurrentAirSupplyBubble(int arg0_m7615afe75033ab3a, int arg1_m7615afe75033ab3a, int arg2_m7615afe75033ab3a) {
      return Mth.ceil((float)((arg0_m7615afe75033ab3a + arg2_m7615afe75033ab3a) * 10) / arg1_m7615afe75033ab3a);
   }

   private String applyDonateAnimated(String arg0_md7658d823f2c60bf, InfoSpoof arg1_md7658d823f2c60bf) {
      String local3_1_md7658d823f2c60bf = arg0_md7658d823f2c60bf;
      if (local3_1_md7658d823f2c60bf.contains("Донат")) {
         String local4_2_md7658d823f2c60bf = arg1_md7658d823f2c60bf.animateDonation("Донат", "ТГК:", "don");
         local3_1_md7658d823f2c60bf = local3_1_md7658d823f2c60bf.replace("Донат", local4_2_md7658d823f2c60bf);
      }

      if (local3_1_md7658d823f2c60bf.contains("/don")) {
         String local4_4_md7658d823f2c60bf = arg1_md7658d823f2c60bf.animateDonation("/don", "@britvamyst", "donurl");
         local3_1_md7658d823f2c60bf = local3_1_md7658d823f2c60bf.replace("/don", local4_4_md7658d823f2c60bf);
      }

      return local3_1_md7658d823f2c60bf;
   }

   private void renderEffects(GuiGraphics arg0_m35793144b34ee1f5, DeltaTracker arg1_m35793144b34ee1f5) {
      if (!this.fpvHidesHud()) {
         if (!HUD.INSTANCE.get().isActiveForPrimarySession() || !HUD.INSTANCE.get().visibleElements.isSelected("Potions")) {
            Collection<MobEffectInstance> local3_3_m35793144b34ee1f5 = this.minecraft.player.getActiveEffects();
            if (!local3_3_m35793144b34ee1f5.isEmpty() && (this.minecraft.screen == null || !this.minecraft.screen.showsActiveEffects())) {
               int local4_5_m35793144b34ee1f5 = 0;
               int local5_6_m35793144b34ee1f5 = 0;
               MobEffectTextureManager local6_7_m35793144b34ee1f5 = this.minecraft.getMobEffectTextures();
               List<Runnable> local7_8_m35793144b34ee1f5 = Lists.newArrayListWithExpectedSize(local3_3_m35793144b34ee1f5.size());

               for (MobEffectInstance local9_10_m35793144b34ee1f5 : Ordering.natural().reverse().sortedCopy(local3_3_m35793144b34ee1f5)) {
                  Holder<MobEffect> local10_11_m35793144b34ee1f5 = local9_10_m35793144b34ee1f5.getEffect();
                  if (local9_10_m35793144b34ee1f5.showIcon()) {
                     int local11_12_m35793144b34ee1f5 = arg0_m35793144b34ee1f5.guiWidth();
                     int local12_13_m35793144b34ee1f5 = 1;
                     if (this.minecraft.isDemo()) {
                        local12_13_m35793144b34ee1f5 += 15;
                     }

                     if (local10_11_m35793144b34ee1f5.value().isBeneficial()) {
                        local4_5_m35793144b34ee1f5++;
                        local11_12_m35793144b34ee1f5 -= 25 * local4_5_m35793144b34ee1f5;
                     } else {
                        local5_6_m35793144b34ee1f5++;
                        local11_12_m35793144b34ee1f5 -= 25 * local5_6_m35793144b34ee1f5;
                        local12_13_m35793144b34ee1f5 += 26;
                     }

                     float local13_17_m35793144b34ee1f5 = 1.0F;
                     if (local9_10_m35793144b34ee1f5.isAmbient()) {
                        arg0_m35793144b34ee1f5.blitSprite(
                           RenderType::guiTextured, EFFECT_BACKGROUND_AMBIENT_SPRITE, local11_12_m35793144b34ee1f5, local12_13_m35793144b34ee1f5, 24, 24
                        );
                     } else {
                        arg0_m35793144b34ee1f5.blitSprite(
                           RenderType::guiTextured, EFFECT_BACKGROUND_SPRITE, local11_12_m35793144b34ee1f5, local12_13_m35793144b34ee1f5, 24, 24
                        );
                        if (local9_10_m35793144b34ee1f5.endsWithin(200)) {
                           int local14_19_m35793144b34ee1f5 = local9_10_m35793144b34ee1f5.getDuration();
                           int local15_20_m35793144b34ee1f5 = 10 - local14_19_m35793144b34ee1f5 / 20;
                           local13_17_m35793144b34ee1f5 = Mth.clamp(local14_19_m35793144b34ee1f5 / 10.0F / 5.0F * 0.5F, 0.0F, 0.5F)
                              + Mth.cos(local14_19_m35793144b34ee1f5 * (float) Math.PI / 5.0F)
                                 * Mth.clamp(local15_20_m35793144b34ee1f5 / 10.0F * 0.25F, 0.0F, 0.25F);
                           local13_17_m35793144b34ee1f5 = Mth.clamp(local13_17_m35793144b34ee1f5, 0.0F, 1.0F);
                        }
                     }

                     TextureAtlasSprite local14_22_m35793144b34ee1f5 = local6_7_m35793144b34ee1f5.get(local10_11_m35793144b34ee1f5);
                     int local15_23_m35793144b34ee1f5 = local11_12_m35793144b34ee1f5;
                     int local16_24_m35793144b34ee1f5 = local12_13_m35793144b34ee1f5;
                     float local17_25_m35793144b34ee1f5 = local13_17_m35793144b34ee1f5;
                     local7_8_m35793144b34ee1f5.add(
                        () -> {
                           int local5_1_m58c24ace1b7f05a4 = ARGB.white(local17_25_m35793144b34ee1f5);
                           arg0_m35793144b34ee1f5.blitSprite(
                              RenderType::guiTextured,
                              local14_22_m35793144b34ee1f5,
                              local15_23_m35793144b34ee1f5 + 3,
                              local16_24_m35793144b34ee1f5 + 3,
                              18,
                              18,
                              local5_1_m58c24ace1b7f05a4
                           );
                        }
                     );
                  }
               }

               local7_8_m35793144b34ee1f5.forEach(Runnable::run);
            }
         }
      }
   }

   private void tickAutosaveIndicator() {
      MinecraftServer local1_1_mcc3e5949db099387 = this.minecraft.getSingleplayerServer();
      boolean local2_4_mcc3e5949db099387 = local1_1_mcc3e5949db099387 != null && local1_1_mcc3e5949db099387.isCurrentlySaving();
      this.lastAutosaveIndicatorValue = this.autosaveIndicatorValue;
      this.autosaveIndicatorValue = Mth.lerp(0.2F, this.autosaveIndicatorValue, local2_4_mcc3e5949db099387 ? 1.0F : 0.0F);
   }

   private void renderChat(GuiGraphics arg0_mfed98448918e794e, DeltaTracker arg1_mfed98448918e794e) {
      if (!this.chat.isChatFocused()) {
         Window local3_1_mfed98448918e794e = this.minecraft.getWindow();
         int local4_2_mfed98448918e794e = Mth.floor(
            this.minecraft.mouseHandler.xpos() * local3_1_mfed98448918e794e.getGuiScaledWidth() / local3_1_mfed98448918e794e.getScreenWidth()
         );
         int local5_3_mfed98448918e794e = Mth.floor(
            this.minecraft.mouseHandler.ypos() * local3_1_mfed98448918e794e.getGuiScaledHeight() / local3_1_mfed98448918e794e.getScreenHeight()
         );
         sg.BotChatTabs.getSelectedChat()
            .render(arg0_mfed98448918e794e, sg.BotChatTabs.getChatGuiTicks(), local4_2_mfed98448918e794e, local5_3_mfed98448918e794e, false);
      }
   }

   private void renderDemoOverlay(GuiGraphics arg0_m287788e4f55c96b5, DeltaTracker arg1_m287788e4f55c96b5) {
      if (this.minecraft.isDemo()) {
         Profiler.get().push("demo");
         Component local3_1_m287788e4f55c96b5;
         if (this.minecraft.level.getGameTime() >= 120500L) {
            local3_1_m287788e4f55c96b5 = DEMO_EXPIRED_TEXT;
         } else {
            local3_1_m287788e4f55c96b5 = Component.translatable(
               "demo.remainingTime",
               StringUtil.formatTickDuration((int)(120500L - this.minecraft.level.getGameTime()), this.minecraft.level.tickRateManager().tickrate())
            );
         }

         int local4_4_m287788e4f55c96b5 = this.getFont().width(local3_1_m287788e4f55c96b5);
         int local5_5_m287788e4f55c96b5 = arg0_m287788e4f55c96b5.guiWidth() - local4_4_m287788e4f55c96b5 - 10;
         int local6_6_m287788e4f55c96b5 = 5;
         arg0_m287788e4f55c96b5.drawStringWithBackdrop(
            this.getFont(), local3_1_m287788e4f55c96b5, local5_5_m287788e4f55c96b5, 5, local4_4_m287788e4f55c96b5, -1
         );
         Profiler.get().pop();
      }
   }

   private void checkThemeChange() {
      int[] local1_1_m5a1740fbf91a6a5f = ThemeManager.getInstance().getSelected().colors();
      if (this.curColors == null) {
         this.curColors = local1_1_m5a1740fbf91a6a5f;
         this.prevColors = local1_1_m5a1740fbf91a6a5f;
      } else {
         if (!Arrays.equals(local1_1_m5a1740fbf91a6a5f, this.curColors)) {
            this.prevColors = this.curColors;
            this.curColors = local1_1_m5a1740fbf91a6a5f;
            this.transitionStart = System.currentTimeMillis();
         }
      }
   }

   private void renderFood(GuiGraphics arg0_mc1e54ef437927bae, Player arg1_mc1e54ef437927bae, int arg2_mc1e54ef437927bae, int arg3_mc1e54ef437927bae) {
      FoodData local5_1_mc1e54ef437927bae = arg1_mc1e54ef437927bae.getFoodData();
      int local6_2_mc1e54ef437927bae = local5_1_mc1e54ef437927bae.getFoodLevel();

      for (int local7_3_mc1e54ef437927bae = 0; local7_3_mc1e54ef437927bae < 10; local7_3_mc1e54ef437927bae++) {
         int local8_4_mc1e54ef437927bae = arg2_mc1e54ef437927bae;
         ResourceLocation local9_5_mc1e54ef437927bae;
         ResourceLocation local10_6_mc1e54ef437927bae;
         ResourceLocation local11_7_mc1e54ef437927bae;
         if (arg1_mc1e54ef437927bae.hasEffect(MobEffects.HUNGER)) {
            local9_5_mc1e54ef437927bae = FOOD_EMPTY_HUNGER_SPRITE;
            local10_6_mc1e54ef437927bae = FOOD_HALF_HUNGER_SPRITE;
            local11_7_mc1e54ef437927bae = FOOD_FULL_HUNGER_SPRITE;
         } else {
            local9_5_mc1e54ef437927bae = FOOD_EMPTY_SPRITE;
            local10_6_mc1e54ef437927bae = FOOD_HALF_SPRITE;
            local11_7_mc1e54ef437927bae = FOOD_FULL_SPRITE;
         }

         if (arg1_mc1e54ef437927bae.getFoodData().getSaturationLevel() <= 0.0F && this.tickCount % (local6_2_mc1e54ef437927bae * 3 + 1) == 0) {
            local8_4_mc1e54ef437927bae = arg2_mc1e54ef437927bae + (this.random.nextInt(3) - 1);
         }

         int local12_13_mc1e54ef437927bae = arg3_mc1e54ef437927bae - local7_3_mc1e54ef437927bae * 8 - 9;
         arg0_mc1e54ef437927bae.blitSprite(RenderType::guiTextured, local9_5_mc1e54ef437927bae, local12_13_mc1e54ef437927bae, local8_4_mc1e54ef437927bae, 9, 9);
         if (local7_3_mc1e54ef437927bae * 2 + 1 < local6_2_mc1e54ef437927bae) {
            arg0_mc1e54ef437927bae.blitSprite(
               RenderType::guiTextured, local11_7_mc1e54ef437927bae, local12_13_mc1e54ef437927bae, local8_4_mc1e54ef437927bae, 9, 9
            );
         }

         if (local7_3_mc1e54ef437927bae * 2 + 1 == local6_2_mc1e54ef437927bae) {
            arg0_mc1e54ef437927bae.blitSprite(
               RenderType::guiTextured, local10_6_mc1e54ef437927bae, local12_13_mc1e54ef437927bae, local8_4_mc1e54ef437927bae, 9, 9
            );
         }
      }
   }

   public void renderSavingIndicator(GuiGraphics arg0_mb535be347456701c, DeltaTracker arg1_mb535be347456701c) {
      if (this.minecraft.options.showAutosaveIndicator().get() && (this.autosaveIndicatorValue > 0.0F || this.lastAutosaveIndicatorValue > 0.0F)) {
         int local3_2_mb535be347456701c = Mth.floor(
            255.0F
               * Mth.clamp(Mth.lerp(arg1_mb535be347456701c.getRealtimeDeltaTicks(), this.lastAutosaveIndicatorValue, this.autosaveIndicatorValue), 0.0F, 1.0F)
         );
         if (local3_2_mb535be347456701c > 8) {
            Font local4_3_mb535be347456701c = this.getFont();
            int local5_4_mb535be347456701c = local4_3_mb535be347456701c.width(SAVING_TEXT);
            int local6_5_mb535be347456701c = ARGB.color(local3_2_mb535be347456701c, -1);
            int local7_6_mb535be347456701c = arg0_mb535be347456701c.guiWidth() - local5_4_mb535be347456701c - 5;
            int local8_7_mb535be347456701c = arg0_mb535be347456701c.guiHeight() - 9 - 5;
            arg0_mb535be347456701c.drawStringWithBackdrop(
               local4_3_mb535be347456701c,
               SAVING_TEXT,
               local7_6_mb535be347456701c,
               local8_7_mb535be347456701c,
               local5_4_mb535be347456701c,
               local6_5_mb535be347456701c
            );
         }
      }
   }

   private void updateVignetteBrightness(Entity arg0_m4ee3b3af669ad51b) {
      BlockPos local2_1_m4ee3b3af669ad51b = BlockPos.containing(arg0_m4ee3b3af669ad51b.getX(), arg0_m4ee3b3af669ad51b.getEyeY(), arg0_m4ee3b3af669ad51b.getZ());
      float local3_2_m4ee3b3af669ad51b = LightTexture.getBrightness(
         arg0_m4ee3b3af669ad51b.level().dimensionType(), arg0_m4ee3b3af669ad51b.level().getMaxLocalRawBrightness(local2_1_m4ee3b3af669ad51b)
      );
      float local4_3_m4ee3b3af669ad51b = Mth.clamp(1.0F - local3_2_m4ee3b3af669ad51b, 0.0F, 1.0F);
      this.vignetteBrightness = this.vignetteBrightness + (local4_3_m4ee3b3af669ad51b - this.vignetteBrightness) * 0.01F;
   }

   private void renderPlayerHealth(GuiGraphics arg0_mf77a9d73d6f401de) {
      Player local2_1_mf77a9d73d6f401de = this.getCameraPlayer();
      if (local2_1_mf77a9d73d6f401de != null) {
         int local3_2_mf77a9d73d6f401de = Mth.ceil(local2_1_mf77a9d73d6f401de.getHealth());
         boolean local4_5_mf77a9d73d6f401de = this.healthBlinkTime > this.tickCount && (this.healthBlinkTime - this.tickCount) / 3L % 2L == 1L;
         long local5_6_mf77a9d73d6f401de = Util.getMillis();
         if (local3_2_mf77a9d73d6f401de < this.lastHealth && local2_1_mf77a9d73d6f401de.invulnerableTime > 0) {
            this.lastHealthTime = local5_6_mf77a9d73d6f401de;
            this.healthBlinkTime = this.tickCount + 20;
         } else if (local3_2_mf77a9d73d6f401de > this.lastHealth && local2_1_mf77a9d73d6f401de.invulnerableTime > 0) {
            this.lastHealthTime = local5_6_mf77a9d73d6f401de;
            this.healthBlinkTime = this.tickCount + 10;
         }

         if (local5_6_mf77a9d73d6f401de - this.lastHealthTime > 1000L) {
            this.displayHealth = local3_2_mf77a9d73d6f401de;
            this.lastHealthTime = local5_6_mf77a9d73d6f401de;
         }

         this.lastHealth = local3_2_mf77a9d73d6f401de;
         int local7_10_mf77a9d73d6f401de = this.displayHealth;
         this.random.setSeed(this.tickCount * 312871);
         int local8_11_mf77a9d73d6f401de = arg0_mf77a9d73d6f401de.guiWidth() / 2 - 91;
         int local9_12_mf77a9d73d6f401de = arg0_mf77a9d73d6f401de.guiWidth() / 2 + 91;
         int local10_13_mf77a9d73d6f401de = arg0_mf77a9d73d6f401de.guiHeight() - 39;
         float local11_14_mf77a9d73d6f401de = Math.max(
            (float)local2_1_mf77a9d73d6f401de.getAttributeValue(Attributes.MAX_HEALTH), Math.max(local7_10_mf77a9d73d6f401de, local3_2_mf77a9d73d6f401de)
         );
         int local12_15_mf77a9d73d6f401de = Mth.ceil(local2_1_mf77a9d73d6f401de.getAbsorptionAmount());
         int local13_16_mf77a9d73d6f401de = Mth.ceil((local11_14_mf77a9d73d6f401de + local12_15_mf77a9d73d6f401de) / 2.0F / 10.0F);
         int local14_17_mf77a9d73d6f401de = Math.max(10 - (local13_16_mf77a9d73d6f401de - 2), 3);
         int local15_18_mf77a9d73d6f401de = local10_13_mf77a9d73d6f401de - 10;
         int local16_19_mf77a9d73d6f401de = -1;
         if (local2_1_mf77a9d73d6f401de.hasEffect(MobEffects.REGENERATION)) {
            local16_19_mf77a9d73d6f401de = this.tickCount % Mth.ceil(local11_14_mf77a9d73d6f401de + 5.0F);
         }

         Profiler.get().push("armor");
         renderArmor(
            arg0_mf77a9d73d6f401de,
            local2_1_mf77a9d73d6f401de,
            local10_13_mf77a9d73d6f401de,
            local13_16_mf77a9d73d6f401de,
            local14_17_mf77a9d73d6f401de,
            local8_11_mf77a9d73d6f401de
         );
         Profiler.get().popPush("health");
         this.renderHearts(
            arg0_mf77a9d73d6f401de,
            local2_1_mf77a9d73d6f401de,
            local8_11_mf77a9d73d6f401de,
            local10_13_mf77a9d73d6f401de,
            local14_17_mf77a9d73d6f401de,
            local16_19_mf77a9d73d6f401de,
            local11_14_mf77a9d73d6f401de,
            local3_2_mf77a9d73d6f401de,
            local7_10_mf77a9d73d6f401de,
            local12_15_mf77a9d73d6f401de,
            local4_5_mf77a9d73d6f401de
         );
         LivingEntity local17_21_mf77a9d73d6f401de = this.getPlayerVehicleWithHealth();
         int local18_22_mf77a9d73d6f401de = this.getVehicleMaxHearts(local17_21_mf77a9d73d6f401de);
         if (local18_22_mf77a9d73d6f401de == 0) {
            Profiler.get().popPush("food");
            this.renderFood(arg0_mf77a9d73d6f401de, local2_1_mf77a9d73d6f401de, local10_13_mf77a9d73d6f401de, local9_12_mf77a9d73d6f401de);
            local15_18_mf77a9d73d6f401de -= 10;
         }

         Profiler.get().popPush("air");
         this.renderAirBubbles(
            arg0_mf77a9d73d6f401de, local2_1_mf77a9d73d6f401de, local18_22_mf77a9d73d6f401de, local15_18_mf77a9d73d6f401de, local9_12_mf77a9d73d6f401de
         );
         Profiler.get().pop();
      }
   }

   private void renderSlot(
      GuiGraphics arg0_m1938eeab6f326629,
      int arg1_m1938eeab6f326629,
      int arg2_m1938eeab6f326629,
      DeltaTracker arg3_m1938eeab6f326629,
      Player arg4_m1938eeab6f326629,
      ItemStack arg5_m1938eeab6f326629,
      int arg6_m1938eeab6f326629
   ) {
      PotionHighlight.renderHighlight(arg0_m1938eeab6f326629, arg1_m1938eeab6f326629, arg2_m1938eeab6f326629, arg5_m1938eeab6f326629, true);
      if (!arg5_m1938eeab6f326629.isEmpty()) {
         float local8_1_m1938eeab6f326629 = arg5_m1938eeab6f326629.getPopTime() - arg3_m1938eeab6f326629.getGameTimeDeltaPartialTick(false);
         if (local8_1_m1938eeab6f326629 > 0.0F) {
            float local9_2_m1938eeab6f326629 = 1.0F + local8_1_m1938eeab6f326629 / 5.0F;
            arg0_m1938eeab6f326629.pose().pushPose();
            arg0_m1938eeab6f326629.pose().translate(arg1_m1938eeab6f326629 + 8, arg2_m1938eeab6f326629 + 12, 0.0F);
            arg0_m1938eeab6f326629.pose().scale(1.0F / local9_2_m1938eeab6f326629, (local9_2_m1938eeab6f326629 + 1.0F) / 2.0F, 1.0F);
            arg0_m1938eeab6f326629.pose().translate(-(arg1_m1938eeab6f326629 + 8), -(arg2_m1938eeab6f326629 + 12), 0.0F);
         }

         arg0_m1938eeab6f326629.renderItem(
            arg4_m1938eeab6f326629, arg5_m1938eeab6f326629, arg1_m1938eeab6f326629, arg2_m1938eeab6f326629, arg6_m1938eeab6f326629
         );
         if (local8_1_m1938eeab6f326629 > 0.0F) {
            arg0_m1938eeab6f326629.pose().popPose();
         }

         arg0_m1938eeab6f326629.renderItemDecorations(this.minecraft.font, arg5_m1938eeab6f326629, arg1_m1938eeab6f326629, arg2_m1938eeab6f326629);
      }
   }

   private Component colorBordersBlend(Component arg0_mfd81ccc751f3d576, float arg1_mfd81ccc751f3d576) {
      MutableComponent local3_1_mfd81ccc751f3d576 = Component.literal("").setStyle(arg0_mfd81ccc751f3d576.getStyle());
      String local4_2_mfd81ccc751f3d576 = contentString(arg0_mfd81ccc751f3d576);
      if (!local4_2_mfd81ccc751f3d576.isEmpty()) {
         this.appendColoredBordersBlend(local3_1_mfd81ccc751f3d576, local4_2_mfd81ccc751f3d576, arg0_mfd81ccc751f3d576.getStyle(), arg1_mfd81ccc751f3d576);
      }

      for (Component local6_5_mfd81ccc751f3d576 : arg0_mfd81ccc751f3d576.getSiblings()) {
         local3_1_mfd81ccc751f3d576.append(this.colorBordersBlend(local6_5_mfd81ccc751f3d576, arg1_mfd81ccc751f3d576));
      }

      return local3_1_mfd81ccc751f3d576;
   }

   public void setChatDisabledByPlayerShown(boolean arg0_mb02c48b877d4ab71) {
      this.chatDisabledByPlayerShown = arg0_mb02c48b877d4ab71;
   }

   private void renderSpyglassOverlay(GuiGraphics arg0_maa514895536a7ccc, float arg1_maa514895536a7ccc) {
      float local3_1_maa514895536a7ccc = Math.min(arg0_maa514895536a7ccc.guiWidth(), arg0_maa514895536a7ccc.guiHeight());
      float local4_2_maa514895536a7ccc = Math.min(
            arg0_maa514895536a7ccc.guiWidth() / local3_1_maa514895536a7ccc, arg0_maa514895536a7ccc.guiHeight() / local3_1_maa514895536a7ccc
         )
         * arg1_maa514895536a7ccc;
      int local5_3_maa514895536a7ccc = Mth.floor(local3_1_maa514895536a7ccc * local4_2_maa514895536a7ccc);
      int local6_4_maa514895536a7ccc = Mth.floor(local3_1_maa514895536a7ccc * local4_2_maa514895536a7ccc);
      int local7_5_maa514895536a7ccc = (arg0_maa514895536a7ccc.guiWidth() - local5_3_maa514895536a7ccc) / 2;
      int local8_6_maa514895536a7ccc = (arg0_maa514895536a7ccc.guiHeight() - local6_4_maa514895536a7ccc) / 2;
      int local9_7_maa514895536a7ccc = local7_5_maa514895536a7ccc + local5_3_maa514895536a7ccc;
      int local10_8_maa514895536a7ccc = local8_6_maa514895536a7ccc + local6_4_maa514895536a7ccc;
      arg0_maa514895536a7ccc.blit(
         RenderType::guiTextured,
         SPYGLASS_SCOPE_LOCATION,
         local7_5_maa514895536a7ccc,
         local8_6_maa514895536a7ccc,
         0.0F,
         0.0F,
         local5_3_maa514895536a7ccc,
         local6_4_maa514895536a7ccc,
         local5_3_maa514895536a7ccc,
         local6_4_maa514895536a7ccc
      );
      arg0_maa514895536a7ccc.fill(
         RenderType.guiOverlay(), 0, local10_8_maa514895536a7ccc, arg0_maa514895536a7ccc.guiWidth(), arg0_maa514895536a7ccc.guiHeight(), -90, -16777216
      );
      arg0_maa514895536a7ccc.fill(RenderType.guiOverlay(), 0, 0, arg0_maa514895536a7ccc.guiWidth(), local8_6_maa514895536a7ccc, -90, -16777216);
      arg0_maa514895536a7ccc.fill(
         RenderType.guiOverlay(), 0, local8_6_maa514895536a7ccc, local7_5_maa514895536a7ccc, local10_8_maa514895536a7ccc, -90, -16777216
      );
      arg0_maa514895536a7ccc.fill(
         RenderType.guiOverlay(),
         local9_7_maa514895536a7ccc,
         local8_6_maa514895536a7ccc,
         arg0_maa514895536a7ccc.guiWidth(),
         local10_8_maa514895536a7ccc,
         -90,
         -16777216
      );
   }

   public BossHealthOverlay getBossOverlay() {
      return this.bossOverlay;
   }

   public void setNowPlaying(Component arg0_me35596de19bf19e1) {
      Component local2_1_me35596de19bf19e1 = Component.translatable("record.nowPlaying", arg0_me35596de19bf19e1);
      this.setOverlayMessage(local2_1_me35596de19bf19e1, true);
      this.minecraft.getNarrator().sayNow(local2_1_me35596de19bf19e1);
   }

   public ChatComponent getChat() {
      return this.chat;
   }

   public int getGuiTicks() {
      return this.tickCount;
   }

   private void renderHearts(
      GuiGraphics arg0_mff080d0c3d7c403f,
      Player arg1_mff080d0c3d7c403f,
      int arg2_mff080d0c3d7c403f,
      int arg3_mff080d0c3d7c403f,
      int arg4_mff080d0c3d7c403f,
      int arg5_mff080d0c3d7c403f,
      float arg6_mff080d0c3d7c403f,
      int arg7_mff080d0c3d7c403f,
      int arg8_mff080d0c3d7c403f,
      int arg9_mff080d0c3d7c403f,
      boolean arg10_mff080d0c3d7c403f
   ) {
      boolean var37;
      label110: {
         if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
            BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
            if (BetterMinecraft.enhancementOptions.isSelected("Здоровье")) {
               var37 = true;
               break label110;
            }
         }

         var37 = false;
      }

      boolean local12_3_mff080d0c3d7c403f = var37;
      float local13_4_mff080d0c3d7c403f = arg7_mff080d0c3d7c403f;
      if (local12_3_mff080d0c3d7c403f) {
         if (this.lastAnimHealth != arg7_mff080d0c3d7c403f) {
            this.healthAnim.animate(arg7_mff080d0c3d7c403f, 0.4, Easings.QUART_OUT);
            this.lastAnimHealth = arg7_mff080d0c3d7c403f;
         }

         this.healthAnim.update();
         local13_4_mff080d0c3d7c403f = (float)this.healthAnim.getValue();
      }

      Gui.HeartType local14_7_mff080d0c3d7c403f = Gui.HeartType.forPlayer(arg1_mff080d0c3d7c403f);
      if (local14_7_mff080d0c3d7c403f == Gui.HeartType.WITHERED && NoRender.INSTANCE.get().isActiveForPrimarySession() && NoRender.INSTANCE.get().hiddenElements.isSelected("Визер")) {
         local14_7_mff080d0c3d7c403f = Gui.HeartType.NORMAL;
      }

      boolean local15_9_mff080d0c3d7c403f = arg1_mff080d0c3d7c403f.level().getLevelData().isHardcore();
      int local16_10_mff080d0c3d7c403f = Mth.ceil(arg6_mff080d0c3d7c403f / 2.0);
      int local17_11_mff080d0c3d7c403f = Mth.ceil(arg9_mff080d0c3d7c403f / 2.0);
      int local18_12_mff080d0c3d7c403f = local16_10_mff080d0c3d7c403f * 2;

      for (int local19_13_mff080d0c3d7c403f = local16_10_mff080d0c3d7c403f + local17_11_mff080d0c3d7c403f - 1;
         local19_13_mff080d0c3d7c403f >= 0;
         local19_13_mff080d0c3d7c403f--
      ) {
         int local20_14_mff080d0c3d7c403f = local19_13_mff080d0c3d7c403f / 10;
         int local21_15_mff080d0c3d7c403f = local19_13_mff080d0c3d7c403f % 10;
         int local22_16_mff080d0c3d7c403f = arg2_mff080d0c3d7c403f + local21_15_mff080d0c3d7c403f * 8;
         int local23_17_mff080d0c3d7c403f = arg3_mff080d0c3d7c403f - local20_14_mff080d0c3d7c403f * arg4_mff080d0c3d7c403f;
         if (arg7_mff080d0c3d7c403f + arg9_mff080d0c3d7c403f <= 4) {
            local23_17_mff080d0c3d7c403f += this.random.nextInt(2);
         }

         if (local19_13_mff080d0c3d7c403f < local16_10_mff080d0c3d7c403f && local19_13_mff080d0c3d7c403f == arg5_mff080d0c3d7c403f) {
            local23_17_mff080d0c3d7c403f -= 2;
         }

         this.renderHeart(
            arg0_mff080d0c3d7c403f,
            Gui.HeartType.CONTAINER,
            local22_16_mff080d0c3d7c403f,
            local23_17_mff080d0c3d7c403f,
            local15_9_mff080d0c3d7c403f,
            arg10_mff080d0c3d7c403f,
            false
         );
         int local24_20_mff080d0c3d7c403f = local19_13_mff080d0c3d7c403f * 2;
         boolean local25_23_mff080d0c3d7c403f = local19_13_mff080d0c3d7c403f >= local16_10_mff080d0c3d7c403f;
         if (local25_23_mff080d0c3d7c403f) {
            int local26_24_mff080d0c3d7c403f = local24_20_mff080d0c3d7c403f - local18_12_mff080d0c3d7c403f;
            if (local26_24_mff080d0c3d7c403f < arg9_mff080d0c3d7c403f) {
               boolean local27_27_mff080d0c3d7c403f = local26_24_mff080d0c3d7c403f + 1 == arg9_mff080d0c3d7c403f;
               this.renderHeart(
                  arg0_mff080d0c3d7c403f,
                  local14_7_mff080d0c3d7c403f == Gui.HeartType.WITHERED ? local14_7_mff080d0c3d7c403f : Gui.HeartType.ABSORBING,
                  local22_16_mff080d0c3d7c403f,
                  local23_17_mff080d0c3d7c403f,
                  local15_9_mff080d0c3d7c403f,
                  false,
                  local27_27_mff080d0c3d7c403f
               );
            }
         }

         if (arg10_mff080d0c3d7c403f && local24_20_mff080d0c3d7c403f < arg8_mff080d0c3d7c403f) {
            boolean local26_33_mff080d0c3d7c403f = local24_20_mff080d0c3d7c403f + 1 == arg8_mff080d0c3d7c403f;
            this.renderHeart(
               arg0_mff080d0c3d7c403f,
               local14_7_mff080d0c3d7c403f,
               local22_16_mff080d0c3d7c403f,
               local23_17_mff080d0c3d7c403f,
               local15_9_mff080d0c3d7c403f,
               true,
               local26_33_mff080d0c3d7c403f
            );
         }

         if (local12_3_mff080d0c3d7c403f) {
            int local26_35_mff080d0c3d7c403f = (int)Math.floor(local13_4_mff080d0c3d7c403f);
            if (local24_20_mff080d0c3d7c403f + 1 <= local26_35_mff080d0c3d7c403f) {
               boolean local27_38_mff080d0c3d7c403f = local24_20_mff080d0c3d7c403f + 1 == arg7_mff080d0c3d7c403f;
               this.renderHeart(
                  arg0_mff080d0c3d7c403f,
                  local14_7_mff080d0c3d7c403f,
                  local22_16_mff080d0c3d7c403f,
                  local23_17_mff080d0c3d7c403f,
                  local15_9_mff080d0c3d7c403f,
                  false,
                  local27_38_mff080d0c3d7c403f
               );
            } else if (local24_20_mff080d0c3d7c403f < local13_4_mff080d0c3d7c403f) {
               float local27_41_mff080d0c3d7c403f = local13_4_mff080d0c3d7c403f - local24_20_mff080d0c3d7c403f;
               boolean local28_44_mff080d0c3d7c403f = local27_41_mff080d0c3d7c403f <= 1.0F;
               float local29_47_mff080d0c3d7c403f = local28_44_mff080d0c3d7c403f ? local27_41_mff080d0c3d7c403f : local27_41_mff080d0c3d7c403f - 1.0F;
               float local30_48_mff080d0c3d7c403f = 0.4F + local29_47_mff080d0c3d7c403f * 0.6F;
               int local31_49_mff080d0c3d7c403f = (int)(Mth.clamp(local29_47_mff080d0c3d7c403f, 0.0F, 1.0F) * 255.0F);
               this.renderHeartFancy(
                  arg0_mff080d0c3d7c403f,
                  local14_7_mff080d0c3d7c403f,
                  local22_16_mff080d0c3d7c403f,
                  local23_17_mff080d0c3d7c403f,
                  local15_9_mff080d0c3d7c403f,
                  local28_44_mff080d0c3d7c403f,
                  local30_48_mff080d0c3d7c403f,
                  local31_49_mff080d0c3d7c403f
               );
            }
         } else if (local24_20_mff080d0c3d7c403f < arg7_mff080d0c3d7c403f) {
            boolean local26_54_mff080d0c3d7c403f = local24_20_mff080d0c3d7c403f + 1 == arg7_mff080d0c3d7c403f;
            this.renderHeart(
               arg0_mff080d0c3d7c403f,
               local14_7_mff080d0c3d7c403f,
               local22_16_mff080d0c3d7c403f,
               local23_17_mff080d0c3d7c403f,
               local15_9_mff080d0c3d7c403f,
               false,
               local26_54_mff080d0c3d7c403f
            );
         }
      }
   }

   public void clearTitles() {
      this.title = null;
      this.subtitle = null;
      this.titleTime = 0;
   }

   private void renderSelectedItemName(GuiGraphics arg0_m37a694677feac797) {
      Profiler.get().push("selectedItemName");
      if (this.toolHighlightTimer > 0 && !this.lastToolHighlight.isEmpty()) {
         MutableComponent local2_1_m37a694677feac797 = Component.empty()
            .append(this.lastToolHighlight.getHoverName())
            .withStyle(this.lastToolHighlight.getRarity().color());
         if (this.lastToolHighlight.has(DataComponents.CUSTOM_NAME)) {
            local2_1_m37a694677feac797.withStyle(ChatFormatting.ITALIC);
         }

         int local3_3_m37a694677feac797 = this.getFont().width(local2_1_m37a694677feac797);
         int local4_4_m37a694677feac797 = (arg0_m37a694677feac797.guiWidth() - local3_3_m37a694677feac797) / 2;
         int local5_5_m37a694677feac797 = arg0_m37a694677feac797.guiHeight() - 59;
         if (!this.minecraft.gameMode.canHurtPlayer()) {
            local5_5_m37a694677feac797 += 14;
         }

         int local6_7_m37a694677feac797 = (int)(this.toolHighlightTimer * 256.0F / 10.0F);
         if (local6_7_m37a694677feac797 > 255) {
            local6_7_m37a694677feac797 = 255;
         }

         if (local6_7_m37a694677feac797 > 0) {
            arg0_m37a694677feac797.drawStringWithBackdrop(
               this.getFont(),
               local2_1_m37a694677feac797,
               local4_4_m37a694677feac797,
               local5_5_m37a694677feac797,
               local3_3_m37a694677feac797,
               ARGB.color(local6_7_m37a694677feac797, -1)
            );
         }
      }

      Profiler.get().pop();
   }

   private void renderSleepOverlay(GuiGraphics arg0_m73e5ea1c8f960d31, DeltaTracker arg1_m73e5ea1c8f960d31) {
      if (this.minecraft.player.getSleepTimer() > 0) {
         Profiler.get().push("sleep");
         float local3_1_m73e5ea1c8f960d31 = this.minecraft.player.getSleepTimer();
         float local4_2_m73e5ea1c8f960d31 = local3_1_m73e5ea1c8f960d31 / 100.0F;
         if (local4_2_m73e5ea1c8f960d31 > 1.0F) {
            local4_2_m73e5ea1c8f960d31 = 1.0F - (local3_1_m73e5ea1c8f960d31 - 100.0F) / 10.0F;
         }

         int local5_4_m73e5ea1c8f960d31 = (int)(220.0F * local4_2_m73e5ea1c8f960d31) << 24 | 1052704;
         arg0_m73e5ea1c8f960d31.fill(
            RenderType.guiOverlay(), 0, 0, arg0_m73e5ea1c8f960d31.guiWidth(), arg0_m73e5ea1c8f960d31.guiHeight(), local5_4_m73e5ea1c8f960d31
         );
         Profiler.get().pop();
      }

      BritvaClient.getInstance()
         .getEventBus()
         .post(new RenderEvent.HudRenderEvent.PostSleepOverlayRenderEvent(MinecraftAccess.partialTick, arg0_m73e5ea1c8f960d31, this.minecraft.getWindow()));
   }

   private int sampleGradient(int[] arg0_mf5d6dba085129289, float arg1_mf5d6dba085129289) {
      if (arg0_mf5d6dba085129289 != null && arg0_mf5d6dba085129289.length != 0) {
         if (arg0_mf5d6dba085129289.length == 1) {
            return arg0_mf5d6dba085129289[0];
         }

         float local3_4_mf5d6dba085129289 = arg1_mf5d6dba085129289 * (arg0_mf5d6dba085129289.length - 1);
         int local4_5_mf5d6dba085129289 = (int)Math.floor(local3_4_mf5d6dba085129289);
         if (local4_5_mf5d6dba085129289 >= arg0_mf5d6dba085129289.length - 1) {
            return arg0_mf5d6dba085129289[arg0_mf5d6dba085129289.length - 1];
         }

         float local5_7_mf5d6dba085129289 = local3_4_mf5d6dba085129289 - local4_5_mf5d6dba085129289;
         return this.lerpColor(
            arg0_mf5d6dba085129289[local4_5_mf5d6dba085129289], arg0_mf5d6dba085129289[local4_5_mf5d6dba085129289 + 1], local5_7_mf5d6dba085129289
         );
      } else {
         return 16777215;
      }
   }

   private static String contentString(Component arg0_m2c8fbaf8ae898b79) {
      StringBuilder local1_1_m2c8fbaf8ae898b79 = new StringBuilder();
      arg0_m2c8fbaf8ae898b79.getContents().visit(arg1_m2780307cb2c65b40 -> {
         local1_1_m2c8fbaf8ae898b79.append(arg1_m2780307cb2c65b40);
         return Optional.empty();
      });
      return local1_1_m2c8fbaf8ae898b79.toString();
   }

   private int lerpColor(int arg0_mab92ec0e9f78f61e, int arg1_mab92ec0e9f78f61e, float arg2_mab92ec0e9f78f61e) {
      int local4_1_mab92ec0e9f78f61e = arg0_mab92ec0e9f78f61e >> 16 & 0xFF;
      int local5_2_mab92ec0e9f78f61e = arg0_mab92ec0e9f78f61e >> 8 & 0xFF;
      int local6_3_mab92ec0e9f78f61e = arg0_mab92ec0e9f78f61e & 0xFF;
      int local7_4_mab92ec0e9f78f61e = arg1_mab92ec0e9f78f61e >> 16 & 0xFF;
      int local8_5_mab92ec0e9f78f61e = arg1_mab92ec0e9f78f61e >> 8 & 0xFF;
      int local9_6_mab92ec0e9f78f61e = arg1_mab92ec0e9f78f61e & 0xFF;
      int local10_7_mab92ec0e9f78f61e = Math.round(
         local4_1_mab92ec0e9f78f61e + (local7_4_mab92ec0e9f78f61e - local4_1_mab92ec0e9f78f61e) * arg2_mab92ec0e9f78f61e
      );
      int local11_8_mab92ec0e9f78f61e = Math.round(
         local5_2_mab92ec0e9f78f61e + (local8_5_mab92ec0e9f78f61e - local5_2_mab92ec0e9f78f61e) * arg2_mab92ec0e9f78f61e
      );
      int local12_9_mab92ec0e9f78f61e = Math.round(
         local6_3_mab92ec0e9f78f61e + (local9_6_mab92ec0e9f78f61e - local6_3_mab92ec0e9f78f61e) * arg2_mab92ec0e9f78f61e
      );
      return local10_7_mab92ec0e9f78f61e << 16 | local11_8_mab92ec0e9f78f61e << 8 | local12_9_mab92ec0e9f78f61e;
   }

   public void tick(boolean arg0_mc80dda1a58c431f9) {
      this.tickAutosaveIndicator();
      if (!arg0_mc80dda1a58c431f9) {
         this.tick();
      }
   }

   public PlayerTabOverlay getTabList() {
      return this.tabList;
   }

   @Nullable
   private LivingEntity getPlayerVehicleWithHealth() {
      Player local1_1_m070290ca2f6c3dac = this.getCameraPlayer();
      if (local1_1_m070290ca2f6c3dac != null) {
         Entity local2_2_m070290ca2f6c3dac = local1_1_m070290ca2f6c3dac.getVehicle();
         if (local2_2_m070290ca2f6c3dac == null) {
            return null;
         }

         if (local2_2_m070290ca2f6c3dac instanceof LivingEntity) {
            return (LivingEntity)local2_2_m070290ca2f6c3dac;
         }
      }

      return null;
   }

   private void renderAirBubbles(
      GuiGraphics arg0_ma196aa56130ee332, Player arg1_ma196aa56130ee332, int arg2_ma196aa56130ee332, int arg3_ma196aa56130ee332, int arg4_ma196aa56130ee332
   ) {
      int local6_1_ma196aa56130ee332 = arg1_ma196aa56130ee332.getMaxAirSupply();
      int local7_2_ma196aa56130ee332 = Math.clamp(arg1_ma196aa56130ee332.getAirSupply(), 0, local6_1_ma196aa56130ee332);
      boolean local8_3_ma196aa56130ee332 = arg1_ma196aa56130ee332.isEyeInFluid(FluidTags.WATER);
      if (local8_3_ma196aa56130ee332 || local7_2_ma196aa56130ee332 < local6_1_ma196aa56130ee332) {
         arg3_ma196aa56130ee332 = this.getAirBubbleYLine(arg2_ma196aa56130ee332, arg3_ma196aa56130ee332);
         int local9_5_ma196aa56130ee332 = getCurrentAirSupplyBubble(local7_2_ma196aa56130ee332, local6_1_ma196aa56130ee332, -2);
         int local10_6_ma196aa56130ee332 = getCurrentAirSupplyBubble(local7_2_ma196aa56130ee332, local6_1_ma196aa56130ee332, 0);
         int local11_7_ma196aa56130ee332 = 10
            - getCurrentAirSupplyBubble(
               local7_2_ma196aa56130ee332, local6_1_ma196aa56130ee332, getEmptyBubbleDelayDuration(local7_2_ma196aa56130ee332, local8_3_ma196aa56130ee332)
            );
         boolean local12_10_ma196aa56130ee332 = local9_5_ma196aa56130ee332 != local10_6_ma196aa56130ee332;
         if (!local8_3_ma196aa56130ee332) {
            this.lastBubblePopSoundPlayed = 0;
         }

         for (int local13_12_ma196aa56130ee332 = 1; local13_12_ma196aa56130ee332 <= 10; local13_12_ma196aa56130ee332++) {
            int local14_13_ma196aa56130ee332 = arg4_ma196aa56130ee332 - (local13_12_ma196aa56130ee332 - 1) * 8 - 9;
            if (local13_12_ma196aa56130ee332 <= local9_5_ma196aa56130ee332) {
               arg0_ma196aa56130ee332.blitSprite(RenderType::guiTextured, AIR_SPRITE, local14_13_ma196aa56130ee332, arg3_ma196aa56130ee332, 9, 9);
            } else if (local12_10_ma196aa56130ee332 && local13_12_ma196aa56130ee332 == local10_6_ma196aa56130ee332 && local8_3_ma196aa56130ee332) {
               arg0_ma196aa56130ee332.blitSprite(RenderType::guiTextured, AIR_POPPING_SPRITE, local14_13_ma196aa56130ee332, arg3_ma196aa56130ee332, 9, 9);
               this.playAirBubblePoppedSound(local13_12_ma196aa56130ee332, arg1_ma196aa56130ee332, local11_7_ma196aa56130ee332);
            } else if (local13_12_ma196aa56130ee332 > 10 - local11_7_ma196aa56130ee332) {
               int local15_18_ma196aa56130ee332 = local11_7_ma196aa56130ee332 == 10 && this.tickCount % 2 == 0 ? this.random.nextInt(2) : 0;
               arg0_ma196aa56130ee332.blitSprite(
                  RenderType::guiTextured, AIR_EMPTY_SPRITE, local14_13_ma196aa56130ee332, arg3_ma196aa56130ee332 + local15_18_ma196aa56130ee332, 9, 9
               );
            }
         }
      }
   }

   private MutableComponent gradient(String arg0_m9815dae8d062cce2, Style arg1_m9815dae8d062cce2) {
      MutableComponent local3_1_m9815dae8d062cce2 = Component.literal("").setStyle(arg1_m9815dae8d062cce2);
      int local4_2_m9815dae8d062cce2 = arg0_m9815dae8d062cce2.length();
      if (local4_2_m9815dae8d062cce2 == 0) {
         return local3_1_m9815dae8d062cce2;
      }

      int[] local5_6_m9815dae8d062cce2 = this.curColors != null ? this.curColors : ThemeManager.getInstance().getSelected().colors();
      boolean local6_7_m9815dae8d062cce2 = this.themeTransitioning();
      float local7_8_m9815dae8d062cce2 = 1.0F;
      if (local6_7_m9815dae8d062cce2) {
         local7_8_m9815dae8d062cce2 = (float)(System.currentTimeMillis() - this.transitionStart) / 600.0F;
         if (local7_8_m9815dae8d062cce2 > 1.0F) {
            local7_8_m9815dae8d062cce2 = 1.0F;
         }

         local7_8_m9815dae8d062cce2 = local7_8_m9815dae8d062cce2 * local7_8_m9815dae8d062cce2 * (3.0F - 2.0F * local7_8_m9815dae8d062cce2);
      }

      for (int local8_11_m9815dae8d062cce2 = 0; local8_11_m9815dae8d062cce2 < local4_2_m9815dae8d062cce2; local8_11_m9815dae8d062cce2++) {
         float local9_14_m9815dae8d062cce2 = local4_2_m9815dae8d062cce2 == 1 ? 0.0F : (float)local8_11_m9815dae8d062cce2 / (local4_2_m9815dae8d062cce2 - 1);
         int local10_15_m9815dae8d062cce2 = this.sampleGradient(local5_6_m9815dae8d062cce2, local9_14_m9815dae8d062cce2);
         int local11_16_m9815dae8d062cce2;
         if (!local6_7_m9815dae8d062cce2) {
            local11_16_m9815dae8d062cce2 = local10_15_m9815dae8d062cce2;
         } else {
            int local12_18_m9815dae8d062cce2 = this.sampleGradient(this.prevColors, local9_14_m9815dae8d062cce2);
            local11_16_m9815dae8d062cce2 = this.lerpColor(local12_18_m9815dae8d062cce2, local10_15_m9815dae8d062cce2, local7_8_m9815dae8d062cce2);
         }

         local3_1_m9815dae8d062cce2.append(
            Component.literal(String.valueOf(arg0_m9815dae8d062cce2.charAt(local8_11_m9815dae8d062cce2)))
               .setStyle(arg1_m9815dae8d062cce2.withColor(local11_16_m9815dae8d062cce2 & 16777215))
         );
      }

      return local3_1_m9815dae8d062cce2;
   }

   private void renderHeart(
      GuiGraphics arg0_m3418ae9dccf4c10c,
      Gui.HeartType arg1_m3418ae9dccf4c10c,
      int arg2_m3418ae9dccf4c10c,
      int arg3_m3418ae9dccf4c10c,
      boolean arg4_m3418ae9dccf4c10c,
      boolean arg5_m3418ae9dccf4c10c,
      boolean arg6_m3418ae9dccf4c10c
   ) {
      arg0_m3418ae9dccf4c10c.blitSprite(
         RenderType::guiTextured,
         arg1_m3418ae9dccf4c10c.getSprite(arg4_m3418ae9dccf4c10c, arg6_m3418ae9dccf4c10c, arg5_m3418ae9dccf4c10c),
         arg2_m3418ae9dccf4c10c,
         arg3_m3418ae9dccf4c10c,
         9,
         9
      );
   }

   private void renderCrosshair(GuiGraphics arg0_mebc05bedcb9473ce, DeltaTracker arg1_mebc05bedcb9473ce) {
      if (!sg.FpvDroneController.isCameraOwner()) {
         Options local3_2_mebc05bedcb9473ce = this.minecraft.options;
         if (local3_2_mebc05bedcb9473ce.getCameraType().isFirstPerson()
            && (this.minecraft.gameMode.getPlayerMode() != GameType.SPECTATOR || this.canRenderCrosshairForSpectator(this.minecraft.hitResult))) {
            if (this.debugOverlay.showDebugScreen() && !this.minecraft.player.isReducedDebugInfo() && !local3_2_mebc05bedcb9473ce.reducedDebugInfo().get()) {
               Camera local4_4_mebc05bedcb9473ce = this.minecraft.gameRenderer.getMainCamera();
               Matrix4fStack local5_5_mebc05bedcb9473ce = RenderSystem.getModelViewStack();
               local5_5_mebc05bedcb9473ce.pushMatrix();
               local5_5_mebc05bedcb9473ce.mul(arg0_mebc05bedcb9473ce.pose().last().pose());
               local5_5_mebc05bedcb9473ce.translate(arg0_mebc05bedcb9473ce.guiWidth() / 2, arg0_mebc05bedcb9473ce.guiHeight() / 2, 0.0F);
               local5_5_mebc05bedcb9473ce.rotateX(-local4_4_mebc05bedcb9473ce.getXRot() * (float) (Math.PI / 180.0));
               local5_5_mebc05bedcb9473ce.rotateY(local4_4_mebc05bedcb9473ce.getYRot() * (float) (Math.PI / 180.0));
               local5_5_mebc05bedcb9473ce.scale(-1.0F, -1.0F, -1.0F);
               RenderSystem.renderCrosshair(10);
               local5_5_mebc05bedcb9473ce.popMatrix();
            } else {
               int local4_8_mebc05bedcb9473ce = 15;
               arg0_mebc05bedcb9473ce.blitSprite(
                  RenderType::crosshair, CROSSHAIR_SPRITE, (arg0_mebc05bedcb9473ce.guiWidth() - 15) / 2, (arg0_mebc05bedcb9473ce.guiHeight() - 15) / 2, 15, 15
               );
               if (this.minecraft.options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR) {
                  float local5_9_mebc05bedcb9473ce = this.minecraft.player.getAttackStrengthScale(0.0F);
                  boolean local6_10_mebc05bedcb9473ce = false;
                  if (this.minecraft.crosshairPickEntity != null
                     && this.minecraft.crosshairPickEntity instanceof LivingEntity
                     && local5_9_mebc05bedcb9473ce >= 1.0F) {
                     local6_10_mebc05bedcb9473ce = this.minecraft.player.getCurrentItemAttackStrengthDelay() > 5.0F;
                     local6_10_mebc05bedcb9473ce &= this.minecraft.crosshairPickEntity.isAlive();
                  }

                  int local7_14_mebc05bedcb9473ce = arg0_mebc05bedcb9473ce.guiHeight() / 2 - 7 + 16;
                  int local8_15_mebc05bedcb9473ce = arg0_mebc05bedcb9473ce.guiWidth() / 2 - 8;
                  if (local6_10_mebc05bedcb9473ce) {
                     arg0_mebc05bedcb9473ce.blitSprite(
                        RenderType::crosshair, CROSSHAIR_ATTACK_INDICATOR_FULL_SPRITE, local8_15_mebc05bedcb9473ce, local7_14_mebc05bedcb9473ce, 16, 16
                     );
                  } else if (local5_9_mebc05bedcb9473ce < 1.0F) {
                     int local9_17_mebc05bedcb9473ce = (int)(local5_9_mebc05bedcb9473ce * 17.0F);
                     arg0_mebc05bedcb9473ce.blitSprite(
                        RenderType::crosshair, CROSSHAIR_ATTACK_INDICATOR_BACKGROUND_SPRITE, local8_15_mebc05bedcb9473ce, local7_14_mebc05bedcb9473ce, 16, 4
                     );
                     arg0_mebc05bedcb9473ce.blitSprite(
                        RenderType::crosshair,
                        CROSSHAIR_ATTACK_INDICATOR_PROGRESS_SPRITE,
                        16,
                        4,
                        0,
                        0,
                        local8_15_mebc05bedcb9473ce,
                        local7_14_mebc05bedcb9473ce,
                        local9_17_mebc05bedcb9473ce,
                        4
                     );
                  }
               }
            }
         }
      }
   }

   private void renderTitle(GuiGraphics arg0_m5cbd59fa1e7e1931, DeltaTracker arg1_m5cbd59fa1e7e1931) {
      OverlayRenderEvent local3_1_m5cbd59fa1e7e1931 = new OverlayRenderEvent(OverlayRenderEvent.OverlayType.TITLES);
      BritvaClient.getInstance().getEventBus().post(local3_1_m5cbd59fa1e7e1931);
      if (local3_1_m5cbd59fa1e7e1931.isCancelled()) {
         local3_1_m5cbd59fa1e7e1931.setCancelled(false);
      } else if (this.title != null && this.titleTime > 0) {
         Font local4_3_m5cbd59fa1e7e1931 = this.getFont();
         Profiler.get().push("titleAndSubtitle");
         float local5_4_m5cbd59fa1e7e1931 = this.titleTime - arg1_m5cbd59fa1e7e1931.getGameTimeDeltaPartialTick(false);
         int local6_5_m5cbd59fa1e7e1931 = 255;
         if (this.titleTime > this.titleFadeOutTime + this.titleStayTime) {
            float local7_6_m5cbd59fa1e7e1931 = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime - local5_4_m5cbd59fa1e7e1931;
            local6_5_m5cbd59fa1e7e1931 = (int)(local7_6_m5cbd59fa1e7e1931 * 255.0F / this.titleFadeInTime);
         }

         if (this.titleTime <= this.titleFadeOutTime) {
            local6_5_m5cbd59fa1e7e1931 = (int)(local5_4_m5cbd59fa1e7e1931 * 255.0F / this.titleFadeOutTime);
         }

         local6_5_m5cbd59fa1e7e1931 = Mth.clamp(local6_5_m5cbd59fa1e7e1931, 0, 255);
         if (local6_5_m5cbd59fa1e7e1931 > 8) {
            arg0_m5cbd59fa1e7e1931.pose().pushPose();
            arg0_m5cbd59fa1e7e1931.pose().translate(arg0_m5cbd59fa1e7e1931.guiWidth() / 2, arg0_m5cbd59fa1e7e1931.guiHeight() / 2, 0.0F);
            arg0_m5cbd59fa1e7e1931.pose().pushPose();
            arg0_m5cbd59fa1e7e1931.pose().scale(4.0F, 4.0F, 4.0F);
            int local7_9_m5cbd59fa1e7e1931 = local4_3_m5cbd59fa1e7e1931.width(this.title);
            int local8_10_m5cbd59fa1e7e1931 = ARGB.color(local6_5_m5cbd59fa1e7e1931, -1);
            arg0_m5cbd59fa1e7e1931.drawStringWithBackdrop(
               local4_3_m5cbd59fa1e7e1931, this.title, -local7_9_m5cbd59fa1e7e1931 / 2, -10, local7_9_m5cbd59fa1e7e1931, local8_10_m5cbd59fa1e7e1931
            );
            arg0_m5cbd59fa1e7e1931.pose().popPose();
            if (this.subtitle != null) {
               arg0_m5cbd59fa1e7e1931.pose().pushPose();
               arg0_m5cbd59fa1e7e1931.pose().scale(2.0F, 2.0F, 2.0F);
               int local9_11_m5cbd59fa1e7e1931 = local4_3_m5cbd59fa1e7e1931.width(this.subtitle);
               arg0_m5cbd59fa1e7e1931.drawStringWithBackdrop(
                  local4_3_m5cbd59fa1e7e1931, this.subtitle, -local9_11_m5cbd59fa1e7e1931 / 2, 5, local9_11_m5cbd59fa1e7e1931, local8_10_m5cbd59fa1e7e1931
               );
               arg0_m5cbd59fa1e7e1931.pose().popPose();
            }

            arg0_m5cbd59fa1e7e1931.pose().popPose();
         }

         Profiler.get().pop();
      }
   }

   private void displayScoreboardSidebar(GuiGraphics arg0_mf1c5d7876f4324ad, Objective arg1_mf1c5d7876f4324ad) {
      OverlayRenderEvent local3_1_mf1c5d7876f4324ad = new OverlayRenderEvent(OverlayRenderEvent.OverlayType.SCOREBOARD);
      BritvaClient.getInstance().getEventBus().post(local3_1_mf1c5d7876f4324ad);
      if (local3_1_mf1c5d7876f4324ad.isCancelled()) {
         local3_1_mf1c5d7876f4324ad.setCancelled(false);
      } else {
         Scoreboard local4_3_mf1c5d7876f4324ad = arg1_mf1c5d7876f4324ad.getScoreboard();
         NumberFormat local5_4_mf1c5d7876f4324ad = arg1_mf1c5d7876f4324ad.numberFormatOrDefault(StyledFormat.SIDEBAR_DEFAULT);
         long local6_5_mf1c5d7876f4324ad = System.currentTimeMillis();
         boolean local8_8_mf1c5d7876f4324ad = this.sidebarEntries != null
            && this.sidebarTitle != null
            && this.sidebarObjective == arg1_mf1c5d7876f4324ad
            && local6_5_mf1c5d7876f4324ad - this.sidebarBuiltAt < 150L
            && !this.sidebarAnimating();
         if (local8_8_mf1c5d7876f4324ad) {
            this.drawScoreboardSidebar(arg0_mf1c5d7876f4324ad, this.sidebarEntries, this.sidebarTitle);
         } else {
            Gui$1DisplayEntry[] local9_10_mf1c5d7876f4324ad = local4_3_mf1c5d7876f4324ad.listPlayerScores(arg1_mf1c5d7876f4324ad)
               .stream()
               .filter(arg0_mca2bd29dfb49fca8 -> !arg0_mca2bd29dfb49fca8.isHidden())
               .sorted(SCORE_DISPLAY_ORDER)
               .limit(15L)
               .map(arg2_md69f05883cb7118d -> {
                  PlayerTeam local4_1_md69f05883cb7118d = local4_3_mf1c5d7876f4324ad.getPlayersTeam(arg2_md69f05883cb7118d.owner());
                  Component local5_2_md69f05883cb7118d = arg2_md69f05883cb7118d.ownerName();
                  Component local6_3_md69f05883cb7118d = PlayerTeam.formatNameForTeam(local4_1_md69f05883cb7118d, local5_2_md69f05883cb7118d);
                  local6_3_md69f05883cb7118d = this.transformText(local6_3_md69f05883cb7118d);
                  Component local7_4_md69f05883cb7118d = arg2_md69f05883cb7118d.formatValue(local5_4_mf1c5d7876f4324ad);
                  int local8_5_md69f05883cb7118d = this.getFont().width(local7_4_md69f05883cb7118d);
                  return new Gui$1DisplayEntry(local6_3_md69f05883cb7118d, local7_4_md69f05883cb7118d, local8_5_md69f05883cb7118d);
               })
               .toArray(Gui$1DisplayEntry[]::new);
            Component local10_11_mf1c5d7876f4324ad = this.transformText(arg1_mf1c5d7876f4324ad.getDisplayName());
            this.sidebarObjective = arg1_mf1c5d7876f4324ad;
            this.sidebarBuiltAt = local6_5_mf1c5d7876f4324ad;
            this.sidebarEntries = local9_10_mf1c5d7876f4324ad;
            this.sidebarTitle = local10_11_mf1c5d7876f4324ad;
            this.drawScoreboardSidebar(arg0_mf1c5d7876f4324ad, local9_10_mf1c5d7876f4324ad, local10_11_mf1c5d7876f4324ad);
         }
      }
   }

   public DebugScreenOverlay getDebugOverlay() {
      return this.debugOverlay;
   }

   private void renderColdOverlay(GuiGraphics arg0_m027048a27467d5c7) {
      float local2_1_m027048a27467d5c7 = sg.SnowEffectController.intensity;
      if (!(local2_1_m027048a27467d5c7 <= 0.01F)) {
         int local3_3_m027048a27467d5c7 = arg0_m027048a27467d5c7.guiWidth();
         int local4_4_m027048a27467d5c7 = arg0_m027048a27467d5c7.guiHeight();
         int local5_5_m027048a27467d5c7 = (int)(local2_1_m027048a27467d5c7 * 90.0F);
         int local6_6_m027048a27467d5c7 = ARGB.color(local5_5_m027048a27467d5c7, 107, 182, 255);
         arg0_m027048a27467d5c7.fill(RenderType.guiOverlay(), 0, 0, local3_3_m027048a27467d5c7, local4_4_m027048a27467d5c7, local6_6_m027048a27467d5c7);
         this.renderTextureOverlay(arg0_m027048a27467d5c7, POWDER_SNOW_OUTLINE_LOCATION, local2_1_m027048a27467d5c7 * 0.8F);
      }
   }

   private boolean canRenderCrosshairForSpectator(@Nullable HitResult arg0_m173c52a1d8bd5604) {
      if (arg0_m173c52a1d8bd5604 == null) {
         return false;
      } else if (arg0_m173c52a1d8bd5604.getType() == HitResult.Type.ENTITY) {
         return ((EntityHitResult)arg0_m173c52a1d8bd5604).getEntity() instanceof MenuProvider;
      } else if (arg0_m173c52a1d8bd5604.getType() == HitResult.Type.BLOCK) {
         BlockPos local2_3_m173c52a1d8bd5604 = ((BlockHitResult)arg0_m173c52a1d8bd5604).getBlockPos();
         Level local3_4_m173c52a1d8bd5604 = this.minecraft.level;
         return local3_4_m173c52a1d8bd5604.getBlockState(local2_3_m173c52a1d8bd5604).getMenuProvider(local3_4_m173c52a1d8bd5604, local2_3_m173c52a1d8bd5604)
            != null;
      } else {
         return false;
      }
   }

   public void setSubtitle(Component arg0_mff3d9efbc1d1fb2f) {
      this.subtitle = arg0_mff3d9efbc1d1fb2f;
   }

   private void renderJumpMeter(PlayerRideableJumping arg0_m96b1721ac7e3daf2, GuiGraphics arg1_m96b1721ac7e3daf2, int arg2_m96b1721ac7e3daf2) {
      Profiler.get().push("jumpBar");
      float local4_1_m96b1721ac7e3daf2 = this.minecraft.player.getJumpRidingScale();
      int local5_2_m96b1721ac7e3daf2 = 182;
      int local6_3_m96b1721ac7e3daf2 = (int)(local4_1_m96b1721ac7e3daf2 * 183.0F);
      int local7_4_m96b1721ac7e3daf2 = arg1_m96b1721ac7e3daf2.guiHeight() - 32 + 3;
      arg1_m96b1721ac7e3daf2.blitSprite(RenderType::guiTextured, JUMP_BAR_BACKGROUND_SPRITE, arg2_m96b1721ac7e3daf2, local7_4_m96b1721ac7e3daf2, 182, 5);
      if (arg0_m96b1721ac7e3daf2.getJumpCooldown() > 0) {
         arg1_m96b1721ac7e3daf2.blitSprite(RenderType::guiTextured, JUMP_BAR_COOLDOWN_SPRITE, arg2_m96b1721ac7e3daf2, local7_4_m96b1721ac7e3daf2, 182, 5);
      } else if (local6_3_m96b1721ac7e3daf2 > 0) {
         arg1_m96b1721ac7e3daf2.blitSprite(
            RenderType::guiTextured, JUMP_BAR_PROGRESS_SPRITE, 182, 5, 0, 0, arg2_m96b1721ac7e3daf2, local7_4_m96b1721ac7e3daf2, local6_3_m96b1721ac7e3daf2, 5
         );
      }

      Profiler.get().pop();
   }

   public void render(GuiGraphics arg0_mc951135d82b65dc7, DeltaTracker arg1_mc951135d82b65dc7) {
      this.layers.render(arg0_mc951135d82b65dc7, arg1_mc951135d82b65dc7);
   }

   private Component buildDonatComponent(Component arg0_m5020ae6ff2057dd9, Style arg1_m5020ae6ff2057dd9) {
      InfoSpoof local3_1_m5020ae6ff2057dd9 = InfoSpoof.INSTANCE.get();
      MutableComponent local4_2_m5020ae6ff2057dd9 = Component.literal("").setStyle(arg1_m5020ae6ff2057dd9);
      String local5_3_m5020ae6ff2057dd9 = contentString(arg0_m5020ae6ff2057dd9);
      if (!local5_3_m5020ae6ff2057dd9.isEmpty()) {
         String local6_4_m5020ae6ff2057dd9 = this.applyDonateAnimated(local5_3_m5020ae6ff2057dd9, local3_1_m5020ae6ff2057dd9);
         local4_2_m5020ae6ff2057dd9.append(Component.literal(local6_4_m5020ae6ff2057dd9).setStyle(arg0_m5020ae6ff2057dd9.getStyle()));
      }

      for (Component local7_7_m5020ae6ff2057dd9 : arg0_m5020ae6ff2057dd9.getSiblings()) {
         local4_2_m5020ae6ff2057dd9.append(this.buildDonatComponent(local7_7_m5020ae6ff2057dd9, local7_7_m5020ae6ff2057dd9.getStyle()));
      }

      return local4_2_m5020ae6ff2057dd9;
   }

   private void renderTabList(GuiGraphics arg0_m69efe46dd4e1e596, DeltaTracker arg1_m69efe46dd4e1e596) {
      Scoreboard local3_1_m69efe46dd4e1e596 = this.minecraft.level.getScoreboard();
      Objective local4_2_m69efe46dd4e1e596 = local3_1_m69efe46dd4e1e596.getDisplayObjective(DisplaySlot.LIST);
      BetterMinecraft local5_3_m69efe46dd4e1e596 = BetterMinecraft.INSTANCE.get();
      boolean local6_6_m69efe46dd4e1e596 = local5_3_m69efe46dd4e1e596.isEnabled() && BetterMinecraft.enhancementOptions.isSelected("Таб");
      boolean local7_10_m69efe46dd4e1e596 = this.minecraft.options.keyPlayerList.isDown()
         && (!this.minecraft.isLocalServer() || this.minecraft.player.connection.getListedOnlinePlayers().size() > 1 || local4_2_m69efe46dd4e1e596 != null);
      if (local6_6_m69efe46dd4e1e596) {
         this.tabList.setVisible(local7_10_m69efe46dd4e1e596);
         this.tabList.animation.update();
         if (this.tabList.animation.getValue() > 0.0) {
            this.tabList.render(arg0_m69efe46dd4e1e596, arg0_m69efe46dd4e1e596.guiWidth(), local3_1_m69efe46dd4e1e596, local4_2_m69efe46dd4e1e596);
         }
      } else if (!local7_10_m69efe46dd4e1e596) {
         this.tabList.setVisible(false);
      } else {
         this.tabList.setVisible(true);
         this.tabList.render(arg0_m69efe46dd4e1e596, arg0_m69efe46dd4e1e596.guiWidth(), local3_1_m69efe46dd4e1e596, local4_2_m69efe46dd4e1e596);
      }
   }

   private int getVehicleMaxHearts(@Nullable LivingEntity arg0_m08a001ed04391c67) {
      if (arg0_m08a001ed04391c67 != null && arg0_m08a001ed04391c67.showVehicleHealth()) {
         float local2_1_m08a001ed04391c67 = arg0_m08a001ed04391c67.getMaxHealth();
         int local3_2_m08a001ed04391c67 = (int)(local2_1_m08a001ed04391c67 + 0.5F) / 2;
         if (local3_2_m08a001ed04391c67 > 30) {
            local3_2_m08a001ed04391c67 = 30;
         }

         return local3_2_m08a001ed04391c67;
      } else {
         return 0;
      }
   }

   private static void renderArmor(
      GuiGraphics arg0_mea4e9734382e5eab,
      Player arg1_mea4e9734382e5eab,
      int arg2_mea4e9734382e5eab,
      int arg3_mea4e9734382e5eab,
      int arg4_mea4e9734382e5eab,
      int arg5_mea4e9734382e5eab
   ) {
      int local6_1_mea4e9734382e5eab;
      boolean var24;
      label70: {
         local6_1_mea4e9734382e5eab = arg1_mea4e9734382e5eab.getArmorValue();
         if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
            BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
            if (BetterMinecraft.enhancementOptions.isSelected("Броня")) {
               var24 = true;
               break label70;
            }
         }

         var24 = false;
      }

      boolean local7_4_mea4e9734382e5eab = var24;
      if (local7_4_mea4e9734382e5eab) {
         if (lastArmorValue != local6_1_mea4e9734382e5eab) {
            armorAnim.animate(local6_1_mea4e9734382e5eab, 0.2, Easings.QUART_OUT);
            lastArmorValue = local6_1_mea4e9734382e5eab;
         }

         armorAnim.update();
         float local8_6_mea4e9734382e5eab = (float)armorAnim.getValue();
         if (local6_1_mea4e9734382e5eab > 0 || local8_6_mea4e9734382e5eab > 0.05F) {
            int local9_8_mea4e9734382e5eab = arg2_mea4e9734382e5eab - (arg3_mea4e9734382e5eab - 1) * arg4_mea4e9734382e5eab - 10;

            for (int local10_9_mea4e9734382e5eab = 0; local10_9_mea4e9734382e5eab < 10; local10_9_mea4e9734382e5eab++) {
               int local11_10_mea4e9734382e5eab = arg5_mea4e9734382e5eab + local10_9_mea4e9734382e5eab * 8;
               int local12_11_mea4e9734382e5eab = local10_9_mea4e9734382e5eab * 2;
               float local13_12_mea4e9734382e5eab = Mth.clamp(local8_6_mea4e9734382e5eab - local12_11_mea4e9734382e5eab, 0.0F, 2.0F);
               float local14_13_mea4e9734382e5eab = Mth.clamp(local8_6_mea4e9734382e5eab - local12_11_mea4e9734382e5eab, 0.0F, 1.0F);
               if (!(local13_12_mea4e9734382e5eab <= 0.01F)) {
                  if (local13_12_mea4e9734382e5eab >= 1.99F) {
                     arg0_mea4e9734382e5eab.blitSprite(
                        RenderType::guiTextured, ARMOR_FULL_SPRITE, local11_10_mea4e9734382e5eab, local9_8_mea4e9734382e5eab, 9, 9
                     );
                  } else if (local13_12_mea4e9734382e5eab >= 1.0F) {
                     float local15_16_mea4e9734382e5eab = local13_12_mea4e9734382e5eab - 1.0F;
                     float local16_17_mea4e9734382e5eab = 0.4F + local15_16_mea4e9734382e5eab * 0.6F;
                     int local17_18_mea4e9734382e5eab = (int)(local15_16_mea4e9734382e5eab * 255.0F);
                     arg0_mea4e9734382e5eab.blitSprite(
                        RenderType::guiTextured, ARMOR_HALF_SPRITE, local11_10_mea4e9734382e5eab, local9_8_mea4e9734382e5eab, 9, 9
                     );
                     renderArmorFancy(
                        arg0_mea4e9734382e5eab,
                        ARMOR_FULL_SPRITE,
                        local11_10_mea4e9734382e5eab,
                        local9_8_mea4e9734382e5eab,
                        local16_17_mea4e9734382e5eab,
                        local17_18_mea4e9734382e5eab
                     );
                  } else {
                     float local15_21_mea4e9734382e5eab = local14_13_mea4e9734382e5eab;
                     if (local15_21_mea4e9734382e5eab >= 0.99F) {
                        arg0_mea4e9734382e5eab.blitSprite(
                           RenderType::guiTextured, ARMOR_HALF_SPRITE, local11_10_mea4e9734382e5eab, local9_8_mea4e9734382e5eab, 9, 9
                        );
                     } else {
                        float local16_23_mea4e9734382e5eab = 0.4F + local15_21_mea4e9734382e5eab * 0.6F;
                        int local17_24_mea4e9734382e5eab = (int)(local15_21_mea4e9734382e5eab * 255.0F);
                        renderArmorFancy(
                           arg0_mea4e9734382e5eab,
                           ARMOR_HALF_SPRITE,
                           local11_10_mea4e9734382e5eab,
                           local9_8_mea4e9734382e5eab,
                           local16_23_mea4e9734382e5eab,
                           local17_24_mea4e9734382e5eab
                        );
                     }
                  }
               }
            }
         }
      } else if (local6_1_mea4e9734382e5eab > 0) {
         int local8_28_mea4e9734382e5eab = arg2_mea4e9734382e5eab - (arg3_mea4e9734382e5eab - 1) * arg4_mea4e9734382e5eab - 10;

         for (int local9_29_mea4e9734382e5eab = 0; local9_29_mea4e9734382e5eab < 10; local9_29_mea4e9734382e5eab++) {
            int local10_30_mea4e9734382e5eab = arg5_mea4e9734382e5eab + local9_29_mea4e9734382e5eab * 8;
            if (local9_29_mea4e9734382e5eab * 2 + 1 < local6_1_mea4e9734382e5eab) {
               arg0_mea4e9734382e5eab.blitSprite(RenderType::guiTextured, ARMOR_FULL_SPRITE, local10_30_mea4e9734382e5eab, local8_28_mea4e9734382e5eab, 9, 9);
            }

            if (local9_29_mea4e9734382e5eab * 2 + 1 == local6_1_mea4e9734382e5eab) {
               arg0_mea4e9734382e5eab.blitSprite(RenderType::guiTextured, ARMOR_HALF_SPRITE, local10_30_mea4e9734382e5eab, local8_28_mea4e9734382e5eab, 9, 9);
            }

            if (local9_29_mea4e9734382e5eab * 2 + 1 > local6_1_mea4e9734382e5eab) {
               arg0_mea4e9734382e5eab.blitSprite(RenderType::guiTextured, ARMOR_EMPTY_SPRITE, local10_30_mea4e9734382e5eab, local8_28_mea4e9734382e5eab, 9, 9);
            }
         }
      }
   }

   public void setOverlayMessage(Component arg0_mc80f3b748221b69a, boolean arg1_mc80f3b748221b69a) {
      this.setChatDisabledByPlayerShown(false);
      this.overlayMessageString = arg0_mc80f3b748221b69a;
      this.overlayMessageTime = 60;
      this.animateOverlayMessageColor = arg1_mc80f3b748221b69a;
   }

   private void renderTextureOverlay(GuiGraphics arg0_m31fd731ae454723f, ResourceLocation arg1_m31fd731ae454723f, float arg2_m31fd731ae454723f) {
      int local4_1_m31fd731ae454723f = ARGB.white(arg2_m31fd731ae454723f);
      arg0_m31fd731ae454723f.blit(
         RenderType::guiTexturedOverlay,
         arg1_m31fd731ae454723f,
         0,
         0,
         0.0F,
         0.0F,
         arg0_m31fd731ae454723f.guiWidth(),
         arg0_m31fd731ae454723f.guiHeight(),
         arg0_m31fd731ae454723f.guiWidth(),
         arg0_m31fd731ae454723f.guiHeight(),
         local4_1_m31fd731ae454723f
      );
   }

   private int getVisibleVehicleHeartRows(int arg0_mceea78bcf6f07b66) {
      return (int)Math.ceil(arg0_mceea78bcf6f07b66 / 10.0);
   }

   private void checkBetterChange(boolean arg0_m47fc2f0b4e4c3aff) {
      if (arg0_m47fc2f0b4e4c3aff != this.lastIsbetter) {
         this.lastIsbetter = arg0_m47fc2f0b4e4c3aff;
         this.betterTransitionStart = System.currentTimeMillis();
      }
   }

   private Component transformText(Component arg0_mf0e300c80370442a) {
      InfoSpoof local2_1_mf0e300c80370442a = InfoSpoof.INSTANCE.get();
      BetterMinecraft local3_2_mf0e300c80370442a = BetterMinecraft.INSTANCE.get();
      this.checkThemeChange();
      boolean local4_5_mf0e300c80370442a = local3_2_mf0e300c80370442a.isEnabled() && BetterMinecraft.enhancementOptions.isSelected("Таблица");
      this.checkBetterChange(local4_5_mf0e300c80370442a);
      boolean local5_6_mf0e300c80370442a = local2_1_mf0e300c80370442a.isEnabled();
      int local6_9_mf0e300c80370442a = this.computeSpoofVersion(local2_1_mf0e300c80370442a) * 31 + (local4_5_mf0e300c80370442a ? 1 : 0);
      if (local6_9_mf0e300c80370442a != this.spoofVersion) {
         this.spoofVersion = local6_9_mf0e300c80370442a;
         this.spoofCache.clear();
      }

      boolean local7_14_mf0e300c80370442a = local4_5_mf0e300c80370442a || this.betterTransitioning();
      boolean local8_18_mf0e300c80370442a = !local2_1_mf0e300c80370442a.isAnarchyInactive() || !local2_1_mf0e300c80370442a.isDonationInactive() || !local3_2_mf0e300c80370442a.isNumberAnimationComplete();
      if (!local5_6_mf0e300c80370442a && !local7_14_mf0e300c80370442a && !local8_18_mf0e300c80370442a) {
         return arg0_mf0e300c80370442a;
      }

      String local9_20_mf0e300c80370442a = arg0_mf0e300c80370442a.getString();
      boolean local10_25_mf0e300c80370442a = local5_6_mf0e300c80370442a && local2_1_mf0e300c80370442a.spoofTargets.isSelected("Анку") || !local2_1_mf0e300c80370442a.isAnarchyInactive();
      local10_25_mf0e300c80370442a = local10_25_mf0e300c80370442a && local9_20_mf0e300c80370442a.indexOf("Анархия") >= 0;
      boolean local11_33_mf0e300c80370442a = (
            local5_6_mf0e300c80370442a && local2_1_mf0e300c80370442a.spoofTargets.isSelected("Донат") || !local2_1_mf0e300c80370442a.isDonationInactive()
         )
         && (
            local9_20_mf0e300c80370442a.indexOf("Ранг:") >= 0
               || local9_20_mf0e300c80370442a.indexOf("Донат") >= 0
               || local9_20_mf0e300c80370442a.indexOf("/don") >= 0
         );
      boolean local12_37_mf0e300c80370442a = (local4_5_mf0e300c80370442a || !local3_2_mf0e300c80370442a.isNumberAnimationComplete())
         && local9_20_mf0e300c80370442a.indexOf("Монет") >= 0;
      boolean local13_40_mf0e300c80370442a = local7_14_mf0e300c80370442a && local9_20_mf0e300c80370442a.indexOf("Анархия") >= 0;
      boolean local14_43_mf0e300c80370442a = local7_14_mf0e300c80370442a && hasBorder(local9_20_mf0e300c80370442a);
      if (!local10_25_mf0e300c80370442a
         && !local11_33_mf0e300c80370442a
         && !local14_43_mf0e300c80370442a
         && !local13_40_mf0e300c80370442a
         && !local12_37_mf0e300c80370442a) {
         return arg0_mf0e300c80370442a;
      }

      boolean local15_48_mf0e300c80370442a = local11_33_mf0e300c80370442a
         && (
            local9_20_mf0e300c80370442a.indexOf("Ранг:") >= 0
               || arg0_mf0e300c80370442a.getSiblings().stream().anyMatch(arg0_mfc518921cdc7aa88 -> arg0_mfc518921cdc7aa88.getString().contains("Ранг:"))
         );
      boolean local16_52_mf0e300c80370442a = local15_48_mf0e300c80370442a
         || local14_43_mf0e300c80370442a
         || local10_25_mf0e300c80370442a
         || local13_40_mf0e300c80370442a
         || local11_33_mf0e300c80370442a;
      boolean local17_56_mf0e300c80370442a = local12_37_mf0e300c80370442a
         || local16_52_mf0e300c80370442a
            && (
               this.themeTransitioning()
                  || this.betterTransitioning()
                  || !local2_1_mf0e300c80370442a.isAnarchyInactive()
                  || !local2_1_mf0e300c80370442a.isDonationInactive()
                  || !local3_2_mf0e300c80370442a.isNumberAnimationComplete()
            );
      if (!local17_56_mf0e300c80370442a) {
         Component local18_57_mf0e300c80370442a = this.spoofCache.get(local9_20_mf0e300c80370442a);
         if (local18_57_mf0e300c80370442a != null) {
            return local18_57_mf0e300c80370442a;
         }
      }

      Component local18_59_mf0e300c80370442a = this.transformUncached(
         arg0_mf0e300c80370442a,
         local9_20_mf0e300c80370442a,
         local2_1_mf0e300c80370442a,
         local3_2_mf0e300c80370442a,
         local10_25_mf0e300c80370442a,
         local11_33_mf0e300c80370442a,
         local14_43_mf0e300c80370442a,
         local4_5_mf0e300c80370442a,
         local13_40_mf0e300c80370442a,
         local12_37_mf0e300c80370442a
      );
      if (!local17_56_mf0e300c80370442a) {
         this.spoofCache.put(local9_20_mf0e300c80370442a, local18_59_mf0e300c80370442a);
      } else {
         this.spoofCache.remove(local9_20_mf0e300c80370442a);
      }

      return local18_59_mf0e300c80370442a;
   }

   private Component buildDonatComponent(List<Component> arg0_me6b1aa7e2d62969a, Style arg1_me6b1aa7e2d62969a) {
      MutableComponent local3_1_me6b1aa7e2d62969a = Component.literal("").setStyle(arg1_me6b1aa7e2d62969a);

      for (Component local5_3_me6b1aa7e2d62969a : arg0_me6b1aa7e2d62969a) {
         if (!local5_3_me6b1aa7e2d62969a.getSiblings().isEmpty()) {
            local3_1_me6b1aa7e2d62969a.append(this.buildDonatComponent(local5_3_me6b1aa7e2d62969a.getSiblings(), local5_3_me6b1aa7e2d62969a.getStyle()));
         } else {
            String local6_5_me6b1aa7e2d62969a = local5_3_me6b1aa7e2d62969a.getString();
            String local7_6_me6b1aa7e2d62969a = local6_5_me6b1aa7e2d62969a.replace("Донат", "ТГК:").replace("/don", "@britvamyst");
            local3_1_me6b1aa7e2d62969a.append(Component.literal(local7_6_me6b1aa7e2d62969a).setStyle(local5_3_me6b1aa7e2d62969a.getStyle()));
         }
      }

      return local3_1_me6b1aa7e2d62969a;
   }

   private void renderExperienceBar(GuiGraphics arg0_m12eb9ff78113958c, int arg1_m12eb9ff78113958c) {
      Profiler.get().push("expBar");
      int local3_1_m12eb9ff78113958c = this.minecraft.player.getXpNeededForNextLevel();
      if (local3_1_m12eb9ff78113958c > 0) {
         boolean var9;
         label24: {
            if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
               BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
               if (BetterMinecraft.enhancementOptions.isSelected("Опыт")) {
                  var9 = true;
                  break label24;
               }
            }

            var9 = false;
         }

         boolean local4_4_m12eb9ff78113958c = var9;
         int local5_5_m12eb9ff78113958c = 182;
         float local6_6_m12eb9ff78113958c = this.minecraft.player.experienceProgress;
         if (local4_4_m12eb9ff78113958c) {
            if (this.lastExpProgress != local6_6_m12eb9ff78113958c) {
               this.expBarAnim.animate(local6_6_m12eb9ff78113958c, 0.3, Easings.QUART_OUT);
               this.lastExpProgress = local6_6_m12eb9ff78113958c;
            }

            this.expBarAnim.update();
            local6_6_m12eb9ff78113958c = (float)this.expBarAnim.getValue();
         }

         int local7_9_m12eb9ff78113958c = (int)(local6_6_m12eb9ff78113958c * 183.0F);
         int local8_10_m12eb9ff78113958c = arg0_m12eb9ff78113958c.guiHeight() - 32 + 3;
         arg0_m12eb9ff78113958c.blitSprite(
            RenderType::guiTextured, EXPERIENCE_BAR_BACKGROUND_SPRITE, arg1_m12eb9ff78113958c, local8_10_m12eb9ff78113958c, 182, 5
         );
         if (local7_9_m12eb9ff78113958c > 0) {
            arg0_m12eb9ff78113958c.blitSprite(
               RenderType::guiTextured,
               EXPERIENCE_BAR_PROGRESS_SPRITE,
               182,
               5,
               0,
               0,
               arg1_m12eb9ff78113958c,
               local8_10_m12eb9ff78113958c,
               local7_9_m12eb9ff78113958c,
               5
            );
         }
      }

      Profiler.get().pop();
   }

   public SpectatorGui getSpectatorGui() {
      return this.spectatorGui;
   }

   private void renderConfusionOverlay(GuiGraphics arg0_mcf9abfa44fd692d9, float arg1_mcf9abfa44fd692d9) {
      int local3_1_mcf9abfa44fd692d9 = arg0_mcf9abfa44fd692d9.guiWidth();
      int local4_2_mcf9abfa44fd692d9 = arg0_mcf9abfa44fd692d9.guiHeight();
      arg0_mcf9abfa44fd692d9.pose().pushPose();
      float local5_3_mcf9abfa44fd692d9 = Mth.lerp(arg1_mcf9abfa44fd692d9, 2.0F, 1.0F);
      arg0_mcf9abfa44fd692d9.pose().translate(local3_1_mcf9abfa44fd692d9 / 2.0F, local4_2_mcf9abfa44fd692d9 / 2.0F, 0.0F);
      arg0_mcf9abfa44fd692d9.pose().scale(local5_3_mcf9abfa44fd692d9, local5_3_mcf9abfa44fd692d9, local5_3_mcf9abfa44fd692d9);
      arg0_mcf9abfa44fd692d9.pose().translate(-local3_1_mcf9abfa44fd692d9 / 2.0F, -local4_2_mcf9abfa44fd692d9 / 2.0F, 0.0F);
      float local6_4_mcf9abfa44fd692d9 = 0.2F * arg1_mcf9abfa44fd692d9;
      float local7_5_mcf9abfa44fd692d9 = 0.4F * arg1_mcf9abfa44fd692d9;
      float local8_6_mcf9abfa44fd692d9 = 0.2F * arg1_mcf9abfa44fd692d9;
      arg0_mcf9abfa44fd692d9.blit(
         arg0_m7c47c7b4110c42b9 -> RenderType.guiNauseaOverlay(),
         NAUSEA_LOCATION,
         0,
         0,
         0.0F,
         0.0F,
         local3_1_mcf9abfa44fd692d9,
         local4_2_mcf9abfa44fd692d9,
         local3_1_mcf9abfa44fd692d9,
         local4_2_mcf9abfa44fd692d9,
         ARGB.colorFromFloat(1.0F, local6_4_mcf9abfa44fd692d9, local7_5_mcf9abfa44fd692d9, local8_6_mcf9abfa44fd692d9)
      );
      arg0_mcf9abfa44fd692d9.pose().popPose();
   }

   private Component buildRankComponent(Component arg0_md92e4ac231decfd7, Style arg1_md92e4ac231decfd7, InfoSpoof arg2_md92e4ac231decfd7) {
      MutableComponent local4_1_md92e4ac231decfd7 = Component.literal("").setStyle(arg1_md92e4ac231decfd7);
      String local5_2_md92e4ac231decfd7 = "БритваЮзер";
      String[] local6_3_md92e4ac231decfd7 = new String[]{
         "Игрок", "Барон", "Страж", "Герой", "Аспид", "Сквид", "Глава", "Элита", "Титан", "Принц", "Князь", "Герцог", "БритваЮзер"
      };
      float local7_4_md92e4ac231decfd7 = arg2_md92e4ac231decfd7.getDonationProgress();
      String local8_5_md92e4ac231decfd7 = contentString(arg0_md92e4ac231decfd7);
      if (!local8_5_md92e4ac231decfd7.isEmpty()) {
         boolean local9_6_md92e4ac231decfd7 = false;

         for (String local13_8_md92e4ac231decfd7 : local6_3_md92e4ac231decfd7) {
            int local14_9_md92e4ac231decfd7 = local8_5_md92e4ac231decfd7.indexOf(local13_8_md92e4ac231decfd7);
            if (local14_9_md92e4ac231decfd7 >= 0) {
               String local15_10_md92e4ac231decfd7 = local8_5_md92e4ac231decfd7.substring(0, local14_9_md92e4ac231decfd7);
               String local16_11_md92e4ac231decfd7 = local8_5_md92e4ac231decfd7.substring(local14_9_md92e4ac231decfd7 + local13_8_md92e4ac231decfd7.length());
               String local17_12_md92e4ac231decfd7 = arg2_md92e4ac231decfd7.animateDonation(local13_8_md92e4ac231decfd7, local5_2_md92e4ac231decfd7, "rank");
               if (!local15_10_md92e4ac231decfd7.isEmpty()) {
                  local4_1_md92e4ac231decfd7.append(Component.literal(local15_10_md92e4ac231decfd7).setStyle(arg0_md92e4ac231decfd7.getStyle()));
               }

               local4_1_md92e4ac231decfd7.append(
                  this.gradientBlend(local17_12_md92e4ac231decfd7, arg0_md92e4ac231decfd7.getStyle(), local7_4_md92e4ac231decfd7)
               );
               if (!local16_11_md92e4ac231decfd7.isEmpty()) {
                  local4_1_md92e4ac231decfd7.append(Component.literal(local16_11_md92e4ac231decfd7).setStyle(arg0_md92e4ac231decfd7.getStyle()));
               }

               local9_6_md92e4ac231decfd7 = true;
               break;
            }
         }

         if (!local9_6_md92e4ac231decfd7) {
            local4_1_md92e4ac231decfd7.append(Component.literal(local8_5_md92e4ac231decfd7).setStyle(arg0_md92e4ac231decfd7.getStyle()));
         }
      }

      for (Component local10_19_md92e4ac231decfd7 : arg0_md92e4ac231decfd7.getSiblings()) {
         local4_1_md92e4ac231decfd7.append(
            this.buildRankComponent(local10_19_md92e4ac231decfd7, local10_19_md92e4ac231decfd7.getStyle(), arg2_md92e4ac231decfd7)
         );
      }

      return local4_1_md92e4ac231decfd7;
   }

   @Nullable
   private Player getCameraPlayer() {
      return this.minecraft.getCameraEntity() instanceof Player local1_1_me6aafcfb74416eaa ? local1_1_me6aafcfb74416eaa : null;
   }

   private void renderExperienceLevel(GuiGraphics arg0_m79d1e6e6c9fb986d, DeltaTracker arg1_m79d1e6e6c9fb986d) {
      if (!this.fpvHidesHud()) {
         int local3_2_m79d1e6e6c9fb986d = this.minecraft.player.experienceLevel;
         if (this.isExperienceBarVisible() && local3_2_m79d1e6e6c9fb986d > 0) {
            Profiler.get().push("expLevel");
            String local4_3_m79d1e6e6c9fb986d = local3_2_m79d1e6e6c9fb986d + "";
            int local5_4_m79d1e6e6c9fb986d = (arg0_m79d1e6e6c9fb986d.guiWidth() - this.getFont().width(local4_3_m79d1e6e6c9fb986d)) / 2;
            int local6_5_m79d1e6e6c9fb986d = arg0_m79d1e6e6c9fb986d.guiHeight() - 31 - 4;
            arg0_m79d1e6e6c9fb986d.drawString(this.getFont(), local4_3_m79d1e6e6c9fb986d, local5_4_m79d1e6e6c9fb986d + 1, local6_5_m79d1e6e6c9fb986d, 0, false);
            arg0_m79d1e6e6c9fb986d.drawString(this.getFont(), local4_3_m79d1e6e6c9fb986d, local5_4_m79d1e6e6c9fb986d - 1, local6_5_m79d1e6e6c9fb986d, 0, false);
            arg0_m79d1e6e6c9fb986d.drawString(this.getFont(), local4_3_m79d1e6e6c9fb986d, local5_4_m79d1e6e6c9fb986d, local6_5_m79d1e6e6c9fb986d + 1, 0, false);
            arg0_m79d1e6e6c9fb986d.drawString(this.getFont(), local4_3_m79d1e6e6c9fb986d, local5_4_m79d1e6e6c9fb986d, local6_5_m79d1e6e6c9fb986d - 1, 0, false);
            arg0_m79d1e6e6c9fb986d.drawString(
               this.getFont(), local4_3_m79d1e6e6c9fb986d, local5_4_m79d1e6e6c9fb986d, local6_5_m79d1e6e6c9fb986d, 8453920, false
            );
            Profiler.get().pop();
         }
      }
   }

   private boolean sidebarAnimating() {
      InfoSpoof local1_1_md305cfc8f1c3f654 = InfoSpoof.INSTANCE.get();
      BetterMinecraft local2_2_md305cfc8f1c3f654 = BetterMinecraft.INSTANCE.get();
      return !local1_1_md305cfc8f1c3f654.isAnarchyInactive() || !local1_1_md305cfc8f1c3f654.isDonationInactive() || !local2_2_md305cfc8f1c3f654.isNumberAnimationComplete() || this.betterTransitioning();
   }

   private void renderVignette(GuiGraphics arg0_m455376cacc2a04be, @Nullable Entity arg1_m455376cacc2a04be) {
      WorldBorder local3_1_m455376cacc2a04be = this.minecraft.level.getWorldBorder();
      float local4_2_m455376cacc2a04be = 0.0F;
      if (arg1_m455376cacc2a04be != null) {
         float local5_3_m455376cacc2a04be = (float)local3_1_m455376cacc2a04be.getDistanceToBorder(arg1_m455376cacc2a04be);
         double local6_4_m455376cacc2a04be = Math.min(
            local3_1_m455376cacc2a04be.getLerpSpeed() * local3_1_m455376cacc2a04be.getWarningTime() * 1000.0,
            Math.abs(local3_1_m455376cacc2a04be.getLerpTarget() - local3_1_m455376cacc2a04be.getSize())
         );
         double local8_5_m455376cacc2a04be = Math.max(local3_1_m455376cacc2a04be.getWarningBlocks(), local6_4_m455376cacc2a04be);
         if (local5_3_m455376cacc2a04be < local8_5_m455376cacc2a04be) {
            local4_2_m455376cacc2a04be = 1.0F - (float)(local5_3_m455376cacc2a04be / local8_5_m455376cacc2a04be);
         }
      }

      int local5_7_m455376cacc2a04be;
      if (local4_2_m455376cacc2a04be > 0.0F) {
         local4_2_m455376cacc2a04be = Mth.clamp(local4_2_m455376cacc2a04be, 0.0F, 1.0F);
         local5_7_m455376cacc2a04be = ARGB.colorFromFloat(1.0F, 0.0F, local4_2_m455376cacc2a04be, local4_2_m455376cacc2a04be);
      } else {
         float local6_9_m455376cacc2a04be = this.vignetteBrightness;
         local6_9_m455376cacc2a04be = Mth.clamp(local6_9_m455376cacc2a04be, 0.0F, 1.0F);
         local5_7_m455376cacc2a04be = ARGB.colorFromFloat(1.0F, local6_9_m455376cacc2a04be, local6_9_m455376cacc2a04be, local6_9_m455376cacc2a04be);
      }

      arg0_m455376cacc2a04be.blit(
         RenderType::vignette,
         VIGNETTE_LOCATION,
         0,
         0,
         0.0F,
         0.0F,
         arg0_m455376cacc2a04be.guiWidth(),
         arg0_m455376cacc2a04be.guiHeight(),
         arg0_m455376cacc2a04be.guiWidth(),
         arg0_m455376cacc2a04be.guiHeight(),
         local5_7_m455376cacc2a04be
      );
   }

   private void renderHeartFancy(
      GuiGraphics arg0_mad49ef9369078f8c,
      Gui.HeartType arg1_mad49ef9369078f8c,
      int arg2_mad49ef9369078f8c,
      int arg3_mad49ef9369078f8c,
      boolean arg4_mad49ef9369078f8c,
      boolean arg5_mad49ef9369078f8c,
      float arg6_mad49ef9369078f8c,
      int arg7_mad49ef9369078f8c
   ) {
      arg6_mad49ef9369078f8c = Mth.clamp(arg6_mad49ef9369078f8c, 0.0F, 1.0F);
      arg7_mad49ef9369078f8c = Mth.clamp(arg7_mad49ef9369078f8c, 0, 255);
      if (!(arg6_mad49ef9369078f8c <= 0.01F) && arg7_mad49ef9369078f8c > 2) {
         arg0_mad49ef9369078f8c.pose().pushPose();
         float local9_3_mad49ef9369078f8c = arg2_mad49ef9369078f8c + 4.5F;
         float local10_4_mad49ef9369078f8c = arg3_mad49ef9369078f8c + 4.5F;
         arg0_mad49ef9369078f8c.pose().translate(local9_3_mad49ef9369078f8c, local10_4_mad49ef9369078f8c, 0.0F);
         arg0_mad49ef9369078f8c.pose().scale(arg6_mad49ef9369078f8c, arg6_mad49ef9369078f8c, 1.0F);
         arg0_mad49ef9369078f8c.pose().translate(-local9_3_mad49ef9369078f8c, -local10_4_mad49ef9369078f8c, 0.0F);
         arg0_mad49ef9369078f8c.blitSprite(
            RenderType::guiTextured,
            arg1_mad49ef9369078f8c.getSprite(arg4_mad49ef9369078f8c, arg5_mad49ef9369078f8c, false),
            arg2_mad49ef9369078f8c,
            arg3_mad49ef9369078f8c,
            9,
            9,
            ARGB.color(arg7_mad49ef9369078f8c, 255, 255, 255)
         );
         arg0_mad49ef9369078f8c.pose().popPose();
      }
   }

   private boolean themeTransitioning() {
      return this.curColors != null && this.prevColors != null ? System.currentTimeMillis() - this.transitionStart < 600L : false;
   }

   private boolean isExperienceBarVisible() {
      return this.minecraft.player.jumpableVehicle() == null && this.minecraft.gameMode.hasExperience();
   }

   private void renderOverlayMessage(GuiGraphics arg0_mf7bb304244879460, DeltaTracker arg1_mf7bb304244879460) {
      Font local3_1_mf7bb304244879460 = this.getFont();
      if (this.overlayMessageString != null && this.overlayMessageTime > 0) {
         Profiler.get().push("overlayMessage");
         float local4_2_mf7bb304244879460 = this.overlayMessageTime - arg1_mf7bb304244879460.getGameTimeDeltaPartialTick(false);
         int local5_3_mf7bb304244879460 = (int)(local4_2_mf7bb304244879460 * 255.0F / 20.0F);
         if (local5_3_mf7bb304244879460 > 255) {
            local5_3_mf7bb304244879460 = 255;
         }

         if (local5_3_mf7bb304244879460 > 8) {
            arg0_mf7bb304244879460.pose().pushPose();
            arg0_mf7bb304244879460.pose().translate(arg0_mf7bb304244879460.guiWidth() / 2, arg0_mf7bb304244879460.guiHeight() - 68, 0.0F);
            int local6_5_mf7bb304244879460;
            if (this.animateOverlayMessageColor) {
               local6_5_mf7bb304244879460 = Mth.hsvToArgb(local4_2_mf7bb304244879460 / 50.0F, 0.7F, 0.6F, local5_3_mf7bb304244879460);
            } else {
               local6_5_mf7bb304244879460 = ARGB.color(local5_3_mf7bb304244879460, -1);
            }

            int local7_8_mf7bb304244879460 = local3_1_mf7bb304244879460.width(this.overlayMessageString);
            arg0_mf7bb304244879460.drawStringWithBackdrop(
               local3_1_mf7bb304244879460,
               this.overlayMessageString,
               -local7_8_mf7bb304244879460 / 2,
               -4,
               local7_8_mf7bb304244879460,
               local6_5_mf7bb304244879460
            );
            arg0_mf7bb304244879460.pose().popPose();
         }

         Profiler.get().pop();
      }
   }

   private Component buildAnarchyBlend(
      Component arg0_m68c68132ca4cd59a, InfoSpoof arg1_m68c68132ca4cd59a, boolean arg2_m68c68132ca4cd59a, float arg3_m68c68132ca4cd59a
   ) {
      MutableComponent local5_1_m68c68132ca4cd59a = Component.literal("").setStyle(arg0_m68c68132ca4cd59a.getStyle());
      String local6_2_m68c68132ca4cd59a = contentString(arg0_m68c68132ca4cd59a);
      if (!local6_2_m68c68132ca4cd59a.isEmpty()) {
         String local7_5_m68c68132ca4cd59a = arg2_m68c68132ca4cd59a
            ? this.replaceAnarchyAnimated(local6_2_m68c68132ca4cd59a, arg1_m68c68132ca4cd59a)
            : local6_2_m68c68132ca4cd59a;
         local5_1_m68c68132ca4cd59a.append(this.gradientBlend(local7_5_m68c68132ca4cd59a, arg0_m68c68132ca4cd59a.getStyle(), arg3_m68c68132ca4cd59a));
      }

      for (Component local8_8_m68c68132ca4cd59a : arg0_m68c68132ca4cd59a.getSiblings()) {
         local5_1_m68c68132ca4cd59a.append(
            this.buildAnarchyBlend(local8_8_m68c68132ca4cd59a, arg1_m68c68132ca4cd59a, arg2_m68c68132ca4cd59a, arg3_m68c68132ca4cd59a)
         );
      }

      return local5_1_m68c68132ca4cd59a;
   }

   private float betterBlend(boolean arg0_mea833a01f66398ed) {
      float local2_1_mea833a01f66398ed = (float)(System.currentTimeMillis() - this.betterTransitionStart) / 500.0F;
      if (local2_1_mea833a01f66398ed > 1.0F) {
         local2_1_mea833a01f66398ed = 1.0F;
      }

      local2_1_mea833a01f66398ed = local2_1_mea833a01f66398ed * local2_1_mea833a01f66398ed * (3.0F - 2.0F * local2_1_mea833a01f66398ed);
      return arg0_mea833a01f66398ed ? local2_1_mea833a01f66398ed : 1.0F - local2_1_mea833a01f66398ed;
   }

   private boolean fpvHidesHud() {
      return sg.FpvDroneController.isCameraOwner() && sg.FpvDroneSettings.get().fadeVanillaHud;
   }

   private static void renderArmorFancy(
      GuiGraphics arg0_m01ab1ae69f0ed2bd,
      ResourceLocation arg1_m01ab1ae69f0ed2bd,
      int arg2_m01ab1ae69f0ed2bd,
      int arg3_m01ab1ae69f0ed2bd,
      float arg4_m01ab1ae69f0ed2bd,
      int arg5_m01ab1ae69f0ed2bd
   ) {
      arg4_m01ab1ae69f0ed2bd = Mth.clamp(arg4_m01ab1ae69f0ed2bd, 0.0F, 1.0F);
      arg5_m01ab1ae69f0ed2bd = Mth.clamp(arg5_m01ab1ae69f0ed2bd, 0, 255);
      if (!(arg4_m01ab1ae69f0ed2bd <= 0.01F) && arg5_m01ab1ae69f0ed2bd > 2) {
         arg0_m01ab1ae69f0ed2bd.pose().pushPose();
         float local6_3_m01ab1ae69f0ed2bd = arg2_m01ab1ae69f0ed2bd + 4.5F;
         float local7_4_m01ab1ae69f0ed2bd = arg3_m01ab1ae69f0ed2bd + 4.5F;
         arg0_m01ab1ae69f0ed2bd.pose().translate(local6_3_m01ab1ae69f0ed2bd, local7_4_m01ab1ae69f0ed2bd, 0.0F);
         arg0_m01ab1ae69f0ed2bd.pose().scale(arg4_m01ab1ae69f0ed2bd, arg4_m01ab1ae69f0ed2bd, 1.0F);
         arg0_m01ab1ae69f0ed2bd.pose().translate(-local6_3_m01ab1ae69f0ed2bd, -local7_4_m01ab1ae69f0ed2bd, 0.0F);
         arg0_m01ab1ae69f0ed2bd.blitSprite(
            RenderType::guiTextured,
            arg1_m01ab1ae69f0ed2bd,
            arg2_m01ab1ae69f0ed2bd,
            arg3_m01ab1ae69f0ed2bd,
            9,
            9,
            ARGB.color(arg5_m01ab1ae69f0ed2bd, 255, 255, 255)
         );
         arg0_m01ab1ae69f0ed2bd.pose().popPose();
      }
   }

   public Gui(Minecraft arg0_m0c89b8d8cd82025d) {
      this.minecraft = arg0_m0c89b8d8cd82025d;
      this.debugOverlay = new DebugScreenOverlay(arg0_m0c89b8d8cd82025d);
      this.spectatorGui = new SpectatorGui(arg0_m0c89b8d8cd82025d);
      this.chat = new ChatComponent(arg0_m0c89b8d8cd82025d);
      this.tabList = new PlayerTabOverlay(arg0_m0c89b8d8cd82025d, this);
      this.bossOverlay = new BossHealthOverlay(arg0_m0c89b8d8cd82025d);
      this.subtitleOverlay = new SubtitleOverlay(arg0_m0c89b8d8cd82025d);
      this.resetTitleTimes();
      LayeredDraw local2_1_m0c89b8d8cd82025d = new LayeredDraw()
         .add(this::renderCameraOverlays)
         .add(this::renderCrosshair)
         .add(this::renderHotbarAndDecorations)
         .add(this::renderExperienceLevel)
         .add(this::renderEffects)
         .add((arg0_ma7b74394ab2eadd0, arg1_ma7b74394ab2eadd0) -> this.bossOverlay.render(arg0_ma7b74394ab2eadd0));
      LayeredDraw local3_2_m0c89b8d8cd82025d = new LayeredDraw()
         .add(this::renderDemoOverlay)
         .add((arg0_m6ed63d47f7fc1a3a, arg1_m6ed63d47f7fc1a3a) -> {
            if (this.debugOverlay.showDebugScreen()) {
               this.debugOverlay.render(arg0_m6ed63d47f7fc1a3a);
            }
         })
         .add(this::renderScoreboardSidebar)
         .add(this::renderOverlayMessage)
         .add(this::renderTitle)
         .add(this::renderChat)
         .add(this::renderTabList)
         .add((arg0_m0bf1ef4dbf2dd2fe, arg1_m0bf1ef4dbf2dd2fe) -> this.subtitleOverlay.render(arg0_m0bf1ef4dbf2dd2fe));
      this.layers
         .add(local2_1_m0c89b8d8cd82025d, () -> !arg0_m0c89b8d8cd82025d.options.hideGui)
         .add(this::renderSleepOverlay)
         .add(local3_2_m0c89b8d8cd82025d, () -> !arg0_m0c89b8d8cd82025d.options.hideGui);
   }

   @OnlyIn(Dist.CLIENT)
   enum HeartType {
      CONTAINER(
         ResourceLocation.withDefaultNamespace("hud/heart/container"),
         ResourceLocation.withDefaultNamespace("hud/heart/container_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/container"),
         ResourceLocation.withDefaultNamespace("hud/heart/container_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/container_hardcore"),
         ResourceLocation.withDefaultNamespace("hud/heart/container_hardcore_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/container_hardcore"),
         ResourceLocation.withDefaultNamespace("hud/heart/container_hardcore_blinking")
      ),
      NORMAL(
         ResourceLocation.withDefaultNamespace("hud/heart/full"),
         ResourceLocation.withDefaultNamespace("hud/heart/full_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/half"),
         ResourceLocation.withDefaultNamespace("hud/heart/half_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/hardcore_full"),
         ResourceLocation.withDefaultNamespace("hud/heart/hardcore_full_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/hardcore_half"),
         ResourceLocation.withDefaultNamespace("hud/heart/hardcore_half_blinking")
      ),
      POISIONED(
         ResourceLocation.withDefaultNamespace("hud/heart/poisoned_full"),
         ResourceLocation.withDefaultNamespace("hud/heart/poisoned_full_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/poisoned_half"),
         ResourceLocation.withDefaultNamespace("hud/heart/poisoned_half_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/poisoned_hardcore_full"),
         ResourceLocation.withDefaultNamespace("hud/heart/poisoned_hardcore_full_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/poisoned_hardcore_half"),
         ResourceLocation.withDefaultNamespace("hud/heart/poisoned_hardcore_half_blinking")
      ),
      WITHERED(
         ResourceLocation.withDefaultNamespace("hud/heart/withered_full"),
         ResourceLocation.withDefaultNamespace("hud/heart/withered_full_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/withered_half"),
         ResourceLocation.withDefaultNamespace("hud/heart/withered_half_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/withered_hardcore_full"),
         ResourceLocation.withDefaultNamespace("hud/heart/withered_hardcore_full_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/withered_hardcore_half"),
         ResourceLocation.withDefaultNamespace("hud/heart/withered_hardcore_half_blinking")
      ),
      ABSORBING(
         ResourceLocation.withDefaultNamespace("hud/heart/absorbing_full"),
         ResourceLocation.withDefaultNamespace("hud/heart/absorbing_full_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/absorbing_half"),
         ResourceLocation.withDefaultNamespace("hud/heart/absorbing_half_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/absorbing_hardcore_full"),
         ResourceLocation.withDefaultNamespace("hud/heart/absorbing_hardcore_full_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/absorbing_hardcore_half"),
         ResourceLocation.withDefaultNamespace("hud/heart/absorbing_hardcore_half_blinking")
      ),
      FROZEN(
         ResourceLocation.withDefaultNamespace("hud/heart/frozen_full"),
         ResourceLocation.withDefaultNamespace("hud/heart/frozen_full_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/frozen_half"),
         ResourceLocation.withDefaultNamespace("hud/heart/frozen_half_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/frozen_hardcore_full"),
         ResourceLocation.withDefaultNamespace("hud/heart/frozen_hardcore_full_blinking"),
         ResourceLocation.withDefaultNamespace("hud/heart/frozen_hardcore_half"),
         ResourceLocation.withDefaultNamespace("hud/heart/frozen_hardcore_half_blinking")
      );

      private final ResourceLocation full;
      private final ResourceLocation fullBlinking;
      private final ResourceLocation half;
      private final ResourceLocation halfBlinking;
      private final ResourceLocation hardcoreFull;
      private final ResourceLocation hardcoreFullBlinking;
      private final ResourceLocation hardcoreHalf;
      private final ResourceLocation hardcoreHalfBlinking;

      HeartType(
         ResourceLocation arg2_mfea7ee2c3dc146be,
         ResourceLocation arg3_mfea7ee2c3dc146be,
         ResourceLocation arg4_mfea7ee2c3dc146be,
         ResourceLocation arg5_mfea7ee2c3dc146be,
         ResourceLocation arg6_mfea7ee2c3dc146be,
         ResourceLocation arg7_mfea7ee2c3dc146be,
         ResourceLocation arg8_mfea7ee2c3dc146be,
         ResourceLocation arg9_mfea7ee2c3dc146be
      ) {
         this.full = arg2_mfea7ee2c3dc146be;
         this.fullBlinking = arg3_mfea7ee2c3dc146be;
         this.half = arg4_mfea7ee2c3dc146be;
         this.halfBlinking = arg5_mfea7ee2c3dc146be;
         this.hardcoreFull = arg6_mfea7ee2c3dc146be;
         this.hardcoreFullBlinking = arg7_mfea7ee2c3dc146be;
         this.hardcoreHalf = arg8_mfea7ee2c3dc146be;
         this.hardcoreHalfBlinking = arg9_mfea7ee2c3dc146be;
      }

      public ResourceLocation getSprite(boolean arg0_m12556fcab0a2eb65, boolean arg1_m12556fcab0a2eb65, boolean arg2_m12556fcab0a2eb65) {
         if (!arg0_m12556fcab0a2eb65) {
            if (arg1_m12556fcab0a2eb65) {
               return arg2_m12556fcab0a2eb65 ? this.halfBlinking : this.half;
            } else {
               return arg2_m12556fcab0a2eb65 ? this.fullBlinking : this.full;
            }
         } else if (arg1_m12556fcab0a2eb65) {
            return arg2_m12556fcab0a2eb65 ? this.hardcoreHalfBlinking : this.hardcoreHalf;
         } else {
            return arg2_m12556fcab0a2eb65 ? this.hardcoreFullBlinking : this.hardcoreFull;
         }
      }

      static Gui.HeartType forPlayer(Player arg0_me39e7797b36245b0) {
         Gui.HeartType local1_1_me39e7797b36245b0;
         if (arg0_me39e7797b36245b0.hasEffect(MobEffects.POISON)) {
            local1_1_me39e7797b36245b0 = POISIONED;
         } else if (arg0_me39e7797b36245b0.hasEffect(MobEffects.WITHER)) {
            local1_1_me39e7797b36245b0 = WITHERED;
         } else if (arg0_me39e7797b36245b0.isFullyFrozen()) {
            local1_1_me39e7797b36245b0 = FROZEN;
         } else {
            local1_1_me39e7797b36245b0 = NORMAL;
         }

         return local1_1_me39e7797b36245b0;
      }
   }
}

package net.minecraft.client.gui.screens;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.ChatEvent;
import britva.client.module.impl.utils.BetterMinecraft;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.NarratorStatus;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.TabOrderedElement;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.ScreenNarrationCollector;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.Music;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public abstract class Screen extends AbstractContainerEventHandler implements Renderable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Component USAGE_NARRATION = Component.translatable("narrator.screen.usage");
   protected static final CubeMap CUBE_MAP = new CubeMap(ResourceLocation.withDefaultNamespace("textures/gui/title/background/panorama"));
   protected static final PanoramaRenderer PANORAMA = new PanoramaRenderer(CUBE_MAP);
   public static final ResourceLocation MENU_BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/menu_background.png");
   public static final ResourceLocation HEADER_SEPARATOR = ResourceLocation.withDefaultNamespace("textures/gui/header_separator.png");
   public static final ResourceLocation FOOTER_SEPARATOR = ResourceLocation.withDefaultNamespace("textures/gui/footer_separator.png");
   private static final ResourceLocation INWORLD_MENU_BACKGROUND = ResourceLocation.withDefaultNamespace("textures/gui/inworld_menu_background.png");
   public static final ResourceLocation INWORLD_HEADER_SEPARATOR = ResourceLocation.withDefaultNamespace("textures/gui/inworld_header_separator.png");
   public static final ResourceLocation INWORLD_FOOTER_SEPARATOR = ResourceLocation.withDefaultNamespace("textures/gui/inworld_footer_separator.png");
   protected final Component title;
   private final List<GuiEventListener> children = Lists.newArrayList();
   private final List<NarratableEntry> narratables = Lists.newArrayList();
   @Nullable
   protected Minecraft minecraft;
   private boolean initialized;
   public int width;
   public int height;
   private final List<Renderable> renderables = Lists.newArrayList();
   protected Font font;
   private static final long NARRATE_SUPPRESS_AFTER_INIT_TIME = TimeUnit.SECONDS.toMillis(2L);
   private static final long NARRATE_DELAY_NARRATOR_ENABLED = NARRATE_SUPPRESS_AFTER_INIT_TIME;
   private static final long NARRATE_DELAY_MOUSE_MOVE = 750L;
   private static final long NARRATE_DELAY_MOUSE_ACTION = 200L;
   private static final long NARRATE_DELAY_KEYBOARD_ACTION = 200L;
   private final ScreenNarrationCollector narrationState = new ScreenNarrationCollector();
   private long narrationSuppressTime = Long.MIN_VALUE;
   private long nextNarrationTime = Long.MAX_VALUE;
   @Nullable
   protected CycleButton<NarratorStatus> narratorButton;
   @Nullable
   private NarratableEntry lastNarratable;
   @Nullable
   private Screen.DeferredTooltipRendering deferredTooltipRendering;
   protected final Executor screenExecutor = arg0_m0f1fba9197c11461 -> this.minecraft.execute(() -> {
      if (this.minecraft.screen == this) {
         arg0_m0f1fba9197c11461.run();
      }
   });
   private static final String FORCE_COMMAND_PREFIX = "@baritone";

   public Component getTitle() {
      return this.title;
   }

   public void clearFocus() {
      ComponentPath local1_1_m1cc9e9c35ec6a96a = this.getCurrentFocusPath();
      if (local1_1_m1cc9e9c35ec6a96a != null) {
         local1_1_m1cc9e9c35ec6a96a.applyFocus(false);
      }
   }

   public void renderBackground(GuiGraphics arg0_m36e98ffb3f967993, int arg1_m36e98ffb3f967993, int arg2_m36e98ffb3f967993, float arg3_m36e98ffb3f967993) {
      if (sg.VanillaUiSkinRenderer.isActive()) {
         sg.VanillaUiSkinRenderer.drawScreenBackground(this.width, this.height);
      } else {
         if (this.minecraft.level == null) {
            this.renderPanorama(arg0_m36e98ffb3f967993, arg3_m36e98ffb3f967993);
         }

         this.renderBlurredBackground();
         this.renderMenuBackground(arg0_m36e98ffb3f967993);
      }
   }

   @Override
   public boolean isMouseOver(double arg0_mc63c6dbd3b06e114, double arg1_mc63c6dbd3b06e114) {
      return true;
   }

   public boolean showsActiveEffects() {
      return false;
   }

   private boolean shouldRunNarration() {
      return this.minecraft.getNarrator().isActive();
   }

   public void updateNarratorStatus(boolean arg0_m583a7b7c83a36ce8) {
      if (arg0_m583a7b7c83a36ce8) {
         this.scheduleNarration(NARRATE_DELAY_NARRATOR_ENABLED, false);
      }

      if (this.narratorButton != null) {
         this.narratorButton.setValue(this.minecraft.options.narrator().get());
      }
   }

   public void resize(Minecraft arg0_med82d5941a3f4268, int arg1_med82d5941a3f4268, int arg2_med82d5941a3f4268) {
      this.width = arg1_med82d5941a3f4268;
      this.height = arg2_med82d5941a3f4268;
      this.repositionElements();
   }

   public boolean isPauseScreen() {
      return true;
   }

   protected void init() {
   }

   public void removed() {
   }

   public void afterMouseAction() {
      this.scheduleNarration(200L, true);
   }

   public static boolean isSelectAll(int arg0_m35c6425ead16d893) {
      return arg0_m35c6425ead16d893 == 65 && hasControlDown() && !hasShiftDown() && !hasAltDown();
   }

   private void suppressNarration(long arg0_m0baca61ebdbc1491) {
      this.narrationSuppressTime = Util.getMillis() + arg0_m0baca61ebdbc1491;
   }

   public static boolean hasShiftDown() {
      return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 340)
         || InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 344);
   }

   public void setTooltipForNextRenderPass(Tooltip arg0_mcc8e813789d59913, ClientTooltipPositioner arg1_mcc8e813789d59913, boolean arg2_mcc8e813789d59913) {
      this.setTooltipForNextRenderPass(arg0_mcc8e813789d59913.toCharSequence(this.minecraft), arg1_mcc8e813789d59913, arg2_mcc8e813789d59913);
   }

   @Override
   public boolean keyPressed(int arg0_m8f204d3a439b34ed, int arg1_m8f204d3a439b34ed, int arg2_m8f204d3a439b34ed) {
      if (arg0_m8f204d3a439b34ed == 256 && this.shouldCloseOnEsc()) {
         this.onClose();
         return true;
      }

      if (super.keyPressed(arg0_m8f204d3a439b34ed, arg1_m8f204d3a439b34ed, arg2_m8f204d3a439b34ed)) {
         return true;
      }

      FocusNavigationEvent local4_10_m8f204d3a439b34ed = (FocusNavigationEvent)(switch (arg0_m8f204d3a439b34ed) {
         case 258 -> this.createTabEvent();
         default -> null;
         case 262 -> this.createArrowEvent(ScreenDirection.RIGHT);
         case 263 -> this.createArrowEvent(ScreenDirection.LEFT);
         case 264 -> this.createArrowEvent(ScreenDirection.DOWN);
         case 265 -> this.createArrowEvent(ScreenDirection.UP);
      });
      if (local4_10_m8f204d3a439b34ed != null) {
         ComponentPath local5_11_m8f204d3a439b34ed = super.nextFocusPath(local4_10_m8f204d3a439b34ed);
         if (local5_11_m8f204d3a439b34ed == null && local4_10_m8f204d3a439b34ed instanceof FocusNavigationEvent.TabNavigation) {
            this.clearFocus();
            local5_11_m8f204d3a439b34ed = super.nextFocusPath(local4_10_m8f204d3a439b34ed);
         }

         if (local5_11_m8f204d3a439b34ed != null) {
            this.changeFocus(local5_11_m8f204d3a439b34ed);
         }
      }

      return false;
   }

   public static void renderMenuBackgroundTexture(
      GuiGraphics arg0_m81fb905e6b02ef60,
      ResourceLocation arg1_m81fb905e6b02ef60,
      int arg2_m81fb905e6b02ef60,
      int arg3_m81fb905e6b02ef60,
      float arg4_m81fb905e6b02ef60,
      float arg5_m81fb905e6b02ef60,
      int arg6_m81fb905e6b02ef60,
      int arg7_m81fb905e6b02ef60
   ) {
      int local8_1_m81fb905e6b02ef60 = 32;
      arg0_m81fb905e6b02ef60.blit(
         RenderType::guiTextured,
         arg1_m81fb905e6b02ef60,
         arg2_m81fb905e6b02ef60,
         arg3_m81fb905e6b02ef60,
         arg4_m81fb905e6b02ef60,
         arg5_m81fb905e6b02ef60,
         arg6_m81fb905e6b02ef60,
         arg7_m81fb905e6b02ef60,
         32,
         32
      );
   }

   protected void renderMenuBackground(
      GuiGraphics arg0_m8c4f1dcb8951a2af, int arg1_m8c4f1dcb8951a2af, int arg2_m8c4f1dcb8951a2af, int arg3_m8c4f1dcb8951a2af, int arg4_m8c4f1dcb8951a2af
   ) {
      if (!sg.VanillaUiSkinRenderer.isActive()) {
         renderMenuBackgroundTexture(
            arg0_m8c4f1dcb8951a2af,
            this.minecraft.level == null ? MENU_BACKGROUND : INWORLD_MENU_BACKGROUND,
            arg1_m8c4f1dcb8951a2af,
            arg2_m8c4f1dcb8951a2af,
            0.0F,
            0.0F,
            arg3_m8c4f1dcb8951a2af,
            arg4_m8c4f1dcb8951a2af
         );
      }
   }

   protected void updateNarrationState(NarrationElementOutput arg0_mca34e19c2a159077) {
      arg0_mca34e19c2a159077.add(NarratedElementType.TITLE, this.getNarrationMessage());
      if (this.shouldNarrateNavigation()) {
         arg0_mca34e19c2a159077.add(NarratedElementType.USAGE, USAGE_NARRATION);
      }

      this.updateNarratedWidget(arg0_mca34e19c2a159077);
   }

   protected void setInitialFocus() {
      if (this.minecraft.getLastInputType().isKeyboard()) {
         FocusNavigationEvent.TabNavigation local1_1_mf5be30b2319fd0e8 = new FocusNavigationEvent.TabNavigation(true);
         ComponentPath local2_2_mf5be30b2319fd0e8 = super.nextFocusPath(local1_1_mf5be30b2319fd0e8);
         if (local2_2_mf5be30b2319fd0e8 != null) {
            this.changeFocus(local2_2_mf5be30b2319fd0e8);
         }
      }
   }

   public void triggerImmediateNarration(boolean arg0_m28c279f016b8718e) {
      if (this.shouldRunNarration()) {
         this.runNarration(arg0_m28c279f016b8718e);
      }
   }

   @Override
   public List<? extends GuiEventListener> children() {
      return this.children;
   }

   public void fillCrashDetails(CrashReport arg0_ma6564a51b448c19a) {
      CrashReportCategory local2_1_ma6564a51b448c19a = arg0_ma6564a51b448c19a.addCategory("Affected screen", 1);
      local2_1_ma6564a51b448c19a.setDetail("Screen name", () -> this.getClass().getCanonicalName());
   }

   private void runNarration(boolean arg0_md3047ba02b8bc366) {
      this.narrationState.update(this::updateNarrationState);
      String local2_3_md3047ba02b8bc366 = this.narrationState.collectNarrationText(!arg0_md3047ba02b8bc366);
      if (!local2_3_md3047ba02b8bc366.isEmpty()) {
         this.minecraft.getNarrator().sayNow(local2_3_md3047ba02b8bc366);
      }
   }

   protected void rebuildWidgets() {
      this.clearWidgets();
      this.clearFocus();
      this.init();
      this.setInitialFocus();
   }

   protected void renderBlurredBackground() {
      this.minecraft.gameRenderer.processBlurEffect();
      this.minecraft.getMainRenderTarget().bindWrite(false);
   }

   public void onClose() {
      this.minecraft.setScreen(null);
   }

   public void handleDelayedNarration() {
      if (this.shouldRunNarration()) {
         long local1_1_m4db3cbc7184e46a5 = Util.getMillis();
         if (local1_1_m4db3cbc7184e46a5 > this.nextNarrationTime && local1_1_m4db3cbc7184e46a5 > this.narrationSuppressTime) {
            this.runNarration(true);
            this.nextNarrationTime = Long.MAX_VALUE;
         }
      }
   }

   protected boolean shouldNarrateNavigation() {
      return true;
   }

   public void renderTransparentBackground(GuiGraphics arg0_mecf44480797648ca) {
      if (sg.VanillaUiSkinRenderer.isActive()) {
         sg.VanillaUiSkinRenderer.drawScreenBackground(this.width, this.height);
      } else {
         boolean var3;
         label24: {
            if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
               BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
               if (BetterMinecraft.enhancementOptions.isSelected("Инвентарь")) {
                  var3 = true;
                  break label24;
               }
            }

            var3 = false;
         }

         boolean local2_4_mecf44480797648ca = var3;
         if (!local2_4_mecf44480797648ca || !(this.minecraft.screen instanceof AbstractContainerEventHandler)) {
            arg0_mecf44480797648ca.fillGradient(0, 0, this.width, this.height, -1072689136, -804253680);
         }
      }
   }

   public final void init(Minecraft arg0_me0a2f0df3fe74152, int arg1_me0a2f0df3fe74152, int arg2_me0a2f0df3fe74152) {
      this.minecraft = arg0_me0a2f0df3fe74152;
      this.font = arg0_me0a2f0df3fe74152.font;
      this.width = arg1_me0a2f0df3fe74152;
      this.height = arg2_me0a2f0df3fe74152;
      if (!this.initialized) {
         this.init();
         this.setInitialFocus();
      } else {
         this.repositionElements();
      }

      this.initialized = true;
      this.triggerImmediateNarration(false);
      this.suppressNarration(NARRATE_SUPPRESS_AFTER_INIT_TIME);
   }

   protected void renderMenuBackground(GuiGraphics arg0_me50f04e3076809df) {
      this.renderMenuBackground(arg0_me50f04e3076809df, 0, 0, this.width, this.height);
   }

   public void tick() {
   }

   public void added() {
   }

   protected boolean isValidCharacterForName(String arg0_me3140c1f7697cc8a, char arg1_me3140c1f7697cc8a, int arg2_me3140c1f7697cc8a) {
      int local4_1_me3140c1f7697cc8a = arg0_me3140c1f7697cc8a.indexOf(58);
      int local5_2_me3140c1f7697cc8a = arg0_me3140c1f7697cc8a.indexOf(47);
      if (arg1_me3140c1f7697cc8a == ':') {
         return (local5_2_me3140c1f7697cc8a == -1 || arg2_me3140c1f7697cc8a <= local5_2_me3140c1f7697cc8a) && local4_1_me3140c1f7697cc8a == -1;
      } else {
         return arg1_me3140c1f7697cc8a == '/'
            ? arg2_me3140c1f7697cc8a > local4_1_me3140c1f7697cc8a
            : arg1_me3140c1f7697cc8a == '_'
               || arg1_me3140c1f7697cc8a == '-'
               || arg1_me3140c1f7697cc8a >= 'a' && arg1_me3140c1f7697cc8a <= 'z'
               || arg1_me3140c1f7697cc8a >= '0' && arg1_me3140c1f7697cc8a <= '9'
               || arg1_me3140c1f7697cc8a == '.';
      }
   }

   protected void repositionElements() {
      this.rebuildWidgets();
   }

   protected Component getUsageNarration() {
      return Component.translatable("narration.component_list.usage");
   }

   protected void setInitialFocus(GuiEventListener arg0_m9f703a7b859e9596) {
      ComponentPath local2_1_m9f703a7b859e9596 = ComponentPath.path(this, arg0_m9f703a7b859e9596.nextFocusPath(new FocusNavigationEvent.InitialFocus()));
      if (local2_1_m9f703a7b859e9596 != null) {
         this.changeFocus(local2_1_m9f703a7b859e9596);
      }
   }

   public boolean handleComponentClicked(@Nullable Style arg0_m46bfae17208483b4) {
      if (arg0_m46bfae17208483b4 == null) {
         return false;
      }

      ClickEvent local2_2_m46bfae17208483b4 = arg0_m46bfae17208483b4.getClickEvent();
      if (hasShiftDown()) {
         if (arg0_m46bfae17208483b4.getInsertion() != null) {
            this.insertText(arg0_m46bfae17208483b4.getInsertion(), false);
         }
      } else if (local2_2_m46bfae17208483b4 != null) {
         if (local2_2_m46bfae17208483b4.getAction() == ClickEvent.Action.OPEN_URL) {
            if (!this.minecraft.options.chatLinks().get()) {
               return false;
            }

            try {
               URI local3_5_m46bfae17208483b4 = Util.parseAndValidateUntrustedUri(local2_2_m46bfae17208483b4.getValue());
               if (this.minecraft.options.chatLinksPrompt().get()) {
                  this.minecraft.setScreen(new ConfirmLinkScreen(arg1_md6a1ff377335c3d5 -> {
                     if (arg1_md6a1ff377335c3d5) {
                        Util.getPlatform().openUri(local3_5_m46bfae17208483b4);
                     }

                     this.minecraft.setScreen(this);
                  }, local2_2_m46bfae17208483b4.getValue(), false));
               } else {
                  Util.getPlatform().openUri(local3_5_m46bfae17208483b4);
               }
            } catch (URISyntaxException local3_9_m46bfae17208483b4) {
               LOGGER.error("Can't open url for {}", local2_2_m46bfae17208483b4, local3_9_m46bfae17208483b4);
            }
         } else if (local2_2_m46bfae17208483b4.getAction() == ClickEvent.Action.OPEN_FILE) {
            Util.getPlatform().openFile(new File(local2_2_m46bfae17208483b4.getValue()));
         } else if (local2_2_m46bfae17208483b4.getAction() == ClickEvent.Action.SUGGEST_COMMAND) {
            this.insertText(StringUtil.filterText(local2_2_m46bfae17208483b4.getValue()), true);
         } else if (local2_2_m46bfae17208483b4.getAction() == ClickEvent.Action.RUN_COMMAND) {
            String local3_14_m46bfae17208483b4 = StringUtil.filterText(local2_2_m46bfae17208483b4.getValue());
            if (local3_14_m46bfae17208483b4.startsWith("/")) {
               if (!this.minecraft.player.connection.sendUnsignedCommand(local3_14_m46bfae17208483b4.substring(1))) {
                  LOGGER.error("Not allowed to run command with signed argument from click event: '{}'", local3_14_m46bfae17208483b4);
               }
            } else {
               String local4_16_m46bfae17208483b4 = local2_2_m46bfae17208483b4.getValue();
               if (local4_16_m46bfae17208483b4 != null && local4_16_m46bfae17208483b4.startsWith("@baritone")) {
                  IBaritone local5_17_m46bfae17208483b4 = BaritoneAPI.getProvider().getPrimaryBaritone();
                  if (local5_17_m46bfae17208483b4 != null) {
                     local5_17_m46bfae17208483b4.getGameEventHandler().onSendChatMessage(new ChatEvent(local4_16_m46bfae17208483b4));
                  }

                  return true;
               }

               LOGGER.error("Failed to run command without '/' prefix from click event: '{}'", local3_14_m46bfae17208483b4);
            }
         } else if (local2_2_m46bfae17208483b4.getAction() == ClickEvent.Action.COPY_TO_CLIPBOARD) {
            this.minecraft.keyboardHandler.setClipboard(local2_2_m46bfae17208483b4.getValue());
         } else {
            LOGGER.error("Don't know how to handle {}", local2_2_m46bfae17208483b4);
         }

         return true;
      }

      return false;
   }

   protected void removeWidget(GuiEventListener arg0_mdbb50b6e52480be9) {
      if (arg0_mdbb50b6e52480be9 instanceof Renderable) {
         this.renderables.remove((Renderable)arg0_mdbb50b6e52480be9);
      }

      if (arg0_mdbb50b6e52480be9 instanceof NarratableEntry) {
         this.narratables.remove((NarratableEntry)arg0_mdbb50b6e52480be9);
      }

      this.children.remove(arg0_mdbb50b6e52480be9);
   }

   public Font getFont() {
      return this.font;
   }

   public static boolean isPaste(int arg0_mb4d59d7dfc0c58a4) {
      return arg0_mb4d59d7dfc0c58a4 == 86 && hasControlDown() && !hasShiftDown() && !hasAltDown();
   }

   public static boolean isCopy(int arg0_mfa04b72476180cba) {
      return arg0_mfa04b72476180cba == 67 && hasControlDown() && !hasShiftDown() && !hasAltDown();
   }

   public void setTooltipForNextRenderPass(List<FormattedCharSequence> arg0_m8e6cb72a80160e5b) {
      this.setTooltipForNextRenderPass(arg0_m8e6cb72a80160e5b, DefaultTooltipPositioner.INSTANCE, true);
   }

   public void afterKeyboardAction() {
      this.scheduleNarration(200L, true);
   }

   public static boolean hasAltDown() {
      return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 342)
         || InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 346);
   }

   public void onFilesDrop(List<Path> arg0_mc5e110491f62c30f) {
   }

   @Override
   public void render(GuiGraphics arg0_mf5e813bdcad3f37c, int arg1_mf5e813bdcad3f37c, int arg2_mf5e813bdcad3f37c, float arg3_mf5e813bdcad3f37c) {
      this.renderBackground(arg0_mf5e813bdcad3f37c, arg1_mf5e813bdcad3f37c, arg2_mf5e813bdcad3f37c, arg3_mf5e813bdcad3f37c);

      for (Renderable local6_2_mf5e813bdcad3f37c : this.renderables) {
         local6_2_mf5e813bdcad3f37c.render(arg0_mf5e813bdcad3f37c, arg1_mf5e813bdcad3f37c, arg2_mf5e813bdcad3f37c, arg3_mf5e813bdcad3f37c);
      }
   }

   private void scheduleNarration(long arg0_me601e94a885ef3c6, boolean arg1_me601e94a885ef3c6) {
      this.nextNarrationTime = Util.getMillis() + arg0_me601e94a885ef3c6;
      if (arg1_me601e94a885ef3c6) {
         this.narrationSuppressTime = Long.MIN_VALUE;
      }
   }

   public void setTooltipForNextRenderPass(
      List<FormattedCharSequence> arg0_m50c8d5e541fedcbd, ClientTooltipPositioner arg1_m50c8d5e541fedcbd, boolean arg2_m50c8d5e541fedcbd
   ) {
      if (this.deferredTooltipRendering == null || arg2_m50c8d5e541fedcbd) {
         this.deferredTooltipRendering = new Screen.DeferredTooltipRendering(arg0_m50c8d5e541fedcbd, arg1_m50c8d5e541fedcbd);
      }
   }

   @Nullable
   public static Screen.NarratableSearchResult findNarratableWidget(
      List<? extends NarratableEntry> arg0_m368d966a8d36cc47, @Nullable NarratableEntry arg1_m368d966a8d36cc47
   ) {
      Screen.NarratableSearchResult local2_1_m368d966a8d36cc47 = null;
      Screen.NarratableSearchResult local3_2_m368d966a8d36cc47 = null;
      int local4_3_m368d966a8d36cc47 = 0;

      for (int local5_4_m368d966a8d36cc47 = arg0_m368d966a8d36cc47.size();
         local4_3_m368d966a8d36cc47 < local5_4_m368d966a8d36cc47;
         local4_3_m368d966a8d36cc47++
      ) {
         NarratableEntry local6_5_m368d966a8d36cc47 = arg0_m368d966a8d36cc47.get(local4_3_m368d966a8d36cc47);
         NarratableEntry.NarrationPriority local7_6_m368d966a8d36cc47 = local6_5_m368d966a8d36cc47.narrationPriority();
         if (local7_6_m368d966a8d36cc47.isTerminal()) {
            if (local6_5_m368d966a8d36cc47 != arg1_m368d966a8d36cc47) {
               return new Screen.NarratableSearchResult(local6_5_m368d966a8d36cc47, local4_3_m368d966a8d36cc47, local7_6_m368d966a8d36cc47);
            }

            local3_2_m368d966a8d36cc47 = new Screen.NarratableSearchResult(local6_5_m368d966a8d36cc47, local4_3_m368d966a8d36cc47, local7_6_m368d966a8d36cc47);
         } else if (local7_6_m368d966a8d36cc47.compareTo(
               local2_1_m368d966a8d36cc47 != null ? local2_1_m368d966a8d36cc47.priority : NarratableEntry.NarrationPriority.NONE
            )
            > 0) {
            local2_1_m368d966a8d36cc47 = new Screen.NarratableSearchResult(local6_5_m368d966a8d36cc47, local4_3_m368d966a8d36cc47, local7_6_m368d966a8d36cc47);
         }
      }

      return local2_1_m368d966a8d36cc47 != null ? local2_1_m368d966a8d36cc47 : local3_2_m368d966a8d36cc47;
   }

   public final void renderWithTooltip(GuiGraphics arg0_m72df5c383346ca8f, int arg1_m72df5c383346ca8f, int arg2_m72df5c383346ca8f, float arg3_m72df5c383346ca8f) {
      this.render(arg0_m72df5c383346ca8f, arg1_m72df5c383346ca8f, arg2_m72df5c383346ca8f, arg3_m72df5c383346ca8f);
      if (this.deferredTooltipRendering != null) {
         arg0_m72df5c383346ca8f.renderTooltip(
            this.font, this.deferredTooltipRendering.tooltip(), this.deferredTooltipRendering.positioner(), arg1_m72df5c383346ca8f, arg2_m72df5c383346ca8f
         );
         this.deferredTooltipRendering = null;
      }
   }

   protected void renderPanorama(GuiGraphics arg0_m12751e82d271bc8b, float arg1_m12751e82d271bc8b) {
   }

   @Nullable
   public Music getBackgroundMusic() {
      return null;
   }

   public void setTooltipForNextRenderPass(Component arg0_m857f41fa2687d758) {
      this.setTooltipForNextRenderPass(Tooltip.splitTooltip(this.minecraft, arg0_m857f41fa2687d758));
   }

   protected void clearWidgets() {
      this.renderables.clear();
      this.children.clear();
      this.narratables.clear();
   }

   public static List<Component> getTooltipFromItem(Minecraft arg0_m52cbcdc62fbd3398, ItemStack arg1_m52cbcdc62fbd3398) {
      return arg1_m52cbcdc62fbd3398.getTooltipLines(
         Item.TooltipContext.of(arg0_m52cbcdc62fbd3398.level),
         arg0_m52cbcdc62fbd3398.player,
         arg0_m52cbcdc62fbd3398.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL
      );
   }

   protected void insertText(String arg0_mbc7da9947cca2a7b, boolean arg1_mbc7da9947cca2a7b) {
   }

   public void afterMouseMove() {
      this.scheduleNarration(750L, false);
   }

   protected <T extends GuiEventListener & NarratableEntry> T addWidget(T arg0_mbb3cffa3ae9b2a6b) {
      this.children.add(arg0_mbb3cffa3ae9b2a6b);
      this.narratables.add(arg0_mbb3cffa3ae9b2a6b);
      return arg0_mbb3cffa3ae9b2a6b;
   }

   public static boolean hasControlDown() {
      return Minecraft.ON_OSX
         ? InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 343)
            || InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 347)
         : InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 341)
            || InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 345);
   }

   private FocusNavigationEvent.ArrowNavigation createArrowEvent(ScreenDirection arg0_m50b031303fe0afb9) {
      return new FocusNavigationEvent.ArrowNavigation(arg0_m50b031303fe0afb9);
   }

   public static boolean isCut(int arg0_m4c65c2405f8de27d) {
      return arg0_m4c65c2405f8de27d == 88 && hasControlDown() && !hasShiftDown() && !hasAltDown();
   }

   protected void clearTooltipForNextRenderPass() {
      this.deferredTooltipRendering = null;
   }

   public boolean shouldCloseOnEsc() {
      return true;
   }

   protected <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T arg0_m9eb2a74c911ecce2) {
      this.renderables.add(arg0_m9eb2a74c911ecce2);
      return this.addWidget(arg0_m9eb2a74c911ecce2);
   }

   @VisibleForTesting
   protected void changeFocus(ComponentPath arg0_m9fe664e062f23e72) {
      this.clearFocus();
      arg0_m9fe664e062f23e72.applyFocus(true);
   }

   protected <T extends Renderable> T addRenderableOnly(T arg0_mffa2ea45dc8223d9) {
      this.renderables.add(arg0_mffa2ea45dc8223d9);
      return arg0_mffa2ea45dc8223d9;
   }

   public Component getNarrationMessage() {
      return this.getTitle();
   }

   private FocusNavigationEvent.TabNavigation createTabEvent() {
      boolean local1_3_m8efaafeb28e0fc9a = !hasShiftDown();
      return new FocusNavigationEvent.TabNavigation(local1_3_m8efaafeb28e0fc9a);
   }

   protected Screen(Component arg0_m46ad7fc41c42a923) {
      this.title = arg0_m46ad7fc41c42a923;
   }

   protected void updateNarratedWidget(NarrationElementOutput arg0_md3343964c8f3b1f5) {
      List<? extends NarratableEntry> local2_1_md3343964c8f3b1f5 = this.narratables
         .stream()
         .flatMap(arg0_md9d6738b3c07552f -> arg0_md9d6738b3c07552f.getNarratables().stream())
         .filter(NarratableEntry::isActive)
         .sorted(Comparator.comparingInt(TabOrderedElement::getTabOrderGroup))
         .toList();
      Screen.NarratableSearchResult local3_2_md3343964c8f3b1f5 = findNarratableWidget(local2_1_md3343964c8f3b1f5, this.lastNarratable);
      if (local3_2_md3343964c8f3b1f5 != null) {
         if (local3_2_md3343964c8f3b1f5.priority.isTerminal()) {
            this.lastNarratable = local3_2_md3343964c8f3b1f5.entry;
         }

         if (local2_1_md3343964c8f3b1f5.size() > 1) {
            arg0_md3343964c8f3b1f5.add(
               NarratedElementType.POSITION,
               Component.translatable("narrator.position.screen", local3_2_md3343964c8f3b1f5.index + 1, local2_1_md3343964c8f3b1f5.size())
            );
            if (local3_2_md3343964c8f3b1f5.priority == NarratableEntry.NarrationPriority.FOCUSED) {
               arg0_md3343964c8f3b1f5.add(NarratedElementType.USAGE, this.getUsageNarration());
            }
         }

         local3_2_md3343964c8f3b1f5.entry.updateNarration(arg0_md3343964c8f3b1f5.nest());
      }
   }

   @Override
   public ScreenRectangle getRectangle() {
      return new ScreenRectangle(0, 0, this.width, this.height);
   }

   @OnlyIn(Dist.CLIENT)
   record DeferredTooltipRendering(List<FormattedCharSequence> tooltip, ClientTooltipPositioner positioner) {
   }

   @OnlyIn(Dist.CLIENT)
   public static class NarratableSearchResult {
      public final NarratableEntry entry;
      public final int index;
      public final NarratableEntry.NarrationPriority priority;

      public NarratableSearchResult(
         NarratableEntry arg0_m5b714f25f00df200, int arg1_m5b714f25f00df200, NarratableEntry.NarrationPriority arg2_m5b714f25f00df200
      ) {
         this.entry = arg0_m5b714f25f00df200;
         this.index = arg1_m5b714f25f00df200;
         this.priority = arg2_m5b714f25f00df200;
      }
   }
}

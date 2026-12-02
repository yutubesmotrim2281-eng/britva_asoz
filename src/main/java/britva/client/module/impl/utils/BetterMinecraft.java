package britva.client.module.impl.utils;

import britva.client.event.Subscribe;
import britva.client.event.impl.BlockRenderEvent;
import britva.client.event.impl.MouseScrollEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.KeybindSetting;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.SliderSetting;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Locale;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.lwjgl.glfw.GLFW;
import sg.LazyValue;

public class BetterMinecraft extends Module {
   public static sg.LazyValue<BetterMinecraft> INSTANCE = sg.LazyValue.of(() -> Module.getModule(BetterMinecraft.class));
   public static MultiSelectSetting enhancementOptions = new MultiSelectSetting(
      BetterMinecraft.ENHANCEMENTS_LABEL,
      BetterMinecraft.ZOOM_OPTION,
      BetterMinecraft.TAB_OPTION,
      BetterMinecraft.CAMERA_OPTION,
      BetterMinecraft.CHAT_OPTION,
      BetterMinecraft.INVENTORY_OPTION,
      BetterMinecraft.GRASS_OPTION,
      BetterMinecraft.HOTBAR_OPTION,
      BetterMinecraft.EXPERIENCE_OPTION,
      BetterMinecraft.HEALTH_OPTION,
      BetterMinecraft.ARMOR_OPTION,
      BetterMinecraft.SCOREBOARD_OPTION,
      BetterMinecraft.EDIT_BOX_OPTION
   );
   public SliderSetting zoomInDuration;
   public SliderSetting zoomOutDuration;
   static KeybindSetting zoomKeybind = new KeybindSetting(BetterMinecraft.ZOOM_KEYBIND_LABEL, "", -1)
      .visibleWhen(() -> enhancementOptions.isSelected(BetterMinecraft.ZOOM_KEYBIND_VISIBLE_KEY))
      .withDescription(BetterMinecraft.ZOOM_KEYBIND_DESCRIPTION);
   public SliderSetting cameraDistance;
   private boolean grassHidden;
   public double savedSensitivity;
   public boolean sensitivitySaved;
   public double scrollZoomOffset;
   public long lastZoomFrame;
   private static final Random random = new Random();
   private static final long longValue = 10000000L;
   private long targetNumber;
   private long animatedNumber;
   private long numberAnimationStartMillis;
   private long numberAnimationDurationMillis;
   private long numberAnimationStartValue;
   private boolean numberAnimationActive;
   private static final String MODULE_NAME = "BetterMinecraft";
   private static final String DESCRIPTION = "Улучшает маинкрафт";
   private static final String ZOOM_IN_DURATION_LABEL = "Плавность входа";
   private static final float DEFAULT_ZOOM_IN_DURATION = 0.15F;
   private static final float MIN_ZOOM_IN_DURATION = 0.1F;
   private static final float ZOOM_IN_DURATION_STEP = 0.1F;
   private static final String ZOOM_IN_DESCRIPTION = "Зум";
   private static final String ZOOM_OUT_DURATION_LABEL = "Плавность выхода";
   private static final float DEFAULT_ZOOM_OUT_DURATION = 0.15F;
   private static final float MIN_ZOOM_OUT_DURATION = 0.1F;
   private static final float ZOOM_OUT_DURATION_STEP = 0.1F;
   private static final String ZOOM_OUT_DESCRIPTION = "Зум";
   private static final String CAMERA_DISTANCE_LABEL = "Дистанция камеры";
   private static final float DEFAULT_CAMERA_DISTANCE = 4.0F;
   private static final float MIN_CAMERA_DISTANCE = 3.0F;
   private static final float MAX_CAMERA_DISTANCE = 6.0F;
   private static final String CAMERA_DISTANCE_DESCRIPTION = "Камера";
   private static final long INITIAL_ZOOM_FRAME_SENTINEL = -1L;
   private static final long INITIAL_NUMBER_TARGET_SENTINEL = -1L;
   private static final String BLOCK_RENDER_GRASS_KEY = "Трава";
   private static final String UPDATE_GRASS_KEY = "Трава";
   private static final double SCROLL_ZOOM_EXPONENT_BASE = 1.1;
   private static final String ENABLE_GRASS_STATE_KEY = "Трава";
   private static final String ENABLE_GRASS_REFRESH_KEY = "Трава";
   private static final float SMOOTHSTEP_FACTOR = 3.0F;
   private static final double BASE_NUMBER_ANIMATION_MILLIS = 400.0;
   private static final double NUMBER_MAGNITUDE_DIVISOR = 8.0;
   private static final double NUMBER_MAGNITUDE_DURATION_FACTOR = 600.0;
   private static final double MIN_NUMBER_ANIMATION_MILLIS = 400.0;
   private static final double MAX_NUMBER_ANIMATION_MILLIS = 1000.0;
   private static final String SCRAMBLE_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789#$%&@!^*?";
   private static final String NUMBER_FORMAT = "%,d";
   private static final String CAMERA_VISIBLE_KEY = "Камера";
   private static final String ZOOM_KEYBIND_VISIBLE_KEY = "Зум";
   private static final String ZOOM_OUT_VISIBLE_KEY = "Зум";
   private static final String ZOOM_IN_VISIBLE_KEY = "Зум";
   private static final String ENHANCEMENTS_LABEL = "Улучшения";
   private static final String ZOOM_OPTION = "Зум";
   private static final String TAB_OPTION = "Таб";
   private static final String CAMERA_OPTION = "Камера";
   private static final String CHAT_OPTION = "Чат";
   private static final String INVENTORY_OPTION = "Инвентарь";
   private static final String GRASS_OPTION = "Трава";
   private static final String HOTBAR_OPTION = "Хотбар";
   private static final String EXPERIENCE_OPTION = "Опыт";
   private static final String HEALTH_OPTION = "Здоровье";
   private static final String ARMOR_OPTION = "Броня";
   private static final String SCOREBOARD_OPTION = "Таблица";
   private static final String EDIT_BOX_OPTION = "EditBox";
   private static final String ZOOM_KEYBIND_LABEL = "Бинд зума";
   private static final String ZOOM_KEYBIND_DESCRIPTION = "Зум";

   public BetterMinecraft() {
      super(MODULE_NAME, Category.Utils, -1, DESCRIPTION);
      this.zoomInDuration = new SliderSetting(ZOOM_IN_DURATION_LABEL, DEFAULT_ZOOM_IN_DURATION, MIN_ZOOM_IN_DURATION, 1.0F, ZOOM_IN_DURATION_STEP).visibleWhen(() -> enhancementOptions.isSelected(ZOOM_IN_VISIBLE_KEY)).withDescription(ZOOM_IN_DESCRIPTION);
      this.zoomOutDuration = new SliderSetting(ZOOM_OUT_DURATION_LABEL, DEFAULT_ZOOM_OUT_DURATION, MIN_ZOOM_OUT_DURATION, 1.0F, ZOOM_OUT_DURATION_STEP).visibleWhen(() -> enhancementOptions.isSelected(ZOOM_OUT_VISIBLE_KEY)).withDescription(ZOOM_OUT_DESCRIPTION);
      this.cameraDistance = new SliderSetting(CAMERA_DISTANCE_LABEL, DEFAULT_CAMERA_DISTANCE, MIN_CAMERA_DISTANCE, MAX_CAMERA_DISTANCE, 1.0F).visibleWhen(() -> enhancementOptions.isSelected(CAMERA_VISIBLE_KEY)).withDescription(CAMERA_DISTANCE_DESCRIPTION);
      this.grassHidden = false;
      this.savedSensitivity = 0.0;
      this.sensitivitySaved = false;
      this.scrollZoomOffset = 0.0;
      this.lastZoomFrame = INITIAL_ZOOM_FRAME_SENTINEL;
      this.targetNumber = INITIAL_NUMBER_TARGET_SENTINEL;
      this.animatedNumber = 0L;
      this.numberAnimationStartMillis = 0L;
      this.numberAnimationDurationMillis = 0L;
      this.numberAnimationStartValue = 0L;
      this.numberAnimationActive = false;
      this.addSettings(enhancementOptions, zoomKeybind, this.zoomInDuration, this.zoomOutDuration, this.cameraDistance);
   }

   public static boolean isZoomKeyDown() {
      int keybind = zoomKeybind.getKey();
      if (keybind >= 0) {
         return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), keybind);
      }

      return switch (keybind) {
         case -100 -> GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), 0) == 1;
         case -99 -> GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), 1) == 1;
         case -98 -> GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), 2) == 1;
         case -97 -> GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), 3) == 1;
         case -96 -> GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), 4) == 1;
         case -95 -> GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), 5) == 1;
         case -94 -> GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), 6) == 1;
         case -93 -> GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), 7) == 1;
         default -> false;
      };
   }

   @Subscribe
   public void onMouseScroll(MouseScrollEvent event) {
      if (!event.isCancelled() && isZoomKeyDown()) {
         this.scrollZoomOffset = this.scrollZoomOffset + event.getScrollAmount();
         this.scrollZoomOffset = this.scrollZoomOffset * Math.pow(SCROLL_ZOOM_EXPONENT_BASE, Math.signum(event.getScrollAmount()));
         event.setCancelled(true);
      }
   }

   @Override
   protected void onEnabled() {
      super.onEnabled();
      this.grassHidden = enhancementOptions.isSelected(ENABLE_GRASS_STATE_KEY);
      if (enhancementOptions.isSelected(ENABLE_GRASS_REFRESH_KEY)) {
         mc.levelRenderer.allChanged();
      }
   }

   @Subscribe
   public void onBlockRender(BlockRenderEvent event) {
      BlockState blockState = event.getBlockState();
      if (enhancementOptions.isSelected(BLOCK_RENDER_GRASS_KEY)
         && (
            blockState.getBlock() == Blocks.TALL_GRASS
               || blockState.getBlock() == Blocks.SHORT_GRASS
               || blockState.getBlock() == Blocks.FERN
               || blockState.getBlock() == Blocks.LARGE_FERN
               || blockState.getBlock() == Blocks.SEAGRASS
               || blockState.getBlock() == Blocks.TALL_SEAGRASS
               || blockState.is(BlockTags.FLOWERS) && !blockState.is(BlockTags.LEAVES)
               || blockState.is(BlockTags.SMALL_FLOWERS)
         )) {
         event.cancel();
      }
   }

   private String scrambleFormattedNumber(long value) {
      char[] replacementCharacters = SCRAMBLE_CHARACTERS.toCharArray();
      String formattedNumber = this.formatNumber(value);
      StringBuilder scrambledNumber = new StringBuilder(formattedNumber.length());

      for (int characterIndex = 0; characterIndex < formattedNumber.length(); characterIndex++) {
         char character = formattedNumber.charAt(characterIndex);
         scrambledNumber.append(
            Character.isDigit(character)
               ? replacementCharacters[random.nextInt(replacementCharacters.length)]
               : character
         );
      }

      return scrambledNumber.toString();
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      boolean hideGrass = enhancementOptions.isSelected(UPDATE_GRASS_KEY);
      if (hideGrass != this.grassHidden) {
         mc.levelRenderer.allChanged();
         this.grassHidden = hideGrass;
      }
   }

   private long calculateNumberAnimationDuration(long from, long to) {
      long valueDifference = Math.abs(to - from);
      if (valueDifference <= 0L) {
         return 0L;
      }

      double magnitude = Math.log10(valueDifference + 1L);
      double durationMillis = BASE_NUMBER_ANIMATION_MILLIS + magnitude / NUMBER_MAGNITUDE_DIVISOR * NUMBER_MAGNITUDE_DURATION_FACTOR;
      return (long)Math.max(MIN_NUMBER_ANIMATION_MILLIS, Math.min(MAX_NUMBER_ANIMATION_MILLIS, durationMillis));
   }

   public boolean isNumberAnimationComplete() {
      return !this.numberAnimationActive || this.animatedNumber == this.targetNumber;
   }

   private String formatNumber(long value) {
      return String.format(Locale.US, NUMBER_FORMAT, value);
   }

   public String formatAnimatedNumber(long value, boolean animate) {
      long nowMillis = System.currentTimeMillis();
      if (!animate) {
         this.targetNumber = value;
         this.animatedNumber = value;
         this.numberAnimationActive = false;
         return this.formatNumber(value);
      }

      if (!this.numberAnimationActive || value != this.targetNumber) {
         this.numberAnimationStartValue = this.numberAnimationActive ? this.animatedNumber : 0L;
         this.targetNumber = value;
         this.numberAnimationStartMillis = nowMillis;
         this.numberAnimationDurationMillis = this.calculateNumberAnimationDuration(this.numberAnimationStartValue, value);
         this.numberAnimationActive = true;
      }

      long elapsedMillis = nowMillis - this.numberAnimationStartMillis;
      if (this.numberAnimationDurationMillis > 0L && elapsedMillis < this.numberAnimationDurationMillis) {
         float progress = (float)elapsedMillis / (float)this.numberAnimationDurationMillis;
         progress = progress * progress * (SMOOTHSTEP_FACTOR - 2.0F * progress);
         this.animatedNumber = this.numberAnimationStartValue + Math.round((double)(value - this.numberAnimationStartValue) * progress);
         return this.formatNumber(this.animatedNumber);
      } else {
         this.animatedNumber = value;
         return this.formatNumber(value);
      }
   }
}
